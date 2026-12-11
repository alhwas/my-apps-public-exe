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

// الإشعارات: Firebase، عامل المزامنة في الخلفية، نوافذ تنبيه المخزون والصيانة.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

internal suspend fun registerFcmToken(context: Context, session: Session, token: String) {
    if (token.isBlank()) return
    encryptedPrefs(context.applicationContext).edit().putString("fcm_registration_token", token).apply()
    Api.request("/notifications/devices", "POST", JSONObject().put("token", token).put("platform", "android"), session)
}
internal suspend fun unregisterFcmToken(context: Context, session: Session, token: String) {
    if (token.isBlank()) return
    Api.request("/notifications/devices", "DELETE", JSONObject().put("token", token), session)
    encryptedPrefs(context.applicationContext).edit().remove("fcm_registration_token").apply()
}
class InventoryFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val secure = encryptedPrefs(applicationContext)
                val user = secure.getString("username", null)?.trim().orEmpty()
                val secret = secure.getString("secret", null).orEmpty()
                if (user.isNotBlank() && secret.isNotBlank()) registerFcmToken(applicationContext, Session(user,secret,secure.getBoolean("admin",false),secure.getString("section","both")?:"both"), token)
            } catch (_: Exception) { }
        }
    }
    override fun onMessageReceived(message: RemoteMessage) { syncAppLanguage(applicationContext)
        super.onMessageReceived(message)
        val data=message.data
        val notificationType = data["type"].orEmpty()
        val incomingTitle=message.notification?.title?.takeIf{it.isNotBlank()}?:data["title"]?.takeIf{it.isNotBlank()}?:tr("تنبيه النظام المتكامل","Integrated System alert")
        val incomingBody=message.notification?.body?.takeIf{it.isNotBlank()}?:data["summary"]?.takeIf{it.isNotBlank()}?:data["body"].orEmpty()
        if(incomingBody.isBlank() && !notificationType.startsWith("maintenance.")) return
        AppAlerts.ensureChannel(getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
        if (notificationType.startsWith("maintenance.")) {
            val status=data["status"].orEmpty().ifBlank {
                when(notificationType) { "maintenance.in_progress" -> "in_progress"; "maintenance.completed" -> "completed"; else -> "" }
            }
            val assetType=data["assetType"].orEmpty()
            val assetName=data["assetName"].orEmpty()
            val sentAt=message.sentTime.takeIf { it > 0L } ?: 0L
            val completionAt=data["completionAt"].orEmpty().let { raw ->
                runCatching { if(raw.isBlank()) 0L else Instant.parse(raw).toEpochMilli() }.getOrDefault(0L)
            }
            val title=maintenanceNotificationTitle(status,notificationType)
            val lines=maintenanceNotificationLines(assetType,assetName,status,notificationType,sentAt,completionAt)+
                maintenanceCrewLines(data["assignedTo"].orEmpty(),data["assignedTitle"].orEmpty(),data["crew"].orEmpty())
            val body=lines.joinToString(" · ").ifBlank { title }
            val details=lines.joinToString("\n").ifBlank { title }
            val extras=Bundle().apply {
                putString("type",notificationType)
                putString("assetType",assetType)
                putString("assetName",assetName)
                putString("status",status)
                putLong("maintenanceSentAt",sentAt)
                putLong("maintenanceCompletionAt",completionAt)
                // مرجع عشوائي يفتح أمر العمل نفسه عند لمس الإشعار، دون حمل معرّف الأمر داخل الإشعار.
                data["openRef"]?.takeIf{it.isNotBlank()}?.let{putString("openRef",it)}
            }
            val stableKey=listOf(notificationType,assetType,assetName,completionAt.toString().ifBlank{sentAt.toString()}).joinToString(":")
            val ch=routePush(applicationContext,FamilyMaintenance,title,body,"maintenance:$stableKey") ?: return
            AppAlerts.post(applicationContext,"upload",title,body,stableKey.hashCode().and(0x7fffffff).coerceAtLeast(1),timeoutAfter=null,extras=extras,expandedBody=details,channel=ch)
            return
        }
        val title=incomingTitle
        val body=incomingBody
        if (notificationType.startsWith("handover.")) {
            // تسليم الشفت: لمس الإشعار يفتح بطاقة التسليم نفسها، والواجهة المفتوحة تحدّث القائمة فورًا.
            val handoverId=data["handoverId"].orEmpty()
            val extras=Bundle().apply { putString("type",notificationType); putString("handoverId",handoverId) }
            // التحديث يحدث دائمًا حتى لو كان النوع موقوفًا — الإيقاف يخص الإشعار فقط.
            Handler(Looper.getMainLooper()).post { handoverRefreshTick.intValue = handoverRefreshTick.intValue + 1 }
            val ch=routePush(applicationContext,FamilyHandover,title,body,"handover:$handoverId") ?: return
            AppAlerts.post(applicationContext,"handover",title,body,"handover:$handoverId:$notificationType".hashCode().and(0x7fffffff).coerceAtLeast(1),timeoutAfter=null,extras=extras,channel=ch)
            return
        }
        if (notificationType.startsWith("inventory.")) {
            val extras = Bundle().apply {
                putString("type", notificationType)
                listOf("itemId", "itemName", "quantityBefore", "quantityAfter", "quantity", "delta", "minimumQuantity", "lowStock", "source", "operation", "workOrderId").forEach { key -> data[key]?.let { putString(key, it) } }
            }
            val stableKey = listOf(notificationType, data["itemId"].orEmpty(), data["workOrderId"].orEmpty()).joinToString(":")
            val ch = routePush(applicationContext, FamilyInventory, title, body, "inventory:$stableKey") ?: return
            AppAlerts.post(applicationContext, "stock", title, body, stableKey.hashCode().and(0x7fffffff).coerceAtLeast(1), timeoutAfter=null, extras=extras, channel=ch)
            return
        }
        if (notificationType.startsWith("summary.")) {
            // 1.0.174: ملخص الأسبوع (للإدارة والمراقبين) — لمسه يفتح نافذة الملخص المحسوبة من بيانات التطبيق.
            val week=data["week"].orEmpty()
            val extras=Bundle().apply{ putString("type",notificationType); putString("week",week) }
            val ch=routePush(applicationContext,FamilySummary,title,body,"summary:$week") ?: return
            AppAlerts.post(applicationContext,"upload",title,body,("summary:$week").hashCode().and(0x7fffffff).coerceAtLeast(1),timeoutAfter=null,extras=extras,channel=ch)
            return
        }
        if(notificationType=="app.error") {
            // 1.0.108: عطل جديد في التطبيق (للمشرف) — لمس الإشعار يفتح سجل الأعطال على العطل نفسه.
            val fp=data["fingerprint"].orEmpty()
            val extras=Bundle().apply{putString("type","app.error");putString("fingerprint",fp)}
            AppAlerts.post(applicationContext,"upload",title,body,("app.error:$fp").hashCode().and(0x7fffffff).coerceAtLeast(1),timeoutAfter=null,extras=extras)
            return
        }
        if(data["type"]=="app.update") {
            // 1.0.152: السيرفر يرسل إشعار الإصدار الجديد لكل الأجهزة؛ من ثبّت هذا الإصدار (أو أحدث) لا يُنبَّه.
            val offered=data["version"].orEmpty().trim()
            val installed=runCatching{ packageManager.getPackageInfo(packageName,0).versionName }.getOrNull().orEmpty().takeWhile{ it.isDigit() || it=='.' }.trimEnd('.')
            if(offered.isNotBlank() && installed.isNotBlank() && runCatching{ compareInventoryVersions(offered,installed) <= 0 }.getOrDefault(false)) return
            // نفس الإصدار يستبدل إشعاره السابق؛ لمس الإشعار يفتح التطبيق ونافذة التحديث.
            val extras=Bundle().apply{putString("type","app.update");putString("version",data["version"].orEmpty())}
            if(isAndroidPlusForeground()) requestUpdatePrompt(applicationContext)
            val ch=routePush(applicationContext,FamilyUpdates,title,body,"update:"+data["version"].orEmpty()) ?: return
            AppAlerts.post(applicationContext,"upload",title,body,("app.update:"+data["version"].orEmpty()).hashCode().and(0x7fffffff).coerceAtLeast(1),timeoutAfter=null,extras=extras,channel=ch)
            return
        }
        if(data["type"]=="usage.alert") {
            // 1.0.176: تنبيه استهلاك الخادم (للأدمن) — مفتاح ثابت لكل يوم ومستوى فلا يتكرر الإشعار.
            AppAlerts.post(applicationContext,"upload",title,body,("usage:"+data["key"].orEmpty()).hashCode().and(0x7fffffff).coerceAtLeast(1),timeoutAfter=null)
            return
        }
        val stableKey=data["itemId"]?:System.currentTimeMillis().toString()
        AppAlerts.post(applicationContext,"upload",title,body,stableKey.hashCode().and(0x7fffffff).coerceAtLeast(1),timeoutAfter=null)
    }
}

class OfflineOutboxSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result { syncAppLanguage(applicationContext)
        ErrorReporter.install(applicationContext)
        val actor = inputData.getString("actor")?.trim().orEmpty()
        if (actor.isBlank()) return Result.failure()
        DataCache.init(applicationContext)
        val secure = try { encryptedPrefs(applicationContext) } catch (_: Exception) { return Result.retry() }
        val currentActor = secure.getString("username", null)?.trim().orEmpty()
        val secret = secure.getString("secret", null).orEmpty()
        // Never replay a queued action using another account's session.
        if (currentActor != actor || secret.isBlank()) return Result.success()
        val session = Session(currentActor, secret, secure.getBoolean("admin", false), secure.getString("section", "both") ?: "both")
        val prefs = applicationContext.getSharedPreferences("androidplus_data_cache", Context.MODE_PRIVATE)
        val outcome = syncOfflineOutboxNow(prefs, actor, session, applicationContext)
        notifyConfirmedUploads(applicationContext, prefs, actor)
        return when (outcome) {
            OutboxSyncResult.RETRY -> Result.retry()
            else -> Result.success()
        }
    }
}

/** يزداد عند وصول/لمس إشعار «تحديث جديد» ليعيد الواجهة فحص version.json وإظهار نافذة التحديث. */
internal val updatePromptTick = mutableIntStateOf(0)
internal const val UPDATE_PROMPT_PENDING_KEY = "update_prompt_pending"
internal data class StockNotificationPayload(
    val type: String, val itemId: Long, val itemName: String,
    val quantityBefore: Int?, val quantityAfter: Int?, val delta: Int?,
    val minimumQuantity: Int?, val lowStock: Boolean, val source: String, val workOrderId: String
)
internal val stockAlertTick = mutableIntStateOf(0)
internal val pendingStockAlert = mutableStateOf<StockNotificationPayload?>(null)
internal data class MaintenanceNotificationPayload(
    val type:String, val assetType:String, val assetName:String, val status:String, val sentAtMillis:Long, val completionAtMillis:Long
)
internal val maintenanceAlertTick = mutableIntStateOf(0)
internal val pendingMaintenanceAlert = mutableStateOf<MaintenanceNotificationPayload?>(null)
internal fun maintenancePayloadFromIntent(intent:Intent?):MaintenanceNotificationPayload? {
    val type=intent?.getStringExtra("type")?.takeIf{it.startsWith("maintenance.")}?:return null
    return MaintenanceNotificationPayload(type,intent.getStringExtra("assetType").orEmpty(),intent.getStringExtra("assetName").orEmpty(),
        intent.getStringExtra("status").orEmpty(),intent.getLongExtra("maintenanceSentAt",0L),intent.getLongExtra("maintenanceCompletionAt",0L))
}
internal fun requestMaintenanceAlert(intent:Intent?) {
    maintenancePayloadFromIntent(intent)?.let{pendingMaintenanceAlert.value=it;maintenanceAlertTick.intValue++}
}
internal fun stockPayloadFromIntent(intent: Intent?): StockNotificationPayload? {
    val type = intent?.getStringExtra("type")?.takeIf { it.startsWith("inventory.") } ?: return null
    val before = intent.getStringExtra("quantityBefore")?.toIntOrNull()
    val after = (intent.getStringExtra("quantityAfter") ?: intent.getStringExtra("quantity"))?.toIntOrNull()
    return StockNotificationPayload(type, intent.getStringExtra("itemId")?.toLongOrNull() ?: 0L,
        intent.getStringExtra("itemName").orEmpty(), before, after,
        intent.getStringExtra("delta")?.toIntOrNull(), intent.getStringExtra("minimumQuantity")?.toIntOrNull(),
        intent.getStringExtra("lowStock").equals("true", true) || type == "inventory.low_stock",
        intent.getStringExtra("source").orEmpty(), intent.getStringExtra("workOrderId").orEmpty())
}
internal fun requestUpdatePrompt(context: Context) {
    context.getSharedPreferences("androidplus_ui", Context.MODE_PRIVATE).edit().putBoolean(UPDATE_PROMPT_PENDING_KEY, true).apply()
    updatePromptTick.intValue = updatePromptTick.intValue + 1
}
internal fun requestStockAlert(intent: Intent?) {
    stockPayloadFromIntent(intent)?.let { pendingStockAlert.value = it; stockAlertTick.intValue++ }
}
/** v1.0.94: لمس الإشعار يفتح العنصر نفسه. يبقى الطلب معلّقًا حتى تتوفر الجلسة (بعد تسجيل الدخول إن لزم). */
internal data class NotificationOpenRequest(val kind: String, val id: Long, val ref: String)
internal val notificationOpenTick = mutableIntStateOf(0)
internal val pendingNotificationOpen = mutableStateOf<NotificationOpenRequest?>(null)
internal val handoverRefreshTick = mutableIntStateOf(0)
internal fun requestNotificationOpen(intent: Intent?): Boolean {
    val type = intent?.getStringExtra("type").orEmpty()
    val request = when {
        type.startsWith("handover.") -> intent?.getStringExtra("handoverId")?.toLongOrNull()?.takeIf { it > 0L }?.let { NotificationOpenRequest("handover", it, "") }
        type.startsWith("maintenance.") -> intent?.getStringExtra("openRef")?.takeIf { it.isNotBlank() }?.let { NotificationOpenRequest("ref", 0L, it) }
        type == "app.error" -> NotificationOpenRequest("error", 0L, intent?.getStringExtra("fingerprint").orEmpty())
        type.startsWith("summary.") -> NotificationOpenRequest("summary", 0L, "")
        else -> null
    } ?: return false
    pendingNotificationOpen.value = request
    notificationOpenTick.intValue = notificationOpenTick.intValue + 1
    return true
}
/** إشعارات الحفظ والحذف والأخطاء: قناة مستقلة بأهمية متوسطة؛ الصوت يصدر من التطبيق نفسه (يتبع زر الصوت) لتفادي التكرار. */
internal fun isAndroidPlusForeground(): Boolean = try {
    androidx.lifecycle.ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED)
} catch (_:Exception) { false }

