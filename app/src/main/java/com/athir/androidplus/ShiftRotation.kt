package com.athir.androidplus

import android.Manifest
import android.content.Context
import android.content.BroadcastReceiver
import android.content.pm.PackageManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.provider.Settings
import android.widget.Toast
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.media.AudioManager
import android.media.ToneGenerator
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Handler
import android.os.SystemClock
import android.os.Looper
import android.content.Intent
import android.content.ContentValues
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.os.Environment
import android.provider.MediaStore
import android.print.PrintAttributes
import android.print.PrintManager
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PageRange
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.pdf.PrintedPdfDocument
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.content.ClipData
import android.content.ClipboardManager
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.io.File
import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.app.DownloadManager
import android.net.Uri
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.BackoffPolicy
import androidx.work.workDataOf
import java.time.Instant
import java.util.UUID
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.Canvas
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.yield
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.sync.withPermit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.util.Base64
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.format.DateTimeFormatter

// ════════════════════════════════════════════════════════════════════
// 1.0.138: دورة الهتش (Hitch) — كل موظف له حرف A/B/C/D فقط.
// دورة 28 يومًا تبدأ يوم أحد (بتوقيت مسقط دائمًا):
//   الأحد (وصول): السكن 10:00، استلام 2:00 ظ – 8:00 م
//   الاثنين–السبت: نهار 6:00 ص – 6:00 م
//   الأحد (تبديل): نهار 6:00 ص – 2:00 ظ، راحة، ثم ليل من 8:00 م
//   الاثنين–السبت: ليل 6:00 م – 6:00 ص
//   الأحد: آخر ليل ينتهي 5:30 ص ← إجازة 14 يومًا
// الحروف متتالية بفارق أسبوع: B بعد A بـ 7 أيام، ثم C، ثم D.
// تاريخ مرجعي واحد (وصول A) في إعدادات الصيانة: rotationAnchor.
// ════════════════════════════════════════════════════════════════════

internal val RotationZone: ZoneId = ZoneId.of("Asia/Muscat")
internal const val DefaultRotationAnchor = "2026-11-22"
internal val RotationCodes = listOf("A", "B", "C", "D")

internal val RotationDayColor = Color(0xFFE59A0B)
internal val RotationNightColor = Color(0xFF4F46E5)
internal val RotationArrivalColor = Color(0xFF0F9F8F)
internal val RotationRestColor = Color(0xFF0E7490)
internal val RotationLeaveColor = Color(0xFF64748B)

/** حرف الشفت لكل مستخدم (اسم المستخدم بحروف صغيرة ← الحرف)، يُحدَّث من /users. */
internal var appUserShiftCodes: Map<String, String> = emptyMap()
internal var appRotationAnchor: LocalDate = LocalDate.parse(DefaultRotationAnchor)

internal fun normalizeShiftCode(value: String?): String = value.orEmpty().trim().uppercase(Locale.ROOT).takeIf { it in RotationCodes }.orEmpty()

internal fun shiftCodesFromUsers(rows: JSONArray?): Map<String, String> =
    (0 until (rows?.length() ?: 0)).mapNotNull { i ->
        rows?.optJSONObject(i)?.let { o ->
            val n = o.optString("userName").trim(); val c = normalizeShiftCode(o.optString("shift_code", o.optString("shiftCode")))
            if (n.isBlank() || c.isBlank()) null else n.lowercase(Locale.ROOT) to c
        }
    }.toMap()

internal fun cachedUserShiftCodes(cache: JSONObject?): Map<String, String> {
    val o = cache?.optJSONObject("codes") ?: return emptyMap()
    val out = LinkedHashMap<String, String>()
    val keys = o.keys()
    while (keys.hasNext()) { val k = keys.next(); val v = normalizeShiftCode(o.optString(k)); if (k.isNotBlank() && v.isNotBlank()) out[k] = v }
    return out
}

internal fun shiftCodeOfUser(codes: Map<String, String>, user: String): String = codes[user.trim().lowercase(Locale.ROOT)].orEmpty()

