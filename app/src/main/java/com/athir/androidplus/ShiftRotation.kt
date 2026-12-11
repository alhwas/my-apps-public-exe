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

/** الحدث القادم المهم لهذا الحرف: (الوقت، الوصف). */
internal fun rotationNextEvent(st: RotationStatus, english: Boolean = appEnglish): Pair<LocalDateTime, String> = when {
    st.phase == RotationPhase.LEAVE -> st.nextArrival to (if (english) "Back from leave (camp 10:00 · on duty 2:00 PM)" else "العودة من الإجازة (السكن 10:00 · الاستلام 2:00 ظ)")
    st.current != null -> st.current.end to (if (st.current.end == st.leaveAt) (if (english) "Last night ends · leave starts" else "ينتهي آخر ليل · تبدأ الإجازة") else if (english) "Shift ends" else "ينتهي دوامك")
    st.next != null -> st.next.start to (if (english) "Next shift: " else "دوامك القادم: ") + rotationPhaseLabel(st.next.phase, english)
    else -> st.leaveAt to (if (english) "Leave starts" else "تبدأ الإجازة")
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
@Composable internal fun ShiftRotationHomeCard(myUser: String, isAdmin: Boolean, codes: Map<String, String>, anchor: LocalDate, dark: Boolean, text: (String, String) -> String, showHeader: Boolean = true, codeOverride: String = "") {
    var now by remember { mutableStateOf(rotationNow()) }
    LaunchedEffect(Unit) { while (true) { delay(30_000); now = rotationNow() } }
    val myCode = normalizeShiftCode(codeOverride).ifBlank { shiftCodeOfUser(codes, myUser) }
    if (myCode.isBlank() && codes.isEmpty() && !isAdmin) return
    val st = remember(myCode, anchor, now) { if (myCode.isBlank()) null else rotationStatus(myCode, anchor, now) }
    val onDuty = remember(codes, anchor, now) {
        RotationCodes.mapNotNull { c -> rotationStatus(c, anchor, now)?.let { c to it } }
    }
    val namesFor: (String) -> String = { c -> codes.filterValues { it == c }.keys.joinToString("، ").ifBlank { "" } }
    val ink = if (dark) Color(0xFFEAF1FA) else Color(0xFF19365A)
    val sub = if (dark) Color(0xFF94A3B8) else Muted
    val shown = st?.let { rotationDisplayPhase(it) }
    val accent = shown?.let { rotationPhaseColor(it) } ?: Navy
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (showHeader) Row(Modifier.fillMaxWidth().padding(horizontal = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(listOf(accent, accent.copy(alpha = .75f)))), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.CalendarMonth, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Text(text("دورتي", "My rotation"), Modifier.padding(horizontal = 8.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ink)
            if (myCode.isNotBlank()) Text(text("الشفت $myCode", "Shift $myCode"), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.clip(CircleShape).background(accent).padding(horizontal = 9.dp, vertical = 2.dp))
            Spacer(Modifier.weight(1f))
            Text(text("توقيت مسقط", "Muscat time"), fontSize = 10.sp, color = sub)
        }
        val shape = RoundedCornerShape(18.dp)
        Column(Modifier.fillMaxWidth().clip(shape).background(if (dark) DarkSurface else Color.White.copy(alpha = .96f)).border(1.dp, accent.copy(alpha = .25f), shape)) {
            if (st != null) {
                // الشريط العلوي: الحالة الآن + العد التنازلي
                val (nextAt, nextLabel) = rotationNextEvent(st)
                Row(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(accent, accent.copy(alpha = .78f)))).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .2f)), contentAlignment = Alignment.Center) { Icon(rotationPhaseIcon(shown ?: st.phase), null, tint = Color.White, modifier = Modifier.size(24.dp)) }
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text(rotationPhaseLabel(shown ?: st.phase), fontSize = 19.sp, fontWeight = FontWeight.Black, color = Color.White)
                        val detail = when {
                            st.phase == RotationPhase.LEAVE -> text("العودة ${rotationWhen(st.nextArrival)}", "Back ${rotationWhen(st.nextArrival)}")
                            st.current != null -> text("على رأس العمل · حتى ${rotationTime(st.current.end)} · اليوم ${st.hitchDay} من 14", "On duty · until ${rotationTime(st.current.end)} · day ${st.hitchDay} of 14")
                            st.next != null -> text("راحة الآن · الدوام ${rotationTime(st.next.start)} · اليوم ${st.hitchDay} من 14", "Resting · on duty ${rotationTime(st.next.start)} · day ${st.hitchDay} of 14")
                            else -> ""
                        }
                        Text(detail, fontSize = 11.sp, color = Color.White.copy(alpha = .92f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(rotationCountdown(now, nextAt), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1)
                        Text(text("متبقٍ", "left"), fontSize = 10.sp, color = Color.White.copy(alpha = .85f))
                    }
                }
                // شريط الدورة: 28 يومًا (وصول · نهار · ليل · إجازة) والمؤشر على اليوم الحالي
                val dayIndex = ChronoUnit.DAYS.between(st.hitchStart, now.toLocalDate()).toInt().coerceIn(0, 27)
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
                    CompositionLocalProvider(LocalLayoutDirection provides if (appEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl) {
                        Row(Modifier.fillMaxWidth().height(16.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                            for (i in 0 until 28) {
                                val col = when { i == 0 -> RotationArrivalColor; i in 1..7 -> RotationDayColor; i in 8..13 -> RotationNightColor; else -> RotationLeaveColor.copy(alpha = .45f) }
                                val cur = i == dayIndex
                                Box(Modifier.weight(1f).height(if (cur) 16.dp else 8.dp).clip(RoundedCornerShape(3.dp)).background(if (i == 7) Brush.verticalGradient(listOf(RotationDayColor, RotationNightColor)) else Brush.linearGradient(listOf(col, col))).then(if (cur) Modifier.border(2.dp, ink, RoundedCornerShape(3.dp)) else Modifier))
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf(text("وصول", "Arrive") to RotationArrivalColor, text("نهار 7", "Day 7") to RotationDayColor, text("ليل 7", "Night 7") to RotationNightColor, text("إجازة 14", "Leave 14") to RotationLeaveColor).forEach { (l, c) ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) { Box(Modifier.size(7.dp).clip(CircleShape).background(c)); Text(l, fontSize = 10.sp, color = sub) }
                            }
                        }
                    }
                }
                RotationDivider(dark)
                RotationInfoRow(Icons.Default.Schedule, accent, nextLabel, rotationWhen(nextAt), ink, sub)
                if (st.phase != RotationPhase.LEAVE) {
                    RotationDivider(dark)
                    if (now.isBefore(st.nightSwitchAt) && st.phase != RotationPhase.NIGHT)
                        RotationInfoRow(SvgIcons.Moon, RotationNightColor, text("الانتقال لليل", "Switch to nights"), rotationWhen(st.nightSwitchAt), ink, sub)
                    else
                        RotationInfoRow(Icons.Default.Luggage, RotationLeaveColor, text("بداية الإجازة", "Leave starts"), rotationWhen(st.leaveAt) + " · " + rotationCountdown(now, st.leaveAt), ink, sub)
                }
            } else {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = Navy, modifier = Modifier.size(18.dp))
                    Text(if (isAdmin) text("حدّد حرف الشفت (A–D) لكل موظف من «إدارة الحسابات»، وتاريخ بداية الدورة من إعدادات الصيانة.", "Set each employee's shift letter (A–D) in Accounts, and the cycle start in maintenance settings.") else text("لم يُحدَّد حرف شفتك بعد؛ اطلبه من المشرف.", "Your shift letter isn't set yet; ask your supervisor."), Modifier.padding(horizontal = 9.dp), fontSize = 11.sp, color = sub)
                }
            }
            // من على الدوام الآن (لكل الحروف)
            // 1.0.140: «في الموقع الآن» = المناوب في هذه اللحظة فقط، وقبل التبديل بساعة شارة «قرب الانتقال».
            val dutyNow = onDuty.firstOrNull { it.second.current != null }
            val nextUp = onDuty.mapNotNull { (c, s2) -> s2.next?.let { c to it } }.minByOrNull { it.second.start }
            val soon = nextUp?.takeIf { ChronoUnit.MINUTES.between(now, it.second.start) in 0..60 }
            RotationDivider(dark)
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text("المناوب الآن", "On duty now"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = sub)
                Spacer(Modifier.weight(1f))
                if (dutyNow == null) Text(text("لا أحد على رأس العمل (تبديل/راحة)", "Nobody on shift (changeover)"), fontSize = 11.sp, color = sub)
                dutyNow?.let { (c, s2) -> val ph = s2.current!!.phase; RotationDutyChip(rotationPhaseColor(ph), rotationPhaseIcon(ph), c, namesFor(c)) }
            }
            soon?.let { (c, blk) -> RotationTransitionBanner(dutyNow?.first, c, namesFor(c), blk, now, dark, text) }
        }
    }
}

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

