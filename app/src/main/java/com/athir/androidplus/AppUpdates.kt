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

// فحص التحديثات (version.json) ومقارنة الإصدارات.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

internal const val INVENTORY_UPDATE_MANIFEST_URL = "https://raw.githubusercontent.com/alhwas/app-updates/main/inventory/version.json"
internal const val INVENTORY_RELEASE_HOST = "github.com"
internal const val INVENTORY_RELEASE_PATH = "/releases/download/"

internal data class InventoryUpdateManifest(val version: String, val downloadLink: String)

/**
 * 1.0.176: «ما الجديد» اختياري في version.json — يظهر في نافذة التحديث قبل التنزيل:
 *   "notes": ["سطر", "سطر"]  أو نص بأسطر،  و"notes_en" بالإنجليزية (اختياري؛ وإلا تُعرض العربية).
 * حتى 6 أسطر، كل سطر 140 حرفًا. النسخ القديمة تتجاهل الحقلين.
 */
internal object InventoryUpdateNotes {
    var ar by androidx.compose.runtime.mutableStateOf<List<String>>(emptyList())
    var en by androidx.compose.runtime.mutableStateOf<List<String>>(emptyList())
    fun lines(english: Boolean): List<String> = if (english && en.isNotEmpty()) en else ar
}
internal fun parseUpdateNotes(json: JSONObject, key: String): List<String> {
    val raw = json.opt(key) ?: return emptyList()
    val items = when (raw) {
        is org.json.JSONArray -> (0 until raw.length()).map { raw.optString(it) }
        is String -> raw.split('\n')
        else -> emptyList()
    }
    return items.map { it.trim().trimStart('-', '•', '*', ' ').trim() }.filter { it.isNotBlank() }.map { it.take(140) }.take(6)
}

/** Numeric dot-separated comparison: 1.0.10 is newer than 1.0.9. */
internal fun compareInventoryVersions(left: String, right: String): Int {
    val versionPattern = Regex("^\\d+(?:\\.\\d+){1,3}$")
    require(versionPattern.matches(left) && versionPattern.matches(right)) { tr("صيغة رقم الإصدار غير صالحة","Invalid version number format") }
    val a = left.split('.').map { it.toBigInteger() }
    val b = right.split('.').map { it.toBigInteger() }
    for (i in 0 until maxOf(a.size, b.size)) {
        val av = a.getOrElse(i) { java.math.BigInteger.ZERO }
        val bv = b.getOrElse(i) { java.math.BigInteger.ZERO }
        val result = av.compareTo(bv)
        if (result != 0) return result
    }
    return 0
}

internal fun fetchInventoryUpdateManifest(): InventoryUpdateManifest {
    val connection = (URL(INVENTORY_UPDATE_MANIFEST_URL).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 12_000
        readTimeout = 12_000
        setRequestProperty("Accept", "application/json")
        setRequestProperty("Cache-Control", "no-cache")
    }
    try {
        val code = connection.responseCode
        if (code !in 200..299) throw java.io.IOException(tr("تعذر فحص التحديثات (HTTP $code)","Couldn't check for updates (HTTP $code)"))
        val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText().take(32_768) }
        val json = JSONObject(body)
        val version = json.optString("version").trim()
        val link = json.optString("downloadLink").trim()
        require(Regex("^\\d+(?:\\.\\d+){1,3}$").matches(version)) { tr("رقم الإصدار في version.json غير صالح","Invalid version in version.json") }
        val uri = Uri.parse(link)
        require(uri.scheme == "https" && uri.host == INVENTORY_RELEASE_HOST && uri.path.orEmpty().contains(INVENTORY_RELEASE_PATH) && uri.path.orEmpty().endsWith(".apk", true)) {
            tr("رابط التحديث يجب أن يكون ملف APK على GitHub Releases","The update link must be an APK on GitHub Releases")
        }
        InventoryUpdateNotes.ar = parseUpdateNotes(json, "notes"); InventoryUpdateNotes.en = parseUpdateNotes(json, "notes_en")
        return InventoryUpdateManifest(version, link)
    } finally { connection.disconnect() }
}
