package com.athir.androidplus
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.Duration
import java.time.Instant

/*
 * 1.0.177: «مركز التحكم» — للأدمن فقط، مكان «لوحة المسؤول» في الإعدادات (بدون أزرار جديدة):
 *  • «يحتاج تدخل»: يظهر فقط ما عدده أكبر من صفر (إيقاف العمل في فحوصات الأسبوع، أوامر عمل متأخرة/عاجلة،
 *    تسليمات لم تُستلم، نواقص المخزن، أعطال التطبيق) — والضغط يفتح مكانه. لا شيء؟ سطر أخضر «كل شيء تمام».
 *  • «نظرة سريعة»: ثلاثة أسطر مضغوطة — نشاط الطاقم (نافذة)، صحة النظام (نافذة)، التحكم (لوحة جانبية بأدوات الأدمن
 *    التي كانت مكررة في الإعدادات).
 *  • البيانات بطلب واحد (/admin/overview) عند الفتح أو عند «تحديث» فقط، وآخر نتيجة محفوظة للعرض بدون إنترنت.
 */
internal val ControlAccent = Color(0xFF8E66C1)
internal fun controlCenterCacheKey(user: String) = "control_center:${user.lowercase()}"
/** عدد ما يحتاج تدخلًا من آخر نتيجة محفوظة — لرقم «مركز التحكم» في الإعدادات (بلا طلب شبكة). */
internal fun controlCenterAttention(o: JSONObject?): Int {
    val a = o?.optJSONObject("attention") ?: return 0
    return listOf(a.optJSONObject("stop")?.optInt("count") ?: 0, a.optJSONObject("workOrders")?.optInt("late") ?: 0, a.optJSONObject("workOrders")?.optInt("urgent") ?: 0,
        a.optJSONObject("handovers")?.optInt("pending") ?: 0, a.optJSONObject("lowStock")?.optInt("count") ?: 0, a.optJSONObject("errors")?.optInt("open") ?: 0,
        if (controlUsageMax(o) >= 50) 1 else 0).count { it > 0 }
}
/** 1.0.176: الاستهلاك اليومي (طلبات الخادم، قراءة وكتابة قاعدة البيانات) كنسب من الحد المجاني. */
internal val ControlUsageKeys = listOf("requests", "rowsRead", "rowsWritten")
internal fun controlUsagePct(o: JSONObject?, key: String): Int {
    val u = o?.optJSONObject("usage") ?: return 0
    val limit = u.optJSONObject("limits")?.optLong(key) ?: 0L
    return if (!u.optBoolean("enabled") || limit <= 0L) 0 else ((u.optLong(key) * 100) / limit).toInt()
}
internal fun controlUsageMax(o: JSONObject?) = ControlUsageKeys.maxOf { controlUsagePct(o, it) }
internal fun controlUsageColor(pct: Int) = when { pct >= 80 -> Danger; pct >= 50 -> Warning; else -> Success }
internal fun controlRelTime(iso: String, text: (String, String) -> String): String {
    val t = runCatching { Instant.parse(iso.trim().replace(' ', 'T').let { if (it.endsWith("Z") || it.contains('+')) it else it + "Z" }) }.getOrNull() ?: return text("—", "—")
    val m = Duration.between(t, Instant.now()).toMinutes().coerceAtLeast(0)
    return when { m < 2 -> text("الآن", "now"); m < 60 -> text("قبل $m د", "${m}m ago"); m < 1440 -> text("قبل ${m / 60} س", "${m / 60}h ago"); else -> text("قبل ${m / 1440} يوم", "${m / 1440}d ago") }
}

