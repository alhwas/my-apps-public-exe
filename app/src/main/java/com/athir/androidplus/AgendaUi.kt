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

// ════════════════════════════════════════════════════════════════════
// 1.0.141: مواعيدي وملاحظاتي + تنبيهات الدوام — كلها محلية في الهاتف (لا ضغط على الـ Worker).
// • موعد/ملاحظة على أي تاريخ (عمل، دورة، ملاحظة) مع تذكير اختياري كتقويم الهاتف.
// • تنبيهات الدوام من حرف الموظف: قبل بداية الدوام 30د، قبل نهايته 15د، بداية الإجازة، وقبل انتهائها بيوم.
// • AlarmManager + إعادة الجدولة عند فتح التطبيق وبعد كل تنبيه وبعد إعادة تشغيل الهاتف.
// ════════════════════════════════════════════════════════════════════

internal data class AgendaItem(val id: String, val date: String, val time: String, val title: String, val note: String, val kind: String, val remind: Int, val location: String = "") {
    fun toJson(): JSONObject = JSONObject().put("id", id).put("date", date).put("time", time).put("title", title).put("note", note).put("kind", kind).put("remind", remind).put("location", location)
    fun at(): LocalDateTime? = runCatching { LocalDate.parse(date).atTime(if (time.isBlank()) java.time.LocalTime.of(8, 0) else java.time.LocalTime.parse(time)) }.getOrNull()
}

internal fun agendaFromJson(o: JSONObject): AgendaItem? = runCatching {
    AgendaItem(o.optString("id").ifBlank { java.util.UUID.randomUUID().toString() }, LocalDate.parse(o.optString("date")).toString(), o.optString("time"), o.optString("title"), o.optString("note"), o.optString("kind", "note"), o.optInt("remind", -1), o.optString("location"))
}.getOrNull()

internal val AgendaKinds = listOf("work", "course", "note")
internal fun agendaKindLabel(k: String, english: Boolean = appEnglish) = when (k) { "work" -> if (english) "Work appointment" else "موعد عمل"; "course" -> if (english) "Course" else "دورة / كورس"; else -> if (english) "Note" else "ملاحظة" }
/** 1.0.146: ألوان أنواع المواعيد من نظام الصيانة نفسه (Heading*) — بلا لوحة جديدة. */
internal fun agendaKindColor(k: String) = when (k) { "work" -> HeadingDetails; "course" -> HeadingEquipment; else -> SectionReports }
internal fun agendaKindIcon(k: String): ImageVector = when (k) { "work" -> Icons.Default.Build; "course" -> Icons.Default.Star; else -> Icons.Default.Notes }
internal val AgendaRemindOptions = listOf(-1, 0, 15, 60, 1440)
internal fun agendaRemindLabel(m: Int, english: Boolean = appEnglish) = when (m) { -1 -> if (english) "No reminder" else "بدون تذكير"; 0 -> if (english) "At time" else "عند الموعد"; 15 -> if (english) "15 min before" else "قبل 15 دقيقة"; 60 -> if (english) "1 hour before" else "قبل ساعة"; else -> if (english) "1 day before" else "قبل يوم" }

/** مخزن المواعيد (SharedPreferences) + حالة Compose مشتركة لكل الشاشات. */
internal object AgendaStore {
    private const val PREFS = "rotation_agenda"
    val items = mutableStateOf<List<AgendaItem>>(emptyList())
    private var loaded = false
    fun ensure(ctx: Context) {
        if (loaded) return
        loaded = true
        items.value = load(ctx)
    }
    fun load(ctx: Context): List<AgendaItem> = runCatching {
        val arr = JSONArray(ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("items", "[]") ?: "[]")
        (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.let(::agendaFromJson) }
    }.getOrDefault(emptyList())
    private fun save(ctx: Context, list: List<AgendaItem>) {
        items.value = list
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("items", JSONArray(list.map { it.toJson() }).toString()).apply()
        RotationReminders.scheduleAll(ctx)
    }
    fun upsert(ctx: Context, item: AgendaItem) { ensure(ctx); save(ctx, items.value.filterNot { it.id == item.id } + item) }
    fun delete(ctx: Context, id: String) { ensure(ctx); save(ctx, items.value.filterNot { it.id == id }) }
    fun onDate(date: LocalDate): List<AgendaItem> = items.value.filter { it.date == date.toString() }.sortedBy { it.time.ifBlank { "99" } }
}

/** جدولة التنبيهات المحلية (المواعيد + الدوام). */
/** 1.0.146: عائلات التنبيهات المحلية — لكل عائلة قناة وأيقونة ولون وصوت مميز. */
internal const val FamilyAppointment = "appointment"
internal const val FamilyWork = "work"
internal const val FamilyLeave = "leave"
// 1.0.147: إشعارات التطبيق كله — نفس المخزن ونفس الإعدادات ونفس قائمة الجرس.
internal const val FamilyMaintenance = "maintenance"
internal const val FamilyInventory = "inventory"
internal const val FamilyHandover = "handover"
internal const val FamilyParts = "parts"
internal const val FamilyUpdates = "updates"
// 1.0.174: ملخص الأسبوع — للإدارة والمراقبين فقط (يرسله الخادم كل أحد صباحًا).
internal const val FamilySummary = "summary"
/** ترتيب العرض في الإعدادات وقائمة الجرس. */
internal val AllAlertFamilies = listOf(FamilyMaintenance, FamilyInventory, FamilyHandover, FamilyWork, FamilyLeave, FamilyAppointment, FamilyParts, FamilyUpdates, FamilySummary)
/** 1.0.172: الأنواع المعروضة للحساب الحالي — المراقب لا يستلم تسليمات فلا يظهر له نوعها. */
internal fun visibleAlertFamilies() = AllAlertFamilies.filter { f -> !(f == FamilyHandover && Access.rules.viewer) && !(f == FamilySummary && !Access.rules.viewer && !Access.rules.admin) }
/** العائلات التي تُجدول محليًا في الهاتف (الباقي يصل من السيرفر). */
internal val LocalScheduledFamilies = setOf(FamilyWork, FamilyLeave, FamilyAppointment, FamilyParts)

