package com.athir.androidplus

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.util.UUID

/*
 * 1.0.175: قائمة الفحص — مجموعات ← مواقع ← أجزاء (لكل جزء صورة اختيارية).
 * المكتبة في إعدادات الصيانة (checklistCatalog + checklistGroups) ويحرّرها الأدمن من «الإدارة ← قوائم الفحص».
 * الفحص المنفّذ يُحفظ في الخادم (جدول checklists) عبر نفس طابور المزامنة (handover_checklist)،
 * فيعمل بدون إنترنت، وصور «معطل» تُرفع قبل إرساله.
 */
internal val SectionChecklist = Color(0xFF15803D)
internal const val CHECKLIST_OP = "handover_checklist"

internal data class ChecklistPart(val id: String, val name: String, val nameEn: String = "", val image: String = "") {
    fun label(english: Boolean = appEnglish) = if (english) nameEn.ifBlank { name } else name
}
internal data class ChecklistSection(val id: String, val name: String, val nameEn: String = "", val parts: List<ChecklistPart> = emptyList(), val image: String = "") {
    fun label(english: Boolean = appEnglish) = if (english) nameEn.ifBlank { name } else name
}
internal data class ChecklistTemplate(val id: String, val name: String, val nameEn: String = "", val sections: List<ChecklistSection> = emptyList()) {
    fun label(english: Boolean = appEnglish) = if (english) nameEn.ifBlank { name } else name
    val partCount get() = sections.sumOf { it.parts.size }
}

internal fun checklistPart(id: String, ar: String, en: String) = ChecklistPart(id, ar, en)

/*
 * 1.0.175: مكتبة واحدة — كل موقع بملحقاته يُعرَّف مرة واحدة (اسم + صورة)، والمواقع موزّعة على «مجموعات» منفصلة
 * (الماست والكراون، البي أو بي والكومي، مضخات الطين). كل جزء في مجموعة واحدة فقط، فلا يتكرر الفحص.
 * عند البدء يختار الموظف «نوع الفحص» (مسمى العمل: دوري، ماست داون…) ومجموعة أو أكثر تندمج في فحص واحد.
 * (ChecklistType في الكود = مجموعة.)
 */
internal data class ChecklistType(val id: String, val name: String, val nameEn: String = "", val picks: List<String> = emptyList()) {
    fun label(english: Boolean = appEnglish) = if (english) nameEn.ifBlank { name } else name
}
internal data class ChecklistLibrary(val sections: List<ChecklistSection>, val types: List<ChecklistType>) {
    /** يدمج المجموعات المختارة في فحص واحد: المواقع بترتيب المكتبة، وتحت كل موقع أجزاء المجموعات المختارة فقط. */
    fun combined(groups: List<ChecklistType>, title: String, titleEn: String = ""): ChecklistTemplate {
        val picked = groups.flatMap { it.picks }.toSet()
        return ChecklistTemplate("g:" + groups.joinToString("+") { it.id }, title, titleEn, sections.mapNotNull { s -> s.parts.filter { checklistPick(s.id, it.id) in picked }.takeIf { it.isNotEmpty() }?.let { s.copy(parts = it) } })
    }
    fun partCount(g: ChecklistType): Int { val set = g.picks.toSet(); return sections.sumOf { s -> s.parts.count { checklistPick(s.id, it.id) in set } } }
    fun sectionCount(g: ChecklistType): Int { val set = g.picks.toSet(); return sections.count { s -> s.parts.any { checklistPick(s.id, it.id) in set } } }
}
internal fun checklistPick(sectionId: String, partId: String) = "$sectionId|$partId"