@Composable
internal fun StockNotificationDialog(
    alert: StockNotificationPayload, english: Boolean, reduceMotion: Boolean,
    onDismiss: () -> Unit, onOpenInventory: () -> Unit
) {
    val low = alert.lowStock
    val accent = if (low) Color(0xFFCE3C32) else Color(0xFF16866B)
    val transition = rememberInfiniteTransition(label="stock_alert_motion")
    val animatedPulse by transition.animateFloat(0.96f, 1.04f,
        animationSpec=infiniteRepeatable(animation=tween(850), repeatMode=RepeatMode.Reverse),
        label="stock_alert_pulse")
    val pulse = if (reduceMotion) 1f else animatedPulse
    val isNew = alert.type == "inventory.item_added"
    val action = when {
        alert.type == "inventory.low_stock" -> if (english) "Low stock" else "مخزون منخفض"
        isNew -> if (english) "New item added" else "إضافة صنف جديد"
        alert.source == "maintenance_part" || alert.delta == null || alert.delta < 0 -> if (english) "Issued" else "صرف"
        else -> if (english) "Added" else "إضافة"
    }
    val item = alert.itemName.ifBlank { if (english) "Inventory item" else "صنف بالمخزون" }
    AlertDialog(
        onDismissRequest=onDismiss,
        icon={
            Box(Modifier.size(58.dp).clip(CircleShape).background(accent.copy(alpha=.10f)), contentAlignment=Alignment.Center) {
                Icon(SvgIcons.Inventory, contentDescription=null, tint=accent,
                    modifier=Modifier.size(34.dp).graphicsLayer { scaleX=pulse; scaleY=pulse })
            }
        },
        title={ Text(action, color=accent, fontWeight=FontWeight.Bold) },
        text={DialogNoticeHost();
            Column(verticalArrangement=Arrangement.spacedBy(10.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                Text(item, fontSize=18.sp, fontWeight=FontWeight.Bold, textAlign=TextAlign.Center, color=MaterialTheme.colorScheme.onSurface)
                if (alert.quantityBefore != null && alert.quantityAfter != null) {
                    Text(if (english) "Before ${alert.quantityBefore}  →  After ${alert.quantityAfter}" else "قبل ${alert.quantityBefore}  ·  بعد ${alert.quantityAfter}",
                        fontSize=16.sp, fontWeight=FontWeight.SemiBold, color=MaterialTheme.colorScheme.onSurface)
                } else if (alert.quantityAfter != null) {
                    Text(if (english) "Available: ${alert.quantityAfter}" else "المتوفر: ${alert.quantityAfter}", fontSize=15.sp, fontWeight=FontWeight.SemiBold)
                }
                if (alert.minimumQuantity != null) {
                    Text(if (english) "Remaining ${alert.quantityAfter ?: "—"} · minimum ${alert.minimumQuantity}" else "المتبقي ${alert.quantityAfter ?: "—"} · الحد الأدنى ${alert.minimumQuantity}",
                        fontSize=12.sp, color=if (low) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (low) Text(if (english) "Restock soon — this item is at or below its minimum." else "يحتاج الصنف إلى إعادة تعبئة؛ الكمية عند الحد الأدنى أو أقل.",
                    modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha=.09f)).padding(10.dp),
                    color=accent, fontWeight=FontWeight.Bold, fontSize=13.sp, textAlign=TextAlign.Center)
            }
        },
        confirmButton={ TextButton(onClick=onOpenInventory) { Text(if (english) "Open item" else "فتح الصنف", color=accent) } },
        dismissButton={ TextButton(onClick=onDismiss) { Text(if (english) "Close" else "إغلاق") } }
    )
}

@Composable
internal fun MaintenanceNotificationDialog(
    alert:MaintenanceNotificationPayload, english:Boolean, reduceMotion:Boolean, onDismiss:()->Unit, onOpenMaintenance:()->Unit
) {
    val accent=Color(0xFF16866B)
    val transition=rememberInfiniteTransition(label="maintenance_svg_motion")
    val angle by transition.animateFloat(-16f,16f,animationSpec=infiniteRepeatable(tween(900),RepeatMode.Reverse),label="maintenance_wrench_angle")
    val pulse by transition.animateFloat(0.88f,1.12f,animationSpec=infiniteRepeatable(tween(760),RepeatMode.Reverse),label="maintenance_wrench_pulse")
    val ringScale by transition.animateFloat(0.82f,1.30f,animationSpec=infiniteRepeatable(tween(1050),RepeatMode.Restart),label="maintenance_svg_ring_scale")
    val ringAlpha by transition.animateFloat(0.64f,0.04f,animationSpec=infiniteRepeatable(tween(1050),RepeatMode.Restart),label="maintenance_svg_ring_alpha")
    val actualAngle=if(reduceMotion)0f else angle
    val actualPulse=if(reduceMotion)1f else pulse
    val eventTitle=maintenanceNotificationTitle(alert.status,alert.type)
    val notificationLines=maintenanceNotificationLines(alert.assetType,alert.assetName,alert.status,alert.type,alert.sentAtMillis,alert.completionAtMillis)
    val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)}
    AlertDialog(
        onDismissRequest=onDismiss,
        icon={
            Box(Modifier.size(76.dp),contentAlignment=Alignment.Center){
                if(!reduceMotion) Box(Modifier.size(58.dp).graphicsLayer{scaleX=ringScale;scaleY=ringScale;alpha=ringAlpha}.border(2.dp,accent,CircleShape))
                Box(Modifier.size(54.dp).clip(CircleShape).background(accent.copy(alpha=.11f)),contentAlignment=Alignment.Center){
                    Icon(SvgIcons.Wrench,contentDescription=null,tint=accent,modifier=Modifier.size(33.dp).graphicsLayer{rotationZ=actualAngle;scaleX=actualPulse;scaleY=actualPulse})
                }
            }
        },
        title={Text(eventTitle,color=accent,fontWeight=FontWeight.Bold)},
        text={DialogNoticeHost();
            Column(Modifier.fillMaxWidth().heightIn(max=380.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                notificationLines.forEachIndexed { index,line ->
                    val icon=when(index){0->SvgIcons.Wrench;1->Icons.Default.Info;else->Icons.Default.Schedule}
                    NotificationDetailLine(icon,line,accent)
                }
            }
        },
        confirmButton={TextButton(onClick=onOpenMaintenance){Text(if(english)"Open maintenance" else "فتح الصيانة",color=accent)}},
        dismissButton={TextButton(onClick=onDismiss){Text(if(english)"Close" else "إغلاق")}}
    )
}