internal fun localAlertFamilyLabel(family: String, english: Boolean = appEnglish): String = when (family) {
    FamilyMaintenance -> if (english) "Maintenance" else "الصيانة"
    FamilyInventory -> if (english) "Inventory" else "المخزون"
    FamilyHandover -> if (english) "Shift handover" else "التسليم والاستلام"
    FamilyAppointment -> if (english) "My appointments" else "مواعيدي"
    FamilyLeave -> if (english) "Leave" else "الإجازة"
    FamilyParts -> if (english) "Part lifespan" else "عمر الأجزاء"
    FamilyUpdates -> if (english) "App updates" else "تحديثات التطبيق"
    FamilySummary -> if (english) "Weekly summary" else "ملخص الأسبوع"
    else -> if (english) "Shift" else "الدوام"
}
internal fun localAlertFamilyHint(family: String, english: Boolean = appEnglish): String = when (family) {
    FamilyMaintenance -> if (english) "New work orders, status changes, completion" else "أوامر العمل الجديدة، تغيّر الحالة، الاكتمال"
    FamilyInventory -> if (english) "Low stock, quantity changes, new items" else "نقص الكمية، تغيّر الكميات، الأصناف الجديدة"
    FamilyHandover -> if (english) "Incoming handover, reminder, expiry" else "تسليم وارد، تذكير، انتهاء"
    FamilyAppointment -> if (english) "Appointments, courses and notes" else "المواعيد والدورات والملاحظات"
    FamilyLeave -> if (english) "Leave start, and the evening before it ends" else "بداية الإجازة، ومساء اليوم السابق لانتهائها"
    FamilyParts -> if (english) "A week before end of life, and at end of life" else "قبل انتهاء العمر بأسبوع، وعند الانتهاء"
    FamilyUpdates -> if (english) "A new version is available" else "توفر إصدار جديد"
    FamilySummary -> if (english) "Every Sunday morning: maintenance, orders, shortages, part life" else "كل أحد صباحًا: الصيانة، أوامر العمل، النواقص، عمر القطع"
    else -> if (english) "30 min before start, 15 min before end" else "قبل البداية بـ 30 دقيقة، وقبل النهاية بـ 15 دقيقة"
}
internal fun localAlertIconVector(family: String): ImageVector = when (family) {
    FamilyMaintenance -> SvgIcons.Wrench
    FamilyInventory -> SvgIcons.Inventory
    FamilyHandover -> SvgIcons.Handover
    FamilyAppointment -> SvgIcons.Calendar
    FamilyLeave -> SvgIcons.Sun
    FamilyParts -> SvgIcons.Gear
    FamilyUpdates -> SvgIcons.Refresh
    FamilySummary -> SvgIcons.Chart
    else -> SvgIcons.Clock
}
internal fun localAlertColor(family: String): Color = when (family) {
    FamilyMaintenance -> Color(0xFF0F766E)
    FamilyInventory -> Color(0xFF2563EB)
    FamilyHandover -> Color(0xFF7C3AED)
    FamilyAppointment -> Color(0xFF4F46E5)
    FamilyLeave -> Color(0xFF0E9F6E)
    FamilyParts -> Color(0xFFEA580C)
    FamilyUpdates -> Color(0xFF0891B2)
    FamilySummary -> Color(0xFF65A30D)
    else -> Color(0xFFD97706)
}
internal fun localAlertMapsUrl(location: String): String? {
    val q = location.trim(); if (q.isBlank()) return null
    return "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(q)
}


/** 1.0.146: طريقة عرض التنبيهات لكل نوع — تُحفظ محليًا وتُطبَّق عند النشر فقط (لا تغيّر الجدولة). */
internal const val AlertModeBannerSound = "banner"
internal const val AlertModeSoundOnly = "sound"
internal const val AlertModeInApp = "inapp"
internal fun alertDisplayModeHint(mode: String, english: Boolean = appEnglish): String = when (mode) {
    AlertModeSoundOnly -> if (english) "Sound plays, no heads-up banner" else "يُسمَع الصوت دون شريط عائم"
    AlertModeInApp -> if (english) "No system notification; badge + alerts list only" else "لا إشعار نظام؛ العدّاد وقائمة التنبيهات فقط"
    else -> if (english) "Heads-up banner with sound" else "شريط عائم مع الصوت"
}
internal object AlertDisplayStore {
    private const val PREFS = "local_alert_display"
    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    fun enabled(ctx: Context, family: String): Boolean = prefs(ctx).getBoolean("enabled_$family", true)
    fun mode(ctx: Context, family: String): String = prefs(ctx).getString("mode_$family", AlertModeBannerSound)?.takeIf { it in setOf(AlertModeBannerSound, AlertModeSoundOnly, AlertModeInApp) } ?: AlertModeBannerSound
    /** 1.0.147: المصدر الوحيد للتشغيل/الإيقاف — العائلات المحلية يُعاد جدولتها فورًا. */
    fun setEnabled(ctx: Context, family: String, on: Boolean) { prefs(ctx).edit().putBoolean("enabled_$family", on).apply(); if (family in LocalScheduledFamilies) RotationReminders.scheduleAll(ctx) }
    fun setMode(ctx: Context, family: String, mode: String) { prefs(ctx).edit().putString("mode_$family", mode).apply() }
}

/** 1.0.146: تنبيه محلي مخزَّن لعدّاد غير المقروء وقائمة التنبيهات داخل التطبيق. */
internal data class StoredAlert(val id: String, val family: String, val eventId: String, val title: String, val body: String, val location: String, val eventAtMillis: Long, val firedAtMillis: Long, val read: Boolean) {
    fun toPayload() = LocalAlertPayload(family, eventId, title, body, location, eventAtMillis)
    fun toJson(): JSONObject = JSONObject().put("id", id).put("family", family).put("eventId", eventId).put("title", title).put("body", body).put("location", location).put("eventAt", eventAtMillis).put("firedAt", firedAtMillis).put("read", read)
}
internal fun storedAlertFromJson(o: JSONObject): StoredAlert? = runCatching {
    StoredAlert(o.optString("id"), o.optString("family", FamilyWork), o.optString("eventId"), o.optString("title"), o.optString("body"), o.optString("location"), o.optLong("eventAt"), o.optLong("firedAt"), o.optBoolean("read"))
}.getOrNull()
internal fun localAlertUnreadCount(alerts: List<StoredAlert>): Int = alerts.count { !it.read }
internal fun localAlertBadgeText(count: Int): String? = if (count <= 0) null else if (count > 99) "99+" else count.toString()
internal val localAlertsTick = mutableIntStateOf(0)
internal object LocalAlertStore {
    private const val PREFS = "local_alerts_store"
    private const val MAX = 50
    fun load(ctx: Context): List<StoredAlert> = runCatching {
        val arr = JSONArray(ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("alerts", "[]") ?: "[]")
        (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.let(::storedAlertFromJson) }.sortedByDescending { it.firedAtMillis }
    }.getOrDefault(emptyList())
    private fun save(ctx: Context, list: List<StoredAlert>) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("alerts", JSONArray(list.map { it.toJson() }).toString()).apply()
        // 1.0.158: قد يُستدعى من خيط Firebase — تحديث حالة الواجهة يتم على الخيط الرئيسي دائمًا.
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) localAlertsTick.intValue++
        else android.os.Handler(android.os.Looper.getMainLooper()).post { localAlertsTick.intValue++ }
    }
    fun record(ctx: Context, payload: LocalAlertPayload) {
        val now = System.currentTimeMillis()
        val item = StoredAlert(payload.eventId + "|" + payload.title + "|" + payload.eventAtMillis + "|" + now, payload.family, payload.eventId, payload.title, payload.body, payload.location, payload.eventAtMillis, now, false)
        save(ctx, (listOf(item) + load(ctx)).take(MAX))
    }
    fun unreadCount(ctx: Context): Int = localAlertUnreadCount(load(ctx))
    fun markRead(ctx: Context, id: String) { save(ctx, load(ctx).map { if (it.id == id) it.copy(read = true) else it }) }
    fun markAllRead(ctx: Context) { save(ctx, load(ctx).map { it.copy(read = true) }) }
    fun hasUnread(ctx: Context, family: String): Boolean = load(ctx).any { !it.read && it.family == family }
    fun markFamilyRead(ctx: Context, family: String) { val l = load(ctx); if (l.any { !it.read && it.family == family }) save(ctx, l.map { if (it.family == family) it.copy(read = true) else it }) }
}