/** التاريخ المرجعي من إعدادات الصيانة؛ يجب أن يكون أحدًا، وإلا يُستخدم الافتراضي. */
internal fun rotationAnchorOf(config: JSONObject?): LocalDate =
    runCatching { LocalDate.parse(config?.optString("rotationAnchor").orEmpty().trim()) }.getOrNull()
        ?.takeIf { it.dayOfWeek == DayOfWeek.SUNDAY } ?: LocalDate.parse(DefaultRotationAnchor)

internal enum class RotationPhase(val key: String) { ARRIVAL("arrival"), DAY("day"), NIGHT("night"), REST("rest"), LEAVE("leave") }

internal data class RotationBlock(val start: LocalDateTime, val end: LocalDateTime, val phase: RotationPhase)

internal data class RotationStatus(
    val code: String,
    val phase: RotationPhase,
    val hitchStart: LocalDate,
    /** يوم الموقع 1..14 (0 في الإجازة). */
    val hitchDay: Int,
    val current: RotationBlock?,
    val next: RotationBlock?,
    val leaveAt: LocalDateTime,
    val nextArrival: LocalDateTime,
    val nightSwitchAt: LocalDateTime,
    val now: LocalDateTime,
)

/** فترات العمل في هتش يبدأ يوم الأحد s. */
internal fun hitchBlocks(s: LocalDate): List<RotationBlock> {
    fun at(d: Int, h: Int, m: Int = 0) = s.plusDays(d.toLong()).atTime(h, m)
    val list = ArrayList<RotationBlock>(16)
    list += RotationBlock(at(0, 14), at(0, 20), RotationPhase.ARRIVAL)
    for (i in 1..6) list += RotationBlock(at(i, 6), at(i, 18), RotationPhase.DAY)
    list += RotationBlock(at(7, 6), at(7, 14), RotationPhase.DAY)
    list += RotationBlock(at(7, 20), at(8, 6), RotationPhase.NIGHT)
    for (i in 8..12) list += RotationBlock(at(i, 18), at(i + 1, 6), RotationPhase.NIGHT)
    list += RotationBlock(at(13, 18), at(14, 5, 30), RotationPhase.NIGHT)
    return list
}

internal fun rotationNow(): LocalDateTime = LocalDateTime.now(RotationZone)

/** بداية الهتش (الأحد) الذي يقع فيه التاريخ لهذا الحرف. */
internal fun hitchStartFor(code: String, anchor: LocalDate, date: LocalDate): LocalDate? {
    val idx = RotationCodes.indexOf(normalizeShiftCode(code)); if (idx < 0) return null
    val base = anchor.plusDays(7L * idx)
    val diff = ChronoUnit.DAYS.between(base, date)
    return base.plusDays(28L * Math.floorDiv(diff, 28L))
}

internal fun rotationStatus(code: String, anchor: LocalDate = appRotationAnchor, now: LocalDateTime = rotationNow()): RotationStatus? {
    val c = normalizeShiftCode(code); val s = hitchStartFor(c, anchor, now.toLocalDate()) ?: return null
    val arrival = s.atTime(10, 0)
    val leaveAt = s.plusDays(14).atTime(5, 30)
    val blocks = hitchBlocks(s) + hitchBlocks(s.plusDays(28))
    val nextArrival = if (now.isBefore(arrival)) arrival else s.plusDays(28).atTime(10, 0)
    val nightSwitch = s.plusDays(7).atTime(20, 0)
    if (now.isBefore(arrival) || !now.isBefore(leaveAt)) {
        return RotationStatus(c, RotationPhase.LEAVE, s, 0, null, blocks.firstOrNull { it.start.isAfter(now) }, leaveAt, nextArrival, nightSwitch, now)
    }
    val current = blocks.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
    val day = (ChronoUnit.DAYS.between(s, now.toLocalDate()) + 1).toInt().coerceIn(1, 14)
    return RotationStatus(c, current?.phase ?: RotationPhase.REST, s, day, current, blocks.firstOrNull { it.start.isAfter(now) }, leaveAt, nextArrival, nightSwitch, now)
}

