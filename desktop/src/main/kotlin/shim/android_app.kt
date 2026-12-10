@file:Suppress("unused", "UNUSED_PARAMETER", "MemberVisibilityCanBePrivate")
package android.app

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle
import com.athir.desktop.DesktopRuntime
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

open class Application : ContextWrapper(null) { open fun onCreate() {} }
open class Service : ContextWrapper(null) { open fun onCreate() {}; open fun onDestroy() {}; fun stopSelf() {} }

/** النشاط: في ويندوز نافذة البرنامج الوحيدة. دورة الحياة تُستدعى من Main.kt. */
open class Activity : ContextWrapper(null) {
    @set:JvmName("assignIntent") var intent: Intent = Intent(Intent.ACTION_MAIN)
    val window: android.view.Window = android.view.Window()
    val isFinishing: Boolean get() = false
    val isDestroyed: Boolean get() = false
    val activity: Activity get() = this
    open fun setIntent(newIntent: Intent?) { intent = newIntent ?: Intent(Intent.ACTION_MAIN) }
    protected open fun onCreate(savedInstanceState: Bundle?) {}
    protected open fun onStart() {}
    protected open fun onResume() {}
    protected open fun onPause() {}
    protected open fun onStop() {}
    protected open fun onDestroy() {}
    protected open fun onNewIntent(intent: Intent) {}
    open fun finish() { DesktopRuntime.minimize() }
    open fun finishAffinity() = finish()
    open fun moveTaskToBack(nonRoot: Boolean): Boolean { DesktopRuntime.minimize(); return true }
    open fun recreate() {}
    open fun runOnUiThread(action: Runnable) { DesktopRuntime.onMain { action.run() } }
    open fun requestPermissions(permissions: Array<String>, requestCode: Int) {}
    open fun shouldShowRequestPermissionRationale(permission: String): Boolean = false
    open fun setRequestedOrientation(o: Int) {}
    open fun startActivityForResult(intent: Intent, requestCode: Int) = startActivity(intent)
    open fun reportFullyDrawn() {}

    fun performCreate(saved: Bundle?) { onCreate(saved); onStart() }
    fun performResume() { onResume() }
    fun performPause() { onPause() }
    fun performNewIntent(newIntent: Intent) { onNewIntent(newIntent) }
    fun performDestroy() { onPause(); onStop(); onDestroy() }
}