@Composable
internal fun NotificationDetailLine(icon:ImageVector,label:String,accent:Color) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.48f)).padding(horizontal=10.dp,vertical=8.dp),verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Icon(icon,null,tint=accent,modifier=Modifier.size(17.dp))
        Text(label,fontSize=13.sp,lineHeight=18.sp,color=MaterialTheme.colorScheme.onSurface)
    }
}

internal fun maintenanceNotificationTitle(status:String,type:String):String {
    val normalized=status.trim().lowercase(Locale.ROOT)
    return when {
        normalized in setOf("completed","complete") || type.endsWith(".completed") -> tr("تم عمل صيانة","Maintenance completed")
        normalized in setOf("in_progress","in progress","working") || type.endsWith(".in_progress") -> tr("صيانة قيد التنفيذ","Maintenance in progress")
        else -> tr("صيانة جديدة","New maintenance")
    }
}
internal fun maintenanceNotificationLines(assetType:String,assetName:String,status:String,type:String,sentAtMillis:Long,completionAtMillis:Long):List<String> = buildList {
    val completed=type.endsWith(".completed") || status.trim().lowercase(Locale.ROOT) in setOf("completed","complete","closed","done","مكتمل","مكتملة","منجز","منجزة")
    if(completed) {
        if(assetType.isNotBlank()) add(tr("نوع المعدة: ${assetType.trim()}","Equipment type: ${assetType.trim()}"))
        add(tr("مكتمل","Completed"))
        if(completionAtMillis>0L) add("${tr("التاريخ والوقت","Date & time")}: ${java.text.SimpleDateFormat("yyyy/MM/dd HH:mm",Locale("ar")).format(Date(completionAtMillis))}")
    } else {
        val equipment=assetType.trim().ifBlank { assetName.trim() }
        if(equipment.isNotBlank()) add("${if(assetType.isNotBlank())tr("نوع المعدة","Equipment type") else tr("المعدة","Equipment")}: $equipment")
        val actualStatus=status.trim().ifBlank {
            when { type.endsWith(".in_progress") -> "in_progress"; else -> "" }
        }
        if(actualStatus.isNotBlank()) add("${tr("الحالة","Status")}: ${maintenanceStatusText(actualStatus,appEnglish)}")
        if(sentAtMillis>0L) add("${tr("تاريخ ووقت الإشعار","Notified at")}: ${java.text.SimpleDateFormat("yyyy/MM/dd HH:mm",Locale("ar")).format(Date(sentAtMillis))}")
    }
}

