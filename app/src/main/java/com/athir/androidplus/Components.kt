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
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalConfiguration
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

// مكوّنات مشتركة: الرسائل المنبثقة، الحوارات، الحقول، الشريط السفلي، الأصوات والاهتزاز.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

internal enum class ToastKind(val durationMs: Long) {
    SAVE(2_000L), UPLOAD(2_000L), DELETE(2_000L), ERROR(3_500L), INFO(2_000L);
    companion object { fun fromAction(kind: String): ToastKind = when (kind) {
        "save" -> SAVE; "upload" -> UPLOAD; "delete" -> DELETE; "error" -> ERROR; else -> INFO
    } }
}
internal data class ToastEvent(
    val id: Long, val kind: ToastKind, val message: String,
    val durationMs: Long = kind.durationMs, val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null, val onTimeout: (() -> Unit)? = null
)
internal data class DeleteRequest(
    val title: String, val itemName: String, val consequence: String, val action: suspend () -> Unit
)
internal val toastSequence = java.util.concurrent.atomic.AtomicLong(0L)

// 1.0.131: الرسائل (نجاح/رفض/تحقق) تظهر داخل الحوار المفتوح نفسه بدل أعلى التطبيق خلفه.
// الحوار نافذة مستقلة تغطي جذر التطبيق، لذلك كل حوار يحمل DialogNoticeHost، والأعلى في الكومة هو من يعرض.
internal var appToastEvents by mutableStateOf(emptyList<ToastEvent>())
internal val appDialogNoticeStack = mutableStateListOf<Long>()
internal val dialogNoticeSequence = java.util.concurrent.atomic.AtomicLong(0L)
internal fun dismissAppToast(id: Long) { appToastEvents = appToastEvents.filterNot { it.id == id } }
/** رسالة قصيرة من داخل أي نافذة (تظهر داخل النافذة المفتوحة عبر DialogNoticeHost). */
internal fun showAppToast(message: String, kind: ToastKind = ToastKind.INFO) { if (message.isNotBlank()) appToastEvents = appToastEvents + ToastEvent(toastSequence.incrementAndGet(), kind, message) }

@Composable internal fun DialogNoticeHost(accent: Color = MaterialTheme.colorScheme.primary) {
    // 1.0.169: التطبيق يدير تدوير الشاشة بنفسه (configChanges في الـManifest)، فنافذة الحوار المفتوحة لا يُعاد قياسها
    // وتبقى بمقاس الوضع السابق (محتوى عريض مزاح ومقصوص بعد الرجوع من الوضع الأفقي). كل نوافذ التطبيق تستدعي هذا
    // المضيف، فنعيد هنا — في مكان واحد — تطبيق مقاسات النافذة وطلب قياس جديد كلما تغيّرت أبعاد الشاشة.
    val dialogView = LocalView.current
    val screen = LocalConfiguration.current
    LaunchedEffect(screen.screenWidthDp, screen.screenHeightDp, screen.orientation) {
        (dialogView.parent as? DialogWindowProvider)?.window?.let { window ->
            val attrs = window.attributes
            window.setLayout(attrs.width, attrs.height)
        }
        dialogView.rootView.requestLayout()
    }
    val token = remember { dialogNoticeSequence.incrementAndGet() }
    DisposableEffect(token) { appDialogNoticeStack.add(token); onDispose { appDialogNoticeStack.remove(token) } }
    if (appDialogNoticeStack.lastOrNull() != token) return
    CompactToast(event = appToastEvents.firstOrNull(), accent = accent, english = appEnglish, onDismiss = { id -> dismissAppToast(id) }, inDialog = true)
}