/** حالة الحرف عند لحظة محددة (لختم سجلات الصيانة). */
internal fun rotationPhaseAt(code: String, instantIso: String, anchor: LocalDate = appRotationAnchor): RotationPhase? {
    val t = runCatching { Instant.parse(instantIso).atZone(RotationZone).toLocalDateTime() }.getOrNull()
        ?: runCatching { LocalDateTime.parse(instantIso.trim().replace(' ', 'T')) }.getOrNull() ?: rotationNow()
    return rotationStatus(code, anchor, t)?.phase
}

/** للعرض: وقت الراحة بين دوامين يُنسب لأسبوع العمل (نهار/ليل) الذي فيه الموظف. */
internal fun rotationDisplayPhase(st: RotationStatus): RotationPhase = if (st.phase == RotationPhase.REST) (st.next?.phase ?: RotationPhase.REST) else st.phase

internal fun rotationPhaseLabel(phase: RotationPhase, english: Boolean = appEnglish): String = when (phase) {
    RotationPhase.ARRIVAL -> if (english) "Arrival shift" else "استلام بعد الوصول"
    RotationPhase.DAY -> if (english) "Day shift" else "دوام نهار"
    RotationPhase.NIGHT -> if (english) "Night shift" else "دوام ليل"
    RotationPhase.REST -> if (english) "Resting at camp" else "راحة في السكن"
    RotationPhase.LEAVE -> if (english) "On leave" else "إجازة"
}
internal fun rotationPhaseFromKey(key: String): RotationPhase? = RotationPhase.values().firstOrNull { it.key == key }
internal fun rotationPhaseColor(phase: RotationPhase): Color = when (phase) {
    RotationPhase.ARRIVAL -> RotationArrivalColor; RotationPhase.DAY -> RotationDayColor; RotationPhase.NIGHT -> RotationNightColor
    RotationPhase.REST -> RotationRestColor; RotationPhase.LEAVE -> RotationLeaveColor
}
internal fun rotationPhaseIcon(phase: RotationPhase): ImageVector = when (phase) {
    RotationPhase.ARRIVAL -> Icons.Default.FlightLand; RotationPhase.DAY -> Icons.Default.WbSunny; RotationPhase.NIGHT -> SvgIcons.Moon
    RotationPhase.REST -> Icons.Default.Hotel; RotationPhase.LEAVE -> Icons.Default.Luggage
}

internal fun rotLocale(english: Boolean) = if (english) Locale.US else Locale("ar")
internal fun rotationWhen(t: LocalDateTime, english: Boolean = appEnglish): String =
    t.format(DateTimeFormatter.ofPattern(if (english) "EEE d MMM · h:mm a" else "EEEE d MMMM · h:mm a", rotLocale(english)))
internal fun rotationTime(t: LocalDateTime, english: Boolean = appEnglish): String =
    t.format(DateTimeFormatter.ofPattern("h:mm a", rotLocale(english)))

/** «يومان و12 ساعة» / «3 ساعات و20 دقيقة» */
internal fun rotationCountdown(from: LocalDateTime, to: LocalDateTime, english: Boolean = appEnglish): String {
    var m = ChronoUnit.MINUTES.between(from, to).coerceAtLeast(0)
    val d = m / 1440; m -= d * 1440; val h = m / 60; val mm = m % 60
    fun ar(n: Long, one: String, two: String, few: String, many: String) = when { n == 1L -> one; n == 2L -> two; n in 3..10 -> "$n $few"; else -> "$n $many" }
    return if (english) listOfNotNull(d.takeIf { it > 0 }?.let { "${it}d" }, h.takeIf { it > 0 || d > 0 }?.let { "${it}h" }, if (d == 0L) "${mm}m" else null).joinToString(" ")
    else listOfNotNull(
        d.takeIf { it > 0 }?.let { ar(it, "يوم", "يومان", "أيام", "يومًا") },
        h.takeIf { it > 0 }?.let { ar(it, "ساعة", "ساعتان", "ساعات", "ساعة") },
        mm.takeIf { d == 0L && it > 0 }?.let { ar(it, "دقيقة", "دقيقتان", "دقائق", "دقيقة") }
    ).joinToString(" و").ifBlank { "الآن" }
}


