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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.runtime.rememberCoroutineScope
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
import android.app.AlarmManager
import android.app.PendingIntent
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import java.time.YearMonth
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp

// ════════════════════════════════════════════════════════════════════
// 1.0.177: واجهة «جدولتي» داخل النظام المتكامل — نافذة «جدول دوامي»،
// التقويم بأشرطة الأسابيع المتدرجة (ميلادي/هجري)، ونافذة تفاصيل اليوم.
// حلّت محل التقويم السابق بالكامل (لا طبقتين).
// ════════════════════════════════════════════════════════════════════

internal data class SchedCell(val date: LocalDate, val inMonth: Boolean, val main: String, val mini: String, val hasAppt: Boolean, val hasEvent: Boolean, val hasWork: Boolean)

/** صفوف أسابيع (من الأحد) تغطي [first]..[last]؛ الأيام خارج الشهر باهتة. */
internal fun schedRows(ctx: Context, first: LocalDate, last: LocalDate, hijri: Boolean, apptDays: Set<String>, workDays: Set<String>, inMonth: (LocalDate) -> Boolean): List<List<SchedCell>> {
    val eventDays = Occasions.all(ctx).map { it.date }.toSet()
    val rows = ArrayList<List<SchedCell>>()
    var d = schedWeekStart(first)
    while (!d.isAfter(last)) {
        rows += (0..6).map { i ->
            val day = d.plusDays(i.toLong())
            val h = HijriCalendar.fromGregorian(day).day.toString()
            val g = day.dayOfMonth.toString()
            SchedCell(day, inMonth(day), if (hijri) h else g, if (hijri) g else h, day.toString() in apptDays, day in eventDays, day.toString() in workDays)
        }
        d = d.plusDays(7)
    }
    return rows
}

internal fun schedInk(dark: Boolean) = if (dark) Color(0xFFEAF1FA) else Color(0xFF19365A)
internal fun schedSub(dark: Boolean) = if (dark) Color(0xFF94A3B8) else Muted
internal fun schedPaper(dark: Boolean) = if (dark) DarkSurface else Color.White
internal fun schedLine(dark: Boolean) = if (dark) Color.White.copy(alpha = .08f) else Hairline

@Composable internal fun SchedSheet(dark: Boolean, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(modifier.fillMaxWidth().clip(shape).background(schedPaper(dark)).border(1.dp, schedLine(dark), shape).padding(14.dp), content = content)
}

@Composable internal fun SchedDivider(dark: Boolean) { Box(Modifier.fillMaxWidth().padding(vertical = 10.dp).height(1.dp).background(schedLine(dark))) }

@Composable internal fun SchedLetter(code: String, color: Color, size: Dp = 30.dp, filled: Boolean = true) {
    Box(Modifier.size(size).clip(CircleShape).background(if (filled) color else color.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
        Text(code, fontSize = (size.value * .45f).sp, fontWeight = FontWeight.Black, color = if (filled) Color.White else color)
    }
}

@Composable internal fun SchedInfoRow(icon: ImageVector, color: Color, title: String, value: String, dark: Boolean, trail: String = "") {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(color.copy(alpha = .13f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = color, modifier = Modifier.size(21.dp)) }
        Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = schedInk(dark))
            if (value.isNotBlank()) Text(value, fontSize = 12.sp, color = schedSub(dark))
        }
        if (trail.isNotBlank()) Text(trail, fontSize = 12.sp, color = schedSub(dark))
    }
}

internal fun schedKindIcon(kind: SchedKind, onLeave: Boolean = false): ImageVector = when {
    onLeave -> Icons.Default.BeachAccess
    kind == SchedKind.ARRIVAL -> Icons.Default.FlightLand
    kind == SchedKind.DAY -> Icons.Default.WbSunny
    kind == SchedKind.SWITCH -> Icons.Default.SwapHoriz
    kind == SchedKind.NIGHT -> SvgIcons.Moon
    kind == SchedKind.DEPART -> Icons.Default.Luggage
    else -> Icons.Default.BeachAccess
}

/** شريط الدورة 28 نقطة (وصول · نهار · تحويل · ليل · إجازة) والمؤشر على اليوم. */
@Composable internal fun SchedDotsTimeline(current: Int, dark: Boolean) {
    CompositionLocalProvider(LocalLayoutDirection provides if (appEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl) {
        Row(Modifier.fillMaxWidth().height(22.dp).padding(bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            for (i in 0 until 28) {
                val cur = i == current
                val brush = when (i) {
                    7 -> Brush.horizontalGradient(listOf(SchedDay, SchedNight))
                    14 -> Brush.horizontalGradient(listOf(SchedNight, Color(0xFF38BDF8)))
                    else -> SolidColor(when { i == 0 -> SchedArrival; i in 1..6 -> SchedDay; i in 8..13 -> SchedNight; else -> Color(0xFF38BDF8) })
                }
                Box(Modifier.weight(1f).height(if (cur) 22.dp else 12.dp).clip(RoundedCornerShape(6.dp)).background(brush).then(if (cur) Modifier.border(2.dp, schedInk(dark), RoundedCornerShape(6.dp)) else Modifier))
            }
        }
    }
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf(tr("وصول", "Arrive") to SchedArrival, tr("نهار 7", "Day 7") to SchedDay, tr("ليل 7", "Night 7") to SchedNight, tr("إجازة 14", "Off 14") to SchedOff).forEach { (l, c) ->
            Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(10.dp).clip(CircleShape).background(c)); Text(l, Modifier.padding(start = 5.dp), fontSize = 12.sp, color = schedSub(dark)) }
        }
    }
}

// ─────────────────────────── تقويم أشرطة الأسابيع ───────────────────────────
/**
 * كل صف أسبوع (الأحد ← السبت) شريط واحد بتدرّج لوني من بدايته لنهايته. لأن كل مرحلة
 * تبدأ الأحد، الصف = مرحلة واحدة. الضغط يفتح اليوم، والسحب أفقيًا يغيّر الشهر.
 */