@Composable internal fun RotationDivider(dark: Boolean) { Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(1.dp).background(if (dark) Color.White.copy(alpha = .08f) else Hairline)) }

@Composable internal fun RotationInfoRow(icon: ImageVector, color: Color, label: String, value: String, ink: Color, sub: Color) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = .12f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = color, modifier = Modifier.size(15.dp)) }
        Text(label, Modifier.padding(horizontal = 9.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1)
        Spacer(Modifier.weight(1f))
        Text(value, fontSize = 11.sp, color = sub, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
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

@Composable internal fun ShiftScheduleDialog(myUser: String, isAdmin: Boolean, codes: Map<String, String>, anchor: LocalDate, dark: Boolean, text: (String, String) -> String, records: List<MaintenanceEntry>, onOpenRecord: (MaintenanceEntry) -> Unit, onDismiss: () -> Unit) {
    val myCode = shiftCodeOfUser(codes, myUser)
    // المشرف بلا حرف يستطيع استعراض أي حرف؛ الموظف يرى جدوله فقط.
    var viewCode by remember { mutableStateOf(myCode.ifBlank { "A" }) }
    val st = remember(viewCode, anchor) { rotationStatus(viewCode, anchor) }
    val shown = st?.let { rotationDisplayPhase(it) } ?: RotationPhase.LEAVE
    val accent = rotationPhaseColor(shown)
    val dlgScrollState = rememberScrollState()
    val dlgScrollFocus = remember { FocusRequester() }
    val dlgScrollScope = rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {DialogNoticeHost();
        Column(Modifier.fillMaxWidth(0.96f).heightIn(max = 720.dp).clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surface)) {
            Row(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(accent, accent.copy(alpha = .8f)))).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = .2f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.CalendarMonth, null, tint = Color.White, modifier = Modifier.size(19.dp)) }
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(text("جدول دوامي", "My work schedule"), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(text("14 يوم عمل · 14 إجازة · بتوقيت مسقط", "14 on · 14 off · Muscat time"), fontSize = 11.sp, color = Color.White.copy(alpha = .88f))
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = text("إغلاق", "Close"), tint = Color.White) }
            }
            Box(Modifier.fillMaxWidth().weight(1f)) {
                DiamondPatternBackground(dark = dark, modifier = Modifier.matchParentSize())
                Column(Modifier.fillMaxWidth().fillMaxHeight().focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState).padding(horizontal = 10.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isAdmin && myCode.isBlank()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(text("استعراض:", "View:"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Muted)
                            RotationCodes.forEach { c -> FilterChip(viewCode == c, { viewCode = c }, label = { Text(c, fontWeight = FontWeight.ExtraBold) }) }
                        }
                    }
                    ShiftRotationHomeCard(myUser, isAdmin, codes, anchor, dark, text, showHeader = false, codeOverride = viewCode)
                    RotationMonthCalendar(viewCode, anchor, dark, text, codes, records, onOpenRecord)
                }
            }
        }
    }
}