// ───────────────────────── الإشعارات ─────────────────────────
class Notification internal constructor(
    val channelId: String?, val title: CharSequence?, val text: CharSequence?, val bigText: CharSequence?,
    val contentIntent: PendingIntent?, val ongoing: Boolean, val progressMax: Int, val progress: Int, val indeterminate: Boolean, val autoCancel: Boolean
) {
    @JvmField var flags: Int = 0
    @JvmField var extras: Bundle = Bundle()
    companion object {
        const val VISIBILITY_PRIVATE = 0; const val VISIBILITY_PUBLIC = 1; const val VISIBILITY_SECRET = -1
        const val CATEGORY_STATUS = "status"; const val CATEGORY_REMINDER = "reminder"; const val CATEGORY_MESSAGE = "msg"
        const val CATEGORY_PROGRESS = "progress"; const val CATEGORY_ALARM = "alarm"; const val CATEGORY_EVENT = "event"
        const val CATEGORY_ERROR = "err"; const val CATEGORY_SERVICE = "service"; const val CATEGORY_RECOMMENDATION = "recommendation"
        const val PRIORITY_MIN = -2; const val PRIORITY_LOW = -1; const val PRIORITY_DEFAULT = 0; const val PRIORITY_HIGH = 1; const val PRIORITY_MAX = 2
        const val DEFAULT_ALL = -1; const val DEFAULT_SOUND = 1; const val DEFAULT_VIBRATE = 2
        const val FLAG_AUTO_CANCEL = 16; const val FLAG_ONGOING_EVENT = 2
        const val EXTRA_TITLE = "android.title"; const val EXTRA_TEXT = "android.text"
    }
    abstract class Style
    class BigTextStyle() : Style() {
        internal var big: CharSequence? = null; internal var bigTitle: CharSequence? = null
        constructor(builder: Builder?) : this()
        fun bigText(cs: CharSequence?): BigTextStyle { big = cs; return this }
        fun setBigContentTitle(title: CharSequence?): BigTextStyle { bigTitle = title; return this }
        fun setSummaryText(cs: CharSequence?): BigTextStyle = this
    }
    class BigPictureStyle : Style() { fun bigPicture(b: android.graphics.Bitmap?) = this; fun setBigContentTitle(t: CharSequence?) = this; fun setSummaryText(t: CharSequence?) = this }
    class Action(icon: Int, title: CharSequence?, intent: PendingIntent?) { class Builder(icon: Int, title: CharSequence?, intent: PendingIntent?) { fun build() = Action(0, null, null) } }

    class Builder(private val context: Context, private var channel: String?) {
        constructor(context: Context) : this(context, null)
        private var title: CharSequence? = null; private var text: CharSequence? = null; private var style: Style? = null
        private var intent: PendingIntent? = null; private var ongoing = false; private var auto = false
        private var pMax = 0; private var p = 0; private var ind = false
        private var extras = Bundle()
        fun setContentTitle(t: CharSequence?): Builder { title = t; return this }
        fun setContentText(t: CharSequence?): Builder { text = t; return this }
        fun setStyle(s: Style?): Builder { style = s; return this }
        fun setContentIntent(pi: PendingIntent?): Builder { intent = pi; return this }
        fun setOngoing(b: Boolean): Builder { ongoing = b; return this }
        fun setAutoCancel(b: Boolean): Builder { auto = b; return this }
        fun setProgress(max: Int, progress: Int, indeterminate: Boolean): Builder { pMax = max; p = progress; ind = indeterminate; return this }
        fun setChannelId(id: String): Builder { channel = id; return this }
        fun setSmallIcon(icon: Int): Builder = this
        fun setSmallIcon(icon: Int, level: Int): Builder = this
        fun setLargeIcon(b: android.graphics.Bitmap?): Builder = this
        fun setSubText(t: CharSequence?): Builder = this
        fun setVisibility(v: Int): Builder = this
        fun setCategory(c: String?): Builder = this
        fun setColor(c: Int): Builder = this
        fun setColorized(b: Boolean): Builder = this
        fun setOnlyAlertOnce(b: Boolean): Builder = this
        fun setWhen(w: Long): Builder = this
        fun setShowWhen(b: Boolean): Builder = this
        fun setUsesChronometer(b: Boolean): Builder = this
        fun setPriority(pr: Int): Builder = this
        fun setDefaults(d: Int): Builder = this
        fun setSound(u: Uri?): Builder = this
        fun setSound(u: Uri?, attrs: android.media.AudioAttributes?): Builder = this
        fun setVibrate(v: LongArray?): Builder = this
        fun setGroup(g: String?): Builder = this
        fun setGroupSummary(b: Boolean): Builder = this
        fun setSortKey(k: String?): Builder = this
        fun setNumber(n: Int): Builder = this
        fun setTicker(t: CharSequence?): Builder = this
        fun setTimeoutAfter(ms: Long): Builder = this
        fun setLocalOnly(b: Boolean): Builder = this
        fun setDeleteIntent(pi: PendingIntent?): Builder = this
        fun setFullScreenIntent(pi: PendingIntent?, high: Boolean): Builder = this
        fun setBadgeIconType(t: Int): Builder = this
        fun setForegroundServiceBehavior(b: Int): Builder = this
        fun setExtras(b: Bundle?): Builder { if (b != null) extras = b; return this }
        fun addExtras(b: Bundle?): Builder { if (b != null) extras.putAll(b); return this }
        fun addAction(icon: Int, title: CharSequence?, pi: PendingIntent?): Builder = this
        fun addAction(action: Action?): Builder = this
        fun build(): Notification {
            val big = (style as? BigTextStyle)
            return Notification(channel, big?.bigTitle ?: title, text, big?.big, intent, ongoing, pMax, p, ind, auto).also { it.extras = extras }
        }
    }
}

class NotificationChannel(val id: String, var name: CharSequence?, var importance: Int) {
    var description: String? = null
    var lockscreenVisibility: Int = 0
    var lightColor: Int = 0
    var vibrationPattern: LongArray? = null
    var group: String? = null
    val sound: Uri? get() = null
    fun enableVibration(b: Boolean) {}
    fun enableLights(b: Boolean) {}
    fun setShowBadge(b: Boolean) {}
    fun setBypassDnd(b: Boolean) {}
    fun setSound(sound: Uri?, audioAttributes: android.media.AudioAttributes?) {}
    fun shouldVibrate(): Boolean = false
}