@Composable internal fun RibbonCalendar(rows: List<List<SchedCell>>, code: String, anchor: LocalDate, dark: Boolean, selected: LocalDate?, rowHeight: Dp = 64.dp, showHeader: Boolean = true, onDay: (LocalDate) -> Unit, onSwipe: ((Int) -> Unit)? = null) {
    val rtl = !appEnglish
    val today = remember { rotationNow().toLocalDate() }
    val measurer = rememberTextMeasurer()
    val baseStyle = MaterialTheme.typography.bodyMedium
    val density = LocalDensity.current
    val headerH = if (showHeader) 30.dp else 0.dp
    val gap = 8.dp
    val total = headerH + rowHeight * rows.size + gap * (rows.size - 1).coerceAtLeast(0) + 4.dp
    val noCode = normalizeShiftCode(code).isBlank()
    val neutral = if (dark) Color(0xFF334155) else Color(0xFFCBD5E1)
    val ink = schedInk(dark); val sub = schedSub(dark)
    val primary = MaterialTheme.colorScheme.primary
    val washColor = schedPaper(dark).copy(alpha = .36f)
    val ringDark = if (dark) Color(0xFFFBBF24) else Color(0xFF0B1A3F)
    val pPlane = rememberVectorPainter(Icons.Default.FlightLand)
    val pSun = rememberVectorPainter(Icons.Default.WbSunny)
    val pSwap = rememberVectorPainter(Icons.Default.SwapHoriz)
    val pMoon = rememberVectorPainter(SvgIcons.Moon)
    val pBag = rememberVectorPainter(Icons.Default.Luggage)
    val heads = if (appEnglish) SchedFmt.sunWeekShortEn else SchedFmt.sunWeekShortAr
    val cds = remember(rows, code, anchor) { rows.map { r -> r.map { c -> if (noCode) null else schedCycleDay(code, anchor, c.date) } } }
    val swipeThreshold = with(density) { 60.dp.toPx() }
    var dragX by remember { mutableFloatStateOf(0f) }
    Canvas(Modifier.fillMaxWidth().height(total)
        .pointerInput(rows) {
            detectTapGestures { o ->
                val hh = headerH.toPx(); val rh = rowHeight.toPx(); val g = gap.toPx()
                if (o.y < hh) return@detectTapGestures
                val r = ((o.y - hh) / (rh + g)).toInt()
                if (r !in rows.indices || (o.y - hh) - r * (rh + g) > rh) return@detectTapGestures
                val visual = (o.x / (size.width / 7f)).toInt().coerceIn(0, 6)
                rows[r].getOrNull(if (rtl) 6 - visual else visual)?.let { onDay(it.date) }
            }
        }
        .then(if (onSwipe == null) Modifier else Modifier.pointerInput(onSwipe) {
            detectHorizontalDragGestures(onDragStart = { dragX = 0f }, onDragEnd = {
                if (kotlin.math.abs(dragX) > swipeThreshold) { val forward = if (rtl) dragX < 0 else dragX > 0; onSwipe(if (forward) 1 else -1) }
                dragX = 0f
            }) { _, dx -> dragX += dx }
        })) {
        val cellW = size.width / 7f
        val hh = headerH.toPx(); val rh = rowHeight.toPx(); val g = gap.toPx(); val radius = 18.dp.toPx()
        fun colX(col: Int) = (if (rtl) 6 - col else col) * cellW
        if (showHeader) for (c in 0..6) {
            val l = measurer.measure(heads[c], baseStyle.copy(fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = if (c == 5) primary else sub))
            drawText(l, topLeft = Offset(colX(c) + cellW / 2 - l.size.width / 2, hh * .5f - l.size.height / 2))
        }
        rows.forEachIndexed { r, cells ->
            val top = hh + r * (rh + g)
            val colors = (0..6).map { v -> val col = if (rtl) 6 - v else v; cds[r][col]?.let { schedCellColor(it) } ?: neutral }
            // ظل ملوّن خفيف تحت الشريط ثم الشريط المتدرّج
            drawRoundRect(colors[3].copy(alpha = .24f), Offset(6.dp.toPx(), top + 5.dp.toPx()), Size(size.width - 12.dp.toPx(), rh - 2.dp.toPx()), CornerRadius(radius))
            val stops = (0..6).map { v -> ((v + .5f) / 7f) to colors[v] }.toTypedArray()
            val path = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, top, size.width, top + rh, CornerRadius(radius))) }
            drawPath(path, Brush.horizontalGradient(*stops, startX = 0f, endX = size.width))
            clipPath(path) {
                cells.forEachIndexed { c, cell -> if (!cell.inMonth) drawRect(washColor, Offset(colX(c), top), Size(cellW, rh)) }
                for (v in 1..6) drawLine(Color.White.copy(alpha = .27f), Offset(v * cellW, top + 10.dp.toPx()), Offset(v * cellW, top + rh - 10.dp.toPx()), 1.dp.toPx())
            }
            cells.forEachIndexed { c, cell ->
                val x = colX(c); val cx = x + cellW / 2
                val cd = cds[r][c]
                val cellColor = cd?.let { schedCellColor(it) } ?: neutral
                val fg = when { !cell.inMonth -> sub.copy(alpha = .6f); cd == null -> ink; cellColor.luminance() > .6f -> Color(0xFF4A2A05); else -> Color.White }
                val inner = Offset(x + 3.5.dp.toPx(), top + 3.5.dp.toPx()); val innerSize = Size(cellW - 7.dp.toPx(), rh - 7.dp.toPx())
                val isToday = cell.date == today
                if (cell.date == selected && !isToday) {
                    drawRoundRect(Color.White.copy(alpha = .27f), inner, innerSize, CornerRadius(13.dp.toPx()))
                    drawRoundRect(Color.White, inner, innerSize, CornerRadius(13.dp.toPx()), style = Stroke(2.6.dp.toPx()))
                }
                if (isToday) {
                    drawRoundRect(Color.White, inner, innerSize, CornerRadius(13.dp.toPx()), style = Stroke(2.6.dp.toPx()))
                    val d2 = 2.4.dp.toPx()
                    drawRoundRect(ringDark, Offset(inner.x + d2, inner.y + d2), Size(innerSize.width - 2 * d2, innerSize.height - 2 * d2), CornerRadius(11.dp.toPx()), style = Stroke(2.dp.toPx()))
                }
                val n = measurer.measure(cell.main, baseStyle.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold, color = fg))
                drawText(n, topLeft = Offset(cx - n.size.width / 2, top + rh * .40f - n.size.height / 2))
                val m = measurer.measure(cell.mini, baseStyle.copy(fontSize = 9.5.sp, color = fg.copy(alpha = .75f)))
                drawText(m, topLeft = Offset(cx - m.size.width / 2, top + rh * .63f - m.size.height / 2))
                if (cd != null && cell.inMonth) {
                    val kind = schedKindOf(cd)
                    val painter = when (kind) { SchedKind.ARRIVAL -> pPlane; SchedKind.SWITCH -> pSwap; SchedKind.DEPART -> pBag; SchedKind.DAY -> pSun; SchedKind.NIGHT -> pMoon; else -> null }
                    if (painter != null) {
                        val special = kind == SchedKind.ARRIVAL || kind == SchedKind.SWITCH || kind == SchedKind.DEPART
                        val s = (if (special) 14 else 11).dp.toPx()
                        translate(cx - s / 2, top + rh * .73f) { with(painter) { draw(Size(s, s), alpha = if (special) 1f else .8f, colorFilter = ColorFilter.tint(fg)) } }
                    }
                }
                // علامات: موعد (أخضر) · مناسبة (أرجواني) · صيانة (كحلي)
                var mx = if (rtl) x + 10.dp.toPx() else x + cellW - 10.dp.toPx()
                val my = top + 10.dp.toPx()
                listOfNotNull(SchedApptDot.takeIf { cell.hasAppt }, SchedEventDot.takeIf { cell.hasEvent }, Color(0xFF0F172A).takeIf { cell.hasWork }).forEach { dc ->
                    drawCircle(Color.White, 4.2.dp.toPx(), Offset(mx, my)); drawCircle(dc, 2.4.dp.toPx(), Offset(mx, my))
                    mx += if (rtl) 9.dp.toPx() else -9.dp.toPx()
                }
            }
        }
    }
}