// ───── المكتبة الافتراضية (من الكراون حتى الترافلنق بلوك والماست نايم، ثم البي أو بي، ثم المضخات) ─────
internal val DefaultChecklistCatalog = listOf(
    ChecklistSection("crown", "الكراون بلوك", "Crown block", listOf(
        checklistPart("crown_lights", "إنارات الكراون", "Crown lights"), checklistPart("crown_cameras", "كاميرات الكراون", "Crown cameras"),
        checklistPart("crown_secondary", "سكندريات الكراون", "Crown secondary retention"), checklistPart("crown_sheaves", "شيفات الكراون", "Crown sheaves"),
        checklistPart("crown_bearings", "بيرنقات الكراون والتشحيم", "Crown bearings and greasing"), checklistPart("crown_covers", "كفرات الكراون", "Crown sheave covers"),
        checklistPart("crown_bumpers", "البمبر بلوك", "Bumper blocks"), checklistPart("crown_pins", "بنزات وبراغي الكراون", "Crown pins and bolts"))),
    ChecklistSection("travel", "الترافلنق بلوك", "Traveling block", listOf(
        checklistPart("tb_covers", "كفرات الترافلنق", "Traveling block covers"), checklistPart("tb_sheaves", "شيفات الترافلنق", "Traveling block sheaves"),
        checklistPart("tb_bearings", "بيرنقات الترافلنق والتشحيم", "Traveling block bearings and greasing"), checklistPart("tb_pins", "بنزات الترافلنق", "Traveling block pins"),
        checklistPart("tb_secondary", "سكندريات الترافلنق", "Traveling block secondary retention"))),
    ChecklistSection("hook", "الهوك", "Hook", listOf(
        checklistPart("hook_body", "جسم الهوك والتشققات", "Hook body and cracks"), checklistPart("hook_latch", "لسان الهوك وقفله", "Hook latch and lock"),
        checklistPart("hook_spring", "سبرنق وقفل دوران الهوك", "Hook spring and rotation lock"), checklistPart("hook_pins", "بنزات الهوك", "Hook pins"))),
    ChecklistSection("elevators", "البيلات والإليفيتر", "Bails and elevators", listOf(
        checklistPart("bails", "البيلات (اللنكات)", "Bails / links"), checklistPart("bx_elevator", "إليفيتر BX", "BX elevator"), checklistPart("elevator", "الإليفيتر وأقفاله", "Elevator and latches"))),
    ChecklistSection("mast", "هيكل الماست", "Mast structure", listOf(
        checklistPart("mast_pins", "بنزات الأقسام ومثبتاتها", "Section pins and keepers"), checklistPart("mast_welds", "اللحامات والتشققات", "Welds and cracks"),
        checklistPart("mast_braces", "البريسز والدعامات", "Braces and struts"), checklistPart("mast_ladder", "السلالم ومانع السقوط", "Ladders and fall arrest"),
        checklistPart("standpipe", "الستاند بايب والكلامبات", "Standpipe and clamps"), checklistPart("mast_lights", "إنارات الماست", "Mast lights"),
        checklistPart("mast_cameras", "كاميرات الماست", "Mast cameras"), checklistPart("mast_secondary", "سكندريات الماست", "Mast secondary retention"),
        checklistPart("mast_loose", "الأشياء السائبة المعرضة للسقوط", "Loose items / dropped objects"))),
    ChecklistSection("mast_base", "أرجل الماست والقاعدة", "Mast legs and base", listOf(
        checklistPart("base_pins", "بنزات الأرجل السفلية", "Mast foot pins"), checklistPart("base_shoes", "قواعد الأرجل", "Mast shoes"), checklistPart("base_keepers", "مثبتات الأمان", "Safety keepers"))),
    ChecklistSection("monkey", "المنكي بورد", "Monkey board", listOf(
        checklistPart("mb_fingers", "الأصابع", "Fingers"), checklistPart("mb_floor", "الأرضية والدرابزين", "Floor and handrails"),
        checklistPart("mb_escape", "خط النجاة (جيرونيمو)", "Escape line (Geronimo)"), checklistPart("mb_harness", "حزام الأمان وقفل السقوط", "Harness and fall arrest"), checklistPart("mb_tugger", "تقر المنكي بورد", "Monkey board tugger"))),
    ChecklistSection("slings", "حبال الرفع والسلنجات", "Raising lines and slings", listOf(
        checklistPart("raising_slings", "سلنجات الرفع", "Raising slings"), checklistPart("raising_sheaves", "شيفات حبال الرفع", "Raising line sheaves"),
        checklistPart("equalizer", "الإكولايزر", "Equalizer"), checklistPart("shackles", "الشكلات", "Shackles"), checklistPart("slings_secondary", "سكندري حبال الرفع", "Raising lines secondary"))),
    ChecklistSection("hanging", "الشيفات المعلقة", "Hanging sheaves", listOf(
        checklistPart("tong_sheaves", "شيفات التونج", "Tong line sheaves"), checklistPart("tong_lines", "خطوط التونج والأوزان", "Tong lines and counterweights"),
        checklistPart("winch_sheaves", "شيفات الوينشات", "Winch line sheaves"), checklistPart("hanging_secondary", "سكندريات الشيفات المعلقة", "Hanging sheaves secondary"))),
    ChecklistSection("winches", "الوينشات (الإير وينش)", "Winches (air winches)", listOf(
        checklistPart("winch_brake", "فرامل الوينش", "Winch brake"), checklistPart("winch_wire", "حبل الوينش وطرفه", "Winch wire rope and end"),
        checklistPart("winch_hook", "هوك الوينش ولسانه", "Winch hook and latch"), checklistPart("winch_drum", "الدرم والتلفيف", "Drum and spooling"),
        checklistPart("winch_controls", "التحكم وإيقاف الطوارئ", "Controls and emergency stop"), checklistPart("winch_air", "خطوط الهواء والمزيّت", "Air lines and lubricator"),
        checklistPart("winch_mount", "تثبيت الوينش وبراغيه", "Winch mounting and bolts"))),
    ChecklistSection("drill_line", "خط الحفر", "Drill line", listOf(
        checklistPart("deadline", "الديد لاين أنكر", "Deadline anchor"), checklistPart("wire_rope", "حالة الحبل (أسلاك مقطوعة أو تآكل)", "Wire rope (broken wires, wear)"), checklistPart("drum_clamps", "تلفيف وكلامب الدرم", "Drum spooling and clamp"))),
    ChecklistSection("bop", "البي أو بي", "BOP", listOf(
        checklistPart("bop_bolts", "البراغي والفلنجات", "Bolts and flanges"), checklistPart("bop_annular", "الأنيولر", "Annular"), checklistPart("bop_rams", "الرامز", "Rams"),
        checklistPart("bop_valves", "صمامات الشوك والكِل", "Choke and kill valves"), checklistPart("bop_lines", "خطوط الهيدروليك وتوصيلاتها", "Hydraulic lines and fittings"), checklistPart("bop_leaks", "التسريبات", "Leaks"))),
    ChecklistSection("koomey", "الكومي", "Koomey", listOf(
        checklistPart("koomey_accumulator", "ضغط الأكيوميوليتر", "Accumulator pressure"), checklistPart("koomey_manifold", "ضغط المانيفولد والأنيولر", "Manifold and annular pressure"),
        checklistPart("koomey_oil", "مستوى الزيت الهيدروليكي", "Hydraulic oil level"), checklistPart("koomey_pumps", "المضخة الكهربائية والهوائية", "Electric and air pumps"),
        checklistPart("koomey_n2", "النيتروجين الاحتياطي", "Backup nitrogen"), checklistPart("koomey_panels", "اللوحة الرئيسية وريموت الدريلر", "Main panel and driller's remote")))
) + listOf(1, 2, 3).map { n ->
    ChecklistSection("pump$n", "مضخة الطين $n", "Mud pump $n", listOf(
        checklistPart("p${n}_liners", "اللاينرات والبساتم", "Liners and pistons"), checklistPart("p${n}_valves", "الفالفات والسيتات", "Valves and seats"),
        checklistPart("p${n}_covers", "أغطية الموديولات", "Module covers"), checklistPart("p${n}_dampener", "البلسيشن دامبنر وضغطه", "Pulsation dampener and pressure"),
        checklistPart("p${n}_popoff", "صمام الأمان (بوب أوف)", "Pop-off valve"), checklistPart("p${n}_spray", "سبراي تبريد اللاينر", "Liner spray"),
        checklistPart("p${n}_oil", "زيت الكرنك", "Power end oil"), checklistPart("p${n}_suction", "السحب والتصريف والفلتر", "Suction, discharge and strainer"),
        checklistPart("p${n}_drive", "الأحزمة أو الكوبلنق", "Belts or coupling"), checklistPart("p${n}_leaks", "التسريبات والأصوات", "Leaks and noise")))
}
internal fun checklistDefaultPicks(vararg secs: String) = DefaultChecklistCatalog.filter { it.id in secs }.flatMap { s -> s.parts.map { checklistPick(s.id, it.id) } }
internal val DefaultChecklistLibrary = ChecklistLibrary(DefaultChecklistCatalog, listOf(
    ChecklistType("mast_crown", "الماست والكراون", "Mast and crown", checklistDefaultPicks("crown", "travel", "hook", "elevators", "mast", "mast_base", "monkey", "slings", "hanging", "winches", "drill_line")),
    ChecklistType("bop_koomey", "البي أو بي والكومي", "BOP and Koomey", checklistDefaultPicks("bop", "koomey")),
    ChecklistType("mud_pumps", "مضخات الطين", "Mud pumps", checklistDefaultPicks("pump1", "pump2", "pump3"))
))