/** إشعارات أندرويد → إشعارات ويندوز (مركز الإشعارات). إشعارات «جارٍ التقدم» لا تُعرض حتى لا تزعج. */
open class NotificationManager {
    companion object {
        const val IMPORTANCE_NONE = 0; const val IMPORTANCE_MIN = 1; const val IMPORTANCE_LOW = 2
        const val IMPORTANCE_DEFAULT = 3; const val IMPORTANCE_HIGH = 4; const val IMPORTANCE_MAX = 5
        const val IMPORTANCE_UNSPECIFIED = -1000
    }
    private val channels = ConcurrentHashMap<String, NotificationChannel>()
    fun createNotificationChannel(channel: NotificationChannel) { channels[channel.id] = channel }
    fun createNotificationChannels(list: List<NotificationChannel>) = list.forEach(::createNotificationChannel)
    fun deleteNotificationChannel(id: String) { channels.remove(id) }
    fun getNotificationChannel(id: String): NotificationChannel? = channels[id]
    val notificationChannels: List<NotificationChannel> get() = channels.values.toList()
    fun areNotificationsEnabled(): Boolean = true
    fun canUseFullScreenIntent(): Boolean = false
    val activeNotifications: Array<Any> get() = emptyArray()
    fun notify(id: Int, notification: Notification) = notify(null, id, notification)
    fun notify(tag: String?, id: Int, notification: Notification) {
        if (notification.ongoing) return
        if (notification.progressMax > 0 && notification.progress < notification.progressMax) return
        if (notification.indeterminate) return
        val body = (notification.bigText ?: notification.text)?.toString().orEmpty()
        DesktopRuntime.notify(notification.title?.toString().orEmpty(), body, notification.contentIntent?.intent)
    }
    fun cancel(id: Int) {}
    fun cancel(tag: String?, id: Int) {}
    fun cancelAll() {}
}

class PendingIntent private constructor(val kind: Int, val requestCode: Int, val intent: Intent, val flags: Int) {
    class CanceledException : Exception()
    val creatorPackage: String get() = DesktopRuntime.APP_ID
    fun cancel() { registry.remove(key(kind, requestCode, intent)) }
    fun send() = fire()
    internal fun fire() {
        when (kind) {
            KIND_ACTIVITY -> { DesktopRuntime.bringToFront(); DesktopRuntime.onMain { DesktopRuntime.activity?.performNewIntent(intent) } }
            KIND_BROADCAST -> com.athir.desktop.DesktopIntents.broadcast(intent)
        }
    }
    override fun equals(other: Any?) = other is PendingIntent && key(kind, requestCode, intent) == key(other.kind, other.requestCode, other.intent)
    override fun hashCode() = key(kind, requestCode, intent).hashCode()
    companion object {
        const val FLAG_ONE_SHOT = 0x40000000
        const val FLAG_NO_CREATE = 0x20000000
        const val FLAG_CANCEL_CURRENT = 0x10000000
        const val FLAG_UPDATE_CURRENT = 0x08000000
        const val FLAG_IMMUTABLE = 0x04000000
        const val FLAG_MUTABLE = 0x02000000
        private const val KIND_ACTIVITY = 1
        private const val KIND_BROADCAST = 2
        private val registry = ConcurrentHashMap<String, PendingIntent>()
        private fun key(kind: Int, code: Int, i: Intent) = "$kind|$code|${i.action}|${i.component?.className}|${i.data}"
        private fun make(kind: Int, code: Int, intent: Intent, flags: Int): PendingIntent? {
            val k = key(kind, code, intent)
            if (flags and FLAG_NO_CREATE != 0) return registry[k]
            return PendingIntent(kind, code, Intent(intent), flags).also { registry[k] = it }
        }
        @JvmStatic fun getActivity(context: Context, requestCode: Int, intent: Intent, flags: Int): PendingIntent = make(KIND_ACTIVITY, requestCode, intent, flags and FLAG_NO_CREATE.inv())!!
        @JvmStatic fun getActivity(context: Context, requestCode: Int, intent: Intent, flags: Int, options: Bundle?): PendingIntent = getActivity(context, requestCode, intent, flags)
        @JvmStatic fun getBroadcast(context: Context, requestCode: Int, intent: Intent, flags: Int): PendingIntent? = make(KIND_BROADCAST, requestCode, intent, flags)
        @JvmStatic fun getService(context: Context, requestCode: Int, intent: Intent, flags: Int): PendingIntent? = make(KIND_BROADCAST, requestCode, intent, flags)
    }
}