internal object RotationReminders {
    private const val PREFS = "rotation_reminders"
    const val CHANNEL = "rotation_reminders_v1"
    const val CHANNEL_APPOINTMENT = "reminders_appointment_v2"
    const val CHANNEL_WORK = "reminders_work_v2"
    const val CHANNEL_LEAVE = "reminders_leave_v2"
    const val ACTION = "com.athir.androidplus.ROTATION_REMINDER"

    fun channelFor(family: String): String = when (family) {
        FamilyAppointment -> CHANNEL_APPOINTMENT
        FamilyLeave -> CHANNEL_LEAVE
        else -> CHANNEL_WORK
    }
    /** صوت فقط بلا شريط عائم: قناة منفصلة بأهمية DEFAULT (الأهمية العالية في v2 للشريط العائم). */
    fun channelForMode(family: String, mode: String): String = if (mode == AlertModeSoundOnly) channelFor(family) + "_sound" else channelFor(family)
    fun iconFor(family: String): Int = when (family) {
        FamilyAppointment -> R.drawable.ic_notif_appointment
        FamilyLeave -> R.drawable.ic_notif_leave
        else -> R.drawable.ic_notif_work
    }
    /** 1.0.147: لون الإشعار من نفس لون العائلة في الواجهة. */
    fun colorFor(family: String): Int = with(localAlertColor(family)) { android.graphics.Color.argb((alpha * 255).toInt(), (red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt()) }
    fun ensureChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        try {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            val sound = Uri.parse("android.resource://" + ctx.packageName + "/" + R.raw.notif_shine)
            val attrs = AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
            fun make(id: String, name: String, desc: String, importance: Int = NotificationManager.IMPORTANCE_HIGH) = NotificationChannel(id, name, importance).apply {
                description = desc; enableVibration(true); setSound(sound, attrs); lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }
            nm.createNotificationChannel(make(CHANNEL_APPOINTMENT, tr("تذكيرات المواعيد", "Appointment reminders"), tr("تنبيهات مواعيدك وملاحظاتك", "Your appointments and notes")))
            nm.createNotificationChannel(make(CHANNEL_WORK, tr("تنبيهات العمل والدوام", "Work and shift alerts"), tr("بداية ونهاية الدوام والأجزاء القريبة", "Shift start/end and parts due soon")))
            nm.createNotificationChannel(make(CHANNEL_LEAVE, tr("تنبيهات الإجازة", "Leave alerts"), tr("بداية الإجازة ونهايتها", "Leave start and end")))
            nm.createNotificationChannel(make(CHANNEL_APPOINTMENT + "_sound", tr("مواعيد — صوت فقط", "Appointments — sound only"), tr("صوت بلا شريط عائم", "Sound without banner"), NotificationManager.IMPORTANCE_DEFAULT))
            nm.createNotificationChannel(make(CHANNEL_WORK + "_sound", tr("العمل — صوت فقط", "Work — sound only"), tr("صوت بلا شريط عائم", "Sound without banner"), NotificationManager.IMPORTANCE_DEFAULT))
            nm.createNotificationChannel(make(CHANNEL_LEAVE + "_sound", tr("الإجازة — صوت فقط", "Leave — sound only"), tr("صوت بلا شريط عائم", "Sound without banner"), NotificationManager.IMPORTANCE_DEFAULT))
        } catch (_: Exception) {}
    }

    fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    // 1.0.147: مفتاح «تنبيهات الدوام» في التقويم يقرأ ويكتب نفس إعداد الإشعارات (الدوام + الإجازة) — لا مصدر ثانٍ.
    fun shiftAlertsEnabled(ctx: Context) = AlertDisplayStore.enabled(ctx, FamilyWork) || AlertDisplayStore.enabled(ctx, FamilyLeave)
    fun setShiftAlerts(ctx: Context, on: Boolean) { AlertDisplayStore.setEnabled(ctx, FamilyWork, on); AlertDisplayStore.setEnabled(ctx, FamilyLeave, on) }

    /** يُستدعى من التطبيق عند معرفة حرف المستخدم أو تغيّر تاريخ البداية. */
    fun updateContext(ctx: Context, code: String, anchor: LocalDate) {
        val p = prefs(ctx)
        val c = normalizeShiftCode(code)
        if (p.getString("code", "") != c || p.getString("anchor", "") != anchor.toString()) p.edit().putString("code", c).putString("anchor", anchor.toString()).apply()
        scheduleAll(ctx)
    }

    private data class Planned(val at: LocalDateTime, val key: String, val title: String, val body: String, val family: String = FamilyWork, val eventId: String = "", val location: String = "", val eventAtMillis: Long = 0L)