// ───── خيارات يضبطها الأدمن: أنواع الفحص (مسمى العمل)، وظائف المشاركين، أسباب العطل ─────
internal data class ChecklistOption(val name: String, val nameEn: String = "") {
    fun label(english: Boolean = appEnglish) = if (english) nameEn.ifBlank { name } else name
}
internal val DefaultChecklistKinds = listOf(ChecklistOption("فحص دوري", "Routine check"), ChecklistOption("فحص أسبوعي", "Weekly check"), ChecklistOption("ماست داون", "Mast down"),
    ChecklistOption("رق أب", "Rig up"), ChecklistOption("بعد رياح قوية أو حادث", "After high winds / incident"), ChecklistOption("فحص أصوات", "Noise check"))
// المنفّذ (الدرك مان) لا يُضاف مشاركًا — هو صاحب الفحص نفسه.
internal val DefaultChecklistRoles = listOf(ChecklistOption("مساعد حفار", "Assistant driller"), ChecklistOption("حفار", "Driller"),
    ChecklistOption("الكهربائي", "Electrician"), ChecklistOption("الميكانيكي", "Mechanic"), ChecklistOption("فلور مان", "Floorman"),
    ChecklistOption("رستبوت", "Roustabout"), ChecklistOption("مدستر", "Mud man"))