// ─────────────────────────── بطاقة الدوام ───────────────────────────
@Composable internal fun ScheduleHeroCard(code: String, anchor: LocalDate, codes: Map<String, String>, dark: Boolean, text: (String, String) -> String, isAdmin: Boolean) {
    var now by remember { mutableStateOf(rotationNow()) }
    LaunchedEffect(Unit) { while (true) { delay(30_000); now = rotationNow() } }
    val ink = schedInk(dark); val sub = schedSub(dark)
    val shape = RoundedCornerShape(26.dp)
    val c = normalizeShiftCode(code)
    val st = remember(c, anchor, now) { if (c.isBlank()) null else rotationStatus(c, anchor, now) }
    val namesFor: (String) -> String = { x -> codes.filterValues { it == x }.keys.joinToString("، ") }
    Column(Modifier.fillMaxWidth().shadow(3.dp, shape).clip(shape).background(schedPaper(dark))) {
        if (st == null) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint = Navy, modifier = Modifier.size(20.dp))
                Text(if (isAdmin) text("حدّد حرف الشفت (A–D) لكل موظف من «إدارة الحسابات»، وتاريخ بداية الدورة من إعدادات الصيانة.", "Set each employee's shift letter (A–D) in Accounts, and the cycle start in maintenance settings.") else text("لم يُحدَّد حرف شفتك بعد؛ اطلبه من المشرف.", "Your shift letter isn't set yet; ask your supervisor."), Modifier.padding(horizontal = 10.dp), fontSize = 12.sp, color = sub)
            }
            return@Column
        }
        val today = now.toLocalDate()
        val cd = schedCycleDay(c, anchor, today) ?: 27
        val onLeave = st.phase == RotationPhase.LEAVE
        val cur = st.current
        val headKind = when {
            cur?.phase == RotationPhase.ARRIVAL -> SchedKind.ARRIVAL
            cur?.phase == RotationPhase.NIGHT && cd == 7 -> SchedKind.SWITCH
            cur?.phase == RotationPhase.NIGHT -> SchedKind.NIGHT
            cur?.phase == RotationPhase.DAY -> SchedKind.DAY
            else -> schedKindOf(cd)
        }
        val title: String; val subLine: String; val target: LocalDateTime?; val caption: String
        when {
            onLeave -> { title = text("إجازة", "On leave"); subLine = text("العودة ${SchedFmt.dayShort(st.nextArrival.toLocalDate())} · ${SchedFmt.time(st.nextArrival.toLocalTime())}", "Back ${SchedFmt.dayShort(st.nextArrival.toLocalDate())} · ${SchedFmt.time(st.nextArrival.toLocalTime())}"); target = st.nextArrival; caption = text("متبقٍ على العودة", "until return") }
            cur != null -> {
                title = when { headKind == SchedKind.ARRIVAL -> text("يوم الوصول", "Arrival day"); headKind == SchedKind.SWITCH -> text("أول ليلة", "First night"); else -> rotationPhaseLabel(cur.phase) }
                subLine = text("في الدوام الآن · ${SchedFmt.time(cur.start.toLocalTime())} – ${SchedFmt.time(cur.end.toLocalTime())}", "On duty · ${SchedFmt.time(cur.start.toLocalTime())} – ${SchedFmt.time(cur.end.toLocalTime())}")
                target = cur.end; caption = if (cur.end == st.leaveAt) text("على بداية الإجازة", "until leave") else text("على نهاية الدوام", "until shift ends")
            }
            else -> {
                title = schedKindLabel(schedKindOf(cd))
                val nx = st.next
                if (nx != null) {
                    val nd = nx.start.toLocalDate()
                    val whenTxt = when (nd) { today -> text("اليوم", "today"); today.plusDays(1) -> text("غدًا", "tomorrow"); else -> SchedFmt.dayShort(nd) }
                    subLine = text("الدوام القادم $whenTxt · ${SchedFmt.time(nx.start.toLocalTime())}", "Next shift $whenTxt · ${SchedFmt.time(nx.start.toLocalTime())}")
                    target = nx.start; caption = text("على بداية الدوام", "until shift starts")
                } else { subLine = rotationDayNote(cd); target = null; caption = "" }
            }
        }
        // رأس متدرّج: النصوص والعدّاد في جهة، والرسمة في الجهة الأخرى
        Row(Modifier.fillMaxWidth().background(Brush.linearGradient(schedKindGradient(headKind, onLeave))).padding(start = 16.dp, end = 10.dp, top = 16.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = .2f)).border(1.dp, Color.White.copy(alpha = .24f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) { Icon(schedKindIcon(headKind, onLeave), null, tint = Color.White, modifier = Modifier.size(24.dp)) }
                    Text(title, Modifier.padding(horizontal = 10.dp), fontSize = 25.sp, fontWeight = FontWeight.Black, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(subLine, Modifier.padding(top = 10.dp), fontSize = 13.sp, color = Color.White.copy(alpha = .93f))
                if (target != null) Row(Modifier.padding(top = 12.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = .17f)).padding(start = 10.dp, end = 12.dp, top = 7.dp, bottom = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.jad_clock), null, Modifier.size(20.dp))
                    Column(Modifier.padding(start = 8.dp)) {
                        Text(rotationCountdown(now, target), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1)
                        Text(caption, fontSize = 11.5.sp, color = Color.White.copy(alpha = .88f), maxLines = 1)
                    }
                }
            }
            Image(painterResource(schedIllustration(headKind, onLeave)), null, Modifier.padding(start = 6.dp).size(104.dp))
        }
        // الجسم
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)) {
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (cd <= 13) text("أيام العمل · اليوم ${cd + 1} من 14", "Work · day ${cd + 1} of 14") else text("الإجازة · اليوم ${cd - 13} من 14", "Leave · day ${cd - 13} of 14"), Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = sub)
                Row(Modifier.clip(CircleShape).background(Navy.copy(alpha = if (dark) .35f else .08f)).padding(start = 4.dp, end = 12.dp, top = 3.dp, bottom = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    SchedLetter(c, schedKindColor(headKind), 26.dp)
                    Text(text("الشفت $c", "Shift $c"), Modifier.padding(start = 6.dp), fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                }
            }
            SchedDotsTimeline(cd, dark)
            SchedDivider(dark)
            SchedInfoRow(Icons.Default.Schedule, schedKindColor(schedKindOf(cd)), schedKindLabel(schedKindOf(cd)), rotationDayNote(cd), dark, SchedFmt.weekday(today))
            SchedDivider(dark)
            // المناوب الآن + قرب الانتقال
            val onDuty = remember(codes, anchor, now) { RotationCodes.mapNotNull { x -> rotationStatus(x, anchor, now)?.let { x to it } } }
            val dutyNow = onDuty.filter { it.second.current != null }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text("المناوب الآن", "On duty now"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = sub)
                Spacer(Modifier.weight(1f))
                if (dutyNow.isEmpty()) Text(text("تبديل المناوبة", "Crew change"), fontSize = 13.sp, color = sub)
                dutyNow.forEach { (x, s2) -> val ph = s2.current!!.phase; RotationDutyChip(rotationPhaseColor(ph), rotationPhaseIcon(ph), x, namesFor(x)) }
            }
            val nextUp = onDuty.mapNotNull { (x, s2) -> s2.next?.let { x to it } }.minByOrNull { it.second.start }
            nextUp?.takeIf { ChronoUnit.MINUTES.between(now, it.second.start) in 0..60 }?.let { (x, blk) ->
                Spacer(Modifier.height(8.dp))
                RotationTransitionBanner(dutyNow.firstOrNull()?.first, x, namesFor(x), blk, now, dark, text)
            }
        }
    }
}

