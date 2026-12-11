package com.athir.androidplus
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

/* 1.0.175: تبويب «قائمة الفحص» داخل الصيانة + نافذة التنفيذ + التفاصيل + بطاقة الإرفاق في التسليم. */

internal fun checklistWhen(c: JSONObject): String {
    val ms = checklistMillis(c).takeIf { it > 0 } ?: return c.optString("createdAt").take(16)
    return Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy/MM/dd  HH:mm", Locale.US))
}

/** مربع الحالة الصغير: يعمل ✓ أو معطل ! — بلونه، ممتلئ عند الاختيار. */
@Composable internal fun ChecklistStatusBox(selected: Boolean, color: Color, icon: ImageVector, label: String, size: Dp = 40.dp, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(size).clip(RoundedCornerShape(11.dp)).background(if (selected) color else color.copy(alpha = .08f))
            .border(1.5.dp, if (selected) color else color.copy(alpha = .45f), RoundedCornerShape(11.dp)).clickable { uiTick(); onClick() }, contentAlignment = Alignment.Center) {
            Icon(icon, label, tint = if (selected) Color.White else color, modifier = Modifier.size(size * .5f))
        }
        Text(label, Modifier.padding(top = 2.dp), fontSize = 10.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium, color = color)
    }
}

/** صورة الجزء أو أيقونة بديلة بنفس المقاس. */
@Composable internal fun ChecklistPartImage(image: String, size: Dp = 52.dp, onOpen: (String) -> Unit) {
    if (image.isNotBlank()) Box(Modifier.size(size).clip(RoundedCornerShape(12.dp)).clickable { onOpen(image) }) { HandoverThumb(image, Modifier.fillMaxSize(), ContentScale.Crop, maxPx = 320) }
    else Box(Modifier.size(size).clip(RoundedCornerShape(12.dp)).background(SectionChecklist.copy(alpha = .08f)), contentAlignment = Alignment.Center) { Icon(SvgIcons.Gear, null, tint = SectionChecklist.copy(alpha = .55f), modifier = Modifier.size(size * .45f)) }
}

@Composable internal fun ChecklistCountChips(ok: Int, fault: Int, total: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        HandoverPill(SvgIcons.CheckCircle, "$ok", Success)
        HandoverPill(SvgIcons.Alert, "$fault", if (fault > 0) Danger else Muted)
        if (total > ok + fault) HandoverPill(SvgIcons.Hourglass, "${total - ok - fault}", Warning)
    }
}

// ───── التبويب: قائمة الفحوصات + بحث + «فحص جديد» ─────
@Composable internal fun ChecklistsTab(config: JSONObject, username: String, isAdmin: Boolean, text: (String, String) -> String) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val session = CurrentSession.value
    var query by rememberSaveable { mutableStateOf("") }
    var typeFilter by rememberSaveable { mutableStateOf("") }
    var picking by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf<Pair<ChecklistTemplate, ChecklistStart>?>(null) }
    var opened by remember { mutableStateOf<JSONObject?>(null) }
    val library = remember(config) { configChecklistLibrary(config) }
    val kinds = remember(config) { configChecklistOptions(config, CHECKLIST_KINDS, DefaultChecklistKinds) }
    val roles = remember(config) { configChecklistOptions(config, CHECKLIST_ROLES, DefaultChecklistRoles).filterNot { checklistSameName(it.name, "درك مان") } }
    val reasons = remember(config) { configChecklistOptions(config, CHECKLIST_REASONS, DefaultChecklistFaultReasons) }
    LaunchedEffect(Unit) { ChecklistStore.restore(ctx); ChecklistStore.refresh(ctx, session) }
    val rev = ChecklistStore.revision
    val all = remember(rev, ChecklistStore.server, username) { ChecklistStore.all(ctx, username) }
    // ما دام هناك فحص بانتظار الرفع: نتابع الطابور، وعند اختفائه نحدّث من الخادم.
    val pendingCount = all.count { it.optBoolean("_pending") }
    LaunchedEffect(pendingCount) {
        while (pendingCount > 0) {
            delay(5000)
            if (ChecklistStore.pending(ctx, username).size < pendingCount) { ChecklistStore.refresh(ctx, session, force = true); break }
        }
    }
    val titles = remember(all) { all.map { it.optString("title") }.filter { it.isNotBlank() }.distinct() }
    val visible = remember(all, query, typeFilter) { all.filter { c -> (typeFilter.isBlank() || c.optString("title") == typeFilter) && (query.isBlank() || checklistSearchText(c).contains(query.trim(), ignoreCase = true)) } }
    val listState = rememberLazyListState()
    val listScrollFocus = remember { FocusRequester() }; val listScrollScope = rememberCoroutineScope(); LaunchedEffect(Unit) { safeRequestScrollFocus(listScrollFocus) }
    Box(Modifier.fillMaxSize()) {
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize().focusRequester(listScrollFocus).focusable().windowsSmoothListScroll(listState, listScrollScope), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 84.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "checklist-head") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp),
                    placeholder = { Text(text("ابحث بالاسم: نوع، موقع، جزء، موظف", "Search: type, location, part, person"), fontSize = 13.sp) },
                    leadingIcon = { Icon(SvgIcons.Search, null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = { if (query.isNotBlank()) IconButton(onClick = { query = "" }) { Icon(SvgIcons.Close, text("مسح", "Clear"), modifier = Modifier.size(18.dp)) } })
                if (titles.size > 1) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(typeFilter.isBlank(), { typeFilter = "" }, label = { Text(text("الكل", "All"), fontSize = 12.sp) })
                    titles.forEach { t -> FilterChip(typeFilter == t, { typeFilter = if (typeFilter == t) "" else t }, label = { Text(t, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }) }
                }
                Text(text("${visible.size} فحص", "${visible.size} checks"), fontSize = 11.sp, color = Muted)
                if (ChecklistStore.error.isNotBlank()) Text(ChecklistStore.error, fontSize = 12.sp, color = Danger)
            }
        }
        if (visible.isEmpty()) item(key = "checklist-empty") { ReportEmptyLine(if (all.isEmpty()) text("لا توجد فحوصات بعد. ابدأ بـ «فحص جديد».", "No checks yet. Start with “New check”.") else text("لا نتائج مطابقة", "No matching checks")) }
        items(visible, key = { "chk-" + it.optString("clientId").ifBlank { it.optLong("id").toString() } }) { c -> ChecklistRow(c, text) { opened = c } }
    }
    // 1.0.176: زر «فحص» عائم صغير أسفل الشاشة (يسارًا بالعربي) — يصغر إلى ＋ عند التمرير
    if (Access.rules.canEdit) ExtendedFloatingActionButton(text = { Text(text("فحص", "Check"), fontWeight = FontWeight.ExtraBold) }, icon = { Icon(SvgIcons.Plus, text("فحص جديد", "New check"), Modifier.size(20.dp)) },
        onClick = { uiTick(); picking = true }, expanded = listState.firstVisibleItemIndex == 0, modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
        containerColor = SectionChecklist, contentColor = Color.White, shape = RoundedCornerShape(18.dp))
    }
    if (picking) ChecklistStartDialog(library, kinds, roles, username, text, onDismiss = { picking = false }) { st -> picking = false; running = library.combined(st.groups, st.kind.name, st.kind.nameEn) to st }
    running?.let { (t, st) ->
        ChecklistRunDialog(t, st, reasons, session, text, onDismiss = { running = null }) { record ->
            try { ChecklistStore.submit(ctx, username, record); showAppToast(text("حُفظ الفحص ويُرفع تلقائيًا", "Check saved; uploading automatically"), ToastKind.UPLOAD) }
            catch (e: Exception) { showAppToast(e.localizedMessage ?: text("تعذر الحفظ", "Couldn't save")) }
            running = null
        }
    }
    opened?.let { c ->
        val canDelete = c.optBoolean("_pending") || isAdmin || sameUserName(c.optString("createdBy"), username)
        ChecklistDetailsDialog(c, text, onDismiss = { opened = null }, onDelete = if (!canDelete || !Access.rules.canEdit) null else ({
            if (c.optBoolean("_pending")) { ChecklistStore.discardPending(ctx, username, c.optString("clientId")); opened = null }
            else session?.let { s -> scope.launch { try { ChecklistStore.delete(s, c.optLong("id")); opened = null; showAppToast(text("حُذف الفحص", "Check deleted")) } catch (e: Exception) { showAppToast(e.localizedMessage ?: text("تعذر الحذف", "Couldn't delete")) } } }
        }))
    }
}