@Composable internal fun ControlCenterScreen(session: Session, text: (String, String) -> String, installedVersion: String,
                                             onChecks: () -> Unit, onWorkOrders: () -> Unit, onHandovers: () -> Unit, onLowStock: () -> Unit, onErrorLog: () -> Unit,
                                             onAccounts: () -> Unit, onChecklistTemplates: () -> Unit, onMaintenanceSettings: () -> Unit, onAnnouncements: () -> Unit,
                                             onBackup: () -> Unit, onHandoverTrash: () -> Unit, onBack: () -> Unit = {}) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { ctx.getSharedPreferences("androidplus_data_cache", android.content.Context.MODE_PRIVATE) }
    val key = controlCenterCacheKey(session.username)
    var data by remember { mutableStateOf(runCatching { prefs.getString(key, null)?.let { JSONObject(it) } }.getOrNull()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var sheet by remember { mutableStateOf("") } // crew | health | tools
    fun refresh(usageNow: Boolean = false) {
        if (loading) return
        loading = true; error = ""
        scope.launch {
            try { val j = Api.request(if (usageNow) "/admin/overview?usage=refresh" else "/admin/overview", session = session); data = j; prefs.edit().putString(key, j.toString()).apply() }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { error = if (hasValidatedInternet(ctx)) (e.localizedMessage ?: text("تعذر التحديث", "Couldn't refresh")) else text("لا يوجد إنترنت — تُعرض آخر نتيجة محفوظة.", "Offline — showing the last saved result.") }
            finally { loading = false }
        }
    }
    LaunchedEffect(Unit) { refresh() } // طلب واحد عند الفتح فقط
    val a = data?.optJSONObject("attention")
    val crew = remember(data) { data?.optJSONArray("crew")?.let { arr -> (0 until arr.length()).mapNotNull { arr.optJSONObject(it) } } ?: emptyList() }
    val activeToday = crew.count { it.optInt("visitsToday") > 0 }

    Box(Modifier.fillMaxSize()) {
        DiamondPatternBackground(dark = isDarkUi(), modifier = Modifier.matchParentSize())
        val ccScrollState=rememberScrollState();val ccScrollFocus=remember{FocusRequester()};val ccScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(ccScrollFocus)};Column(Modifier.fillMaxSize().focusRequester(ccScrollFocus).focusable().windowsSmoothScroll(ccScrollState,ccScrollScope).verticalScroll(ccScrollState).padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val headerShape = RoundedCornerShape(20.dp)
            Row(Modifier.fillMaxWidth().shadow(7.dp, headerShape, ambientColor = ControlAccent.copy(alpha = .2f), spotColor = ControlAccent.copy(alpha = .3f)).clip(headerShape)
                .background(Brush.linearGradient(listOf(Color(0xFF4C1D95), ControlAccent))).border(1.dp, Color.White.copy(alpha = .3f), headerShape)) {
                Box(Modifier.fillMaxWidth()) {
                    DetailHeaderDecor(Modifier.matchParentSize())
                    Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) { Icon(if (LocalLayoutDirection.current == LayoutDirection.Rtl) SvgIcons.ChevronRight else SvgIcons.ChevronLeft, text("رجوع", "Back"), tint = Color.White) }
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .2f)), contentAlignment = Alignment.Center) { Icon(SvgIcons.Shield, null, tint = Color.White) }
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text(text("مركز التحكم", "Control center"), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(data?.optString("generatedAt")?.takeIf { it.isNotBlank() }?.let { text("آخر تحديث ", "Updated ") + controlRelTime(it, text) } ?: text("جارٍ التحميل…", "Loading…"),
                                fontSize = 11.sp, color = Color.White.copy(alpha = .86f), maxLines = 1)
                        }
                        Box(Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = .2f)).clickable(enabled = !loading) { uiTick(); refresh(usageNow = true) }, contentAlignment = Alignment.Center) {
                            if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White) else Icon(SvgIcons.Refresh, text("تحديث", "Refresh"), tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
            if (error.isNotBlank()) Text(error, fontSize = 12.sp, color = Warning, fontWeight = FontWeight.SemiBold)

            // ───── يحتاج تدخل ─────
            ControlSectionTitle(SvgIcons.Alert, text("يحتاج تدخل", "Needs attention"), Danger)
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = dialogSurface(), border = BorderStroke(1.dp, Danger.copy(alpha = .16f)), shadowElevation = 1.dp) {
                Column(Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                    val rows = mutableListOf<@Composable () -> Unit>()
                    val stop = a?.optJSONObject("stop")?.optInt("count") ?: 0
                    val late = a?.optJSONObject("workOrders")?.optInt("late") ?: 0
                    val urgent = a?.optJSONObject("workOrders")?.optInt("urgent") ?: 0
                    val pending = a?.optJSONObject("handovers")?.optInt("pending") ?: 0
                    val low = a?.optJSONObject("lowStock")
                    val errors = a?.optJSONObject("errors")?.optInt("open") ?: 0
                    if (stop > 0) rows += { ControlRow(SvgIcons.Alert, checklistSeverityColor("stop"), text("إيقاف العمل: $stop عطل في فحوصات الأسبوع", "Stop work: $stop faults in this week's checks"),
                        a?.optJSONObject("stop")?.optJSONArray("checks")?.let { arr -> (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }.take(2).joinToString(" · ") { "${it.optString("title")} — ${it.optString("by")}" } }.orEmpty(), onChecks) }
                    if (late > 0 || urgent > 0) rows += { ControlRow(SvgIcons.Clipboard, SectionWorkOrders, text("أوامر عمل: $late متأخرة · $urgent عاجلة", "Work orders: $late late · $urgent urgent"), text("مفتوحة أكثر من 3 أيام أو أولوية عالية", "Open over 3 days or high priority"), onWorkOrders) }
                    if (pending > 0) rows += { ControlRow(SvgIcons.Handover, SectionHandovers, text("$pending تسليم لم يُستلم", "$pending handovers not received"), text("بانتظار المستلم", "Waiting for the receiver"), onHandovers) }
                    if ((low?.optInt("count") ?: 0) > 0) rows += { ControlRow(SvgIcons.Inventory, Blue, text("نواقص المخزن: ${low!!.optInt("count")}", "Low stock: ${low!!.optInt("count")}"),
                        low!!.optJSONArray("items")?.let { arr -> (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }.take(3).joinToString("، ") { "${it.optString("name")} (${it.optInt("qty")})" } }.orEmpty(), onLowStock) }
                    val usageMax = controlUsageMax(data)
                    if (usageMax >= 50) rows += { ControlRow(SvgIcons.Alert, controlUsageColor(usageMax), text("استهلاك الخادم $usageMax% من الحد اليومي", "Server usage $usageMax% of the daily limit"),
                        text("يتصفّر 4 فجرًا — التفاصيل في «صحة النظام»", "Resets 4 AM — details in System health")) { sheet = "health" } }
                    if (errors > 0) rows += { ControlRow(SvgIcons.Bug, Danger, text("$errors عطل في التطبيق هذا الأسبوع", "$errors app errors this week"), text("من أجهزة الموظفين", "From staff devices"), onErrorLog) }
                    when {
                        data == null -> Text(if (loading) text("جارٍ التحميل…", "Loading…") else text("لا توجد بيانات بعد — اضغط «تحديث».", "No data yet — tap Refresh."), Modifier.padding(12.dp), fontSize = 13.sp, color = Muted)
                        rows.isEmpty() -> ControlRow(SvgIcons.CheckCircle, Success, text("كل شيء تمام", "All good"), text("لا يوجد ما يحتاج تدخلًا الآن", "Nothing needs attention now"), null)
                        else -> rows.forEachIndexed { i, r -> if (i > 0) HorizontalDivider(color = Danger.copy(alpha = .08f)); r() }
                    }
                }
            }

            // ───── نظرة سريعة ─────
            ControlSectionTitle(SvgIcons.Chart, text("نظرة سريعة", "At a glance"), ControlAccent)
            ProjectPickerRow(SvgIcons.Users, Teal, text("نشاط الطاقم", "Crew activity"), if (data == null) "" else text("$activeToday من ${crew.size} فتحوا البرنامج اليوم", "$activeToday of ${crew.size} opened the app today"), text("—", "—")) { sheet = "crew" }
            ProjectPickerRow(SvgIcons.Shield, Success, text("صحة النظام", "System health"),
                if (data?.optJSONObject("usage")?.optBoolean("enabled") == true) text("استهلاك اليوم ${controlUsageMax(data)}% من الحد", "Today's usage ${controlUsageMax(data)}% of the limit")
                else data?.optJSONObject("system")?.let { s -> text("الخادم ${s.optString("build")}", "Server ${s.optString("build")}") }.orEmpty(), text("—", "—")) { sheet = "health" }
            ProjectPickerRow(SvgIcons.Settings, ControlAccent, text("التحكم", "Controls"), text("الحسابات · قوائم الفحص · إعدادات الصيانة · المزيد", "Accounts · checklists · maintenance settings · more"), "") { sheet = "tools" }
            Spacer(Modifier.height(14.dp))
        }
    }

    if (sheet == "crew") DetailDialogFrame(icon = SvgIcons.Users, accent = Teal, title = text("نشاط الطاقم", "Crew activity"), subtitle = text("اليوم · آخر نشاط · فحوصات الأسبوع", "Today · last active · checks this week"), onDismiss = { sheet = "" },
        footer = { Button(onClick = { sheet = "" }, Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Teal)) { Text(text("إغلاق", "Close"), fontWeight = FontWeight.Bold) } }) {
        if (crew.isEmpty()) ReportEmptyLine(text("لا توجد بيانات.", "No data."))
        crew.sortedWith(compareByDescending<JSONObject> { it.optInt("visitsToday") > 0 }.thenByDescending { it.optString("lastSeen") }).forEachIndexed { i, m ->
            if (i > 0) HorizontalDivider(color = Teal.copy(alpha = .1f))
            val today = m.optInt("visitsToday"); val checks = m.optInt("checksWeek")
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(if (today > 0) Success else Muted.copy(alpha = .4f)))
                Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                    Text(m.optString("name"), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(listOf(jobTitleDisplay(m.optString("title"), appEnglish), if (m.optBoolean("admin")) text("أدمن", "Admin") else if (m.optBoolean("viewer")) text("مراقب", "Viewer") else "")
                        .filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "—" }, fontSize = 11.sp, color = Muted, maxLines = 1)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(m.optString("lastSeen").takeIf { it.isNotBlank() }?.let { controlRelTime(it, text) } ?: text("لا نشاط", "No activity"), fontSize = 11.sp, color = Muted)
                    Text(if (checks > 0) text("$checks فحص", "$checks checks") else text("بلا فحص", "No checks"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (checks > 0) SectionChecklist else Warning)
                }
            }
        }
    }
    if (sheet == "health") DetailDialogFrame(icon = SvgIcons.Shield, accent = Success, title = text("صحة النظام", "System health"), subtitle = text("نسخ الخادم والتطبيق والأعطال", "Server and app versions, errors"), onDismiss = { sheet = "" },
        footer = { Button(onClick = { sheet = "" }, Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Success)) { Text(text("إغلاق", "Close"), fontWeight = FontWeight.Bold) } }) {
        val s = data?.optJSONObject("system")
        // الاستهلاك اليومي مقابل الحدود المجانية
        val u = data?.optJSONObject("usage")
        Text(text("استهلاك اليوم (يتصفّر 4 فجرًا)", "Today's usage (resets 4 AM)"), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Success)
        if (u == null || !u.optBoolean("enabled")) Text(text("المراقبة غير مفعّلة: أضف في إعدادات الـ Worker السر CF_API_TOKEN (صلاحية Account Analytics: Read فقط) والنص CF_ACCOUNT_ID.",
            "Monitoring is off: add the CF_API_TOKEN secret (Account Analytics: Read only) and the CF_ACCOUNT_ID text in the Worker settings."), fontSize = 12.sp, color = Muted, lineHeight = 17.sp)
        else {
            listOf("requests" to text("طلبات الخادم", "Server requests"), "rowsRead" to text("قراءة قاعدة البيانات", "Database reads"), "rowsWritten" to text("كتابة قاعدة البيانات", "Database writes")).forEach { (k, label) ->
                val pct = controlUsagePct(data, k); val c = controlUsageColor(pct)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row { Text(label, Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold); Text("${"%,d".format(u.optLong(k))} / ${"%,d".format(u.optJSONObject("limits")?.optLong(k) ?: 0L)} · $pct%", fontSize = 11.sp, color = c, fontWeight = FontWeight.Bold) }
                    LinearProgressIndicator(progress = { (pct / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)), color = c, trackColor = c.copy(alpha = .15f))
                }
            }
            Text(text("آخر قراءة ", "Last read ") + controlRelTime(u.optString("at"), text) + text(" · تنبيه للأدمن عند 50% و80%", " · admins are alerted at 50% and 80%"), fontSize = 11.sp, color = Muted)
            u.optString("error").takeIf { it.isNotBlank() }?.let { Text(text("تعذرت القراءة: ", "Couldn't read: ") + it, fontSize = 11.sp, color = Danger) }
        }
        HorizontalDivider(color = Success.copy(alpha = .15f))
        DetailValue(text("نسخة الخادم", "Server build"), s?.optString("build").orEmpty().ifBlank { "—" })
        DetailValue(text("قاعدة البيانات", "Database"), s?.optString("schema").orEmpty().ifBlank { "—" })
        DetailValue(text("نسخة التطبيق في جهازك", "App on this device"), installedVersion)
        DetailValue(text("فحوصات هذا الأسبوع", "Checks this week"), "${s?.optInt("checksWeek") ?: 0}")
        DetailValue(text("أعطال التطبيق المفتوحة", "Open app errors"), "${a?.optJSONObject("errors")?.optInt("open") ?: 0}")
        DetailValue(text("آخر تحديث", "Last refresh"), data?.optString("generatedAt")?.let { controlRelTime(it, text) } ?: "—")
        TextButton(onClick = { sheet = ""; onErrorLog() }) { Icon(SvgIcons.Bug, null, Modifier.size(17.dp), tint = Danger); Spacer(Modifier.width(5.dp)); Text(text("فتح سجل الأعطال", "Open the error log"), color = Danger) }
    }
    if (sheet == "tools") ProjectSideSheet(SvgIcons.Settings, ControlAccent, text("التحكم", "Controls"), text("أدوات الأدمن في مكان واحد", "Admin tools in one place"), onDismiss = { sheet = "" }) {
        fun go(f: () -> Unit) { sheet = ""; f() }
        ProjectSheetOption(text("الحسابات والصلاحيات", "Accounts & permissions"), false, Color(0xFF7652B5), SvgIcons.Users, text("إضافة وتعديل وجلسات", "Add, edit, sessions")) { go(onAccounts) }
        ProjectSheetOption(text("قوائم الفحص", "Checklists"), false, SectionChecklist, SvgIcons.Checklist, text("المجموعات والمواقع والخيارات", "Groups, locations, options")) { go(onChecklistTemplates) }
        ProjectSheetOption(text("إعدادات الصيانة", "Maintenance settings"), false, Teal, SvgIcons.Wrench, text("الموقع وأنواع العمل وأجزاء المضخة", "Site, work types, pump parts")) { go(onMaintenanceSettings) }
        ProjectSheetOption(text("الإعلانات والمستجدات", "Announcements"), false, ControlAccent, SvgIcons.Megaphone, text("إشعار للطاقم مع معاينة", "Notify the crew with a preview")) { go(onAnnouncements) }
        ProjectSheetOption(text("النسخة الاحتياطية", "Backup"), false, Blue, SvgIcons.Cloud, text("نسخة المخزون", "Inventory backup")) { go(onBackup) }
        ProjectSheetOption(text("سلة محذوفات التسليمات", "Handover trash"), false, Danger, SvgIcons.Trash, text("تُفرَّغ تلقائيًا بعد 30 يومًا", "Auto-emptied after 30 days")) { go(onHandoverTrash) }
        ProjectSheetOption(text("سجل الأعطال", "Error log"), false, Danger, SvgIcons.Bug, text("أعطال التطبيق عند الموظفين", "App errors from every device")) { go(onErrorLog) }
    }
}

@Composable internal fun ControlSectionTitle(icon: ImageVector, title: String, accent: Color) {
    Row(Modifier.padding(horizontal = 4.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(6.dp))
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = accent)
    }
}

@Composable internal fun ControlRow(icon: ImageVector, color: Color, title: String, sub: String, onClick: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).then(if (onClick != null) Modifier.clickable { uiTick(); onClick() } else Modifier).padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(color.copy(alpha = .14f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = color, modifier = Modifier.size(19.dp)) }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (sub.isNotBlank()) Text(sub, fontSize = 11.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (onClick != null) Icon(SvgIcons.ChevronLeft, null, tint = color.copy(alpha = .7f), modifier = Modifier.size(18.dp))
    }
}
