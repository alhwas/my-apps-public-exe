package com.athir.androidplus

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Locale

/*
 * 1.0.156: تقرير صيانة احترافي PDF.
 * - يُبنى HTML (جداول + مخططات SVG/CSS ملونة) من البيانات المحفوظة في الهاتف عند الضغط فقط.
 * - يحوّله Android نفسه إلى PDF عبر نافذة الطباعة/الحفظ (WebView.createPrintDocumentAdapter) — بلا مكتبات وبلا Worker.
 */

internal fun reportEsc(s: String): String = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

/** وقت السيرفر: ISO أو «yyyy-MM-dd HH:mm:ss» (UTC). */
internal fun reportParseMillis(value: String): Long? {
    val v = value.trim(); if (v.isEmpty()) return null
    runCatching { return Instant.parse(v).toEpochMilli() }
    runCatching { return LocalDateTime.parse(v.replace(' ', 'T').take(19)).atZone(ZoneId.of("UTC")).toInstant().toEpochMilli() }
    runCatching { return LocalDate.parse(v.take(10)).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() }
    return null
}

internal data class ReportPeriod(val from: LocalDate, val to: LocalDate) {
    val days get() = ChronoUnit.DAYS.between(from, to).toInt() + 1
}

internal data class ReportLog(val e: MaintenanceEntry, val at: LocalDateTime, val pump: String, val type: String, val night: Boolean, val shift: String, val employee: String)

internal val ReportChartColors = listOf("#2563EB", "#0F766E", "#EA580C", "#7C3AED", "#DB2777", "#0891B2", "#65A30D", "#CA8A04", "#DC2626", "#475569")