internal val DefaultChecklistFaultReasons = listOf(ChecklistOption("أصوات", "Noise"), ChecklistOption("تسريب", "Leak"), ChecklistOption("تآكل", "Wear"), ChecklistOption("كسر أو تشقق", "Broken / cracked"),
    ChecklistOption("مفقود", "Missing"), ChecklistOption("رخو أو غير مثبت", "Loose"), ChecklistOption("حرارة", "Overheating"), ChecklistOption("تشحيم ناقص", "Poor greasing"), ChecklistOption("صدأ", "Rust"))
internal const val CHECKLIST_KINDS = "checklistKinds"
internal const val CHECKLIST_ROLES = "checklistRoles"
internal const val CHECKLIST_REASONS = "checklistFaultReasons"
internal fun configChecklistOptions(config: JSONObject, key: String, defaults: List<ChecklistOption>): List<ChecklistOption> {
    val a = config.optJSONArray(key) ?: return defaults
    return (0 until a.length()).mapNotNull { i -> a.optJSONObject(i)?.let { o -> o.optString("name").trim().takeIf { it.isNotBlank() }?.let { ChecklistOption(it.take(80), o.optString("name_en").trim().take(80)) } } }
}
internal fun checklistOptionsPut(config: JSONObject, key: String, list: List<ChecklistOption>): JSONObject =
    config.put(key, JSONArray().apply { list.filter { it.name.isNotBlank() }.distinctBy { checklistNormName(it.name) }.forEach { put(JSONObject().put("name", it.name.trim()).put("name_en", it.nameEn.trim())) } })