// ─────────────────────────── نافذة «جدول دوامي» ───────────────────────────
@Composable internal fun ShiftScheduleDialog(myUser: String, isAdmin: Boolean, codes: Map<String, String>, anchor: LocalDate, dark: Boolean, text: (String, String) -> String, records: List<MaintenanceEntry>, onOpenRecord: (MaintenanceEntry) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { AgendaStore.ensure(ctx); SchedHijri.load(ctx); Occasions.refreshIfStale(ctx) }
    val myCode = shiftCodeOfUser(codes, myUser)
    // المشرف بلا حرف يستعرض أي حرف؛ الموظف يرى جدوله فقط.
    var viewCode by remember { mutableStateOf(myCode.ifBlank { "A" }) }
    val code = if (isAdmin && myCode.isBlank()) viewCode else myCode
    val today = remember { rotationNow().toLocalDate() }
    val agenda by AgendaStore.items
    val apptDays = remember(agenda) { agenda.map { it.date }.toSet() }
    val workDays = remember(records) { records.map { logDateKey(it.raw) }.toSet() }
    var dayOpen by remember { mutableStateOf<LocalDate?>(null) }
    var fullOpen by remember { mutableStateOf(false) }
    val st = remember(code, anchor) { if (code.isBlank()) null else rotationStatus(code, anchor) }
    val headKind = schedCycleDay(code, anchor, today)?.let { schedKindOf(it) } ?: SchedKind.OFF
    val head = schedKindGradient(headKind, st?.phase == RotationPhase.LEAVE)
    val ink = schedInk(dark); val sub = schedSub(dark)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {DialogNoticeHost();
        Column(Modifier.fillMaxWidth(0.96f).heightIn(max = 760.dp).clip(RoundedCornerShape(26.dp)).background(MaterialTheme.colorScheme.background)) {
            Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(head))) {
                DiamondPatternBackground(dark = true, modifier = Modifier.matchParentSize().alpha(.35f))
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .22f)), contentAlignment = Alignment.Center) { Icon(RotationCalendarIcon, null, tint = Color.White, modifier = Modifier.size(24.dp)) }
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(text("جدول دوامي", "My schedule"), fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text(text("14 يوم عمل · 14 إجازة · بتوقيت مسقط", "14 on · 14 off · Muscat time"), fontSize = 12.sp, color = Color.White.copy(alpha = .9f))
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, text("إغلاق", "Close"), tint = Color.White) }
                }
            }
            Box(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                DiamondPatternBackground(dark = dark, modifier = Modifier.matchParentSize())
                                val dlgScrollState = rememberScrollState()
                val dlgScrollFocus = remember { FocusRequester() }
                val dlgScrollScope = rememberCoroutineScope()
                LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
                Column(Modifier.fillMaxWidth().focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState).padding(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (isAdmin && myCode.isBlank()) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text("استعراض:", "Preview:"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = sub)
                        RotationCodes.forEach { x ->
                            val on = x == viewCode
                            val col = schedCycleDay(x, anchor, today)?.let { schedKindColor(schedKindOf(it)) } ?: Navy
                            Box(Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(16.dp)).background(schedPaper(dark)).border(if (on) 2.5.dp else 1.dp, if (on) col else schedLine(dark), RoundedCornerShape(16.dp)).clickable { viewCode = x }, contentAlignment = Alignment.Center) {
                                SchedLetter(x, col, 32.dp, filled = on)
                            }
                        }
                    }
                    ScheduleHeroCard(code, anchor, codes, dark, text, isAdmin)
                    SchedSheet(dark) {
                        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(RotationCalendarIcon, null, tint = Color(0xFF1D4ED8), modifier = Modifier.size(22.dp))
                            Text(text("هذا الأسبوع", "This week"), Modifier.weight(1f).padding(horizontal = 8.dp), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                            TextButton(onClick = { fullOpen = true }) {
                                Icon(Icons.Default.OpenInFull, null, modifier = Modifier.size(15.dp))
                                Text(text(" التقويم الكامل", " Full calendar"), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        val ws = schedWeekStart(today)
                        val rows = remember(code, apptDays, workDays) { schedRows(ctx, ws, ws.plusDays(6), false, apptDays, workDays) { true } }
                        RibbonCalendar(rows, code, anchor, dark, dayOpen, rowHeight = 62.dp, onDay = { dayOpen = it })
                        Text(text("اضغط على أي يوم لعرض دوامه والمناوبين ومواعيدك وأعمال الصيانة فيه.", "Tap a day for its shift, crews, appointments and maintenance work."), Modifier.padding(top = 8.dp), fontSize = 11.sp, color = sub)
                    }
                    // المناسبة القادمة
                    val nextOcc = remember { Occasions.upcoming(ctx, today, 120).firstOrNull() }
                    nextOcc?.let { ev -> SchedSheet(dark) { SchedOccasionRow(ev, code, anchor, dark, today) { dayOpen = ev.date } } }
                }
            }
        }
    }
    dayOpen?.let { d -> ScheduleDayDialog(d, code, anchor, codes, records, dark, text, { e -> dayOpen = null; onOpenRecord(e) }) { dayOpen = null } }
    if (fullOpen) ScheduleCalendarScreen(code, anchor, codes, records, dark, text, onOpenRecord = { e -> fullOpen = false; onOpenRecord(e) }) { fullOpen = false }
}