internal fun maintenanceStatusText(status:String,english:Boolean):String=when(status.trim().lowercase(Locale.ROOT)){
    "open","new","pending"->if(english)"New" else "جديد"
    "in_progress","in progress","working"->if(english)"In progress" else "قيد التنفيذ"
    "completed","complete"->if(english)"Completed" else "مكتمل"
    "closed"->if(english)"Closed" else "مغلق"
    else->status
}

/**
 * 1.0.147: مسار واحد لإشعارات السيرفر حسب إعدادات «الإشعارات»:
 * موقوف → لا شيء. غير ذلك → يُسجَّل في قائمة الجرس، ثم القناة المناسبة، أو لا إشعار نظام في وضع «داخل التطبيق».
 * يرجع null عندما لا يُعرض إشعار نظام.
 */
internal fun routePush(context: Context, family: String, title: String, body: String, eventId: String): String? {
    if (!AlertDisplayStore.enabled(context, family)) return null
    LocalAlertStore.record(context, LocalAlertPayload(family, eventId, title, body, "", 0L))
    return when (AlertDisplayStore.mode(context, family)) {
        AlertModeInApp -> null
        AlertModeSoundOnly -> AppAlerts.PUSH_SOUND
        else -> AppAlerts.PUSH_BANNER
    }
}