/** خطورة العطل: بسيط (يُتابع) / يحتاج إصلاح / إيقاف العمل. */
internal val ChecklistSeverities = listOf("low", "fix", "stop")
internal val ChecklistNaColor = Color(0xFF64748B)
internal fun checklistSeverityLabel(key: String, english: Boolean = appEnglish) = when (key) {
    "low" -> if (english) "Minor (monitor)" else "بسيط (يُتابع)"; "stop" -> if (english) "Stop work" else "إيقاف العمل"; else -> if (english) "Needs repair" else "يحتاج إصلاح"
}
internal fun checklistSeverityColor(key: String) = when (key) { "low" -> Color(0xFFD97706); "stop" -> Color(0xFF991B1B); else -> Color(0xFFDC2626) }

internal fun checklistNormName(v: String) = v.trim().lowercase().replace(Regex("\\s+"), " ")
/** «الكراون» و«الكراون بلوك» موقع واحد؛ «مضخة الطين 1» و«مضخة الطين 10» لا. */
internal fun checklistSameName(a: String, b: String): Boolean { val x = checklistNormName(a); val y = checklistNormName(b); return x == y || x.startsWith("$y ") || y.startsWith("$x ") }

/** المكتبة الجديدة مكان القوائم التجريبية السابقة، مع نقل صورها حين يتطابق اسم الموقع أو الجزء — لا تضيع صورة رُفعت. */
internal fun checklistCarryImages(base: ChecklistLibrary, old: List<ChecklistSection>): ChecklistLibrary = base.copy(sections = base.sections.map { s ->
    val olds = old.filter { checklistSameName(it.name, s.name) }
    s.copy(image = s.image.ifBlank { olds.firstOrNull { it.image.isNotBlank() }?.image.orEmpty() },
        parts = s.parts.map { p -> p.copy(image = p.image.ifBlank { (olds + old).flatMap { it.parts }.firstOrNull { checklistNormName(it.name) == checklistNormName(p.name) && it.image.isNotBlank() }?.image.orEmpty() }) })
})

internal fun configChecklistLibrary(config: JSONObject): ChecklistLibrary {
    fun parts(a: JSONArray?) = (0 until (a?.length() ?: 0)).mapNotNull { i -> a?.optJSONObject(i)?.let { o -> o.optString("name").trim().takeIf { it.isNotBlank() }?.let { ChecklistPart(o.optString("id").ifBlank { "part$i" }, it, o.optString("name_en").trim(), o.optString("image").trim()) } } }
    fun sections(a: JSONArray?) = (0 until (a?.length() ?: 0)).mapNotNull { i -> a?.optJSONObject(i)?.let { o -> o.optString("name").trim().takeIf { it.isNotBlank() }?.let { ChecklistSection(o.optString("id").ifBlank { "sec$i" }, it, o.optString("name_en").trim(), parts(o.optJSONArray("parts")), o.optString("image").trim()) } } }
    val groups = config.optJSONArray("checklistGroups")
    if (groups != null) return ChecklistLibrary(sections(config.optJSONArray("checklistCatalog")), (0 until groups.length()).mapNotNull { i -> groups.optJSONObject(i)?.let { o -> o.optString("name").trim().takeIf { it.isNotBlank() }?.let {
        val pa = o.optJSONArray("picks"); ChecklistType(o.optString("id").ifBlank { "group$i" }, it, o.optString("name_en").trim(), (0 until (pa?.length() ?: 0)).mapNotNull { j -> pa?.optString(j)?.takeIf { p -> p.contains('|') } })
    } } })
    // قوائم ما قبل المجموعات (تجريبية): تحل مكانها المكتبة الجديدة، وتُنقل الصور بالاسم
    val old = sections(config.optJSONArray("checklistCatalog")) + (config.optJSONArray("checklistTemplates")?.let { a -> (0 until a.length()).flatMap { sections(a.optJSONObject(it)?.optJSONArray("sections")) } } ?: emptyList())
    return checklistCarryImages(DefaultChecklistLibrary, old)
}

