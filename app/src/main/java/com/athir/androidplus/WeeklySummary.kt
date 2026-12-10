package com.athir.androidplus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/*
 * 1.0.174: ملخص الأسبوع للإدارة والمراقبين.
 * الخادم يرسل كل أحد صباحًا إشعارًا مختصرًا (أرقام من قاعدة البيانات)، ولمسه يفتح هذه النافذة
 * المحسوبة من بيانات التطبيق نفسها (نفس منطق عمر القطع وأوامر العمل والمخزون) — مصدر واحد لكل رقم.
 */
internal val SummaryAccent = Color(0xFF65A30D)
internal const val WEEKLY_SUMMARY_SPAN_MS = 7L * 24 * 3_600_000L

internal data class WeeklySummaryData(
    val from: Long, val to: Long,
    val maintenance: List<MaintenanceEntry>,
    val byPump: List<Pair<String, Int>>,
    val replaced: List<Pair<String, String>>, // (المضخة، القطع)
    val partsDue: List<PartLifeDue>,
    val openOrders: List<WorkOrder>,
    val lowStock: List<Item>,
)

internal fun computeWeeklySummary(config: JSONObject, logs: List<MaintenanceEntry>, orders: List<WorkOrder>, items: List<Item>, now: Long = System.currentTimeMillis()): WeeklySummaryData {
    val from = now - WEEKLY_SUMMARY_SPAN_MS
    val week = logs.filter { maintenanceTimestampMillis(it.raw) in from..now }.sortedByDescending { maintenanceTimestampMillis(it.raw) }
    val pumpLabels = parseConfigOptions(config.optJSONArray("availablePumps")).toMap()
    fun pumpOf(e: MaintenanceEntry): String {
        val code = e.raw.optString("pump").trim().ifBlank { e.raw.optString("assetCode").trim() }
        return pumpLabels[code] ?: code.ifBlank { e.title.ifBlank { tr("غير محدد", "Unassigned") } }
    }
    val byPump = week.groupingBy { pumpOf(it) }.eachCount().entries.sortedByDescending { it.value }.map { it.key to it.value }
    val replaced = week.mapNotNull { e -> pumpPartsSummary(e.raw.optJSONArray("pumpParts")).takeIf { it.isNotBlank() }?.let { pumpOf(e) to it } }
    val due = computePartLifeDue(config, logs).filter { it.overdue(now) || it.near(now) }
    val open = orders.filter { val g = maintenanceStatusGroup(it.status); g != "completed" && !it.status.contains("cancel", true) && !it.status.contains("ملغ") }
    val low = items.filter { it.qty <= maxOf(0, it.min) }.sortedBy { it.qty }
    return WeeklySummaryData(from, now, week, byPump, replaced, due, open, low)
}

@Composable internal fun WeeklySummaryDialog(config: JSONObject, logs: List<MaintenanceEntry>, orders: List<WorkOrder>, items: List<Item>, text: (String, String) -> String, onDismiss: () -> Unit) {
    val data = remember(config, logs, orders, items) { computeWeeklySummary(config, logs, orders, items) }
    val day = remember { DateTimeFormatter.ofPattern("d MMM", if (appEnglish) Locale.ENGLISH else Locale("ar")) }
    fun d(ms: Long) = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate().format(day)
    DetailDialogFrame(
        icon = SvgIcons.Chart, accent = SummaryAccent,
        title = text("ملخص الأسبوع", "Weekly summary"),
        subtitle = text("من ${d(data.from)} إلى ${d(data.to)}", "${d(data.from)} – ${d(data.to)}"),
        onDismiss = onDismiss,
        footer = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = SummaryAccent), modifier = Modifier.weight(1f)) {
                Text(text("إغلاق", "Close"), fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportStat(text("صيانة", "Jobs"), data.maintenance.size.toString(), TealMid, Modifier.weight(1f), SvgIcons.Wrench)
            ReportStat(text("أوامر مفتوحة", "Open orders"), data.openOrders.size.toString(), OrderAccent, Modifier.weight(1f), SvgIcons.Clipboard)
            ReportStat(text("نواقص", "Low stock"), data.lowStock.size.toString(), if (data.lowStock.isEmpty()) Success else Danger, Modifier.weight(1f), SvgIcons.Inventory)
        }
        var no = 1
        OrderSection(text("الصيانة حسب المعدّة", "Maintenance by equipment"), TealMid, icon = SvgIcons.Wrench, number = no++) {
            if (data.byPump.isEmpty()) ReportEmptyLine(text("لا أعمال صيانة هذا الأسبوع", "No maintenance this week"))
            data.byPump.forEach { (pump, n) -> WeeklySummaryLine(pump, text("$n عمل", "$n jobs"), TealMid) }
        }
        OrderSection(text("القطع المستبدلة", "Parts replaced"), Teal, icon = SvgIcons.Gear, number = no++) {
            if (data.replaced.isEmpty()) ReportEmptyLine(text("لم تُستبدل قطع هذا الأسبوع", "No parts replaced this week"))
            data.replaced.take(12).forEach { (pump, parts) -> WeeklySummaryLine(pump, parts, Teal) }
        }
        OrderSection(text("قطع قاربت نهاية عمرها", "Parts near end of life"), Color(0xFFEA580C), icon = SvgIcons.Clock, number = no++) {
            if (data.partsDue.isEmpty()) ReportEmptyLine(text("لا قطع قريبة من نهاية عمرها", "No parts near end of life"))
            data.partsDue.take(12).forEach { p -> WeeklySummaryLine("${p.pumpLabel} · ${p.partLabel} · ${p.posLabel}", partLifeRemainingLabel(p, text), partLifeColor(p, data.to)) }
        }
        OrderSection(text("أوامر العمل المفتوحة", "Open work orders"), OrderAccent, icon = SvgIcons.Clipboard, number = no++) {
            if (data.openOrders.isEmpty()) ReportEmptyLine(text("لا أوامر عمل مفتوحة", "No open work orders"))
            data.openOrders.take(12).forEach { o ->
                WeeklySummaryLine(listOf(o.description.lineSequence().firstOrNull().orEmpty().trim(), o.asset).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { o.number },
                    maintenanceOrderStatusLabel(o.status, text), orderStatusColor(o.status))
            }
        }
        OrderSection(text("نواقص المخزن", "Low stock"), Danger, icon = SvgIcons.Inventory, number = no++) {
            if (data.lowStock.isEmpty()) ReportEmptyLine(text("لا نواقص في المخزن", "No low-stock items"))
            data.lowStock.take(15).forEach { i -> WeeklySummaryLine(text(i.ar, i.en.ifBlank { i.ar }), text("${i.qty} من ${i.min}", "${i.qty} of ${i.min}"), if (i.qty <= 0) Danger else Warning) }
        }
    }
}

@Composable internal fun WeeklySummaryLine(label: String, value: String, color: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
        Text(value, Modifier.padding(start = 8.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
