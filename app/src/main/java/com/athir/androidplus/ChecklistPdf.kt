package com.athir.androidplus

import org.json.JSONObject

/*
 * 1.0.175: PDF قائمة الفحص — نفس أسلوب تقرير الصيانة (HTML → طباعة/حفظ PDF من أندرويد).
 * الرأس: نوع الفحص + المجموعات + التاريخ + المنفّذ والمشاركون بمسمياتهم. مؤشرات (الأجزاء/يعمل/معطل/إيقاف العمل)،
 * الأعطال أولًا مرتبة بالخطورة (إيقاف العمل أعلاها) مع السبب، ثم كل موقع جدولًا مرقّمًا، ثم توقيع لكل مشارك.
 */
internal fun buildChecklistHtml(c: JSONObject, english: Boolean): String {
    fun t(ar: String, en: String) = if (english) en else ar
    fun name(o: JSONObject) = if (english) o.optString("name_en").ifBlank { o.optString("name") } else o.optString("name")
    val ok = checklistOk(c); val fault = checklistFault(c); val total = checklistTotal(c); val stop = checklistStopCount(c)
    val crew = checklistCrew(c)
    fun sev(p: JSONObject) = p.optString("severity").ifBlank { "fix" }
    fun sevTag(p: JSONObject) = "<span class='tag ${when (sev(p)) { "stop" -> "stop"; "low" -> "low"; else -> "red" }}'>${reportEsc(checklistSeverityLabel(sev(p), english))}</span>"
    val secs = c.optJSONArray("sections")
    val sections = (0 until (secs?.length() ?: 0)).mapNotNull { secs?.optJSONObject(it) }
    fun parts(s: JSONObject) = (0 until (s.optJSONArray("parts")?.length() ?: 0)).mapNotNull { s.optJSONArray("parts")?.optJSONObject(it) }
    fun photos(p: JSONObject) = (0 until (p.optJSONArray("photos")?.length() ?: 0)).mapNotNull { p.optJSONArray("photos")?.optString(it)?.takeIf { u -> u.startsWith("https://") } }
    val sb = StringBuilder()
    sb.append("<!DOCTYPE html><html lang='${if (english) "en" else "ar"}' dir='${if (english) "ltr" else "rtl"}'><head><meta charset='utf-8'><style>")
    sb.append("""
@page{size:A4;margin:12mm 11mm}
*{box-sizing:border-box}body{font-family:'Noto Naskh Arabic','Noto Sans Arabic','Segoe UI',sans-serif;color:#0F172A;margin:0;font-size:12px;line-height:1.5}
.hero{background:linear-gradient(120deg,#14532D,#15803D);color:#fff;border-radius:14px;padding:16px 18px;margin-bottom:12px}
.hero h1{margin:0;font-size:20px}.hero .sub{opacity:.9;font-size:12px;margin-top:3px}.hero .meta{display:flex;gap:14px;flex-wrap:wrap;margin-top:8px;font-size:11px}
.kpis{display:grid;grid-template-columns:repeat(5,1fr);gap:8px;margin-bottom:6px}
.kpi{background:#F8FAFC;border:1px solid #E2E8F0;border-radius:10px;padding:8px 6px;text-align:center}
.kv{font-size:20px;font-weight:800}.kl{font-size:10.5px;color:#475569;font-weight:600}
section{margin-top:14px}
h2{font-size:14.5px;margin:0 0 8px;padding-bottom:5px;border-bottom:2px solid;display:flex;align-items:center;gap:7px}
h2 small{font-size:10px;color:#64748B;font-weight:500;margin-inline-start:auto}
.num{display:inline-block;color:#fff;border-radius:50%;width:20px;height:20px;text-align:center;font-size:11px;line-height:20px}
table{width:100%;border-collapse:collapse;font-size:11.5px}
th{background:#F1F5F9;color:#334155;text-align:start;padding:6px 7px;border-bottom:1px solid #CBD5E1;font-weight:700}
td{padding:6px 7px;border-bottom:1px solid #EEF2F7;vertical-align:top}
tr{page-break-inside:avoid}
.tag{display:inline-block;border-radius:20px;padding:1px 9px;font-size:10px;font-weight:700;color:#fff}
.green{background:#16A34A}.stop{background:#991B1B}.low{background:#D97706}.red{background:#DC2626}.amber{background:#D97706}.gray{background:#64748B}
.note{color:#B91C1C;font-size:10.5px;margin-top:2px}
.thumbs img{width:86px;height:64px;object-fit:cover;border-radius:6px;margin:3px 3px 0 0;border:1px solid #E2E8F0}
.pimg{width:38px;height:38px;object-fit:cover;border-radius:6px;border:1px solid #E2E8F0}
.alert{background:#FEF2F2;border:1px solid #FECACA;border-inline-start:5px solid #DC2626;border-radius:10px;padding:8px 10px}
.okbox{background:#F0FDF4;border:1px solid #BBF7D0;border-inline-start:5px solid #16A34A;border-radius:10px;padding:8px 10px;color:#166534}
.sign{display:grid;grid-template-columns:1fr 1fr;gap:18px;margin-top:22px;font-size:11px}.sign div{border-top:1px solid #94A3B8;padding-top:5px;color:#475569}
.foot{margin-top:16px;padding-top:6px;border-top:1px solid #E2E8F0;font-size:9.5px;color:#94A3B8;display:flex;justify-content:space-between}
""")
    sb.append("</style></head><body>")
    sb.append("<div class='hero'><h1>${reportEsc(c.optString("title"))}</h1><div class='sub'>${reportEsc(checklistGroupNames(c).joinToString(" + ").ifBlank { t("قائمة الفحص", "Checklist") })}</div>")
    sb.append("<div class='meta'><span>${t("التاريخ", "Date")}: <b>${reportEsc(checklistWhen(c))}</b></span><span>${t("المنفّذ", "Checked by")}: <b>${reportEsc(c.optString("createdBy"))}</b></span>" + crew.joinToString("") { "<span>${reportEsc(it.roleLabel(english))}: <b>${reportEsc(it.name)}</b></span>" } + "</div></div>")
    fun kpi(label: String, v: String, color: String) = "<div class='kpi'><div class='kv' style='color:$color'>$v</div><div class='kl'>${reportEsc(label)}</div></div>"
    sb.append("<div class='kpis'>").append(kpi(t("الأجزاء", "Parts"), "$total", "#0F172A")).append(kpi(t("يعمل", "OK"), "$ok", "#16A34A")).append(kpi(t("معطل", "Faulty"), "$fault", if (fault > 0) "#DC2626" else "#16A34A")).append(kpi(t("لا ينطبق", "N/A"), "${checklistNa(c)}", "#64748B")).append(kpi(t("إيقاف العمل", "Stop work"), "$stop", if (stop > 0) "#991B1B" else "#16A34A")).append("</div>")
    var n = 0
    // ملخص الأعطال أولًا (الأهم للقارئ)
    val faults = sections.flatMap { s -> parts(s).filter { it.optString("status") == "fault" }.map { s to it } }.sortedBy { (_, p) -> when (sev(p)) { "stop" -> 0; "fix" -> 1; else -> 2 } }
    sb.append("<section><h2 style='border-color:#DC2626'><span class='num' style='background:#DC2626'>${++n}</span>${t("الأعطال", "Faults")}<small>${faults.size}</small></h2>")
    if (faults.isEmpty()) sb.append("<div class='okbox'>${t("كل الأجزاء تعمل.", "All parts are OK.")}</div>")
    else {
        sb.append("<div class='alert'><table><tr><th>${t("الموقع", "Location")}</th><th>${t("الجزء", "Part")}</th><th>${t("السبب", "Reason")}</th><th>${t("الخطورة", "Severity")}</th><th>${t("التفاصيل", "Details")}</th></tr>")
        faults.forEach { (s, p) ->
            val shots = photos(p)
            sb.append("<tr><td>${reportEsc(name(s))}</td><td><b>${reportEsc(name(p))}</b></td><td>${reportEsc(p.optString("reason").ifBlank { "—" })}</td><td>${sevTag(p)}</td><td>${reportEsc(p.optString("note").ifBlank { "—" })}")
            if (shots.isNotEmpty()) sb.append("<div class='thumbs'>").append(shots.joinToString("") { "<img src='${reportEsc(it)}'>" }).append("</div>")
            sb.append("</td></tr>")
        }
        sb.append("</table></div>")
    }
    sb.append("</section>")
    sections.forEach { s ->
        val ps = parts(s); val sf = ps.count { it.optString("status") == "fault" }
        val color = if (sf > 0) "#DC2626" else "#15803D"
        val simg = s.optString("image").takeIf { it.startsWith("https://") }?.let { "<img class='pimg' src='${reportEsc(it)}'>" } ?: ""
        sb.append("<section><h2 style='border-color:$color'><span class='num' style='background:$color'>${++n}</span>$simg${reportEsc(name(s))}<small>${ps.count { it.optString("status") == "ok" }}/${ps.size} ${t("يعمل", "OK")}</small></h2>")
        sb.append("<table><tr><th style='width:6%'>#</th><th style='width:9%'></th><th>${t("الجزء", "Part")}</th><th style='width:15%'>${t("الحالة", "Status")}</th></tr>")
        ps.forEachIndexed { i, p ->
            val st = p.optString("status")
            val tag = when (st) { "ok" -> "<span class='tag green'>${t("يعمل", "OK")}</span>"; "fault" -> "<span class='tag red'>${t("معطل", "Faulty")}</span>"; "na" -> "<span class='tag gray'>${t("لا ينطبق", "N/A")}</span>"; else -> "<span class='tag amber'>${t("لم يُفحص", "Not checked")}</span>" }
            val img = p.optString("image").takeIf { it.startsWith("https://") }?.let { "<img class='pimg' src='${reportEsc(it)}'>" } ?: ""
            sb.append("<tr><td>${i + 1}</td><td>$img</td><td>${reportEsc(name(p))}")
            if (st == "fault") sb.append("<div class='note'>${reportEsc(listOf(p.optString("reason"), checklistSeverityLabel(sev(p), english), p.optString("note")).filter { it.isNotBlank() }.joinToString(" · "))}</div>")
            sb.append("</td><td>$tag</td></tr>")
        }
        sb.append("</table></section>")
    }
    sb.append("<div class='sign'><div>${t("المنفّذ", "Checked by")}: ${reportEsc(c.optString("createdBy"))}</div>")
    crew.forEach { sb.append("<div>${reportEsc(it.roleLabel(english))}: ${reportEsc(it.name)}</div>") }
    sb.append("<div>${t("المراجع / التوقيع", "Reviewed / signature")}:</div></div>")
    sb.append("<div class='foot'><span>${reportEsc(t("النظام المتكامل – مخزن وصيانة", "Integrated system"))}</span><span>${reportEsc(c.optString("clientId").take(8))}</span></div>")
    sb.append("</body></html>")
    return sb.toString()
}