// 1.0.131: ملاحظة مسطحة داخل النموذج نفسه (بجوار الحقل/زر الحفظ) — شريط لون جانبي بلا بطاقة.
@Composable internal fun InlineFormNotice(message: String, isError: Boolean = true, modifier: Modifier = Modifier) {
    if (message.isBlank()) return
    val c = if (isError) MaterialTheme.colorScheme.error else Color(0xFF167B57)
    Row(modifier.fillMaxWidth().background(c.copy(alpha = .08f)).padding(vertical = 8.dp, horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.width(3.dp).height(28.dp).background(c))
        Icon(if (isError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle, null, tint = c, modifier = Modifier.size(18.dp))
        Text(message, Modifier.weight(1f), color = c, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable internal fun CompactToast(event:ToastEvent?, accent:Color, english:Boolean, onDismiss:(Long)->Unit, inDialog:Boolean=false) {
    var visible by remember(event?.id) { mutableStateOf(false) }
    var actionTaken by remember(event?.id) { mutableStateOf(false) }
    LaunchedEffect(event?.id) {
        if (event != null) {
            visible = true
            kotlinx.coroutines.delay(event.durationMs)
            visible = false
            kotlinx.coroutines.delay(260)
            if (!actionTaken) event.onTimeout?.invoke()
            onDismiss(event.id)
        } else visible = false
    }
    if (event == null) return
    val marker = when(event.kind) {
        ToastKind.ERROR -> MaterialTheme.colorScheme.error
        ToastKind.DELETE -> Color(0xFFB3261E)
        else -> accent
    }
    val icon = when(event.kind) {
        ToastKind.ERROR -> Icons.Filled.ErrorOutline
        ToastKind.DELETE -> Icons.Filled.DeleteOutline
        ToastKind.SAVE -> Icons.Filled.CheckCircle
        ToastKind.UPLOAD -> Icons.Filled.CloudDone
        ToastKind.INFO -> Icons.Filled.Info
    }
    val card: @Composable (Modifier) -> Unit = { cardModifier ->
                Surface(cardModifier.then(Modifier.shadow(5.dp, RoundedCornerShape(16.dp))), shape=RoundedCornerShape(16.dp),
                    color=MaterialTheme.colorScheme.surface, contentColor=MaterialTheme.colorScheme.onSurface, tonalElevation=3.dp,
                    border=BorderStroke(1.dp, marker.copy(alpha=.22f))) {
                    Row(Modifier.padding(horizontal=9.dp, vertical=8.dp), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                        Box(Modifier.width(4.dp).height(36.dp).clip(RoundedCornerShape(4.dp)).background(marker))
                        Box(Modifier.size(32.dp).clip(CircleShape).background(marker.copy(alpha=.12f)), contentAlignment=Alignment.Center) {
                            Icon(icon, null, tint=marker, modifier=Modifier.size(18.dp))
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides if(english) LayoutDirection.Ltr else LayoutDirection.Rtl) {
                            Text(event.message, Modifier.weight(1f), color=MaterialTheme.colorScheme.onSurface, style=MaterialTheme.typography.labelLarge,
                                maxLines=2, overflow=TextOverflow.Ellipsis, textAlign=if(english) TextAlign.Start else TextAlign.End)
                            if(event.actionLabel!=null && event.onAction!=null) {
                                TextButton(onClick={ actionTaken=true; event.onAction.invoke(); onDismiss(event.id) },
                                    colors=ButtonDefaults.textButtonColors(contentColor=marker), contentPadding=PaddingValues(horizontal=8.dp, vertical=2.dp)) {
                                    Text(event.actionLabel, fontWeight=FontWeight.Bold, maxLines=1)
                                }
                            }
                        }
                    }
                }
    }
    val enterAnim = slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(280, easing = CubicBezierEasing(0.18f, 0.82f, 0.25f, 1f))) + fadeIn(tween(220))
    val exitAnim = slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(230, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f))) + fadeOut(tween(210))
    if (inDialog) {
        // داخل الحوار: نافذة منبثقة صغيرة بحجم الرسالة فقط (لا تحجب لمس الحوار) أعلى محتوى الحوار نفسه.
        val density = androidx.compose.ui.platform.LocalDensity.current
        val topInsetPx = WindowInsets.statusBars.getTop(density)
        val marginPx = with(density) { 10.dp.roundToPx() }
        val provider = remember(topInsetPx, marginPx) {
            object : androidx.compose.ui.window.PopupPositionProvider {
                override fun calculatePosition(anchorBounds: androidx.compose.ui.unit.IntRect, windowSize: androidx.compose.ui.unit.IntSize, layoutDirection: LayoutDirection, popupContentSize: androidx.compose.ui.unit.IntSize): androidx.compose.ui.unit.IntOffset {
                    val x = (anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2).coerceIn(0, maxOf(0, windowSize.width - popupContentSize.width))
                    val y = maxOf(anchorBounds.top, topInsetPx) + marginPx
                    return androidx.compose.ui.unit.IntOffset(x, y)
                }
            }
        }
        androidx.compose.ui.window.Popup(popupPositionProvider = provider, properties = androidx.compose.ui.window.PopupProperties(focusable = false)) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                AnimatedVisibility(visible = visible, modifier = Modifier.padding(horizontal = 12.dp).widthIn(max = 360.dp), enter = enterAnim, exit = exitAnim) {
                    card(Modifier)
                }
            }
        }
        return
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = visible,
                modifier = Modifier.align(Alignment.TopStart)
                    .padding(start = 12.dp, top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 10.dp)
                    .fillMaxWidth(0.88f).widthIn(max = 340.dp),
                enter = enterAnim,
                exit = exitAnim
            ) {
                card(Modifier)
            }
        }
    }
}