// ───────────────────────── واجهة: حقل اختيار الحرف ─────────────────────────
@Composable internal fun ShiftCodeField(value: String, onValue: (String) -> Unit, text: (String, String) -> String) {
    Text(text("حرف الشفت (دورة 14 يوم عمل / 14 إجازة)", "Shift letter (14 on / 14 off)"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        FilterChip(value.isBlank(), { onValue("") }, label = { Text(text("بدون", "None"), fontSize = 12.sp) })
        RotationCodes.forEach { c -> FilterChip(value == c, { onValue(if (value == c) "" else c) }, label = { Text(c, fontWeight = FontWeight.ExtraBold) }) }
    }
}

// ───────────────────────── واجهة: ختم الشفت في تفاصيل السجل ─────────────────────────
@Composable internal fun RecordShiftTag(raw: JSONObject) {
    val code = normalizeShiftCode(raw.optString("shiftCode")); val phase = rotationPhaseFromKey(raw.optString("shiftPhase")) ?: return
    if (code.isBlank()) return
    val c = rotationPhaseColor(phase)
    Row(Modifier.padding(top = 4.dp).clip(RoundedCornerShape(8.dp)).background(c.copy(alpha = .10f)).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(rotationPhaseIcon(phase), null, tint = c, modifier = Modifier.size(14.dp))
        Text((if (appEnglish) "At record time: shift $code · " else "وقت التسجيل: الشفت $code · ") + rotationPhaseLabel(phase), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c)
    }
}

// ───────────────────────── واجهة: بطاقة «دورتي» في الرئيسية ─────────────────────────
/** شارة «قرب الانتقال» قبل التبديل بساعة: من ← إلى، والدقائق المتبقية، بنبض هادئ. */
@Composable internal fun RotationTransitionBanner(fromCode: String?, toCode: String, toNames: String, blk: RotationBlock, now: LocalDateTime, dark: Boolean, text: (String, String) -> String) {
    val c = rotationPhaseColor(blk.phase)
    val pulse = rememberInfiniteTransition(label = "handoverPulse")
    val a by pulse.animateFloat(.10f, .22f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "a")
    val mins = ChronoUnit.MINUTES.between(now, blk.start).coerceAtLeast(0)
    Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, bottom = 10.dp).clip(RoundedCornerShape(12.dp)).background(c.copy(alpha = a)).padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Default.SwapHoriz, null, tint = c, modifier = Modifier.size(18.dp))
        Column(Modifier.weight(1f)) {
            Text(text("قرب الانتقال", "Changeover soon"), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = c)
            Text(listOfNotNull(fromCode, toCode).joinToString(" ← ") + (if (toNames.isNotBlank()) " · $toNames" else "") + " · " + rotationPhaseLabel(blk.phase), fontSize = 11.sp, color = if (dark) Color(0xFFCBD5E1) else Color(0xFF334155), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$mins", fontSize = 18.sp, fontWeight = FontWeight.Black, color = c)
            Text(text("دقيقة", "min"), fontSize = 9.sp, color = c)
        }
    }
}


@Composable internal fun RotationDutyChip(color: Color, icon: ImageVector, code: String, names: String) {
    Row(Modifier.clip(CircleShape).background(color.copy(alpha = .12f)).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, tint = color, modifier = Modifier.size(13.dp))
        Text(code, fontSize = 11.sp, fontWeight = FontWeight.Black, color = color)
        if (names.isNotBlank()) Text(names, fontSize = 10.sp, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 110.dp))
    }
}


