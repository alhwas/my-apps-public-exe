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
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceError
import androidx.compose.ui.viewinterop.AndroidView

// 1.0.132: طريقة عرض رابط الإعلان يختارها الأدمن:
//  preview  = معاينة ثابتة (صورة الموقع + عنوانه + نطاقه) وعند النقر تتوسع إلى صفحة كاملة داخل التطبيق.
//  direct   = النقر يفتح الموقع فورًا داخل التطبيق.
//  external = النقر يفتح متصفح الهاتف.
// المعاينة تأتي من الخادم (linkTitle/linkImage) عند الحفظ؛ الهاتف لا يحمّل الموقع لعرض البطاقة.

internal val LinkSectionColor = Color(0xFF137A52)

internal fun announcementLinkUrl(item: JSONObject): String =
    item.optString("link", "").ifBlank { item.optString("websiteUrl", "") }.trim()

internal fun announcementLinkMode(item: JSONObject): String =
    item.optString("linkMode", "preview").takeIf { it == "preview" || it == "direct" || it == "external" } ?: "preview"

internal fun linkHostOf(url: String): String =
    runCatching { android.net.Uri.parse(url).host.orEmpty().removePrefix("www.") }.getOrDefault("")

internal fun openLinkExternally(ctx: Context, url: String) {
    try { ctx.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    catch (_: Exception) { Toast.makeText(ctx, tr("تعذر فتح الموقع", "Could not open the website"), Toast.LENGTH_SHORT).show() }
}

/** صف مسطح لاختيار طريقة عرض الرابط في محرر الإعلان — ثلاثة خيارات بأيقونات، بلا بطاقات. */
@Composable internal fun LinkModePicker(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        Triple("preview", Icons.Default.Preview, tr("معاينة ثم توسيع", "Preview, then expand") to tr("صورة الموقع وعنوانه، والنقر يكبّرها داخل التطبيق", "Site image and title; tap expands in-app")),
        Triple("direct", Icons.Default.OpenInFull, tr("فتح مباشر", "Open directly") to tr("النقر يفتح الموقع داخل التطبيق فورًا", "Tap opens the site in-app at once")),
        Triple("external", Icons.Default.OpenInBrowser, tr("متصفح الهاتف", "Phone browser") to tr("لتسجيل الدخول والتنزيل والدفع", "For sign-in, downloads and payments"))
    )
    Column(Modifier.fillMaxWidth()) {
        Text(tr("طريقة عرض الموقع", "How the website opens"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = LinkSectionColor)
        Row(Modifier.fillMaxWidth().padding(top = 6.dp).height(IntrinsicSize.Min)) {
            options.forEachIndexed { index, (key, icon, labels) ->
                val on = selected == key
                if (index > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(LinkSectionColor.copy(alpha = .18f)))
                Column(Modifier.weight(1f).fillMaxHeight().background(if (on) LinkSectionColor.copy(alpha = .10f) else Color.Transparent)
                    .clickable { onSelect(key) }.padding(horizontal = 6.dp, vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(icon, null, tint = if (on) LinkSectionColor else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                    Text(labels.first, fontSize = 12.sp, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.SemiBold, color = if (on) LinkSectionColor else MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, maxLines = 1)
                    Text(labels.second, fontSize = 9.sp, lineHeight = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(LinkSectionColor.copy(alpha = .35f)))
    }
}

/** معاينة الموقع المصغّرة: صورة og + عنوان الموقع + النطاق. النقر يوسّعها حسب طريقة العرض. */
@Composable internal fun AnnouncementLinkPreview(item: JSONObject, onOpen: () -> Unit) {
    val url = announcementLinkUrl(item)
    if (url.isBlank()) return
    val mode = announcementLinkMode(item)
    val host = linkHostOf(url).ifBlank { url }
    val siteTitle = item.optString("linkTitle", "").trim().ifBlank { host }
    val image = item.optString("linkImage", "").trim()
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(LinkSectionColor.copy(alpha = .06f)).clickable(onClick = onOpen)) {
        if (mode == "preview") {
            Box(Modifier.fillMaxWidth().height(150.dp).background(LinkSectionColor.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                if (image.isNotBlank()) RemoteThumb(image, Modifier.fillMaxSize(), ContentScale.Crop, maxPx = 900, placeholder = LinkSectionColor.copy(alpha = .14f))
                else Icon(Icons.Default.Public, null, tint = LinkSectionColor, modifier = Modifier.size(44.dp))
                Row(Modifier.align(Alignment.BottomStart).padding(8.dp).clip(CircleShape).background(Color(0xCC0B3D2A)).padding(horizontal = 9.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.OpenInFull, null, tint = Color.White, modifier = Modifier.size(13.dp))
                    Text(tr("اضغط للتوسيع", "Tap to expand"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.width(3.dp).height(34.dp).background(LinkSectionColor))
            Icon(Icons.Default.Public, null, tint = LinkSectionColor, modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                Text(siteTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(host, fontSize = 11.sp, color = LinkSectionColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(if (mode == "external") Icons.Default.OpenInBrowser else Icons.Default.OpenInFull, null, tint = LinkSectionColor, modifier = Modifier.size(20.dp))
        }
    }
}

/** فتح رابط الإعلان حسب طريقة العرض: داخل التطبيق أو المتصفح. روابط http غير المشفرة تذهب للمتصفح. */
internal fun announcementOpensInApp(item: JSONObject): Boolean {
    val url = announcementLinkUrl(item)
    return url.startsWith("https://", true) && announcementLinkMode(item) != "external"
}

/** صفحة الموقع الكاملة داخل التطبيق: شريط بلون قسم الروابط (إغلاق، العنوان والنطاق، تحديث، المتصفح) ثم الموقع. */
@Composable internal fun AnnouncementWebPage(url: String, title: String, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var progress by remember { mutableStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    var pageTitle by remember { mutableStateOf(title) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    val host = linkHostOf(url)
    DisposableEffect(Unit) { onDispose { webView?.apply { stopLoading(); destroy() }; webView = null } }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {DialogNoticeHost();
        BackHandler { val w = webView; if (w != null && w.canGoBack()) w.goBack() else onDismiss() }
        Column(Modifier.fillMaxSize().background(Color(0xFF0A2240))) {
            // 1.0.133: بلا شريط علوي — الموقع يملأ الشاشة؛ الإغلاق بزر/إيماءة الرجوع (يرجع داخل الموقع أولًا).
            Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars))
            if (progress in 1..99) LinearProgressIndicator(progress = { progress / 100f }, Modifier.fillMaxWidth().height(3.dp), color = LinkSectionColor, trackColor = LinkSectionColor.copy(alpha = .15f))
            if (failed) {
                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).background(MaterialTheme.colorScheme.error.copy(alpha = .08f)).padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.width(3.dp).height(30.dp).background(MaterialTheme.colorScheme.error))
                    Text(tr("تعذر تحميل الموقع؛ تحقق من الاتصال أو افتحه في المتصفح.", "Couldn't load the site; check the connection or open it in the browser."), Modifier.weight(1f), fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { failed = false; webView?.reload() }) { Text(tr("إعادة", "Retry"), fontWeight = FontWeight.Bold) }
                    TextButton(onClick = { openLinkExternally(ctx, webView?.url ?: url) }) { Text(tr("المتصفح", "Browser"), fontWeight = FontWeight.Bold) }
                    TextButton(onClick = onDismiss) { Text(tr("إغلاق", "Close"), fontWeight = FontWeight.Bold) }
                }
            }
            AndroidView(modifier = Modifier.fillMaxWidth().weight(1f).navigationBarsPadding().clipToBounds(), factory = { c ->
                WebView(c).apply {
                    // 1.0.135: بدون أبعاد صريحة يعتبر WebView ارتفاع الشاشة = طول الصفحة كلها، فتنزل النوافذ
                    // المثبتة (position:fixed / 100vh) إلى أسفل الصفحة ولا تُرى. MATCH_PARENT يجعل ارتفاعها ارتفاع الشاشة.
                    layoutParams = android.view.ViewGroup.LayoutParams(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            val target = request.url
                            val scheme = target.scheme.orEmpty().lowercase()
                            if (scheme == "https") return false
                            // tel: / mailto: / whatsapp: / http غير المشفر → تطبيق الهاتف المناسب
                            openLinkExternally(c, target.toString()); return true
                        }
                        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                            if (request.isForMainFrame) failed = true
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView, newProgress: Int) { progress = newProgress }
                        override fun onReceivedTitle(view: WebView, t: String?) { if (!t.isNullOrBlank() && !t.startsWith("http")) pageTitle = t }
                    }
                    setDownloadListener { downloadUrl, _, _, _, _ -> openLinkExternally(c, downloadUrl) }
                    loadUrl(url)
                    webView = this
                }
            })
        }
    }
}
