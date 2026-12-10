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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.positionChanged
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

// تحميل الصور وتخزينها مؤقتًا وعرضها.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

/** كاش صور: ذاكرة (LruCache) + ملفات دائمة في مساحة التطبيق الخاصة، مع تصغير الصورة وتقييد التحميل المتزامن. */
internal object ImageCache {
    private val memory = object : android.util.LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 6L).toInt().coerceIn(12 shl 20, 128 shl 20)
    ) { override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount }
    // Separate gates: slow network downloads must never block decoding of photos already on disk.
    private val netGate = Semaphore(4)
    private val decodeGate = Semaphore(3)
    private val warmGate = Semaphore(1)
    const val THUMB_PX = 240
    private val failedAt = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val validated = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    private val locks = java.util.concurrent.ConcurrentHashMap<String, Any>()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO)
    @Volatile private var dir: File? = null

    fun init(context: Context) {
        if (dir != null) return
        val d = File(context.filesDir, "remote_images").apply { mkdirs() }
        dir = d
    }

    /** Copies a successfully uploaded source image into app-private durable storage under its returned URL. */
    suspend fun saveUploaded(raw: String, context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val url = normalize(raw) ?: return@withContext false
        val destination = fileFor(url) ?: return@withContext false
        val temp = File(destination.parentFile, destination.name + ".upload-" + System.nanoTime() + ".tmp")
        try {
            val input = context.contentResolver.openInputStream(uri) ?: return@withContext false
            input.use { source -> temp.outputStream().use { output ->
                val buffer = ByteArray(32 * 1024)
                var total = 0L
                while (true) {
                    val count = source.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > 5L shl 20) throw java.io.IOException("Image exceeds local cache limit")
                    output.write(buffer, 0, count)
                }
            } }
            val saved = replaceDurably(temp, destination)
            if (saved) { failedAt.remove(url); validated.add(url) }
            saved
        } catch (_: Exception) { false }
        finally { if (temp.exists()) temp.delete() }
    }

    private fun trim(d: File, limit: Long = 150L shl 20) {
        val files = d.listFiles()?.filter { it.isFile } ?: return
        var total = files.sumOf { it.length() }
        if (total <= limit) return
        for (f in files.sortedBy { it.lastModified() }) {
            if (total <= limit * 3 / 4) break
            total -= f.length(); f.delete()
        }
    }

    private fun replaceDurably(temp: File, destination: File): Boolean {
        if (!temp.isFile || temp.length() <= 0L) return false
        val atomic = android.util.AtomicFile(destination)
        var out: java.io.FileOutputStream? = null
        return try {
            out = atomic.startWrite()
            temp.inputStream().use { input -> input.copyTo(out) }
            atomic.finishWrite(out)
            true
        } catch (_: Exception) {
            if (out != null) atomic.failWrite(out)
            false
        }
    }

    private fun normalize(raw: String): String? {
        var u = raw.trim().replace(" ", "%20")
        if (u.startsWith("http://", true)) u = "https://" + u.substring(7)
        return if (u.startsWith("https://", true)) u else null
    }

    private fun fileFor(url: String): File? {
        val d = dir ?: return null
        val hash = java.security.MessageDigest.getInstance("SHA-256").digest(url.toByteArray()).joinToString("") { "%02x".format(it) }
        return File(d, hash)
    }

    fun peek(raw: String, maxPx: Int): Bitmap? = normalize(raw)?.let { memory.get("$maxPx|$it") }

    /** Memory hit, else a quick decode of the already-downloaded disk copy (never touches the network). */
    fun peekOrDisk(raw: String, maxPx: Int): Bitmap? {
        peek(raw, maxPx)?.let { return it }
        val url = normalize(raw) ?: return null
        val file = fileFor(url) ?: return null
        if (!file.exists() || file.length() == 0L) return null
        val bmp = decode(file, maxPx)
        if (bmp != null) memory.put("$maxPx|$url", bmp)
        return bmp
    }

    /** 1.0.176: ملف الصورة الأصلي في الذاكرة المؤقتة (يُنزَّل إن لم يكن موجودًا ويُتحقق أنه صورة) — لنسخ رابط خارجي إلى خدمة الصور. */
    suspend fun originalFile(raw: String): File? { val url = normalize(raw) ?: return null; load(url, 64) ?: return null; return fileFor(url)?.takeIf { it.exists() && it.length() > 0L } }
    suspend fun load(raw: String, maxPx: Int, fast: Boolean = false, background: Boolean = false, diskOnly: Boolean = false): Bitmap? {
        val url = normalize(raw) ?: return null
        val key = "$maxPx|$url"
        memory.get(key)?.let { return it }
        val file = fileFor(url) ?: return null
        val onDisk = file.exists() && file.length() > 0L
        if (!onDisk) {
            if (diskOnly) return null
            val last = failedAt[url]
            if (last != null && SystemClock.elapsedRealtime() - last < 20_000L) return null
        }
        return withContext(Dispatchers.IO) {
            if (!(file.exists() && file.length() > 0L)) {
                netGate.withPermit { ensureActive(); download(url, file, fast) }
            }
            suspend fun decodeNow(): Bitmap? = decodeGate.withPermit {
                ensureActive() // row scrolled away while waiting: skip the decode
                memory.get(key) ?: run {
                    val bmp = if (file.exists()) decode(file, maxPx) else null
                    if (bmp == null) { if (file.exists()) file.delete(); failedAt[url] = SystemClock.elapsedRealtime() }
                    else { file.setLastModified(System.currentTimeMillis()); memory.put(key, bmp); failedAt.remove(url) }
                    bmp
                }
            }
            if (background) warmGate.withPermit { yield(); decodeNow() } else decodeNow()
        }
    }

    /** Warms thumbnails in the background at the exact size rows use (THUMB_PX) so scrolling hits memory, never disk/network. */
    fun prefetch(urls: Collection<String>, maxPx: Int = THUMB_PX) {
        scope.launch {
            val unique = urls.asSequence().mapNotNull(::normalize).distinct().toList()
            // A) decode what is already on disk, one at a time, in list order
            for (url in unique.take(120)) load(url, maxPx, background = true, diskOnly = true)
            // B) download whatever is missing (bounded), decode lazily when a row needs it
            unique.map { url -> async(Dispatchers.IO) {
                val f = fileFor(url) ?: return@async
                if (!f.exists() || f.length() == 0L) netGate.withPermit { download(url, f) }
            } }.awaitAll()
            // C) check for changed images; a changed file replaces the cached copy and drops its memory entry
            for (url in unique) fileFor(url)?.let { f -> netGate.withPermit { revalidate(url, f) } }
        }
    }

    /** يتحقق مرة واحدة كل جلسة (وكل 6 ساعات) إن تغيّرت الصورة على الخادم؛ إن تغيّرت تُستبدل النسخة المحفوظة وتُفرَّغ ذاكرتها. */
    private fun revalidate(url: String, file: File) {
        if (!file.exists() || !validated.add(url)) return
        val meta = File(file.parentFile, file.name + ".meta")
        if (meta.exists() && System.currentTimeMillis() - meta.lastModified() < 6L * 3600_000L) return
        val tag = try { if (meta.exists()) meta.readText() else "" } catch (_: Exception) { "" }
        val parts = tag.split("\n")
        val etag = parts.getOrNull(0).orEmpty()
        val lastMod = parts.getOrNull(1).orEmpty()
        var c: HttpURLConnection? = null
        val tmp = File(file.parentFile, file.name + ".upd")
        try {
            c = URL(url).openConnection() as HttpURLConnection
            c.connectTimeout = 5000; c.readTimeout = 10000; c.instanceFollowRedirects = true
            c.setRequestProperty("Accept", "image/*"); c.setRequestProperty("User-Agent", "AndroidPlus/1.0")
            if (etag.isNotBlank()) c.setRequestProperty("If-None-Match", etag)
            if (lastMod.isNotBlank()) c.setRequestProperty("If-Modified-Since", lastMod)
            val code = c.responseCode
            if (code == 304) { meta.writeText(tag); return }
            if (code !in 200..299) return
            val newTag = (c.getHeaderField("ETag") ?: "") + "\n" + (c.getHeaderField("Last-Modified") ?: "")
            var total = 0L
            c.inputStream.use { input -> tmp.outputStream().use { out ->
                val buf = ByteArray(32 * 1024)
                while (true) { val n = input.read(buf); if (n < 0) break; total += n; if (total > 20L shl 20) throw java.io.IOException("too large"); out.write(buf, 0, n) }
            } }
            val unchanged = (etag.isNotBlank() || lastMod.isNotBlank()).not() && total == file.length()
            if (total > 0L && !unchanged && replaceDurably(tmp, file)) {
                memory.snapshot().keys.filter { it.endsWith("|$url") }.forEach { memory.remove(it) }
                failedAt.remove(url)
                meta.writeText(newTag)
            }
        } catch (_: Exception) {
        } finally { c?.disconnect(); if (tmp.exists()) tmp.delete() }
    }

    private fun download(url: String, file: File, fast: Boolean = false) {
        val lock = locks.computeIfAbsent(file.name) { Any() }
        synchronized(lock) {
            if (file.exists() && file.length() > 0L) return
            for (attempt in 0..(if (fast) 0 else 1)) {
                var c: HttpURLConnection? = null
                val tmp = File(file.parentFile, file.name + ".part")
                var retry = true
                try {
                    c = URL(url).openConnection() as HttpURLConnection
                    c.connectTimeout = if (fast) 4000 else 8000; c.readTimeout = if (fast) 8000 else 15000; c.instanceFollowRedirects = true
                    c.setRequestProperty("Accept", "image/*"); c.setRequestProperty("User-Agent", "AndroidPlus/1.0")
                    val code = c.responseCode
                    if (code in 200..299) {
                        var total = 0L
                        c.inputStream.use { input -> tmp.outputStream().use { out ->
                            val buf = ByteArray(32 * 1024)
                            while (true) { val n = input.read(buf); if (n < 0) break; total += n; if (total > 20L shl 20) throw java.io.IOException("too large"); out.write(buf, 0, n) }
                        } }
                        if (total > 0L && replaceDurably(tmp, file)) {
                            try { File(file.parentFile, file.name + ".meta").writeText((c.getHeaderField("ETag") ?: "") + "\n" + (c.getHeaderField("Last-Modified") ?: "")) } catch (_: Exception) {}
                            validated.add(url)
                            return
                        }
                    } else if (code in 400..499) retry = false
                } catch (_: Exception) {
                } finally { c?.disconnect(); if (tmp.exists()) tmp.delete() }
                if (!retry) return
                if (attempt == 0) try { Thread.sleep(400) } catch (_: InterruptedException) { return }
            }
        }
    }

    private fun decode(file: File, maxPx: Int): Bitmap? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) null else {
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= maxPx && bounds.outHeight / (sample * 2) >= maxPx) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, opts)
            if (decoded == null) null else {
                val degrees = try {
                    when (android.media.ExifInterface(file.absolutePath).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, 1)) {
                        6 -> 90f; 3 -> 180f; 8 -> 270f; else -> 0f
                    }
                } catch (_: Exception) { 0f }
                if (degrees == 0f) decoded else {
                    val m = android.graphics.Matrix().apply { postRotate(degrees) }
                    val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, m, true)
                    if (rotated !== decoded) decoded.recycle()
                    rotated
                }
            }
        }
    } catch (_: Throwable) { null }
}

