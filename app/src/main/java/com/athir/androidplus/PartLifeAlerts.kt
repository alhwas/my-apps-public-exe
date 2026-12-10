package com.athir.androidplus

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

/**
 * 1.0.143: تنبيه مسبق لانتهاء العمر الافتراضي لأجزاء المضخات.
 * يعتمد على نفس حساب «عمر الأجزاء» (تاريخ التركيب/آخر استبدال + العمر بالساعات من إعدادات الصيانة).
 * كله محلي: يُحسب في الهاتف، ويُجدول التنبيه بـ AlarmManager مع تذكيرات الدوام — لا شيء على الـ Worker.
 */
internal data class PartLifeDue(
    val pump: String, val pumpLabel: String,
    val part: String, val partLabel: String,
    val position: String, val posLabel: String,
    val installedAt: Long, val lifeHours: Long,
) {
    val key get() = "$pump|$part|$position"
    val dueAt get() = installedAt + lifeHours * 3_600_000L
    fun remainingHours(now: Long = System.currentTimeMillis()) = (dueAt - now) / 3_600_000L
    fun ratio(now: Long = System.currentTimeMillis()) = ((now - installedAt).coerceAtLeast(0L)).toDouble() / (lifeHours * 3_600_000L).toDouble()
    fun overdue(now: Long = System.currentTimeMillis()) = now >= dueAt
    /** قارب: تجاوز 80% أو بقي أسبوع أو أقل. */
    fun near(now: Long = System.currentTimeMillis()) = !overdue(now) && (ratio(now) >= .8 || remainingHours(now) <= PartLifeWarnHours)
    fun toJson() = JSONObject().put("pump", pump).put("pumpLabel", pumpLabel).put("part", part).put("partLabel", partLabel)
        .put("position", position).put("posLabel", posLabel).put("installedAt", installedAt).put("lifeHours", lifeHours)
}

internal const val PartLifeWarnHours = 7L * 24L

internal fun partLifeFromJson(o: JSONObject?): PartLifeDue? {
    o ?: return null
    val life = o.optLong("lifeHours", 0L); val at = o.optLong("installedAt", 0L)
    if (life <= 0L || at <= 0L) return null
    return PartLifeDue(o.optString("pump"), o.optString("pumpLabel"), o.optString("part"), o.optString("partLabel"), o.optString("position"), o.optString("posLabel"), at, life)
}

/** كل الأجزاء التي لها عمر مضبوط وتاريخ تركيب معروف، مرتبة من الأقرب انتهاءً. */
internal fun computePartLifeDue(config: JSONObject, logs: List<MaintenanceEntry>): List<PartLifeDue> {
    val lifespans = config.optJSONObject("pumpPartLifespanHours") ?: return emptyList()
    val pumps = parseConfigOptions(config.optJSONArray("availablePumps")).ifEmpty { listOf("pump" to tr("المضخة الأساسية", "Main pump")) }
    val parts = configPartTypes(config); val positions = configPositions(config)
    val installations = config.optJSONArray("pumpPartInstallations")
    val out = ArrayList<PartLifeDue>()
    for ((pump, pumpLabel) in pumps) for ((part, partLabel) in parts) {
        val life = lifespans.optLong(part, 0L).takeIf { it > 0L } ?: continue
        for ((pos, posLabel) in positions) {
            val at = partInstallationMillis(logs, installations, pump, part, pos) ?: continue
            out += PartLifeDue(pump, pumpLabel, part, partLabel, pos, posLabel, at, life)
        }
    }
    return out.sortedBy { it.dueAt }
}

internal fun partLifeRemainingLabel(d: PartLifeDue, text: (String, String) -> String, now: Long = System.currentTimeMillis()): String {
    val h = d.remainingHours(now)
    return if (h < 0) {
        val o = -h
        if (o >= 48) text("تجاوز بـ ${o / 24} يوم", "${o / 24}d overdue") else text("تجاوز بـ $o ساعة", "${o}h overdue")
    } else if (h >= 48) text("متبقي ${h / 24} يوم", "${h / 24}d left") else text("متبقي $h ساعة", "${h}h left")
}

/** حفظ القائمة في الهاتف لتقرأها جدولة التنبيهات حتى والتطبيق مغلق. */
internal object PartLifeStore {
    private const val PREFS = "part_life_alerts"
    fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    // 1.0.147: المفتاح في «عمر الأجزاء» هو نفس إعداد «عمر الأجزاء» في الإشعارات — مصدر واحد.
    fun enabled(ctx: Context) = AlertDisplayStore.enabled(ctx, FamilyParts)
    fun setEnabled(ctx: Context, on: Boolean) = AlertDisplayStore.setEnabled(ctx, FamilyParts, on)
    fun load(ctx: Context): List<PartLifeDue> = runCatching {
        val arr = JSONArray(prefs(ctx).getString("items", "[]"))
        (0 until arr.length()).mapNotNull { partLifeFromJson(arr.optJSONObject(it)) }
    }.getOrDefault(emptyList())
    /** يحفظ ويعيد الجدولة فقط عند تغيّر البيانات فعلًا. */
    fun save(ctx: Context, items: List<PartLifeDue>) {
        val json = JSONArray().apply { items.forEach { put(it.toJson()) } }.toString()
        if (prefs(ctx).getString("items", "") == json) return
        prefs(ctx).edit().putString("items", json).apply()
        RotationReminders.scheduleAll(ctx)
    }
}