/** المنبّهات تعمل والبرنامج مفتوح (أو مصغّر)؛ التطبيق يعيد جدولتها كل مرة يُفتح. */
open class AlarmManager {
    companion object {
        const val RTC_WAKEUP = 0; const val RTC = 1; const val ELAPSED_REALTIME_WAKEUP = 2; const val ELAPSED_REALTIME = 3
        const val INTERVAL_DAY = 86_400_000L; const val INTERVAL_HOUR = 3_600_000L; const val INTERVAL_FIFTEEN_MINUTES = 900_000L
        private val timers = Executors.newSingleThreadScheduledExecutor { r -> Thread(r, "alarms").apply { isDaemon = true } }
        private val scheduled = ConcurrentHashMap<PendingIntent, ScheduledFuture<*>>()
    }
    private fun at(type: Int, triggerAt: Long): Long = if (type == ELAPSED_REALTIME || type == ELAPSED_REALTIME_WAKEUP)
        System.currentTimeMillis() + (triggerAt - android.os.SystemClock.elapsedRealtime()) else triggerAt
    fun set(type: Int, triggerAtMillis: Long, operation: PendingIntent?) {
        operation ?: return
        cancel(operation)
        val delay = (at(type, triggerAtMillis) - System.currentTimeMillis()).coerceAtLeast(0L)
        scheduled[operation] = timers.schedule({ scheduled.remove(operation); operation.fire() }, delay, TimeUnit.MILLISECONDS)
    }
    fun setExact(type: Int, triggerAtMillis: Long, operation: PendingIntent?) = set(type, triggerAtMillis, operation)
    fun setExactAndAllowWhileIdle(type: Int, triggerAtMillis: Long, operation: PendingIntent?) = set(type, triggerAtMillis, operation)
    fun setAndAllowWhileIdle(type: Int, triggerAtMillis: Long, operation: PendingIntent?) = set(type, triggerAtMillis, operation)
    fun setWindow(type: Int, windowStart: Long, windowLength: Long, operation: PendingIntent?) = set(type, windowStart, operation)
    fun setInexactRepeating(type: Int, triggerAtMillis: Long, interval: Long, operation: PendingIntent?) = set(type, triggerAtMillis, operation)
    fun setRepeating(type: Int, triggerAtMillis: Long, interval: Long, operation: PendingIntent?) = set(type, triggerAtMillis, operation)
    fun setAlarmClock(info: AlarmClockInfo, operation: PendingIntent?) = set(RTC_WAKEUP, info.triggerTime, operation)
    fun cancel(operation: PendingIntent?) { operation ?: return; scheduled.remove(operation)?.cancel(false) }
    fun canScheduleExactAlarms(): Boolean = true
    class AlarmClockInfo(val triggerTime: Long, val showIntent: PendingIntent?)
}

/** مدير التنزيلات: ينزّل الملف في الخلفية إلى مجلد التنزيلات ويحفظ التقدم. */
open class DownloadManager {
    class Request(val uri: Uri) {
        internal var title: CharSequence? = null
        internal var target: File? = null
        internal val headers = ArrayList<Pair<String, String>>()
        fun setTitle(t: CharSequence?): Request { title = t; return this }
        fun setDescription(d: CharSequence?): Request = this
        fun setMimeType(m: String?): Request = this
        fun setNotificationVisibility(v: Int): Request = this
        fun setAllowedOverMetered(b: Boolean): Request = this
        fun setAllowedOverRoaming(b: Boolean): Request = this
        fun setAllowedNetworkTypes(t: Int): Request = this
        fun setRequiresCharging(b: Boolean): Request = this
        fun setVisibleInDownloadsUi(b: Boolean): Request = this
        fun addRequestHeader(header: String, value: String): Request { headers += header to value; return this }
        fun setDestinationInExternalPublicDir(dirType: String?, subPath: String?): Request {
            target = File(android.os.Environment.getExternalStoragePublicDirectory(dirType), subPath ?: uri.lastPathSegment ?: "download"); return this
        }
        fun setDestinationInExternalFilesDir(context: Context, dirType: String?, subPath: String?): Request {
            target = File(context.getExternalFilesDir(dirType), subPath ?: uri.lastPathSegment ?: "download"); return this
        }
        fun setDestinationUri(u: Uri?): Request { target = u?.path?.let(::File); return this }
        companion object {
            const val VISIBILITY_VISIBLE = 0; const val VISIBILITY_VISIBLE_NOTIFY_COMPLETED = 1; const val VISIBILITY_HIDDEN = 2
            const val VISIBILITY_VISIBLE_NOTIFY_ONLY_COMPLETION = 3; const val NETWORK_WIFI = 2; const val NETWORK_MOBILE = 1
        }
    }
    class Query { internal var ids: LongArray? = null; fun setFilterById(vararg ids: Long): Query { this.ids = ids; return this }; fun setFilterByStatus(flags: Int): Query = this }

