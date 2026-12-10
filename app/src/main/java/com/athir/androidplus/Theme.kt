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

// الألوان، الأيقونات (SvgIcons)، الخلفية، وإعدادات الحركة.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

/** أيقونات SVG مرسومة من مسارات (viewBox 24×24، خط 2): تتلوّن مع tint وتبقى حادة بأي حجم. */
internal object SvgIcons {
    private fun icon(name: String, vararg paths: String): androidx.compose.ui.graphics.vector.ImageVector {
        val b = androidx.compose.ui.graphics.vector.ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        paths.forEach { d ->
            try {
                b.addPath(
                    pathData = androidx.compose.ui.graphics.vector.PathParser().parsePathString(d).toNodes(),
                    stroke = androidx.compose.ui.graphics.SolidColor(Color.Black),
                    strokeLineWidth = 2f,
                    strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round,
                    strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round
                )
            } catch (_: Throwable) {}
        }
        return b.build()
    }
    val Inventory by lazy { icon("inventory", "M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z", "M3.27 6.96L12 12.01l8.73-5.05", "M12 22.08V12") }
    val Wrench by lazy { icon("wrench", "M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z") }
    val Share by lazy { icon("share", "M4 12v8a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-8", "M16 6l-4-4-4 4", "M12 2v13") }
    val Download by lazy { icon("download", "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4", "M7 10l5 5 5-5", "M12 15V3") }
    val Print by lazy { icon("print", "M6 9V2h12v7", "M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2", "M6 14h12v8H6z") }
    val Photo by lazy { icon("photo", "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z", "M8.5 7a1.5 1.5 0 1 0 0 3 1.5 1.5 0 0 0 0-3z", "M21 15l-5-5L5 21") }
    val Table by lazy { icon("table", "M3 5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z", "M3 9h18", "M3 15h18", "M9 3v18") }
    val Cloud by lazy { icon("cloud", "M16 16l-4-4-4 4", "M12 12v9", "M20.39 18.39A5 5 0 0 0 18 9h-1.26A8 8 0 1 0 3 16.3") }
    val Chat by lazy { icon("chat", "M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z") }
    val Moon by lazy { icon("moon", "M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z") }
    val Volume by lazy { icon("volume", "M11 5L6 9H2v6h4l5 4V5z", "M15.54 8.46a5 5 0 0 1 0 7.07", "M19.07 4.93a10 10 0 0 1 0 14.14") }
    val VolumeMute by lazy { icon("volume_mute", "M11 5L6 9H2v6h4l5 4V5z", "M23 9l-6 6", "M17 9l6 6") }
    val Sliders by lazy { icon("sliders", "M4 21v-7", "M4 10V3", "M12 21v-9", "M12 8V3", "M20 21v-5", "M20 12V3", "M1 14h6", "M9 8h6", "M17 16h6") }
    val Shield by lazy { icon("shield", "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z") }
    val Info by lazy { icon("info", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z", "M12 16v-4", "M12 8h.01") }
    // 1.0.168: أيقونة دليل الاستخدام — كتاب مفتوح عليه علامة استفهام.
    val Guide by lazy { icon("guide", "M2 5.5C4.6 4.2 7.6 4.2 12 6c4.4-1.8 7.4-1.8 10-.5V19c-2.6-1.3-5.6-1.3-10 .5-4.4-1.8-7.4-1.8-10-.5z", "M12 6v13.5", "M15.3 9.3a1.7 1.7 0 1 1 2.4 1.6c-.5.3-.8.7-.8 1.2", "M16.9 14.6h.01") }
    val History by lazy { icon("history", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z", "M12 6v6l4 2") }
    val Megaphone by lazy { icon("megaphone", "M3 11l18-5v12l-18-5z", "M11.6 16.8a3 3 0 1 1-5.8-1.6", "M3 11v2") }
    val Chart by lazy { icon("chart", "M18 20V10", "M12 20V4", "M6 20v-6") }
    val Home by lazy { icon("home", "M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z", "M9 22V12h6v10") }
    val Users by lazy { icon("users", "M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2", "M9 3a4 4 0 1 0 0 8 4 4 0 0 0 0-8z", "M23 21v-2a4 4 0 0 0-3-3.87", "M16 3.13a4 4 0 0 1 0 7.75") }
    val Logout by lazy { icon("logout", "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4", "M16 17l5-5-5-5", "M21 12H9") }
    val Scan by lazy { icon("scan", "M3 7V5a2 2 0 0 1 2-2h2", "M17 3h2a2 2 0 0 1 2 2v2", "M21 17v2a2 2 0 0 1-2 2h-2", "M7 21H5a2 2 0 0 1-2-2v-2", "M7 12h10") }
    val Search by lazy { icon("search", "M11 3a8 8 0 1 0 0 16 8 8 0 0 0 0-16z", "M21 21l-4.35-4.35") }
    val AddCircle by lazy { icon("add_circle", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z", "M12 8v8", "M8 12h8") }
    val Plus by lazy { icon("plus", "M12 5v14", "M5 12h14") }
    val Trash by lazy { icon("trash", "M3 6h18", "M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6", "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2", "M10 11v6", "M14 11v6") }
    val Edit by lazy { icon("edit", "M12 20h9", "M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4z") }
    val Palette by lazy { icon("palette", "M12 2a10 10 0 1 0 0 20c1.1 0 2-.9 2-2 0-.5-.2-1-.5-1.3-.3-.4-.5-.8-.5-1.3 0-1.1.9-2 2-2h2.4a5 5 0 0 0 5-5C22 6 17.5 2 12 2z", "M7.5 11.5h.01", "M12 7.5h.01", "M16.5 11.5h.01") }
    val Checklist by lazy { icon("checklist", "M10 6h11", "M10 12h11", "M10 18h11", "M3 6l1.5 1.5L6.5 4.5", "M3 12l1.5 1.5L6.5 10.5", "M3 18l1.5 1.5L6.5 16.5") }
    val Clipboard by lazy { icon("clipboard", "M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2", "M9 2h6v4H9z", "M9 12h6", "M9 16h4") }
    val Person by lazy { icon("person", "M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2", "M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z") }
    val Excavator by lazy { icon("excavator", "M3 20h21", "M5 16h14a2 2 0 0 1 2 2v1a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1v-1a2 2 0 0 1 2-2z", "M8 18h.01", "M12 18h.01", "M16 18h.01", "M6 16v-6h9v6", "M8 13h5", "M15 10l4-5", "M19 5l2 3-3 2-1-3z") }
    val Star by lazy { icon("star", "M12 2l2.9 6.26 6.6.57-5 4.4 1.5 6.47L12 16.9 5.99 19.7l1.5-6.47-5-4.4 6.6-.57z") }
    val Document by lazy { icon("document", "M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z", "M14 2v6h6", "M9 13h6", "M9 17h4") }
    val Check by lazy { icon("check", "M20 6L9 17l-5-5") }
    // 1.0.147: أيقونات الإعدادات والإشعارات — نفس نمط الخط (2px، أطراف دائرية) لكل خيار.
    val Bell by lazy { icon("bell", "M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9", "M13.73 21a2 2 0 0 1-3.46 0") }
    val Calendar by lazy { icon("calendar", "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z", "M16 2v4", "M8 2v4", "M3 10h18", "M8 14h.01", "M12 14h.01", "M16 14h.01", "M8 18h.01") }
    val Sun by lazy { icon("sun", "M12 7a5 5 0 1 0 0 10 5 5 0 0 0 0-10z", "M12 1v2", "M12 21v2", "M4.22 4.22l1.42 1.42", "M18.36 18.36l1.42 1.42", "M1 12h2", "M21 12h2", "M4.22 19.78l1.42-1.42", "M18.36 5.64l1.42-1.42") }
    val Clock by lazy { icon("clock", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z", "M12 6v6l4 2", "M12 2v2") }
    val Handover by lazy { icon("handover", "M17 1l4 4-4 4", "M3 11V9a4 4 0 0 1 4-4h14", "M7 23l-4-4 4-4", "M21 13v2a4 4 0 0 1-4 4H3") }
    val Gear by lazy { icon("gear", "M12 2l8.66 5v10L12 22l-8.66-5V7z", "M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z") }
    val Refresh by lazy { icon("refresh", "M23 4v6h-6", "M1 20v-6h6", "M3.51 9a9 9 0 0 1 14.85-3.36L23 10", "M1 14l4.64 4.36A9 9 0 0 0 20.49 15") }
    val Globe by lazy { icon("globe", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z", "M2 12h20", "M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z") }
    val TextSize by lazy { icon("text_size", "M4 7V4h16v3", "M9 20h6", "M12 4v16") }
    val Font by lazy { icon("font", "M4 20l6-16h4l6 16", "M7 14h10") }
    val Vibrate by lazy { icon("vibrate", "M8 3h8a1 1 0 0 1 1 1v16a1 1 0 0 1-1 1H8a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1z", "M3 8v8", "M21 8v8", "M11 18h2") }
    val Motion by lazy { icon("motion", "M9.59 4.59A2 2 0 1 1 11 8H2", "M12.59 19.41A2 2 0 1 0 14 16H2", "M17.73 7.73A2.5 2.5 0 1 1 19.5 12H2") }
    val Restore by lazy { icon("restore", "M1 4v6h6", "M3.51 15a9 9 0 1 0 2.13-9.36L1 10") }
    val Database by lazy { icon("database", "M12 2c4.97 0 9 1.34 9 3s-4.03 3-9 3-9-1.34-9-3 4.03-3 9-3z", "M21 12c0 1.66-4 3-9 3s-9-1.34-9-3", "M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5") }
    val Bug by lazy { icon("bug", "M9 7.13v-1a3 3 0 1 1 6 0v1", "M12 20c-3.3 0-6-2.7-6-6v-3a4 4 0 0 1 4-4h4a4 4 0 0 1 4 4v3c0 3.3-2.7 6-6 6z", "M12 20v-9", "M6 13H2", "M22 13h-4", "M6.53 9C4.6 8.8 3 7.1 3 5", "M20.97 5c0 2.1-1.6 3.8-3.5 4", "M3 21c0-2.1 1.7-3.9 3.8-4", "M17.2 17c2.1.1 3.8 1.9 3.8 4") }
    val Eye by lazy { icon("eye", "M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z", "M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z") }
    val EyeOff by lazy { icon("eye_off", "M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94", "M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19", "M14.12 14.12a3 3 0 1 1-4.24-4.24", "M1 1l22 22") }
    // 1.0.176: أيقونات قسم الفحص والنوافذ الموحّدة — نفس نمط الخط (2px، أطراف دائرية).
    val Layers by lazy { icon("layers", "M12 2L2 7l10 5 10-5-10-5z", "M2 17l10 5 10-5", "M2 12l10 5 10-5") }
    val UserPlus by lazy { icon("user-plus", "M16 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2", "M8.5 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z", "M20 8v6", "M23 11h-6") }
    val Badge by lazy { icon("badge", "M4 4h16a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z", "M9 13a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5z", "M5.5 17a3.5 3.5 0 0 1 7 0", "M15 9h4", "M15 13h4") }
    val Block by lazy { icon("block", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z", "M4.93 4.93l14.14 14.14") }
    val Alert by lazy { icon("alert", "M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z", "M12 9v4", "M12 17h.01") }
    val Close by lazy { icon("close", "M18 6L6 18", "M6 6l12 12") }
    val ChevronDown by lazy { icon("chevron-down", "M6 9l6 6 6-6") }
    val ChevronUp by lazy { icon("chevron-up", "M18 15l-6-6-6 6") }
    val ChevronLeft by lazy { icon("chevron-left", "M15 18l-6-6 6-6") }
    val ChevronRight by lazy { icon("chevron-right", "M9 18l6-6-6-6") }
    val ArrowUp by lazy { icon("arrow-up", "M12 19V5", "M5 12l7-7 7 7") }
    val ArrowDown by lazy { icon("arrow-down", "M12 5v14", "M19 12l-7 7-7-7") }
    val Save by lazy { icon("save", "M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z", "M17 21v-8H7v8", "M7 3v5h8") }
    val Camera by lazy { icon("camera", "M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z", "M12 17a4 4 0 1 0 0-8 4 4 0 0 0 0 8z") }
    val Link by lazy { icon("link", "M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71", "M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71") }
    val CheckCircle by lazy { icon("check-circle", "M22 11.08V12a10 10 0 1 1-5.93-9.14", "M22 4L12 14.01l-3-3") }
    val Hourglass by lazy { icon("hourglass", "M6 2h12", "M6 22h12", "M6 2v4l6 6-6 6v4", "M18 2v4l-6 6 6 6v4") }
    val CheckDouble by lazy { icon("check-double", "M2 13l4 4 8-9", "M10 15l2 2 9-10") }
    val Send by lazy { icon("send", "M22 2L11 13", "M22 2l-7 20-4-9-9-4z") }
    val Settings by lazy { icon("settings", "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z", "M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z") }
}

internal fun sectionAccent(page:String):Color = when(page) {
    "maintenance" -> TealPrimary
    "settings" -> Color(0xFF7652B5)
    "inventory_insights" -> Color(0xFF9A5B16)
    "accounts" -> Color(0xFF7652B5)
    "admin_dashboard" -> Color(0xFF8B4A89)
    "inventory_more" -> Color(0xFF167C9A)
    "inventory" -> BlueDeep
    else -> BlueDeep
}

@Composable internal fun DiamondPatternBackground(dark:Boolean,modifier:Modifier=Modifier) {
    Canvas(modifier) {
        drawRect(if(dark) Color(0xFF111A20) else Color(0xFFF3F6F4))
        drawDiamondGrid(if(dark) Color(0xFF91A5AD).copy(alpha=.22f) else Color(0xFFCBD5D2).copy(alpha=.72f),46.dp.toPx())
    }
}


/** 1.0.166: زخرفة رؤوس نوافذ التفاصيل في الصيانة (السجل، أمر العمل، الأصل، التسليم) — مكان واحد:
 *  شبكة معيّنات بيضاء خفيفة، توهج دائري في الزاوية، حلقتان، وموجة فاتحة على حافة الرأس السفلية. */
@Composable internal fun DetailHeaderDecor(modifier:Modifier=Modifier) {
    Canvas(modifier) {
        val w=size.width; val h=size.height
        drawDiamondGrid(Color.White.copy(alpha=.13f),22.dp.toPx())
        val glow=Offset(w*.88f,-h*.1f)
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha=.30f),Color.Transparent),center=glow,radius=h*1.25f),radius=h*1.25f,center=glow)
        val ring=Offset(w*.06f,h*1.02f)
        drawCircle(Color.White.copy(alpha=.12f),radius=h*.48f,center=ring,style=Stroke(1.4.dp.toPx()))
        drawCircle(Color.White.copy(alpha=.08f),radius=h*.78f,center=ring,style=Stroke(1.dp.toPx()))
        val amp=6.dp.toPx()
        val crest=Path().apply{ moveTo(0f,h-amp*1.7f); cubicTo(w*.22f,h-amp*3.1f,w*.48f,h-amp*.2f,w*.72f,h-amp*1.9f); cubicTo(w*.86f,h-amp*2.9f,w*.94f,h-amp*1.3f,w,h-amp*1.9f) }
        val band=Path().apply{ addPath(crest); lineTo(w,h); lineTo(0f,h); close() }
        drawPath(band,Color.White.copy(alpha=.14f))
        drawPath(crest,Color.White.copy(alpha=.45f),style=Stroke(1.2.dp.toPx()))
    }
}

/** رسم شبكة المعيّنات (خارجي + داخلي) — مكان واحد تستخدمه الخلفية والزخرفة. */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDiamondGrid(stroke:Color,pitch:Float) {
    val outer=pitch*.43f
    val inner=pitch*.28f
    var y=-pitch
    while(y<=size.height+pitch) {
        var x=-pitch
        while(x<=size.width+pitch) {
            fun diamond(radius:Float):Path=Path().apply {
                moveTo(x,y-radius);lineTo(x+radius,y);lineTo(x,y+radius);lineTo(x-radius,y);close()
            }
            drawPath(diamond(outer),stroke,style=Stroke(width=1.05.dp.toPx()))
            drawPath(diamond(inner),stroke.copy(alpha=stroke.alpha*.78f),style=Stroke(width=.85.dp.toPx()))
            x+=pitch
        }
        y+=pitch
    }
}

internal val Navy = Color(0xFF0F172A)
internal val Blue = Color(0xFF3B82F6)       // reference --primary
internal val BlueDeep = Color(0xFF1E40AF)   // reference --primary-dark
internal val Teal = Color(0xFF24917B)       // reference maintenance accent-2 (readable on light and dark)
internal val Cyan = Color(0xFF06B6D4)       // reference --accent
internal val Success = Color(0xFF10B981)
internal val Warning = Color(0xFFF59E0B)
internal val Danger = Color(0xFFEF4444)
internal val Canvas = Color(0xFFF0F7FE)
internal val Ink = Color(0xFF1A202C)
internal val Muted = Color(0xFF64748B)
internal val Hairline = Color(0xFFE2E8F0)
internal val SoftBlue = Color(0xFFEAF2FF)
internal val SoftGreen = Color(0xFFE8F5F0)
internal val TealDeep = Color(0xFF104B42)    // reference maintenance header gradient start
internal val TealMid = Color(0xFF1D8D80)     // reference maintenance header gradient end
internal val TealPrimary = Color(0xFF197260) // reference maintenance --primary
internal val Emerald = Color(0xFF10B981)     // reference selection-screen maintenance icon
internal val DarkBg = Color(0xFF0F172A)      // reference dark mode slate
internal val DarkSurface = Color(0xFF1E293B)
@Composable internal fun isDarkUi():Boolean = MaterialTheme.colorScheme.background == DarkBg
@Composable internal fun dialogSurface():Color = if (isDarkUi()) DarkSurface else Color(0xFFF7FAFE)
@Composable internal fun formCardSurface():Color = if (isDarkUi()) MaterialTheme.colorScheme.surfaceVariant else Color.White
internal val RefEase = CubicBezierEasing(.2f, .8f, .2f, 1f) // reference --transition-* easing
internal val LocalReduceMotion = compositionLocalOf { false }

/** تكبير واضح للخطوط داخل قسمي المخزون والصيانة (يضرب في مقياس خط النظام مع سقف). */
@Composable internal fun SectionFontBoost(scale:Float, content:@Composable () -> Unit) {
    val d = LocalDensity.current
    val dens = remember(d.density, d.fontScale, scale) { Density(d.density, (d.fontScale * scale).coerceAtMost(1.7f)) }
    CompositionLocalProvider(LocalDensity provides dens) { content() }
}

// ───── 1.0.109: الخطوط الرسمية بحسب لغة الواجهة وحجم النص ─────
// الخطوط مجانية برخصة SIL OFL، وتُنزَّل أثناء البناء إلى app/src/main/assets/fonts.
// إن لم توجد ملفاتها يُخفى الخيار ويستمر خط النظام — لا يتعطل شيء.
internal data class AppFontOption(
    val key: String,
    val language: String, // "ar", "en", or "both"
    val ar: String,
    val en: String,
    val hintAr: String,
    val hintEn: String,
    val sampleAr: String,
    val sampleEn: String,
    val files: List<Pair<String, androidx.compose.ui.text.font.FontWeight>>
)
internal val AppFontOptions = listOf(
    AppFontOption("system", "both", "خط النظام", "System font", "الخط الافتراضي للهاتف", "Your phone's default", "معاينة الخط العربي ١٢٣", "English font preview 123", emptyList()),
    AppFontOption("plex", "ar", "IBM Plex عربي", "IBM Plex Sans Arabic", "رسمي حديث وواضح — شائع في المنصات الحكومية", "Modern and clear — common in government platforms", "نظام إدارة المخزون والصيانة ١٢٣", "Inventory & maintenance 123", listOf(
        "IBMPlexSansArabic-Regular.ttf" to androidx.compose.ui.text.font.FontWeight.Normal,
        "IBMPlexSansArabic-Medium.ttf" to androidx.compose.ui.text.font.FontWeight.Medium,
        "IBMPlexSansArabic-SemiBold.ttf" to androidx.compose.ui.text.font.FontWeight.SemiBold,
        "IBMPlexSansArabic-Bold.ttf" to androidx.compose.ui.text.font.FontWeight.Bold,
        "IBMPlexSansArabic-Bold.ttf" to androidx.compose.ui.text.font.FontWeight.ExtraBold)),
    AppFontOption("amiri", "ar", "أميري", "Amiri", "نسخ كلاسيكي للمراسلات والخطابات الرسمية", "Classic Naskh for formal letters", "نظام إدارة المخزون والصيانة ١٢٣", "Inventory & maintenance 123", listOf(
        "Amiri-Regular.ttf" to androidx.compose.ui.text.font.FontWeight.Normal,
        "Amiri-Bold.ttf" to androidx.compose.ui.text.font.FontWeight.Bold,
        "Amiri-Bold.ttf" to androidx.compose.ui.text.font.FontWeight.ExtraBold)),
    AppFontOption("cairo", "ar", "كايرو", "Cairo", "كوفي هندسي عصري بملامح واضحة", "Contemporary geometric Arabic with a Kufic feel", "نظام إدارة المخزون والصيانة ١٢٣", "Inventory & maintenance 123", listOf(
        "Cairo-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Normal,
        "Cairo-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Medium,
        "Cairo-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.SemiBold,
        "Cairo-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Bold,
        "Cairo-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.ExtraBold)),
    AppFontOption("noto_naskh", "ar", "نوتو نسخ عربي", "Noto Naskh Arabic", "نسخ متوازن وأنيق للقراءة الطويلة", "Elegant, balanced Naskh for longer reading", "نظام إدارة المخزون والصيانة ١٢٣", "Inventory & maintenance 123", listOf(
        "NotoNaskhArabic-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Normal,
        "NotoNaskhArabic-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Medium,
        "NotoNaskhArabic-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.SemiBold,
        "NotoNaskhArabic-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Bold,
        "NotoNaskhArabic-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.ExtraBold)),
    AppFontOption("tajawal", "ar", "تجوال", "Tajawal", "عصري نظيف وخفيف للواجهات اليومية", "Clean, contemporary Arabic for everyday interfaces", "نظام إدارة المخزون والصيانة ١٢٣", "Inventory & maintenance 123", listOf(
        "Tajawal-Regular.ttf" to androidx.compose.ui.text.font.FontWeight.Normal,
        "Tajawal-Medium.ttf" to androidx.compose.ui.text.font.FontWeight.Medium,
        "Tajawal-Bold.ttf" to androidx.compose.ui.text.font.FontWeight.SemiBold,
        "Tajawal-Bold.ttf" to androidx.compose.ui.text.font.FontWeight.Bold,
        "Tajawal-ExtraBold.ttf" to androidx.compose.ui.text.font.FontWeight.ExtraBold)),
    AppFontOption("plex_en", "en", "آي بي إم بلكس", "IBM Plex Sans", "رسمي حديث وواضح للواجهات", "Modern, clear type for professional interfaces", "معاينة الخط العربي ١٢٣", "Inventory & maintenance 123", listOf(
        "IBMPlexSans-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Normal,
        "IBMPlexSans-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Medium,
        "IBMPlexSans-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.SemiBold,
        "IBMPlexSans-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Bold,
        "IBMPlexSans-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.ExtraBold)),
    AppFontOption("source_sans_3_en", "en", "سورس سانس ٣", "Source Sans 3", "واضح ومريح للقراءة في الواجهات", "Clean and readable for professional interfaces", "معاينة الخط العربي ١٢٣", "Inventory & maintenance 123", listOf(
        "SourceSans3-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Normal,
        "SourceSans3-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Medium,
        "SourceSans3-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.SemiBold,
        "SourceSans3-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.Bold,
        "SourceSans3-Variable.ttf" to androidx.compose.ui.text.font.FontWeight.ExtraBold))
)
internal const val TEXT_SCALE_MIN = 0.85f
internal const val TEXT_SCALE_MAX = 1.35f

/** الخطوط المتوفرة فعلًا في هذا الإصدار من التطبيق. */
// 1.0.125: فحص ملفات الخطوط مرة واحدة فقط في عمر التطبيق (كان يفتح كل ملفات الخطوط مع كل بطاقة خط فيتعلّق الضبط).
@Volatile internal var cachedFontOptions: List<AppFontOption>? = null
internal fun availableFontOptions(ctx: Context): List<AppFontOption> =
    cachedFontOptions ?: scanFontOptions(ctx).also { cachedFontOptions = it }
internal fun scanFontOptions(ctx: Context): List<AppFontOption> {
    val have = runCatching { ctx.assets.list("fonts")?.toSet() }.getOrNull() ?: emptySet()
    // ملف ناقص أو فارغ يُسقط الخيار كله بدل أن يتعطل العرض
    fun valid(file: String) = file in have && runCatching { ctx.assets.open("fonts/$file").use { it.available() > 10_000 } }.getOrDefault(false)
    return AppFontOptions.filter { o -> o.files.all { valid(it.first) } }
}

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
internal val fontFamilyCache = java.util.concurrent.ConcurrentHashMap<String, androidx.compose.ui.text.font.FontFamily>()
internal fun appFontFamily(ctx: Context, key: String): androidx.compose.ui.text.font.FontFamily? {
    fontFamilyCache[key]?.let { return it }
    val option = availableFontOptions(ctx).firstOrNull { it.key == key && it.files.isNotEmpty() } ?: return null
    return runCatching {
        androidx.compose.ui.text.font.FontFamily(option.files.map { (file, weight) ->
            androidx.compose.ui.text.font.Font(path = "fonts/$file", assetManager = ctx.assets, weight = weight)
        })
    }.getOrNull()?.also { fontFamilyCache[key] = it }
}

/** يطبّق عائلة الخط على كل أنماط Material؛ null = خط النظام. */
internal fun androidx.compose.material3.Typography.withFamily(f: androidx.compose.ui.text.font.FontFamily?): androidx.compose.material3.Typography =
    if (f == null) this else androidx.compose.material3.Typography(
        displayLarge = displayLarge.copy(fontFamily = f), displayMedium = displayMedium.copy(fontFamily = f), displaySmall = displaySmall.copy(fontFamily = f),
        headlineLarge = headlineLarge.copy(fontFamily = f), headlineMedium = headlineMedium.copy(fontFamily = f), headlineSmall = headlineSmall.copy(fontFamily = f),
        titleLarge = titleLarge.copy(fontFamily = f), titleMedium = titleMedium.copy(fontFamily = f), titleSmall = titleSmall.copy(fontFamily = f),
        bodyLarge = bodyLarge.copy(fontFamily = f), bodyMedium = bodyMedium.copy(fontFamily = f), bodySmall = bodySmall.copy(fontFamily = f),
        labelLarge = labelLarge.copy(fontFamily = f), labelMedium = labelMedium.copy(fontFamily = f), labelSmall = labelSmall.copy(fontFamily = f)
    )