/** Lets lazy lists tell thumbnails that a fling is in progress, so disk/network work waits until it settles. */
internal val LocalListScrolling = compositionLocalOf<(() -> Boolean)?> { null }

@Composable
internal fun RemoteThumb(url:String,modifier:Modifier=Modifier,contentScale:ContentScale=ContentScale.Crop,maxPx:Int=384,placeholder:Color=Color(0xFFE8EDF2)) {
    val clean=url.trim()
    var failed by remember(clean,maxPx){mutableStateOf(false)}
    val scrolling=LocalListScrolling.current
    val bitmap by produceState<Bitmap?>(ImageCache.peek(clean,maxPx),clean,maxPx) {
        if(value==null){
            val diskLocal=withContext(Dispatchers.IO) { ImageCache.peekOrDisk(clean,maxPx) }
            if(diskLocal!=null) value=diskLocal
            if(value==null){
                if(scrolling!=null) snapshotFlow{ scrolling() }.first{ !it }
                val loaded=ImageCache.load(clean,maxPx); failed=loaded==null; value=loaded
            }
        }
    }
    val shown=bitmap
    if(shown!=null) { val image=remember(shown){shown.asImageBitmap()}; Image(image,contentDescription=null,modifier=modifier,contentScale=contentScale) }
    else Box(modifier.background(placeholder),contentAlignment=Alignment.Center){
        Icon(if(failed)Icons.Default.ImageNotSupported else SvgIcons.Photo,null,tint=Color.Gray.copy(alpha=if(failed).9f else .45f),modifier=Modifier.size(26.dp))
    }
}