/** يحفظ المكتبة (checklistCatalog) والمجموعات (checklistGroups). الجزء في مجموعة واحدة فقط، والاختيار لجزء محذوف يسقط. */
/** مفاتيح قوائم الفحص داخل إعدادات الصيانة. */
internal val ChecklistConfigKeys = listOf("checklistCatalog", "checklistGroups", "checklistTemplates", CHECKLIST_KINDS, CHECKLIST_ROLES, CHECKLIST_REASONS)
/** ينسخ مفاتيح قوائم الفحص من [from] إلى [into] كما هي (والمفتاح غير الموجود في [from] يُحذف من [into]). */
internal fun checklistCopyKeys(from: JSONObject, into: JSONObject): JSONObject {
    ChecklistConfigKeys.forEach { k -> if (from.has(k)) into.put(k, from.get(k)) else into.remove(k) }
    return into
}
/**
 * 1.0.176: حفظ إعدادات الصيانة بدمج آمن مع نسخة الخادم الحالية:
 *  • لا تُرسل سجلات الصيانة (maintenanceLog) أبدًا — كانت نسخة الجهاز القديمة تُرفض (409) إذا أضاف أحد سجلًا بعدها،
 *    فيفشل حفظ قوائم الفحص وتبقى الصور في جهاز الأدمن فقط.
 *  • قوائم الفحص تحفظ مفاتيحها فقط فوق نسخة الخادم، وشاشة الإعدادات تحفظ إعداداتها مع إبقاء قوائم الفحص كما في الخادم —
 *    فلا تمسح شاشة قديمة أو جهاز آخر عمل الأخرى.
 * يعيد الإعدادات المحفوظة (مع سجلات الجهاز كما كانت) لتحديث الذاكرة.
 */
internal suspend fun saveMaintenanceConfigMerged(session: Session, local: JSONObject, checklistsOnly: Boolean): JSONObject {
    val fresh = (Api.request("/maintenance", session = session).optJSONObject("data") ?: JSONObject()).apply { remove("maintenanceLog") }
    val out = if (checklistsOnly) checklistCopyKeys(local, fresh) else checklistCopyKeys(fresh, JSONObject(local.toString()).apply { remove("maintenanceLog") })
    Api.request("/maintenance", "PUT", JSONObject().put("data", out), session)
    return JSONObject(out.toString()).apply { local.optJSONArray("maintenanceLog")?.let { put("maintenanceLog", it) } }
}

internal fun checklistLibraryPut(config: JSONObject, lib: ChecklistLibrary): JSONObject {
    val valid = lib.sections.filter { it.name.isNotBlank() }.flatMap { s -> s.parts.filter { it.name.isNotBlank() }.map { checklistPick(s.id, it.id) } }.toSet()
    config.put("checklistCatalog", JSONArray().apply {
        lib.sections.filter { it.name.isNotBlank() }.forEach { s ->
            put(JSONObject().put("id", s.id).put("name", s.name.trim()).put("name_en", s.nameEn.trim()).apply { if (s.image.isNotBlank()) put("image", s.image) }.put("parts", JSONArray().apply {
                s.parts.filter { it.name.isNotBlank() }.forEach { pt -> put(JSONObject().put("id", pt.id).put("name", pt.name.trim()).put("name_en", pt.nameEn.trim()).apply { if (pt.image.isNotBlank()) put("image", pt.image) }) }
            }))
        }
    })
    val taken = HashSet<String>()
    config.put("checklistGroups", JSONArray().apply {
        lib.types.filter { it.name.isNotBlank() }.forEach { t -> put(JSONObject().put("id", t.id).put("name", t.name.trim()).put("name_en", t.nameEn.trim()).put("picks", JSONArray(t.picks.filter { it in valid && taken.add(it) }))) }
    })
    config.remove("checklistTemplates")
    return config
}

// ───── حقول الفحص المنفّذ ─────
internal fun checklistGroupNames(c: JSONObject): List<String> = (0 until (c.optJSONArray("groups")?.length() ?: 0)).mapNotNull { c.optJSONArray("groups")?.optString(it)?.trim()?.takeIf { s -> s.isNotBlank() } }
internal data class ChecklistCrew(val name: String, val role: String, val roleEn: String = "") {
    fun roleLabel(english: Boolean = appEnglish) = if (english) roleEn.ifBlank { role } else role
}
internal fun checklistCrew(c: JSONObject): List<ChecklistCrew> = (0 until (c.optJSONArray("crew")?.length() ?: 0)).mapNotNull { i ->
    c.optJSONArray("crew")?.optJSONObject(i)?.let { o -> o.optString("name").trim().takeIf { it.isNotBlank() }?.let { ChecklistCrew(it, o.optString("role").trim(), o.optString("role_en").trim()) } } }