    private class Job(val id: Long, val file: File) { @Volatile var status = STATUS_PENDING; @Volatile var soFar = 0L; @Volatile var total = -1L; @Volatile var reason = 0; @Volatile var cancelled = false }

    companion object {
        const val COLUMN_ID = "_id"; const val COLUMN_STATUS = "status"; const val COLUMN_REASON = "reason"
        const val COLUMN_BYTES_DOWNLOADED_SO_FAR = "bytes_so_far"; const val COLUMN_TOTAL_SIZE_BYTES = "total_size"
        const val COLUMN_LOCAL_URI = "local_uri"; const val COLUMN_URI = "uri"; const val COLUMN_TITLE = "title"
        const val STATUS_PENDING = 1; const val STATUS_RUNNING = 2; const val STATUS_PAUSED = 4; const val STATUS_SUCCESSFUL = 8; const val STATUS_FAILED = 16
        const val ERROR_UNKNOWN = 1000; const val ERROR_HTTP_DATA_ERROR = 1004
        const val ACTION_DOWNLOAD_COMPLETE = "android.intent.action.DOWNLOAD_COMPLETE"
        const val ACTION_VIEW_DOWNLOADS = "android.intent.action.VIEW_DOWNLOADS"
        const val EXTRA_DOWNLOAD_ID = "extra_download_id"
        private val seq = AtomicLong(System.currentTimeMillis() % 1_000_000L)
        private val jobs = ConcurrentHashMap<Long, Job>()
        private val pool = Executors.newFixedThreadPool(2) { r -> Thread(r, "downloads").apply { isDaemon = true } }
    }

    fun enqueue(request: Request): Long {
        val id = seq.incrementAndGet()
        val file = request.target ?: File(com.athir.desktop.DesktopRuntime.downloadsDir, request.uri.lastPathSegment ?: "download-$id")
        val job = Job(id, file); jobs[id] = job
        pool.execute {
            try {
                job.status = STATUS_RUNNING
                file.parentFile?.mkdirs()
                var conn = java.net.URL(request.uri.toString()).openConnection() as java.net.HttpURLConnection
                var redirects = 0
                while (true) {
                    conn.instanceFollowRedirects = true; conn.connectTimeout = 20_000; conn.readTimeout = 60_000
                    request.headers.forEach { (k, v) -> conn.setRequestProperty(k, v) }
                    val code = conn.responseCode
                    if (code in 300..399 && redirects < 8) { val loc = conn.getHeaderField("Location") ?: break; conn.disconnect(); conn = java.net.URL(java.net.URL(conn.url, loc).toString()).openConnection() as java.net.HttpURLConnection; redirects++; continue }
                    if (code !in 200..299) throw java.io.IOException("HTTP $code")
                    break
                }
                job.total = conn.contentLengthLong
                val tmp = File(file.parentFile, file.name + ".part")
                conn.inputStream.use { input -> tmp.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) { if (job.cancelled) throw java.io.IOException("cancelled"); val n = input.read(buf); if (n < 0) break; out.write(buf, 0, n); job.soFar += n }
                } }
                if (file.exists()) file.delete()
                if (!tmp.renameTo(file)) { tmp.copyTo(file, overwrite = true); tmp.delete() }
                job.total = file.length(); job.soFar = file.length(); job.status = STATUS_SUCCESSFUL
            } catch (e: Exception) { job.reason = ERROR_HTTP_DATA_ERROR; job.status = STATUS_FAILED }
        }
        return id
    }

    fun query(query: Query): Cursor {
        val c = MatrixCursor(arrayOf(COLUMN_ID, COLUMN_STATUS, COLUMN_BYTES_DOWNLOADED_SO_FAR, COLUMN_TOTAL_SIZE_BYTES, COLUMN_REASON, COLUMN_LOCAL_URI, COLUMN_TITLE))
        (query.ids?.toList() ?: jobs.keys.toList()).forEach { id -> jobs[id]?.let { j -> c.addRow(arrayOf<Any?>(j.id, j.status, j.soFar, j.total, j.reason, Uri.fromFile(j.file).toString(), j.file.name)) } }
        return c
    }
    fun remove(vararg ids: Long): Int { ids.forEach { id -> jobs.remove(id)?.let { it.cancelled = true; if (it.status != STATUS_SUCCESSFUL) it.file.delete() } }; return ids.size }
    fun getUriForDownloadedFile(id: Long): Uri? = jobs[id]?.takeIf { it.status == STATUS_SUCCESSFUL && it.file.exists() }?.let { Uri.fromFile(it.file) }
    fun getMimeTypeForDownloadedFile(id: Long): String? = null
    fun openDownloadedFile(id: Long): android.os.ParcelFileDescriptor = android.os.ParcelFileDescriptor.open(jobs[id]!!.file, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
}