    private fun plan(ctx: Context, now: LocalDateTime): List<Planned> {
        val out = ArrayList<Planned>()
        val en = appEnglish
        // المواعيد
        AgendaStore.load(ctx).forEach { a ->
            if (a.remind < 0) return@forEach
            val t = a.at() ?: return@forEach
            val fire = t.minusMinutes(a.remind.toLong())
            if (fire.isAfter(now)) out += Planned(fire, "agenda:${a.id}", "📅 " + a.title.ifBlank { agendaKindLabel(a.kind, en) },
                listOfNotNull(agendaKindLabel(a.kind, en), rotationWhen(t, en).takeIf { a.time.isNotBlank() } ?: a.date, a.location.takeIf { it.isNotBlank() }, a.note.takeIf { it.isNotBlank() }).joinToString(" · "),
                FamilyAppointment, a.id, a.location, t.atZone(RotationZone).toInstant().toEpochMilli())
        }
        // الدوام
        val p = prefs(ctx)
        val code = normalizeShiftCode(p.getString("code", ""))
        val anchor = runCatching { LocalDate.parse(p.getString("anchor", "")) }.getOrNull()
        if (code.isNotBlank() && anchor != null) {
            val horizon = now.plusDays(8)
            rotationBlocksAround(code, anchor, now).filter { it.end.isAfter(now) && it.start.isBefore(horizon) }.forEach { b ->
                val label = rotationPhaseLabel(b.phase, en)
                val s = b.start.minusMinutes(30)
                if (s.isAfter(now)) out += Planned(s, "start:${b.start}", if (en) "Your shift starts in 30 min" else "دوامك يبدأ بعد 30 دقيقة", "$label · ${rotationWhen(b.start, en)}", FamilyWork, "shift:${b.start}", "", b.start.atZone(RotationZone).toInstant().toEpochMilli())
                val e = b.end.minusMinutes(15)
                if (e.isAfter(now)) out += Planned(e, "end:${b.end}", if (en) "Shift ends in 15 min — prepare the handover" else "قرب نهاية دوامك — جهّز التسليم", "$label · ${rotationTime(b.end, en)}", FamilyWork, "shift:${b.end}", "", b.end.atZone(RotationZone).toInstant().toEpochMilli())
            }
            rotationStatus(code, anchor, now)?.let { st ->
                if (st.leaveAt.isAfter(now)) out += Planned(st.leaveAt, "leave:${st.leaveAt}", if (en) "Your leave has started" else "بدأت إجازتك 🌴", if (en) "Back ${rotationWhen(st.nextArrival, en)}" else "العودة ${rotationWhen(st.nextArrival, en)}", FamilyLeave, "leave:${st.leaveAt}", "", st.leaveAt.atZone(RotationZone).toInstant().toEpochMilli())
                val back = st.nextArrival.toLocalDate().minusDays(1).atTime(18, 0)
                if (back.isAfter(now)) out += Planned(back, "back:${st.nextArrival}", if (en) "Your leave ends tomorrow" else "إجازتك تنتهي غدًا", if (en) "Camp 10:00 · on duty 2:00 PM" else "السكن 10:00 · الاستلام 2:00 ظ", FamilyLeave, "leave:${st.nextArrival}", "", st.nextArrival.atZone(RotationZone).toInstant().toEpochMilli())
            }
        }
        // 1.0.143: أجزاء المضخات — قبل انتهاء العمر بأسبوع وعند الانتهاء.
        run {
            val nowMs = now.atZone(RotationZone).toInstant().toEpochMilli()
            PartLifeStore.load(ctx).forEach { d ->
                val name = "${d.partLabel} · ${d.posLabel}"
                val week = d.dueAt - PartLifeWarnHours * 3_600_000L
                if (week > nowMs && week > d.installedAt) out += Planned(java.time.Instant.ofEpochMilli(week).atZone(RotationZone).toLocalDateTime(), "partw:${d.key}:${d.dueAt}",
                    if (en) "Part nearing end of life" else "🔧 جزء قارب نهاية عمره", if (en) "$name · ${d.pumpLabel} · 7 days left" else "$name · ${d.pumpLabel} · متبقي أسبوع", FamilyParts, "part:${d.key}", "", d.dueAt)
                if (d.dueAt > nowMs) out += Planned(java.time.Instant.ofEpochMilli(d.dueAt).atZone(RotationZone).toLocalDateTime(), "partd:${d.key}:${d.dueAt}",
                    if (en) "Part reached its lifespan" else "⚠️ انتهى العمر الافتراضي لجزء", if (en) "$name · ${d.pumpLabel} · replace it" else "$name · ${d.pumpLabel} · يُنصح بالاستبدال", FamilyParts, "part:${d.key}", "", d.dueAt)
            }
        }
        // 1.0.147: الإيقاف من الإعدادات يمنع الجدولة نفسها (مصدر واحد: AlertDisplayStore).
        return out.filter { AlertDisplayStore.enabled(ctx, it.family) }.sortedBy { it.at }.take(60)
    }

    private fun pending(ctx: Context, req: Int, title: String?, body: String?, flags: Int, family: String = FamilyWork, eventId: String = "", location: String = "", eventAtMillis: Long = 0L): PendingIntent? {
        val i = Intent(ctx, RotationReminderReceiver::class.java).setAction(ACTION).putExtra("req", req)
            .putExtra("family", family).putExtra("eventId", eventId).putExtra("location", location).putExtra("eventAt", eventAtMillis)
        if (title != null) i.putExtra("title", title).putExtra("body", body)
        return PendingIntent.getBroadcast(ctx, req, i, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    /** 1.0.146: قنوات مميزة لكل عائلة بصوت notif_shine وأيقونة ولون مختلفين. */
    fun post(ctx: Context, title: String, body: String, id: Int, family: String = FamilyWork, eventId: String = "", location: String = "", eventAtMillis: Long = 0L, expandedBody: String? = null) {
        // 1.0.146: إيقاف النوع = لا تنبيه إطلاقًا (لا إشعار نظام ولا تسجيل في القائمة). الجدولة نفسها لم تتغير.
        if (!AlertDisplayStore.enabled(ctx, family)) return
        val displayMode = AlertDisplayStore.mode(ctx, family)
        // يُسجَّل في قائمة التنبيهات وعدّادها في كل الأوضاع غير الموقوفة، حتى قبل فحص إذن الإشعارات.
        LocalAlertStore.record(ctx, LocalAlertPayload(family, eventId, title, body, location, eventAtMillis))
        if (displayMode == AlertModeInApp) return
        if (Build.VERSION.SDK_INT >= 33 && ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        try {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            ensureChannels(ctx)
            val channel = channelForMode(family, displayMode)
            val launch = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)?.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("type", "local.alert"); putExtra("alertFamily", family); putExtra("alertEventId", eventId)
                putExtra("alertTitle", title); putExtra("alertBody", body); putExtra("alertLocation", location); putExtra("alertEventAt", eventAtMillis)
            }
            val pi = launch?.let { PendingIntent.getActivity(ctx, id, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT) }
            val full = expandedBody?.takeIf { it.isNotBlank() } ?: body
            val b = android.app.Notification.Builder(ctx, channel).setSmallIcon(iconFor(family)).setContentTitle(title).setContentText(body)
                .setStyle(android.app.Notification.BigTextStyle().setBigContentTitle(title).bigText(full)).setAutoCancel(true).setCategory(android.app.Notification.CATEGORY_REMINDER)
                .setColor(colorFor(family)).setVisibility(Notification.VISIBILITY_PRIVATE)
            if (pi != null) { b.setContentIntent(pi); b.addAction(android.R.drawable.ic_menu_view, tr("عرض التفاصيل", "View details"), pi) }
            nm.notify(id, b.build())
        } catch (_: Exception) {}
    }

    fun scheduleAll(ctx: Context) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val p = prefs(ctx)
            // إلغاء ما جُدول سابقًا
            p.getString("ids", "").orEmpty().split(',').mapNotNull { it.toIntOrNull() }.forEach { req ->
                pending(ctx, req, null, null, PendingIntent.FLAG_NO_CREATE)?.let { am.cancel(it); it.cancel() }
            }
            val now = rotationNow()
            val ids = ArrayList<Int>()
            plan(ctx, now).forEach { pl ->
                val req = 7000 + (pl.key.hashCode() and 0x0FFFFFFF) % 900000
                val pi = pending(ctx, req, pl.title, pl.body, PendingIntent.FLAG_UPDATE_CURRENT, pl.family, pl.eventId, pl.location, pl.eventAtMillis) ?: return@forEach
                val millis = pl.at.atZone(RotationZone).toInstant().toEpochMilli()
                val exact = if (Build.VERSION.SDK_INT >= 31) am.canScheduleExactAlarms() else true
                if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi) else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
                ids += req
            }
            p.edit().putString("ids", ids.joinToString(",")).apply()
        } catch (_: Exception) {}
    }
}