@Composable internal fun DeleteConfirmationDialog(
    title:String, itemName:String, consequence:String, english:Boolean, onDismiss:()->Unit, onConfirm:()->Unit
) {
    val cancelFocus = remember { FocusRequester() }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible=true; try { cancelFocus.requestFocus() } catch (_:Exception) {} }
    Dialog(onDismissRequest=onDismiss, properties=DialogProperties(usePlatformDefaultWidth=true)) {DialogNoticeHost();
        AnimatedVisibility(visible=visible, enter=fadeIn(tween(160))+androidx.compose.animation.scaleIn(tween(180), initialScale=.94f)) {
            Surface(shape=RoundedCornerShape(28.dp), color=MaterialTheme.colorScheme.surface, tonalElevation=8.dp,
                modifier=Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha=.5f), RoundedCornerShape(28.dp))) {
                Column(Modifier.padding(horizontal=22.dp, vertical=20.dp), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(54.dp).clip(CircleShape).background(Color(0xFFB3261E).copy(alpha=.12f)), contentAlignment=Alignment.Center) {
                        Icon(Icons.Filled.DeleteOutline, null, tint=Color(0xFFB3261E), modifier=Modifier.size(27.dp))
                    }
                    Text(title, style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Bold, color=MaterialTheme.colorScheme.onSurface, textAlign=TextAlign.Center)
                    Text(itemName, style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.ExtraBold, color=MaterialTheme.colorScheme.onSurface, textAlign=TextAlign.Center)
                    Text(consequence, style=MaterialTheme.typography.bodyMedium, color=MaterialTheme.colorScheme.onSurfaceVariant, textAlign=TextAlign.Center)
                    Row(Modifier.fillMaxWidth().padding(top=4.dp), horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        TextButton(onClick=onDismiss, modifier=Modifier.weight(1f).focusRequester(cancelFocus),
                            colors=ButtonDefaults.textButtonColors(contentColor=MaterialTheme.colorScheme.onSurfaceVariant)) { Text(if(english) "Cancel" else "إلغاء", fontWeight=FontWeight.SemiBold) }
                        Button(onClick=onConfirm, modifier=Modifier.weight(1f),
                            colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFB3261E), contentColor=Color.White)) {
                            Icon(Icons.Filled.DeleteOutline, null, modifier=Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(if(english) "Delete" else "حذف", fontWeight=FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/** Press feedback taken from the reference cards: scale to .97 while pressed, eased back with the reference curve. */
@Composable internal fun Modifier.pressable(onClick:()->Unit):Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val reducedMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(if (pressed) .97f else 1f, if (reducedMotion) snap() else tween(if (pressed) 110 else 240, easing=RefEase), label="press_scale")
    return this.graphicsLayer { scaleX = scale; scaleY = scale }.clickable(interactionSource=source, indication=null, onClick=onClick)
}

/** Staggered rise-in used by the reference selection screen (selectionRise / selectionCardIn). */
@Composable internal fun RiseIn(show:Boolean, delayMs:Int, content:@Composable () -> Unit) {
    val reducedMotion = LocalReduceMotion.current
    AnimatedVisibility(
        show,
        enter=if (reducedMotion) androidx.compose.animation.EnterTransition.None else fadeIn(tween(220, delayMs / 3, RefEase)) + slideInVertically(tween(220, delayMs / 3, RefEase)) { it / 14 },
        exit=if (reducedMotion) androidx.compose.animation.ExitTransition.None else fadeOut(tween(180)),
    ) { content() }
}

/** Lazy-list cards must not replay entrance/exit effects as they leave and re-enter the viewport. */
@Composable internal fun FeedCardEnter(key:String,content:@Composable ()->Unit){
    androidx.compose.runtime.key(key) { Box(Modifier.fillMaxWidth()){ content() } }
}


@Composable internal fun SelectChoiceField(label:String,value:String,options:List<Pair<String,String>>,text:(String,String)->String,localizeWorkTypes:Boolean=false,onChoose:(String)->Unit){
    var expanded by remember{mutableStateOf(false)}
    val rawLabel=options.firstOrNull{it.first==value}?.second ?: value.ifBlank{text("اختر","Choose")}
    val shownLabel=if(localizeWorkTypes) maintenanceTypeLabel(rawLabel,text) else rawLabel
    Box(Modifier.fillMaxWidth()){
        OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)){Text("$label: $shownLabel",Modifier.weight(1f),maxLines=1,overflow=TextOverflow.Ellipsis);Icon(Icons.Default.ArrowDropDown,null)}
        DropdownMenu(expanded,{expanded=false},modifier=Modifier.fillMaxWidth(.88f)){
            if(options.isEmpty()) DropdownMenuItem(text={Text(text("لا توجد خيارات محفوظة","No saved options"))},onClick={expanded=false})
            options.forEach{(v,labelText)->DropdownMenuItem(text={Text(if(localizeWorkTypes)maintenanceTypeLabel(labelText,text) else labelText)},onClick={onChoose(v);expanded=false})}
        }
    }
}