/*
 * 1.0.176: عارض الصور الموحّد لكل البرنامج — بدل الخلفية السوداء:
 *  خلفية المعيّنات المزخرفة + شريط علوي متدرّج بزخرفة DetailHeaderDecor بلون القسم المفتوح
 *  (أخضر للفحص، أزرق للسجل والمخزون…)، والصورة داخل برواز. تكبير بإصبعين أو بنقرتين، وتنزيل للصورة.
 */
@Composable internal fun PhotoViewerFrame(accent: Color, title: String, subtitle: String, text: (String, String) -> String, onDismiss: () -> Unit,
                                          actions: @Composable RowScope.() -> Unit = {}, content: @Composable BoxScope.() -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) { DialogNoticeHost();
        Box(Modifier.fillMaxSize()) {
            DiamondPatternBackground(dark = isDarkUi(), modifier = Modifier.matchParentSize())
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.linearGradient(listOf(androidx.compose.ui.graphics.lerp(accent, Color.White, .14f), accent, androidx.compose.ui.graphics.lerp(accent, Color.Black, .22f))))) {
                    DetailHeaderDecor(Modifier.matchParentSize())
                    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 10.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        PhotoHeaderAction(SvgIcons.Close, text("إغلاق", "Close"), onClick = onDismiss)
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (subtitle.isNotBlank()) Text(subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = .88f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth().navigationBarsPadding().padding(12.dp), content = content)
            }
        }
    }
}