/** يعرض التنبيه ثم يعيد جدولة القادم؛ ويعيد الجدولة بعد إعادة تشغيل الهاتف. */
class RotationReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == RotationReminders.ACTION) {
            val title = intent.getStringExtra("title").orEmpty()
            if (title.isNotBlank()) RotationReminders.post(context, title, intent.getStringExtra("body").orEmpty(), intent.getIntExtra("req", 0),
                intent.getStringExtra("family")?.takeIf { it.isNotBlank() } ?: FamilyWork,
                intent.getStringExtra("eventId").orEmpty(), intent.getStringExtra("location").orEmpty(), intent.getLongExtra("eventAt", 0L))
        }
        RotationReminders.scheduleAll(context)
    }
}

/** 1.0.146: حمولة تنبيه محلي عند لمسه — تعمل من إقلاع بارد (التطبيق مغلق) عبر إضافات الـ Intent. */
internal data class LocalAlertPayload(val family: String, val eventId: String, val title: String, val body: String, val location: String, val eventAtMillis: Long)
internal val localAlertTick = mutableIntStateOf(0)
internal val pendingLocalAlert = mutableStateOf<LocalAlertPayload?>(null)
internal fun localAlertFromIntent(intent: Intent?): LocalAlertPayload? {
    if (intent?.getStringExtra("type") != "local.alert") return null
    val family = intent.getStringExtra("alertFamily")?.takeIf { it.isNotBlank() } ?: FamilyWork
    return LocalAlertPayload(family, intent.getStringExtra("alertEventId").orEmpty(), intent.getStringExtra("alertTitle").orEmpty(),
        intent.getStringExtra("alertBody").orEmpty(), intent.getStringExtra("alertLocation").orEmpty(), intent.getLongExtra("alertEventAt", 0L))
}
internal fun requestLocalAlert(intent: Intent?) {
    localAlertFromIntent(intent)?.let { pendingLocalAlert.value = it; localAlertTick.intValue++ }
}

/** 1.0.146: نافذة احترافية لمعرفة الحدث — تُفتح عند لمس الإشعار قبل الانتقال للتفاصيل الكاملة. */
@Composable internal fun ProfessionalEventDialog(
    alert: LocalAlertPayload, english: Boolean, text: (String, String) -> String,
    onDismiss: () -> Unit, onOpenDetails: () -> Unit, onOpenLocation: () -> Unit
) {
    val accent = localAlertColor(alert.family)
    val ctx = LocalContext.current
    val mapsUrl = localAlertMapsUrl(alert.location)
    val countdown = remember(alert.eventAtMillis) {
        if (alert.eventAtMillis <= 0L) "" else {
            val ev = java.time.Instant.ofEpochMilli(alert.eventAtMillis).atZone(RotationZone).toLocalDateTime()
            val now = rotationNow()
            if (ev.isAfter(now)) text("بعد " + rotationCountdown(now, ev, english), "in " + rotationCountdown(now, ev, true))
            else text("حان الآن", "Happening now")
        }
    }
    val dlgScrollState = rememberScrollState()
    val dlgScrollFocus = remember { FocusRequester() }
    val dlgScrollScope = rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(Modifier.size(60.dp).clip(CircleShape).background(accent.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                Icon(localAlertIconVector(alert.family), contentDescription = null, tint = accent, modifier = Modifier.size(32.dp))
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(localAlertFamilyLabel(alert.family, english), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = accent)
                Text(alert.title.ifBlank { localAlertFamilyLabel(alert.family, english) }, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
            }
        },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                if (alert.body.isNotBlank()) NotificationDetailLine(localAlertIconVector(alert.family), alert.body, accent)
                if (countdown.isNotBlank()) NotificationDetailLine(Icons.Default.Schedule, countdown, accent)
                if (alert.location.isNotBlank()) NotificationDetailLine(Icons.Default.Place, alert.location, accent)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (mapsUrl != null) TextButton(onClick = onOpenLocation) { Icon(Icons.Default.Place, null, modifier = Modifier.size(16.dp)); Text(text("فتح الموقع", "Open location"), color = accent) }
                TextButton(onClick = onOpenDetails) { Text(text("عرض التفاصيل الكاملة", "View full details"), color = accent) }
                TextButton(onClick = onDismiss) { Text(text("إغلاق", "Close")) }
            }
        }
    )
}