@Suppress("LongMethod")
internal fun buildMaintenanceReportHtml(logsAll: List<MaintenanceEntry>, orders: List<WorkOrder>, config: JSONObject, period: ReportPeriod, english: Boolean, generatedBy: String): String {
    fun t(ar: String, en: String) = if (english) en else ar
    val zone = ZoneId.systemDefault()
    val now = System.currentTimeMillis()
    // ── السجلات ضمن الفترة ──
    val logs = logsAll.mapNotNull { e ->
        val ms = maintenanceTimestampMillis(e.raw).takeIf { it > 0 } ?: return@mapNotNull null
        val at = Instant.ofEpochMilli(ms).atZone(zone).toLocalDateTime()
        if (at.toLocalDate().isBefore(period.from) || at.toLocalDate().isAfter(period.to)) return@mapNotNull null
        val phase = e.raw.optString("shiftPhase")
        val night = if (phase.isNotBlank()) phase == "night" else at.hour < 6 || at.hour >= 18
        ReportLog(e, at, e.raw.optString("pump", e.raw.optString("assetCode")).trim().ifBlank { t("غير محدد", "Unspecified") },
            maintenanceTypeLabel(e.raw.optString("workType").ifBlank { e.title }, ::t).ifBlank { t("غير محدد", "Unspecified") },
            night, normalizeShiftCode(e.raw.optString("shiftCode")), e.raw.optString("employee").ifBlank { e.person }.trim())
    }.sortedBy { it.at }
    val completedLogs = logs.count { maintenanceStatusGroup(it.e.status) == "completed" }
    val periodOrders = orders.filter { o -> reportParseMillis(o.date)?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }?.let { !it.isBefore(period.from) && !it.isAfter(period.to) } ?: false }
    val openOrders = orders.filter { isActiveOrder(it) }
    val urgentOpen = openOrders.count { it.priority.equals("urgent", true) }
    val closedDurations = periodOrders.mapNotNull { o ->
        if (maintenanceStatusGroup(o.status) != "completed") return@mapNotNull null
        val a = reportParseMillis(o.date) ?: return@mapNotNull null
        val b = reportParseMillis(o.raw.optString("completed_at")) ?: return@mapNotNull null
        ((b - a) / 3_600_000.0).takeIf { it >= 0 }
    }
    val avgHours = closedDurations.takeIf { it.isNotEmpty() }?.average()
    fun durationLabel(h: Double): String = if (h >= 48) t("${"%.1f".format(Locale.US, h / 24)} يوم", "${"%.1f".format(Locale.US, h / 24)} d") else t("${"%.0f".format(Locale.US, h)} ساعة", "${"%.0f".format(Locale.US, h)} h")
    val completionPct = if (logs.isEmpty()) 0 else (completedLogs * 100 / logs.size)

    // ── الأعطال المتكررة: نفس المعدة ونفس النوع مرتين فأكثر خلال 30 يومًا ──
    data class Repeat(val pump: String, val type: String, val dates: List<LocalDateTime>)
    val repeats = logs.groupBy { it.pump to it.type }.mapNotNull { (k, list) ->
        val sorted = list.map { it.at }.sorted()
        val hit = sorted.zipWithNext().any { (a, b) -> ChronoUnit.DAYS.between(a, b) <= 30 }
        if (sorted.size >= 2 && hit) Repeat(k.first, k.second, sorted) else null
    }.sortedByDescending { it.dates.size }

    // ── تجميعات ──
    val byPump = logs.groupingBy { it.pump }.eachCount().entries.sortedByDescending { it.value }
    val byType = logs.groupingBy { it.type }.eachCount().entries.sortedByDescending { it.value }
    val byShift = logs.groupingBy { it.shift.ifBlank { "—" } }.eachCount().entries.sortedBy { it.key }
    val byEmployee = logs.filter { it.employee.isNotBlank() }.groupingBy { it.employee }.eachCount().entries.sortedByDescending { it.value }
    val partsUsed = HashMap<String, Int>()
    logs.forEach { l ->
        val arr = l.e.raw.optJSONArray("usedParts") ?: return@forEach
        for (i in 0 until arr.length()) {
            val p = arr.optJSONObject(i) ?: continue
            val name = (if (english) p.optString("name_en") else "").ifBlank { p.optString("name_ar").ifBlank { p.optString("item_name").ifBlank { p.optString("name") } } }.trim()
            if (name.isNotBlank()) partsUsed[name] = (partsUsed[name] ?: 0) + p.optInt("quantity", p.optInt("qty", 1)).coerceAtLeast(1)
        }
    }
    val topParts = partsUsed.entries.sortedByDescending { it.value }.take(12)
    val partLife = runCatching { computePartLifeDue(config, logsAll) }.getOrDefault(emptyList())
    val lifeAlerts = partLife.filter { it.overdue(now) || it.near(now) }

    // ── مخطط يومي (أو أسبوعي للفترات الطويلة) ──
    val weekly = period.days > 35
    val buckets: List<Pair<String, Pair<Int, Int>>> = if (!weekly) (0 until period.days).map { i ->
        val d = period.from.plusDays(i.toLong()); val dayLogs = logs.filter { it.at.toLocalDate() == d }
        "${d.dayOfMonth}/${d.monthValue}" to (dayLogs.count { !it.night } to dayLogs.count { it.night })
    } else (0 until (period.days + 6) / 7).map { w ->
        val s = period.from.plusDays(7L * w); val e = s.plusDays(6)
        val wl = logs.filter { !it.at.toLocalDate().isBefore(s) && !it.at.toLocalDate().isAfter(e) }
        "${s.dayOfMonth}/${s.monthValue}" to (wl.count { !it.night } to wl.count { it.night })
    }

    fun barsSvg(): String {
        if (buckets.isEmpty()) return ""
        val w = 700; val h = 190; val pad = 26; val maxV = buckets.maxOf { it.second.first + it.second.second }.coerceAtLeast(1)
        val slot = (w - pad * 2).toDouble() / buckets.size; val bw = (slot * .62).coerceAtMost(26.0)
        val sb = StringBuilder("<svg viewBox='0 0 $w ${h + 24}' class='chart' xmlns='http://www.w3.org/2000/svg'>")
        for (g in 0..4) { val y = pad + (h - pad * 2) * g / 4.0; sb.append("<line x1='$pad' x2='${w - pad}' y1='$y' y2='$y' stroke='#E5E7EB' stroke-width='1'/>") }
        buckets.forEachIndexed { i, (label, v) ->
            val x = pad + slot * i + (slot - bw) / 2; val base = (h - pad).toDouble()
            val hd = (h - pad * 2) * v.first.toDouble() / maxV; val hn = (h - pad * 2) * v.second.toDouble() / maxV
            if (v.first > 0) sb.append("<rect x='$x' y='${base - hd}' width='$bw' height='$hd' rx='3' fill='#F59E0B'/>")
            if (v.second > 0) sb.append("<rect x='$x' y='${base - hd - hn}' width='$bw' height='$hn' rx='3' fill='#4F46E5'/>")
            val total = v.first + v.second
            if (total > 0) sb.append("<text x='${x + bw / 2}' y='${base - hd - hn - 4}' font-size='10' text-anchor='middle' fill='#334155' font-weight='700'>$total</text>")
            if (buckets.size <= 16 || i % ((buckets.size + 15) / 16) == 0) sb.append("<text x='${x + bw / 2}' y='${h + 8}' font-size='9' text-anchor='middle' fill='#64748B'>${reportEsc(label)}</text>")
        }
        return sb.append("</svg>").toString()
    }

    fun donutSvg(entries: List<Map.Entry<String, Int>>): String {
        val total = entries.sumOf { it.value }.coerceAtLeast(1); val r = 60.0; val c = 2 * Math.PI * r
        var offset = 0.0
        val sb = StringBuilder("<svg viewBox='0 0 160 160' class='donut' xmlns='http://www.w3.org/2000/svg'><g transform='rotate(-90 80 80)'>")
        entries.take(8).forEachIndexed { i, e ->
            val len = c * e.value / total
            sb.append("<circle cx='80' cy='80' r='$r' fill='none' stroke='${ReportChartColors[i % ReportChartColors.size]}' stroke-width='26' stroke-dasharray='$len ${c - len}' stroke-dashoffset='${-offset}'/>")
            offset += len
        }
        return sb.append("</g><text x='80' y='78' text-anchor='middle' font-size='22' font-weight='800' fill='#0F172A'>${entries.sumOf { it.value }}</text><text x='80' y='96' text-anchor='middle' font-size='10' fill='#64748B'>${t("عمل", "jobs")}</text></svg>").toString()
    }

    fun hBars(entries: List<Map.Entry<String, Int>>, color: (Int) -> String, highlightTop: Boolean = false): String {
        if (entries.isEmpty()) return "<p class='muted'>${t("لا توجد بيانات في هذه الفترة.", "No data in this period.")}</p>"
        val maxV = entries.maxOf { it.value }.coerceAtLeast(1)
        return entries.mapIndexed { i, e ->
            val pct = e.value * 100 / maxV
            val top = highlightTop && i == 0 && entries.size > 1
            "<div class='hbar${if (top) " top" else ""}'><span class='hl'>${reportEsc(e.key)}${if (top) " <b class='tag red'>${t("الأكثر", "Most")}</b>" else ""}</span><span class='track'><i style='width:$pct%;background:${color(i)}'></i></span><span class='hv'>${e.value}</span></div>"
        }.joinToString("")
    }

    fun kpi(label: String, value: String, color: String, sub: String = "") =
        "<div class='kpi' style='border-top:4px solid $color'><div class='kv' style='color:$color'>${reportEsc(value)}</div><div class='kl'>${reportEsc(label)}</div>${if (sub.isNotBlank()) "<div class='ks'>${reportEsc(sub)}</div>" else ""}</div>"

    fun section(n: Int, title: String, color: String, body: String, note: String = "") =
        "<section><h2 style='border-color:$color'><span class='num' style='background:$color'>$n</span>${reportEsc(title)}${if (note.isNotBlank()) "<small>${reportEsc(note)}</small>" else ""}</h2>$body</section>"

    val fmtDate = { d: LocalDate -> "${d.dayOfMonth}/${d.monthValue}/${d.year}" }
    val fmtDt = { d: LocalDateTime -> "${d.dayOfMonth}/${d.monthValue} ${"%02d:%02d".format(Locale.US, d.hour, d.minute)}" }
    val dir = if (english) "ltr" else "rtl"
    var n = 0
    val sb = StringBuilder()
    sb.append("""<!DOCTYPE html><html lang='${if (english) "en" else "ar"}' dir='$dir'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width'>
<style>
@page{size:A4;margin:12mm 11mm}
*{box-sizing:border-box}body{font-family:'Noto Naskh Arabic','Noto Sans Arabic','Segoe UI',sans-serif;color:#0F172A;margin:0;font-size:12px;line-height:1.5}
.hero{background:linear-gradient(120deg,#0B3B5C,#0F766E);color:#fff;border-radius:14px;padding:16px 18px;margin-bottom:12px}
.hero h1{margin:0;font-size:21px}.hero .sub{opacity:.9;font-size:12px;margin-top:3px}.hero .meta{display:flex;gap:14px;flex-wrap:wrap;margin-top:8px;font-size:11px;opacity:.95}
.kpis{display:grid;grid-template-columns:repeat(5,1fr);gap:7px;margin-bottom:6px}
.kpi{background:#F8FAFC;border:1px solid #E2E8F0;border-radius:10px;padding:8px 6px;text-align:center}
.kv{font-size:19px;font-weight:800}.kl{font-size:10.5px;color:#475569;font-weight:600}.ks{font-size:9.5px;color:#94A3B8}
section{margin-top:14px;page-break-inside:avoid}
h2{font-size:14.5px;margin:0 0 8px;padding-bottom:5px;border-bottom:2px solid;display:flex;align-items:center;gap:7px}
h2 small{font-size:10px;color:#64748B;font-weight:500;margin-inline-start:auto}
.num{display:inline-block;color:#fff;border-radius:50%;width:20px;height:20px;text-align:center;font-size:11px;line-height:20px}
table{width:100%;border-collapse:collapse;font-size:11px}
th{background:#F1F5F9;color:#334155;text-align:start;padding:6px 7px;border-bottom:1px solid #CBD5E1;font-weight:700}
td{padding:5px 7px;border-bottom:1px solid #EEF2F7;vertical-align:top}
tr:nth-child(even) td{background:#FAFCFE}
.tag{display:inline-block;border-radius:20px;padding:1px 8px;font-size:9.5px;font-weight:700;color:#fff}
.red{background:#DC2626}.orange{background:#EA580C}.amber{background:#D97706}.green{background:#16A34A}.blue{background:#2563EB}.gray{background:#64748B}.indigo{background:#4F46E5}
.alert{background:#FEF2F2;border:1px solid #FECACA;border-inline-start:5px solid #DC2626;border-radius:10px;padding:8px 10px}
.ok{background:#F0FDF4;border:1px solid #BBF7D0;border-inline-start:5px solid #16A34A;border-radius:10px;padding:8px 10px;color:#166534}
.chart{width:100%;height:auto}.legend{display:flex;gap:14px;font-size:10.5px;color:#475569;margin-top:2px}.legend i{display:inline-block;width:10px;height:10px;border-radius:3px;margin-inline-end:4px;vertical-align:middle}
.two{display:grid;grid-template-columns:1fr 1fr;gap:12px}
.donutwrap{display:flex;gap:12px;align-items:center}.donut{width:140px;height:140px;flex:none}
.hbar{display:grid;grid-template-columns:34% 1fr 34px;gap:6px;align-items:center;margin:4px 0;font-size:11px}
.hbar .track{background:#F1F5F9;border-radius:6px;height:12px;overflow:hidden}.hbar .track i{display:block;height:100%;border-radius:6px}
.hbar .hv{font-weight:800;text-align:center}.hbar.top .hl{font-weight:800;color:#B91C1C}
.muted{color:#94A3B8;font-size:11px}
.foot{margin-top:16px;padding-top:6px;border-top:1px solid #E2E8F0;font-size:9.5px;color:#94A3B8;display:flex;justify-content:space-between}
</style></head><body>""")
    sb.append("<div class='hero'><h1>${t("تقرير الصيانة", "Maintenance report")}</h1><div class='sub'>${reportEsc(t("النظام المتكامل – مخزن وصيانة", "Integrated system – inventory & maintenance"))}</div>")
    sb.append("<div class='meta'><span>${t("الفترة", "Period")}: <b>${fmtDate(period.from)} – ${fmtDate(period.to)}</b> (${period.days} ${t("يوم", "days")})</span><span>${t("أعدّه", "Prepared by")}: <b>${reportEsc(generatedBy)}</b></span><span>${t("تاريخ الإصدار", "Issued")}: <b>${fmtDt(LocalDateTime.now())}</b></span></div></div>")
    sb.append("<div class='kpis'>")
    sb.append(kpi(t("أعمال الصيانة", "Maintenance jobs"), logs.size.toString(), "#2563EB", t("نهار ${logs.count { !it.night }} · ليل ${logs.count { it.night }}", "Day ${logs.count { !it.night }} · Night ${logs.count { it.night }}")))
    sb.append(kpi(t("نسبة الإنجاز", "Completion"), "$completionPct%", if (completionPct >= 85) "#16A34A" else if (completionPct >= 60) "#D97706" else "#DC2626", t("$completedLogs مكتمل", "$completedLogs completed")))
    sb.append(kpi(t("أوامر مفتوحة", "Open orders"), openOrders.size.toString(), if (openOrders.isEmpty()) "#16A34A" else "#EA580C", t("الآن", "now")))
    sb.append(kpi(t("متوسط زمن الإنجاز", "Avg time to close"), avgHours?.let(::durationLabel) ?: "—", "#0F766E", t("${closedDurations.size} أمر مغلق", "${closedDurations.size} closed")))
    sb.append(kpi(t("عاجل مفتوح", "Urgent open"), urgentOpen.toString(), if (urgentOpen > 0) "#DC2626" else "#16A34A", if (repeats.isNotEmpty()) t("${repeats.size} عطل متكرر", "${repeats.size} repeat") else ""))
    sb.append("</div>")

    // 1. الأعطال المتكررة
    sb.append(section(++n, t("الأعطال المتكررة", "Repeat failures"), "#DC2626",
        if (repeats.isEmpty()) "<div class='ok'>✔ ${t("لا توجد أعطال متكررة لنفس المعدة ونفس النوع خلال 30 يومًا.", "No repeat failures of the same type on the same equipment within 30 days.")}</div>"
        else "<div class='alert'><b>${t("انتباه:", "Attention:")}</b> ${t("هذه الأعطال تكررت على نفس المعدة خلال 30 يومًا — قد يكون السبب الجذري لم يُعالج.", "These failures recurred on the same equipment within 30 days — the root cause may not be fixed.")}</div>" +
            "<table style='margin-top:6px'><tr><th>${t("المعدة", "Equipment")}</th><th>${t("نوع العمل", "Work type")}</th><th>${t("مرات", "Times")}</th><th>${t("التواريخ", "Dates")}</th></tr>" +
            repeats.take(15).joinToString("") { r -> "<tr><td><b>${reportEsc(r.pump)}</b></td><td>${reportEsc(r.type)}</td><td><span class='tag ${if (r.dates.size >= 3) "red" else "orange"}'>${r.dates.size}×</span></td><td>${r.dates.joinToString(" · ") { fmtDt(it) }}</td></tr>" } + "</table>",
        t("نفس المعدة + نفس النوع ≤ 30 يومًا", "same equipment + type ≤ 30 days")))

    // 2. الأعمال حسب الأيام
    sb.append(section(++n, if (weekly) t("الأعمال أسبوعيًا", "Jobs per week") else t("الأعمال يوميًا", "Jobs per day"), "#F59E0B",
        if (logs.isEmpty()) "<p class='muted'>${t("لا توجد أعمال في هذه الفترة.", "No jobs in this period.")}</p>"
        else barsSvg() + "<div class='legend'><span><i style='background:#F59E0B'></i>${t("نهار", "Day")}</span><span><i style='background:#4F46E5'></i>${t("ليل", "Night")}</span></div>"))

    // 3. حسب المعدة + 4. أنواع الأعمال
    sb.append("<div class='two'>")
    sb.append(section(++n, t("حسب المعدة", "By equipment"), "#0F766E", hBars(byPump.take(10), { if (it == 0 && byPump.size > 1) "#DC2626" else "#0F766E" }, highlightTop = true)))
    sb.append(section(++n, t("أنواع الأعمال", "Work types"), "#7C3AED",
        if (byType.isEmpty()) "<p class='muted'>—</p>" else "<div class='donutwrap'>${donutSvg(byType)}<div style='flex:1'>" +
            byType.take(8).mapIndexed { i, e -> "<div style='margin:3px 0;font-size:11px'><i style='display:inline-block;width:10px;height:10px;border-radius:3px;background:${ReportChartColors[i % ReportChartColors.size]};margin-inline-end:5px'></i>${reportEsc(e.key)} <b>${e.value}</b> <span class='muted'>(${e.value * 100 / logs.size.coerceAtLeast(1)}%)</span></div>" }.joinToString("") + "</div></div>"))
    sb.append("</div>")

    // 5. الأوامر المفتوحة والمتأخرة
    val openSorted = openOrders.sortedWith(compareBy<WorkOrder> { orderPriorityRank(it.priority) }.thenByDescending { orderAgeDays(it.date) ?: 0 })
    sb.append(section(++n, t("أوامر العمل المفتوحة", "Open work orders"), "#EA580C",
        if (openSorted.isEmpty()) "<div class='ok'>✔ ${t("لا توجد أوامر عمل مفتوحة.", "No open work orders.")}</div>"
        else "<table><tr><th>${t("الأمر", "Order")}</th><th>${t("الوصف", "Description")}</th><th>${t("المعدة", "Equipment")}</th><th>${t("الأولوية", "Priority")}</th><th>${t("الحالة", "Status")}</th><th>${t("المسؤول", "Assignee")}</th><th>${t("العمر", "Age")}</th></tr>" +
            openSorted.take(25).joinToString("") { o ->
                val age = orderAgeDays(o.date) ?: 0L
                val ageTag = when { age >= 14 -> "red"; age >= 7 -> "orange"; else -> "gray" }
                val pTag = when (o.priority.lowercase(Locale.ROOT)) { "urgent" -> "red"; "high" -> "orange"; "low" -> "gray"; else -> "blue" }
                "<tr><td><b>${reportEsc(displayWorkOrderNumber(o.id, o.number))}</b></td><td>${reportEsc(o.description.take(90))}</td><td>${reportEsc(o.asset)}</td><td><span class='tag $pTag'>${reportEsc(maintenancePriorityLabel(o.priority, ::t))}</span></td><td>${reportEsc(maintenanceOrderStatusLabel(o.status, ::t))}</td><td>${reportEsc(o.assigned.ifBlank { "—" })}</td><td><span class='tag $ageTag'>${age} ${t("يوم", "d")}</span></td></tr>"
            } + "</table>", t("برتقالي ≥ 7 أيام · أحمر ≥ 14 يومًا", "orange ≥ 7 d · red ≥ 14 d")))

    // 6. القطع المستهلكة
    sb.append(section(++n, t("قطع الغيار المستهلكة", "Spare parts consumed"), "#DB2777",
        if (topParts.isEmpty()) "<p class='muted'>${t("لم تُسجّل قطع مصروفة في هذه الفترة.", "No parts recorded in this period.")}</p>"
        else hBars(topParts, { ReportChartColors[(it + 4) % ReportChartColors.size] })))

    // 7. عمر الأجزاء
    sb.append(section(++n, t("عمر أجزاء المضخات", "Pump part lifespan"), "#EA580C",
        if (partLife.isEmpty()) "<p class='muted'>${t("لا توجد أجزاء بعمر مضبوط في إعدادات الصيانة.", "No part lifespans configured.")}</p>"
        else if (lifeAlerts.isEmpty()) "<div class='ok'>✔ ${t("كل الأجزاء ضمن عمرها الافتراضي.", "All parts are within their lifespan.")}</div>"
        else "<table><tr><th>${t("المعدة", "Equipment")}</th><th>${t("الجزء", "Part")}</th><th>${t("الموضع", "Position")}</th><th>${t("الاستهلاك", "Used")}</th><th>${t("الحالة", "State")}</th></tr>" +
            lifeAlerts.joinToString("") { d ->
                val pct = (d.ratio(now) * 100).toInt()
                "<tr><td>${reportEsc(d.pumpLabel)}</td><td><b>${reportEsc(d.partLabel)}</b></td><td>${reportEsc(d.posLabel)}</td><td>$pct%</td><td><span class='tag ${if (d.overdue(now)) "red" else "amber"}'>${reportEsc(partLifeRemainingLabel(d, ::t, now))}</span></td></tr>"
            } + "</table>"))

    // 8. توزيع العمل
    sb.append("<div class='two'>")
    sb.append(section(++n, t("حسب الشفت", "By shift"), "#4F46E5", hBars(byShift.map { java.util.AbstractMap.SimpleEntry(if (it.key == "—") t("بدون حرف", "No code") else t("الشفت ${it.key}", "Shift ${it.key}"), it.value) }, { ReportChartColors[(it + 3) % ReportChartColors.size] })))
    sb.append(section(++n, t("حسب الموظف", "By employee"), "#0891B2", hBars(byEmployee.take(10), { "#0891B2" })))
    sb.append("</div>")

    // 9. سجل الأعمال التفصيلي
    sb.append(section(++n, t("سجل الأعمال التفصيلي", "Detailed job log"), "#2563EB",
        if (logs.isEmpty()) "<p class='muted'>—</p>"
        else "<table><tr><th>${t("الوقت", "Time")}</th><th>${t("المعدة", "Equipment")}</th><th>${t("العمل", "Work")}</th><th>${t("الموظف", "Employee")}</th><th>${t("الفترة", "Shift")}</th><th>${t("الحالة", "Status")}</th></tr>" +
            logs.asReversed().take(120).joinToString("") { l ->
                val st = maintenanceStatusGroup(l.e.status)
                val stTag = when (st) { "completed" -> "green"; "pending" -> "amber"; "in_progress" -> "blue"; else -> "gray" }
                "<tr><td>${fmtDt(l.at)}</td><td>${reportEsc(l.pump)}</td><td><b>${reportEsc(l.type)}</b>${l.e.details.lineSequence().firstOrNull()?.takeIf { it.isNotBlank() }?.let { "<br><span class='muted'>${reportEsc(it.take(90))}</span>" } ?: ""}</td><td>${reportEsc(l.employee)}</td><td><span class='tag ${if (l.night) "indigo" else "amber"}'>${if (l.night) t("ليل", "Night") else t("نهار", "Day")}${if (l.shift.isNotBlank()) " ${l.shift}" else ""}</span></td><td><span class='tag $stTag'>${reportEsc(maintenanceStatusLabel(st, ::t))}</span></td></tr>"
            } + "</table>" + if (logs.size > 120) "<p class='muted'>${t("يُعرض آخر 120 عملًا من ${logs.size}.", "Showing the latest 120 of ${logs.size}.")}</p>" else ""))

    sb.append("<div class='foot'><span>${reportEsc(t("أُنشئ من البيانات المحفوظة في التطبيق", "Generated from the app's saved data"))}</span><span>${fmtDt(LocalDateTime.now())}</span></div></body></html>")
    return sb.toString()
}