@Composable internal fun ChecklistRow(c: JSONObject, text: (String, String) -> String, onOpen: () -> Unit) {
    val fault = checklistFault(c)
    Surface(onClick = onOpen, shape = RoundedCornerShape(16.dp), color = dialogSurface(), border = BorderStroke(1.dp, (if (fault > 0) Danger else SectionChecklist).copy(alpha = .22f)), shadowElevation = 1.dp) {
        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            MaintenanceCardHeaderIcon(SvgIcons.Checklist, if (fault > 0) Danger else SectionChecklist, 40.dp)
            Column(Modifier.weight(1f).padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(c.optString("title"), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                checklistGroupNames(c).takeIf { it.isNotEmpty() }?.let { Text(it.joinToString(" + "), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SectionChecklist, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                Text("${checklistWhen(c)} · " + (listOf(c.optString("createdBy")) + checklistCrew(c).map { it.name }).filter { it.isNotBlank() }.joinToString("، "), fontSize = 11.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                checklistStopCount(c).takeIf { it > 0 }?.let { Text(text("إيقاف العمل: $it", "Stop work: $it"), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = checklistSeverityColor("stop")) }
                ChecklistCountChips(checklistOk(c), fault, checklistTotal(c))
            }
            if (c.optBoolean("_pending")) Box(Modifier.size(26.dp).clip(CircleShape).background(Muted.copy(alpha = .12f)), contentAlignment = Alignment.Center) { HandoverClockGlyph(if (c.optString("_problem").isNotBlank()) Danger else Muted, 15.dp) }
        }
    }
}

// ───── بدء الفحص: نافذة واحدة بثلاث خطوات مرقّمة ملوّنة — كل الاختيار داخلها، بلا نوافذ فوقها ─────
//  ① نوع الفحص (أخضر)  ② المجموعات (أزرق)  ③ المشاركون اختياري (بنفسجي)
//  الخطوة المكتملة تنطوي إلى سطر «✓ القيمة · تغيير». آخر نوع ومجموعات تُحفظ وتُختار مسبقًا، والمشاركون يبدؤون فارغين
//  مع اقتراح آخر الأسماء بوظائفها.
internal data class ChecklistStart(val kind: ChecklistOption, val groups: List<ChecklistType>, val crew: List<ChecklistCrew>)
internal val StepKindColor = SectionChecklist
internal val StepGroupsColor = Color(0xFF2563EB)
internal val StepCrewColor = Color(0xFF7C3AED)

@Composable internal fun ChecklistStartDialog(library: ChecklistLibrary, kinds: List<ChecklistOption>, roles: List<ChecklistOption>, me: String, text: (String, String) -> String, onDismiss: () -> Unit, onStart: (ChecklistStart) -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("checklist_drafts", android.content.Context.MODE_PRIVATE) }
    val last = remember { runCatching { JSONObject(prefs.getString("last_start:${me.lowercase()}", "{}") ?: "{}") }.getOrDefault(JSONObject()) }
    val groups = library.types.filter { library.partCount(it) > 0 }
    var kind by remember { mutableStateOf(kinds.firstOrNull { it.name == last.optString("kind") }) }
    var otherKind by remember { mutableStateOf(kind == null && last.optString("kind").isNotBlank()) }
    var otherText by remember { mutableStateOf(if (kind == null) last.optString("kind") else "") }
    val picked = remember { mutableStateListOf<String>().apply { last.optJSONArray("groups")?.let { a -> for (i in 0 until a.length()) a.optString(i).takeIf { id -> groups.any { it.id == id } }?.let { add(it) } } } }
    var crew by remember { mutableStateOf<List<ChecklistCrew>>(emptyList()) }
    val recent = remember { last.optJSONArray("crew")?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it) }.map { ChecklistCrew(it.optString("name"), it.optString("role"), it.optString("role_en")) }.filter { it.name.isNotBlank() } } ?: emptyList() }
    val chosenKind = if (otherKind) otherText.trim().takeIf { it.isNotBlank() }?.let { ChecklistOption(it.take(80)) } else kind
    val chosenGroups = groups.filter { it.id in picked }
    val parts = chosenGroups.sumOf { library.partCount(it) }
    // الخطوة المفتوحة: أول خطوة ناقصة؛ وإذا اكتمل كل شيء من آخر مرة تبقى كلها مطوية والموظف يضغط «ابدأ» مباشرة.
    var open by remember { mutableStateOf(if (chosenKind == null) "kind" else if (picked.isEmpty()) "groups" else "") }
    var adding by remember { mutableStateOf(false) }
    var crewName by remember { mutableStateOf("") }
    var crewRole by remember { mutableStateOf(roles.firstOrNull()) }
    fun addCrew(n0: String, r: ChecklistOption?) {
        val n = n0.trim().take(60); val role = r ?: return
        if (n.isBlank() || crew.any { it.name.equals(n, true) } || n.equals(me, true)) return
        crew = crew + ChecklistCrew(CurrentSession.people.firstOrNull { it.equals(n, true) } ?: n, role.name, role.nameEn); crewName = ""; adding = false
    }
    fun start() {
        val k = chosenKind ?: return
        val recentOut = (crew + recent).distinctBy { it.name.lowercase() }.take(6)
        prefs.edit().putString("last_start:${me.lowercase()}", JSONObject().put("kind", k.name).put("groups", JSONArray(picked.toList()))
            .put("crew", JSONArray().apply { recentOut.forEach { put(JSONObject().put("name", it.name).put("role", it.role).put("role_en", it.roleEn)) } }).toString()).apply()
        onStart(ChecklistStart(k, chosenGroups, crew))
    }
    DetailDialogFrame(icon = SvgIcons.Checklist, accent = SectionChecklist, title = text("فحص جديد", "New check"), subtitle = text("ثلاث خطوات — الثالثة اختيارية", "Three steps — the third is optional"), onDismiss = onDismiss,
        footer = {
            Button(onClick = { uiTick(); start() }, Modifier.weight(1f).height(48.dp), enabled = chosenKind != null && picked.isNotEmpty(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = SectionChecklist)) {
                Icon(SvgIcons.Checklist, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                Text(if (picked.isEmpty()) text("ابدأ الفحص", "Start check") else text("ابدأ الفحص · $parts جزء", "Start check · $parts parts"), fontWeight = FontWeight.ExtraBold)
            }
            TextButton(onClick = onDismiss) { Text(text("إلغاء", "Cancel")) }
        }) {
        // ① نوع الفحص
        ChecklistStep(1, StepKindColor, SvgIcons.Checklist, text("نوع الفحص", "Check type"), chosenKind?.label().orEmpty(), open == "kind", text) { open = if (open == "kind") "" else "kind" }
        if (open == "kind") ChecklistStepBody(StepKindColor) {
            (kinds.map { it to false } + (ChecklistOption(text("أخرى", "Other")) to true)).chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (k, isOther) ->
                        val on = if (isOther) otherKind else !otherKind && kind == k
                        ChecklistChoiceTile(k.label(), if (isOther) SvgIcons.Edit else SvgIcons.Checklist, StepKindColor, on, Modifier.weight(1f)) {
                            if (isOther) otherKind = true else { otherKind = false; kind = k; open = if (picked.isEmpty()) "groups" else "" }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (otherKind) OutlinedTextField(otherText, { otherText = it.take(80) }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
                label = { Text(text("اكتب نوع الفحص", "Type the check type"), fontSize = 12.sp) },
                trailingIcon = { if (otherText.isNotBlank()) IconButton(onClick = { open = if (picked.isEmpty()) "groups" else "" }) { Icon(SvgIcons.Check, text("تم", "Done"), tint = StepKindColor) } })
        }
        // ② المجموعات
        ChecklistStep(2, StepGroupsColor, SvgIcons.Layers, text("المجموعات", "Groups"), chosenGroups.joinToString(" + ") { it.label() }, open == "groups", text) { open = if (open == "groups") "" else "groups" }
        if (open == "groups") ChecklistStepBody(StepGroupsColor) {
            if (groups.isEmpty()) ReportEmptyLine(text("لا توجد مجموعات. يضيفها الأدمن من «مركز التحكم ← قوائم الفحص».", "No groups yet. They're added from Control center → Checklists."))
            groups.forEachIndexed { i, g ->
                val on = g.id in picked
                if (i > 0) HorizontalDivider(color = StepGroupsColor.copy(alpha = .12f))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { uiTick(); if (on) picked.remove(g.id) else picked.add(g.id) }.padding(vertical = 8.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(24.dp).clip(RoundedCornerShape(7.dp)).background(if (on) StepGroupsColor else Color.Transparent).border(1.6.dp, if (on) StepGroupsColor else Muted.copy(alpha = .55f), RoundedCornerShape(7.dp)), contentAlignment = Alignment.Center) {
                        if (on) Icon(SvgIcons.Check, null, tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text(g.label(), fontSize = 14.sp, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.SemiBold)
                        Text(text("${library.sectionCount(g)} موقع · ${library.partCount(g)} جزء", "${library.sectionCount(g)} locations · ${library.partCount(g)} parts"), fontSize = 11.sp, color = Muted)
                    }
                }
            }
            if (picked.isNotEmpty()) TextButton(onClick = { open = "" }, Modifier.fillMaxWidth()) { Text(text("تم (${picked.size})", "Done (${picked.size})"), color = StepGroupsColor, fontWeight = FontWeight.Bold) }
        }
        // ③ المشاركون — اختياري
        ChecklistStep(3, StepCrewColor, SvgIcons.Users, text("المشاركون · اختياري", "Crew · optional"), crew.joinToString("، ") { "${it.name} (${it.roleLabel()})" }, open == "crew", text, optional = true) { open = if (open == "crew") "" else "crew" }
        if (open == "crew") ChecklistStepBody(StepCrewColor) {
            crew.forEachIndexed { i, m ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(StepCrewColor.copy(alpha = .08f)).padding(start = 10.dp, end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = StepCrewColor.copy(alpha = .16f), shape = CircleShape) { Text(m.roleLabel(), Modifier.padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StepCrewColor) }
                    Text(m.name, Modifier.weight(1f).padding(horizontal = 8.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    IconButton(onClick = { crew = crew.filterIndexed { j, _ -> j != i } }, modifier = Modifier.size(34.dp)) { Icon(SvgIcons.Close, text("حذف", "Remove"), tint = Danger, modifier = Modifier.size(16.dp)) }
                }
            }
            val quick = recent.filter { r -> crew.none { it.name.equals(r.name, true) } && !r.name.equals(me, true) }.take(4)
            if (quick.isNotEmpty() && !adding) {
                Text(text("آخر المشاركين — اضغط للإضافة", "Recent crew — tap to add"), fontSize = 11.sp, color = Muted)
                quick.chunked(2).forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { r -> ChecklistChoiceTile("${r.name} · ${r.roleLabel()}", SvgIcons.UserPlus, StepCrewColor, false, Modifier.weight(1f)) { crew = crew + r } }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                } }
            }
            if (!adding) OutlinedButton(onClick = { adding = true }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, StepCrewColor.copy(alpha = .45f))) {
                Icon(SvgIcons.UserPlus, null, Modifier.size(17.dp), tint = StepCrewColor); Spacer(Modifier.width(6.dp)); Text(text("إضافة مشارك", "Add crew member"), color = StepCrewColor, fontWeight = FontWeight.SemiBold)
            } else {
                Text(text("الوظيفة", "Job title"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StepCrewColor)
                roles.chunked(2).forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { r -> ChecklistChoiceTile(r.label(), SvgIcons.Badge, StepCrewColor, crewRole == r, Modifier.weight(1f)) { crewRole = r } }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                } }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(crewName, { crewName = it }, Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp), label = { Text(text("الاسم", "Name"), fontSize = 12.sp) })
                    FilledTonalButton(onClick = { addCrew(crewName, crewRole) }, enabled = crewName.isNotBlank() && crewRole != null, shape = RoundedCornerShape(12.dp)) { Text(text("إضافة", "Add")) }
                }
                val suggestions = remember(crewName, crew) { val q = crewName.trim(); if (q.isBlank()) emptyList() else CurrentSession.people.filter { o -> o.contains(q, true) && !o.equals(me, true) && crew.none { it.name.equals(o, true) } }.take(4) }
                if (suggestions.isNotEmpty()) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    suggestions.forEach { o -> AssistChip(onClick = { addCrew(o, crewRole) }, label = { Text(o, fontSize = 12.sp) }) }
                }
            }
        }
    }
}