/** 1.0.146: قائمة التنبيهات داخل التطبيق — الأحدث أولًا؛ فتحها يعلّم المعروض مقروءًا فيصفّي العدّاد. */
@Composable internal fun AlertsListDialog(
    alerts: List<StoredAlert>, english: Boolean, text: (String, String) -> String,
    onDismiss: () -> Unit, onSelect: (StoredAlert) -> Unit, onOpened: () -> Unit
) {
    val dlgScrollState = rememberScrollState()
    val dlgScrollFocus = remember { FocusRequester() }
    val dlgScrollScope = rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
    LaunchedEffect(Unit) { onOpened() }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(SvgIcons.Bell, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(34.dp)) },
        title = { Text(text("تنبيهاتي", "My alerts"), fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            if (alerts.isEmpty()) {
                Text(text("لا تنبيهات جديدة.", "No new alerts."), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // 1.0.146: تجميع ملموم حسب النوع (المواعيد / العمل / الإجازة) داخل النافذة المنبثقة نفسها.
                    visibleAlertFamilies().forEach { fam ->
                    val group = alerts.filter { it.family == fam }
                    if (group.isNotEmpty()) {
                    val gAccent = localAlertColor(fam)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(localAlertIconVector(fam), contentDescription = null, tint = gAccent, modifier = Modifier.size(16.dp))
                        Text(localAlertFamilyLabel(fam, english), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = gAccent)
                        Text(group.size.toString(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    group.forEach { item ->
                        val accent = localAlertColor(item.family)
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = .08f)).clickable { onSelect(item) }.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Box(Modifier.size(36.dp).clip(CircleShape).background(accent.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                                Icon(localAlertIconVector(item.family), contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                            Column(Modifier.weight(1f)) {
                                Text(item.title.ifBlank { localAlertFamilyLabel(item.family, english) }, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.body, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(localAlertFamilyLabel(item.family, english), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = accent)
                            }
                            if (!item.read) Box(Modifier.size(9.dp).clip(CircleShape).background(accent))
                        }
                    }
                    }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(text("إغلاق", "Close")) } }
    )
}

// ───────────────────────── واجهة: محرر الموعد/الملاحظة ─────────────────────────
@Composable internal fun AgendaEditorDialog(date: LocalDate, existing: AgendaItem?, text: (String, String) -> String, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var kind by remember { mutableStateOf(existing?.kind ?: "work") }
    var time by remember { mutableStateOf(existing?.time.orEmpty()) }
    var location by remember { mutableStateOf(existing?.location.orEmpty()) }
    var remind by remember { mutableStateOf(existing?.remind ?: 60) }
    var day by remember { mutableStateOf(existing?.date?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: date) }
    var hint by remember { mutableStateOf("") }
    val locale = rotLocale(appEnglish)
    // 1.0.146: هيكل النافذة مثل نافذة الصيانة — أيقونة ولون نوع الموعد المختار + خيار الإغلاق.
    val kindAccent = agendaKindColor(kind)
    val dlgScrollState = rememberScrollState()
    val dlgScrollFocus = remember { FocusRequester() }
    val dlgScrollScope = rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
    AlertDialog(onDismissRequest = onDismiss, shape = RoundedCornerShape(22.dp), containerColor = dialogSurface(), tonalElevation = 6.dp,
        title = {Row(Modifier.fillMaxWidth().padding(top=3.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(kindAccent.copy(alpha=.10f)),contentAlignment=Alignment.Center){Icon(agendaKindIcon(kind),null,tint=kindAccent)};Column(Modifier.weight(1f).padding(horizontal=9.dp)){Text(if (existing == null) text("موعد أو ملاحظة جديدة", "New appointment or note") else text("تعديل", "Edit"),fontWeight=FontWeight.ExtraBold,color=kindAccent,fontSize=16.sp);Text(text("أدخل تفاصيل الموعد","Enter appointment details"),fontSize=10.sp,color=Muted)};TextButton(onClick=onDismiss,contentPadding=PaddingValues(horizontal=8.dp,vertical=4.dp)){Text("×",fontSize=22.sp,color=Muted)}}},
        text = {DialogNoticeHost();
            Column(Modifier.fillMaxWidth().heightIn(max=570.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                // 1.0.146: أقسام بنمط نموذج الصيانة (MaintenanceFormSection) — شريط ولون القسم وأيقونة، حقول مباشرة، خط فاصل بلون القسم.
                MaintenanceFormSection(text("نوع الموعد","Appointment type"),text("اختر النوع ليظهر بلونه في التقويم","Pick a type; it shows in its own color in the calendar"),kindAccent,agendaKindIcon(kind)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) { AgendaKinds.forEach { k -> FilterChip(kind == k, { kind = k }, label = { Text(agendaKindLabel(k), fontSize = 11.sp) }, leadingIcon = { Icon(agendaKindIcon(k), null, tint = agendaKindColor(k), modifier = Modifier.size(14.dp)) }) } }
                }
                MaintenanceFormSection(text("العنوان والملاحظات","Title & notes"),text("العنوان يظهر في الإشعار","The title appears in the notification"),HeadingDetails,Icons.Default.Description) {
                    OutlinedTextField(title, { title = it.take(120); hint = "" }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(text("العنوان", "Title")) }, isError = hint.isNotBlank(), shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(note, { note = it.take(1000) }, Modifier.fillMaxWidth().heightIn(min = 70.dp), label = { Text(text("ملاحظة (اختياري)", "Note (optional)")) }, shape = RoundedCornerShape(14.dp))
                }
                MaintenanceFormSection(text("التاريخ والوقت","Date & time"),text("يوم الموعد ووقته","Appointment day and time"),HeadingDate,Icons.Default.CalendarMonth) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { android.app.DatePickerDialog(ctx, { _, y, m, d -> day = LocalDate.of(y, m + 1, d) }, day.year, day.monthValue - 1, day.dayOfMonth).show() }, Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                            Text(day.format(DateTimeFormatter.ofPattern("EEE d MMM", locale)), fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = {
                            val t = runCatching { java.time.LocalTime.parse(time) }.getOrNull() ?: java.time.LocalTime.of(8, 0)
                            android.app.TimePickerDialog(ctx, { _, h, mi -> time = "%02d:%02d".format(h, mi) }, t.hour, t.minute, false).show()
                        }, Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) { Text(if (time.isBlank()) text("بدون وقت", "No time") else rotationTime(LocalDate.now().atTime(java.time.LocalTime.parse(time))), fontSize = 12.sp) }
                        if (time.isNotBlank()) IconButton(onClick = { time = "" }, Modifier.size(36.dp)) { Icon(Icons.Default.Close, text("إزالة الوقت", "Clear time"), modifier = Modifier.size(16.dp)) }
                    }
                }
                MaintenanceFormSection(text("الموقع","Location"),text("يُفتح في الخرائط من الإشعار","Opens in Maps from the notification"),HeadingLocation,Icons.Default.Place) {
                    OutlinedTextField(location, { location = it.take(300) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(text("الموقع (اختياري)", "Location (optional)")) }, shape = RoundedCornerShape(14.dp))
                }
                MaintenanceFormSection(text("التذكير","Reminder"),text("متى يصل التنبيه","When the alert arrives"),HeadingStatus,Icons.Default.NotificationsActive) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) { AgendaRemindOptions.forEach { m -> FilterChip(remind == m, { remind = m }, label = { Text(agendaRemindLabel(m), fontSize = 11.sp) }) } }
                    if (remind >= 0 && time.isBlank()) Text(text("بدون وقت يُحسب الموعد الساعة 8:00 صباحًا.", "Without a time it counts as 8:00 AM."), fontSize = 10.sp, color = Muted)
                }
                InlineFormNotice(hint)
            }
        },
        confirmButton = { Button(onClick = {
            if (title.isBlank() && note.isBlank()) { hint = text("اكتب عنوانًا أو ملاحظة.", "Write a title or a note."); return@Button }
            AgendaStore.upsert(ctx, AgendaItem(existing?.id ?: java.util.UUID.randomUUID().toString(), day.toString(), time, title.trim(), note.trim(), kind, remind, location.trim()))
            onDismiss()
        }) { Text(text("حفظ", "Save")) } },
        dismissButton = { Row {
            if (existing != null) TextButton(onClick = { AgendaStore.delete(ctx, existing.id); onDismiss() }) { Text(text("حذف", "Delete"), color = MaterialTheme.colorScheme.error) }
            TextButton(onClick = onDismiss) { Text(text("إلغاء", "Cancel")) }
        } })
}

