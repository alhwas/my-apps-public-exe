package com.athir.androidplus
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject


/*
 * 1.0.175: «الإدارة ← قوائم الفحص» — للأدمن فقط. ثلاثة أقسام:
 *  • «المجموعات»: الماست والكراون، البي أو بي والكومي، مضخات الطين… كل مجموعة تختار أجزاءها بعلامة صح،
 *    وكل جزء في مجموعة واحدة فقط (اختياره في مجموعة ينقله من غيرها) — فلا يُفحص جزء مرتين.
 *  • «المواقع والأجزاء»: كل موقع بملحقاته يُعرَّف مرة واحدة (الاسم بالعربية والإنجليزية + صورة + ترتيب + حذف).
 *  • «الخيارات»: أنواع الفحص (مسمى العمل)، وظائف المشاركين، أسباب العطل.
 */
@Composable internal fun ChecklistTemplatesScreen(config: JSONObject, session: Session, text: (String, String) -> String, onDismiss: () -> Unit, onSave: (JSONObject) -> Unit) {
    var lib by remember(config) { mutableStateOf(configChecklistLibrary(config)) }
    var mode by remember { mutableIntStateOf(0) } // 0 = المجموعات، 1 = المواقع والأجزاء، 2 = الخيارات
    var kinds by remember(config) { mutableStateOf(configChecklistOptions(config, CHECKLIST_KINDS, DefaultChecklistKinds)) }
    var roles by remember(config) { mutableStateOf(configChecklistOptions(config, CHECKLIST_ROLES, DefaultChecklistRoles)) }
    var reasons by remember(config) { mutableStateOf(configChecklistOptions(config, CHECKLIST_REASONS, DefaultChecklistFaultReasons)) }
    var selected by remember(config) { mutableStateOf(lib.types.firstOrNull()?.id.orEmpty()) }
    val expanded = remember { mutableStateMapOf<String, Boolean>() }
    var query by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var viewer by remember { mutableStateOf<String?>(null) }
    var target by remember { mutableStateOf("") } // "sectionId|partId"
    var confirmDeleteType by remember { mutableStateOf(false) }
    // الحفظ يرفع بنفسه أي صورة لم تُرفع بعد (مع رسالة السبب الحقيقي عند الفشل)، ورابط صورة بديل للرفع.
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var linkTarget by remember { mutableStateOf("") }
    var linkText by remember { mutableStateOf("") }
    var linkChecking by remember { mutableStateOf(false) }
    var linkError by remember(linkTarget, linkText) { mutableStateOf("") }
    val ti = lib.types.indexOfFirst { it.id == selected }.takeIf { it >= 0 } ?: 0
    val type = lib.types.getOrNull(ti)
    fun setType(t: ChecklistType) { lib = lib.copy(types = lib.types.toMutableList().also { it[ti] = t }) }
    fun setSections(list: List<ChecklistSection>) { lib = lib.copy(sections = list) }
    fun setPartImage(key: String, image: String) {
        val (sid, pid) = key.split("|").let { it.getOrElse(0) { "" } to it.getOrElse(1) { "" } }
        setSections(lib.sections.map { s -> if (s.id != sid) s else if (pid.isBlank()) s.copy(image = image) else s.copy(parts = s.parts.map { p -> if (p.id == pid) p.copy(image = image) else p }) })
    }
    /** يستبدل مرجع صورة (موقع أو جزء) في المكتبة — بعد الرفع أو عند الحذف. */
    fun swapImage(old: String, new: String) {
        setSections(lib.sections.map { s -> s.copy(image = if (s.image == old) new else s.image, parts = s.parts.map { p -> if (p.image == old) p.copy(image = new) else p }) })
    }
    val (openGallery, openCamera) = rememberHandoverPhotoPicker(session, text,
        onAdded = { ref -> setPartImage(target, ref) },
        onReplaced = { old, new -> swapImage(old, new) },
        onRemoved = { ref -> swapImage(ref, "") },
        onStatus = { status = it },
        onOffline = { status = text("الصورة محفوظة في الجهاز وستُرفع عند الحفظ.", "The photo is kept on the phone and uploads when you save.") })
    viewer?.let { u -> HandoverPhotoViewer(listOf(u), 0, text, SectionChecklist, onDismiss = { viewer = null }) }
    if (linkTarget.isNotBlank()) {
        val valid = Regex("^https://\\S{6,2000}$").matches(linkText.trim())
        AlertDialog(onDismissRequest = { linkTarget = "" }, title = { Text(text("رابط صورة", "Image link"), fontWeight = FontWeight.Bold) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { DialogNoticeHost();
                Text(text("الصق رابط صورة مباشر يبدأ بـ https://", "Paste a direct image link starting with https://"), fontSize = 12.sp, color = Muted)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(linkText, { linkText = it.take(2000) }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), placeholder = { Text("https://…") }, isError = linkText.isNotBlank() && !valid)
                }
                if (linkError.isNotBlank()) Text(linkError, fontSize = 12.sp, color = Danger)
                if (valid) Box(Modifier.size(width = 120.dp, height = 90.dp).clip(RoundedCornerShape(12.dp))) { HandoverThumb(linkText.trim(), Modifier.fillMaxSize(), ContentScale.Crop, maxPx = 400) }
            } },
            confirmButton = { TextButton(onClick = {
                val link = linkText.trim(); val key = linkTarget; linkChecking = true
                scope.launch {
                    // الرابط يجب أن يفتح كصورة مباشرة؛ وعند «حفظ» يُنسخ إلى خدمة الصور ليظهر في كل الأجهزة.
                    val ok = ImageCache.load(link, 256) != null; linkChecking = false
                    if (ok) { setPartImage(key, link); linkTarget = "" } else linkError = text("هذا الرابط لا يفتح كصورة مباشرة (قد يكون صفحة أو رابطًا خاصًا). انسخ «عنوان الصورة» نفسه، أو أضفها من الاستوديو.", "This link doesn't open as a direct image (it may be a page or a private link). Copy the image address itself, or add it from the gallery.")
                }
            }, enabled = valid && !linkChecking) { Text(if (linkChecking) text("جارٍ التحقق…", "Checking…") else text("استخدام الرابط", "Use link")) } },
            dismissButton = { TextButton(onClick = { linkTarget = "" }) { Text(text("إلغاء", "Cancel")) } })
    }
    if (confirmDeleteType && type != null) AlertDialog(onDismissRequest = { confirmDeleteType = false }, title = { Text(text("حذف المجموعة؟", "Delete this group?"), fontWeight = FontWeight.Bold) },
        text = { DialogNoticeHost(); Text(text("«${type.name}» فقط. المواقع والأجزاء تبقى في المكتبة، والفحوصات السابقة تبقى كما هي.", "Only “${type.name}”. Locations and parts stay in the library, and past checks stay as they are.")) },
        confirmButton = { TextButton(onClick = { confirmDeleteType = false; lib = lib.copy(types = lib.types.filter { it.id != type.id }); selected = lib.types.firstOrNull()?.id.orEmpty() }) { Text(text("حذف", "Delete"), color = Danger) } },
        dismissButton = { TextButton(onClick = { confirmDeleteType = false }) { Text(text("إلغاء", "Cancel")) } })
    val q = query.trim()
    fun sectionHit(s: ChecklistSection) = q.isBlank() || s.name.contains(q, true) || s.nameEn.contains(q, true) || s.parts.any { it.name.contains(q, true) || it.nameEn.contains(q, true) }
    fun partHit(s: ChecklistSection, p: ChecklistPart) = q.isBlank() || s.name.contains(q, true) || s.nameEn.contains(q, true) || p.name.contains(q, true) || p.nameEn.contains(q, true)
    Box(Modifier.fillMaxSize()) {
        DiamondPatternBackground(dark = isDarkUi(), modifier = Modifier.matchParentSize())
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val headerShape = RoundedCornerShape(20.dp)
            Row(Modifier.fillMaxWidth().shadow(7.dp, headerShape, ambientColor = SectionChecklist.copy(alpha = .2f), spotColor = SectionChecklist.copy(alpha = .3f)).clip(headerShape)
                .background(Brush.linearGradient(listOf(Color(0xFF14532D), SectionChecklist))).border(1.dp, Color.White.copy(alpha = .3f), headerShape).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .2f)), contentAlignment = Alignment.Center) { Icon(SvgIcons.Checklist, null, tint = Color.White) }
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(text("قوائم الفحص", "Checklists"), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(text("مجموعات · مواقع وأجزاء · خيارات", "Groups · locations & parts · options"), fontSize = 11.sp, color = Color.White.copy(alpha = .86f), maxLines = 1)
                }
                IconButton(onClick = onDismiss) { Icon(SvgIcons.Close, text("رجوع", "Back"), tint = Color.White) }
                Button(onClick = {
                    scope.launch {
                        saving = true
                        // 1.0.176: الصور المحلية تُرفع، والروابط الخارجية تُنسخ إلى خدمة الصور — بعض الروابط (واتساب، فيسبوك،
                        // جوجل درايف، صفحات لا صور) تفتح في جهاز من أضافها فقط أو تنتهي صلاحيتها، فلا تظهر في الأجهزة الأخرى.
                        val locals = lib.sections.flatMap { s -> s.parts.map { it.image } + s.image }.filter { it.startsWith(HANDOVER_LOCAL_PREFIX) || checklistExternalLink(it) }.distinct()
                        for ((i, ref) in locals.withIndex()) {
                            status = text("جارٍ رفع الصور (${i + 1} من ${locals.size})…", "Uploading photos (${i + 1} of ${locals.size})…")
                            try {
                                val file = android.net.Uri.fromFile(if (ref.startsWith(HANDOVER_LOCAL_PREFIX)) handoverLocalFile(ctx, ref) else
                                    ImageCache.originalFile(ref) ?: throw IllegalStateException(text("رابط صورة لا يفتح كصورة مباشرة (${checklistImageOwner(lib, ref)}) — احذفه أو أضف الصورة من الاستوديو", "An image link doesn't open as a direct image (${checklistImageOwner(lib, ref)}) — remove it or add the photo from the gallery")))
                                val url = uploadMaintenanceImageToImgBB(ctx, file, session)
                                ImageCache.saveUploaded(url, ctx, file)
                                swapImage(ref, url)
                            } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                            catch (e: Exception) {
                                status = text("تعذر حفظ صورة: ", "Photo failed: ") + (e.localizedMessage ?: text("تحقق من الإنترنت", "check the connection")) + text(" — أعد المحاولة أو استخدم رابطًا.", " — try again or use a link.")
                                saving = false; return@launch
                            }
                        }
                        status = ""; saving = false
                        onSave(checklistLibraryPut(JSONObject(config.toString()), lib).let { c -> checklistOptionsPut(c, CHECKLIST_KINDS, kinds); checklistOptionsPut(c, CHECKLIST_ROLES, roles); checklistOptionsPut(c, CHECKLIST_REASONS, reasons) })
                    }
                }, enabled = !saving, shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = SectionChecklist), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                    if (saving) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = SectionChecklist) else Icon(SvgIcons.Save, null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp)); Text(text("حفظ", "Save"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            // القسمان: أنواع الفحص | المواقع والأجزاء
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SectionChecklist.copy(alpha = .1f)).padding(3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                listOf(text("المجموعات", "Groups") to 0, text("المواقع والأجزاء", "Locations & parts") to 1, text("الخيارات", "Options") to 2).forEach { (label, m) ->
                    val on = mode == m
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(if (on) SectionChecklist else Color.Transparent).clickable { mode = m }.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (on) Color.White else SectionChecklist)
                    }
                }
            }
            if (mode == 0) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                lib.types.forEach { t -> FilterChip(t.id == selected, { selected = t.id }, label = { Text(t.name.ifBlank { text("مجموعة جديدة", "New group") }, fontSize = 12.sp, maxLines = 1) }) }
                AssistChip(onClick = { val t = ChecklistType(newChecklistId("group"), ""); lib = lib.copy(types = lib.types + t); selected = t.id }, label = { Text(text("مجموعة", "Group"), fontSize = 12.sp) }, leadingIcon = { Icon(SvgIcons.Plus, null, Modifier.size(16.dp), tint = SectionChecklist) })
            }
            if (status.isNotBlank()) Text(status, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Warning)
            val tplScrollState=rememberScrollState();val tplScrollFocus=remember{FocusRequester()};val tplScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(tplScrollFocus)};Column(Modifier.weight(1f).fillMaxWidth().focusRequester(tplScrollFocus).focusable().windowsSmoothScroll(tplScrollState,tplScrollScope).verticalScroll(tplScrollState), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val search: @Composable () -> Unit = {
                    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp),
                        placeholder = { Text(text("ابحث عن موقع أو جزء", "Search a location or part"), fontSize = 13.sp) }, leadingIcon = { Icon(SvgIcons.Search, null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = { if (query.isNotBlank()) IconButton(onClick = { query = "" }) { Icon(SvgIcons.Close, null, modifier = Modifier.size(18.dp)) } })
                }
                if (mode == 0) {
                    // ───── المجموعات: كل مجموعة تختار أجزاءها من المكتبة ─────
                    if (type == null) { ReportEmptyLine(text("لا توجد مجموعات. أضف واحدة من «＋ مجموعة».", "No groups. Add one with “+ Group”.")); return@Column }
                    val picked = type.picks.toSet()
                    // الجزء في مجموعة واحدة فقط: اختياره هنا ينقله من أي مجموعة أخرى — فلا يُفحص مرتين.
                    fun pick(keys: List<String>, on: Boolean) { lib = lib.copy(types = lib.types.map { t ->
                        if (t.id == type.id) t.copy(picks = if (on) (t.picks + keys).distinct() else t.picks - keys.toSet()) else if (on) t.copy(picks = t.picks - keys.toSet()) else t }) }
                    fun owner(key: String) = lib.types.firstOrNull { it.id != type.id && key in it.picks }
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = dialogSurface(), shadowElevation = 1.dp) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text("المجموعة", "Group"), Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SectionChecklist)
                                val n = lib.partCount(type)
                                Text(text("$n جزء مختار", "$n parts picked"), fontSize = 11.sp, color = Muted)
                                IconButton(onClick = { confirmDeleteType = true }, modifier = Modifier.size(32.dp)) { Icon(SvgIcons.Trash, text("حذف المجموعة", "Delete group"), tint = Danger, modifier = Modifier.size(18.dp)) }
                            }
                            OutlinedTextField(type.name, { setType(type.copy(name = it.take(120))) }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), label = { Text(text("الاسم بالعربية", "Arabic name"), fontSize = 11.sp) })
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                OutlinedTextField(type.nameEn, { setType(type.copy(nameEn = it.take(120))) }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), label = { Text(text("بالإنجليزية · English", "English name"), fontSize = 11.sp) })
                            }
                            Text(text("ضع علامة على الأجزاء التي تشملها هذه المجموعة. كل جزء في مجموعة واحدة فقط حتى لا يُفحص مرتين؛ اختيار جزء من مجموعة أخرى ينقله إلى هنا.", "Tick the parts this group covers. Each part is in one group only so it isn't checked twice; ticking a part from another group moves it here."), fontSize = 11.sp, color = Muted)
                            val repeated = type.picks.count { k -> lib.types.any { it.id != type.id && k in it.picks } }
                            if (repeated > 0) Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text("$repeated جزء مكرر في مجموعة أخرى", "$repeated parts repeated in another group"), Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Danger)
                                TextButton(onClick = { val mine = type.picks.toSet(); lib = lib.copy(types = lib.types.map { t -> if (t.id == type.id) t else t.copy(picks = t.picks.filter { it !in mine }) }) }) { Text(text("أبقِها هنا فقط", "Keep them here only"), fontSize = 12.sp, color = Danger) }
                            }
                        }
                    }
                    search()
                    lib.sections.forEachIndexed { si, s ->
                        if (!sectionHit(s) || s.parts.isEmpty()) return@forEachIndexed
                        val open = q.isNotBlank() || expanded["t:${s.id}"] == true
                        val keys = s.parts.map { checklistPick(s.id, it.id) }
                        val on = keys.count { it in picked }
                        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = dialogSurface(), border = BorderStroke(1.dp, SectionChecklist.copy(alpha = if (on > 0) .45f else .2f)), shadowElevation = 1.dp) {
                            Column {
                                Row(Modifier.fillMaxWidth().clickable { expanded["t:${s.id}"] = !open }.padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    TriStateCheckbox(when (on) { 0 -> ToggleableState.Off; keys.size -> ToggleableState.On; else -> ToggleableState.Indeterminate },
                                        onClick = { pick(keys, on != keys.size) },
                                        colors = CheckboxDefaults.colors(checkedColor = SectionChecklist))
                                    if (s.image.isNotBlank()) ChecklistPartImage(s.image, 40.dp) { viewer = it }
                                    Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                                        Text(s.name, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(text("$on من ${keys.size} مختار", "$on of ${keys.size} picked"), fontSize = 11.sp, color = if (on > 0) SectionChecklist else Muted)
                                    }
                                    Icon(if (open) SvgIcons.ChevronUp else SvgIcons.ChevronDown, if (open) text("طي", "Collapse") else text("فتح", "Expand"), tint = Color.White, modifier = Modifier.padding(start = 4.dp).size(26.dp).clip(CircleShape).background(SectionChecklist).padding(2.dp))
                                }
                                if (open) Column(Modifier.padding(horizontal = 8.dp).padding(bottom = 8.dp)) {
                                    s.parts.forEachIndexed { pi, p ->
                                        if (!partHit(s, p)) return@forEachIndexed
                                        val key = checklistPick(s.id, p.id)
                                        if (pi > 0) HorizontalDivider(color = SectionChecklist.copy(alpha = .08f))
                                        val other = owner(key)
                                        Row(Modifier.fillMaxWidth().clickable { pick(listOf(key), key !in picked) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(key in picked, { pick(listOf(key), it) }, colors = CheckboxDefaults.colors(checkedColor = SectionChecklist))
                                            ChecklistPartImage(p.image, 40.dp) { viewer = it }
                                            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                                                Text(p.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                if (p.nameEn.isNotBlank()) Text(p.nameEn, fontSize = 11.sp, color = Muted, maxLines = 1)
                                                // مكرر في مجموعتين: ينبّه، والضغط ينقله لهذا النوع فقط
                                                if (other != null) Text(if (key in picked) text("مكرر — موجود أيضًا في «${other.label()}»", "Repeated — also in “${other.label()}”") else text("في «${other.label()}» — اختياره ينقله هنا", "In “${other.label()}” — ticking moves it here"),
                                                    fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (key in picked) Danger else Warning, maxLines = 2)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    TextButton(onClick = { mode = 1 }, Modifier.fillMaxWidth()) { Text(text("موقع أو جزء غير موجود؟ أضفه من «المواقع والأجزاء»", "Missing a location or part? Add it in “Locations & parts”"), fontSize = 12.sp, color = SectionChecklist) }
                    Spacer(Modifier.height(18.dp))
                    return@Column
                }
                if (mode == 2) {
                    // ───── الخيارات: قوائم بسيطة يضبطها الأدمن (الاسم بالعربية والإنجليزية + ترتيب + حذف) ─────
                    ChecklistOptionList(text, text("أنواع الفحص (مسمى العمل)", "Check types (job name)"), text("يختار الموظف واحدًا عند البدء، أو «أخرى» ويكتبه. الاسم لا يغيّر الأجزاء.", "Chosen when a check starts, or “Other” and typed. The name doesn't change the parts."), kinds, text("إضافة نوع", "Add type")) { kinds = it }
                    ChecklistOptionList(text, text("وظائف المشاركين", "Crew roles"), text("تظهر عند إضافة المشاركين في الفحص.", "Shown when adding crew to a check."), roles, text("إضافة وظيفة", "Add role")) { roles = it }
                    ChecklistOptionList(text, text("أسباب العطل", "Fault reasons"), text("تظهر عند اختيار «معطل»، مع «أخرى» للكتابة.", "Shown when a part is marked faulty, with “Other” to type."), reasons, text("إضافة سبب", "Add reason")) { reasons = it }
                    Spacer(Modifier.height(18.dp))
                    return@Column
                }
                // ───── المواقع والأجزاء: المكتبة المشتركة لكل المجموعات ─────
                Text(text("كل موقع وجزء هنا يُعرَّف مرة واحدة؛ تعديل الاسم أو الصورة يصل لكل الأنواع، وحذف الجزء يحذفه من كل الأنواع.", "Each location and part is defined once here; a name or photo change reaches every type, and deleting a part removes it from every type."), fontSize = 11.sp, color = Muted)
                search()
                lib.sections.forEachIndexed { si, s ->
                    if (!sectionHit(s)) return@forEachIndexed
                    val open = q.isNotBlank() || expanded[s.id] == true
                    fun setSection(ns: ChecklistSection) = setSections(lib.sections.toMutableList().also { it[si] = ns })
                    val usedBy = lib.types.count { t -> t.picks.any { it.startsWith("${s.id}|") } }
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = dialogSurface(), border = BorderStroke(1.dp, SectionChecklist.copy(alpha = .2f)), shadowElevation = 1.dp) {
                        Column {
                            Row(Modifier.fillMaxWidth().clickable { expanded[s.id] = !open }.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(28.dp).clip(CircleShape).background(SectionChecklist), contentAlignment = Alignment.Center) { Text("${si + 1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                                if (s.image.isNotBlank()) Box(Modifier.padding(start = 8.dp)) { ChecklistPartImage(s.image, 44.dp) { viewer = it } }
                                Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                                    Text(s.name.ifBlank { text("موقع جديد", "New location") }, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(text(if (usedBy == 0) "${s.parts.size} جزء · خارج المجموعات" else "${s.parts.size} جزء", if (usedBy == 0) "${s.parts.size} parts · in no group" else "${s.parts.size} parts"), fontSize = 11.sp, color = Muted)
                                }
                                if (open) {
                                    IconButton(onClick = { setSections(lib.sections.toMutableList().also { val x = it.removeAt(si); it.add(si - 1, x) }) }, enabled = si > 0, modifier = Modifier.size(30.dp)) { Icon(SvgIcons.ArrowUp, null, tint = if (si > 0) SectionChecklist else Muted.copy(alpha = .3f)) }
                                    IconButton(onClick = { setSections(lib.sections.toMutableList().also { val x = it.removeAt(si); it.add(si + 1, x) }) }, enabled = si < lib.sections.lastIndex, modifier = Modifier.size(30.dp)) { Icon(SvgIcons.ArrowDown, null, tint = if (si < lib.sections.lastIndex) SectionChecklist else Muted.copy(alpha = .3f)) }
                                    IconButton(onClick = { setSections(lib.sections.filterIndexed { i, _ -> i != si }) }, modifier = Modifier.size(30.dp)) { Icon(SvgIcons.Trash, text("حذف الموقع", "Delete location"), tint = Danger, modifier = Modifier.size(17.dp)) }
                                }
                                Icon(if (open) SvgIcons.ChevronUp else SvgIcons.ChevronDown, if (open) text("طي", "Collapse") else text("فتح", "Expand"), tint = Color.White, modifier = Modifier.padding(start = 4.dp).size(26.dp).clip(CircleShape).background(SectionChecklist).padding(2.dp))
                            }
                            if (open) Column(Modifier.padding(horizontal = 12.dp).padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(s.name, { setSection(s.copy(name = it.take(120))) }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), label = { Text(text("اسم الموقع", "Location name"), fontSize = 11.sp) })
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    OutlinedTextField(s.nameEn, { setSection(s.copy(nameEn = it.take(120))) }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), label = { Text(text("بالإنجليزية · English", "English name"), fontSize = 11.sp) })
                                }
                                // 1.0.175: صورة الموقع (العنوان) — تظهر بجانب اسمه وقت الفحص وفي النتائج والـ PDF
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box {
                                        ChecklistPartImage(s.image, 56.dp) { viewer = it }
                                        if (s.image.startsWith(HANDOVER_LOCAL_PREFIX)) Box(Modifier.align(Alignment.BottomStart).padding(3.dp).size(18.dp).clip(CircleShape).background(Color.White.copy(alpha = .92f)), contentAlignment = Alignment.Center) { HandoverClockGlyph(Warning, 11.dp) }
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(text("صورة الموقع", "Location photo"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SectionChecklist)
                                        if (s.image.isNotBlank()) Text(text("حذف", "Remove"), Modifier.clickable { setSection(s.copy(image = "")) }, fontSize = 11.sp, color = Danger)
                                        else Text(text("اختياري", "Optional"), fontSize = 11.sp, color = Muted)
                                    }
                                    IconButton(onClick = { target = "${s.id}|"; openGallery() }, modifier = Modifier.size(32.dp)) { Icon(SvgIcons.Photo, text("الاستوديو", "Gallery"), tint = SectionChecklist, modifier = Modifier.size(18.dp)) }
                                    IconButton(onClick = { target = "${s.id}|"; openCamera() }, modifier = Modifier.size(32.dp)) { Icon(SvgIcons.Camera, text("الكاميرا", "Camera"), tint = SectionChecklist, modifier = Modifier.size(18.dp)) }
                                    IconButton(onClick = { linkText = if (s.image.startsWith("https://")) s.image else ""; linkTarget = "${s.id}|" }, modifier = Modifier.size(32.dp)) { Icon(SvgIcons.Link, text("رابط صورة", "Image link"), tint = SectionChecklist, modifier = Modifier.size(18.dp)) }
                                }
                                HorizontalDivider(color = SectionChecklist.copy(alpha = .15f))
                                s.parts.forEachIndexed { pi, p ->
                                    if (!partHit(s, p)) return@forEachIndexed
                                    fun setPart(np: ChecklistPart) = setSection(s.copy(parts = s.parts.toMutableList().also { it[pi] = np }))
                                    if (pi > 0) HorizontalDivider(color = SectionChecklist.copy(alpha = .08f))
                                    Row(verticalAlignment = Alignment.Top) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box {
                                                ChecklistPartImage(p.image, 56.dp) { viewer = it }
                                                if (p.image.startsWith(HANDOVER_LOCAL_PREFIX)) Box(Modifier.align(Alignment.BottomStart).padding(3.dp).size(18.dp).clip(CircleShape).background(Color.White.copy(alpha = .92f)), contentAlignment = Alignment.Center) { HandoverClockGlyph(Warning, 11.dp) }
                                            }
                                            Row {
                                                IconButton(onClick = { target = "${s.id}|${p.id}"; openGallery() }, modifier = Modifier.size(28.dp)) { Icon(SvgIcons.Photo, text("الاستوديو", "Gallery"), tint = SectionChecklist, modifier = Modifier.size(16.dp)) }
                                                IconButton(onClick = { target = "${s.id}|${p.id}"; openCamera() }, modifier = Modifier.size(28.dp)) { Icon(SvgIcons.Camera, text("الكاميرا", "Camera"), tint = SectionChecklist, modifier = Modifier.size(16.dp)) }
                                                IconButton(onClick = { linkText = if (p.image.startsWith("https://")) p.image else ""; linkTarget = "${s.id}|${p.id}" }, modifier = Modifier.size(28.dp)) { Icon(SvgIcons.Link, text("رابط صورة", "Image link"), tint = SectionChecklist, modifier = Modifier.size(16.dp)) }
                                            }
                                            if (p.image.isNotBlank()) Text(text("حذف", "Remove"), Modifier.clickable { setPart(p.copy(image = "")) }, fontSize = 10.sp, color = Danger)
                                        }
                                        Column(Modifier.weight(1f).padding(start = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedTextField(p.name, { setPart(p.copy(name = it.take(160))) }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), label = { Text(text("اسم الجزء", "Part name"), fontSize = 11.sp) })
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                OutlinedTextField(p.nameEn, { setPart(p.copy(nameEn = it.take(160))) }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), label = { Text(text("بالإنجليزية · English", "English name"), fontSize = 11.sp) })
                                            }
                                            Row {
                                                Spacer(Modifier.weight(1f))
                                                IconButton(onClick = { setSection(s.copy(parts = s.parts.toMutableList().also { val x = it.removeAt(pi); it.add(pi - 1, x) })) }, enabled = pi > 0, modifier = Modifier.size(30.dp)) { Icon(SvgIcons.ArrowUp, null, tint = if (pi > 0) SectionChecklist else Muted.copy(alpha = .3f)) }
                                                IconButton(onClick = { setSection(s.copy(parts = s.parts.toMutableList().also { val x = it.removeAt(pi); it.add(pi + 1, x) })) }, enabled = pi < s.parts.lastIndex, modifier = Modifier.size(30.dp)) { Icon(SvgIcons.ArrowDown, null, tint = if (pi < s.parts.lastIndex) SectionChecklist else Muted.copy(alpha = .3f)) }
                                                IconButton(onClick = { setSection(s.copy(parts = s.parts.filterIndexed { i, _ -> i != pi })) }, modifier = Modifier.size(30.dp)) { Icon(SvgIcons.Trash, text("حذف الجزء", "Delete part"), tint = Danger, modifier = Modifier.size(17.dp)) }
                                            }
                                        }
                                    }
                                }
                                OutlinedButton(onClick = { setSection(s.copy(parts = s.parts + ChecklistPart(newChecklistId("part"), ""))) }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, SectionChecklist.copy(alpha = .45f))) {
                                    Icon(SvgIcons.Plus, null, Modifier.size(16.dp), tint = SectionChecklist); Spacer(Modifier.width(5.dp)); Text(text("إضافة جزء", "Add part"), color = SectionChecklist, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
                OutlinedButton(onClick = { val ns = ChecklistSection(newChecklistId("sec"), ""); setSections(lib.sections + ns); expanded[ns.id] = true; query = "" }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SectionChecklist.copy(alpha = .5f))) {
                    Icon(SvgIcons.Plus, null, Modifier.size(18.dp), tint = SectionChecklist); Spacer(Modifier.width(6.dp)); Text(text("إضافة موقع", "Add location"), color = SectionChecklist, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

// «الخيارات»: قائمة بسيطة يضبطها الأدمن (الاسم بالعربية والإنجليزية + ترتيب + حذف)
@Composable internal fun ChecklistOptionList(text: (String, String) -> String, title: String, hint: String, list: List<ChecklistOption>, addLabel: String, set: (List<ChecklistOption>) -> Unit) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SectionChecklist)
        Text(hint, fontSize = 11.sp, color = Muted)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = dialogSurface(), border = BorderStroke(1.dp, SectionChecklist.copy(alpha = .2f)), shadowElevation = 1.dp) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                list.forEachIndexed { i, o ->
                    if (i > 0) HorizontalDivider(color = SectionChecklist.copy(alpha = .1f))
                    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedTextField(o.name, { v -> set(list.toMutableList().also { it[i] = o.copy(name = v.take(80)) }) }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), textStyle = LocalTextStyle.current.copy(fontSize = 13.sp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                OutlinedTextField(o.nameEn, { v -> set(list.toMutableList().also { it[i] = o.copy(nameEn = v.take(80)) }) }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), textStyle = LocalTextStyle.current.copy(fontSize = 12.sp), placeholder = { Text("English", fontSize = 12.sp) })
                            }
                        }
                        Column {
                            IconButton(onClick = { set(list.toMutableList().also { val x = it.removeAt(i); it.add(i - 1, x) }) }, enabled = i > 0, modifier = Modifier.size(30.dp)) { Icon(SvgIcons.ArrowUp, null, tint = if (i > 0) SectionChecklist else Muted.copy(alpha = .3f)) }
                            IconButton(onClick = { set(list.filterIndexed { j, _ -> j != i }) }, modifier = Modifier.size(30.dp)) { Icon(SvgIcons.Trash, text("حذف", "Delete"), tint = Danger, modifier = Modifier.size(17.dp)) }
                        }
                    }
                }
                TextButton(onClick = { set(list + ChecklistOption("")) }) { Icon(SvgIcons.Plus, null, Modifier.size(16.dp), tint = SectionChecklist); Spacer(Modifier.width(4.dp)); Text(addLabel, color = SectionChecklist, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
    }

/** رابط صورة من خارج خدمة الصور (ImgBB) — يُنسخ إليها عند الحفظ حتى يظهر في كل الأجهزة. */
internal fun checklistExternalLink(ref: String): Boolean {
    if (!ref.startsWith("https://", true) && !ref.startsWith("http://", true)) return false
    val host = runCatching { java.net.URI(ref.trim()).host.orEmpty().lowercase() }.getOrDefault("")
    return host.isNotBlank() && host != "ibb.co" && !host.endsWith(".ibb.co")
}
/** اسم الموقع أو الجزء صاحب الصورة — لرسالة الخطأ. */
internal fun checklistImageOwner(lib: ChecklistLibrary, ref: String): String =
    lib.sections.firstNotNullOfOrNull { s -> if (s.image == ref) s.name else s.parts.firstOrNull { it.image == ref }?.let { "${s.name} ← ${it.name}" } }.orEmpty()
