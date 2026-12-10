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

// الاتصال بالخادم: Api، الجلسة (رمز الدخول)، ذاكرة البيانات المؤقتة، رفع الصور.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

internal const val API_ORIGIN = "https://snowy-art-30d9.inventory-510.workers.dev"
internal suspend fun uploadMaintenanceImageToImgBB(context: Context, uri: Uri, session: Session): String = withContext(Dispatchers.IO) {
    // صور التسليم المحفوظة بدون إنترنت تُرفع لاحقًا من ملف داخل التطبيق (file://) ولا يعرف Android نوعها.
    val mime = (context.contentResolver.getType(uri) ?: if (uri.scheme == "file") "image/jpeg" else null)?.lowercase(Locale.ROOT).orEmpty()
    if (!mime.startsWith("image/")) throw IllegalArgumentException(tr("الملف المحدد ليس صورة","The selected file is not an image"))

    // Decode at a bounded resolution. ImageDecoder supports modern phone formats
    // (HEIC/HEIF/AVIF where supported) that BitmapFactory may return as null.
    val maxSide = 1600
    val decoded: Bitmap
    val orientation: Int
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
        decoded = android.graphics.ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val w = info.size.width.coerceAtLeast(1)
            val h = info.size.height.coerceAtLeast(1)
            val factor = minOf(1f, maxSide.toFloat() / maxOf(w, h))
            decoder.setTargetSize((w * factor).toInt().coerceAtLeast(1), (h * factor).toInt().coerceAtLeast(1))
            decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.isMutableRequired = false
        }
        // ImageDecoder applies the image's encoded orientation itself.
        orientation = androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
    } else {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            ?: throw IllegalStateException(tr("تعذر قراءة الصورة المختارة؛ جرّب اختيارها من المعرض مرة أخرى","Couldn't read the selected image; try picking it from the gallery again"))
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IllegalArgumentException(tr("صيغة الصورة غير مدعومة أو الملف تالف؛ حوّلها إلى JPG ثم أعد المحاولة","Unsupported image format or damaged file; convert it to JPG and retry"))
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        decoded = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IllegalStateException(tr("تعذر فك ترميز الصورة المختارة؛ جرّب صورة بصيغة JPG أو PNG","Couldn't decode the selected image; try a JPG or PNG"))
        orientation = try {
            context.contentResolver.openInputStream(uri)?.use {
                androidx.exifinterface.media.ExifInterface(it).getAttributeInt(
                    androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION,
                    androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
                )
            } ?: androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
        } catch (_: Exception) { androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL }
    }

    val matrix = android.graphics.Matrix()
    when (orientation) {
        2 -> matrix.setScale(-1f, 1f)
        3 -> matrix.setRotate(180f)
        4 -> matrix.setScale(1f, -1f)
        5 -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
        6 -> matrix.setRotate(90f)
        7 -> { matrix.setRotate(-90f); matrix.postScale(-1f, 1f) }
        8 -> matrix.setRotate(-90f)
    }
    val oriented = if (!matrix.isIdentity()) {
        val transformed = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (transformed !== decoded) decoded.recycle()
        transformed
    } else decoded

    val scale = minOf(1f, maxSide.toFloat() / maxOf(oriented.width, oriented.height))
    val finalBitmap = if (scale < 1f) {
        Bitmap.createScaledBitmap(oriented, (oriented.width * scale).toInt().coerceAtLeast(1),
            (oriented.height * scale).toInt().coerceAtLeast(1), true).also { if (it !== oriented) oriented.recycle() }
    } else oriented

    val bytes = try {
        val out = java.io.ByteArrayOutputStream()
        if (!finalBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)) throw IllegalStateException(tr("تعذر تجهيز الصورة للرفع","Couldn't prepare the image for upload"))
        var result = out.toByteArray()
        if (result.size > 5 * 1024 * 1024) {
            out.reset()
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 70, out)
            result = out.toByteArray()
        }
        if (result.isEmpty()) throw IllegalArgumentException(tr("ملف الصورة فارغ","The image file is empty"))
        if (result.size > 5 * 1024 * 1024) throw IllegalArgumentException(tr("تعذر ضغط الصورة إلى الحجم المسموح؛ اختر صورة أصغر","Couldn't compress the image to the allowed size; choose a smaller image"))
        result
    } finally { finalBitmap.recycle() }

    val conn = (URL("$API_ORIGIN/images/upload").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 30000
        readTimeout = 60000
        doOutput = true
        setFixedLengthStreamingMode(bytes.size)
        setRequestProperty("Accept", "application/json")
        setRequestProperty("Content-Type", "image/jpeg")
        applySessionAuth(session)
    }
    try {
        conn.outputStream.use { it.write(bytes) }
        val code = conn.responseCode
        val body = (if (code in 200..299) conn.inputStream else conn.errorStream)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        val json = try { JSONObject(body) } catch (_: Exception) { JSONObject() }
        val image = json.optString("url").orEmpty()
        if (code !in 200..299 || json.optString("status") != "success" || !image.startsWith("https://")) {
            val message = json.optString("message").orEmpty()
            val fallback = when (code) {
                401, 403 -> tr("انتهت صلاحية الدخول؛ سجّل الدخول مجدداً","Session expired; please sign in again")
                413 -> tr("حجم الصورة أكبر من الحد المسموح بعد الضغط","Image is larger than the allowed size after compression")
                502, 503 -> tr("خدمة رفع الصور غير متاحة حالياً؛ حاول لاحقاً","Image upload service is unavailable; try later")
                else -> tr("فشل رفع الصورة (HTTP $code)","Image upload failed (HTTP $code)")
            }
            throw IllegalStateException(message.ifBlank { fallback })
        }
        image
    } catch (e: java.net.SocketTimeoutException) {
        throw IllegalStateException(tr("انتهت مهلة الاتصال أثناء رفع الصورة؛ تحقق من الشبكة ثم أعد المحاولة","Upload timed out; check the network and retry"), e)
    } catch (e: java.io.IOException) {
        throw IllegalStateException(tr("تعذر الاتصال بخدمة رفع الصور؛ تحقق من الإنترنت ثم أعد المحاولة","Couldn't reach the image upload service; check the internet and retry"), e)
    } finally { conn.disconnect() }
}
// 1.0.172: viewer = حساب مراقبة (عرض فقط)، والصلاحيتان: تحميل التقارير ومشاركتها، وطباعة/تصدير المخزون.
internal data class Session(val username: String, val secret: String, val admin: Boolean, val section: String, val viewer: Boolean = false, val permReports: Boolean = true, val permExport: Boolean = true)
/** يحدّث نوع الحساب وصلاحياته من رد الخادم (الدخول أو /auth/me). المشرف لا يكون مراقبًا. */
internal fun Session.withIdentity(u: org.json.JSONObject): Session {
    val isViewer = !admin && u.optBoolean("viewer", false)
    return copy(viewer = isViewer, permReports = !isViewer || u.optBoolean("permReports", true), permExport = !isViewer || u.optBoolean("permExport", true))
}
/** صلاحيات الحساب الحالي للواجهة — تُضبط من الجلسة في مكان واحد (MainActivity) وتقرؤها الشاشات. الخادم يمنع الكتابة للمراقب على أي حال. */
internal data class AccessRules(val canEdit: Boolean = true, val permReports: Boolean = true, val permExport: Boolean = true, val viewer: Boolean = false, val admin: Boolean = false)
internal object Access { var rules by androidx.compose.runtime.mutableStateOf(AccessRules()) }
internal val Session.accessRules: AccessRules get() = AccessRules(canEdit = !viewer, permReports = permReports, permExport = permExport, viewer = viewer, admin = admin)
/** يمكنه الإضافة والتعديل والحذف؟ (كل الحسابات ما عدا المراقب) */
internal val Session.canEdit: Boolean get() = !viewer
internal fun android.content.SharedPreferences.Editor.putSessionRole(s: Session): android.content.SharedPreferences.Editor =
    putBoolean("viewer", s.viewer).putBoolean("permReports", s.permReports).putBoolean("permExport", s.permExport)