/** صفوف المواعيد داخل نافذة اليوم + زر الإضافة. */
@Composable internal fun AgendaDaySection(date: LocalDate, dark: Boolean, text: (String, String) -> String) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { AgendaStore.ensure(ctx) }
    val all by AgendaStore.items
    val list = remember(all, date) { all.filter { it.date == date.toString() }.sortedBy { it.time.ifBlank { "99" } } }
    var editing by remember { mutableStateOf<AgendaItem?>(null) }
    var adding by remember { mutableStateOf(false) }
    val ink = if (dark) Color(0xFFEAF1FA) else Color(0xFF19365A)
    val sub = if (dark) Color(0xFF94A3B8) else Muted
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text("مواعيدي وملاحظاتي (${list.size})", "My appointments & notes (${list.size})"), Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = ink)
        TextButton(onClick = { adding = true }) { Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp)); Text(text("إضافة", "Add"), fontSize = 12.sp, fontWeight = FontWeight.Bold) }
    }
    if (list.isEmpty()) Text(text("لا يوجد. أضف موعد عمل أو دورة أو ملاحظة لهذا التاريخ مع تذكير.", "Nothing yet. Add a work appointment, course or note with a reminder."), fontSize = 11.sp, color = sub)
    // 1.0.146: صفوف مرقّمة بلون النوع مثل نافذة تفاصيل الصيانة (FlatNumberedRow).
    list.forEachIndexed { i, a ->
        val c = agendaKindColor(a.kind)
        val meta = listOfNotNull(a.time.takeIf { it.isNotBlank() }?.let { rotationTime(LocalDate.now().atTime(java.time.LocalTime.parse(it))) }, a.note.takeIf { it.isNotBlank() }).joinToString(" · ").ifBlank { agendaKindLabel(a.kind) }
        Box(Modifier.fillMaxWidth().clickable { editing = a }) {
            FlatNumberedRow(agendaKindLabel(a.kind), a.title.ifBlank { agendaKindLabel(a.kind) } + "\n" + meta, i + 1, c, agendaKindIcon(a.kind))
            if (a.remind >= 0) Icon(Icons.Default.NotificationsActive, contentDescription = agendaRemindLabel(a.remind), tint = c, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp).size(16.dp))
        }
    }
    if (adding) AgendaEditorDialog(date, null, text) { adding = false }
    editing?.let { e -> AgendaEditorDialog(date, e, text) { editing = null } }
}

// ───────────────────────── واجهة: التقويم بملء الشاشة + البحث ─────────────────────────
@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun RotationCalendarScreen(code: String, anchor: LocalDate, codes: Map<String, String>, records: List<MaintenanceEntry>, dark: Boolean, text: (String, String) -> String, onOpenRecord: (MaintenanceEntry) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { AgendaStore.ensure(ctx) }
    val agenda by AgendaStore.items
    val today = remember { rotationNow().toLocalDate() }
    var month by remember { mutableStateOf(java.time.YearMonth.from(today)) }
    var dayOpen by remember { mutableStateOf<LocalDate?>(null) }
    var selectedDay by remember { mutableStateOf<LocalDate?>(null) }
    var search by remember { mutableStateOf(false) }
    var addOn by remember { mutableStateOf<LocalDate?>(null) }
    var shiftAlerts by remember { mutableStateOf(RotationReminders.shiftAlertsEnabled(ctx)) }
    val recordDays = remember(records) { records.map { logDateKey(it.raw) }.toSet() }
    val agendaDays = remember(agenda) { agenda.groupBy { it.date } }
    val ink = if (dark) Color(0xFFEAF1FA) else Color(0xFF19365A)
    val sub = if (dark) Color(0xFF94A3B8) else Muted
    val locale = rotLocale(appEnglish)
    val head = Brush.horizontalGradient(listOf(Color(0xFF0A2240), Color(0xFF1C4580)))
    val dlgScrollState = rememberScrollState()
    val dlgScrollFocus = remember { FocusRequester() }
    val dlgScrollScope = rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {DialogNoticeHost();
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Row(Modifier.fillMaxWidth().background(head).statusBarsPadding().padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, text("إغلاق", "Close"), tint = Color.White) }
                Text(text("التقويم", "Calendar"), Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                GuideInfoButton("agenda", Modifier.padding(horizontal = 4.dp), size = 28.dp)
                IconButton(onClick = { search = true }) { Icon(SvgIcons.Search, text("بحث", "Search"), tint = Color.White) }
                IconButton(onClick = { addOn = today }) { Icon(Icons.Default.Add, text("إضافة موعد", "Add appointment"), tint = Color.White) }
            }
            Box(Modifier.fillMaxWidth().weight(1f)) {
                DiamondPatternBackground(dark = dark, modifier = Modifier.matchParentSize())
                Column(Modifier.fillMaxSize().focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState).navigationBarsPadding().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val shape = RoundedCornerShape(18.dp)
                    Column(Modifier.fillMaxWidth().clip(shape).background(if (dark) DarkSurface else Color.White).border(1.dp, if (dark) Color.White.copy(alpha = .08f) else Hairline, shape).padding(10.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { month = month.minusMonths(1) }) { Icon(Icons.Default.ChevronRight, text("الشهر السابق", "Previous month"), tint = ink) }
                            Column(Modifier.weight(1f).clickable { month = java.time.YearMonth.from(today) }, horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(month.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                                if (java.time.YearMonth.from(today) != month) Text(text("اضغط للعودة لليوم", "Tap for today"), fontSize = 10.sp, color = sub)
                            }
                            IconButton(onClick = { month = month.plusMonths(1) }) { Icon(Icons.Default.ChevronLeft, text("الشهر التالي", "Next month"), tint = ink) }
                        }
                        val heads = if (appEnglish) listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat") else listOf("أحد", "اثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) { heads.forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = sub) } }
                        val first = month.atDay(1); val lead = first.dayOfWeek.value % 7
                        val cells = List(lead) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
                        cells.chunked(7).forEach { w ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (w + List(7 - w.size) { null }).forEach { date ->
                                    if (date == null) Spacer(Modifier.weight(1f).height(58.dp)) else {
                                        val idx = if (code.isBlank()) 27 else rotationDayIndex(code, anchor, date) ?: 27
                                        Box(Modifier.weight(1f)) {
                                            RotationDayCell(date, idx, date == today, date.toString() in recordDays, ink, Modifier.fillMaxWidth().height(58.dp), date == selectedDay) { selectedDay = date; dayOpen = date }
                                            agendaDays[date.toString()]?.let { items ->
                                                Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    items.take(3).forEach { a -> Box(Modifier.size(width = 10.dp, height = 4.dp).clip(RoundedCornerShape(2.dp)).background(agendaKindColor(a.kind)).border(0.5.dp, Color.White, RoundedCornerShape(2.dp))) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        // دليل
                        // 1.0.146: دليل الألوان — الدوام كما هو، والمواعيد بألوان نظام الصيانة.
                        FlowRow(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(text("نهار", "Day") to RotationDayColor, text("ليل", "Night") to RotationNightColor, text("إجازة", "Leave") to RotationLeaveColor, text("موعد عمل", "Work appt") to agendaKindColor("work"), text("دورة", "Course") to agendaKindColor("course"), text("ملاحظة", "Note") to agendaKindColor("note"), text("صيانة", "Work log") to HeadingStatus).forEach { (l, c) ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) { Box(Modifier.size(8.dp).clip(CircleShape).background(c)); Text(l, fontSize = 10.sp, color = sub) }
                            }
                        }
                    }
                    // مواعيد هذا الشهر
                    val monthItems = agenda.filter { runCatching { java.time.YearMonth.from(LocalDate.parse(it.date)) == month }.getOrDefault(false) }.sortedWith(compareBy({ it.date }, { it.time.ifBlank { "99" } }))
                    Column(Modifier.fillMaxWidth().clip(shape).background(if (dark) DarkSurface else Color.White).border(1.dp, if (dark) Color.White.copy(alpha = .08f) else Hairline, shape).padding(12.dp)) {
                        Text(text("مواعيد وملاحظات الشهر (${monthItems.size})", "This month's appointments & notes (${monthItems.size})"), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                        if (monthItems.isEmpty()) Text(text("لا يوجد. اضغط ＋ في الأعلى أو على أي يوم لإضافة موعد.", "None. Tap ＋ above or any day to add one."), Modifier.padding(top = 6.dp), fontSize = 11.sp, color = sub)
                        monthItems.forEachIndexed { i, a -> AgendaListRow(a, i + 1, dark, ink, sub) { dayOpen = LocalDate.parse(a.date) } }
                    }
                    // تنبيهات الدوام
                    Row(Modifier.fillMaxWidth().clip(shape).background(if (dark) DarkSurface else Color.White).border(1.dp, if (dark) Color.White.copy(alpha = .08f) else Hairline, shape).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, null, tint = RotationNightColor, modifier = Modifier.size(20.dp))
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text(text("تنبيهات الدوام", "Shift reminders"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ink)
                            Text(text("قبل بداية الدوام 30د · قبل نهايته 15د · بداية الإجازة · قبل انتهائها بيوم", "30m before start · 15m before end · leave start · day before return"), fontSize = 10.sp, color = sub)
                        }
                        Switch(shiftAlerts, { shiftAlerts = it; RotationReminders.setShiftAlerts(ctx, it) })
                    }
                }
            }
        }
    }
    dayOpen?.let { d -> RotationDayDialog(d, code, anchor, codes, records, dark, text, { e -> dayOpen = null; onDismiss(); onOpenRecord(e) }) { dayOpen = null } }
    addOn?.let { d -> AgendaEditorDialog(d, null, text) { addOn = null } }
    if (search) AgendaSearchDialog(records, dark, text, { d -> search = false; month = java.time.YearMonth.from(d); dayOpen = d }) { search = false }
}