internal fun checklistStopCount(c: JSONObject) = checklistParts(c).count { it.optString("status") == "fault" && it.optString("severity") == "stop" }

internal fun newChecklistId(prefix: String) = prefix + System.currentTimeMillis().toString(36) + (100..999).random()

// ───── سجلات الفحص (من الخادم + المنتظرة في طابور المزامنة) ─────
internal fun checklistParts(c: JSONObject): List<JSONObject> {
    val out = ArrayList<JSONObject>(); val secs = c.optJSONArray("sections") ?: return out
    for (i in 0 until secs.length()) { val ps = secs.optJSONObject(i)?.optJSONArray("parts") ?: continue; for (j in 0 until ps.length()) ps.optJSONObject(j)?.let(out::add) }
    return out
}
internal fun checklistOk(c: JSONObject) = if (c.has("okCount")) c.optInt("okCount") else checklistParts(c).count { it.optString("status") == "ok" }
internal fun checklistFault(c: JSONObject) = if (c.has("faultCount")) c.optInt("faultCount") else checklistParts(c).count { it.optString("status") == "fault" }
/** «لا ينطبق»: المعدة غير موجودة حاليًا — لا تُحسب عطلًا ولا سليمة. */
internal fun checklistNa(c: JSONObject) = checklistParts(c).count { it.optString("status") == "na" }
internal fun checklistTotal(c: JSONObject) = if (c.optInt("totalCount") > 0) c.optInt("totalCount") else checklistParts(c).size
internal fun checklistMillis(c: JSONObject) = runCatching { Instant.parse(c.optString("createdAt")).toEpochMilli() }.getOrDefault(0L)
internal fun checklistSearchText(c: JSONObject): String = buildString {
    append(c.optString("title")).append(' ').append(checklistGroupNames(c).joinToString(" ")).append(' ').append(checklistCrew(c).joinToString(" ") { it.name + " " + it.role }).append(' ').append(c.optString("createdBy")).append(' ').append(c.optString("createdAt").take(10))
    val secs = c.optJSONArray("sections")
    for (i in 0 until (secs?.length() ?: 0)) secs?.optJSONObject(i)?.let { s -> append(' ').append(s.optString("name")).append(' ').append(s.optString("name_en")) }
    checklistParts(c).forEach { append(' ').append(it.optString("name")).append(' ').append(it.optString("name_en")).append(' ').append(it.optString("note")).append(' ').append(it.optString("reason")) }
}
/** بطاقة ملخص للإرفاق مع التسليم. */
internal fun checklistRef(c: JSONObject): JSONObject = JSONObject().put("clientId", c.optString("clientId")).put("id", c.optLong("id"))
    .put("title", c.optString("title")).put("groups", checklistGroupNames(c).joinToString(" + ")).put("stop", checklistStopCount(c)).put("ok", checklistOk(c)).put("fault", checklistFault(c)).put("total", checklistTotal(c)).put("at", c.optString("createdAt"))

internal fun handoverChecklistRefs(h: JSONObject): List<JSONObject> = (0 until (h.optJSONArray("checklists")?.length() ?: 0)).mapNotNull { h.optJSONArray("checklists")?.optJSONObject(it) }.filter { it.optString("clientId").isNotBlank() }

/** حامل الجلسة الحالية لأقسام لا تمر عبر MainActivity (الفحص). يُضبط مع قواعد الوصول. */
internal object CurrentSession { @Volatile var value: Session? = null; @Volatile var people: List<String> = emptyList() }

internal object ChecklistStore {
    private const val CACHE_KEY = "checklists_cache"
    var server by mutableStateOf<List<JSONObject>>(emptyList()); private set
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf(""); private set
    var revision by mutableStateOf(0); private set
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("androidplus_data_cache", Context.MODE_PRIVATE)