@Composable internal fun PhotoHeaderAction(icon: ImageVector, description: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = if (enabled) .2f else .08f)).border(1.dp, Color.White.copy(alpha = .3f), CircleShape)
        .clickable(enabled = enabled) { uiTick(); onClick() }, contentAlignment = Alignment.Center) {
        Icon(icon, description, tint = Color.White.copy(alpha = if (enabled) 1f else .45f), modifier = Modifier.size(19.dp))
    }
}

/** صورة داخل برواز مع تكبير: إصبعان للتكبير والتحريك، ونقرتان للتكبير/الإرجاع. إصبع واحد بلا تكبير يترك التمرير للصفحات. */
@Composable internal fun ZoomablePhoto(url: String, accent: Color, onZoomed: (Boolean) -> Unit) {
    var zoom by remember(url) { mutableFloatStateOf(1f) }
    var pan by remember(url) { mutableStateOf(Offset.Zero) }
    fun setZoom(z: Float) { zoom = z.coerceIn(1f, 5f); if (zoom <= 1f) pan = Offset.Zero; onZoomed(zoom > 1f) }
    val frame = RoundedCornerShape(20.dp)
    Box(Modifier.fillMaxSize().shadow(8.dp, frame, ambientColor = accent.copy(alpha = .25f), spotColor = accent.copy(alpha = .3f)).clip(frame)
        .background(MaterialTheme.colorScheme.surface).border(2.dp, accent.copy(alpha = .35f), frame).padding(6.dp).clip(RoundedCornerShape(15.dp)).clipToBounds()
        .pointerInput(url) { detectTapGestures(onDoubleTap = { setZoom(if (zoom > 1f) 1f else 2.5f) }) }
        .pointerInput(url) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                do {
                    val event = awaitPointerEvent()
                    if (event.changes.count { it.pressed } > 1 || zoom > 1f) {
                        setZoom(zoom * event.calculateZoom())
                        if (zoom > 1f) pan += event.calculatePan()
                        event.changes.forEach { if (it.positionChanged()) it.consume() }
                    }
                } while (event.changes.any { it.pressed })
            }
        }, contentAlignment = Alignment.Center) {
        HandoverThumb(url, Modifier.fillMaxSize().graphicsLayer(scaleX = zoom, scaleY = zoom, translationX = pan.x, translationY = pan.y), ContentScale.Fit, maxPx = 2048)
    }
}