// ════════════════════ 1.0.139: أيقونة الجدول في الشريط العلوي + نافذة «جدول دوامي» ════════════════════
/** أيقونة جدول واحدة بلون حالة اليوم (نهار/ليل/إجازة) وشارة شمس/قمر صغيرة — بلا حرف وبلا أسطر إضافية. */
@Composable internal fun ShiftRotationTopBadge(myUser: String, isAdmin: Boolean, codes: Map<String, String>, anchor: LocalDate, dark: Boolean, text: (String, String) -> String, records: List<MaintenanceEntry> = emptyList(), onOpenRecord: (MaintenanceEntry) -> Unit = {}) {
    val myCode = shiftCodeOfUser(codes, myUser)
    if (myCode.isBlank() && !isAdmin) return
    var now by remember { mutableStateOf(rotationNow()) }
    LaunchedEffect(Unit) { while (true) { delay(60_000); now = rotationNow() } }
    var open by remember { mutableStateOf(false) }
    val st = remember(myCode, anchor, now) { if (myCode.isBlank()) null else rotationStatus(myCode, anchor, now) }
    val shown = st?.let { rotationDisplayPhase(it) }
    val color = shown?.let { rotationPhaseColor(it) } ?: (if (dark) Color(0xFFCBD5E1) else Color(0xFF475569))
    val desc = shown?.let { text("جدول دوامي: ", "My schedule: ") + rotationPhaseLabel(it) } ?: text("جدول الدوام", "Work schedule")
    // 1.0.140: أيقونة أوضح — دائرة مصمتة بلون الحالة وأيقونة تقويم بيضاء كبيرة، وشارة بيضاء فيها شمس/قمر بلون الحالة.
    Box(Modifier.padding(start = 6.dp).size(40.dp).semantics { contentDescription = desc }.clickable { open = true }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(38.dp).clip(CircleShape)
            .background(if (shown != null) Brush.linearGradient(listOf(color, color.copy(alpha = .78f))) else Brush.linearGradient(listOf(if (dark) Color(0xFF334155) else Color(0xFFE2E8F0), if (dark) Color(0xFF334155) else Color(0xFFE2E8F0)))),
            contentAlignment = Alignment.Center) {
            Icon(RotationCalendarIcon, null, tint = if (shown != null) Color.White else color, modifier = Modifier.size(22.dp))
        }
        if (shown != null) Box(Modifier.align(Alignment.BottomStart).size(17.dp).clip(CircleShape).background(Color.White).border(1.5.dp, color, CircleShape), contentAlignment = Alignment.Center) {
            Icon(rotationPhaseIcon(shown), null, tint = color, modifier = Modifier.size(11.dp))
        }
    }
    if (open) ShiftScheduleDialog(myUser, isAdmin, codes, anchor, dark, text, records, { e -> open = false; onOpenRecord(e) }) { open = false }
}

/** نوع اليوم في الدورة (0..27) */
internal fun rotationDayIndex(code: String, anchor: LocalDate, date: LocalDate): Int? =
    hitchStartFor(code, anchor, date)?.let { ChronoUnit.DAYS.between(it, date).toInt() }

internal fun rotationDayNote(idx: Int, english: Boolean = appEnglish): String = when (idx) {
    0 -> if (english) "Arrive 10:00 · on duty 2:00 PM – 8:00 PM" else "الوصول 10:00 · استلام 2:00 ظ – 8:00 م"
    in 1..6 -> if (english) "Day shift 6:00 AM – 6:00 PM" else "نهار 6:00 ص – 6:00 م"
    7 -> if (english) "Day until 2:00 PM · night from 8:00 PM" else "نهار حتى 2:00 ظ · ليل من 8:00 م"
    in 8..13 -> if (english) "Night shift 6:00 PM – 6:00 AM" else "ليل 6:00 م – 6:00 ص"
    14 -> if (english) "Last night ends 5:30 AM · leave starts" else "ينتهي آخر ليل 5:30 ص · تبدأ الإجازة"
    else -> if (english) "On leave" else "إجازة"
}