@Composable internal fun SelectStringField(label:String,value:String,options:List<String>,onChoose:(String)->Unit){
    var expanded by remember{mutableStateOf(false)}
    Box(Modifier.fillMaxWidth()){
        OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)){Text("$label: $value",Modifier.weight(1f),maxLines=1,overflow=TextOverflow.Ellipsis);Icon(Icons.Default.ArrowDropDown,null)}
        DropdownMenu(expanded,{expanded=false}){options.forEach{name->DropdownMenuItem(text={Text(name)},onClick={onChoose(name);expanded=false})}}
    }
}

// 1.0.165: قراءة واحدة لكل صيغ الوقت (مللي ثانية رقمًا أو نصًا، ISO بمنطقة أو بدونها، تاريخ فقط) عبر maintenanceTimestampMillis.
// سابقًا كان الرقم يفشل فيظهر «الآن» بدل وقت العمل الحقيقي في البطاقات والتفاصيل.
internal fun timestampMillisOrNull(value:String):Long? = maintenanceTimestampMillis(org.json.JSONObject().put("timestamp",value.trim())).takeIf { it > 0L }
internal fun calendarForTimestamp(value:String):Calendar{val c=Calendar.getInstance();timestampMillisOrNull(value)?.let{c.timeInMillis=it};return c}
internal fun formatLocalTimestamp(value:String):String{val millis=timestampMillisOrNull(value)?:return value.trim();return java.text.SimpleDateFormat("yyyy-MM-dd  HH:mm",Locale.getDefault()).format(java.util.Date(millis))}
internal fun formatAnnouncementTimestamp(value:String,english:Boolean):String {
    val locale=if(english) Locale.US else Locale("ar")
    // 1.0.136: تاريخ الإعلانات من الخادم بصيغة SQLite «2026-12-03 07:15:00» (بتوقيت UTC، بمسافة لا T)
    // لم تكن تُقرأ فيظهر «التاريخ غير متاح». نحولها إلى ISO بتوقيت UTC قبل التحليل.
    val sqlite=Regex("""^\d{4}-\d{2}-\d{2} \d{2}:\d{2}(:\d{2}(\.\d+)?)?$""")
    val value=value.trim().let{ if(sqlite.matches(it)) it.replace(' ','T')+"Z" else it }
    val millis=try { java.time.Instant.parse(value).toEpochMilli() } catch (_:Exception) {
        try { java.time.OffsetDateTime.parse(value).toInstant().toEpochMilli() } catch (_:Exception) {
            try { java.time.LocalDateTime.parse(value).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() } catch (_:Exception) { return if(english) "Date unavailable" else "التاريخ غير متاح" }
        }
    }
    val formatter=java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM,java.text.DateFormat.SHORT,locale)
    return formatter.format(java.util.Date(millis))
}
/** صوت واجهة مُولَّد برمجياً (لا يعتمد على ToneGenerator ولا على قناة الإشعارات) ويعمل عبر مستوى صوت الوسائط. */
internal enum class HapticFeedbackKind { SUCCESS, CANCEL, PREVIEW, TICK }