@Composable internal fun ProjectPhotoViewer(urls: List<String>, startIndex: Int, text: (String, String) -> String, accent: Color, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val pager = rememberPagerState(initialPage = startIndex.coerceIn(0, (urls.size - 1).coerceAtLeast(0))) { urls.size }
    var zoomed by remember { mutableStateOf(false) }
    val current = urls.getOrNull(pager.currentPage).orEmpty()
    PhotoViewerFrame(accent, text("عرض الصورة", "Photo"), if (urls.size > 1) "${pager.currentPage + 1} / ${urls.size}" else text("كبّر بإصبعين أو انقر مرتين", "Pinch or double-tap to zoom"), text, onDismiss,
        actions = {
            PhotoHeaderAction(SvgIcons.Download, text("تنزيل الصورة", "Download photo"), enabled = current.startsWith("https://")) {
                try { downloadImageUrl(ctx, current, "النظام المتكامل-مخزن وصيانة"); showAppToast(text("جارٍ تنزيل الصورة إلى «التنزيلات»", "Downloading the photo to Downloads"), ToastKind.UPLOAD) }
                catch (e: Exception) { showAppToast(e.localizedMessage ?: text("تعذر تنزيل الصورة", "Couldn't download the photo")) }
            }
        }) {
        HorizontalPager(pager, Modifier.fillMaxSize(), userScrollEnabled = !zoomed, pageSpacing = 12.dp, key = { "${it}-${urls[it]}" }) { page ->
            ZoomablePhoto(urls[page], accent) { z -> if (page == pager.currentPage) zoomed = z }
        }
    }
}

/** عارض صور بملء الشاشة مع تمرير بين الصور (السجل والموظفين) — يستخدم العارض الموحّد. */
@Composable
internal fun PhotoViewerDialog(urls:List<String>,startIndex:Int,text:(String,String)->String,onDismiss:()->Unit) = ProjectPhotoViewer(urls, startIndex, text, SectionRecord, onDismiss)