internal fun partLifeColor(d: PartLifeDue, now: Long) = when { d.overdue(now) -> Danger; d.near(now) -> Warning; else -> Teal }

/** صف مسطّح: لون الحالة + الجزء والموضع + المعدة + المتبقي. */
@Composable internal fun PartLifeRow(d: PartLifeDue, text: (String, String) -> String, now: Long, onClick: () -> Unit) {
    val c = partLifeColor(d, now)
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(34.dp).clip(CircleShape).background(c))
        Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
            Text("${d.partLabel} · ${d.posLabel}", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(d.pumpLabel, fontSize = 11.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(partLifeRemainingLabel(d, text, now), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = c)
            LinearProgressIndicator(progress = { d.ratio(now).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.width(70.dp).height(4.dp).clip(CircleShape), color = c, trackColor = c.copy(alpha = .15f))
        }
    }
}

/** الرئيسية: يظهر فقط إذا وُجد جزء قارب أو تجاوز عمره. */
@Composable internal fun PartLifeHomeSection(items: List<PartLifeDue>, text: (String, String) -> String, onOpen: () -> Unit) {
    val now = remember(items) { System.currentTimeMillis() }
    val due = remember(items, now) { items.filter { it.overdue(now) || it.near(now) } }
    if (due.isEmpty()) return
    val over = due.count { it.overdue(now) }
    val accent = if (over > 0) Danger else Warning
    Surface(Modifier.fillMaxWidth().padding(horizontal = 14.dp), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, accent.copy(alpha = .30f))) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(accent.copy(alpha = .14f)), contentAlignment = Alignment.Center) { Icon(SvgIcons.Wrench, null, tint = accent, modifier = Modifier.size(18.dp)) }
                Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                    Text(text("أجزاء تحتاج استبدال", "Parts due for replacement"), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = accent)
                    Text(listOfNotNull(over.takeIf { it > 0 }?.let { text("$it تجاوز", "$it overdue") }, (due.size - over).takeIf { it > 0 }?.let { text("$it قارب", "$it near") }).joinToString(" · "), fontSize = 11.sp, color = Muted)
                }
                TextButton(onClick = onOpen) { Text(text("عمر الأجزاء", "Part life"), fontSize = 12.sp) }
            }
            due.take(4).forEachIndexed { i, d ->
                if (i > 0) HorizontalDivider(color = accent.copy(alpha = .12f))
                PartLifeRow(d, text, now, onOpen)
            }
            if (due.size > 4) Text(text("و${due.size - 4} أخرى…", "and ${due.size - 4} more…"), fontSize = 11.sp, color = Muted, modifier = Modifier.padding(top = 4.dp).clickable(onClick = onOpen))
        }
    }
}

/** قسم «عمر الأجزاء»: الأقرب انتهاءً + مفتاح التنبيهات. */
@Composable internal fun PartLifeUpcomingSection(config: JSONObject, logs: List<MaintenanceEntry>, text: (String, String) -> String) {
    val ctx = LocalContext.current
    val items = remember(config, logs) { computePartLifeDue(config, logs) }
    val now = remember(items) { System.currentTimeMillis() }
    var alerts by remember { mutableStateOf(PartLifeStore.enabled(ctx)) }
    Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(4.dp).height(28.dp).clip(CircleShape).background(Warning))
            Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                Text(text("الأقرب انتهاءً", "Due soonest"), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Warning)
                Text(text("تنبيه قبل الانتهاء بأسبوع وعند الانتهاء", "Alert a week before and at end of life"), fontSize = 10.sp, color = Muted)
            }
            Switch(alerts, { alerts = it; PartLifeStore.setEnabled(ctx, it) })
        }
        if (items.isEmpty()) Text(text("لا توجد أجزاء بعمر مضبوط وتاريخ تركيب معروف.", "No parts with a set lifespan and known install date."), fontSize = 11.sp, color = Muted, modifier = Modifier.padding(vertical = 8.dp))
        items.take(8).forEachIndexed { i, d ->
            if (i > 0) HorizontalDivider(color = Warning.copy(alpha = .12f))
            PartLifeRow(d, text, now) {}
        }
        HorizontalDivider(Modifier.padding(top = 6.dp), thickness = 2.dp, color = Warning.copy(alpha = .35f))
    }
}