/** 1.0.140: تقويم مضغوط — الأسبوع الحالي في صف واحد، و«عرض الشهر» يفتح الشهر. الضغط على أي يوم يفتح «تفاصيل اليوم». */
@Composable internal fun RotationMonthCalendar(code: String, anchor: LocalDate, dark: Boolean, text: (String, String) -> String, codes: Map<String, String> = emptyMap(), records: List<MaintenanceEntry> = emptyList(), onOpenRecord: (MaintenanceEntry) -> Unit = {}) {
    val today = remember { rotationNow().toLocalDate() }
    val expanded = false // 1.0.141: الشهر يفتح في نافذة «التقويم» بملء الشاشة بدل التوسعة داخل النافذة
    var fullOpen by remember { mutableStateOf(false) }
    var month by remember { mutableStateOf(java.time.YearMonth.from(today)) }
    var dayOpen by remember { mutableStateOf<LocalDate?>(null) }
    var selectedDay by remember { mutableStateOf<LocalDate?>(null) }
    val recordDays = remember(records) { records.map { logDateKey(it.raw) }.toSet() }
    val ink = if (dark) Color(0xFFEAF1FA) else Color(0xFF19365A)
    val sub = if (dark) Color(0xFF94A3B8) else Muted
    val shape = RoundedCornerShape(18.dp)
    val locale = rotLocale(appEnglish)
    Column(Modifier.fillMaxWidth().clip(shape).background(if (dark) DarkSurface else Color.White.copy(alpha = .97f)).border(1.dp, if (dark) Color.White.copy(alpha = .08f) else Hairline, shape).padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (expanded) {
                IconButton(onClick = { month = month.minusMonths(1) }, modifier = Modifier.size(34.dp)) { Icon(Icons.Default.ChevronRight, text("الشهر السابق", "Previous month"), tint = ink) }
                Text(month.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)), Modifier.weight(1f).clickable { month = java.time.YearMonth.from(today) }, textAlign = TextAlign.Center, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                IconButton(onClick = { month = month.plusMonths(1) }, modifier = Modifier.size(34.dp)) { Icon(Icons.Default.ChevronLeft, text("الشهر التالي", "Next month"), tint = ink) }
            } else {
                Icon(Icons.Default.CalendarMonth, null, tint = ink, modifier = Modifier.size(18.dp))
                Text(text("هذا الأسبوع", "This week"), Modifier.weight(1f).padding(horizontal = 6.dp), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = ink)
            }
            TextButton(onClick = { fullOpen = true }) {
                Icon(Icons.Default.OpenInFull, null, modifier = Modifier.size(14.dp))
                Text(text(" التقويم الكامل", " Full calendar"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        val heads = if (appEnglish) listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat") else listOf("أحد", "اثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) { heads.forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = sub) } }
        // الأيام المعروضة: أسبوع اليوم (من الأحد) أو الشهر كاملًا
        val weeks: List<List<LocalDate?>> = if (!expanded) {
            val start = today.minusDays((today.dayOfWeek.value % 7).toLong())
            listOf((0 until 7).map { start.plusDays(it.toLong()) })
        } else {
            val first = month.atDay(1); val lead = first.dayOfWeek.value % 7
            val cells = List(lead) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
            cells.chunked(7).map { w -> w + List(7 - w.size) { null } }
        }
        var dayN = 0; var nightN = 0; var offN = 0
        weeks.forEach { week ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                week.forEach { date ->
                    if (date == null) { Spacer(Modifier.weight(1f).height(46.dp)) } else {
                        val idx = rotationDayIndex(code, anchor, date) ?: 27
                        when (idx) { in 1..7 -> dayN++; in 8..13 -> nightN++; in 15..27 -> offN++; else -> {} }
                        RotationDayCell(date, idx, date == today, date.toString() in recordDays, ink, Modifier.weight(1f), date == selectedDay) { selectedDay = date; dayOpen = date }
                    }
                }
            }
        }
        if (expanded) Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf(Triple(text("نهار", "Days"), dayN, RotationDayColor), Triple(text("ليل", "Nights"), nightN, RotationNightColor), Triple(text("إجازة", "Leave"), offN, RotationLeaveColor)).forEach { (l, v, c) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$v", fontSize = 18.sp, fontWeight = FontWeight.Black, color = c); Text(l, fontSize = 10.sp, color = sub) }
            }
        }
        Text(text("اضغط على أي يوم لعرض دوامه والمناوبين وأعمال الصيانة فيه.", "Tap a day for its shift, who was on duty and the maintenance work."), Modifier.padding(top = 6.dp), fontSize = 10.sp, color = sub)
    }
    dayOpen?.let { d -> RotationDayDialog(d, code, anchor, codes, records, dark, text, { e -> dayOpen = null; onOpenRecord(e) }) { dayOpen = null } }
    if (fullOpen) RotationCalendarScreen(code, anchor, codes, records, dark, text, onOpenRecord) { fullOpen = false }
}