// 1.0.105: «secret» يحمل رمز الجلسة بالبادئة tok: بدل كلمة المرور. نفس الحقل المحفوظ، فكل الأماكن التي تقرأه
// (الإشعارات، رفع «الانتظار» في الخلفية) تعمل كما هي. كلمة المرور لا تُحفظ بعد الدخول.
internal const val SESSION_TOKEN_PREFIX = "tok:"
internal val Session.usesToken: Boolean get() = secret.startsWith(SESSION_TOKEN_PREFIX)
internal fun HttpURLConnection.applySessionAuth(session: Session) {
    setRequestProperty("X-App-User", "b64:" + Base64.getEncoder().encodeToString(session.username.toByteArray(Charsets.UTF_8)))
    if (session.usesToken) setRequestProperty("X-App-Token", session.secret.removePrefix(SESSION_TOKEN_PREFIX))
    else setRequestProperty("X-App-Secret", "b64:" + Base64.getEncoder().encodeToString(session.secret.toByteArray(Charsets.UTF_8)))
}
/** هوية المشرف داخل الطلب للخوادم القديمة؛ مع رمز الجلسة لا تُرسل أي كلمة مرور. */
internal fun adminAuthJson(session: Session): JSONObject =
    JSONObject().put("userName", session.username).apply { if (!session.usesToken) put("secret", session.secret) }