@Composable internal fun AgendaListRow(a: AgendaItem, number: Int, dark: Boolean, ink: Color, sub: Color, onClick: () -> Unit) {
    // 1.0.146: صف مرقّم بلون النوع مثل نافذة تفاصيل الصيانة (FlatNumberedRow).
    val c = agendaKindColor(a.kind)
    val d = runCatching { LocalDate.parse(a.date) }.getOrNull()
    val dateStr = d?.format(DateTimeFormatter.ofPattern("EEE d MMM", rotLocale(appEnglish))).orEmpty()
    val meta = listOfNotNull(dateStr.takeIf { it.isNotBlank() }, a.time.takeIf { it.isNotBlank() }, a.note.takeIf { it.isNotBlank() }).joinToString(" · ")
    Box(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        FlatNumberedRow(agendaKindLabel(a.kind), a.title.ifBlank { agendaKindLabel(a.kind) } + (if (meta.isNotBlank()) "\n" + meta else ""), number, c, agendaKindIcon(a.kind))
        if (a.remind >= 0) Icon(Icons.Default.NotificationsActive, null, tint = c, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp).size(15.dp))
    }
}

/** بحث في المواعيد والملاحظات وأعمال الصيانة، أو الانتقال لتاريخ (2026-12-15 أو 15/12/2026). */
@Composable internal fun AgendaSearchDialog(records: List<MaintenanceEntry>, dark: Boolean, text: (String, String) -> String, onPick: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    var q by remember { mutableStateOf("") }
    val agenda by AgendaStore.items
    val ink = if (dark) Color(0xFFEAF1FA) else Color(0xFF19365A)
    val sub = if (dark) Color(0xFF94A3B8) else Muted
    val query = q.trim()
    val asDate = remember(query) {
        runCatching { LocalDate.parse(query) }.getOrNull() ?: runCatching {
            val p = query.split('/', '-', '.').map { it.trim().toInt() }
            if (p.size == 3) LocalDate.of(if (p[2] < 100) 2000 + p[2] else p[2], p[1], p[0]) else null
        }.getOrNull()
    }
    val dlgScrollState = rememberScrollState()
    val dlgScrollFocus = remember { FocusRequester() }
    val dlgScrollScope = rememberCoroutineScope()
    val agendaHits = remember(query, agenda) { if (query.length < 2) emptyList() else agenda.filter { it.title.contains(query, true) || it.note.contains(query, true) || it.date.contains(query) }.sortedByDescending { it.date }.take(40) }
    val recordHits = remember(query, records) { if (query.length < 2) emptyList() else records.filter { maintenanceSearchText(it).contains(query, true) }.take(40) }
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text(text("بحث في التقويم", "Search calendar"), fontWeight = FontWeight.ExtraBold) },
        text = {DialogNoticeHost();
            Column(Modifier.heightIn(max = 460.dp)) {
                OutlinedTextField(q, { q = it }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp), leadingIcon = { Icon(SvgIcons.Search, null) },
                    placeholder = { Text(text("موعد، ملاحظة، عمل صيانة، أو تاريخ 15/12/2026", "Appointment, note, work, or a date 15/12/2026"), fontSize = 12.sp) })
                Column(Modifier.fillMaxWidth().heightIn(max = 380.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState).padding(top = 6.dp)) {
                    asDate?.let { d -> Row(Modifier.fillMaxWidth().clickable { onPick(d) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, null, tint = RotationNightColor, modifier = Modifier.size(18.dp))
                        Text(text("الانتقال إلى ", "Go to ") + d.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", rotLocale(appEnglish))), Modifier.padding(horizontal = 8.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ink)
                    } }
                    if (agendaHits.isNotEmpty()) Text(text("المواعيد والملاحظات", "Appointments & notes"), Modifier.padding(top = 6.dp), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = sub)
                    agendaHits.forEachIndexed { i, a -> AgendaListRow(a, i + 1, dark, ink, sub) { runCatching { LocalDate.parse(a.date) }.getOrNull()?.let(onPick) } }
                    if (recordHits.isNotEmpty()) Text(text("أعمال الصيانة", "Maintenance work"), Modifier.padding(top = 10.dp), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = sub)
                    recordHits.forEach { e ->
                        val d = runCatching { LocalDate.parse(logDateKey(e.raw)) }.getOrNull()
                        Row(Modifier.fillMaxWidth().clickable(enabled = d != null) { d?.let(onPick) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(SvgIcons.Wrench, null, tint = HeadingStatus, modifier = Modifier.size(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(maintenanceTypeLabel(e.raw.optString("workType").ifBlank { e.title }, text), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(listOfNotNull(d?.toString(), e.raw.optString("employee").ifBlank { e.person }.takeIf { it.isNotBlank() }).joinToString(" · "), fontSize = 11.sp, color = sub, maxLines = 1)
                            }
                            RecordShiftMiniIcon(e.raw)
                        }
                    }
                    if (query.length >= 2 && asDate == null && agendaHits.isEmpty() && recordHits.isEmpty()) Text(text("لا نتائج.", "No results."), Modifier.padding(vertical = 10.dp), fontSize = 12.sp, color = sub)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(text("إغلاق", "Close")) } })
}

/** بعد إعادة تشغيل الهاتف أو تحديث التطبيق: إعادة جدولة التذكيرات. */
class RotationBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) RotationReminders.scheduleAll(context)
    }
}