    fun restore(ctx: Context) {
        if (server.isNotEmpty()) return
        cachedJson(prefs(ctx), CACHE_KEY)?.optJSONArray("checklists")?.let { a -> server = (0 until a.length()).mapNotNull { a.optJSONObject(it) } }
    }
    fun pending(ctx: Context, actor: String): List<JSONObject> = if (actor.isBlank()) emptyList() else
        readOfflineOutbox(prefs(ctx), actor).filter { it.optString("type") == CHECKLIST_OP && it.optString("status") != "synced" }
            .mapNotNull { op -> op.optJSONObject("payload")?.optJSONObject("checklist")?.let { JSONObject(it.toString()).put("_pending", true).put("_problem", if (isQueueProblem(op)) op.optString("statusMessage") else "").put("createdBy", actor) } }
    /** القائمة المعروضة: المنتظر أولًا ثم ما في الخادم (بلا تكرار)، الأحدث أولًا. */
    fun all(ctx: Context, actor: String): List<JSONObject> {
        val p = pending(ctx, actor); val ids = p.map { it.optString("clientId") }.toSet()
        return (p + server.filter { it.optString("clientId") !in ids }).sortedByDescending { checklistMillis(it) }
    }
    private var lastRefreshMs = 0L
    /** طلب واحد لقائمة الفحوصات — ولا يتكرر قبل دقيقة إلا عند الحاجة (force بعد رفع فحص). لا مؤقتات ولا ربط بردود الخادم. */
    suspend fun refresh(ctx: Context, session: Session?, force: Boolean = false) {
        val s = session ?: return
        val now = System.currentTimeMillis()
        if (!force && server.isNotEmpty() && now - lastRefreshMs < 60_000L) return
        lastRefreshMs = now
        loading = true
        try {
            val j = Api.request("/checklists?limit=100", session = s)
            val a = j.optJSONArray("checklists") ?: JSONArray()
            server = (0 until a.length()).mapNotNull { a.optJSONObject(it) }
            withContext(Dispatchers.IO) { saveCachedJson(prefs(ctx), CACHE_KEY, JSONObject().put("checklists", a)) }
            error = ""
        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: Exception) { error = if (isNetworkFailure(e)) "" else (e as? ApiHttpException)?.message.orEmpty() }
        finally { loading = false; revision++ }
    }
    /** يضع الفحص في طابور المزامنة (نفس طابور التسليم) ثم يطلب الرفع فورًا. */
    fun submit(ctx: Context, actor: String, checklist: JSONObject) {
        check(actor.isNotBlank()) { tr("سجّل الدخول قبل الحفظ", "Sign in before saving") }
        val opId = checklist.optString("clientId").ifBlank { UUID.randomUUID().toString() }
        checklist.put("clientId", opId)
        mutateOfflineOutbox(prefs(ctx), actor) { rows ->
            if (rows.none { it.optString("operationId") == opId }) rows.add(JSONObject().put("operationId", opId).put("actor", actor).put("type", CHECKLIST_OP)
                .put("eventAt", checklist.optString("createdAt").ifBlank { Instant.now().toString() }).put("payload", JSONObject().put("checklist", checklist)).put("status", "pending").put("statusMessage", ""))
        }
        enqueueOfflineSync(ctx, actor)
        revision++
    }
    fun discardPending(ctx: Context, actor: String, clientId: String) {
        mutateOfflineOutbox(prefs(ctx), actor) { rows -> rows.removeAll { it.optString("type") == CHECKLIST_OP && it.optString("operationId") == clientId } }
        revision++
    }
    suspend fun delete(session: Session, id: Long) {
        Api.request("/checklists/$id", "DELETE", null, session)
        server = server.filter { it.optLong("id") != id }
        revision++
    }
    suspend fun findByClientId(ctx: Context, session: Session?, clientId: String): JSONObject? {
        all(ctx, session?.username.orEmpty()).firstOrNull { it.optString("clientId") == clientId }?.let { return it }
        val s = session ?: return null
        return runCatching { Api.request("/checklists/client/$clientId", session = s).optJSONObject("checklist") }.getOrNull()
    }
}