/** يزداد عند رفض الخادم رمز الجلسة (انتهت أو أُلغيت) فيعود التطبيق لشاشة الدخول. */
internal val sessionExpiredTick = mutableIntStateOf(0)
internal val refreshMetadataFields = setOf("_entryKey", "_recordUpdatedAt", "_localPending", "_offlineOperationId", "updatedAt", "updated_at", "updatedBy", "updated_by")
internal fun canonicalRefreshJson(value: Any?): String = when {
    value == null || value === JSONObject.NULL -> "null"
    value is JSONObject -> value.keys().asSequence().filterNot { it in refreshMetadataFields }.sorted()
        .joinToString(prefix = "{", postfix = "}") { key -> JSONObject.quote(key) + ":" + canonicalRefreshJson(value.opt(key)) }
    value is JSONArray -> (0 until value.length()).joinToString(prefix = "[", postfix = "]") { canonicalRefreshJson(value.opt(it)) }
    value is String -> JSONObject.quote(value)
    value is Number || value is Boolean -> value.toString()
    else -> JSONObject.quote(value.toString())
}
internal fun maintenanceRefreshIdentity(raw: JSONObject): String {
    val key = maintenanceRecordKey(raw)
    return if (key.isNotBlank()) "entry:$key" else "snapshot:${canonicalRefreshJson(raw)}"
}
internal fun inventoryRefreshIdentity(item: Item): String = listOf(item.id, item.ar.trim(), item.en.trim(), item.barcode.trim(), item.qty, item.min, item.image.trim()).joinToString("\u001f")
internal fun inventoryContentMatches(a: Item, b: Item): Boolean =
    a.ar.trim() == b.ar.trim() && a.en.trim() == b.en.trim() && a.barcode.trim() == b.barcode.trim() &&
        a.qty == b.qty && a.min == b.min && a.image.trim() == b.image.trim()
internal fun matchingInventoryRows(old: Item, rows: List<Item>): List<Item> = when {
    old.id > 0L -> rows.filter { it.id == old.id }
    old.barcode.isNotBlank() -> rows.filter { it.barcode.trim().equals(old.barcode.trim(), ignoreCase = true) }
    else -> rows.filter { candidate ->
        val ar = old.ar.trim(); val en = old.en.trim()
        (ar.isNotBlank() || en.isNotBlank()) && (ar.isBlank() || candidate.ar.trim() == ar) && (en.isBlank() || candidate.en.trim() == en)
    }
}