@Composable
internal fun ImagePreviewDialog(item:Item,text:(String,String)->String,onDismiss:()->Unit,onShare:(String)->Unit,onDownload:(Item)->Unit,onCopy:(Item)->Unit) {
    // صورة صنف المخزون: نفس إطار العارض الموحّد بلون المخزون، مع الكمية والمشاركة والتنزيل ونسخ الاسم.
    var cropped by remember(item.image){mutableStateOf(false)}
    var zoom by remember(item.image){mutableFloatStateOf(1f)}
    var pan by remember(item.image){mutableStateOf(Offset.Zero)}
    val transformState=rememberTransformableState{zoomChange,panChange,_ -> zoom=(zoom*zoomChange).coerceIn(1f,5f);pan=if(zoom<=1f)Offset.Zero else pan+panChange}
    PhotoViewerFrame(BlueDeep, item.ar.ifBlank{item.en}, if(item.en.isNotBlank()&&item.ar.isNotBlank()) item.en else "", text, onDismiss,
        actions={ Surface(color=Color.White.copy(alpha=.2f),shape=CircleShape){Text(text("الكمية ${item.qty}","Qty ${item.qty}"),Modifier.padding(horizontal=10.dp,vertical=6.dp),color=Color.White,fontWeight=FontWeight.Bold,fontSize=12.sp)} }) {
        Column(Modifier.fillMaxSize()) {
            val frame=RoundedCornerShape(20.dp)
            Box(Modifier.weight(1f).fillMaxWidth().shadow(8.dp,frame).clip(frame).background(MaterialTheme.colorScheme.surface).border(2.dp,BlueDeep.copy(alpha=.3f),frame).padding(6.dp).clip(RoundedCornerShape(15.dp))
                .pointerInput(item.image){detectTapGestures(onTap={cropped=!cropped},onDoubleTap={if(zoom>1f){zoom=1f;pan=Offset.Zero}else zoom=2f})}.transformable(transformState),contentAlignment=Alignment.Center) {
                if(item.image.startsWith("http",true)) RemoteThumb(item.image,Modifier.fillMaxSize().graphicsLayer(scaleX=zoom,scaleY=zoom,translationX=pan.x,translationY=pan.y),if(cropped)ContentScale.Crop else ContentScale.Fit,maxPx=2048,placeholder=MaterialTheme.colorScheme.surface)
                else Column(horizontalAlignment=Alignment.CenterHorizontally){Icon(Icons.Default.ImageNotSupported,null,tint=Muted,modifier=Modifier.size(42.dp));Text(text("لا توجد صورة صالحة لهذا الصنف","No usable image for this item"),color=Muted,fontSize=12.sp)}
            }
            Text(text("كبّر بإصبعين، وانقر مرتين للتكبير؛ اضغط للتبديل بين الملاءمة والقص","Pinch or double-tap to zoom; tap to switch fit/crop"),Modifier.align(Alignment.CenterHorizontally).padding(top=7.dp),color=Muted,fontSize=10.sp)
            Surface(Modifier.fillMaxWidth().padding(top=8.dp),shape=RoundedCornerShape(16.dp),color=MaterialTheme.colorScheme.surface.copy(alpha=.97f),shadowElevation=2.dp){
                Row(Modifier.padding(horizontal=6.dp,vertical=2.dp),horizontalArrangement=Arrangement.spacedBy(2.dp),verticalAlignment=Alignment.CenterVertically){
                    TextButton(onClick={onShare(text("${item.ar} · ${item.image}","${item.ar} · ${item.image}"))},enabled=item.image.isNotBlank()){Icon(SvgIcons.Share,null,tint=BlueDeep);Spacer(Modifier.width(4.dp));Text(text("مشاركة","Share"),color=BlueDeep)}
                    TextButton(onClick={onDownload(item)},enabled=item.image.startsWith("https://")){Icon(SvgIcons.Download,null,tint=BlueDeep);Spacer(Modifier.width(4.dp));Text(text("تنزيل","Download"),color=BlueDeep)}
                    TextButton(onClick={onCopy(item)}){Icon(Icons.Default.ContentCopy,null,tint=BlueDeep);Spacer(Modifier.width(4.dp));Text(text("نسخ الاسم","Copy name"),color=BlueDeep)}
                }
            }
        }
    }
}

/** تنزيل صورة https إلى «التنزيلات» عبر مدير التنزيلات (بإشعار عند الاكتمال). */
internal fun downloadImageUrl(context:Context,url:String,title:String):Long {
    val uri=Uri.parse(url)
    require(uri.scheme=="https") { tr("رابط الصورة غير صالح","Invalid image link") }
    val name=title.ifBlank { "image" }.replace(Regex("[^\\p{L}\\p{N}_-]"),"_").take(40)+"-"+java.text.SimpleDateFormat("yyyyMMdd-HHmmss",Locale.US).format(Date())+".jpg"
    val request=DownloadManager.Request(uri)
        .setTitle(title.ifBlank{"النظام المتكامل-مخزن وصيانة"})
        .setDescription("النظام المتكامل-مخزن وصيانة")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
    if(Build.VERSION.SDK_INT>=29) request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,name)
    else request.setDestinationInExternalFilesDir(context,Environment.DIRECTORY_DOWNLOADS,name)
    return (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
}

internal fun downloadImage(context:Context,item:Item):Long = downloadImageUrl(context,item.image,item.ar.ifBlank{item.en}.ifBlank{"inventory-image"})