/** Uses Android's normal VIBRATE permission; no runtime prompt is required. */
internal object UiHaptics {
    fun vibrator(context: Context): Vibrator? = try {
        if (Build.VERSION.SDK_INT >= 31) context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        else context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    } catch (_: Exception) { null }

    fun isSupported(context: Context): Boolean = try { vibrator(context)?.hasVibrator() == true } catch (_: Exception) { false }

    fun vibrate(context: Context, enabled: Boolean, intensity: Int, kind: HapticFeedbackKind = HapticFeedbackKind.SUCCESS) {
        if (!enabled) return
        try {
            val vibrator = vibrator(context) ?: return
            if (!vibrator.hasVibrator()) return
            val strength = intensity.coerceIn(10, 100)
            val duration = when (kind) {
                HapticFeedbackKind.CANCEL -> (12 + strength * 18 / 100).toLong()
                HapticFeedbackKind.PREVIEW -> (12 + strength * 38 / 100).toLong()
                HapticFeedbackKind.SUCCESS -> (14 + strength * 22 / 100).toLong()
                // 1.0.149: نقرة قصيرة جدًا عند اختيار خيار في الإعدادات.
                HapticFeedbackKind.TICK -> (8 + strength * 10 / 100).toLong()
            }
            val effect = if (Build.VERSION.SDK_INT >= 26) {
                val amplitude = if (vibrator.hasAmplitudeControl()) (18 + strength * 237 / 100).coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE
                VibrationEffect.createOneShot(duration, amplitude)
            } else null
            if (effect != null) vibrator.vibrate(effect) else @Suppress("DEPRECATION") vibrator.vibrate(duration)
        } catch (_: Exception) { }
    }
}

/**
 * 1.0.150: نقرة اختيار موحّدة للتطبيق كله (تبويب، فلتر، اختيار، مفتاح، شريط سفلي).
 * مكان واحد يقرأ إعداد الاهتزاز وقوته — يضبطهما MainActivity. لا تُستدعى عند فتح نافذة أو تمرير.
 */
@Volatile internal var appHapticsEnabled = true
@Volatile internal var appHapticsIntensity = 55
@Volatile internal var appHapticsContext: Context? = null
internal fun uiTick() { appHapticsContext?.let { UiHaptics.vibrate(it, appHapticsEnabled, appHapticsIntensity, HapticFeedbackKind.TICK) } }

internal object UiSound {
    @Volatile var enabled = true
    private val executor by lazy { java.util.concurrent.Executors.newSingleThreadExecutor() }
    private val main by lazy { Handler(Looper.getMainLooper()) }
    private const val RATE = 22050
    private val cache = java.util.concurrent.ConcurrentHashMap<String, ShortArray>()
    @Volatile private var activePlayer: MediaPlayer? = null