@Composable internal fun RotationDayCell(date: LocalDate, idx: Int, isToday: Boolean, hasRecords: Boolean, ink: Color, modifier: Modifier, isSelected: Boolean = false, onClick: () -> Unit) {
    val bg: Brush = when (idx) {
        0 -> Brush.linearGradient(listOf(RotationArrivalColor, RotationArrivalColor))
        in 1..6 -> Brush.linearGradient(listOf(RotationDayColor, RotationDayColor))
        7 -> Brush.verticalGradient(listOf(RotationDayColor, RotationNightColor))
        in 8..13 -> Brush.linearGradient(listOf(RotationNightColor, RotationNightColor))
        14 -> Brush.verticalGradient(listOf(RotationNightColor, RotationLeaveColor.copy(alpha = .25f)))
        else -> Brush.linearGradient(listOf(RotationLeaveColor.copy(alpha = .14f), RotationLeaveColor.copy(alpha = .14f)))
    }
    val onWork = idx in 0..14
    Box(modifier.height(46.dp).clip(RoundedCornerShape(10.dp)).background(bg)
        .then(if (isToday || isSelected) Modifier.border(2.dp, ink, RoundedCornerShape(10.dp)) else Modifier)
        .clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${date.dayOfMonth}", fontSize = 13.sp, fontWeight = if (isToday) FontWeight.Black else FontWeight.Bold, color = if (onWork) Color.White else ink)
            if (onWork) Icon(when (idx) { 0 -> Icons.Default.FlightLand; in 1..6 -> Icons.Default.WbSunny; 7 -> Icons.Default.SwapHoriz; 14 -> Icons.Default.Luggage; else -> SvgIcons.Moon }, null, tint = Color.White.copy(alpha = .9f), modifier = Modifier.size(10.dp))
        }
        // نقطة: توجد أعمال صيانة مسجلة في هذا اليوم
        if (hasRecords) Box(Modifier.align(Alignment.TopStart).padding(4.dp).size(6.dp).clip(CircleShape).background(if (onWork) Color.White else HeadingStatus))
    }
}