/** يحتفظ بالـ WebView حتى تنتهي الطباعة (وإلا قد يُجمع قبل اكتمال PDF). */
@SuppressLint("StaticFieldLeak") internal var reportPrintWebView: WebView? = null

internal fun printHtmlReport(context: Context, html: String, jobName: String, onError: (String) -> Unit = {}) {
    try {
        val web = WebView(context)
        reportPrintWebView = web
        web.settings.javaScriptEnabled = false
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                try {
                    val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                    pm.print(jobName, view.createPrintDocumentAdapter(jobName), PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build())
                } catch (e: Exception) { onError(e.localizedMessage ?: "print") }
            }
        }
        web.loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
    } catch (e: Exception) { onError(e.localizedMessage ?: "print") }
}

/** بطاقة «التقرير الاحترافي» في تبويب التقارير: اختيار الفترة ثم إنشاء PDF. */
@Composable internal fun ProReportCard(logs: List<MaintenanceEntry>, orders: List<WorkOrder>, config: JSONObject, text: (String, String) -> String, reporter: String) {
    val ctx = LocalContext.current
    val today = LocalDate.now()
    var preset by remember { mutableStateOf("30") }
    var customFrom by remember { mutableStateOf(today.minusDays(29)) }
    var customTo by remember { mutableStateOf(today) }
    var busy by remember { mutableStateOf(false) }
    val period = when (preset) {
        "7" -> ReportPeriod(today.minusDays(6), today)
        "month" -> ReportPeriod(today.withDayOfMonth(1), today)
        "last" -> today.minusMonths(1).let { ReportPeriod(it.withDayOfMonth(1), it.withDayOfMonth(it.lengthOfMonth())) }
        "custom" -> ReportPeriod(minOf(customFrom, customTo), maxOf(customFrom, customTo))
        else -> ReportPeriod(today.minusDays(29), today)
    }
    val inPeriod = remember(logs, period) { logs.count { e -> maintenanceTimestampMillis(e.raw).takeIf { it > 0 }?.let { java.time.Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate() }?.let { !it.isBefore(period.from) && !it.isAfter(period.to) } ?: false } }
    fun pick(initial: LocalDate, onPick: (LocalDate) -> Unit) {
        DatePickerDialog(ctx, { _, y, m, d -> onPick(LocalDate.of(y, m + 1, d)) }, initial.year, initial.monthValue - 1, initial.dayOfMonth).show()
    }
    val accent = Color(0xFF0B3B5C)
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, accent.copy(alpha = .18f)), shadowElevation = 1.dp) {
        Column {
            Row(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(accent, Color(0xFF0F766E)))).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = .2f)), contentAlignment = Alignment.Center) { Icon(SvgIcons.Document, null, tint = Color.White, modifier = Modifier.size(22.dp)) }
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(text("تقرير احترافي PDF", "Professional PDF report"), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color.White)
                    Text(text("مخططات وجداول ملونة: الأعطال المتكررة، المعدات، الأوامر المتأخرة، القطع، عمر الأجزاء", "Coloured charts & tables: repeat failures, equipment, late orders, parts, part life"), fontSize = 10.5.sp, color = Color.White.copy(alpha = .9f))
                }
            }
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(text("الفترة", "Period"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accent)
                SettingsSegmented(listOf("7" to text("7 أيام", "7 days"), "30" to text("30 يومًا", "30 days"), "month" to text("هذا الشهر", "This month"), "last" to text("الشهر الماضي", "Last month")), preset, accent) { preset = it }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (preset == "custom") accent.copy(alpha = .08f) else Color.Transparent).border(1.dp, accent.copy(alpha = if (preset == "custom") .5f else .15f), RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(SvgIcons.Calendar, null, tint = accent, modifier = Modifier.size(16.dp))
                    Text(text("مخصص:", "Custom:"), Modifier.padding(horizontal = 6.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { pick(customFrom) { customFrom = it; preset = "custom" } }) { Text(text("من ", "From ") + "${customFrom.dayOfMonth}/${customFrom.monthValue}/${customFrom.year}", fontSize = 12.sp) }
                    TextButton(onClick = { pick(customTo) { customTo = it; preset = "custom" } }) { Text(text("إلى ", "To ") + "${customTo.dayOfMonth}/${customTo.monthValue}/${customTo.year}", fontSize = 12.sp) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (inPeriod > 0) Success else Warning))
                    Text(text("$inPeriod عمل صيانة في الفترة (${period.days} يوم)", "$inPeriod jobs in period (${period.days} days)"), Modifier.padding(horizontal = 6.dp), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = {
                    if (busy) return@Button
                    busy = true; uiTick()
                    val html = buildMaintenanceReportHtml(logs, orders, config, period, appEnglish, reporter)
                    printHtmlReport(ctx, html, "maintenance-report-${period.from}-${period.to}") { showAppToast(text("تعذّر إنشاء التقرير: $it", "Couldn't create the report: $it"), ToastKind.ERROR) }
                    busy = false
                }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                    Icon(SvgIcons.Print, null, modifier = Modifier.size(18.dp)); Text(text("إنشاء التقرير وحفظه PDF", "Create & save PDF"), Modifier.padding(start = 7.dp), fontWeight = FontWeight.ExtraBold)
                }
                Text(text("ستفتح نافذة الطباعة: اختر «حفظ كـ PDF» ثم شاركه.", "The print window opens: choose “Save as PDF”, then share it."), fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
