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

// ماسح الباركود.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

/**
 * In-app barcode / QR scanner (CameraX + bundled ML Kit model).
 * It does NOT depend on Google Play services, so it works on devices where the Play-services scanner module
 * is missing/outdated/blocked. A manual-entry field is always available as a fallback.
 */
@OptIn(androidx.camera.core.ExperimentalGetImage::class)
/**
 * 1.0.104: ماسح باركود احترافي.
 * - يقرأ ما داخل الإطار فقط، والأقرب للمنتصف إن ظهر أكثر من باركود.
 * - يؤكد القراءة بإطارين متطابقين متتاليين قبل قبولها.
 * - دقة 1280×720، تركيز على المنتصف، لمس للتركيز، وتكبير بإصبعين أو بزر 1×/2×.
 * - أنواع المنتجات والمخازن الشائعة فقط لتقليل الالتقاط العشوائي.
 */
@Composable internal fun BarcodeScannerDialog(text: (String, String) -> String, onResult: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val lifecycleOwner = remember(context) { findLifecycleOwner(context) }
    val latestResult = rememberUpdatedState(onResult)
    val handled = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
    // حدود الإطار ومساحة المعاينة بالبكسل — تُقرأ من خيط التحليل.
    val frameRect = remember { java.util.concurrent.atomic.AtomicReference(android.graphics.RectF()) }
    val viewSize = remember { java.util.concurrent.atomic.AtomicReference(android.util.Size(0, 0)) }
    val lastValue = remember { java.util.concurrent.atomic.AtomicReference("") }
    val hits = remember { java.util.concurrent.atomic.AtomicInteger(0) }
    var phase by remember { mutableIntStateOf(0) } // 0 بحث، 1 التقاط أولي، 2 تم
    var resultValue by remember { mutableStateOf("") }
    var torchOn by remember { mutableStateOf(false) }
    var hasTorch by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf("") }
    var manual by remember { mutableStateOf("") }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    var camera by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }
    val previewView = remember {
        androidx.camera.view.PreviewView(context).apply {
            implementationMode = androidx.camera.view.PreviewView.ImplementationMode.COMPATIBLE
            scaleType = androidx.camera.view.PreviewView.ScaleType.FILL_CENTER
        }
    }
    val failedText = text("تعذر تشغيل الكاميرا. أدخل رقم الباركود يدوياً في الحقل أدناه.", "Could not start the camera. Type the barcode in the field below.")
    fun setZoom(target: Float) {
        val cam = camera ?: return
        val state = cam.cameraInfo.zoomState.value
        val z = target.coerceIn(state?.minZoomRatio ?: 1f, (state?.maxZoomRatio ?: 4f).coerceAtMost(6f))
        cam.cameraControl.setZoomRatio(z); zoomRatio = z
    }
    fun focusAt(x: Float, y: Float) {
        val cam = camera ?: return
        try {
            val point = previewView.meteringPointFactory.createPoint(x, y)
            val action = androidx.camera.core.FocusMeteringAction.Builder(point, androidx.camera.core.FocusMeteringAction.FLAG_AF or androidx.camera.core.FocusMeteringAction.FLAG_AE)
                .setAutoCancelDuration(3, java.util.concurrent.TimeUnit.SECONDS).build()
            cam.cameraControl.startFocusAndMetering(action)
        } catch (_: Exception) { }
    }
    DisposableEffect(lifecycleOwner) {
        val owner = lifecycleOwner
        if (owner == null) {
            cameraError = failedText
            return@DisposableEffect onDispose { }
        }
        val executor = java.util.concurrent.Executors.newSingleThreadExecutor()
        val scanner = com.google.mlkit.vision.barcode.BarcodeScanning.getClient(
            com.google.mlkit.vision.barcode.BarcodeScannerOptions.Builder()
                .setBarcodeFormats(com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_13,
                    com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_8, com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_A,
                    com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_E, com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_128,
                    com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_39, com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_93,
                    com.google.mlkit.vision.barcode.common.Barcode.FORMAT_ITF, com.google.mlkit.vision.barcode.common.Barcode.FORMAT_QR_CODE,
                    com.google.mlkit.vision.barcode.common.Barcode.FORMAT_DATA_MATRIX)
                .build()
        )
        val providerFuture = androidx.camera.lifecycle.ProcessCameraProvider.getInstance(context)
        var provider: androidx.camera.lifecycle.ProcessCameraProvider? = null
        providerFuture.addListener({
            try {
                val p = providerFuture.get()
                provider = p
                val selector = androidx.camera.core.resolutionselector.ResolutionSelector.Builder()
                    .setResolutionStrategy(androidx.camera.core.resolutionselector.ResolutionStrategy(android.util.Size(1280, 720),
                        androidx.camera.core.resolutionselector.ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
                    .build()
                val preview = androidx.camera.core.Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val analysis = androidx.camera.core.ImageAnalysis.Builder()
                    .setResolutionSelector(selector)
                    .setBackpressureStrategy(androidx.camera.core.ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analysis.setAnalyzer(executor) { proxy ->
                    val media = proxy.image
                    if (media == null || handled.get()) { proxy.close(); return@setAnalyzer }
                    try {
                        val rotation = proxy.imageInfo.rotationDegrees
                        val input = com.google.mlkit.vision.common.InputImage.fromMediaImage(media, rotation)
                        // أبعاد الصورة بعد التدوير (نفس إحداثيات boundingBox)
                        val iw = if (rotation == 90 || rotation == 270) proxy.height else proxy.width
                        val ih = if (rotation == 90 || rotation == 270) proxy.width else proxy.height
                        scanner.process(input)
                            .addOnSuccessListener { codes ->
                                if (handled.get()) return@addOnSuccessListener
                                val vs = viewSize.get(); val fr = frameRect.get()
                                val inFrame = codes.mapNotNull { code ->
                                    val v = code.rawValue?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                                    val box = code.boundingBox ?: return@mapNotNull null
                                    if (vs.width <= 0 || fr.isEmpty) return@mapNotNull v to 0f
                                    // FILL_CENTER: الصورة مكبّرة لتملأ المعاينة ومقصوصة من الأطراف
                                    val scale = maxOf(vs.width / iw.toFloat(), vs.height / ih.toFloat())
                                    val dx = (vs.width - iw * scale) / 2f; val dy = (vs.height - ih * scale) / 2f
                                    val cx = box.exactCenterX() * scale + dx; val cy = box.exactCenterY() * scale + dy
                                    val padX = fr.width() * .06f; val padY = fr.height() * .12f
                                    if (cx < fr.left - padX || cx > fr.right + padX || cy < fr.top - padY || cy > fr.bottom + padY) null
                                    else v to ((cx - fr.centerX()) * (cx - fr.centerX()) + (cy - fr.centerY()) * (cy - fr.centerY()))
                                }
                                val best = inFrame.minByOrNull { it.second }?.first
                                if (best == null) { if (phase == 1 && hits.get() > 0) { hits.set(0); phase = 0 }; return@addOnSuccessListener }
                                if (best == lastValue.get()) hits.incrementAndGet() else { lastValue.set(best); hits.set(1) }
                                // تأكيد: نفس القيمة في إطارين متتاليين
                                if (hits.get() >= 2 && handled.compareAndSet(false, true)) { resultValue = best; phase = 2 }
                                else phase = 1
                            }
                            .addOnCompleteListener { proxy.close() }
                    } catch (_: Exception) {
                        proxy.close()
                    }
                }
                p.unbindAll()
                val cam = p.bindToLifecycle(owner, androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                camera = cam
                hasTorch = cam.cameraInfo.hasFlashUnit()
                // تركيز مبدئي على منتصف الإطار
                try {
                    val center = androidx.camera.core.SurfaceOrientedMeteringPointFactory(1f, 1f).createPoint(.5f, .5f)
                    cam.cameraControl.startFocusAndMetering(androidx.camera.core.FocusMeteringAction.Builder(center).setAutoCancelDuration(3, java.util.concurrent.TimeUnit.SECONDS).build())
                } catch (_: Exception) { }
            } catch (_: Exception) {
                cameraError = failedText
            }
        }, androidx.core.content.ContextCompat.getMainExecutor(context))
        onDispose {
            try { provider?.unbindAll() } catch (_: Exception) { }
            try { scanner.close() } catch (_: Exception) { }
            executor.shutdown()
        }
    }
    // نجاح: اهتزاز + إطار أخضر لحظة ثم إرسال النتيجة
    LaunchedEffect(phase) {
        if (phase == 2 && resultValue.isNotBlank()) {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
            kotlinx.coroutines.delay(320)
            latestResult.value(resultValue)
        }
    }
    LaunchedEffect(focusPoint) { if (focusPoint != null) { kotlinx.coroutines.delay(700); focusPoint = null } }
    val accent = when (phase) { 2 -> Color(0xFF22C55E); 1 -> Color(0xFFFBBF24); else -> Color.White }
    val frameColor by androidx.compose.animation.animateColorAsState(accent, label = "scan_frame")
    val sweep = rememberInfiniteTransition(label = "scan_line")
    val line by sweep.animateFloat(0.08f, 0.92f, infiniteRepeatable(tween(1500, easing = CubicBezierEasing(.45f, 0f, .55f, 1f)), RepeatMode.Reverse), label = "scan_line_y")
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {DialogNoticeHost();
        BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black).onSizeChanged { viewSize.set(android.util.Size(it.width, it.height)) }) {
            // أبعاد الإطار (نفسها للرسم ولموضع نص الحالة)
            val frameWdp = minOf(maxWidth * .84f, 340.dp)
            val frameHdp = frameWdp / 1.55f
            val frameTopDp = (maxHeight - frameHdp) / 2 - maxHeight * .04f
            androidx.compose.ui.viewinterop.AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
            // طبقة التعتيم مع فتحة الإطار، والزوايا، وخط المسح
            Canvas(Modifier.fillMaxSize()
                .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                .pointerInput(Unit) { detectTapGestures(onTap = { o -> focusPoint = o; focusAt(o.x, o.y) }, onDoubleTap = { setZoom(if (zoomRatio < 1.9f) 2f else 1f) }) }
                .pointerInput(Unit) { detectTransformGestures { _, _, z, _ -> if (z != 1f) setZoom(zoomRatio * z) } }
            ) {
                val w = frameWdp.toPx(); val h = frameHdp.toPx()
                val left = (size.width - w) / 2f; val top = frameTopDp.toPx()
                frameRect.set(android.graphics.RectF(left, top, left + w, top + h))
                val r = 22.dp.toPx()
                drawRect(Color.Black.copy(alpha = .58f))
                drawRoundRect(Color.Transparent, Offset(left, top), androidx.compose.ui.geometry.Size(w, h), androidx.compose.ui.geometry.CornerRadius(r, r), blendMode = androidx.compose.ui.graphics.BlendMode.Clear)
                // زوايا الإطار
                val L = 34.dp.toPx(); val sw = 4.dp.toPx()
                val st = Stroke(width = sw, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                fun corner(x: Float, y: Float, sx: Float, sy: Float) {
                    val p = Path().apply {
                        moveTo(x, y + sy * L); lineTo(x, y + sy * r)
                        quadraticBezierTo(x, y, x + sx * r, y); lineTo(x + sx * L, y)
                    }
                    drawPath(p, frameColor, style = st)
                }
                corner(left, top, 1f, 1f); corner(left + w, top, -1f, 1f); corner(left, top + h, 1f, -1f); corner(left + w, top + h, -1f, -1f)
                drawRoundRect(frameColor.copy(alpha = .35f), Offset(left, top), androidx.compose.ui.geometry.Size(w, h), androidx.compose.ui.geometry.CornerRadius(r, r), style = Stroke(1.dp.toPx()))
                // خط المسح
                if (phase != 2) {
                    val y = top + h * (if (reduceMotion) .5f else line)
                    drawLine(Brush.horizontalGradient(listOf(Color.Transparent, frameColor.copy(alpha = .95f), Color.Transparent), startX = left + r, endX = left + w - r),
                        Offset(left + r, y), Offset(left + w - r, y), strokeWidth = 2.5.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                } else {
                    drawRoundRect(frameColor.copy(alpha = .18f), Offset(left, top), androidx.compose.ui.geometry.Size(w, h), androidx.compose.ui.geometry.CornerRadius(r, r))
                }
                focusPoint?.let { f -> drawCircle(Color.White.copy(alpha = .9f), radius = 26.dp.toPx(), center = f, style = Stroke(1.5.dp.toPx())) }
            }
            // الشريط العلوي
            Row(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .7f), Color.Transparent))).statusBarsPadding().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss, modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = .14f))) { Icon(Icons.Default.Close, contentDescription = text("إغلاق الماسح", "Close scanner"), tint = Color.White) }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text("مسح الباركود", "Scan barcode"), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text(text("المنتجات · Code128 · QR", "Products · Code128 · QR"), color = Color.White.copy(alpha = .65f), fontSize = 11.sp)
                }
                if (hasTorch) IconButton(onClick = { torchOn = !torchOn; camera?.cameraControl?.enableTorch(torchOn) },
                    modifier = Modifier.clip(CircleShape).background(if (torchOn) Color(0xFFFBBF24) else Color.White.copy(alpha = .14f))) {
                    Icon(if (torchOn) Icons.Default.FlashOn else Icons.Default.FlashOff, contentDescription = text("الفلاش", "Flashlight"), tint = if (torchOn) Color.Black else Color.White)
                } else Spacer(Modifier.size(48.dp))
            }
            // الحالة تحت الإطار مباشرة
            Column(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(top = frameTopDp + frameHdp + 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val status = when (phase) {
                    2 -> "✓  $resultValue"
                    1 -> text("ثبّت الهاتف… جارٍ التأكيد", "Hold steady… confirming")
                    else -> text("ضع الباركود داخل الإطار", "Place the barcode inside the frame")
                }
                Text(status, Modifier.clip(CircleShape).background(if (phase == 2) Color(0xFF22C55E) else Color.Black.copy(alpha = .55f)).padding(horizontal = 16.dp, vertical = 8.dp),
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1f, 2f, 3f).forEach { z ->
                        val sel = kotlin.math.abs(zoomRatio - z) < .25f
                        Text(if (z == 1f) "1×" else "${z.toInt()}×", Modifier.clip(CircleShape).background(if (sel) Color.White else Color.Black.copy(alpha = .5f)).clickable { setZoom(z) }.padding(horizontal = 14.dp, vertical = 7.dp),
                            color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
            // الإدخال اليدوي
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)).background(Color(0xFF111827).copy(alpha = .94f))
                .navigationBarsPadding().imePadding().padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (cameraError.isNotBlank()) Text(cameraError, color = Color(0xFFFFB4AB), fontSize = 12.sp)
                Text(text("المس الصورة للتركيز · قرّب بإصبعين للباركود الصغير", "Tap to focus · pinch to zoom for small codes"), color = Color.White.copy(alpha = .6f), fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        manual, { manual = it }, Modifier.weight(1f), singleLine = true,
                        placeholder = { Text(text("أو اكتب رقم الباركود", "Or type the barcode"), fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Keyboard, null, tint = Color.White.copy(alpha = .7f)) },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White, unfocusedBorderColor = Color.White.copy(alpha = .35f),
                            cursorColor = Color.White,
                            focusedPlaceholderColor = Color.White.copy(alpha = .6f), unfocusedPlaceholderColor = Color.White.copy(alpha = .6f)
                        )
                    )
                    Button(
                        onClick = { val v = manual.trim(); if (v.isNotEmpty() && handled.compareAndSet(false, true)) onResult(v) },
                        enabled = manual.isNotBlank(), modifier = Modifier.height(54.dp), shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                    ) { Text(text("بحث", "Search"), fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