    private fun tone(freq: Double, ms: Int, vol: Double = .6): ShortArray {
        val n = RATE * ms / 1000
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / RATE
            val attack = (i / (RATE * 0.008)).coerceAtMost(1.0)
            val release = ((n - i) / (RATE * 0.035)).coerceAtMost(1.0)
            val wave = Math.sin(2 * Math.PI * freq * t) + 0.28 * Math.sin(4 * Math.PI * freq * t)
            out[i] = (wave / 1.28 * attack * release * vol * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
    private fun gap(ms: Int) = ShortArray(RATE * ms / 1000)
    private fun softDeleteCue(): ShortArray {
        val n=RATE*200/1000
        val out=ShortArray(n)
        var phase=0.0
        for(i in 0 until n) {
            val t=i.toDouble()/(n-1).coerceAtLeast(1)
            val frequency=523.0+(392.0-523.0)*t
            phase += 2.0*Math.PI*frequency/RATE
            val attack=(i.toDouble()/(RATE*.012)).coerceIn(0.0,1.0)
            val release=((n-1-i).toDouble()/(RATE*.065)).coerceIn(0.0,1.0)
            out[i]=(Math.sin(phase)*minOf(attack,release)*.35*Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
    private fun build(kind: String): ShortArray = when (kind) {
        "activation" -> tone(660.0, 100, .42) + gap(35) + tone(880.0, 150, .42)
        "delete" -> softDeleteCue()
        // Short, distinct, low double-note cue for failed saves/requests.
        "error" -> tone(233.0, 130, .48) + gap(40) + tone(196.0, 190, .48)
        "click" -> tone(880.0, 40, .35)
        else -> tone(784.0, 90) + gap(20) + tone(1047.0, 160)
    }

    private fun playPackaged(context: Context, kind: String): Boolean {
        val resource = when (kind) {
            "save" -> R.raw.grain_vivo
            "upload" -> R.raw.rise
            else -> return false
        }
        val old = activePlayer
        activePlayer = null
        try { old?.stop() } catch (_: Exception) {}
        try { old?.release() } catch (_: Exception) {}
        val player = MediaPlayer.create(context.applicationContext, resource) ?: return false
        activePlayer = player
        player.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        player.setVolume(.78f, .78f)
        player.setOnCompletionListener { completed ->
            if (activePlayer === completed) activePlayer = null
            try { completed.release() } catch (_: Exception) {}
        }
        player.start()
        return true
    }

    /** save=Grain vivo and upload=Rise remain packaged; activation gets a short rising confirmation. */
    fun play(context: Context, kind: String) {
        if (!enabled) return
        executor.execute {
            try {
                if (!enabled) return@execute
                if (playPackaged(context, kind)) return@execute
                val pcm = cache.getOrPut(kind) { build(kind) }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = pcm.size * 1000L / RATE
                main.postDelayed({ try { track.stop() } catch (_: Exception) {}; try { track.release() } catch (_: Exception) {} }, durationMs + 200L)
            } catch (_: Throwable) {}
        }
    }
}

internal fun playUiTone(context:Context,enabled:Boolean,success:Boolean){
    if(!enabled)return
    UiSound.play(context,if(success)"save" else "error")
}

@Composable internal fun FormField(label:String,value:String,onValue:(String)->Unit,numeric:Boolean=false){OutlinedTextField(value,onValue,Modifier.fillMaxWidth(),label={Text(label)},singleLine=true,colors=OutlinedTextFieldDefaults.colors(unfocusedContainerColor=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.4f),focusedContainerColor=MaterialTheme.colorScheme.primary.copy(alpha=.06f),unfocusedBorderColor=MaterialTheme.colorScheme.outline.copy(alpha=.75f)),keyboardOptions=if(numeric)KeyboardOptions(keyboardType=KeyboardType.Number) else KeyboardOptions.Default)}
@Composable internal fun BottomBar(page:String,text:(String,String)->String,onSelect:(String)->Unit){
    // 1.0.120: شريط التنقل السفلي للنظام ظاهر، فتُترك مساحته تحت قائمة التطبيق.
    val dark = MaterialTheme.colorScheme.background == DarkBg
    val shape = RoundedCornerShape(34.dp)
    val tint = if (page == "maintenance") TealPrimary else Blue
    val muted = if (dark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val tabs = listOf(Triple("home",SvgIcons.Home,text("الرئيسية","Home")),Triple("inventory",SvgIcons.Inventory,text("المخزون","Inventory")),Triple("maintenance",SvgIcons.Wrench,text("الصيانة","Maintenance")))
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(start=12.dp,end=12.dp,top=4.dp,bottom=10.dp)) {
        Row(Modifier.fillMaxWidth().height(66.dp).shadow(14.dp,shape,ambientColor=BlueDeep.copy(alpha=.14f),spotColor=BlueDeep.copy(alpha=.26f)).clip(shape).background(if (dark) DarkSurface.copy(alpha=.98f) else Color(0xFFF4F9FE)).border(1.dp,if (dark) Color.White.copy(alpha=.08f) else Color.White.copy(alpha=.75f),shape).padding(6.dp), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceAround) {
            tabs.forEach { (key, icon, label) ->
                val active = page == key || (key == "inventory" && page == "inventory_insights")
                val fill by animateFloatAsState(if (active) 1f else 0f, if (LocalReduceMotion.current) snap() else tween(260, easing=RefEase), label="tab_fill")
                Column(Modifier.weight(1f).fillMaxHeight().pressable { onSelect(key) }.clip(RoundedCornerShape(26.dp)).background(tint.copy(alpha=.13f * fill)).padding(vertical=4.dp), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
                    Icon(icon, null, tint=if (active) tint else muted, modifier=Modifier.size(22.dp))
                    Text(label, fontSize=10.sp, fontWeight=if (active) FontWeight.Bold else FontWeight.Medium, color=if (active) tint else muted, maxLines=1)
                }
            }
        }
    }
}
@Composable internal fun EmptyState(message:String){Box(Modifier.fillMaxSize().padding(25.dp),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Icon(Icons.Default.Inbox,null,tint=Color.LightGray,modifier=Modifier.size(44.dp));Text(message,color=Color.Gray,fontSize=13.sp,modifier=Modifier.padding(top=10.dp))}}}
@Composable internal fun ErrorBanner(message:String,onDismiss:()->Unit){Row(Modifier.fillMaxWidth().background(Color(0xFFFFE8E5)).clickable(onClick=onDismiss).padding(12.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.ErrorOutline,null,tint=Color(0xFFB3261E));Text(message,Modifier.weight(1f).padding(horizontal=8.dp),color=Color(0xFF7B1E19),fontSize=12.sp);Icon(Icons.Default.Close,null,tint=Color(0xFF7B1E19))}}
@Composable internal fun OfflineQueueBanner(message:String,text:(String,String)->String,onRetry:()->Unit,onDiscard:()->Unit,onDismiss:()->Unit){
    Column(Modifier.fillMaxWidth().background(Color(0xFFFFE8E5)).padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            Icon(Icons.Default.ErrorOutline,null,tint=Color(0xFFB3261E))
            Text(message,Modifier.weight(1f).padding(horizontal=8.dp),color=Color(0xFF7B1E19),fontSize=12.sp)
            IconButton(onClick=onDismiss,modifier=Modifier.size(28.dp)){Icon(Icons.Default.Close,null,tint=Color(0xFF7B1E19))}
        }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Button(onClick=onRetry,shape=RoundedCornerShape(12.dp)){Text(text("إعادة المحاولة","Retry"),fontSize=12.sp)}
            OutlinedButton(onClick=onDiscard,shape=RoundedCornerShape(12.dp)){Text(text("تجاهل العملية","Discard"),fontSize=12.sp)}
        }
    }
}
internal fun share(context:Context,content:String,chooserTitle:String="النظام المتكامل-مخزن وصيانة"){val intent=Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,content)};context.startActivity(Intent.createChooser(intent,chooserTitle))}