internal object AppAlerts {
    private const val CHANNEL = "androidplus_alerts_v2"
    private val ids = java.util.concurrent.atomic.AtomicInteger(5200)
    fun ensureChannel(nm: NotificationManager) {
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(
            NotificationChannel(CHANNEL, tr("تنبيهات النظام المتكامل","Integrated System alerts"), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = tr("إشعارات الحفظ والحذف والأخطاء","Save, delete and error notifications")
                setSound(null, null)
                enableVibration(false)
            }
        )
    }
    // 1.0.147: قناتان لإشعارات السيرفر حسب طريقة العرض المختارة (شريط وصوت / صوت فقط) بصوت notif_shine.
    const val PUSH_BANNER = "androidplus_push_v3"
    const val PUSH_SOUND = "androidplus_push_v3_sound"
    fun ensurePushChannels(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val sound = Uri.parse("android.resource://" + context.packageName + "/" + R.raw.notif_shine)
            val attrs = AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
            fun make(id: String, name: String, importance: Int) = NotificationChannel(id, name, importance).apply {
                description = tr("الصيانة والمخزون والتسليم والتحديثات", "Maintenance, inventory, handover and updates"); setSound(sound, attrs); enableVibration(true)
            }
            nm.createNotificationChannel(make(PUSH_BANNER, tr("إشعارات النظام", "System notifications"), NotificationManager.IMPORTANCE_HIGH))
            nm.createNotificationChannel(make(PUSH_SOUND, tr("إشعارات النظام — صوت فقط", "System notifications — sound only"), NotificationManager.IMPORTANCE_DEFAULT))
        } catch (_: Exception) {}
    }
    fun post(context: Context, kind: String, title: String, body: String, notificationId: Int? = null, timeoutAfter: Long? = 8000L, extras: Bundle? = null, expandedBody:String?=null, channel: String = CHANNEL) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            ensureChannel(nm)
            val icon = when (kind) { "delete" -> android.R.drawable.ic_menu_delete; "error" -> android.R.drawable.stat_notify_error; "upload" -> android.R.drawable.stat_sys_upload_done; "stock" -> android.R.drawable.ic_menu_sort_by_size; else -> android.R.drawable.ic_menu_save }
            val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP; if (extras != null) putExtras(extras) }
            val pending = launch?.let { android.app.PendingIntent.getActivity(context, notificationId ?: 0, it, android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT) }
            if (channel != CHANNEL) ensurePushChannels(context)
            val builder = Notification.Builder(context, channel).setSmallIcon(icon).setContentTitle(title).setContentText(body)
                .setStyle(Notification.BigTextStyle().setBigContentTitle(title).bigText(expandedBody?.takeIf{it.isNotBlank()}?:body)).setAutoCancel(true)
                .setCategory(Notification.CATEGORY_STATUS).setVisibility(Notification.VISIBILITY_PRIVATE)
                .setColor(if (kind == "stock" || kind == "handover") android.graphics.Color.rgb(22, 134, 107) else android.graphics.Color.rgb(30, 64, 175))
            timeoutAfter?.let(builder::setTimeoutAfter)
            if (pending != null) builder.setContentIntent(pending)
            nm.notify(notificationId ?: ids.incrementAndGet(), builder.build())
        } catch (_: Exception) {}
    }
}