internal fun hasValidatedInternet(context: Context): Boolean {
    return try {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork
        val capabilities = network?.let(manager::getNetworkCapabilities)
        // v1.0.98: لا نشترط علامة VALIDATED من Android؛ بعض الشبكات (VPN، DNS خاص، أو شبكات تحجب فحص Google)
        // لا تضعها رغم أن الإنترنت يعمل، فكان التطبيق يظن نفسه بلا اتصال. الطلب الحقيقي هو الحكم النهائي.
        capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)
    } catch (_: Exception) { false }
}

/** تخزين البيانات في ملفات (بدل SharedPreferences الضخم) مع نسخة نصية في الذاكرة؛ القديم يُنقل تلقائياً مرة واحدة. */
internal object DataCache {
    @Volatile private var dir: File? = null
    private val memory = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val writer by lazy { java.util.concurrent.Executors.newSingleThreadExecutor() }
    fun init(context: Context) { if (dir == null) dir = File(context.filesDir, "data_cache").apply { mkdirs() } }
    fun remove(key: String) { memory.remove(key); fileFor(key)?.let { f -> writer.execute { try { f.delete() } catch (_: Exception) {} } } }
    private fun fileFor(key: String): File? = dir?.let { File(it, java.net.URLEncoder.encode(key, "UTF-8").take(150) + ".json") }
    fun get(prefs: android.content.SharedPreferences, key: String): JSONObject? {
        memory[key]?.let { raw -> try { return JSONObject(raw) } catch (_: Exception) {} }
        val f = fileFor(key)
        if (f != null && f.exists()) {
            try { val raw = f.readText(); val j = JSONObject(raw); memory[key] = raw; return j } catch (_: Exception) {}
        }
        val legacy = try { prefs.getString(key, null)?.let { JSONObject(it) } } catch (_: Exception) { null }
        if (legacy != null) put(prefs, key, legacy)
        return legacy
    }
    @Synchronized fun putDurable(prefs: android.content.SharedPreferences, key: String, value: JSONObject) {
        val raw = value.toString()
        val f = fileFor(key)
        if (f == null) {
            check(prefs.edit().putString(key, raw).commit()) { tr("تعذر حفظ طابور المزامنة محليًا","Couldn't save the sync queue locally") }
            memory[key] = raw
            return
        }
        val atomic = android.util.AtomicFile(f)
        val stream = atomic.startWrite()
        try {
            stream.write(raw.toByteArray(Charsets.UTF_8))
            atomic.finishWrite(stream)
            memory[key] = raw
            if (prefs.contains(key)) prefs.edit().remove(key).commit()
        } catch (e: Exception) {
            atomic.failWrite(stream)
            throw e
        }
    }
    fun put(prefs: android.content.SharedPreferences, key: String, value: JSONObject) {
        val raw = value.toString()
        memory[key] = raw
        val f = fileFor(key)
        if (f == null) { prefs.edit().putString(key, raw).apply(); return }
        writer.execute {
            try {
                val atomic = android.util.AtomicFile(f)
                val stream = atomic.startWrite()
                try {
                    stream.write(raw.toByteArray(Charsets.UTF_8))
                    atomic.finishWrite(stream)
                } catch (e: Exception) {
                    atomic.failWrite(stream)
                    throw e
                }
                if (prefs.contains(key)) prefs.edit().remove(key).apply()
            } catch (_: Exception) {}
        }
    }
}

internal fun cachedJson(prefs: android.content.SharedPreferences, key: String): JSONObject? = try { DataCache.get(prefs, key) } catch (_: Exception) { null }