internal fun findLifecycleOwner(context: Context): androidx.lifecycle.LifecycleOwner? {
    var c: Context? = context
    while (c is android.content.ContextWrapper) {
        if (c is androidx.lifecycle.LifecycleOwner) return c
        c = c.baseContext
    }
    return c as? androidx.lifecycle.LifecycleOwner
}

/** Editable list of {value,text} options with clear Arabic / English labelling. */
internal fun optionRows(array: JSONArray?): List<Pair<String, String>> =
    (0 until (array?.length() ?: 0)).mapNotNull { i ->
        array?.optJSONObject(i)?.let { Pair(it.optString("value"), it.optString("text", it.optString("value"))) }
    }

internal fun optionsFromRows(rows: List<Pair<String, String>>, old: JSONArray?): JSONArray {
    val existing = mutableMapOf<String, JSONObject>()
    if (old != null) for (i in 0 until old.length()) old.optJSONObject(i)?.let { existing[it.optString("value")] = it }
    val result = JSONArray()
    val seen = HashSet<String>()
    rows.forEach { (rawKey, rawLabel) ->
        val label = rawLabel.trim()
        val key = rawKey.trim().ifBlank { label.replace(Regex("\\s+"), "_") }
        if (key.isNotBlank() && label.isNotBlank() && seen.add(key)) {
            result.put((existing[key]?.let { JSONObject(it.toString()) } ?: JSONObject()).put("value", key).put("text", label))
        }
    }
    return result
}


// v1.0.109: لغة عامة للرسائل خارج الواجهة (أخطاء، إشعارات، مزامنة خلفية)
@Volatile internal var appEnglish: Boolean = false
internal fun tr(ar: String, en: String): String = if (appEnglish) en else ar
internal fun syncAppLanguage(ctx: Context) {
    appEnglish = runCatching { ctx.getSharedPreferences("androidplus_ui", Context.MODE_PRIVATE).getBoolean("english_ui", false) }.getOrDefault(false)
}

// ───── 1.0.114: خيارات الإعدادات بالعربية والإنجليزية ─────
// كل خيار في إعدادات الصيانة: {value: الرمز, text: الاسم العربي, text_en: الاسم الإنجليزي}.
internal data class OptionRow(val key: String, val ar: String, val en: String = "")