@Composable internal fun SchedOccasionRow(ev: Occasion, code: String, anchor: LocalDate, dark: Boolean, today: LocalDate, onClick: () -> Unit) {
    val days = ChronoUnit.DAYS.between(today, ev.date).toInt()
    val shift = schedCycleDay(code, anchor, ev.date)?.let { schedKindLabel(schedKindOf(it)) }
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(ev.art()), null, Modifier.size(46.dp))
        Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
            Text(ev.title(), fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = schedInk(dark))
            Text(listOfNotNull(SchedFmt.dayShort(ev.date), shift?.let { tr("دوامك: ", "Your shift: ") + it }).joinToString(" · "), fontSize = 12.sp, color = schedSub(dark))
            if (ev.holiday || ev.omani) Row(Modifier.padding(top = 3.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (ev.holiday) Text(tr("إجازة رسمية", "Public holiday"), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF047857), modifier = Modifier.clip(CircleShape).background(Color(0xFF10B981).copy(alpha = .14f)).padding(horizontal = 8.dp, vertical = 2.dp))
                if (ev.omani) Text(tr("عُمانية", "Omani"), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C), modifier = Modifier.clip(CircleShape).background(Color(0xFFDC2626).copy(alpha = .12f)).padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }
        Text(SchedFmt.daysUntil(days), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6D28D9), modifier = Modifier.clip(CircleShape).background(Color(0xFFF5F3FF).copy(alpha = if (dark) .15f else 1f)).padding(horizontal = 10.dp, vertical = 4.dp))
    }
}

// ─────────────────────────── نافذة تفاصيل اليوم ───────────────────────────
@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun ScheduleDayDialog(date: LocalDate, code: String, anchor: LocalDate, codes: Map<String, String>, records: List<MaintenanceEntry>, dark: Boolean, text: (String, String) -> String, onOpenRecord: (MaintenanceEntry) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val cd = schedCycleDay(code, anchor, date)
    val kind = cd?.let { schedKindOf(it) } ?: SchedKind.OFF
    val leaveDay = kind == SchedKind.OFF
    val ink = schedInk(dark); val sub = schedSub(dark)
    val occasion = remember(date) { Occasions.on(ctx, date) }
    val dayRecords = remember(records, date) { records.filter { logDateKey(it.raw) == date.toString() }.sortedBy { it.raw.optString("timestamp") } }
    val namesFor: (String) -> String = { x -> codes.filterValues { it == x }.keys.joinToString("، ") }
    // نهار هذا اليوم (الأحد فيه اثنان: صاحب أسبوعه الأول حتى 2:00 ظ ثم القادم من الإجازة) وليله
    val dayCodes = RotationCodes.filter { x -> rotationDayIndex(x, anchor, date)?.let { it in 0..7 } == true }.sortedByDescending { x -> rotationDayIndex(x, anchor, date) ?: 0 }
    val nightCode = RotationCodes.firstOrNull { x -> rotationDayIndex(x, anchor, date)?.let { it in 7..13 } == true }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {DialogNoticeHost();
        Column(Modifier.fillMaxWidth(0.94f).heightIn(max = 720.dp).clip(RoundedCornerShape(26.dp)).background(MaterialTheme.colorScheme.background)) {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(schedKindGradient(kind, leaveDay)))) {
                DiamondPatternBackground(dark = true, modifier = Modifier.matchParentSize().alpha(.3f))
                Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .22f)), contentAlignment = Alignment.Center) { Icon(schedKindIcon(kind, leaveDay), null, tint = Color.White, modifier = Modifier.size(22.dp)) }
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text(SchedFmt.gregLong(date), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(SchedFmt.hijriLong(date), fontSize = 12.5.sp, color = Color.White.copy(alpha = .9f))
                        }
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, text("إغلاق", "Close"), tint = Color.White) }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (cd != null) {
                                Text(schedKindLabel(kind), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = .2f)).padding(horizontal = 12.dp, vertical = 4.dp))
                                Text(if (cd <= 13) text("يوم ${cd + 1} من 14 عمل", "Work day ${cd + 1}/14") else text("يوم ${cd - 13} من 14 إجازة", "Leave day ${cd - 13}/14"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = .14f)).padding(horizontal = 12.dp, vertical = 4.dp))
                            }
                        }
                        Image(painterResource(schedIllustration(kind, leaveDay || kind == SchedKind.DEPART)), null, Modifier.size(92.dp))
                    }
                }
            }
            Box(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                DiamondPatternBackground(dark = dark, modifier = Modifier.matchParentSize())
                                val dlgScrollState = rememberScrollState()
                val dlgScrollFocus = remember { FocusRequester() }
                val dlgScrollScope = rememberCoroutineScope()
                LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
                Column(Modifier.fillMaxWidth().focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (cd != null) SchedSheet(dark) {
                        SchedInfoRow(Icons.Default.Schedule, schedKindColor(kind), text("أوقات اليوم", "Timing"), rotationDayNote(cd), dark)
                        when (kind) {
                            SchedKind.ARRIVAL -> { SchedDivider(dark); SchedInfoRow(Icons.Default.FlightLand, SchedArrival, text("العودة من الإجازة", "Back from leave"), text("السكن 10:00 ص · الاستلام 2:00 ظ · الدوام حتى 8:00 م", "Camp 10:00 AM · take over 2:00 PM · on duty until 8:00 PM"), dark) }
                            SchedKind.SWITCH -> { SchedDivider(dark); SchedInfoRow(Icons.Default.SwapHoriz, SchedNight, text("تغيير الدوام إلى الليل", "Switching to nights"), text("نهار حتى 2:00 ظ · راحة · الليل يبدأ 8:00 م", "Day until 2:00 PM · rest · night starts 8:00 PM"), dark) }
                            SchedKind.DEPART -> { SchedDivider(dark); SchedInfoRow(Icons.Default.Luggage, Color(0xFF0D9488), text("أول يوم من الإجازة", "First day of leave"), text("آخر ليلة تنتهي 5:30 ص · العودة ${SchedFmt.dayShort(date.plusDays(14))}", "Last night ends 5:30 AM · back ${SchedFmt.dayShort(date.plusDays(14))}"), dark) }
                            else -> {}
                        }
                        SchedDivider(dark)
                        if (cd <= 13) SchedInfoRow(Icons.Default.HourglassBottom, Color(0xFF1D4ED8), SchedFmt.remaining(14 - cd), text("الإجازة تبدأ ${SchedFmt.dayShort(date.plusDays((14 - cd).toLong()))}", "Leave starts ${SchedFmt.dayShort(date.plusDays((14 - cd).toLong()))}"), dark)
                        else SchedInfoRow(Icons.Default.HourglassBottom, Color(0xFF1D4ED8), SchedFmt.remaining(28 - cd), text("العودة ${SchedFmt.dayShort(date.plusDays((28 - cd).toLong()))}", "Back ${SchedFmt.dayShort(date.plusDays((28 - cd).toLong()))}"), dark)
                    }
                    occasion?.let { ev -> SchedSheet(dark) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(ev.art()), null, Modifier.size(44.dp))
                            Column(Modifier.padding(horizontal = 11.dp)) {
                                Text(ev.title(), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6D28D9))
                                Text(if (ev.live) text("من المصدر الحي", "Live source") else text("مناسبة مدمجة", "Built-in occasion"), fontSize = 12.sp, color = sub)
                            }
                        }
                    } }
                    SchedSheet(dark) {
                        Text(text("المناوبون", "On duty"), Modifier.padding(bottom = 8.dp), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            dayCodes.forEach { RotationDutyChip(RotationDayColor, Icons.Default.WbSunny, it, namesFor(it)) }
                            nightCode?.let { RotationDutyChip(RotationNightColor, SvgIcons.Moon, it, namesFor(it)) }
                        }
                    }
                    SchedSheet(dark) { AgendaDaySection(date, dark, text) }
                    SchedSheet(dark) {
                        Text(text("أعمال الصيانة (${dayRecords.size})", "Maintenance work (${dayRecords.size})"), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                        if (dayRecords.isEmpty()) Text(text("لا توجد أعمال مسجلة في هذا اليوم.", "No work recorded on this day."), Modifier.padding(vertical = 8.dp), fontSize = 12.sp, color = sub)
                        dayRecords.forEachIndexed { i, e ->
                            if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(schedLine(dark)))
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
    }
}