/** 1.0.140: أيقونة تقويم SVG أوضح (خط أعرض + رأس مصمت + مربعات أيام) للشريط العلوي. */
internal val RotationCalendarIcon: ImageVector by lazy {
    val b = ImageVector.Builder("RotationCalendar", 24.dp, 24.dp, 24f, 24f)
    fun stroke(d: String) = b.addPath(androidx.compose.ui.graphics.vector.PathParser().parsePathString(d).toNodes(), stroke = androidx.compose.ui.graphics.SolidColor(Color.Black), strokeLineWidth = 2.2f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round)
    fun fill(d: String) = b.addPath(androidx.compose.ui.graphics.vector.PathParser().parsePathString(d).toNodes(), fill = androidx.compose.ui.graphics.SolidColor(Color.Black))
    stroke("M5 4.5h14a2 2 0 0 1 2 2V19a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6.5a2 2 0 0 1 2-2z")
    stroke("M8 2.5v4"); stroke("M16 2.5v4")
    fill("M3.2 6.5a2 2 0 0 1 2-2h13.6a2 2 0 0 1 2 2V10H3.2z")
    fill("M6.5 12.5h2.6v2.6H6.5z"); fill("M10.7 12.5h2.6v2.6h-2.6z"); fill("M14.9 12.5h2.6v2.6h-2.6z")
    fill("M6.5 16.4h2.6V19H6.5z"); fill("M10.7 16.4h2.6V19h-2.6z")
    b.build()
}

/** تصفية السجلات بفترة العمل المختومة: day يشمل الاستلام بعد الوصول. */
internal fun recordShiftMatches(raw: JSONObject, period: String): Boolean {
    val ph = rotationPhaseFromKey(raw.optString("shiftPhase")) ?: return false
    return when (period) { "day" -> ph == RotationPhase.DAY || ph == RotationPhase.ARRIVAL; "night" -> ph == RotationPhase.NIGHT; else -> true }
}

/** أيقونة شمس/قمر صغيرة على بطاقة السجل في القائمة. */
@Composable internal fun RecordShiftMiniIcon(raw: JSONObject) {
    val ph = rotationPhaseFromKey(raw.optString("shiftPhase")) ?: return
    if (ph != RotationPhase.DAY && ph != RotationPhase.NIGHT && ph != RotationPhase.ARRIVAL) return
    Icon(rotationPhaseIcon(if (ph == RotationPhase.ARRIVAL) RotationPhase.DAY else ph), contentDescription = rotationPhaseLabel(ph), tint = rotationPhaseColor(ph), modifier = Modifier.size(12.dp))
}

internal fun rotationBlocksAround(code: String, anchor: LocalDate, t: LocalDateTime): List<RotationBlock> {
    val s = hitchStartFor(code, anchor, t.toLocalDate()) ?: return emptyList()
    return hitchBlocks(s.minusDays(28)) + hitchBlocks(s) + hitchBlocks(s.plusDays(28))
}

/** 1.0.140: الحرف المقترح لاستلام التسليم = صاحب الدوام الذي يبدأ عند نهاية دوامي (أو انتهى دوامي قبل 3 ساعات على الأكثر). */
internal fun suggestedHandoverCode(myCode: String, anchor: LocalDate = appRotationAnchor, now: LocalDateTime = rotationNow()): String? {
    val me = normalizeShiftCode(myCode); if (me.isBlank()) return null
    val mine = rotationBlocksAround(me, anchor, now)
    val ref = mine.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }?.end
        ?: mine.filter { !it.end.isAfter(now) && ChronoUnit.MINUTES.between(it.end, now) <= 180 }.maxByOrNull { it.end }?.end
        ?: return null
    return RotationCodes.filter { it != me }.mapNotNull { c ->
        rotationBlocksAround(c, anchor, ref).firstOrNull { b -> !b.start.isBefore(ref.minusMinutes(30)) && !b.start.isAfter(ref.plusHours(7)) }?.let { c to it.start }
    }.minByOrNull { it.second }?.first
}

/** اسم المستلم المقترح من قائمة الموظفين: نفس الحرف، ويُفضَّل نفس المسمى الوظيفي. */
internal fun suggestedHandoverReceiver(me: String, candidates: List<String>): String? {
    val code = suggestedHandoverCode(shiftCodeOfUser(appUserShiftCodes, me)) ?: return null
    val sameCode = candidates.filter { shiftCodeOfUser(appUserShiftCodes, it) == code }
    val myTitle = titleOfUser(appUserTitles, me)
    return sameCode.firstOrNull { myTitle.isNotBlank() && titleOfUser(appUserTitles, it) == myTitle } ?: sameCode.firstOrNull()
}