/** رأس خطوة: رقم ملوّن (✓ عند الاكتمال) + أيقونة + العنوان + القيمة المختارة + «تغيير». */
@Composable internal fun ChecklistStep(n: Int, color: Color, icon: ImageVector, title: String, value: String, open: Boolean, text: (String, String) -> String, optional: Boolean = false, onClick: () -> Unit) {
    val done = value.isNotBlank()
    val shape = RoundedCornerShape(14.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(if (open) color.copy(alpha = .09f) else Color.Transparent).border(1.dp, color.copy(alpha = if (open) .55f else .22f), shape)
        .clickable { uiTick(); onClick() }.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(if (done) color else color.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
            if (done) Icon(SvgIcons.Check, null, tint = Color.White, modifier = Modifier.size(16.dp)) else Text("$n", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = color)
        }
        Icon(icon, null, tint = color, modifier = Modifier.padding(start = 9.dp).size(18.dp))
        Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
            Text(title, fontSize = if (done && !open) 11.sp else 14.sp, fontWeight = FontWeight.Bold, color = if (done && !open) Muted else color)
            if (done && !open) Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            else if (!done && !open && optional) Text(text("لا يوجد", "None"), fontSize = 12.sp, color = Muted)
        }
        Text(if (open) text("إغلاق", "Close") else if (done) text("تغيير", "Change") else text("اختر", "Choose"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable internal fun ChecklistStepBody(color: Color, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = .04f)).padding(horizontal = 8.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
}

/** بلاطة اختيار صغيرة (عمودان): أيقونة SVG + نص، تتلوّن عند الاختيار. */
@Composable internal fun ChecklistChoiceTile(label: String, icon: ImageVector, color: Color, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(modifier.heightIn(min = 44.dp).clip(shape).background(if (selected) color else color.copy(alpha = .07f)).border(1.dp, color.copy(alpha = if (selected) 1f else .25f), shape)
        .clickable { uiTick(); onClick() }.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(if (selected) SvgIcons.Check else icon, null, tint = if (selected) Color.White else color, modifier = Modifier.size(16.dp))
        Text(label, Modifier.padding(start = 7.dp), fontSize = 13.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

// ───── التنفيذ: المواقع مطوية (الاسم الرئيسي فقط) والأجزاء تحتها؛ بحث بالاسم؛ مسودة محفوظة ─────
@Composable internal fun ChecklistRunDialog(template: ChecklistTemplate, start: ChecklistStart, reasons: List<ChecklistOption>, session: Session?, text: (String, String) -> String, onDismiss: () -> Unit, onSubmit: (JSONObject) -> Unit) {
    val ctx = LocalContext.current
    val draftPrefs = remember { ctx.getSharedPreferences("checklist_drafts", android.content.Context.MODE_PRIVATE) }
    val draftKey = "draft_${template.id}"
    // الحالة لكل جزء: status / note / photos — مفتاحها "موقع|جزء"
    val status = remember { mutableStateMapOf<String, String>() }
    val notes = remember { mutableStateMapOf<String, String>() }
    val reason = remember { mutableStateMapOf<String, String>() }   // سبب العطل (مطلوب)
    val otherReason = remember { mutableStateMapOf<String, Boolean>() }
    val severity = remember { mutableStateMapOf<String, String>() } // low / fix / stop
    val photos = remember { mutableStateMapOf<String, List<String>>() }
    val expanded = remember { mutableStateMapOf<String, Boolean>() }
    var query by remember { mutableStateOf("") }
    var confirmExit by remember { mutableStateOf(false) }
    var viewer by remember { mutableStateOf<String?>(null) }
    var target by remember { mutableStateOf("") }
    var uploadStatus by remember { mutableStateOf("") }
    var offlineNotice by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        runCatching { draftPrefs.getString(draftKey, null)?.let { JSONObject(it) } }.getOrNull()?.let { d ->
            d.optJSONObject("status")?.let { o -> o.keys().forEach { k -> status[k] = o.optString(k) } }
            d.optJSONObject("notes")?.let { o -> o.keys().forEach { k -> notes[k] = o.optString(k) } }
            d.optJSONObject("reason")?.let { o -> o.keys().forEach { k -> reason[k] = o.optString(k) } }
            d.optJSONObject("otherReason")?.let { o -> o.keys().forEach { k -> otherReason[k] = o.optBoolean(k) } }
            d.optJSONObject("severity")?.let { o -> o.keys().forEach { k -> severity[k] = o.optString(k) } }
            d.optJSONObject("photos")?.let { o -> o.keys().forEach { k -> photos[k] = (0 until (o.optJSONArray(k)?.length() ?: 0)).map { o.optJSONArray(k)!!.optString(it) } } }
        }
    }
    fun saveDraft() {
        val d = JSONObject().put("status", JSONObject(status.toMap())).put("notes", JSONObject(notes.toMap())).put("reason", JSONObject(reason.toMap())).put("otherReason", JSONObject(otherReason.toMap())).put("severity", JSONObject(severity.toMap())).put("photos", JSONObject().apply { photos.forEach { (k, v) -> put(k, JSONArray(v)) } })
        draftPrefs.edit().putString(draftKey, d.toString()).apply()
    }
    val (openGallery, openCamera) = if (session != null) rememberHandoverPhotoPicker(session, text,
        onAdded = { ref -> photos[target] = (photos[target].orEmpty() + ref).take(4); saveDraft() },
        onReplaced = { old, new -> photos.keys.toList().forEach { k -> photos[k] = photos[k].orEmpty().map { if (it == old) new else it } }; saveDraft() },
        onRemoved = { ref -> photos.keys.toList().forEach { k -> photos[k] = photos[k].orEmpty() - ref }; saveDraft() },
        onStatus = { uploadStatus = it }, onOffline = { offlineNotice = true }) else ({ } to { })
    if (offlineNotice) HandoverOfflineNotice(text) { offlineNotice = false }
    viewer?.let { u -> HandoverPhotoViewer(listOf(u), 0, text, SectionChecklist, onDismiss = { viewer = null }) }
    val total = template.partCount
    // الجزء «منتهٍ» إذا كان يعمل أو «لا ينطبق»، أو معطلًا وسببه مذكور
    fun isDone(k: String) = when (status[k]) { "ok", "na" -> true; "fault" -> reason[k].orEmpty().isNotBlank(); else -> false }
    val keys = template.sections.flatMap { s -> s.parts.map { "${s.id}|${it.id}" } }
    val done = keys.count { isDone(it) }
    val faults = keys.count { status[it] == "fault" }
    val naCount = keys.count { status[it] == "na" }
    val missingReason = keys.count { status[it] == "fault" && reason[it].orEmpty().isBlank() }
    val q = query.trim()
    fun matches(s: ChecklistSection, p: ChecklistPart) = q.isBlank() || s.name.contains(q, true) || s.nameEn.contains(q, true) || p.name.contains(q, true) || p.nameEn.contains(q, true)
    fun finish() {
        val record = JSONObject().put("clientId", UUID.randomUUID().toString()).put("templateId", template.id).put("title", start.kind.label()).put("createdAt", Instant.now().toString())
            .put("groups", JSONArray(start.groups.map { it.label() }))
            .put("crew", JSONArray().apply { start.crew.forEach { put(JSONObject().put("name", it.name).put("role", it.role).put("role_en", it.roleEn)) } })
            .put("sections", JSONArray().apply {
                template.sections.forEach { s -> put(JSONObject().put("id", s.id).put("name", s.name).put("name_en", s.nameEn).put("image", s.image).put("parts", JSONArray().apply {
                    s.parts.forEach { p -> val k = "${s.id}|${p.id}"; val st = status[k].orEmpty()
                        put(JSONObject().put("id", p.id).put("name", p.name).put("name_en", p.nameEn).put("image", p.image).put("status", st).apply {
                            if (st == "fault") { put("reason", reason[k].orEmpty().trim()); put("severity", severity[k] ?: "fix"); put("note", notes[k].orEmpty().trim()); put("photos", JSONArray(photos[k].orEmpty())) }
                        }) }
                })) }
            })
        draftPrefs.edit().remove(draftKey).apply()
        onSubmit(record)
    }
    BackHandler { if (done > 0) confirmExit = true else onDismiss() }
    if (confirmExit) AlertDialog(onDismissRequest = { confirmExit = false }, title = { Text(text("الخروج من الفحص؟", "Leave the check?"), fontWeight = FontWeight.Bold) },
        text = { DialogNoticeHost(); Text(text("ما حددته محفوظ كمسودة في هذا الجهاز، ويرجع عند فتح نفس المجموعات.", "What you marked is kept as a draft on this phone and comes back when you open the same groups.")) },
        confirmButton = { TextButton(onClick = { confirmExit = false; onDismiss() }) { Text(text("خروج", "Leave")) } },
        dismissButton = { TextButton(onClick = { confirmExit = false }) { Text(text("متابعة", "Continue")) } })
    Dialog(onDismissRequest = { if (done > 0) confirmExit = true else onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) { DialogNoticeHost();
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF14532D), SectionChecklist, Color(0xFF22A35A)))).statusBarsPadding()) {
                DetailHeaderDecor(Modifier.matchParentSize())
                Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (done > 0) confirmExit = true else onDismiss() }) { Icon(SvgIcons.Close, text("إغلاق", "Close"), tint = Color.White) }
                        Column(Modifier.weight(1f)) {
                            Text(start.kind.label(), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(start.groups.joinToString(" + ") { it.label() }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = .92f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(text("$done من $total · معطل $faults", "$done of $total · faulty $faults") + if (naCount > 0) text(" · لا ينطبق $naCount", " · N/A $naCount") else "", fontSize = 11.sp, color = Color.White.copy(alpha = .88f))
                        }
                    }
                    LinearProgressIndicator(progress = { if (total == 0) 0f else done / total.toFloat() }, Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp).height(5.dp).clip(CircleShape), color = Color.White, trackColor = Color.White.copy(alpha = .25f))
                }
            }
            val runScrollState=rememberScrollState();val runScrollFocus=remember{FocusRequester()};val runScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(runScrollFocus)};Column(Modifier.weight(1f).fillMaxWidth().focusRequester(runScrollFocus).focusable().windowsSmoothScroll(runScrollState,runScrollScope).verticalScroll(runScrollState).padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp),
                    placeholder = { Text(text("ابحث عن موقع أو جزء", "Search a location or part"), fontSize = 13.sp) }, leadingIcon = { Icon(SvgIcons.Search, null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = { if (query.isNotBlank()) IconButton(onClick = { query = "" }) { Icon(SvgIcons.Close, null, modifier = Modifier.size(18.dp)) } })
                if (uploadStatus.isNotBlank()) Text(uploadStatus, fontSize = 12.sp, color = Danger)
                template.sections.forEachIndexed { si, s ->
                    val shown = s.parts.filter { matches(s, it) }
                    if (shown.isEmpty()) return@forEachIndexed
                    val sDone = s.parts.count { isDone("${s.id}|${it.id}") }
                    val sFault = s.parts.count { status["${s.id}|${it.id}"] == "fault" }
                    val open = q.isNotBlank() || expanded[s.id] == true
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = dialogSurface(), border = BorderStroke(1.dp, (if (sFault > 0) Danger else SectionChecklist).copy(alpha = .22f)), shadowElevation = 1.dp) {
                        Column {
                            // الاسم الرئيسي (الموقع) — لمسه يفتح الأجزاء
                            Row(Modifier.fillMaxWidth().clickable { uiTick(); expanded[s.id] = !open }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(30.dp).clip(CircleShape).background(if (sDone == s.parts.size) (if (sFault > 0) Danger else Success) else SectionChecklist), contentAlignment = Alignment.Center) {
                                    if (sDone == s.parts.size) Icon(if (sFault > 0) SvgIcons.Alert else SvgIcons.Check, null, tint = Color.White, modifier = Modifier.size(17.dp))
                                    else Text("${si + 1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                if (s.image.isNotBlank()) Box(Modifier.padding(start = 8.dp)) { ChecklistPartImage(s.image, 46.dp) { viewer = it } }
                                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                    Text(s.label(), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(text("$sDone من ${s.parts.size}" + if (sFault > 0) " · معطل $sFault" else "", "$sDone of ${s.parts.size}" + if (sFault > 0) " · faulty $sFault" else ""), fontSize = 11.sp, color = if (sFault > 0) Danger else Muted)
                                }
                                Icon(if (open) SvgIcons.ChevronUp else SvgIcons.ChevronDown, null, tint = SectionChecklist)
                            }
                            if (open) {
                                HorizontalDivider(color = SectionChecklist.copy(alpha = .12f))
                                if (sDone < s.parts.size && q.isBlank()) TextButton(onClick = { uiTick(); s.parts.forEach { p -> val k = "${s.id}|${p.id}"; if (status[k].isNullOrBlank()) status[k] = "ok" }; saveDraft() }, modifier = Modifier.padding(horizontal = 6.dp)) {
                                    Icon(SvgIcons.CheckDouble, null, tint = Success, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(5.dp)); Text(text("الباقي كله يعمل", "Mark the rest OK"), color = Success, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                shown.forEachIndexed { pi, p ->
                                    val k = "${s.id}|${p.id}"; val st = status[k].orEmpty()
                                    if (pi > 0) HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = SectionChecklist.copy(alpha = .08f))
                                    Column(Modifier.fillMaxWidth().background(if (st == "fault") Danger.copy(alpha = .05f) else Color.Transparent).padding(horizontal = 12.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            ChecklistPartImage(p.image) { viewer = it }
                                            Text(p.label(), Modifier.weight(1f).padding(horizontal = 10.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp)
                                            ChecklistStatusBox(st == "ok", Success, SvgIcons.Check, text("يعمل", "OK"), 36.dp) { status[k] = if (st == "ok") "" else "ok"; saveDraft() }
                                            Spacer(Modifier.width(6.dp))
                                            ChecklistStatusBox(st == "fault", Danger, SvgIcons.Alert, text("معطل", "Faulty"), 36.dp) { status[k] = if (st == "fault") "" else "fault"; saveDraft() }
                                            Spacer(Modifier.width(6.dp))
                                            // لا ينطبق: المعدة غير موجودة حاليًا — يُنهي الجزء بلا سبب ولا خطورة ولا صور
                                            ChecklistStatusBox(st == "na", ChecklistNaColor, SvgIcons.Block, text("لا ينطبق", "N/A"), 36.dp) { status[k] = if (st == "na") "" else "na"; saveDraft() }
                                        }
                                        if (st == "fault") {
                                            // السبب (مطلوب) + الخطورة
                                            Text(text("سبب العطل", "Fault reason"), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = if (reason[k].orEmpty().isBlank()) Danger else MaterialTheme.colorScheme.onSurface)
                                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                reasons.forEach { r -> val on = otherReason[k] != true && reason[k] == r.label()
                                                    FilterChip(on, { uiTick(); otherReason[k] = false; reason[k] = if (on) "" else r.label(); saveDraft() }, label = { Text(r.label(), fontSize = 12.sp, maxLines = 1) }) }
                                                FilterChip(otherReason[k] == true, { uiTick(); otherReason[k] = otherReason[k] != true; reason[k] = ""; saveDraft() }, label = { Text(text("أخرى (اكتب)", "Other (type)"), fontSize = 12.sp) })
                                            }
                                            if (otherReason[k] == true) OutlinedTextField(reason[k].orEmpty(), { reason[k] = it.take(80); saveDraft() }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), label = { Text(text("اكتب السبب", "Type the reason"), fontSize = 12.sp) })
                                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text(text("الخطورة:", "Severity:"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                ChecklistSeverities.forEach { sv -> val on = (severity[k] ?: "fix") == sv; val col = checklistSeverityColor(sv)
                                                    FilterChip(on, { uiTick(); severity[k] = sv; saveDraft() }, label = { Text(checklistSeverityLabel(sv), fontSize = 11.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal) },
                                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = col, selectedLabelColor = Color.White, labelColor = col)) }
                                            }
                                            OutlinedTextField(notes[k].orEmpty(), { notes[k] = it.take(500); saveDraft() }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = 2, maxLines = 4,
                                                placeholder = { Text(text("تفاصيل العطل (اختياري)", "Fault details (optional)"), fontSize = 12.sp) })
                                            HandoverPhotoStrip(photos[k].orEmpty(), text, editable = session != null, onRemove = { r -> photos[k] = photos[k].orEmpty() - r; saveDraft() },
                                                onGallery = { target = k; openGallery() }, onCamera = { target = k; openCamera() }, accent = SectionChecklist)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Surface(shadowElevation = 10.dp, color = MaterialTheme.colorScheme.surface) {
                Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (missingReason > 0) text("اذكر سبب العطل ($missingReason)", "Give the fault reason ($missingReason)") else if (done < total) text("باقي ${total - done} جزء", "${total - done} parts left") else text("اكتمل الفحص", "Check complete"), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = if (done < total) Warning else Success)
                        Text(text("يعمل ${keys.count { status[it] == "ok" }} · معطل $faults", "OK ${keys.count { status[it] == "ok" }} · faulty $faults") + if (naCount > 0) text(" · لا ينطبق $naCount", " · N/A $naCount") else "", fontSize = 11.sp, color = Muted)
                    }
                    Button(onClick = { uiTick(); finish() }, enabled = total > 0 && done == total, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = SectionChecklist)) {
                        Icon(SvgIcons.Save, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(text("حفظ الفحص", "Save check"), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// ───── التفاصيل: كل موقع قسم مرقّم، والأجزاء تحته؛ المعطل بتفاصيله وصوره؛ PDF ─────
@Composable internal fun ChecklistDetailsDialog(c: JSONObject, text: (String, String) -> String, onDismiss: () -> Unit, onDelete: (() -> Unit)? = null) {
    val ctx = LocalContext.current
    var viewer by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var onlyFaults by remember { mutableStateOf(false) }
    viewer?.let { u -> HandoverPhotoViewer(listOf(u), 0, text, SectionChecklist, onDismiss = { viewer = null }) }
    if (confirmDelete) AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text(text("حذف الفحص؟", "Delete this check?"), fontWeight = FontWeight.Bold) },
        text = { DialogNoticeHost(); Text(text("لا يمكن التراجع عن الحذف.", "This can't be undone.")) },
        confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete?.invoke() }) { Text(text("حذف", "Delete"), color = Danger) } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(text("إلغاء", "Cancel")) } })
    val fault = checklistFault(c)
    DetailDialogFrame(icon = SvgIcons.Checklist, accent = if (fault > 0) Color(0xFFB91C1C) else SectionChecklist, title = c.optString("title"),
        subtitle = "${checklistWhen(c)} · ${c.optString("createdBy")}", onDismiss = onDismiss,
        headerExtra = { ChecklistCountChips(checklistOk(c), fault, checklistTotal(c)) },
        footer = {
            Button(onClick = { uiTick(); printHtmlReport(ctx, buildChecklistHtml(c, appEnglish), "checklist-${c.optString("createdAt").take(10)}") { showAppToast(it) } },
                Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = SectionChecklist)) {
                Icon(SvgIcons.Document, null, Modifier.size(17.dp)); Spacer(Modifier.width(5.dp)); Text("PDF", fontWeight = FontWeight.Bold)
            }
            if (onDelete != null) IconButton(onClick = { confirmDelete = true }) { Icon(SvgIcons.Trash, text("حذف", "Delete"), tint = Danger) }
            TextButton(onClick = onDismiss) { Text(text("إغلاق", "Close")) }
        }) {
        checklistGroupNames(c).takeIf { it.isNotEmpty() }?.let { Text(text("المجموعات: ", "Groups: ") + it.joinToString(" + "), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SectionChecklist) }
        val crew = checklistCrew(c)
        if (crew.isNotEmpty()) Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(text("المشاركون", "Crew"), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Muted)
            (listOf(ChecklistCrew(c.optString("createdBy"), text("المنفّذ", "Checked by"))) + crew).forEach { m ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = SectionChecklist.copy(alpha = .14f), shape = CircleShape) { Text(m.roleLabel(), Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SectionChecklist) }
                    Text(m.name, Modifier.padding(horizontal = 8.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (c.optBoolean("_pending")) Text(if (c.optString("_problem").isNotBlank()) c.optString("_problem") else text("بانتظار الرفع — يُرسل تلقائيًا عند الاتصال", "Waiting to upload — sends automatically when online"), fontSize = 12.sp, color = if (c.optString("_problem").isNotBlank()) Danger else Muted)
        if (fault > 0) Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text("المعطل فقط", "Faults only"), Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Danger)
            Switch(onlyFaults, { onlyFaults = it })
        }
        val secs = c.optJSONArray("sections") ?: JSONArray()
        var no = 1
        for (i in 0 until secs.length()) {
            val s = secs.optJSONObject(i) ?: continue
            val parts = (0 until (s.optJSONArray("parts")?.length() ?: 0)).mapNotNull { s.optJSONArray("parts")?.optJSONObject(it) }.filter { !onlyFaults || it.optString("status") == "fault" }
            if (parts.isEmpty()) continue
            val sFault = parts.count { it.optString("status") == "fault" }
            OrderSection(if (appEnglish) s.optString("name_en").ifBlank { s.optString("name") } else s.optString("name"), if (sFault > 0) Danger else SectionChecklist, icon = SvgIcons.Checklist, number = no++) {
                s.optString("image").takeIf { it.isNotBlank() }?.let { img -> Box(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)).clickable { viewer = img }) { HandoverThumb(img, Modifier.fillMaxSize(), ContentScale.Crop, maxPx = 900) } }
                parts.forEachIndexed { pi, p ->
                    if (pi > 0) HorizontalDivider(color = SectionChecklist.copy(alpha = .08f))
                    val st = p.optString("status")
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        ChecklistPartImage(p.optString("image"), 40.dp) { viewer = it }
                        Text(if (appEnglish) p.optString("name_en").ifBlank { p.optString("name") } else p.optString("name"), Modifier.weight(1f).padding(horizontal = 9.dp), fontSize = 13.sp)
                        when (st) { "ok" -> HandoverPill(SvgIcons.CheckCircle, text("يعمل", "OK"), Success); "fault" -> HandoverPill(SvgIcons.Alert, text("معطل", "Faulty"), Danger); "na" -> HandoverPill(SvgIcons.Block, text("لا ينطبق", "N/A"), ChecklistNaColor); else -> HandoverPill(SvgIcons.Hourglass, text("لم يُفحص", "Not checked"), Warning) }
                    }
                    if (st == "fault") {
                        val sv = p.optString("severity").ifBlank { "fix" }
                        Row(Modifier.padding(start = 49.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            p.optString("reason").takeIf { it.isNotBlank() }?.let { Text(text("السبب: ", "Reason: ") + it, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Danger) }
                            Surface(color = checklistSeverityColor(sv), shape = CircleShape) { Text(checklistSeverityLabel(sv), Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                        }
                        p.optString("note").takeIf { it.isNotBlank() }?.let { Text(it, Modifier.padding(start = 49.dp), fontSize = 12.sp, color = Danger, lineHeight = 17.sp) }
                        val shots = (0 until (p.optJSONArray("photos")?.length() ?: 0)).mapNotNull { p.optJSONArray("photos")?.optString(it)?.takeIf { u -> u.isNotBlank() } }
                        if (shots.isNotEmpty()) Box(Modifier.padding(start = 49.dp)) { HandoverPhotoStrip(shots, text, accent = SectionChecklist) }
                    }
                }
            }
        }
    }
}

// ───── بطاقة ملخص الفحص داخل التسليم ─────
@Composable internal fun ChecklistAttachCard(ref: JSONObject, text: (String, String) -> String, onRemove: (() -> Unit)? = null) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var opened by remember { mutableStateOf<JSONObject?>(null) }
    val fault = ref.optInt("fault")
    Surface(onClick = { scope.launch { opened = ChecklistStore.findByClientId(ctx, CurrentSession.value, ref.optString("clientId")) ?: run { showAppToast(text("تعذر فتح الفحص الآن", "Couldn't open the check now")); null } } },
        shape = RoundedCornerShape(14.dp), color = (if (fault > 0) Danger else SectionChecklist).copy(alpha = .07f), border = BorderStroke(1.dp, (if (fault > 0) Danger else SectionChecklist).copy(alpha = .3f))) {
        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            MaintenanceCardHeaderIcon(SvgIcons.Checklist, if (fault > 0) Danger else SectionChecklist, 36.dp)
            Column(Modifier.weight(1f).padding(horizontal = 9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(ref.optString("title"), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                ref.optString("groups").takeIf { it.isNotBlank() }?.let { Text(it, fontSize = 11.sp, color = SectionChecklist, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                ref.optInt("stop").takeIf { it > 0 }?.let { Text(text("إيقاف العمل: $it", "Stop work: $it"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = checklistSeverityColor("stop")) }
                ChecklistCountChips(ref.optInt("ok"), fault, ref.optInt("total"))
            }
            if (onRemove != null) IconButton(onClick = onRemove) { Icon(SvgIcons.Close, text("إزالة", "Remove"), tint = Muted, modifier = Modifier.size(18.dp)) }
            else Icon(SvgIcons.ChevronLeft, null, tint = Muted)
        }
    }
    opened?.let { c -> ChecklistDetailsDialog(c, text, onDismiss = { opened = null }) }
}

/** اختيار فحص من فحوصاتي لإرفاقه بالتسليم (الأحدث أولًا، آخر 7 أيام). */
@Composable internal fun ChecklistAttachPicker(me: String, exclude: Set<String>, text: (String, String) -> String, onDismiss: () -> Unit, onPick: (JSONObject) -> Unit) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { ChecklistStore.restore(ctx); ChecklistStore.refresh(ctx, CurrentSession.value) }
    val rev = ChecklistStore.revision
    val since = System.currentTimeMillis() - 7L * 24 * 3_600_000L
    val mine = remember(rev, ChecklistStore.server) { ChecklistStore.all(ctx, me).filter { sameUserName(it.optString("createdBy"), me) && checklistMillis(it) >= since && it.optString("clientId") !in exclude } }
    DetailDialogFrame(icon = SvgIcons.Checklist, accent = SectionChecklist, title = text("إرفاق فحص", "Attach a check"), subtitle = text("فحوصاتك في آخر 7 أيام", "Your checks in the last 7 days"), onDismiss = onDismiss,
        footer = { TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text(text("إلغاء", "Cancel")) } }) {
        if (mine.isEmpty()) ReportEmptyLine(if (ChecklistStore.loading) text("جارٍ التحميل…", "Loading…") else text("لا توجد فحوصات لك مؤخرًا. أنشئها من «الصيانة ← قائمة الفحص».", "No recent checks. Create one in Maintenance → Checklists."))
        mine.forEach { c -> ChecklistRow(c, text) { uiTick(); onPick(checklistRef(c)) } }
    }
}