/** نافذة تفاصيل يوم: دوامي، المناوبون نهارًا وليلًا، وأعمال الصيانة المسجلة (الضغط يفتح السجل). */
@Composable internal fun RotationDayDialog(date: LocalDate, code: String, anchor: LocalDate, codes: Map<String, String>, records: List<MaintenanceEntry>, dark: Boolean, text: (String, String) -> String, onOpenRecord: (MaintenanceEntry) -> Unit, onDismiss: () -> Unit) {
    val idx = rotationDayIndex(code, anchor, date) ?: 27
    val col = when (idx) { 0 -> RotationArrivalColor; in 1..7 -> RotationDayColor; in 8..14 -> RotationNightColor; else -> RotationLeaveColor }
    val locale = rotLocale(appEnglish)
    val dayRecords = remember(records, date) { records.filter { logDateKey(it.raw) == date.toString() }.sortedBy { it.raw.optString("timestamp") } }
    val namesFor: (String) -> String = { c -> codes.filterValues { it == c }.keys.joinToString("، ") }
    // من نهار هذا اليوم ومن ليله (الليل الذي يبدأ مساء هذا اليوم)
    // الأحد يجمع اثنين للنهار: صاحب أسبوعه الأول حتى 2:00 ظ، والقادم من الإجازة من 2:00 ظ.
    val dayCodes = RotationCodes.filter { c -> rotationDayIndex(c, anchor, date)?.let { it in 0..7 } == true }.sortedByDescending { c -> rotationDayIndex(c, anchor, date) ?: 0 }
    val nightCode = RotationCodes.firstOrNull { c -> rotationDayIndex(c, anchor, date)?.let { it in 7..13 } == true }
    val ink = if (dark) Color(0xFFEAF1FA) else Color(0xFF19365A)
    val sub = if (dark) Color(0xFF94A3B8) else Muted
    val dlgScrollState = rememberScrollState()
    val dlgScrollFocus = remember { FocusRequester() }
    val dlgScrollScope = rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {DialogNoticeHost();
        Column(Modifier.fillMaxWidth(0.92f).heightIn(max = 640.dp).clip(RoundedCornerShape(22.dp)).background(MaterialTheme.colorScheme.surface)) {
            Row(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(col, col.copy(alpha = .8f)))).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(date.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", locale)), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(rotationDayNote(idx), fontSize = 12.sp, color = Color.White.copy(alpha = .92f))
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, text("إغلاق", "Close"), tint = Color.White) }
            }
            Column(Modifier.fillMaxWidth().fillMaxHeight().focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState).padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (idx in 0..14) Text(text("يومك ${minOf(idx, 13) + 1} من 14 في الموقع", "Your day ${minOf(idx, 13) + 1} of 14 on site"), fontSize = 11.sp, color = sub)
                Text(text("المناوبون", "On duty"), Modifier.padding(top = 10.dp, bottom = 6.dp), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayCodes.forEach { RotationDutyChip(RotationDayColor, Icons.Default.WbSunny, it, namesFor(it)) }
                    nightCode?.let { RotationDutyChip(RotationNightColor, SvgIcons.Moon, it, namesFor(it)) }
                }
                Box(Modifier.fillMaxWidth().padding(vertical = 10.dp).height(1.dp).background(if (dark) Color.White.copy(alpha = .08f) else Hairline))
                // 1.0.141: مواعيدي وملاحظاتي لهذا التاريخ (مع التذكير)
                AgendaDaySection(date, dark, text)
                Box(Modifier.fillMaxWidth().padding(vertical = 10.dp).height(1.dp).background(if (dark) Color.White.copy(alpha = .08f) else Hairline))
                Text(text("أعمال الصيانة (${dayRecords.size})", "Maintenance work (${dayRecords.size})"), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                if (dayRecords.isEmpty()) Text(text("لا توجد أعمال مسجلة في هذا اليوم.", "No work recorded on this day."), Modifier.padding(vertical = 8.dp), fontSize = 12.sp, color = sub)
                dayRecords.forEachIndexed { i, e ->
                    if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(if (dark) Color.White.copy(alpha = .06f) else Hairline))
                    Row(Modifier.fillMaxWidth().clickable { onOpenRecord(e) }.padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.width(3.dp).height(32.dp).background(rotationPhaseFromKey(e.raw.optString("shiftPhase"))?.let { rotationPhaseColor(it) } ?: TealPrimary))
                        Column(Modifier.weight(1f)) {
                            Text(maintenanceTypeLabel(e.raw.optString("workType").ifBlank { e.title }, text), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(listOf(formatLocalTimestamp(e.raw.optString("timestamp", e.date)), e.raw.optString("employee").ifBlank { e.person }).filter { it.isNotBlank() }.joinToString(" · "), fontSize = 11.sp, color = sub, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        RecordShiftMiniIcon(e.raw)
                        Icon(Icons.Default.ChevronLeft, null, tint = sub, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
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