internal fun saveCachedJson(prefs: android.content.SharedPreferences, key: String, value: JSONObject) {
    DataCache.put(prefs, key, value)
    // Keep local snapshot timestamps separate from shared maintenance-record dates.
    val inventoryMarker = key.lastIndexOf("_inventory_")
    val maintenanceMarker = key.lastIndexOf("_maintenance_")
    val marker = if (inventoryMarker >= 0) inventoryMarker else maintenanceMarker
    if (marker >= 0) {
        val section = if (inventoryMarker >= 0) "inventory" else "maintenance"
        val account = key.substring(0, marker)
        prefs.edit().putLong("${account}_${section}_local_saved_at", System.currentTimeMillis()).apply()
    }
}

internal fun inventoryItemsJson(items: List<Item>): JSONObject = JSONObject().put("items", JSONArray().apply {
    items.forEach { item -> put(JSONObject().put("id", item.id).put("name_ar", item.ar).put("name_en", item.en).put("barcode", item.barcode).put("qty", item.qty).put("minimum_quantity", item.min).put("imageUrl", item.image).put("updated_at", item.updatedAt)) }
})

internal fun isNetworkFailure(error: Throwable): Boolean {
    var current: Throwable? = error
    repeat(5) {
        val e = current ?: return false
        // رفض من الخادم (403/400/409/5xx) وصل فعلًا؛ ليس انقطاع إنترنت ولا يجوز أن يقلب التطبيق إلى «دون اتصال».
        if (e is ApiHttpException) return false
        if (e is java.io.IOException || e is java.net.UnknownHostException || e is java.net.ConnectException || e is java.net.SocketTimeoutException) return true
        val message = e.message.orEmpty().lowercase()
        if (message.contains("failed to connect") || message.contains("unable to resolve host") || message.contains("network is unreachable") || message.contains("timed out") || message.contains("workers.dev")) return true
        current = e.cause
    }
    return false
}

internal class ApiHttpException(val statusCode: Int, message: String) : java.io.IOException(message)
internal val serverReachableTick = mutableIntStateOf(0)

internal object Api {
    suspend fun request(path: String, method: String = "GET", body: JSONObject? = null, session: Session? = null): JSONObject = withContext(Dispatchers.IO) {
        val conn = (URL(API_ORIGIN + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method; connectTimeout = 15000; readTimeout = 20000
            setRequestProperty("Accept", "application/json")
            session?.let { applySessionAuth(it) }
            if (body != null) { doOutput = true; setRequestProperty("Content-Type", "application/json; charset=utf-8") }
        }
        try {
            if (body != null) conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val text = (if (code in 200..299) conn.inputStream else conn.errorStream)?.bufferedReader()?.use { it.readText() } ?: "{}"
            val result = try { JSONObject(text) } catch (_: Exception) { JSONObject().put("message", text) }
            // أي رد من الخادم (حتى الرفض) يعني أن الاتصال يعمل: يُخفي شريط «دون اتصال».
            Handler(Looper.getMainLooper()).post { serverReachableTick.intValue = serverReachableTick.intValue + 1 }
            // 1.0.105: رمز الجلسة انتهى أو أُلغي (تغيير كلمة المرور/خروج من كل الأجهزة) → شاشة الدخول.
            if (code == 401 && session?.usesToken == true && result.optString("code") == "session_expired")
                Handler(Looper.getMainLooper()).post { sessionExpiredTick.intValue = sessionExpiredTick.intValue + 1 }
            if (code !in 200..299) throw ApiHttpException(code, result.optString("message", tr("تعذر الاتصال بالخادم ($code)","Couldn't reach the server ($code)")))
            result
        } finally { conn.disconnect() }
    }
}

internal fun encryptedPrefs(context: Context) = EncryptedSharedPreferences.create(
    context,
    "androidplus_secure_session",
    MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
)

/** Network/IO helpers that never swallow coroutine cancellation. */
internal suspend fun <T> softCall(block: suspend () -> T): T? = try { block() } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) { null }
internal suspend fun <T> attempt(block: suspend () -> T): Result<T> = try { Result.success(block()) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) { Result.failure(e) }