// ───────────────────────── منتقي التاريخ والوقت ─────────────────────────
open class Dialog(context: Context) {
    fun interface OnDismissListener { fun onDismiss(dialog: Any?) }
    fun interface OnCancelListener { fun onCancel(dialog: Any?) }
    protected var dismissListener: OnDismissListener? = null
    protected var cancelListener: OnCancelListener? = null
    fun setOnDismissListener(l: OnDismissListener?) { dismissListener = l }
    fun setOnCancelListener(l: OnCancelListener?) { cancelListener = l }
    fun setTitle(title: CharSequence?) {}
    fun setCancelable(b: Boolean) {}
    fun setCanceledOnTouchOutside(b: Boolean) {}
    open fun show() {}
    open fun dismiss() { DesktopRuntime.picker.value = null }
    fun cancel() = dismiss()
    val isShowing: Boolean get() = DesktopRuntime.picker.value != null
}

class DatePickerDialog(context: Context, private val listener: OnDateSetListener?, year: Int, month: Int, dayOfMonth: Int) : Dialog(context) {
    fun interface OnDateSetListener { fun onDateSet(view: android.widget.DatePicker, year: Int, month: Int, dayOfMonth: Int) }
    val datePicker = android.widget.DatePicker().also { it.updateDate(year, month, dayOfMonth) }
    fun updateDate(year: Int, month: Int, dayOfMonth: Int) = datePicker.updateDate(year, month, dayOfMonth)
    override fun show() {
        DesktopRuntime.picker.value = DesktopRuntime.PickerRequest.Date(datePicker.year, datePicker.month, datePicker.dayOfMonth,
            datePicker.minDate.takeIf { it > Long.MIN_VALUE }, datePicker.maxDate.takeIf { it < Long.MAX_VALUE },
            onPick = { y, m, d -> datePicker.updateDate(y, m, d); listener?.onDateSet(datePicker, y, m, d); dismissListener?.onDismiss(this) },
            onDismiss = { cancelListener?.onCancel(this); dismissListener?.onDismiss(this) })
    }
}

class TimePickerDialog(context: Context, private val listener: OnTimeSetListener?, private val hourOfDay: Int, private val minute: Int, private val is24HourView: Boolean) : Dialog(context) {
    fun interface OnTimeSetListener { fun onTimeSet(view: android.widget.TimePicker, hourOfDay: Int, minute: Int) }
    fun updateTime(h: Int, m: Int) {}
    override fun show() {
        DesktopRuntime.picker.value = DesktopRuntime.PickerRequest.Time(hourOfDay, minute, is24HourView,
            onPick = { h, m -> listener?.onTimeSet(android.widget.TimePicker(h, m), h, m); dismissListener?.onDismiss(this) },
            onDismiss = { cancelListener?.onCancel(this); dismissListener?.onDismiss(this) })
    }
}