internal object AppDownloadNotices {
    private const val CHANNEL="androidplus_downloads"
    private val ids=java.util.concurrent.atomic.AtomicInteger(3200)
    fun newId():Int=ids.incrementAndGet()
    private fun manager(context:Context):NotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private fun ensureChannel(context:Context) {
        if(Build.VERSION.SDK_INT>=26) manager(context).createNotificationChannel(NotificationChannel(CHANNEL,tr("تنزيلات النظام المتكامل","Integrated System downloads"),NotificationManager.IMPORTANCE_LOW).apply{description=tr("تقدم واكتمال حفظ التقارير والملفات","Report and file save progress")})
    }
    private fun post(context:Context,id:Int,title:String,body:String,progress:Int?=null,max:Int=0,done:Boolean=false) {
        if(Build.VERSION.SDK_INT>=33&&context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return
        try {
            ensureChannel(context)
            val builder=Notification.Builder(context,CHANNEL).setSmallIcon(if(done)android.R.drawable.stat_sys_download_done else android.R.drawable.stat_sys_download).setContentTitle(title).setContentText(body).setOnlyAlertOnce(true).setAutoCancel(done)
            if(done) {
                builder.setOngoing(false)
                try {
                    val open=Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    builder.setContentIntent(android.app.PendingIntent.getActivity(context,id,open,android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT))
                } catch(_:Exception){}
            } else if(progress!=null) {
                builder.setProgress(max,progress,max<=0).setOngoing(true)
            }
            manager(context).notify(id,builder.build())
        } catch(_:Exception){}
    }
    /** Indeterminate "in progress" notification, shown immediately when work starts. */
    fun start(context:Context,key:String,title:String,body:String) { post(context,key.hashCode(),title,body,0,0,false) }
    fun progress(context:Context,key:String,title:String,page:Int,total:Int) { post(context,key.hashCode(),title,"${page+1} / $total",page,total,false) }
    fun progressText(context:Context,key:String,title:String,body:String,done:Int,total:Int) { post(context,key.hashCode(),title,body,done,total,false) }
    fun complete(context:Context,key:String,title:String,body:String) { post(context,key.hashCode(),title,body,null,0,true); UiSound.play(context,"save") }
    fun cancel(context:Context,key:String) { try{manager(context).cancel(key.hashCode())}catch(_:Exception){} }
    fun saved(context:Context,title:String,body:String) { post(context,newId(),title,body,null,0,true); UiSound.play(context,"save") }
}

/** 1.0.113: أسطر الإشعار الإضافية — المسؤول ومسماه، وطاقم المساعدين، وعدد المنفذين. */
internal fun maintenanceCrewLines(assignedTo:String,assignedTitle:String,crewJson:String):List<String> = buildList {
    val owner=assignedTo.trim()
    if(owner.isNotBlank()) add("${tr("المسؤول","Owner")}: ${nameWithTitle(owner,jobTitleDisplay(assignedTitle,appEnglish))}")
    val crew=runCatching{ maintenanceTeam(JSONObject().put("team",JSONArray(crewJson))) }.getOrDefault(emptyList())
    if(crew.isNotEmpty()){
        add("${tr("الطاقم","Crew")}: ${crew.joinToString(if(appEnglish)", " else "، "){"${it.name} (${crewRoleLabel(it.role,appEnglish)})"}}")
        add("${tr("عدد المنفذين","Workers")}: ${1+crew.size}")
    }
}