// ─────────────────────────── التقويم الكامل ───────────────────────────
@Composable internal fun ScheduleCalendarScreen(code: String, anchor: LocalDate, codes: Map<String, String>, records: List<MaintenanceEntry>, dark: Boolean, text: (String, String) -> String, onOpenRecord: (MaintenanceEntry) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { AgendaStore.ensure(ctx); SchedHijri.load(ctx) }
    val agenda by AgendaStore.items
    val today = remember { rotationNow().toLocalDate() }
    var hijriMode by remember { mutableStateOf(false) }
    var gMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var hYear by remember { mutableIntStateOf(HijriCalendar.fromGregorian(today).year) }
    var hMonth by remember { mutableIntStateOf(HijriCalendar.fromGregorian(today).month) }
    var offset by remember { mutableIntStateOf(SchedHijri.offset) }
    var occRev by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<LocalDate?>(null) }
    var dayOpen by remember { mutableStateOf<LocalDate?>(null) }
    var search by remember { mutableStateOf(false) }
    var addOn by remember { mutableStateOf<LocalDate?>(null) }
    var shiftAlerts by remember { mutableStateOf(RotationReminders.shiftAlertsEnabled(ctx)) }
    LaunchedEffect(Unit) { Occasions.refreshIfStale(ctx) { occRev++ } }
    val ink = schedInk(dark); val sub = schedSub(dark)
    val first: LocalDate; val days: Int
    if (hijriMode) { first = HijriCalendar.toGregorian(hYear, hMonth, 1); days = HijriCalendar.monthLength(hYear, hMonth) }
    else { first = gMonth.atDay(1); days = gMonth.lengthOfMonth() }
    val last = first.plusDays((days - 1).toLong())
    fun step(delta: Int) {
        if (hijriMode) { var m = hMonth + delta; var y = hYear; if (m < 1) { m = 12; y-- }; if (m > 12) { m = 1; y++ }; hMonth = m; hYear = y }
        else gMonth = gMonth.plusMonths(delta.toLong())
    }
    fun goToday() { gMonth = YearMonth.from(today); HijriCalendar.fromGregorian(today).let { hYear = it.year; hMonth = it.month } }
    val apptDays = remember(agenda) { agenda.map { it.date }.toSet() }
    val workDays = remember(records) { records.map { logDateKey(it.raw) }.toSet() }
    val rows = remember(first, last, hijriMode, apptDays, workDays, offset, occRev) { schedRows(ctx, first, last, hijriMode, apptDays, workDays) { d -> !d.isBefore(first) && !d.isAfter(last) } }
    val big = if (hijriMode) "${HijriCalendar.monthName(hMonth)} $hYear" else SchedFmt.monthTitle(gMonth)
    val small = if (hijriMode) "${SchedFmt.short(first)} – ${SchedFmt.short(last)} ${last.year}" else {
        val h1 = HijriCalendar.fromGregorian(first); val h2 = HijriCalendar.fromGregorian(last)
        if (h1.month == h2.month) "${HijriCalendar.monthName(h1.month)} ${h1.year}" else "${HijriCalendar.monthName(h1.month)} – ${HijriCalendar.monthName(h2.month)} ${h2.year}"
    }
    val head = Brush.horizontalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF2563EB)))
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {DialogNoticeHost();
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Row(Modifier.fillMaxWidth().background(head).statusBarsPadding().padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, text("إغلاق", "Close"), tint = Color.White) }
                Column(Modifier.weight(1f)) {
                    Text(text("التقويم", "Calendar"), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    if (normalizeShiftCode(code).isNotBlank()) Text(text("الشفت $code", "Shift $code"), fontSize = 11.sp, color = Color.White.copy(alpha = .85f))
                }
                GuideInfoButton("agenda", Modifier.padding(horizontal = 4.dp), size = 28.dp)
                IconButton(onClick = { search = true }) { Icon(SvgIcons.Search, text("بحث", "Search"), tint = Color.White) }
                IconButton(onClick = { addOn = selected ?: today }) { Icon(Icons.Default.Add, text("إضافة موعد", "Add appointment"), tint = Color.White) }
            }
            Box(Modifier.fillMaxWidth().weight(1f)) {
                DiamondPatternBackground(dark = dark, modifier = Modifier.matchParentSize())
                                val dlgScrollState = rememberScrollState()
                val dlgScrollFocus = remember { FocusRequester() }
                val dlgScrollScope = rememberCoroutineScope()
                LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
                Column(Modifier.fillMaxSize().focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState).navigationBarsPadding().padding(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SchedSheet(dark) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { step(-1) }, modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f))) { Icon(Icons.Default.ChevronRight, text("الشهر السابق", "Previous month"), tint = ink) }
                            Column(Modifier.weight(1f).clickable { goToday() }, horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(big, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                                Text(small, Modifier.padding(top = 2.dp), fontSize = 12.5.sp, color = sub)
                            }
                            IconButton(onClick = { step(1) }, modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f))) { Icon(Icons.Default.ChevronLeft, text("الشهر التالي", "Next month"), tint = ink) }
                        }
                        // ميلادي / هجري
                        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f)).padding(4.dp)) {
                            listOf(false to text("ميلادي", "Gregorian"), true to text("هجري", "Hijri")).forEach { (h, label) ->
                                val on = hijriMode == h
                                Box(Modifier.weight(1f).height(38.dp).clip(CircleShape).background(if (on) head else SolidColor(Color.Transparent)).clickable {
                                    if (hijriMode != h) {
                                        // التبديل يبقى على نفس الفترة: اليوم إن كان ظاهرًا، وإلا منتصف الشهر المعروض
                                        // (أول الشهر الميلادي يقع غالبًا في الشهر الهجري السابق، والعكس).
                                        val ref = if (!today.isBefore(first) && !today.isAfter(last)) today else first.plusDays(14)
                                        if (h) HijriCalendar.fromGregorian(ref).let { hYear = it.year; hMonth = it.month } else gMonth = YearMonth.from(ref)
                                        hijriMode = h
                                    }
                                }, contentAlignment = Alignment.Center) { Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (on) Color.White else sub) }
                            }
                        }
                        RibbonCalendar(rows, code, anchor, dark, selected, onDay = { d -> selected = d; dayOpen = d }, onSwipe = { step(it) })
                        // دليل الألوان
                        val legend = listOf(
                            listOf(SchedArrival, SchedArrival) to text("وصول", "Arrival"), listOf(Color(0xFFFBBF24), Color(0xFFEA580C)) to text("نهار", "Day"),
                            listOf(Color(0xFFF59E0B), Color(0xFF4F46E5)) to text("تحويل", "Switch"), listOf(Color(0xFF818CF8), Color(0xFF3730A3)) to text("ليل", "Night"),
                            listOf(Color(0xFF4F46E5), Color(0xFF38BDF8)) to text("بداية الإجازة", "Leave starts"), listOf(Color(0xFF38BDF8), Color(0xFF0284C7)) to text("إجازة", "Leave"),
                            listOf(Color(0xFF0284C7), Color(0xFF0D9488)) to text("قرب العودة", "Return near"), listOf(SchedApptDot, SchedEventDot) to text("موعد · مناسبة", "Appt · occasion"))
                        legend.chunked(4).forEach { line ->
                            Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                line.forEach { (cols, label) ->
                                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(18.dp, 10.dp).clip(RoundedCornerShape(5.dp)).background(Brush.horizontalGradient(if (appEnglish) cols else cols.reversed())))
                                        Text(label, Modifier.padding(start = 5.dp), fontSize = 11.sp, color = sub, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF0F172A)))
                            Text(text("نقطة كحلية: أعمال صيانة مسجّلة", "Navy dot: maintenance recorded"), Modifier.padding(start = 5.dp), fontSize = 11.sp, color = sub)
                        }
                        // 1.0.177: تصحيح الهجري ظاهر دائمًا (ميلادي وهجري) — لموافقة رؤية الهلال في عُمان.
                        SchedDivider(dark)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(R.drawable.jad_crescent), null, Modifier.size(30.dp))
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(text("تصحيح التاريخ الهجري", "Hijri date correction"), fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                                Text(text("اليوم: ", "Today: ") + SchedFmt.hijri(today), fontSize = 12.sp, color = sub)
                            }
                            IconButton(onClick = { offset = (offset - 1).coerceAtLeast(-2); SchedHijri.set(ctx, offset) }, enabled = offset > -2, modifier = Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f))) { Icon(Icons.Default.Remove, text("نقص يوم", "One day less"), tint = ink) }
                            Text(if (offset > 0) "+$offset" else "$offset", Modifier.width(34.dp), textAlign = TextAlign.Center, fontSize = 16.sp, fontWeight = FontWeight.Black, color = if (offset == 0) sub else Color(0xFF6D28D9))
                            IconButton(onClick = { offset = (offset + 1).coerceAtMost(2); SchedHijri.set(ctx, offset) }, enabled = offset < 2, modifier = Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f))) { Icon(Icons.Default.Add, text("زيادة يوم", "One day more"), tint = ink) }
                        }
                    }
                    // إحصائيات الشهر
                    if (normalizeShiftCode(code).isNotBlank()) {
                        val st = remember(first, last, code, anchor) { schedRangeStats(first, last, code, anchor) }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(Triple(st.work, text("أيام عمل", "Work"), listOf(Color(0xFF1E3A8A), Color(0xFF2563EB))), Triple(st.day, text("نهار", "Day"), listOf(Color(0xFFEA580C), Color(0xFFFBBF24))),
                                Triple(st.night, text("ليل", "Night"), listOf(Color(0xFF3730A3), Color(0xFF818CF8))), Triple(st.off, text("إجازة", "Off"), listOf(Color(0xFF0369A1), Color(0xFF38BDF8)))).forEach { (v, l, g) ->
                                Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(g)).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$v", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White)
                                    Text(l, Modifier.padding(top = 3.dp), fontSize = 11.5.sp, color = Color.White.copy(alpha = .9f))
                                }
                            }
                        }
                    }
                    // المناسبات القادمة
                    var occAll by remember { mutableStateOf(false) }
                    val occFull = remember(occRev, offset) { Occasions.upcoming(ctx, today, 370) }
                    val occ = if (occAll) occFull else occFull.take(5)
                    if (occ.isNotEmpty()) SchedSheet(dark) {
                        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(R.drawable.jad_crescent), null, Modifier.size(26.dp))
                            Text(text("المناسبات القادمة", "Upcoming occasions"), Modifier.padding(horizontal = 8.dp), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6D28D9))
                        }
                        occ.forEachIndexed { i, ev ->
                            if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(schedLine(dark)))
                            SchedOccasionRow(ev, code, anchor, dark, today) { if (hijriMode) HijriCalendar.fromGregorian(ev.date).let { hYear = it.year; hMonth = it.month } else gMonth = YearMonth.from(ev.date); dayOpen = ev.date }
                        }
                        if (occFull.size > 5) TextButton(onClick = { occAll = !occAll }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (occAll) text("عرض أقل", "Show less") else text("كل مناسبات السنة (${occFull.size})", "All occasions this year (${occFull.size})"), fontWeight = FontWeight.Bold, color = Color(0xFF6D28D9))
                        }
                        Text(text("مواعيد الإجازات الرسمية قد تُنقل بقرار يُعلن كل سنة.", "Official holiday dates may be moved by a yearly announcement."), fontSize = 10.5.sp, color = sub)
                    }
                    // مواعيد وملاحظات الشهر
                    val monthItems = agenda.filter { runCatching { LocalDate.parse(it.date) }.getOrNull()?.let { d -> !d.isBefore(first) && !d.isAfter(last) } == true }.sortedWith(compareBy({ it.date }, { it.time.ifBlank { "99" } }))
                    SchedSheet(dark) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(text("مواعيد وملاحظات الشهر (${monthItems.size})", "This month's appointments & notes (${monthItems.size})"), Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF047857))
                            IconButton(onClick = { addOn = selected ?: today }, modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFECFDF5).copy(alpha = if (dark) .15f else 1f))) { Icon(Icons.Default.Add, text("إضافة موعد", "Add appointment"), tint = Color(0xFF047857), modifier = Modifier.size(20.dp)) }
                        }
                        if (monthItems.isEmpty()) Text(text("لا يوجد. اضغط + أو على أي يوم لإضافة موعد.", "None. Tap + or any day to add one."), Modifier.padding(top = 6.dp), fontSize = 12.sp, color = sub)
                        monthItems.forEachIndexed { i, a -> AgendaListRow(a, i + 1, dark, ink, sub) { dayOpen = LocalDate.parse(a.date) } }
                    }
                    // تنبيهات الدوام — نفس إعداد «الإشعارات» في الإعدادات
                    SchedSheet(dark) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, null, tint = Color(0xFFC2410C), modifier = Modifier.size(22.dp))
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(text("تنبيهات الدوام والإجازة", "Shift and leave alerts"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ink)
                                Text(scheduleAlertsSummary(ctx), fontSize = 11.sp, color = sub)
                                Text(text("التخصيص من الإعدادات ← الإشعارات ← الدوام / الإجازة / المناسبات", "Customise in Settings → Notifications → Shift / Leave / Occasions"), fontSize = 10.5.sp, color = sub)
                            }
                            Switch(shiftAlerts, { shiftAlerts = it; RotationReminders.setShiftAlerts(ctx, it) })
                        }
                    }
                    if (normalizeShiftCode(code).isNotBlank()) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { share(ctx, scheduleShareText(code, anchor, today), text("مشاركة الجدول", "Share schedule")) }, Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {
                            Icon(Icons.Default.Share, null, modifier = Modifier.size(17.dp)); Text(text(" مشاركة الجدول", " Share schedule"), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = { share(ctx, scheduleStatsText(big, first, last, code, anchor), text("إحصائيات الشهر", "Month stats")) }, Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {
                            Icon(Icons.Default.BarChart, null, modifier = Modifier.size(17.dp)); Text(text(" إحصائيات الشهر", " Month stats"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
    dayOpen?.let { d -> ScheduleDayDialog(d, code, anchor, codes, records, dark, text, { e -> dayOpen = null; onOpenRecord(e) }) { dayOpen = null } }
    addOn?.let { d -> AgendaEditorDialog(d, null, text) { addOn = null } }
    if (search) AgendaSearchDialog(records, dark, text, { d -> search = false; gMonth = YearMonth.from(d); HijriCalendar.fromGregorian(d).let { hYear = it.year; hMonth = it.month }; dayOpen = d }) { search = false }
}

/** ملخص قصير لتنبيهات الدوام المفعّلة (يظهر في التقويم وفي نافذة الإعدادات). */
internal fun scheduleAlertsSummary(ctx: Context): String {
    val en = appEnglish
    val parts = ArrayList<String>()
    if (AlertDisplayStore.enabled(ctx, FamilyWork)) {
        if (ScheduleAlertPrefs.startOn(ctx)) parts += if (en) "${ScheduleAlertPrefs.startMin(ctx)}m before start" else "قبل البداية ${ScheduleAlertPrefs.startMin(ctx)}د"
        if (ScheduleAlertPrefs.endOn(ctx)) parts += if (en) "${ScheduleAlertPrefs.endMin(ctx)}m before end" else "قبل النهاية ${ScheduleAlertPrefs.endMin(ctx)}د"
        if (ScheduleAlertPrefs.eveningOn(ctx)) parts += if (en) "tomorrow at 8 PM" else "حالة الغد 8 م"
    }
    if (AlertDisplayStore.enabled(ctx, FamilyLeave)) {
        if (ScheduleAlertPrefs.leaveStartOn(ctx)) parts += if (en) "leave start" else "بداية الإجازة"
        if (ScheduleAlertPrefs.leaveEndOn(ctx)) parts += if (en) "${ScheduleAlertPrefs.leaveEndDays(ctx)}d before return" else "قبل العودة بـ${ScheduleAlertPrefs.leaveEndDays(ctx)} يوم"
        if (ScheduleAlertPrefs.goWorkOn(ctx)) parts += if (en) "go to work ${ScheduleAlertPrefs.goWorkHours(ctx)}h before camp" else "الذهاب للعمل قبل ${ScheduleAlertPrefs.goWorkHours(ctx)} س"
    }
    if (AlertDisplayStore.enabled(ctx, FamilyOccasion)) parts += if (en) "occasions" else "المناسبات"
    return if (parts.isEmpty()) (if (en) "All off" else "كلها موقوفة") else parts.joinToString(" · ")
}

internal fun scheduleShareText(code: String, anchor: LocalDate, from: LocalDate): String {
    val en = appEnglish
    val sb = StringBuilder(if (en) "My schedule — shift $code\n" else "جدول دوامي — الشفت $code\n")
    var d = schedWeekStart(from)
    repeat(6) {
        val cd = schedCycleDay(code, anchor, d) ?: 0
        val phase = when (cd / 7) { 0 -> if (en) "Arrival + days" else "وصول + نهار"; 1 -> if (en) "Switch + nights" else "تحويل + ليل"; 2 -> if (en) "Leave (week 1)" else "إجازة (الأسبوع 1)"; else -> if (en) "Leave (week 2)" else "إجازة (الأسبوع 2)" }
        sb.append("• ${SchedFmt.short(d)} – ${SchedFmt.short(d.plusDays(6))}: $phase\n")
        d = d.plusDays(7)
    }
    sb.append(if (en) "Muscat time · Integrated system" else "بتوقيت مسقط · النظام المتكامل")
    return sb.toString()
}

internal fun scheduleStatsText(title: String, first: LocalDate, last: LocalDate, code: String, anchor: LocalDate): String {
    val en = appEnglish
    val st = schedRangeStats(first, last, code, anchor)
    return if (en) "$title — shift $code\nWork: ${st.work} (day ${st.day}, night ${st.night})\nOff: ${st.off}"
    else "$title — الشفت $code\nأيام العمل: ${st.work} (نهار ${st.day}، ليل ${st.night})\nالإجازة: ${st.off}"
}