internal fun optionRowsBi(array: JSONArray?): List<OptionRow> =
    (0 until (array?.length() ?: 0)).mapNotNull { i ->
        array?.optJSONObject(i)?.let { o ->
            val key = o.optString("value", o.optString("text"))
            if (key.isBlank()) null else OptionRow(key, o.optString("text", key), o.optString("text_en"))
        }
    }

internal fun optionsFromRowsBi(rows: List<OptionRow>, old: JSONArray?): JSONArray {
    val base = optionsFromRows(rows.map { it.key to it.ar }, old)
    val enByKey = HashMap<String, String>()
    rows.forEach { r ->
        val key = r.key.trim().ifBlank { r.ar.trim().replace(Regex("\\s+"), "_") }
        if (key.isNotBlank()) enByKey[key] = r.en.trim()
    }
    for (i in 0 until base.length()) base.optJSONObject(i)?.let { o ->
        val en = enByKey[o.optString("value")].orEmpty()
        if (en.isBlank()) o.remove("text_en") else o.put("text_en", en)
    }
    return base
}

/** يستبدل الاسم بالإنجليزي (text_en) في الوضع الإنجليزي إن وُجد. */
internal fun applyEnglishNames(rows: List<Pair<String, String>>, array: JSONArray?): List<Pair<String, String>> {
    if (!appEnglish || array == null) return rows
    val en = optionRowsBi(array).associate { it.key to it.en }
    return rows.map { (k, l) -> k to (en[k]?.takeIf { it.isNotBlank() } ?: l) }
}

@Composable internal fun BilingualOptionEditor(
    rows: List<OptionRow>, lockedKeys: Set<String>, onRows: (List<OptionRow>) -> Unit,
    addLabel: String, text: (String, String) -> String, accent: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEachIndexed { index, row ->
            val shape = RoundedCornerShape(16.dp)
            Column(
                Modifier.fillMaxWidth().clip(shape).background(Brush.linearGradient(listOf(accent.copy(alpha = .10f), accent.copy(alpha = .03f))))
                    .border(1.dp, accent.copy(alpha = .24f), shape).padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(26.dp).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) {
                        Text("${index + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text(row.ar.ifBlank { text("خيار جديد", "New option") }, Modifier.weight(1f).padding(horizontal = 8.dp), fontSize = 13.sp,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    IconButton(onClick = { onRows(rows.toMutableList().also { it.removeAt(index) }) }, modifier = Modifier.size(34.dp)) {
                        Icon(SvgIcons.Trash, contentDescription = text("حذف الخيار", "Remove option"), tint = Danger, modifier = Modifier.size(18.dp))
                    }
                }
                OutlinedTextField(row.ar, { v -> onRows(rows.toMutableList().also { it[index] = row.copy(ar = v) }) },
                    Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
                    label = { Text(text("الاسم بالعربية", "Arabic name"), fontSize = 11.sp) })
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(row.en, { v -> onRows(rows.toMutableList().also { it[index] = row.copy(en = v) }) },
                        Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
                        label = { Text(text("الاسم بالإنجليزية · English name", "English name"), fontSize = 11.sp) })
                    OutlinedTextField(row.key, { v -> onRows(rows.toMutableList().also { it[index] = row.copy(key = v) }) },
                        Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
                        readOnly = lockedKeys.contains(row.key),
                        label = { Text(text("الرمز الداخلي · Key", "Internal key"), fontSize = 11.sp) })
                }
                if (lockedKeys.contains(row.key)) Text(text("الرمز ثابت لأنه مستخدم في السجلات؛ يمكنك تغيير الاسمين.", "The key is fixed because records use it; you can change both names."), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        OutlinedButton(onClick = { onRows(rows + OptionRow("", "", "")) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, accent.copy(alpha = .5f))) {
            Icon(SvgIcons.Plus, null, Modifier.size(18.dp), tint = accent)
            Spacer(Modifier.width(6.dp))
            Text(addLabel, fontWeight = FontWeight.SemiBold, color = accent)
        }
    }
}

/** خلفية الزخرفة الماسية خلف الصفحة (نفس خلفية التطبيق وسلة المحذوفات). */
@Composable internal fun PatternColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier) {
        DiamondPatternBackground(dark = isDarkUi(), modifier = Modifier.matchParentSize())
        Column(Modifier.fillMaxSize(), content = content)
    }
}
