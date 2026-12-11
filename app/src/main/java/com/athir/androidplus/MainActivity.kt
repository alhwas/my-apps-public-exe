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
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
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

// نقطة الدخول: MainActivity + AndroidPlusContent (حالة التطبيق والتنقل والشاشات).
// بقية الكود موزّع على ملفات الحزمة نفسها؛ راجع STRUCTURE-AR.md.

class MainActivity : ComponentActivity() {
    private fun handleNotificationIntent(intent: Intent?) {
        when {
            intent?.getStringExtra("type") == "app.update" -> requestUpdatePrompt(applicationContext)
            intent?.getStringExtra("type")?.startsWith("handover.") == true -> requestNotificationOpen(intent)
            intent?.getStringExtra("type") == "app.error" -> requestNotificationOpen(intent)
            // الإشعار الحديث يحمل مرجعًا يفتح أمر العمل مباشرة؛ الإشعارات الأقدم تعرض نافذة الملخص كما كانت.
            intent?.getStringExtra("type")?.startsWith("maintenance.") == true -> if (!requestNotificationOpen(intent)) requestMaintenanceAlert(intent)
            intent?.getStringExtra("type") == "local.alert" -> requestLocalAlert(intent)
            else -> requestStockAlert(intent)
        }
    }
    // 1.0.118: يظهر التطبيق بالكامل بملء الشاشة — إخفاء شريطي النظام العلوي والسفلي مع إظهار مؤقت عند السحب من الحافة.
    // 1.0.120: شريطا النظام ظاهران دائمًا (الساعة والإشعارات)، والتطبيق يمتد تحتهما (يفرضه أندرويد 15 أصلًا)
    // ويترك لكل شريط مساحته بالضبط عبر WindowInsets، فلا تداخل على أي هاتف.
    private fun setupSystemBars() {
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).show(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
    }
    override fun onResume() { super.onResume(); setupSystemBars(); GuideButtons.recordUse(applicationContext); appResumeTick.intValue++ }
    override fun onCreate(savedInstanceState: Bundle?) { ErrorReporter.install(applicationContext); syncAppLanguage(applicationContext); super.onCreate(savedInstanceState); window.statusBarColor = android.graphics.Color.TRANSPARENT; ImageCache.init(applicationContext); DataCache.init(applicationContext); runCatching { AppAlerts.ensureChannel(getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager) }; if (savedInstanceState == null) handleNotificationIntent(intent); setupSystemBars(); setContent { AndroidPlusApp() } }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); handleNotificationIntent(intent) }
}


@Composable
internal fun AndroidPlusApp() {
    val ctx = LocalContext.current
    var securePrefs by remember { mutableStateOf<android.content.SharedPreferences?>(null) }
    LaunchedEffect(Unit) { AppAlerts.ensureChannel(ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager); securePrefs = withContext(Dispatchers.IO) { encryptedPrefs(ctx) } }
    val ready = securePrefs
    if (ready == null) {
        Box(Modifier.fillMaxSize().background(Navy), contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.app_logo), contentDescription = null, modifier = Modifier.size(96.dp).clip(RoundedCornerShape(24.dp)))
        }
    } else AndroidPlusContent(ready)
}

@Composable
internal fun AndroidPlusContent(prefs: android.content.SharedPreferences) {
    val ctx = LocalContext.current
    var page by rememberSaveable { mutableStateOf("home") }
    val scope = rememberCoroutineScope()
    val uiPrefs = remember { ctx.getSharedPreferences("androidplus_ui", Context.MODE_PRIVATE) }
    val cachePrefs = remember { ctx.getSharedPreferences("androidplus_data_cache", Context.MODE_PRIVATE) }
    var session by remember { mutableStateOf(prefs.getString("username", null)?.let { u -> prefs.getString("secret", null)?.let { Session(u, it, prefs.getBoolean("admin", false), prefs.getString("section", "both") ?: "both", prefs.getBoolean("viewer", false), prefs.getBoolean("permReports", true), prefs.getBoolean("permExport", true)) } }) }
    val installedAppVersion = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "—" }.getOrDefault("—") }
    // Transient UI status must not be restored from a stale/corrupt saved-state slot.
    var updateStatus by remember { mutableStateOf("idle") }
    var latestUpdateVersion by rememberSaveable { mutableStateOf("") }
    var latestUpdateUrl by rememberSaveable { mutableStateOf("") }
    var updateStatusMessage by rememberSaveable { mutableStateOf("") }
    var showUpdateDialog by rememberSaveable { mutableStateOf(false) }
    var showWeeklySummary by rememberSaveable { mutableStateOf(false) } // 1.0.174: ملخص الأسبوع (من الإشعار أو الجرس أو التقارير)
    // 1.0.173: متابعة تقدّم تحديث APK من Android DownloadManager (مصدر الحالة الوحيد)
    var updateProgress by remember { mutableIntStateOf(0) }
    var updateBytes by remember { mutableStateOf(0L to 0L) }
    var updatePollJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var stockNotification by remember { mutableStateOf<StockNotificationPayload?>(null) }
    var maintenanceNotification by remember { mutableStateOf<MaintenanceNotificationPayload?>(null) }
    var localAlert by remember { mutableStateOf<LocalAlertPayload?>(null) }
    LaunchedEffect(stockAlertTick.intValue) {
        pendingStockAlert.value?.let { stockNotification = it; pendingStockAlert.value = null }
    }
    LaunchedEffect(maintenanceAlertTick.intValue) {
        pendingMaintenanceAlert.value?.let { maintenanceNotification=it; pendingMaintenanceAlert.value=null }
    }
    LaunchedEffect(localAlertTick.intValue) {
        pendingLocalAlert.value?.let { localAlert = it; pendingLocalAlert.value = null }
    }

    /** 1.0.173: متابعة واحدة لتنزيل التحديث — تقرأ حالة الخدمة من التفضيلات كل ثانية تقريبًا حتى ينتهي (تعمل أيضًا بعد إعادة فتح التطبيق). */
    fun followInventoryUpdateDownload() {
        val token = uiPrefs.getLong(UPDATE_DOWNLOAD_ID_KEY, -1L)
        val version = uiPrefs.getString(UPDATE_DOWNLOAD_VERSION_KEY, "").orEmpty()
        if (updatePollJob?.isActive == true || token < 0L || version.isBlank()) return
        updatePollJob = scope.launch {
            while (true) {
                val st = withContext(Dispatchers.IO) { queryUpdateDownload(ctx, version) }
                if (st != null) { updateProgress = st.progress; updateBytes = st.soFar to st.total }
                when (st?.status) {
                    UPDATE_STATUS_SUCCESSFUL -> { updateStatus = "downloaded"; updateStatusMessage = tr("اكتمل التنزيل؛ اضغط «تثبيت التحديث».","Download complete; tap “Install update”."); break }
                    null, UPDATE_STATUS_FAILED -> {
                        removeUpdateDownload(ctx, token); uiPrefs.edit().remove(UPDATE_DOWNLOAD_ID_KEY).remove(UPDATE_DOWNLOAD_VERSION_KEY).apply()
                        if (st == null) { if (updateStatus == "downloading" || updateStatus == "downloaded") { updateStatus = "available"; updateStatusMessage = tr("أُلغي التنزيل؛ اضغط «تحديث» للبدء من جديد.","The download was removed; tap Update to start again.") } }
                        else { updateStatus = "error"; updateStatusMessage = tr("تعذر تنزيل التحديث (رمز ${st.reason}). تأكد من الإنترنت وأعد المحاولة.","Update download failed (code ${st.reason}). Check the connection and try again.") }
                        break
                    }
                    else -> { updateStatus = "downloading"; updateStatusMessage = tr("جارٍ تنزيل التحديث…","Downloading the update…") }
                }
                delay(700)
            }
        }
    }

    /** يحذف تنزيلًا سابقًا (لإصدار آخر أو بعد التثبيت) مع ملفه. */
    fun discardInventoryUpdateDownload() {
        updatePollJob?.cancel(); updatePollJob = null
        val id = uiPrefs.getLong(UPDATE_DOWNLOAD_ID_KEY, -1L)
        if (id >= 0L) removeUpdateDownload(ctx, id)
        uiPrefs.edit().remove(UPDATE_DOWNLOAD_ID_KEY).remove(UPDATE_DOWNLOAD_VERSION_KEY).apply()
        updateProgress = 0; updateBytes = 0L to 0L
    }

    /** silent=true: فحص تلقائي بلا حالة «جارٍ الفحص» ولا رسالة خطأ؛ force=true (إشعار/لمس) يتجاوز «لاحقًا» السابق. */
    fun checkInventoryUpdates(silent: Boolean = false, force: Boolean = false) {
        if (updateStatus == "checking" || updateStatus == "downloading") return
        if (!silent) { updateStatus = "checking"; updateStatusMessage = tr("جارٍ الاتصال بملف التحديثات…","Contacting the update file…") }
        scope.launch {
            try {
                val manifest = withContext(Dispatchers.IO) { fetchInventoryUpdateManifest() }
                uiPrefs.edit().putLong("update_last_check", System.currentTimeMillis()).apply()
                latestUpdateVersion = manifest.version
                latestUpdateUrl = manifest.downloadLink
                if (compareInventoryVersions(manifest.version, installedAppVersion) > 0) {
                    if (uiPrefs.getString(UPDATE_DOWNLOAD_VERSION_KEY, "") != manifest.version) discardInventoryUpdateDownload()
                    if (updatePollJob?.isActive != true) {
                        updateStatus = "available"
                        updateStatusMessage = tr("يتوفر إصدار أحدث؛ اضغط «تحديث» ليبدأ مدير تنزيلات Android.","A newer version is available; tap Update to start Android DownloadManager.")
                        followInventoryUpdateDownload()
                    }
                    if (force || uiPrefs.getString("update_dismissed_version", "") != manifest.version) showUpdateDialog = true
                } else {
                    discardInventoryUpdateDownload()
                    updateStatus = "current"
                    updateStatusMessage = tr("أنت على أحدث إصدار متاح (${installedAppVersion}).","You're on the latest version (${installedAppVersion}).")
                }
            } catch (e: Exception) {
                if (!silent) { updateStatus = "error"; updateStatusMessage = e.localizedMessage ?: tr("تعذر التحقق الآن؛ حاول مجددًا عند توفر الإنترنت.","Couldn't check now; try again when online.") }
                else if (updateStatus == "checking") updateStatus = "idle"
            }
        }
    }

    /** 1.0.173: لا يُفتح المتصفح أبدًا عند فشل التثبيت — يظهر خطأ داخل التطبيق فقط. أُزيل مسار المتصفح القديم (منذ 1.0.99) لأنه كان يفتح رابط GitHub في Chrome ويظهر 404. */
    fun openInventoryUpdateInBrowser() {
        updateStatus = "error"
        updateStatusMessage = tr("تعذر فتح المثبّت؛ تأكد من اكتمال التنزيل وأعد المحاولة.", "Couldn't open the installer; make sure the download completed and try again.")
    }

    /** 1.0.173: تنزيل APK مباشرة بواسطة Android DownloadManager مع متابعة التقدم. */
    fun downloadInventoryUpdate() {
        val link = latestUpdateUrl; val version = latestUpdateVersion
        if (link.isBlank() || version.isBlank()) { checkInventoryUpdates(force = true); return }
        if (updatePollJob?.isActive == true) { showUpdateDialog = true; return }
        try {
            discardInventoryUpdateDownload()
            val id = enqueueUpdateApk(ctx, link, version)
            uiPrefs.edit().putLong(UPDATE_DOWNLOAD_ID_KEY, id).putString(UPDATE_DOWNLOAD_VERSION_KEY, version).apply()
            updateStatus = "downloading"
            updateStatusMessage = tr("جارٍ تنزيل التحديث…","Downloading the update…")
            showUpdateDialog = true
            followInventoryUpdateDownload()
        } catch (e: Exception) { updateStatus = "error"; updateStatusMessage = e.localizedMessage ?: tr("تعذر بدء التنزيل.","Couldn't start the download.") }
    }

    /** 1.0.173: تثبيت مباشر — فحص الملف (نفس الحزمة والتوقيع)، ثم «السماح من هذا المصدر» أول مرة، ثم نافذة تثبيت أندرويد. */
    fun installDownloadedInventoryUpdate() {
        val id = uiPrefs.getLong(UPDATE_DOWNLOAD_ID_KEY, -1L)
        if (id < 0L) { downloadInventoryUpdate(); return }
        scope.launch { val o = startUpdateInstall(ctx, uiPrefs, id, uiPrefs.getString(UPDATE_DOWNLOAD_VERSION_KEY, "").orEmpty()); updateStatusMessage = updateInstallMessage(o)
            when (o) { UpdateInstallOutcome.MISSING, UpdateInstallOutcome.WRONG_FILE -> { discardInventoryUpdateDownload(); updateStatus = "error" }; UpdateInstallOutcome.SIGNATURE -> { updateStatus = "error" }
                UpdateInstallOutcome.FAILED -> { updateStatus = "error" }; else -> {} }; Unit }
    }
    LaunchedEffect(updateStatus, appResumeTick.intValue) { if (shouldAutoInstallUpdate(ctx, uiPrefs, updateStatus)) installDownloadedInventoryUpdate() }

    // عند فتح التطبيق: استئناف متابعة تنزيل جارٍ، أو حذف ملف تحديث ثُبّت بالفعل.
    LaunchedEffect(Unit) { val v = uiPrefs.getString(UPDATE_DOWNLOAD_VERSION_KEY, "").orEmpty(); if (uiPrefs.getLong(UPDATE_DOWNLOAD_ID_KEY, -1L) >= 0L && v.isNotBlank()) {
        if (runCatching { compareInventoryVersions(v, installedAppVersion) <= 0 }.getOrDefault(true)) discardInventoryUpdateDownload() else { if (latestUpdateVersion.isBlank()) latestUpdateVersion = v; followInventoryUpdateDownload() } } }


    // فحص تلقائي عند فتح التطبيق حتى قبل تسجيل الدخول (version.json عام؛ 6 ساعات كحد أدنى) وفورًا عند وصول/لمس إشعار التحديث.
    LaunchedEffect(updatePromptTick.intValue) {
        val forced = uiPrefs.getBoolean(UPDATE_PROMPT_PENDING_KEY, false)
        val stale = System.currentTimeMillis() - uiPrefs.getLong("update_last_check", 0L) > 6L * 60 * 60 * 1000
        if (forced || stale) {
            if (forced) uiPrefs.edit().putBoolean(UPDATE_PROMPT_PENDING_KEY, false).apply()
            checkInventoryUpdates(silent = true, force = forced)
        }
    }
    LaunchedEffect(session?.username) {
        val active=session?:return@LaunchedEffect
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if(task.isSuccessful) { val token=task.result.orEmpty(); if(token.isNotBlank()) scope.launch(Dispatchers.IO) { try { registerFcmToken(ctx.applicationContext,active,token) } catch (_:Exception) { } } }
        }
    }
    var maintenanceTab by rememberSaveable { mutableIntStateOf(0) }
    // 1.0.151: أقسام الصيانة بلا سجل تنقّل: «رجوع» من أي قسم يعود مباشرة إلى «السجل»، ومن السجل يخرج من الصيانة.
    fun selectMaintenanceTab(next: Int) { if (next != maintenanceTab) maintenanceTab = next }
    // Independent list anchors and screen saveable state preserve the current in-session place.
    val inventoryListState = rememberLazyListState()
    val maintenanceListState = rememberLazyListState()
    var resetInventoryListOnEntry by remember { mutableStateOf(false) }
    var resetMaintenanceListOnEntry by remember { mutableStateOf(false) }
    val settingsScrollState = rememberScrollState()
    var resetSettingsScrollOnEntry by remember { mutableStateOf(false) }
    val pageStateHolder = rememberSaveableStateHolder()
    val navigationStack = rememberSaveable(
        saver = listSaver<SnapshotStateList<String>, String>(
            save = { it.toList() },
            restore = { saved -> mutableStateListOf<String>().apply { addAll(saved) } }
        )
    ) { mutableStateListOf<String>() }
    var lastRootBackAt by remember { mutableLongStateOf(0L) }
    var pendingRequests by remember { mutableIntStateOf(0) }
    val busy = pendingRequests > 0
    val loadJobHolder = remember { arrayOfNulls<kotlinx.coroutines.Job>(1) }
    var scannerOpen by remember { mutableStateOf(false) }
    var scanForItemBarcode by remember { mutableStateOf(false) }
    var reportProgress by remember { mutableStateOf<ReportProgress?>(null) }
    var error by remember { mutableStateOf("") }
    var offlineNotice by remember { mutableStateOf(false) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var english by remember { mutableStateOf(prefs.getBoolean("english", false)) }
    androidx.compose.runtime.SideEffect { appEnglish = english }
    LaunchedEffect(english) { uiPrefs.edit().putBoolean("english_ui", english).apply() }
    var keepLastSystem by remember { mutableStateOf(prefs.getBoolean("keepLastSystem", false)) }
    var reduceMotion by remember { mutableStateOf(uiPrefs.getBoolean("reduceMotion", false)) }
    var soundEnabled by remember { mutableStateOf(uiPrefs.getBoolean("soundEnabled", true)) }
    var vibrationEnabled by remember { mutableStateOf(uiPrefs.getBoolean("vibrationEnabled", true)) }
    var vibrationIntensity by remember { mutableIntStateOf(uiPrefs.getInt("vibrationIntensity", 55).coerceIn(10, 100)) }
    // 1.0.109: حجم النص ونوع الخط لكل التطبيق
    var textScale by remember { mutableFloatStateOf(uiPrefs.getFloat("textScale", 1f).coerceIn(TEXT_SCALE_MIN, TEXT_SCALE_MAX)) }
    val legacyFontKey = uiPrefs.getString("fontKey", "system") ?: "system"
    var arabicFontKey by remember { mutableStateOf(uiPrefs.getString("fontKey_ar", legacyFontKey) ?: legacyFontKey) }
    var englishFontKey by remember { mutableStateOf(uiPrefs.getString("fontKey_en", "system") ?: "system") }
    val fontKey = if (english) englishFontKey else arabicFontKey
    val fontOptions = remember { availableFontOptions(ctx) }
    val appFont = remember(fontKey) { appFontFamily(ctx, fontKey) }
    val vibrationSupported = remember(ctx) { UiHaptics.isSupported(ctx) }
    androidx.compose.runtime.SideEffect { appHapticsContext = ctx.applicationContext; appHapticsEnabled = vibrationEnabled && vibrationSupported; appHapticsIntensity = vibrationIntensity }
    LaunchedEffect(soundEnabled) { UiSound.enabled = soundEnabled }
    var itemsState by remember { mutableStateOf(emptyList<Item>()) }
    // 1.0.104: بعد مسح الباركود يكون البحث تطابقًا تامًا مع باركود القطعة، لا بحثًا نصيًا.
    var searchExactBarcode by remember { mutableStateOf(false) }
    var barcodeNotFound by remember { mutableStateOf<String?>(null) }
    var inventorySortPins by remember { mutableStateOf<Map<Long, Int>>(emptyMap()) }
    var inventoryEditingItemId by remember { mutableStateOf<Long?>(null) }
    var inventoryEditOriginalQty by remember { mutableIntStateOf(0) }
    var inventoryEditOriginals by remember { mutableStateOf<Map<Long,Int>>(emptyMap()) }
    var inventoryEditActivity by remember { mutableIntStateOf(0) }
    var newInventoryDrafts by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var newInventoryDraftActivity by remember { mutableIntStateOf(0) }
    var syncReloadTick by remember { mutableStateOf(0) }
    var pendingMovementOperationIds by remember { mutableStateOf<Map<Long,String>>(emptyMap()) }
    var pendingMovementEventAt by remember { mutableStateOf<Map<Long,String>>(emptyMap()) }
    var offlineQueueRevision by remember { mutableIntStateOf(0) }
    var offlineQueueMessage by remember { mutableStateOf("") }
    var dismissedProblemId by remember { mutableStateOf("") }
    var confirmDiscardQueue by remember { mutableStateOf(false) }
    var inventoryQuantityText by remember { mutableStateOf("") }
    var inventorySaveBusy by remember { mutableStateOf(false) }
    var inventoryKeypadOpen by remember { mutableStateOf(false) }
    var inventoryQuantityHasInput by remember { mutableStateOf(false) }
    var orders by remember { mutableStateOf(emptyList<WorkOrder>()) }
    var maint by remember { mutableStateOf(emptyList<MaintenanceEntry>()) }
    var accounts by remember { mutableStateOf(emptyList<JSONObject>()) }
    var revokeSessionsTarget by remember { mutableStateOf<String?>(null) }
    var showStorage by remember { mutableStateOf(false) }
    var showErrorLog by remember { mutableStateOf(false) }
    var errorLogFocus by remember { mutableStateOf("") }
    var assets by remember { mutableStateOf(emptyList<JSONObject>()) }
    var movements by remember { mutableStateOf(emptyList<JSONObject>()) }
    var accountActivityUser by remember { mutableStateOf<JSONObject?>(null) }
    var imagePreviewItem by remember { mutableStateOf<Item?>(null) }
    var inventoryImagePreview by remember { mutableStateOf<Bitmap?>(null) }
    var inventoryReportItems by remember { mutableStateOf(emptyList<Item>()) }
    var inventoryReportWithImages by remember { mutableStateOf(true) }
    var inventoryReportPage by remember { mutableIntStateOf(0) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var maintenanceSummary by remember { mutableStateOf(JSONObject()) }
    var maintenanceConfig by remember { mutableStateOf(JSONObject()) }
    var announcements by remember { mutableStateOf(JSONArray()) }
    var announcementDisplayCount by remember { mutableIntStateOf(uiPrefs.getInt("announcementDisplayCount",3).coerceIn(1,5)) }
    var announcementAutoRotate by remember { mutableStateOf(uiPrefs.getBoolean("announcementAutoRotate", true)) }
    var announcementRotationSeconds by remember { mutableIntStateOf(uiPrefs.getInt("announcementRotationSeconds",10).coerceIn(5,30)) }
    var announcementDetail by remember { mutableStateOf<AnnouncementCardData?>(null) }
    var orderComments by remember { mutableStateOf(emptyList<JSONObject>()) }
    var orderParts by remember { mutableStateOf(emptyList<JSONObject>()) }
    var accountToEdit by remember { mutableStateOf<JSONObject?>(null) }
    var search by rememberSaveable { mutableStateOf("") }
    var lowStockOnly by rememberSaveable { mutableStateOf(false) }
    var maintenanceDate by rememberSaveable { mutableStateOf("") }
    var dialog by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Item?>(null) }
    // باركود قادم من «إضافة قطعة بهذا الباركود» بعد المسح
    var pendingItemBarcode by remember { mutableStateOf<String?>(null) }
    var itemBarcodeDraft by remember(selected, dialog == "item") { mutableStateOf(selected?.barcode ?: pendingItemBarcode ?: "") }
    LaunchedEffect(dialog) { if (dialog != "item") pendingItemBarcode = null }
    var selectedOrder by remember { mutableStateOf<WorkOrder?>(null) }
    var selectedMaintenance by remember { mutableStateOf<MaintenanceEntry?>(null) }
    var staleRefreshPrompt by remember { mutableStateOf<SafeListRefreshPrompt?>(null) }
    var refreshedMaintenanceVersions by remember { mutableStateOf<Map<String, Pair<String, String>>>(emptyMap()) }
    var refreshedInventoryVersions by remember { mutableStateOf<Map<String, Item>>(emptyMap()) }
    var maintenanceDetail by remember { mutableStateOf<MaintenanceEntry?>(null) }
    // v1.0.94: تسليم واستلام الشفت
    var handovers by remember { mutableStateOf(emptyList<JSONObject>()) }
    var handoverDetail by remember { mutableStateOf<JSONObject?>(null) }
    var handoverEvents by remember { mutableStateOf(emptyList<JSONObject>()) }
    var handoverServer by remember { mutableStateOf(emptyList<JSONObject>()) }
    var handoverTrash by remember { mutableStateOf(emptyList<JSONObject>()) }
    var handoverTrashLoading by remember { mutableStateOf(false) }
    var showHandoverCreate by remember { mutableStateOf(false) }
    var handoverEditing by remember { mutableStateOf<JSONObject?>(null) }
    var handoverTemplate by remember { mutableStateOf<JSONObject?>(null) }
    var handoverUsers by remember { mutableStateOf(emptyList<String>()) }
    var teamAdminNames by remember { mutableStateOf(setOf("admin")) }
    var handoverUsersLoading by remember { mutableStateOf(false) }
    var deleteConfirmRequest by remember { mutableStateOf<DeleteRequest?>(null) }
    // 1.0.131: قائمة الرسائل عامة (appToastEvents) لتعرضها الحوارات المفتوحة داخلها.
    var refreshMaintenanceAfterDelete: (() -> Unit)? = null
    var cameraPermissionDialog by remember { mutableStateOf(false) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    fun showToast(message:String, kind:ToastKind=ToastKind.INFO, durationMs:Long=kind.durationMs, actionLabel:String?=null, onAction:(()->Unit)?=null, onTimeout:(()->Unit)?=null) {
        if(message.isBlank()) return
        val event=ToastEvent(toastSequence.incrementAndGet(),kind,message,durationMs,actionLabel,onAction,onTimeout)
        appToastEvents=appToastEvents+event
    }
    fun dismissToast(id:Long) { dismissAppToast(id) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val action = pendingNotificationAction
        pendingNotificationAction = null
        action?.invoke()
        if (!granted) showToast(if (english) "The file action will continue, but Android download notifications are disabled. Check Downloads." else "سيستمر حفظ الملف، لكن إشعارات التنزيل معطّلة؛ تحقق من مجلد التنزيلات.", ToastKind.INFO)
    }
    val startupNotificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(session != null) {
        if (session != null && Build.VERSION.SDK_INT >= 33 && ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED && !uiPrefs.getBoolean("askedNotifications", false)) {
            uiPrefs.edit().putBoolean("askedNotifications", true).apply()
            startupNotificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    fun withDownloadNotifications(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= 33 && ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            pendingNotificationAction = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else action()
    }
    val text: (String, String) -> String = { ar, en -> if (english) en else ar }
    // 1.0.104: مصدر واحد للموظفين — الحسابات الموحدة (/users). قائمة النظام القديم (registeredEmployees) لم تعد تُقرأ،
    // وحسابات المشرفين لا تظهر كموظفين.
    val employeeNames = remember(accounts, handoverUsers, teamAdminNames) {
        val admins = accounts.filter { it.optInt("isAdmin", 0) == 1 || it.optBoolean("isAdmin", false) }.map { it.optString("userName").lowercase(Locale.ROOT) }.toSet() + teamAdminNames
        (accounts.filter { it.optString("account_role") != "viewer" }.map { it.optString("userName") } + handoverUsers).map { it.trim() }
            .filter { it.isNotBlank() && it.lowercase(Locale.ROOT) !in admins }
            .distinctBy { it.lowercase(Locale.ROOT) }
    }
    // 1.0.100: المشرف يختار أي موظف عند تسجيل عمل صيانة أو تعديله.
    val maintenanceEmployeeOptions = remember(employeeNames, handoverUsers, session?.username) {
        (listOfNotNull(session?.username) + employeeNames + handoverUsers).filter { it.isNotBlank() }.distinctBy { it.lowercase(Locale.ROOT) }
    }
    fun cacheKey(name: String) = "${session?.username.orEmpty()}_$name"
    // 1.0.113: المسميات الوظيفية للموظفين (من /users) — محفوظة في الجهاز للعمل بدون إنترنت.
    var userTitles by remember(session?.username) { mutableStateOf<Map<String, String>>(cachedUserTitles(cachedJson(cachePrefs, cacheKey("handover_users")))) }
    val allTitles: Map<String, String> = remember(userTitles, accounts) { userTitles + jobTitlesFromUsers(JSONArray(accounts)) }
    androidx.compose.runtime.SideEffect { appUserTitles = allTitles }
    // 1.0.138: حرف الشفت (A–D) لكل موظف + تاريخ بداية الدورة من إعدادات الصيانة.
    var userShiftCodes by remember(session?.username) { mutableStateOf<Map<String, String>>(cachedUserShiftCodes(cachedJson(cachePrefs, cacheKey("handover_users")))) }
    val allShiftCodes: Map<String, String> = remember(userShiftCodes, accounts) { userShiftCodes + shiftCodesFromUsers(JSONArray(accounts)) }
    val rotationAnchorNow = remember(maintenanceConfig) { rotationAnchorOf(maintenanceConfig) }
    androidx.compose.runtime.SideEffect { appUserShiftCodes = allShiftCodes; appRotationAnchor = rotationAnchorNow }
    // 1.0.141: تذكيرات الدوام والمواعيد المحلية — تُجدول عند معرفة الحرف أو تغيّر تاريخ البداية
    val myShiftCodeNow = session?.let { shiftCodeOfUser(allShiftCodes, it.username) }.orEmpty()
    LaunchedEffect(myShiftCodeNow, rotationAnchorNow) { withContext(Dispatchers.IO) { RotationReminders.updateContext(ctx.applicationContext, myShiftCodeNow, rotationAnchorNow) } }
    // 1.0.145: مكان واحد فقط يعيد تبويب الصيانة إلى «السجل»: عند ظهور الرئيسية أو المخزون بأي طريق
    // (الشريط السفلي، زر الرجوع، الإيماءة، إشعار). الاختصارات تختار قسمها بعد loadPage فلا تتأثر.
    LaunchedEffect(page) {
        if (page == "home" || page.startsWith("inventory")) {
            if (maintenanceTab != 0) maintenanceTab = 0
        }
    }
    // 1.0.143: عمر الأجزاء — يُحسب محليًا عند تغيّر السجلات أو الإعدادات، ويُحفظ للتنبيهات والرئيسية.
    var partLifeItems by remember { mutableStateOf(emptyList<PartLifeDue>()) }
    LaunchedEffect(maint, maintenanceConfig) {
        if (maintenanceConfig.length() == 0) return@LaunchedEffect
        val cfg = maintenanceConfig; val logs = maint
        partLifeItems = withContext(Dispatchers.Default) { runCatching { computePartLifeDue(cfg, logs) }.getOrDefault(emptyList()) }
        withContext(Dispatchers.IO) { PartLifeStore.save(ctx.applicationContext, partLifeItems) }
    }
    // 1.0.114: وظائف طاقم المساعدين من إعدادات الصيانة (قابلة للتعديل).
    val crewRolesNow = remember(maintenanceConfig) { configCrewRoles(maintenanceConfig) }
    appCrewRoles = crewRolesNow
    fun announce(kind: String, ar: String, en: String, notify: Boolean = true) {
        if (kind == "save" || kind == "upload" || kind == "delete") UiHaptics.vibrate(ctx, vibrationEnabled, vibrationIntensity)
        UiSound.play(ctx, kind)
        showToast(if (english) en else ar, ToastKind.fromAction(kind))
        if (notify && !isAndroidPlusForeground()) AppAlerts.post(ctx, kind, if (english) "Integrated system" else "النظام المتكامل", if (english) en else ar)
    }
    fun queueOfflineOperation(
        type: String,
        payload: JSONObject,
        operationId: String = UUID.randomUUID().toString(),
        eventAt: String = Instant.now().toString(),
        initialStatus: String = "pending",
        statusMessage: String = ""
    ): String {
        val actor = session?.username?.trim().orEmpty()
        check(actor.isNotBlank()) { tr("سجّل الدخول قبل حفظ العملية","Sign in before saving") }
        mutateOfflineOutbox(cachePrefs, actor) { rows ->
            val existing = rows.firstOrNull { it.optString("operationId") == operationId }
            if (existing == null) rows.add(JSONObject().put("operationId", operationId).put("actor", actor).put("type", type).put("eventAt", eventAt).put("payload", JSONObject(payload.toString())).put("status", initialStatus).put("statusMessage", statusMessage))
        }
        offlineQueueRevision++
        if (initialStatus != "conflict") enqueueOfflineSync(ctx, actor)
        return operationId
    }
    fun refreshOfflineQueueStatus() {
        val actor = session?.username?.trim().orEmpty()
        if (actor.isBlank()) { offlineQueueMessage = ""; return }
        offlineQueueMessage = queueProblemMessage(cachePrefs, actor, dismissedProblemId)
        offlineQueueRevision++
    }
    fun persistNewInventoryDrafts() {
        val rows=JSONArray(); newInventoryDrafts.forEach { rows.put(JSONObject(it.toString())) }
        if(rows.length()==0) DataCache.remove(cacheKey("inventory_new_item_drafts"))
        else saveCachedJson(cachePrefs,cacheKey("inventory_new_item_drafts"),JSONObject().put("items",rows))
    }
    fun queueNewInventoryItem(item:JSONObject) {
        val opId = queueOfflineOperation("item_create", JSONObject().put("item", JSONObject(item.toString())))
        val queued = JSONObject(item.toString()).put("_offlineOperationId", opId)
        newInventoryDrafts = newInventoryDrafts + queued
        persistNewInventoryDrafts()
        newInventoryDraftActivity++
        announce("save", "حُفظ على الجهاز", "Saved on this device")
    }
    suspend fun saveNewInventoryBatch() {
        val actor = session?.username?.trim().orEmpty()
        if (actor.isBlank()) return
        // Migrate drafts from older builds into the durable per-account outbox without changing their barcode.
        val existingIds = readOfflineOutbox(cachePrefs, actor).map { it.optString("operationId") }.toSet()
        newInventoryDrafts.forEach { draft ->
            val id = draft.optString("_offlineOperationId").ifBlank { UUID.randomUUID().toString() }
            if (id !in existingIds) queueOfflineOperation("item_create", JSONObject().put("item", JSONObject(draft.toString())), id)
        }
        if (newInventoryDrafts.isNotEmpty()) enqueueOfflineSync(ctx, actor)
    }
    fun restoreCached(target: String, markOffline: Boolean = true) {
        cachedJson(cachePrefs, cacheKey("inventory_items"))?.optJSONArray("items")?.let { rows ->
            itemsState = withPendingDeltas((0 until rows.length()).mapNotNull { rows.optJSONObject(it)?.toItem() }, pendingMovementDeltas(cachePrefs, session?.username?.trim().orEmpty()))
        }
        cachedJson(cachePrefs, cacheKey("inventory_movements"))?.optJSONArray("movements")?.let { rows ->
            movements = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
        }
        cachedJson(cachePrefs, cacheKey("maintenance_data"))?.let { saved ->
            val d = saved.optJSONObject("data") ?: saved
            maintenanceConfig = JSONObject(d.toString())
            val rows = d.optJSONArray("maintenanceLog") ?: JSONArray()
            val cachedRows = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }.map { maintenanceEntryFromRaw(it) }.reversed()
            maint = mergePendingMaintenanceRows(cachedRows, readOfflineOutbox(cachePrefs, session?.username.orEmpty()))
        }
        cachedJson(cachePrefs, cacheKey("maintenance_orders"))?.optJSONArray("workOrders")?.let { rows ->
            orders = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }.map { x -> WorkOrder(x.optLong("id"), x.optString("work_order_no"), x.optString("description"), x.optString("status", "open"), x.optString("priority", "medium"), x.optString("asset_code").ifBlank{x.optString("asset_id")}, x.optString("created_at"), x.optString("assigned_to"), x) }
        }
        cachedJson(cachePrefs, cacheKey("maintenance_assets"))?.optJSONArray("assets")?.let { rows -> assets = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) } }
        cachedJson(cachePrefs, cacheKey("maintenance_summary"))?.let { saved -> maintenanceSummary = saved.optJSONObject("summary") ?: saved }
        cachedJson(cachePrefs, cacheKey("announcements"))?.optJSONArray("announcements")?.let { announcements = JSONArray(it.toString()) }
        if (markOffline) offlineNotice = true
        error = ""
    }
    // ───── تحميل ذكي: لا إعادة تحميل إن كانت البيانات حديثة، والتحديث في الخلفية دون شريط تحميل، والاستبدال فقط عند التغيّر ─────
    val STALE_MS = 90_000L
    val lastLoadAt = remember { java.util.concurrent.ConcurrentHashMap<String, Long>() }
    val dataHashes = remember { java.util.concurrent.ConcurrentHashMap<String, Int>() }
    val loadJobs = remember { HashMap<String, kotlinx.coroutines.Job>() }
    val inFlight = remember { java.util.concurrent.atomic.AtomicInteger(0) }
    suspend fun ifChanged(key: String, json: Any, block: suspend () -> Unit) {
        val h = withContext(Dispatchers.Default) { json.toString().hashCode() }
        if (dataHashes[key] != h) { block(); dataHashes[key] = h }
    }
    fun runRequest(silent: Boolean = false, task: suspend () -> Unit) {
        scope.launch {
            inFlight.incrementAndGet()
            if (!silent) pendingRequests++
            error = ""
            try {
                if (!hasValidatedInternet(ctx)) {
                    offlineNotice = true
                    error = if (english) "This action needs an internet connection. Saved data is still available." else "هذا الإجراء يحتاج اتصالاً بالإنترنت؛ ما زالت البيانات المحفوظة متاحة."
                    UiSound.play(ctx, "error")
                    if (appDialogNoticeStack.isNotEmpty()) showToast(error, ToastKind.ERROR) // 1.0.131: يظهر داخل الحوار المفتوح
                    return@launch
                }
                task()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                if (isNetworkFailure(e)) {
                    restoreCached(page)
                    error = ""
                    announce("error", "تعذر الاتصال بالخادم؛ لم تكتمل العملية", "Could not reach the server; the action did not complete")
                } else {
                    // 1.0.108: خطأ غير متوقع أو عطل في الخادم (5xx) يُسجَّل في سجل الأعطال؛ الرفض العادي (4xx) لا.
                    if (e !is ApiHttpException || e.statusCode >= 500) ErrorReporter.record(ctx, e)
                    val serverMessage = (e as? ApiHttpException)?.message?.takeIf { it.isNotBlank() }
                    error = serverMessage ?: if (english) "The request could not be completed." else "تعذر إكمال الطلب."
                    announce("error", serverMessage ?: "تعذر إكمال الطلب", serverMessage ?: "The request could not be completed", notify = false)
                }
            } finally { inFlight.decrementAndGet(); if (!silent) pendingRequests-- }
        }
    }
    fun scheduleDelete(request:DeleteRequest) {
        val consumed=java.util.concurrent.atomic.AtomicBoolean(false)
        showToast(
            text("سيُنفّذ الحذف بعد 5 ثوانٍ", "Deleting in 5 seconds"), ToastKind.DELETE, 5_000L,
            actionLabel=text("تراجع", "Undo"),
            onAction={ if(consumed.compareAndSet(false,true)) { UiHaptics.vibrate(ctx, vibrationEnabled, vibrationIntensity, HapticFeedbackKind.CANCEL); showToast(text("تم إلغاء الحذف", "Deletion canceled"), ToastKind.INFO) } },
            onTimeout={ if(consumed.compareAndSet(false,true)) runRequest { request.action() } }
        )
    }
    fun maintenanceDeleteRequest(target:MaintenanceEntry):DeleteRequest {
        val name=target.title.ifBlank { target.raw.optString("workType").ifBlank { target.date } }
        return DeleteRequest(
            title=text("حذف سجل الصيانة؟", "Delete maintenance record?"), itemName=name,
            consequence=text("سيُحذف السجل نهائيًا، ثم تُسوّى كميات القطع المرتبطة به.", "The record will be permanently deleted, then its linked part quantities will be reconciled."),
            action={
                val active=session ?: throw IllegalStateException(text("انتهت الجلسة؛ سجّل الدخول مجددًا", "Session expired; sign in again"))
                val key=target.raw.optString("_entryKey").ifBlank { target.raw.optString("id").ifBlank { target.raw.optString("timestamp") } }
                if(key.isBlank()) throw IllegalStateException(text("تعذر تحديد السجل؛ حدّث القائمة وحاول مجددًا", "Could not identify this record; refresh and try again"))
                Api.request("/maintenance/entries", "DELETE", JSONObject().put("entryKey",key), active)
                maintenanceDetail=null; selectedMaintenance=null; dialog=""
                announce("delete", text("تم حذف سجل الصيانة", "Maintenance record deleted"), "Maintenance record deleted")
                try { itemsState=applyMaintenancePartMovements(active,target.raw.optJSONArray("usedParts")?:JSONArray(),JSONArray()) }
                catch (_:Exception) { showToast(text("حُذف السجل، لكن تعذرت تسوية كميات القطع؛ راجع المخزون.", "The record was deleted, but its part quantities could not be reconciled; check inventory."), ToastKind.ERROR) }
                refreshMaintenanceAfterDelete?.invoke()
            }
        )
    }
    fun persistPendingInventoryEdits() {
        val originals = inventoryEditOriginals
        if (originals.isEmpty()) {
            DataCache.remove(cacheKey("inventory_pending_edits"))
            return
        }
        val rows = JSONArray()
        originals.forEach { (id, original) ->
            val qty = itemsState.firstOrNull { it.id == id }?.qty ?: original
            rows.put(JSONObject().put("id", id).put("original", original).put("qty", qty).put("operationId", pendingMovementOperationIds[id] ?: "").put("eventAt", pendingMovementEventAt[id] ?: ""))
        }
        saveCachedJson(cachePrefs, cacheKey("inventory_pending_edits"), JSONObject().put("edits", rows))
    }

    fun restorePendingInventoryEdits() {
        if (inventoryEditOriginals.isNotEmpty() || itemsState.isEmpty()) return
        val rows = cachedJson(cachePrefs, cacheKey("inventory_pending_edits"))?.optJSONArray("edits") ?: return
        val restored = linkedMapOf<Long,Int>()
        val quantities = mutableMapOf<Long,Int>()
        val operationIds = mutableMapOf<Long,String>()
        val eventTimes = mutableMapOf<Long,String>()
        for (i in 0 until rows.length()) {
            val row = rows.optJSONObject(i) ?: continue
            val id = row.optLong("id", -1L)
            if (id >= 0 && itemsState.any { it.id == id }) {
                restored[id] = row.optInt("original")
                quantities[id] = row.optInt("qty")
                row.optString("operationId").takeIf { it.isNotBlank() }?.let { operationIds[id] = it }
                row.optString("eventAt").takeIf { it.isNotBlank() }?.let { eventTimes[id] = it }
            }
        }
        if (restored.isNotEmpty()) {
            inventoryEditOriginals = restored
            pendingMovementOperationIds = operationIds
            pendingMovementEventAt = eventTimes
            inventorySortPins = inventorySortPins + restored
            itemsState = itemsState.map { item -> quantities[item.id]?.let { item.copy(qty=it) } ?: item }
            inventoryEditingItemId = restored.keys.lastOrNull()
            inventoryQuantityText = inventoryEditingItemId?.let { id -> itemsState.firstOrNull { it.id == id }?.qty?.toString().orEmpty() }.orEmpty()
            inventoryEditActivity++
        }
    }

    fun updateInventoryDraft(item: Item, delta: Int) {
        uiTick()
        if (inventorySaveBusy) return
        val actor = session?.username?.trim().orEmpty()
        val queuedForItem = actor.isNotBlank() && readOfflineOutbox(cachePrefs, actor).any { op ->
            op.optString("type") == "movement" && op.optJSONObject("payload")?.optLong("itemId", -1L) == item.id && op.optString("status", "pending") != "synced"
        }
        if (pendingMovementOperationIds.containsKey(item.id) || queuedForItem) { showToast(text("تغييرة الكمية تنتظر تأكيد المزامنة قبل تعديلها مجددًا.", "This quantity change is awaiting sync confirmation."), ToastKind.INFO); return }
        val current = itemsState.firstOrNull { it.id == item.id } ?: item
        val oldMap = inventoryEditOriginals
        if (!oldMap.containsKey(item.id)) {
            inventoryEditOriginals = oldMap + (item.id to current.qty)
            inventorySortPins = inventorySortPins + (item.id to current.qty)
        }
        val next = (current.qty + delta).coerceIn(0, 99_999)
        inventoryKeypadOpen = false
        inventoryEditingItemId = item.id
        inventoryQuantityText = next.toString()
        inventoryQuantityHasInput = false
        itemsState = itemsState.map { if (it.id == item.id) it.copy(qty = next) else it }
        inventoryEditActivity++
        persistPendingInventoryEdits()
        error = ""
    }

    suspend fun confirmSyncedOperations() {
        val actor = session?.username?.trim().orEmpty()
        if (actor.isBlank()) return
        val synced = withContext(Dispatchers.IO) { readOfflineOutbox(cachePrefs, actor).filter { it.optString("status") == "synced" } }
        if (synced.isEmpty()) return
        val uploadNoticeCount = withContext(Dispatchers.IO) { notifyConfirmedUploads(ctx, cachePrefs, actor, allowInAppOnly = true) }
        if (uploadNoticeCount > 0) {
            val message = if (uploadNoticeCount == 1) text("تم الرفع", "Uploaded") else text("تم رفع $uploadNoticeCount عمليات", "$uploadNoticeCount changes uploaded")
            showToast(message, ToastKind.UPLOAD)
        }
        val syncedIds = synced.map { it.optString("operationId") }.toSet()
        synced.filter { it.optString("type") == "movement" }.forEach { op ->
            val itemId = op.optJSONObject("payload")?.optLong("itemId", -1L) ?: -1L
            if (itemId > 0 && pendingMovementOperationIds[itemId] == op.optString("operationId")) {
                inventoryEditOriginals = inventoryEditOriginals - itemId
                pendingMovementOperationIds = pendingMovementOperationIds - itemId
                pendingMovementEventAt = pendingMovementEventAt - itemId
                inventorySortPins = inventorySortPins - itemId
            }
        }
        newInventoryDrafts = newInventoryDrafts.filterNot { it.optString("_offlineOperationId") in syncedIds }
        persistNewInventoryDrafts()
        persistPendingInventoryEdits()
        withContext(Dispatchers.IO) { mutateOfflineOutbox(cachePrefs, actor) { current -> current.removeAll { it.optString("status") == "synced" } } }
        offlineQueueRevision++
        offlineQueueMessage = ""
        syncReloadTick++
        // نتائج التسليم المرفوعة تحل محل النسخ المحلية فورًا (فتتحول الساعة إلى ✓ ثم تختفي).
        synced.filter { it.optString("type").startsWith("handover_") }.mapNotNull { it.optJSONObject("serverResult")?.optJSONObject("handover") }.forEach { h ->
            handoverServer = if (handoverServer.any { sameHandover(it, h) }) handoverServer.map { if (sameHandover(it, h)) h else it } else listOf(h) + handoverServer
        }
        handovers = mergePendingHandovers(handoverServer, withContext(Dispatchers.IO) { readOfflineOutbox(cachePrefs, actor) })
        handoverDetail = handoverDetail?.let { d -> handovers.firstOrNull { sameHandover(it, d) } ?: d }
    }
    suspend fun syncOutboxAndConfirm() {
        val active = session ?: return
        val actor = active.username.trim()
        if (actor.isBlank() || !hasValidatedInternet(ctx)) return
        val hasWork = withContext(Dispatchers.IO) { readOfflineOutbox(cachePrefs, actor).any { val st = it.optString("status", "pending"); st != "synced" && st != "conflict" } }
        if (!hasWork) { confirmSyncedOperations(); return }
        val outcome = try { withContext(Dispatchers.IO) { syncOfflineOutboxNow(cachePrefs, actor, active, ctx.applicationContext) } } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { OutboxSyncResult.RETRY }
        confirmSyncedOperations()
        refreshOfflineQueueStatus()
        // Anything still pending (network blip / 5xx) is retried by the loop below and by WorkManager.
        if (outcome == OutboxSyncResult.RETRY) enqueueOfflineSync(ctx, actor)
    }

    suspend fun saveInventoryDraft() {
        if (inventorySaveBusy || inventoryEditOriginals.isEmpty()) return
        inventorySaveBusy = true
        try {
            val active = session ?: return
            val pending = inventoryEditOriginals.toList()
            var directDone = false
            for ((id, originalQty) in pending) {
                val item = itemsState.firstOrNull { it.id == id } ?: continue
                val delta = item.qty - originalQty
                if (delta == 0) {
                    inventoryEditOriginals = inventoryEditOriginals - id
                    pendingMovementOperationIds = pendingMovementOperationIds - id
                    pendingMovementEventAt = pendingMovementEventAt - id
                    inventorySortPins = inventorySortPins - id
                    continue
                }
                // Persist the edit locally, then try the full inventory contract immediately while online.
                // Only queue an offline/failed write; GET reconciliation prevents replaying an applied target.
                val opId = pendingMovementOperationIds[id] ?: UUID.randomUUID().toString()
                val eventAt = pendingMovementEventAt[id] ?: Instant.now().toString()
                pendingMovementOperationIds = pendingMovementOperationIds + (id to opId)
                pendingMovementEventAt = pendingMovementEventAt + (id to eventAt)
                persistPendingInventoryEdits()
                val payload = JSONObject()
                    .put("itemId", item.id)
                    .put("delta", delta)
                    .put("expectedQuantity", originalQty)
                    .put("targetQuantity", item.qty)
                    .put("operation", if (delta > 0) "add" else "remove")
                    .put("note", "inventory quantity edit")
                val existingQueued = withContext(Dispatchers.IO) {
                    readOfflineOutbox(cachePrefs, active.username).firstOrNull { it.optString("operationId") == opId }
                }
                var uploadedDirectly = false
                var queuedStatus = existingQueued?.optString("status", "pending") ?: "pending"
                var queuedMessage = existingQueued?.optString("statusMessage", "").orEmpty()
                if (existingQueued == null && hasValidatedInternet(ctx)) {
                    val operation = JSONObject()
                        .put("operationId", opId)
                        .put("actor", active.username.trim())
                        .put("type", "movement")
                        .put("eventAt", eventAt)
                        .put("directAttempt", true)
                        .put("payload", JSONObject(payload.toString()))
                        .put("status", "pending")
                        .put("statusMessage", "")
                    val directOutcome = try {
                        withContext(Dispatchers.IO) { syncQuantityOperationViaInventory(cachePrefs, active.username.trim(), active, operation) }
                    } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                    catch (_: Exception) { OutboxSyncResult.RETRY }
                    if (directOutcome == OutboxSyncResult.DONE && operation.optString("status") == "synced") {
                        uploadedDirectly = true
                        pendingMovementOperationIds = pendingMovementOperationIds - id
                        pendingMovementEventAt = pendingMovementEventAt - id
                        inventorySortPins = inventorySortPins - id
                        directDone = true
                    } else {
                        if (operation.optString("status") == "conflict") {
                            queuedStatus = "conflict"
                            queuedMessage = operation.optString("statusMessage", tr("عملية كمية تحتاج مراجعة","Quantity operation needs review"))
                        }
                    }
                }
                if (!uploadedDirectly && existingQueued == null) {
                    queueOfflineOperation("movement", payload, opId, eventAt, queuedStatus, queuedMessage)
                    if (queuedStatus == "conflict") refreshOfflineQueueStatus()
                }
            }
            // The edit session ends after direct confirmation or durable local queuing.
            // Offline/failed attempts remain in the outbox for safe retry after connectivity returns.
            inventoryEditOriginals = emptyMap()
            // Keep the operation IDs attached until server confirmation so a second edit cannot
            // overlap an unresolved target for the same item.
            inventoryEditingItemId = null; inventoryQuantityText = ""; inventoryKeypadOpen = false; inventoryQuantityHasInput = false
            DataCache.remove(cacheKey("inventory_pending_edits"))
            error = ""
            offlineQueueRevision++
            if (directDone) syncReloadTick++
            scope.launch { syncOutboxAndConfirm() }
            val stillQueued = withContext(Dispatchers.IO) { readOfflineOutbox(cachePrefs, active.username).any { it.optString("operationId") in pendingMovementOperationIds.values && it.optString("status") != "synced" } }
            if (stillQueued) announce("save", "حُفظ على الجهاز؛ المزامنة معلّقة", "Saved on this device; upload is awaiting confirmation")
            else if (directDone) announce("upload", "تم الحفظ والرفع", "Saved and uploaded")
        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: Exception) {
            error = e.localizedMessage ?: text("تعذر حفظ التغيير محليًا.", "Could not save the change locally.")
            announce("error", "لم يتم الحفظ؛ حدث خطأ", "Not saved; an error occurred", notify = false)
        } finally { inventorySaveBusy = false }
    }

    LaunchedEffect(inventoryEditActivity, inventoryEditOriginals.size) {
        if (inventoryEditOriginals.isNotEmpty()) {
            delay(20_000L)
            saveInventoryDraft()
        }
    }

    LaunchedEffect(itemsState, session?.username) { restorePendingInventoryEdits() }
    LaunchedEffect(session?.username) {
        val actor = session?.username?.trim().orEmpty()
        if (actor.isNotBlank()) {
            val drafts = cachedJson(cachePrefs, "${actor}_inventory_new_item_drafts")?.optJSONArray("items")
            if (drafts != null) newInventoryDrafts = (0 until drafts.length()).mapNotNull { drafts.optJSONObject(it)?.let { j -> JSONObject(j.toString()) } }
            val pendingCreates = readOfflineOutbox(cachePrefs, actor).filter { it.optString("type") == "item_create" && it.optString("status") != "synced" }
            val existingIds = newInventoryDrafts.map { it.optString("_offlineOperationId") }.toSet()
            val additions = pendingCreates.filter { it.optString("operationId") !in existingIds }.mapNotNull { op -> op.optJSONObject("payload")?.optJSONObject("item")?.let { JSONObject(it.toString()).put("_offlineOperationId", op.optString("operationId")) } }
            newInventoryDrafts = newInventoryDrafts + additions
            if (newInventoryDrafts.isNotEmpty()) persistNewInventoryDrafts()
            refreshOfflineQueueStatus()
            enqueueOfflineSync(ctx, actor)
        }
    }

    fun loadPage(target: String, addToHistory: Boolean = true, force: Boolean = false, navigate: Boolean = true) {
        // Account management is an administrator-only destination; reject direct navigation before changing state or loading data.
        if (target == "accounts" && session?.admin != true) return
        // navigate=false: تحديث البيانات في الخلفية دون نقل المستخدم من الشاشة التي هو فيها.
        if (navigate && page != target) {
            val currentModule = when (page) { "inventory", "inventory_insights", "inventory_more" -> "inventory"; "maintenance" -> "maintenance"; else -> "" }
            // A top-level re-entry starts the module's main list at the top. The in-module Back
            // stack changes page directly, so it keeps the saved list position intact.
            if (target == "inventory" && currentModule != "inventory") resetInventoryListOnEntry = true
            if (target == "maintenance" && currentModule != "maintenance") resetMaintenanceListOnEntry = true
            // Settings is a top-level destination too: entering it from another section starts at the top.
            // Internal navigation uses the existing page stack directly and keeps the current position.
            if (target == "settings") resetSettingsScrollOnEntry = true
            if (target == "home") navigationStack.clear()
            else if (addToHistory && navigationStack.lastOrNull() != page) navigationStack.add(page)
            page = target
            lastRootBackAt = 0L
        }
        if (keepLastSystem && (target == "inventory" || target == "maintenance")) {
            scope.launch(Dispatchers.IO) { prefs.edit().putString("lastSystem", target).apply() }
        }
        val s = session ?: return
        if (target != "inventory" && target != "maintenance" && target != "accounts" && target != "home") return
        val hasData = when (target) {
            "inventory" -> itemsState.isNotEmpty()
            "maintenance" -> maint.isNotEmpty()
            "accounts" -> accounts.isNotEmpty()
            else -> itemsState.isNotEmpty() || maint.isNotEmpty() || orders.isNotEmpty()
        }
        val last = lastLoadAt[target]
        val isFresh = last != null && SystemClock.elapsedRealtime() - last < STALE_MS
        if (!force && hasData && isFresh) return
        if (!force && loadJobs[target]?.isActive == true) return
        if (!hasValidatedInternet(ctx)) { if (hasData) offlineNotice = true else restoreCached(target); return }
        loadJobs[target]?.cancel()
        loadJobs[target] = scope.launch {
            try {
                // أول زيارة بعد التشغيل: اعرض النسخة المحفوظة فوراً (تُحلَّل خارج الخيط الرئيسي) ثم حدّث بصمت.
                if (target == "inventory" && itemsState.isEmpty()) {
                    val saved = withContext(Dispatchers.Default) { cachedJson(cachePrefs, cacheKey("inventory_items"))?.optJSONArray("items")?.let { parseItemsArray(it) } }
                    if (saved != null && itemsState.isEmpty()) itemsState = withPendingDeltas(saved, pendingMovementDeltas(cachePrefs, s.username.trim()))
                }
                if (target == "maintenance" && maint.isEmpty()) restoreCached("maintenance")
                if (target == "home") restoreCached("home", markOffline = false)
                when (target) {
                    "inventory" -> kotlinx.coroutines.coroutineScope {
                        val itemsCall = async { fetchInventoryItemsSmart(cachePrefs, s.username, s) }
                        val movementsCall = async { softCall { Api.request("/inventory/movements?limit=100", session = s) } }
                        val rows = itemsCall.await().optJSONArray("items") ?: JSONArray()
                        offlineNotice = false
                        ifChanged("inventory_items", rows) {
                            val parsedItems = withContext(Dispatchers.Default) { parseItemsArray(rows) }
                            val pendingQty = inventoryEditOriginals.keys.associateWith { id -> itemsState.firstOrNull { it.id == id }?.qty }
                            itemsState = withPendingDeltas(parsedItems, pendingMovementDeltas(cachePrefs, s.username.trim())).map { it.copy(qty = pendingQty[it.id] ?: it.qty) }
                            withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("inventory_items"), JSONObject().put("items", rows)) }
                        }
                        val mv = movementsCall.await()?.optJSONArray("movements")
                        if (mv != null) ifChanged("inventory_movements", mv) {
                            movements = withContext(Dispatchers.Default) { (0 until mv.length()).mapNotNull { mv.optJSONObject(it) } }
                            withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("inventory_movements"), JSONObject().put("movements", mv)) }
                        }
                    }
                    "maintenance" -> kotlinx.coroutines.coroutineScope {
                        val mainCall = async { fetchMaintenanceSmart(cachePrefs, s.username, s) }
                        val ordersCall = async { softCall { Api.request("/maintenance/work-orders", session = s) } }
                        val assetsCall = async { softCall { Api.request("/maintenance/assets?include_archived=1", session = s) } }
                        val summaryCall = async { softCall { Api.request("/reports/maintenance/summary", session = s) } }
                        val handoversCall = async { softCall { Api.request("/handovers", session = s) } }
                        val j = mainCall.await()
                        offlineNotice = false
                        ifChanged("maintenance_data", j) {
                            val parsed = withContext(Dispatchers.Default) { parseMaintenancePayload(j, true) }
                            maint = mergePendingMaintenanceRows(parsed.first, readOfflineOutbox(cachePrefs, s.username))
                            maintenanceConfig = parsed.second
                            withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("maintenance_data"), j) }
                        }
                        val oj = ordersCall.await()
                        if (oj != null) ifChanged("maintenance_orders", oj) {
                            val rows = oj.optJSONArray("workOrders") ?: JSONArray()
                            orders = withContext(Dispatchers.Default) { parseWorkOrderRows(rows) }
                            withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("maintenance_orders"), oj) }
                        }
                        val aj = assetsCall.await()
                        if (aj != null) ifChanged("maintenance_assets", aj) {
                            val at = aj.optJSONArray("assets") ?: JSONArray()
                            assets = (0 until at.length()).mapNotNull { at.optJSONObject(it) }
                            withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("maintenance_assets"), aj) }
                        }
                        val sj = summaryCall.await()
                        if (sj != null) ifChanged("maintenance_summary", sj) {
                            maintenanceSummary = sj.optJSONObject("summary") ?: JSONObject()
                            withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("maintenance_summary"), sj) }
                        }
                        handoversCall.await()?.optJSONArray("handovers")?.let { rows ->
                            handoverServer = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
                            handovers = mergePendingHandovers(handoverServer, readOfflineOutbox(cachePrefs, s.username.trim()))
                            withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("handovers"), JSONObject().put("handovers", rows)) }
                        }
                    }
                    "accounts" -> kotlinx.coroutines.coroutineScope {
                        val usersCall = async { Api.request("/users", session = s) }
                        val movementsCall = async { softCall { Api.request("/inventory/movements?limit=100", session = s) } }
                        val uj = usersCall.await()
                        ifChanged("accounts_users", uj) {
                            val a = uj.optJSONArray("users") ?: JSONArray()
                            accounts = (0 until a.length()).mapNotNull { a.optJSONObject(it) }
                        }
                        val mvJson = movementsCall.await()
                        if (mvJson != null) ifChanged("inventory_movements", mvJson.optJSONArray("movements") ?: JSONArray()) {
                            val mv = mvJson.optJSONArray("movements") ?: JSONArray()
                            movements = (0 until mv.length()).map { mv.optJSONObject(it) ?: JSONObject() }
                        }
                    }
                    "home" -> kotlinx.coroutines.coroutineScope {
                        // 1.0.107: التغييرات فقط بعد أول تنزيل
                        val itemsCall = async { attempt { fetchInventoryItemsSmart(cachePrefs, s.username, s) } }
                        val maintCall = async { attempt { fetchMaintenanceSmart(cachePrefs, s.username, s) } }
                        val ordersCall = async { attempt { Api.request("/maintenance/work-orders", session = s) } }
                        // Shared, role-filtered feed: the Worker returns enabled items to regular users and all items to admins.
                        // Older Workers may not expose this route yet; retain the last local feed without breaking Home.
                        val announcementsCall = async { attempt { Api.request("/announcements?limit=100", session = s) } }
                        val announcementSettingsCall = async { attempt { Api.request("/announcements/settings", session = s) } }
                        val handoversCall = async { attempt { Api.request("/handovers", session = s) } }
                        var failed = false
                        val itemsJson = itemsCall.await().getOrNull()
                        if (itemsJson != null) {
                            val rows = itemsJson.optJSONArray("items") ?: JSONArray()
                            ifChanged("inventory_items", rows) {
                                itemsState = withPendingDeltas(withContext(Dispatchers.Default) { parseItemsArray(rows) }, pendingMovementDeltas(cachePrefs, s.username.trim()))
                                withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("inventory_items"), JSONObject().put("items", rows)) }
                            }
                        } else {
                            failed = true
                            if (itemsState.isEmpty()) {
                                val saved = withContext(Dispatchers.Default) { cachedJson(cachePrefs, cacheKey("inventory_items"))?.optJSONArray("items")?.let { parseItemsArray(it) } }
                                if (saved != null) itemsState = withPendingDeltas(saved, pendingMovementDeltas(cachePrefs, s.username.trim()))
                            }
                        }
                        val maintJson = maintCall.await().getOrNull()
                        if (maintJson != null) {
                            ifChanged("maintenance_data", maintJson) {
                                val parsed = withContext(Dispatchers.Default) { parseMaintenancePayload(maintJson, true) }
                                maint = mergePendingMaintenanceRows(parsed.first, readOfflineOutbox(cachePrefs, s.username))
                                maintenanceConfig = parsed.second
                                withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("maintenance_data"), maintJson) }
                            }
                        } else {
                            failed = true
                            if (maint.isEmpty()) {
                                val saved = withContext(Dispatchers.Default) { cachedJson(cachePrefs, cacheKey("maintenance_data"))?.let { parseMaintenancePayload(it, true) } }
                                if (saved != null) { maint = mergePendingMaintenanceRows(saved.first, readOfflineOutbox(cachePrefs, s.username)); maintenanceConfig = saved.second }
                            }
                        }
                        val announcementsJson = announcementsCall.await().getOrNull()
                        if (announcementsJson != null) {
                            val rows = announcementsJson.optJSONArray("announcements") ?: JSONArray()
                            announcements = JSONArray(rows.toString())
                            withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("announcements"), JSONObject().put("announcements", rows)) }
                        } else {
                            cachedJson(cachePrefs, cacheKey("announcements"))?.optJSONArray("announcements")?.let { announcements = JSONArray(it.toString()) }
                        }
                        val announcementSettings = announcementSettingsCall.await().getOrNull()
                        if (announcementSettings != null) {
                            val count=announcementSettings.optJSONObject("settings")?.optInt("displayCount",3)?.coerceIn(1,5) ?: 3
                            announcementDisplayCount=count
                            announcementAutoRotate=announcementSettings.optJSONObject("settings")?.optBoolean("autoRotate",true) ?: true
                            announcementRotationSeconds=announcementSettings.optJSONObject("settings")?.optInt("rotationIntervalSeconds",10)?.coerceIn(5,30) ?: 10
                            uiPrefs.edit().putInt("announcementDisplayCount",count)
                                .putBoolean("announcementAutoRotate",announcementAutoRotate)
                                .putInt("announcementRotationSeconds",announcementRotationSeconds).apply()
                        }
                        val handoversJson = handoversCall.await().getOrNull()
                        if (handoversJson != null) {
                            val rows = handoversJson.optJSONArray("handovers") ?: JSONArray()
                            handoverServer = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
                            handovers = mergePendingHandovers(handoverServer, readOfflineOutbox(cachePrefs, s.username.trim()))
                            withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("handovers"), JSONObject().put("handovers", rows)) }
                        } else if (handoverServer.isEmpty()) {
                            cachedJson(cachePrefs, cacheKey("handovers"))?.optJSONArray("handovers")?.let { rows -> handoverServer = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) } }
                            handovers = mergePendingHandovers(handoverServer, readOfflineOutbox(cachePrefs, s.username.trim()))
                        }
                        val ordersJson = ordersCall.await().getOrNull()
                        if (ordersJson != null) {
                            ifChanged("maintenance_orders", ordersJson) {
                                val rows = ordersJson.optJSONArray("workOrders") ?: JSONArray()
                                orders = withContext(Dispatchers.Default) { parseWorkOrderRows(rows) }
                                withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("maintenance_orders"), ordersJson) }
                            }
                        } else {
                            failed = true
                            if (orders.isEmpty()) {
                                val saved = withContext(Dispatchers.Default) { cachedJson(cachePrefs, cacheKey("maintenance_orders"))?.optJSONArray("workOrders")?.let { parseWorkOrderRows(it) } }
                                if (saved != null) orders = saved
                            }
                        }
                        offlineNotice = failed
                        error = ""
                    }
                    else -> Unit
                }
                lastLoadAt[target] = SystemClock.elapsedRealtime()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                if (isNetworkFailure(e)) {
                    if (hasData) offlineNotice = true else restoreCached(target)
                    error = ""
                } else {
                    // 1.0.174: مثل تنفيذ العمليات — رسالة الخادم الحقيقية بدل النص العام، وأعطال 5xx/غير المتوقعة إلى «سجل الأعطال».
                    if (e !is ApiHttpException || e.statusCode >= 500) ErrorReporter.record(ctx, e)
                    error = (e as? ApiHttpException)?.message?.takeIf { it.isNotBlank() } ?: if (english) "The request could not be completed." else "تعذر إكمال الطلب."
                }
            }
        }
    }
    refreshMaintenanceAfterDelete = { loadPage("maintenance", force=true) }
    fun refreshStaleList() {
        val request = staleRefreshPrompt ?: return
        if (request.status == "loading") return
        val active = session
        if (active == null) {
            staleRefreshPrompt = request.copy(status="failure", detail=text("انتهت الجلسة؛ سجّل الدخول ثم أعد المحاولة.", "Your session ended. Sign in, then try again."))
            return
        }
        staleRefreshPrompt = request.copy(status="loading", detail="")
        scope.launch {
            try {
                if (!hasValidatedInternet(ctx)) throw java.io.IOException("offline")
                if (request.section == "maintenance") {
                    val response = Api.request("/maintenance", session=active)
                    val data = response.optJSONObject("data") ?: response
                    if (data.optJSONArray("maintenanceLog") == null) throw java.io.IOException("maintenance list missing")
                    val parsed = withContext(Dispatchers.Default) { parseMaintenancePayload(response, true) }
                    val serverRows = parsed.first
                    maint = mergePendingMaintenanceRows(serverRows, readOfflineOutbox(cachePrefs, active.username.trim()))
                    maintenanceConfig = parsed.second
                    withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("maintenance_data"), response) }
                    lastLoadAt["maintenance"] = SystemClock.elapsedRealtime()
                    offlineNotice = false

                    val old = request.maintenanceEntry ?: throw IllegalStateException(tr("سجل الصيانة غير متاح","Maintenance record unavailable"))
                    val key = maintenanceRecordKey(old.raw)
                    val candidates = if (key.isNotBlank()) serverRows.filter { maintenanceRecordKey(it.raw) == key }
                        else serverRows.filter { canonicalRefreshJson(it.raw) == canonicalRefreshJson(old.raw) }
                    val fresh = candidates.singleOrNull()
                    val unchanged = fresh != null && canonicalRefreshJson(fresh.raw) == canonicalRefreshJson(old.raw)
                    val freshKey = fresh?.let { maintenanceRecordKey(it.raw) }.orEmpty()
                    val freshVersion = fresh?.raw?.optString("_recordUpdatedAt").orEmpty()
                    if (unchanged && freshKey.isNotBlank() && freshVersion.isNotBlank()) {
                        refreshedMaintenanceVersions = refreshedMaintenanceVersions + (maintenanceRefreshIdentity(old.raw) to (freshKey to freshVersion))
                        staleRefreshPrompt = request.copy(status="success_continue", detail=text("تم تحديث قائمة الصيانة. السجل لم يتغير؛ تابع التعديل ثم احفظه.", "Maintenance list updated. This record is unchanged; continue editing and save."))
                    } else {
                        val message = when {
                            candidates.size > 1 -> text("تم تحديث القائمة، لكن تعذّر تحديد السجل بأمان. أغلقه وافتح السجل من القائمة قبل إعادة التعديل.", "The list is updated, but this record could not be matched safely. Reopen it from the list before editing.")
                            fresh != null && !unchanged -> text("تم تحديث القائمة، لكن بيانات السجل تغيّرت. لم يُحفظ تعديلك؛ راجع السجل المحدّث قبل إعادة التعديل.", "The list is updated, but this record changed. Your edit was not saved; review the updated record before editing again.")
                            fresh != null -> text("تم تحديث القائمة، لكن الخادم لم يرسل إصدارًا آمنًا لهذا السجل. لم يُحفظ تعديلك؛ افتحه مجددًا أو راجع المشرف.", "The list is updated, but the server did not provide a safe version for this record. Your edit was not saved; reopen it or ask an admin.")
                            else -> text("تم تحديث القائمة، لكن لم أستطع مطابقة السجل بأمان. لم يُحفظ تعديلك؛ أغلقه وافتح السجل الأحدث.", "The list is updated, but I could not safely match this record. Your edit was not saved; reopen the latest record.")
                        }
                        staleRefreshPrompt = request.copy(status="success_reopen", detail=message)
                    }
                } else {
                    val response = Api.request("/inventory/items", session=active)
                    val rows = response.optJSONArray("items") ?: throw java.io.IOException("inventory list missing")
                    val serverItems = withContext(Dispatchers.Default) { parseItemsArray(rows) }
                    val currentQuantities = inventoryEditOriginals.keys.associateWith { id -> itemsState.firstOrNull { it.id == id }?.qty }
                    val refreshed = withPendingDeltas(serverItems, pendingMovementDeltas(cachePrefs, active.username.trim()))
                    itemsState = refreshed.map { it.copy(qty=currentQuantities[it.id] ?: it.qty) }
                    withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("inventory_items"), JSONObject().put("items", rows)) }
                    lastLoadAt["inventory"] = SystemClock.elapsedRealtime()
                    offlineNotice = false

                    val old = request.inventoryItem ?: throw IllegalStateException(tr("صنف المخزون غير متاح","Inventory item unavailable"))
                    val candidates = matchingInventoryRows(old, serverItems)
                    val fresh = candidates.singleOrNull()
                    val unchanged = fresh != null && inventoryContentMatches(old, fresh)
                    if (unchanged && fresh!!.id > 0L && fresh.updatedAt.isNotBlank()) {
                        refreshedInventoryVersions = refreshedInventoryVersions + (inventoryRefreshIdentity(old) to fresh)
                        staleRefreshPrompt = request.copy(status="success_continue", detail=text("تم تحديث قائمة المخزون. بيانات الصنف لم تتغير؛ تابع التعديل ثم احفظه.", "Inventory updated. This item is unchanged; continue editing and save."))
                    } else {
                        val message = when {
                            candidates.size > 1 -> text("تم تحديث المخزون، لكن تعذّر تحديد الصنف بأمان. افتحه من القائمة قبل إعادة التعديل.", "Inventory updated, but the item could not be matched safely. Reopen it from the list before editing.")
                            fresh != null && !unchanged -> text("تم تحديث المخزون، لكن بيانات الصنف تغيّرت. لم يُحفظ تعديلك؛ راجع الصنف المحدّث قبل إعادة التعديل.", "Inventory updated, but this item changed. Your edit was not saved; review the updated item before editing again.")
                            fresh != null -> text("تم تحديث المخزون، لكن الخادم لم يرسل إصدارًا آمنًا للصنف. لم يُحفظ تعديلك؛ افتحه مجددًا أو راجع المشرف.", "Inventory updated, but the server did not provide a safe version for this item. Your edit was not saved; reopen it or ask an admin.")
                            else -> text("تم تحديث المخزون، لكن لم أستطع مطابقة الصنف بأمان. لم يُحفظ تعديلك؛ أغلقه وافتح الصنف الأحدث.", "Inventory updated, but I could not safely match this item. Your edit was not saved; reopen the latest item.")
                        }
                        staleRefreshPrompt = request.copy(status="success_reopen", detail=message)
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = when {
                    e is ApiHttpException && e.statusCode == 401 -> text("انتهت الجلسة؛ سجّل الدخول ثم أعد تحديث القائمة.", "Your session ended. Sign in, then refresh the list again.")
                    e is ApiHttpException && e.statusCode == 403 -> text("حسابك لا يملك صلاحية تحديث هذه القائمة.", "Your account is not allowed to refresh this list.")
                    !hasValidatedInternet(ctx) || isNetworkFailure(e) -> text("تعذّر الاتصال؛ تأكد من الإنترنت ثم أعد المحاولة.", "Could not connect. Check your internet, then try again.")
                    else -> text("لم يكتمل التحديث. حاول مرة أخرى؛ لم يُحفظ تعديلك.", "The refresh did not complete. Try again; your edit was not saved.")
                }
                staleRefreshPrompt = request.copy(status="failure", detail=message)
            }
        }
    }
    fun navigateTo(target: String) { if (page != target) { navigationStack.add(page); page = target; lastRootBackAt = 0L } }
    // ───── v1.0.95: تسليم واستلام الشفت — الحفظ أولًا في الجهاز ثم الإرسال في الخلفية ─────
    // لا ينتظر أي زر الشبكة: العملية تُحفظ في صندوق الانتظار وتظهر فورًا، وتُرفع تلقائيًا عند توفر الإنترنت.
    fun remergeHandovers() {
        val actor = session?.username?.trim().orEmpty()
        handovers = mergePendingHandovers(handoverServer, if (actor.isBlank()) emptyList() else readOfflineOutbox(cachePrefs, actor))
        handoverDetail = handoverDetail?.let { d -> handovers.firstOrNull { sameHandover(it, d) } ?: d }
    }
    fun setServerHandovers(rows: JSONArray) {
        handoverServer = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
        remergeHandovers()
    }
    fun replaceHandover(updated: JSONObject) {
        handoverServer = if (handoverServer.any { sameHandover(it, updated) }) handoverServer.map { if (sameHandover(it, updated)) updated else it } else listOf(updated) + handoverServer
        remergeHandovers()
    }
    fun refreshHandovers() {
        val s = session ?: return
        scope.launch {
            try {
                val rows = Api.request("/handovers", session = s).optJSONArray("handovers") ?: JSONArray()
                setServerHandovers(rows)
                withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("handovers"), JSONObject().put("handovers", rows)) }
            } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { }
        }
    }
    fun openHandover(h: JSONObject) {
        handoverDetail = h
        handoverEvents = emptyList()
        val s = session ?: return
        val id = h.optLong("id")
        if (id <= 0L || !hasValidatedInternet(ctx)) return
        scope.launch {
            try {
                val j = Api.request("/handovers/$id", session = s)
                j.optJSONObject("handover")?.let { replaceHandover(it) }
                val ev = j.optJSONArray("events") ?: JSONArray()
                if (handoverDetail?.optLong("id") == id) handoverEvents = (0 until ev.length()).mapNotNull { ev.optJSONObject(it) }
            } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { }
        }
    }
    fun openHandoverById(id: Long) {
        val known = handovers.firstOrNull { it.optLong("id") == id }
        if (known != null) { openHandover(known); return }
        val s = session ?: return
        scope.launch {
            try {
                val j = Api.request("/handovers/$id", session = s)
                val h = j.optJSONObject("handover") ?: return@launch
                replaceHandover(h)
                openHandover(handovers.firstOrNull { sameHandover(it, h) } ?: h)
            } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) {
                showToast(text("تعذر فتح التسليم الآن", "Could not open the handover now"), ToastKind.ERROR)
            }
        }
    }
    fun queueHandoverOp(type: String, payload: JSONObject, local: JSONObject, operationId: String = UUID.randomUUID().toString()) {
        val actor = session?.username?.trim().orEmpty()
        if (actor.isBlank()) return
        queueOfflineOperation(type, payload, operationId)
        mutateOfflineOutbox(cachePrefs, actor) { rows -> rows.firstOrNull { it.optString("operationId") == operationId }?.put("localHandover", JSONObject(local.toString())) }
        remergeHandovers()
        scope.launch { syncOutboxAndConfirm() }
    }
    fun discardHandoverOp(operationId: String) {
        val actor = session?.username?.trim().orEmpty()
        if (actor.isBlank() || operationId.isBlank()) return
        mutateOfflineOutbox(cachePrefs, actor) { rows -> rows.removeAll { it.optString("operationId") == operationId } }
        handoverDetail = null
        remergeHandovers()
        refreshOfflineQueueStatus()
    }
    fun handoverAction(h: JSONObject, action: String, body: JSONObject, ar: String, en: String, onDone: () -> Unit = {}) {
        val s = session ?: return
        if (h.optLong("id") <= 0L) {
            // تسليم لم يُرسل بعد: الإلغاء يحذفه من الانتظار مباشرة.
            if (action == "cancel" || action == "delete") discardHandoverOp(h.optString("_opId"))
            onDone(); return
        }
        queueHandoverOp("handover_action", JSONObject().put("id", h.optLong("id")).put("action", action).put("body", body), applyHandoverLocally(h, action, body, s.username))
        announce("save", ar, en, notify = false)
        onDone()
    }
    fun createHandover(payload: JSONObject) {
        val s = session ?: return
        val operationId = UUID.randomUUID().toString()
        payload.put("clientId", operationId)
        queueHandoverOp("handover_create", JSONObject().put("handover", payload), localHandoverFromPayload(payload, s.username, operationId), operationId)
        showHandoverCreate = false; handoverTemplate = null
        announce("save", "تم التسليم", "Handed over", notify = false)
    }
    fun retryHandoverOp(operationId: String) {
        val actor = session?.username?.trim().orEmpty()
        if (actor.isBlank() || operationId.isBlank()) return
        mutateOfflineOutbox(cachePrefs, actor) { rows -> rows.filter { it.optString("operationId") == operationId }.forEach { it.put("status", "pending").put("statusMessage", "") } }
        remergeHandovers()
        enqueueOfflineSync(ctx, actor)
        scope.launch { syncOutboxAndConfirm() }
    }
    /** قائمة المستخدمين (للتسليم وللمشرف في تسجيل الصيانة)، محفوظة في الجهاز وتُحدَّث عند توفر الإنترنت. */
    fun loadTeamUsers() {
        val s = session ?: return
        if (handoverUsersLoading) return
        // قائمة المستخدمين محفوظة في الجهاز، فالنافذة تعمل بدون إنترنت أيضًا.
        // 1.0.100: الموظف لا يسلّم مهامًا للمشرف؛ المشرف وحده يرسل للجميع.
        val hideAdmins = !s.admin
        if (handoverUsers.isEmpty()) cachedJson(cachePrefs, cacheKey("handover_users"))?.let { c ->
            val admins = c.optJSONArray("admins")?.let { a -> (0 until a.length()).map { a.optString(it).lowercase(Locale.ROOT) }.toSet() } ?: setOf("admin")
            teamAdminNames = admins + "admin"
            c.optJSONArray("users")?.let { a -> handoverUsers = (0 until a.length()).map { a.optString(it) }.filter { it.isNotBlank() && !(hideAdmins && it.lowercase(Locale.ROOT) in admins) } }
        }
        if (!hasValidatedInternet(ctx)) return
        handoverUsersLoading = handoverUsers.isEmpty()
        scope.launch {
            try {
                val rows = Api.request("/users", session = s).optJSONArray("users") ?: JSONArray()
                val all = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }.filter { it.optString("userName").isNotBlank() }
                val adminNames = all.filter { it.optInt("isAdmin", 0) == 1 || it.optBoolean("isAdmin", false) }.map { it.optString("userName") }
                // 1.0.172: حساب المراقب لا يُحسب من المنفذين: لا يظهر في المستلمين ولا المسؤول/المساعدين.
                val names = all.filter { it.optString("account_role") != "viewer" }.map { it.optString("userName") }
                handoverUsers = if (hideAdmins) names.filter { n -> adminNames.none { sameUserName(it, n) } } else names
                teamAdminNames = adminNames.map { it.lowercase(Locale.ROOT) }.toSet() + "admin"
                val titles = jobTitlesFromUsers(rows); userTitles = titles
                val codes = shiftCodesFromUsers(rows); userShiftCodes = codes
                withContext(Dispatchers.IO) { saveCachedJson(cachePrefs, cacheKey("handover_users"), JSONObject().put("users", JSONArray(names)).put("admins", JSONArray(adminNames)).put("titles", JSONObject(titles)).put("codes", JSONObject(codes))) }
            } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) {
            } finally { handoverUsersLoading = false }
        }
    }
    fun openHandoverCreate(template: JSONObject? = null) {
        handoverTemplate = template
        handoverEditing = null
        showHandoverCreate = true
        loadTeamUsers()
    }
    LaunchedEffect(dialog, session?.username) {
        if (session?.admin == true && (dialog == "maintenance" || dialog == "editMaintenance")) loadTeamUsers()
    }
    // 1.0.104: قائمة الموظفين (للفلاتر والتسليم) تُحمَّل من الحسابات الموحدة عند فتح الصيانة، وتُحفظ في الجهاز.
    LaunchedEffect(page, session?.username) {
        if (session != null && page == "maintenance") loadTeamUsers()
    }
    /** حذف التسليم: مهلة 5 ثوانٍ للتراجع، ثم يُحفظ في الانتظار وينتقل في الخادم إلى سلة المحذوفات. */
    fun requestHandoverDelete(h: JSONObject) {
        handoverDetail = null
        val consumed = java.util.concurrent.atomic.AtomicBoolean(false)
        showToast(text("سيُنقل التسليم إلى سلة المحذوفات", "Moving the handover to the trash"), ToastKind.DELETE, 5_000L,
            actionLabel = text("تراجع", "Undo"),
            onAction = { if (consumed.compareAndSet(false, true)) { UiHaptics.vibrate(ctx, vibrationEnabled, vibrationIntensity, HapticFeedbackKind.CANCEL); showToast(text("تم إلغاء الحذف", "Deletion canceled"), ToastKind.INFO) } },
            onTimeout = { if (consumed.compareAndSet(false, true)) { val latest = handovers.firstOrNull { sameHandover(it, h) } ?: h; handoverAction(latest, "delete", JSONObject(), "نُقل التسليم إلى سلة المحذوفات", "Handover moved to the trash") } })
    }
    fun loadHandoverTrash() {
        val s = session ?: return
        if (!s.admin) return
        runRequest(silent = true) {
            handoverTrashLoading = true
            try {
                val rows = Api.request("/handovers/trash", session = s).optJSONArray("handovers") ?: JSONArray()
                handoverTrash = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
            } finally { handoverTrashLoading = false }
        }
    }
    fun handoverTrashAction(h: JSONObject?, action: String) {
        val s = session ?: return
        runRequest {
            if (h == null) Api.request("/handovers/trash/empty", "POST", JSONObject(), s)
            else Api.request("/handovers/${h.optLong("id")}/$action", "POST", JSONObject(), s)
            if (action == "restore") announce("save", "تمت استعادة التسليم", "Handover restored", notify = false)
            else announce("delete", if (h == null) "تم إفراغ سلة المحذوفات" else "حُذف التسليم نهائيًا", if (h == null) "Trash emptied" else "Handover permanently deleted", notify = false)
            val rows = Api.request("/handovers/trash", session = s).optJSONArray("handovers") ?: JSONArray()
            handoverTrash = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
            if (action == "restore") refreshHandovers()
        }
    }
    fun openWorkOrderById(id: Long) {
        val s = session ?: return
        loadPage("maintenance")
        selectMaintenanceTab(1)
        runRequest(silent = true) {
            val order = orders.firstOrNull { it.id == id } ?: run {
                val rows = Api.request("/maintenance/work-orders", session = s).optJSONArray("workOrders") ?: JSONArray()
                val parsed = withContext(Dispatchers.Default) { parseWorkOrderRows(rows) }
                orders = parsed
                parsed.firstOrNull { it.id == id }
            }
            if (order == null) { showToast(text("أمر العمل غير موجود", "Work order not found"), ToastKind.ERROR); return@runRequest }
            selectedOrder = order; dialog = "orderDetails"
            val base = "/maintenance/work-orders/${order.id}"
            val c = Api.request("$base/comments", session = s).optJSONArray("comments") ?: JSONArray(); orderComments = (0 until c.length()).map { c.getJSONObject(it) }
            val ps = Api.request("$base/parts", session = s).optJSONArray("parts") ?: JSONArray(); orderParts = (0 until ps.length()).map { ps.getJSONObject(it) }
        }
    }
    LaunchedEffect(page, resetInventoryListOnEntry, resetMaintenanceListOnEntry, resetSettingsScrollOnEntry) {
        if (page == "inventory" && resetInventoryListOnEntry) {
            inventoryListState.scrollToItem(0)
            resetInventoryListOnEntry = false
        }
        if (page == "maintenance" && resetMaintenanceListOnEntry) {
            maintenanceListState.scrollToItem(0)
            resetMaintenanceListOnEntry = false
        }
        if (page == "settings" && resetSettingsScrollOnEntry) {
            settingsScrollState.scrollTo(0)
            resetSettingsScrollOnEntry = false
        }
    }
    fun toggleSound() {
        val next = !soundEnabled
        if (!uiPrefs.edit().putBoolean("soundEnabled", next).commit()) return
        soundEnabled = next
        UiSound.enabled = next
        if (next) {
            showToast(text("تم التفعيل", "Enabled"), ToastKind.SAVE)
            UiSound.play(ctx, "activation")
        }
    }
    fun requestLogout() { showLogoutConfirm = true }
    fun confirmLogout() {
        val active=session; val token=prefs.getString("fcm_registration_token",null).orEmpty()
        if(active!=null && token.isNotBlank()) scope.launch(Dispatchers.IO) { try { unregisterFcmToken(ctx.applicationContext,active,token) } catch (_:Exception) { } }
        // 1.0.105: إلغاء رمز الجلسة في الخادم أيضًا (بعد إلغاء تسجيل الإشعارات)
        if(active?.usesToken==true) scope.launch(Dispatchers.IO) { kotlinx.coroutines.delay(1500); try { Api.request("/auth/logout","POST",JSONObject(),active) } catch (_:Exception) { } }
        prefs.edit().clear().apply(); dataHashes.clear(); lastLoadAt.clear(); itemsState=emptyList(); maint=emptyList(); orders=emptyList(); handovers=emptyList(); handoverDetail=null; showHandoverCreate=false; session=null; navigationStack.clear(); page="home"; showLogoutConfirm=false
    }
    // 1.0.105: هاتف محدَّث ما زال يحفظ كلمة المرور → يحوّلها إلى رمز جلسة بصمت ويمسح كلمة المرور. لا يخرج أحد.
    var tokenUpgradeRefused by remember { mutableStateOf(false) }; var lastAuthMeAt by remember { mutableStateOf(-60_000L) }
    LaunchedEffect(session?.username, session?.usesToken, serverReachableTick.intValue) {
        val active = session ?: return@LaunchedEffect
        if (active.usesToken || tokenUpgradeRefused) return@LaunchedEffect
        try {
            val r = Api.request("/auth/session", "POST", JSONObject().put("device", Build.MODEL.orEmpty().take(60)), active)
            val t = r.optString("token")
            if (t.isNotBlank() && session?.username == active.username) {
                val upgraded = active.copy(secret = SESSION_TOKEN_PREFIX + t)
                prefs.edit().putString("secret", upgraded.secret).apply()
                session = upgraded
            } else if (t.isBlank()) tokenUpgradeRefused = true // ردّ بلا رمز: لا نعيد الطلب مع كل ردّ لاحق (منع حلقة طلبات)
        } catch (e: ApiHttpException) {
            tokenUpgradeRefused = true // خادم قديم أو رفض: لا نكرر الطلب حتى إعادة فتح التطبيق
        } catch (_: Exception) { /* بدون إنترنت: يُعاد تلقائيًا عند عودة الاتصال */ }
    }
    SideEffect { Access.rules = session?.accessRules ?: AccessRules(); CurrentSession.value = session; CurrentSession.people = maintenanceEmployeeOptions }
    // 1.0.172: نوع الحساب وصلاحياته يُحدَّثان من الخادم عند فتح التطبيق والعودة إليه — تغيير الإدارة يصل دون خروج ودخول.
    // 1.0.174: كان مربوطًا بـ serverReachableTick الذي يزيد مع كل رد من الخادم — فكل رد لـ /auth/me يعيد الطلب نفسه بلا توقف.
    LaunchedEffect(session?.username, appResumeTick.intValue) {
        val active = session ?: return@LaunchedEffect
        val nowMs = SystemClock.elapsedRealtime(); if (nowMs - lastAuthMeAt < 60_000L) return@LaunchedEffect else lastAuthMeAt = nowMs // 1.0.176: مرة كل دقيقة على الأكثر
        try {
            val u = Api.request("/auth/me", session = active).optJSONObject("user") ?: return@LaunchedEffect
            val fresh = active.withIdentity(u)
            if (fresh != active && session?.username == active.username) { prefs.edit().putSessionRole(fresh).apply(); session = fresh }
        } catch (_: Exception) { /* خادم قديم أو بلا إنترنت: يبقى آخر نوع محفوظ */ }
    }
    // الجلسة انتهت أو أُلغيت: العودة لشاشة الدخول. عمليات «الانتظار» تبقى محفوظة وتُرسل بعد الدخول بالحساب نفسه.
    LaunchedEffect(sessionExpiredTick.intValue) {
        if (sessionExpiredTick.intValue == 0) return@LaunchedEffect
        val active = session ?: return@LaunchedEffect
        if (!active.usesToken) return@LaunchedEffect
        prefs.edit().remove("secret").apply()
        session = null; navigationStack.clear(); page = "home"
        error = text("انتهت الجلسة على هذا الجهاز. سجّل الدخول مرة أخرى.", "Your session ended on this device. Please sign in again.")
    }
    fun handleBack() {
        when {
            showLogoutConfirm -> showLogoutConfirm = false
            imagePreviewItem != null -> imagePreviewItem = null
            inventoryImagePreview != null -> { inventoryImagePreview?.recycle(); inventoryImagePreview = null }
            accountActivityUser != null -> accountActivityUser = null
            announcementDetail != null -> announcementDetail = null
            maintenanceDetail != null -> maintenanceDetail = null
            showHandoverCreate -> showHandoverCreate = false
            handoverDetail != null -> handoverDetail = null
            dialog.isNotBlank() -> dialog = ""
            error.isNotBlank() -> error = ""
            page == "maintenance" && maintenanceTab != 0 -> {
                maintenanceTab = 0
                lastRootBackAt = 0L
            }
            // Each module root is a real Back layer: leaving it returns to integrated Home,
            // regardless of which top-level section was visited immediately before it.
            page == "inventory" || page == "maintenance" -> {
                navigationStack.clear()
                page = "home"
                lastRootBackAt = 0L
            }
            navigationStack.isNotEmpty() -> { page = navigationStack.removeAt(navigationStack.lastIndex); lastRootBackAt = 0L }
            page != "home" -> { page = "home"; lastRootBackAt = 0L }
            else -> {
                val now = SystemClock.elapsedRealtime()
                if (lastRootBackAt != 0L && now - lastRootBackAt <= 2000L) {
                    (ctx as? android.app.Activity)?.finish()
                } else {
                    lastRootBackAt = now
                    Toast.makeText(ctx, if (english) "Press back again to exit" else "اضغط رجوع مرة أخرى للخروج", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    // loadPage is declared above this point; sync helpers (declared earlier) ask for a refresh through this tick.
    LaunchedEffect(syncReloadTick) {
        if (syncReloadTick > 0 && hasValidatedInternet(ctx)) loadPage(if (page == "maintenance") "maintenance" else if (page == "inventory") "inventory" else "home", force = true, navigate = false)
    }
    // v1.0.98: الشريط يختفي فور نجاح أي اتصال بالخادم، ويُعاد تحميل البيانات تلقائيًا عند رجوع الشبكة.
    LaunchedEffect(serverReachableTick.intValue) { if (serverReachableTick.intValue > 0) offlineNotice = false }
    var networkBackTick by remember { mutableIntStateOf(0) }
    DisposableEffect(ctx) {
        val manager = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val main = Handler(Looper.getMainLooper())
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) { main.post { networkBackTick++ } }
        }
        runCatching { manager.registerDefaultNetworkCallback(callback) }
        onDispose { runCatching { manager.unregisterNetworkCallback(callback) } }
    }
    LaunchedEffect(networkBackTick) {
        if (networkBackTick == 0 || session == null) return@LaunchedEffect
        delay(1_500L) // مهلة قصيرة حتى تستقر الشبكة الجديدة
        if (!offlineNotice) { syncOutboxAndConfirm(); return@LaunchedEffect }
        loadPage(if (page == "maintenance") "maintenance" else if (page == "inventory") "inventory" else "home", force = true, navigate = false)
        syncOutboxAndConfirm()
    }
    LaunchedEffect(handoverRefreshTick.intValue) { if (handoverRefreshTick.intValue > 0) refreshHandovers() }
    // 1.0.108: القسم الحالي يُرفق بأي عطل، والأعطال المحفوظة تُرفع عند توفر الاتصال (مرة كل 5 دقائق على الأكثر).
    LaunchedEffect(page) { ErrorReporter.section = errorSectionFor(page) }
    var lastErrorUpload by remember { mutableLongStateOf(0L) }
    LaunchedEffect(session?.username, serverReachableTick.intValue) {
        val s = session ?: return@LaunchedEffect
        if (System.currentTimeMillis() - lastErrorUpload < 5 * 60_000L) return@LaunchedEffect
        lastErrorUpload = System.currentTimeMillis()
        withContext(Dispatchers.IO) { try { while (ErrorReporter.upload(ctx, s) > 0) { } } catch (_: Exception) { } }
    }
    LaunchedEffect(page) { if (page == "handover_trash") loadHandoverTrash() }
    // لمس إشعار (تسليم/صيانة) يفتح تفاصيله؛ إن لم تكن الجلسة جاهزة يبقى الطلب حتى تسجيل الدخول.
    LaunchedEffect(notificationOpenTick.intValue, session?.username) {
        val request = pendingNotificationOpen.value ?: return@LaunchedEffect
        val s = session ?: return@LaunchedEffect
        pendingNotificationOpen.value = null
        when (request.kind) {
            "handover" -> { if (page != "home" && page != "maintenance") loadPage("home"); openHandoverById(request.id) }
            "error" -> if (s.admin) { errorLogFocus = request.ref; showErrorLog = true } else Unit
            "summary" -> if (s.admin || s.viewer) { showWeeklySummary = true } else Unit
            "ref" -> scope.launch {
                try {
                    val j = Api.request("/notifications/ref/${request.ref}", session = s)
                    val id = j.optString("id").toLongOrNull()
                    if (j.optString("type") == "work_order" && id != null) openWorkOrderById(id) else { loadPage("maintenance"); selectMaintenanceTab(1) }
                } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) {
                    loadPage("maintenance"); selectMaintenanceTab(1)
                }
            }
        }
    }
    LaunchedEffect(session?.username) {
        val actor = session?.username?.trim().orEmpty()
        if (actor.isNotBlank()) {
            var lastAutoSyncAt = 0L
            var lastOfflineRetryAt = 0L
            var offlineRetryGap = 20_000L; while (true) { // 1.0.176: إعادة المحاولة تتباعد 20ث←40←80… حتى 5 دقائق
                delay(5_000L)
                // Drive the upload from the app itself while it is open and online; WorkManager remains the background fallback.
                val now = SystemClock.elapsedRealtime()
                if (hasValidatedInternet(ctx) && now - lastAutoSyncAt >= 15_000L) {
                    lastAutoSyncAt = now
                    syncOutboxAndConfirm()
                } else {
                    confirmSyncedOperations()
                }
                offlineQueueMessage = withContext(Dispatchers.IO) { queueProblemMessage(cachePrefs, actor, dismissedProblemId) }
                offlineQueueRevision++
                if (handovers.any { it.optBoolean("_pending") }) remergeHandovers()
                if (!offlineNotice) offlineRetryGap = 20_000L else if (hasValidatedInternet(ctx) && now - lastOfflineRetryAt >= offlineRetryGap) {
                    lastOfflineRetryAt = now; offlineRetryGap = (offlineRetryGap * 2).coerceAtMost(300_000L)
                    loadPage(if (page == "maintenance") "maintenance" else if (page == "inventory") "inventory" else "home", force = true, navigate = false)
                }
            }
        }
    }
    fun retryQueueProblems() {
        val actor = session?.username?.trim().orEmpty()
        if (actor.isBlank()) return
        mutateOfflineOutbox(cachePrefs, actor) { rows ->
            rows.forEach { if (isQueueProblem(it)) it.put("status", "pending").put("statusMessage", "") }
        }
        dismissedProblemId = ""
        offlineQueueMessage = ""
        offlineQueueRevision++
        enqueueOfflineSync(ctx, actor)
        showToast(text("أُعيدت المحاولة؛ ستُرفع العمليات عند توفر الاتصال.", "Retrying; operations will upload when a connection is available."), ToastKind.INFO)
    }
    fun discardQueueProblems() {
        val actor = session?.username?.trim().orEmpty()
        if (actor.isBlank()) return
        val removed = mutableListOf<JSONObject>()
        mutateOfflineOutbox(cachePrefs, actor) { rows ->
            removed.addAll(rows.filter { isQueueProblem(it) })
            rows.removeAll { isQueueProblem(it) }
        }
        val removedIds = removed.map { it.optString("operationId") }.toSet()
        removed.filter { it.optString("type") == "movement" }.forEach { op ->
            val itemId = op.optJSONObject("payload")?.optLong("itemId", -1L) ?: -1L
            if (itemId > 0 && pendingMovementOperationIds[itemId] == op.optString("operationId")) {
                inventoryEditOriginals = inventoryEditOriginals - itemId
                pendingMovementOperationIds = pendingMovementOperationIds - itemId
                pendingMovementEventAt = pendingMovementEventAt - itemId
                inventorySortPins = inventorySortPins - itemId
            }
        }
        newInventoryDrafts = newInventoryDrafts.filterNot { it.optString("_offlineOperationId") in removedIds }
        persistNewInventoryDrafts()
        persistPendingInventoryEdits()
        dismissedProblemId = ""
        offlineQueueMessage = queueProblemMessage(cachePrefs, actor, "")
        offlineQueueRevision++
        showToast(text("تم تجاهل العمليات المتعارضة.", "Conflicting operations were discarded."), ToastKind.INFO)
        if (hasValidatedInternet(ctx)) loadPage(if (page == "maintenance") "maintenance" else if (page == "inventory") "inventory" else "home", force = true)
    }

    val visitSessionId = remember { java.util.UUID.randomUUID().toString() }
    LaunchedEffect(session) {
        val active = session
        if (active != null) {
            val rememberedPage = if (page != "home") page else if (keepLastSystem) prefs.getString("lastSystem", null) else null
            val allowedRememberedPage = when (rememberedPage) {
                // 1.0.157: النظام موحّد — لا تقييد بالقسم (كان يمنع فتح آخر قسم لحسابات قديمة مضبوطة على قسم واحد).
                "inventory", "inventory_insights", "inventory_more", "maintenance" -> rememberedPage
                "accounts", "admin_dashboard" -> if (active.admin) rememberedPage else "home"
                null, "home" -> "home"
                else -> rememberedPage
            }
            loadPage(allowedRememberedPage)
            // Preserve the original app's session-level visit event using the Worker’s existing POST route.
            // No central visits dashboard is fabricated: the supplied Worker has no GET /visits route.
            try { Api.request("/visits", "POST", JSONObject().put("userName", active.username).put("sessionId", visitSessionId), active) } catch (_: Exception) { }
        }
    }
    fun launchBarcodeScanner() {
        error = ""
        scannerOpen = true
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchBarcodeScanner() else { scanForItemBarcode = false; cameraPermissionDialog = true }
    }
    fun scanBarcode() {
        error = ""
        if (ctx.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) launchBarcodeScanner()
        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(page) { withContext(Dispatchers.IO) { prefs.edit().putString("activePage", page).apply() } }
    LaunchedEffect(itemsState) { ImageCache.prefetch(itemsState.asSequence().map { it.image }.filter { it.isNotBlank() }.distinct().toList()) }
    LaunchedEffect(maint, orders, assets, maintenanceConfig, announcements) { val announcementPhotos=maintenanceConfig.optJSONArray("homeAnnouncementPhotos") ?: JSONArray(); ImageCache.prefetch((maint.asSequence().flatMap { maintenanceImageUrls(it.raw).asSequence() } + orders.asSequence().flatMap { maintenanceImageUrls(it.raw).asSequence() } + assets.asSequence().flatMap { maintenanceImageUrls(it).asSequence() } + (0 until announcementPhotos.length()).asSequence().mapNotNull { announcementPhotos.optJSONObject(it)?.optString("imageUrl")?.takeIf(String::isNotBlank) } + (0 until announcements.length()).asSequence().mapNotNull { announcements.optJSONObject(it)?.optString("imageUrl")?.takeIf(String::isNotBlank) }).distinct().toList()) }
    val homeCriticalMaintenanceAlerts = remember(orders,maint) {
        val orderAlerts = orders.distinctBy { it.id }
            .filter { isPersistentHighPriorityMaintenanceAlert(it.priority, it.status) }
            .sortedWith(compareByDescending<WorkOrder> { maintenanceTimestampMillis(it.raw) }.thenBy { it.id })
            .map { order ->
                AnnouncementCardData(
                    JSONObject().put("id", "maintenance-alert-order-${order.id}")
                        .put("title", order.description.ifBlank { order.number.ifBlank { "أمر صيانة بالغ الأهمية" } })
                        .put("message", "بالغ الأهمية · ${maintenanceOrderStatusLabel(order.status) { ar, _ -> ar }}"),
                    linkedRecord = null,
                    linkedOrder = order
                )
            }
        val linkedOrderIds = orders.map { it.id }.toSet()
        val linkedOrderNumbers = orders.map { it.number.trim() }.filter { it.isNotBlank() }.toSet()
        val recordAlerts = maint.distinctBy { maintenanceRecordKey(it.raw) }
            .filter { entry ->
                val linkedId = entry.raw.optLong("workOrderId",0L)
                val linkedNumber = entry.raw.optString("workOrderNo",entry.raw.optString("work_order_no")).trim()
                val representedByOrder = linkedId in linkedOrderIds || (linkedNumber.isNotBlank() && linkedNumber in linkedOrderNumbers)
                isPersistentHighPriorityMaintenanceAlert(entry.raw.optString("priority"),entry.status) && !representedByOrder
            }
            .sortedByDescending { maintenanceTimestampMillis(it.raw) }
            .map { entry ->
                val key=maintenanceRecordKey(entry.raw)
                AnnouncementCardData(
                    JSONObject().put("id", "maintenance-alert-record-$key")
                        .put("title", entry.title.ifBlank { "سجل صيانة بالغ الأهمية" })
                        .put("message", "بالغ الأهمية · ${maintenanceStatusLabel(entry.status) { ar, _ -> ar }}"),
                    linkedRecord = entry,
                    linkedOrder = null
                )
            }
        orderAlerts + recordAlerts
    }
    val homeAnnouncementCards = remember(maint,announcements) {
        // 1.0.128: تلقائي صيانة — يدوي يبقى كما هو؛ lastN/last24h يولّدان محليًا من سجلات maint بلا Worker.
        val nowMs = System.currentTimeMillis()
        val dayMs = 24L * 60L * 60L * 1000L
        val sortedMaint = maint.distinctBy { maintenanceRecordKey(it.raw) }.sortedByDescending { maintenanceTimestampMillis(it.raw) }
        (0 until announcements.length()).mapNotNull { announcements.optJSONObject(it) }
            .filter { it.optBoolean("enabled",true) }
            .filter { item -> val exp = item.optString("expiresAt","").trim(); exp.isBlank() || exp >= java.time.LocalDate.now().toString() }
            .sortedWith(compareByDescending<JSONObject> { it.optBoolean("pinned",false) }.thenBy { it.optInt("sortOrder",0) }.thenByDescending { it.optString("updatedAt",it.optString("createdAt","")) })
            .flatMap { item ->
                val mode = item.optString("autoMode","manual")
                if (mode == "lastN" || mode == "last24h") {
                    val picked = if (mode == "lastN") {
                        val n = item.optInt("autoCount",3).coerceIn(1,20)
                        sortedMaint.take(n)
                    } else {
                        sortedMaint.filter { val ms = maintenanceTimestampMillis(it.raw); ms > 0 && (nowMs - ms) in 0..dayMs }
                    }
                    picked.map { entry ->
                        val ts = entry.raw.optString("timestamp",entry.raw.optString("date",""))
                        val raw = JSONObject(item.toString())
                            .put("id","auto-${item.optLong("id",0L)}-$ts")
                            .put("title", item.optString("title","").trim().ifBlank { entry.title })
                            .put("message", item.optString("message","").trim().ifBlank { entry.details })
                            .put("relatedType","maintenance").put("relatedId",ts)
                            .put("autoMode",mode).put("tapOpenRecord",item.optBoolean("tapOpenRecord",true))
                        AnnouncementCardData(raw,entry)
                    }
                } else {
                    val linked = if(item.optString("relatedType")=="maintenance") maint.firstOrNull { it.raw.optString("timestamp",it.raw.optString("date",""))==item.optString("relatedId") } else null
                    listOf(AnnouncementCardData(JSONObject(item.toString()),linked))
                }
            }
    }
    val dashboardVisual = remember(maint,orders,itemsState,maintenanceConfig,announcements,english) {
        val currentAnnouncement = (0 until announcements.length()).mapNotNull { announcements.optJSONObject(it) }
            .filter { it.optBoolean("enabled", true) }
            .maxByOrNull { it.optString("updatedAt", it.optString("createdAt", "")) }
        val relatedId = currentAnnouncement?.optString("relatedId").orEmpty()
        val linkedRecord = maint.firstOrNull { it.raw.optString("timestamp", it.raw.optString("date", "")) == relatedId }
        val currentImage = currentAnnouncement?.optString("imageUrl")?.takeIf { it.isNotBlank() }
            ?: linkedRecord?.let { maintenanceImageUrls(it.raw).firstOrNull() }
        val linkedTitle = currentAnnouncement?.optString("title")?.ifBlank { linkedRecord?.title.orEmpty() }.orEmpty()
        val linkedDisplayTitle = linkedRecord?.let { maintenanceTypeLabel(it.raw.optString("workType").ifBlank { it.title }, text) }
            ?: maintenanceTypeLabel(linkedTitle, text)
        val linkedAnnouncement = if (currentImage != null) currentImage to linkedDisplayTitle else null
        val announcementPhotos = maintenanceConfig.optJSONArray("homeAnnouncementPhotos") ?: JSONArray()
        val legacyAnnouncement = maint.asSequence().mapNotNull { entry ->
            val timestamp = entry.raw.optString("timestamp", entry.raw.optString("date", ""))
            if (timestamp.isBlank()) return@mapNotNull null
            (0 until announcementPhotos.length()).asSequence().mapNotNull { i -> announcementPhotos.optJSONObject(i) }
                .firstOrNull { it.optBoolean("display",true) && it.optString("maintenanceTimestamp") == timestamp && it.optString("imageUrl").isNotBlank() }
                ?.let { it.optString("imageUrl") to (it.optString("title").ifBlank { entry.title }) }
        }.firstOrNull()
        val maintenancePhoto = maint.asSequence().mapNotNull { entry ->
            maintenanceImageUrls(entry.raw).firstOrNull()?.let { url ->
                val label = listOf(entry.title, entry.person).firstOrNull { it.isNotBlank() } ?: if (english) "Maintenance record" else "سجل صيانة"
                url to label
            }
        }.firstOrNull()
        val orderPhoto = orders.asSequence().mapNotNull { order ->
            maintenanceImageUrls(order.raw).firstOrNull()?.let { url ->
                url to order.description.ifBlank { if (english) "Work order" else "أمر عمل" }
            }
        }.firstOrNull()
        val inventoryPhoto = itemsState.firstOrNull { it.qty <= it.min && it.image.isNotBlank() }
            ?: itemsState.firstOrNull { it.image.isNotBlank() }
        linkedAnnouncement ?: legacyAnnouncement ?: maintenancePhoto ?: orderPhoto ?: inventoryPhoto?.let { item ->
            item.image to item.ar.ifBlank { item.en.ifBlank { if (english) "Inventory item" else "صنف مخزون" } }
        }
    }
    val dashboardAnnouncementText = remember(announcements,maint,maintenanceConfig,english) {
        val active = (0 until announcements.length()).mapNotNull { announcements.optJSONObject(it) }
            .filter { it.optBoolean("enabled", true) }
            .maxByOrNull { it.optString("updatedAt", it.optString("createdAt", "")) }
        active?.optString("message")?.takeIf { it.isNotBlank() }
            ?: run {
                val published=maintenanceConfig.optJSONArray("homeAnnouncementPhotos") ?: JSONArray()
                val byTimestamp=maint.associateBy { it.raw.optString("timestamp",it.raw.optString("date","")) }
                (0 until published.length()).mapNotNull { published.optJSONObject(it) }
                    .filter { it.optBoolean("display",true) && byTimestamp.containsKey(it.optString("maintenanceTimestamp")) }
                    .maxByOrNull { it.optLong("updatedAt",0L) }
                    ?.optString("announcementText","")?.takeIf { it.isNotBlank() }
            }
    }
    SideEffect {
        (ctx as? android.app.Activity)?.window?.let { window ->
            // 1.0.125: الشريط شفاف دائمًا؛ اللون يأتي من مساحة topBar داخل التطبيق (لون القسم الحالي).
            // كان يُلوَّن هنا بلون الصفحة العام، فيغطي لون قسم الصيانة حتى يُسحب الشريط ويرجع.
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = (if (dark) DarkBg else Color(0xFFF3F6F4)).toArgb()
            val controller = androidx.core.view.WindowInsetsControllerCompat(window, window.decorView)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(
            primary=Color(0xFF8AB4F8), onPrimary=Color(0xFF10233F), secondary=Color(0xFF79D7C1), onSecondary=Color(0xFF092A25), background=DarkBg, onBackground=Color(0xFFF1F5F9),
            surface=DarkSurface, onSurface=Color(0xFFE6EDF7), surfaceVariant=Color(0xFF263245), onSurfaceVariant=Color(0xFFBCC9D8), outline=Color(0xFF526174), error=Color(0xFFFF8A80)
        ) else lightColorScheme(
            primary=Blue, onPrimary=Color.White, primaryContainer=SoftBlue, onPrimaryContainer=BlueDeep,
            secondary=Teal, onSecondary=Color.White, secondaryContainer=SoftGreen, onSecondaryContainer=Teal,
            background=Color(0xFFF3F6F4), onBackground=Ink, surface=Color.White, onSurface=Ink,
            surfaceVariant=Color(0xFFF5F8FC), onSurfaceVariant=Muted, outline=Hairline,
            error=Color(0xFFDC4C4C)
        ),
        shapes = Shapes(extraSmall=RoundedCornerShape(14.dp), small=RoundedCornerShape(24.dp), medium=RoundedCornerShape(20.dp), large=RoundedCornerShape(26.dp), extraLarge=RoundedCornerShape(30.dp)),
        typography = Typography(
            headlineLarge=MaterialTheme.typography.headlineLarge.copy(fontWeight=FontWeight.ExtraBold, letterSpacing=(-0.4).sp),
            headlineMedium=MaterialTheme.typography.headlineMedium.copy(fontWeight=FontWeight.Bold),
            titleLarge=MaterialTheme.typography.titleLarge.copy(fontWeight=FontWeight.Bold),
            titleMedium=MaterialTheme.typography.titleMedium.copy(fontWeight=FontWeight.SemiBold),
            bodyLarge=MaterialTheme.typography.bodyLarge.copy(lineHeight=24.sp),
            bodyMedium=MaterialTheme.typography.bodyMedium.copy(lineHeight=21.sp)
        ).withFamily(appFont)
    ) {
        val baseDensity = androidx.compose.ui.platform.LocalDensity.current
        CompositionLocalProvider(
            LocalLayoutDirection provides if (english) LayoutDirection.Ltr else LayoutDirection.Rtl,
            LocalReduceMotion provides reduceMotion,
            // 1.0.109: تكبير/تصغير النص فوق إعداد الهاتف نفسه
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(baseDensity.density, baseDensity.fontScale * textScale)
        ) {
        BackHandler(enabled = true) { handleBack() }
        if (session == null) LoginScreen(busy, error, english, onLanguage={english=!english}, onLogin={user, secret -> runRequest {
            val body=JSONObject().put("secret",secret).put("device",Build.MODEL.orEmpty().take(60))
            val response=Api.request("/login","POST",body)
            val u=response.optJSONObject("user") ?: throw IllegalStateException(tr("لم يتم التحقق من الحساب","Account could not be verified"))
            // 1.0.105: يُحفظ رمز الجلسة فقط؛ كلمة المرور تُحفظ مؤقتًا فقط إن كان الخادم قديمًا لا يعطي رمزًا.
            val sessionToken=response.optJSONObject("session")?.optString("token").orEmpty()
            val logged=Session(u.optString("userName"), if(sessionToken.isNotBlank()) SESSION_TOKEN_PREFIX+sessionToken else secret, u.optBoolean("isAdmin"), u.optString("section","both")).withIdentity(u)
            prefs.edit().putString("username",logged.username).putString("secret",logged.secret).putBoolean("admin",logged.admin).putString("section",logged.section).putSessionRole(logged).apply(); session=logged; navigationStack.clear(); page="home"
        } }) else {
            Box(Modifier.fillMaxSize()) {
            DiamondPatternBackground(dark=dark, modifier=Modifier.matchParentSize())
            Scaffold(modifier=Modifier.matchParentSize(),containerColor=Color.Transparent, contentWindowInsets=WindowInsets.navigationBars,
                // 1.0.120: مساحة شريط الإشعارات بارتفاعه الحقيقي في كل هاتف، ملوّنة بلون القسم — بلا تداخل مع رأس الصفحة.
                topBar={ Box(Modifier.fillMaxWidth().background(if(page=="maintenance") maintenanceSectionColor(maintenanceTab) else sectionAccent(page)).windowInsetsTopHeight(WindowInsets.statusBars)) },
                bottomBar={ if(page!="home" && page!="maintenance_settings" && page!="checklist_templates") BottomBar(page, text, onSelect={target -> if(page!=target){
                uiTick()
                loadPage(target)
            }}) }) { pad ->
                // 1.0.119: مع ملء الشاشة لا تتقلص النافذة للوحة المفاتيح؛ imePadding يرفع المحتوى فوقها.
                Column(Modifier.fillMaxSize().padding(pad).consumeWindowInsets(pad).imePadding()) {
                    if (offlineNotice) OfflineStatusBanner(text, cached=itemsState.isNotEmpty() || maint.isNotEmpty() || orders.isNotEmpty())
                    if (error.isNotBlank()) ErrorBanner(error) { error="" }
                    if (offlineQueueMessage.isNotBlank()) OfflineQueueBanner(offlineQueueMessage, text, onRetry = { retryQueueProblems() }, onDiscard = { confirmDiscardQueue = true }, onDismiss = { dismissedProblemId = session?.username?.trim()?.let { a -> firstQueueProblem(cachePrefs, a)?.optString("operationId") }.orEmpty(); offlineQueueMessage = "" })
                    if (busy) { if (reduceMotion) Box(Modifier.fillMaxWidth().height(3.dp).background(Teal.copy(alpha=.18f))) { Box(Modifier.fillMaxWidth(.34f).fillMaxHeight().background(Teal)) } else LinearProgressIndicator(Modifier.fillMaxWidth(), color=Teal) }
                    Box(Modifier.fillMaxSize()) { val shownPage = if (page == "accounts" && session?.admin != true) "home" else page
                    pageStateHolder.SaveableStateProvider(shownPage) {
                    SectionFontBoost(if(shownPage=="inventory"||shownPage=="maintenance")1.2f else 1f){
                    when(shownPage) {
                        "home" -> HomeScreen(session!!, itemsState.size, maint.size, orders.size, itemsState.count { it.qty <= it.min }, orders.count { order -> maintenanceStatusGroup(order.status) != "completed" && !order.status.lowercase(Locale.ROOT).contains("cancel") }, dashboardVisual?.first, dashboardVisual?.second, dashboardAnnouncementText, homeAnnouncementCards, homeCriticalMaintenanceAlerts, announcementDisplayCount, announcementAutoRotate, announcementRotationSeconds, itemsState.count { it.qty <= 1 }, itemsState.count { it.qty in 2..3 }, dark, soundEnabled, text, onLowStock={lowStockOnly=true;search="";loadPage("inventory")}, onDark={dark=!dark;prefs.edit().putBoolean("dark",dark).apply()}, onSoundToggle={toggleSound()}, onLogout={requestLogout()}, onOpen={loadPage(it)}, onOpenWorkOrder={order->loadPage("maintenance");selectMaintenanceTab(1);selectedOrder=order;dialog="orderDetails";runRequest(silent=true){val base="/maintenance/work-orders/${order.id}";val c=Api.request("$base/comments",session=session).optJSONArray("comments")?:JSONArray();orderComments=(0 until c.length()).map{c.getJSONObject(it)};val ps=Api.request("$base/parts",session=session).optJSONArray("parts")?:JSONArray();orderParts=(0 until ps.length()).map{ps.getJSONObject(it)}}}, onOpenMaintenanceRecord={entry->loadPage("maintenance");selectMaintenanceTab(0);maintenanceDetail=entry}, onOpenAnnouncement={announcementDetail=it}, onBackup={if(session?.admin==true)dialog="backup"}, handoverSection={
                            // 1.0.172: التسليمات خاصة بالمنفذين والإدارة — لا تظهر لحساب المراقبة.
                            if(!session!!.viewer) HandoverHomeSection(handovers,session!!.username,dark,false,text,
                                onOpen={h->openHandover(h)},
                                onAccept={h->handoverAction(h,"accept",JSONObject(),"تم استلام العمل","Work picked up"){handovers.firstOrNull{sameHandover(it,h)}?.let{openHandover(it)}}},
                                onAcknowledge={h->handoverAction(h,"acknowledge",JSONObject(),"تم إخفاء البطاقة؛ تجدها في سجل التسليمات","Card hidden; find it in the handover log")},
                                onCreate={openHandoverCreate()},
                                onOpenLog={loadPage("maintenance");selectMaintenanceTab(6)})
                        }, rotationBadge={ ShiftRotationTopBadge(session!!.username, session!!.admin, allShiftCodes, rotationAnchorNow, dark, text, maint) { entry -> loadPage("maintenance");selectMaintenanceTab(0);maintenanceDetail=entry } }, partLifeSection={
                            // 1.0.147: بطاقة الأجزاء تظهر وقت وصول تنبيهها فقط، وتختفي بعد فتحها.
                            val partsTick = localAlertsTick.intValue
                            val partsAlertNow = remember(partsTick) { LocalAlertStore.hasUnread(ctx, FamilyParts) }
                            if (partsAlertNow) PartLifeHomeSection(partLifeItems, text) { LocalAlertStore.markFamilyRead(ctx, FamilyParts); loadPage("maintenance");selectMaintenanceTab(5) }
                        }, onOpenAlert={ localAlert=it })
                        "inventory" -> InventoryScreen(itemsState, inventorySortPins, inventoryEditingItemId, inventoryQuantityText, inventorySaveBusy, inventoryKeypadOpen, inventoryQuantityHasInput, inventoryListState, maint, cachePrefs.getLong("${session!!.username}_inventory_local_saved_at", 0L), lowStockOnly, search, {search=it;lowStockOnly=false;searchExactBarcode=false}, {lowStockOnly=false}, text, onImage={imagePreviewItem=it}, onAdd={selected=null;dialog="item"}, onEdit={selected=it;dialog="item"}, onMove={item,delta -> updateInventoryDraft(item,delta)}, onSaveQuantity={scope.launch { saveInventoryDraft() }}, onCancelQuantity={
                            if (inventoryEditOriginals.isNotEmpty() && !inventorySaveBusy) {
                                UiHaptics.vibrate(ctx, vibrationEnabled, vibrationIntensity, HapticFeedbackKind.CANCEL)
                                val originals = inventoryEditOriginals
                                itemsState = itemsState.map { item -> originals[item.id]?.let { item.copy(qty=it) } ?: item }
                                inventorySortPins = inventorySortPins - originals.keys
                                inventoryEditOriginals = emptyMap()
                                inventoryEditingItemId = null
                                inventoryQuantityText = ""
                                inventoryKeypadOpen = false
                                inventoryQuantityHasInput = false
                                DataCache.remove(cacheKey("inventory_pending_edits"))
                                error = ""
                            }
                        }, onStartQuantityEdit={item ->
                            if (!inventoryEditOriginals.containsKey(item.id)) {
                                inventoryEditOriginals = inventoryEditOriginals + (item.id to item.qty)
                                inventorySortPins = inventorySortPins + (item.id to item.qty)
                            }
                            inventoryEditingItemId = item.id
                            inventoryEditOriginalQty = inventoryEditOriginals[item.id] ?: item.qty
                            inventoryQuantityText = item.qty.toString()
                            inventoryQuantityHasInput = false
                            inventoryEditActivity++
                            persistPendingInventoryEdits()
                        }, onOpenQuantityKeypad={inventoryKeypadOpen=true;inventoryQuantityHasInput=false}, onCloseQuantityKeypad={inventoryKeypadOpen=false}, onKeypadDigit={digit ->
                            if (inventoryEditingItemId != null && !inventorySaveBusy) {
                                val next = if (inventoryQuantityHasInput) (inventoryQuantityText + digit).take(5) else digit.toString()
                                inventoryQuantityHasInput = true
                                inventoryQuantityText = next
                                val parsed = next.toIntOrNull()
                                val id = inventoryEditingItemId
                                if (parsed != null && id != null) itemsState = itemsState.map { if (it.id == id) it.copy(qty=parsed) else it }
                                inventoryEditActivity++; persistPendingInventoryEdits()
                            }
                        }, onKeypadBackspace={
                            if (inventoryEditingItemId != null && !inventorySaveBusy) {
                                val next = inventoryQuantityText.dropLast(1)
                                inventoryQuantityHasInput = true
                                inventoryQuantityText = next
                                val parsed = next.toIntOrNull() ?: 0
                                val id = inventoryEditingItemId
                                if (id != null) itemsState = itemsState.map { if (it.id == id) it.copy(qty=parsed) else it }
                                inventoryEditActivity++; persistPendingInventoryEdits()
                            }
                        }, onKeypadClear={
                            if (inventoryEditingItemId != null && !inventorySaveBusy) {
                                inventoryQuantityHasInput = true
                                inventoryQuantityText = ""
                                val id = inventoryEditingItemId
                                if (id != null) itemsState = itemsState.map { if (it.id == id) it.copy(qty=0) else it }
                                inventoryEditActivity++; persistPendingInventoryEdits()
                            }
                        }, onDelete={item -> deleteConfirmRequest=DeleteRequest(
                            title=text("أرشفة الصنف؟", "Archive item?"), itemName=if(english)item.en.ifBlank{item.ar} else item.ar.ifBlank{item.en},
                            consequence=text("سينتقل الصنف إلى الأرشيف ولن يظهر ضمن المخزون.", "The item will move to the archive and disappear from active inventory."),
                            action={ Api.request("/inventory/items","DELETE",JSONObject().put("itemId",item.id),session); itemsState=itemsState.filterNot{it.id==item.id};saveCachedJson(cachePrefs,cacheKey("inventory_items"),inventoryItemsJson(itemsState));announce("delete","تمت أرشفة الصنف","Item archived") }
                        ) }, onInsights={navigateTo("inventory_insights")},onMore={navigateTo("inventory_more")},onMovements={loadPage("inventory");dialog="movements"},onScan={scanBarcode()}, exactBarcode=searchExactBarcode)
                        "handover_trash" -> if(session?.admin==true) HandoverTrashScreen(handoverTrash,handoverTrashLoading,english,text,onBack={handleBack()},onRefresh={loadHandoverTrash()},onRestore={h->handoverTrashAction(h,"restore")},onPurge={h->handoverTrashAction(h,"purge")},onEmpty={handoverTrashAction(null,"empty")}) else EmptyState(text("هذه الصفحة للمشرف فقط","Admin access only"))
                        "inventory_insights" -> InventoryInsightsScreen(itemsState, maint, english, text, onBack={handleBack()}, onShare={share(ctx,it,text("مشاركة تحليل المخزون","Share inventory analysis"))})
                        "admin_dashboard" -> ControlCenterScreen(session!!,text,installedAppVersion,onChecks={loadPage("maintenance");selectMaintenanceTab(7)},onWorkOrders={loadPage("maintenance");selectMaintenanceTab(1)},onHandovers={loadPage("maintenance");selectMaintenanceTab(6)},onLowStock={loadPage("inventory_insights")},onErrorLog={errorLogFocus="";showErrorLog=true},onAccounts={loadPage("accounts")},onChecklistTemplates={if(maintenanceConfig.length()==0)restoreCached("maintenance",markOffline=false);navigateTo("checklist_templates")},onMaintenanceSettings={if(maintenanceConfig.length()==0)restoreCached("maintenance",markOffline=false);navigateTo("maintenance_settings")},onAnnouncements={dialog="announcementPhoto"},onBackup={if(session?.admin==true)dialog="backup"},onHandoverTrash={navigateTo("handover_trash")},onBack={handleBack()})
                        "checklist_templates" -> if(session?.admin==true && maintenanceConfig.length()==0) MaintenanceConfigNotLoaded(text,onLoad={loadPage("maintenance",force=true)}) else if(session?.admin==true) ChecklistTemplatesScreen(maintenanceConfig,session!!,text,onDismiss={handleBack()},onSave={updated->runRequest { maintenanceConfig=saveMaintenanceConfigMerged(session!!,updated,checklistsOnly=true);handleBack();announce("save","تم حفظ قوائم الفحص","Checklists saved");loadPage("maintenance",force=true,navigate=false) }}) else EmptyState(text("هذه الصفحة للمشرف فقط","Admin access only"))
                        "maintenance_settings" -> if(session?.admin==true && maintenanceConfig.length()==0) MaintenanceConfigNotLoaded(text,onLoad={loadPage("maintenance",force=true)}) else if(session?.admin==true) MaintenanceConfigScreen(maintenanceConfig,text,onDismiss={handleBack()},onSave={updated->runRequest { maintenanceConfig=saveMaintenanceConfigMerged(session!!,updated,checklistsOnly=false);handleBack();announce("save","تم حفظ الإعدادات","Settings saved");loadPage("maintenance",force=true,navigate=false) }}) else EmptyState(text("هذه الصفحة للمشرف فقط","Admin access only"))
                        "maintenance" -> MaintenanceScreen(maint,maintenanceListState,orders,assets,maintenanceSummary,maintenanceConfig,text,session!!.username,cachePrefs.getLong("${session!!.username}_maintenance_local_saved_at", 0L),session!!.admin,maintenanceDate,{maintenanceDate=it},maintenanceTab,{selectMaintenanceTab(it)},onAdd={selected=null;dialog="maintenance"},onAddOrder={dialog="order"},onAddAsset={dialog="asset"},onUpdateAsset={id,x->runRequest{Api.request("/maintenance/assets/$id","PATCH",JSONObject().put("asset",x),session);announce("save","تم تعديل بيانات الأصل","Asset updated");loadPage("maintenance",force=true)}},onArchiveAsset={id->runRequest{Api.request("/maintenance/assets/$id/archive","POST",JSONObject(),session);announce("delete","تمت أرشفة الأصل","Asset archived");loadPage("maintenance",force=true)}},onRestoreAsset={id->runRequest{Api.request("/maintenance/assets/$id/restore","POST",JSONObject(),session);announce("save","تمت استعادة الأصل","Asset restored");loadPage("maintenance",force=true)}},onRefresh={loadPage("maintenance",force=true)},onEditLog={entry->selectedMaintenance=entry;dialog="editMaintenance"},onDeleteLog={entry->deleteConfirmRequest=maintenanceDeleteRequest(entry)},onOpenLog={entry->maintenanceDetail=entry},onAdminSettings={navigateTo("maintenance_settings")},onOrder={o -> selectedOrder=o; dialog="orderDetails"; runRequest(silent=true) { val base="/maintenance/work-orders/${o.id}"; val c=Api.request("$base/comments",session=session).optJSONArray("comments")?:JSONArray(); orderComments=(0 until c.length()).map{c.getJSONObject(it)}; val ps=Api.request("$base/parts",session=session).optJSONArray("parts")?:JSONArray(); orderParts=(0 until ps.length()).map{ps.getJSONObject(it)} }},onShare={share(ctx,it,text("مشاركة تقرير الصيانة","Share maintenance report"))},onExportCsv={withLinks->withDownloadNotifications { try { val saved=saveCsv(ctx,"androidplus-maintenance${if(withLinks)"-with-image-links" else ""}.csv",maintenanceCsv(maint,english,withLinks));showToast(if(Build.VERSION.SDK_INT>=29)text("تم حفظ ملف الصيانة في التنزيلات","Maintenance file saved to Downloads") else text("حُفظ الملف في مساحة التطبيق: $saved","File saved in app storage: $saved"), ToastKind.SAVE) } catch(e:Exception){showToast(e.localizedMessage?:text("تعذر حفظ الملف","Could not save file"), ToastKind.ERROR)} }},handovers=handovers,onOpenHandover={h->openHandover(h)},onCreateHandover={openHandoverCreate()},titles=allTitles)
                        "accounts" -> AccountsScreen(accounts,session!!,text,onAdd={dialog="account"},onRefresh={loadPage("accounts",force=true)},onActivity={accountActivityUser=it},onEdit={u->accountToEdit=u;dialog="editAccount"},onDelete={u->
                            val accountName=u.optString("userName")
                            deleteConfirmRequest=DeleteRequest(text("حذف الحساب؟", "Delete account?"), accountName,
                                text("سيُحذف الحساب نهائيًا، وقد يفقد صاحبه إمكانية تسجيل الدخول.", "This account will be permanently deleted and its owner may lose access."),
                                action={ Api.request("/users/delete","DELETE",JSONObject().put("userName",accountName).put("adminAuth",adminAuthJson(session!!)),session);accounts=accounts.filterNot{it.optString("userName")==accountName};announce("delete","تم حذف الحساب","Account deleted") })
                        }, onRevokeSessions={u-> revokeSessionsTarget=u.optString("userName") },onBack={handleBack()})
                        "inventory_more" -> InventoryMoreScreen(english,text,onBack={handleBack()},
                            onShare={share(ctx,inventoryShareReport(sortInventoryForReport(itemsState),session!!.username,english),text("مشاركة تقرير المخزون","Share inventory report"))},
                            onPrint={withImages->
                                val loadingLabel=text("استخدام الصور المحفوظة للطباعة…","Using cached photos for printing…")
                                if(withImages) reportProgress=ReportProgress(loadingLabel,0,0)
                                withDownloadNotifications { printInventoryReport(ctx,sortInventoryForReport(itemsState),english,withImages,preparedBy=session?.username.orEmpty(),onProgress={d,t->reportProgress=ReportProgress(loadingLabel,d,t)},onReady={reportProgress=null}) }
                            },
                            onExportCsv={withLinks->withDownloadNotifications { try { val saved=saveCsv(ctx,"androidplus-inventory${if(withLinks)"-with-image-links" else ""}.csv",inventoryCsv(sortInventoryForReport(itemsState),english,withLinks));showToast(if(Build.VERSION.SDK_INT>=29)text("تم حفظ ملف المخزون في التنزيلات","Inventory file saved to Downloads") else text("حُفظ الملف في مساحة التطبيق: $saved","File saved in app storage: $saved"), ToastKind.SAVE) } catch(e:Exception){showToast(e.localizedMessage?:text("تعذر حفظ الملف","Could not save file"), ToastKind.ERROR)} }},
                            onExportImage={withImages ->
                                inventoryReportItems=sortInventoryForReport(itemsState); inventoryReportWithImages=withImages; inventoryReportPage=0
                                reportProgress=ReportProgress(text("جاري تجهيز التقرير…","Preparing the report…"),0,0); exportInventoryImagePage(inventoryReportItems, inventoryReportItems.size, 0, english, withImages, onProgress={d,t->reportProgress=ReportProgress(text("استخدام الصور المحفوظة…","Using cached photos…"),d,t)}) { result -> reportProgress=null; result.fold({inventoryImagePreview=it},{showToast(it.message?:text("تعذر تجهيز صورة التقرير","Could not prepare report image"), ToastKind.ERROR)}) }
                            })
                        "settings" -> SettingsScreen(dark,english,text,session!!.admin,itemsState.size,settingsScrollState,installedAppVersion,updateStatus,latestUpdateVersion,updateStatusMessage,updateProgress,onCheckUpdates={checkInventoryUpdates()},onDownloadUpdate={downloadInventoryUpdate()},onInstallUpdate={installDownloadedInventoryUpdate()},onDark={dark=!dark;prefs.edit().putBoolean("dark",dark).apply()},onEnglish={english=!english;prefs.edit().putBoolean("english",english).apply()},keepLastSystem=keepLastSystem,onKeepLastSystem={keepLastSystem=!keepLastSystem;prefs.edit().putBoolean("keepLastSystem",keepLastSystem).apply()},reduceMotion=reduceMotion,onReduceMotion={reduceMotion=!reduceMotion;uiPrefs.edit().putBoolean("reduceMotion",reduceMotion).apply()},soundEnabled=soundEnabled,onSoundEnabled={toggleSound()},vibrationEnabled=vibrationEnabled,vibrationIntensity=vibrationIntensity,vibrationSupported=vibrationSupported,onVibrationEnabled={next ->
                            if (uiPrefs.edit().putBoolean("vibrationEnabled",next).commit()) {
                                vibrationEnabled=next
                                if(next) UiHaptics.vibrate(ctx,true,vibrationIntensity,HapticFeedbackKind.PREVIEW)
                            }
                        },onVibrationIntensity={value ->
                            val next=value.toInt().coerceIn(10,100)
                            if(next!=vibrationIntensity) {
                                vibrationIntensity=next
                                uiPrefs.edit().putInt("vibrationIntensity",next).apply()
                                if(vibrationEnabled && vibrationSupported) UiHaptics.vibrate(ctx,true,next,HapticFeedbackKind.PREVIEW)
                            }
                        },onAdminDashboard={navigateTo("admin_dashboard")},onAbout={dialog="about"},onStorage={showStorage=true},
                            textScale=textScale,onTextScale={v->textScale=v;uiPrefs.edit().putFloat("textScale",v).apply()},
                            fontKey=fontKey,fontOptions=fontOptions,onFont={k->
                                if(english){englishFontKey=k;uiPrefs.edit().putString("fontKey_en",k).apply()}
                                else{arabicFontKey=k;uiPrefs.edit().putString("fontKey_ar",k).putString("fontKey",k).apply()}
                            },onBack={handleBack()})
                    }
                    }
                    }
                    }
                }
            }
            }
        }
        // 1.0.131: عند وجود حوار مفتوح تظهر الرسالة داخله (DialogNoticeHost) لا خلفه.
        if (appDialogNoticeStack.isEmpty()) CompactToast(event=appToastEvents.firstOrNull(), accent=sectionAccent(page), english=english, onDismiss={id->dismissToast(id)})
        if (scannerOpen) BarcodeScannerDialog(
            text,
            onResult = { value ->
                scannerOpen = false
                playUiTone(ctx, soundEnabled, true)
                if (scanForItemBarcode) {
                    itemBarcodeDraft = value
                    scanForItemBarcode = false
                } else {
                    val code = value.trim()
                    val matches = itemsState.filter { it.barcode.trim().equals(code, ignoreCase = true) }
                    if (matches.isEmpty()) barcodeNotFound = code
                    else {
                        search = code
                        searchExactBarcode = true
                        lowStockOnly = false
                        loadPage("inventory")
                        inventoryListState.requestScrollToItem(0)
                        if (matches.size == 1) showToast(text("تم العثور: ${matches[0].ar.ifBlank { matches[0].en }}", "Found: ${matches[0].en.ifBlank { matches[0].ar }}"), ToastKind.SAVE)
                        else showToast(text("${matches.size} قطع بهذا الباركود", "${matches.size} items share this barcode"))
                    }
                }
            },
            onDismiss = { scannerOpen = false; scanForItemBarcode = false }
        )
        barcodeNotFound?.let { code -> AlertDialog(onDismissRequest = { barcodeNotFound = null },
            icon = { Icon(SvgIcons.Scan, null, tint = Teal) }, shape = RoundedCornerShape(24.dp),
            title = { Text(text("لا توجد قطعة بهذا الباركود", "No item has this barcode"), fontWeight = FontWeight.Bold) },
            text = {DialogNoticeHost(); Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(code, Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Teal.copy(alpha = .08f)).padding(12.dp), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Text(text("أضف قطعة جديدة بهذا الباركود، أو ابحث بالرقم كنص في الأسماء.", "Add a new item with this barcode, or search the number as text."), fontSize = 13.sp)
                OutlinedButton(onClick = { barcodeNotFound = null; search = code; searchExactBarcode = false; loadPage("inventory") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Icon(SvgIcons.Search, null, modifier = Modifier.size(16.dp)); Text(text("بحث نصي", "Text search"), Modifier.padding(start = 6.dp)) }
            } },
            confirmButton = { Button(onClick = { barcodeNotFound = null; pendingItemBarcode = code; selected = null; dialog = "item" }, shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp)); Text(text("إضافة قطعة بهذا الباركود", "Add item with this barcode"), Modifier.padding(start = 4.dp)) } },
            dismissButton = { TextButton(onClick = { barcodeNotFound = null }) { Text(text("إغلاق", "Close")) } }
        ) }
        // 1.0.105: المشرف يُخرج حسابًا من كل أجهزته (هاتف ضائع، موظف غادر…)
        revokeSessionsTarget?.let { accountName -> AlertDialog(onDismissRequest = { revokeSessionsTarget = null },
            icon = { Icon(Icons.Default.Logout, null, tint = Color(0xFFE07B00)) }, shape = RoundedCornerShape(24.dp),
            title = { Text(text("تسجيل الخروج من كل الأجهزة؟", "Sign out of every device?"), fontWeight = FontWeight.Bold) },
            text = {DialogNoticeHost(); Text(text("سيُطلب من «$accountName» تسجيل الدخول مجددًا على كل أجهزته. عملياته المحفوظة بدون إنترنت لا تضيع.", "\"$accountName\" will need to sign in again on every device. Offline work is kept.")) },
            confirmButton = { Button(onClick = { revokeSessionsTarget = null; runRequest {
                val r = Api.request("/users/sessions/revoke", "POST", JSONObject().put("userName", accountName), session)
                accounts = accounts.map { if (it.optString("userName") == accountName) JSONObject(it.toString()).put("sessions", 0) else it }
                announce("save", "تم تسجيل الخروج من ${r.optInt("revoked")} أجهزة", "Signed out of ${r.optInt("revoked")} devices")
            } }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE07B00)), shape = RoundedCornerShape(14.dp)) { Text(text("تسجيل الخروج", "Sign out")) } },
            dismissButton = { TextButton(onClick = { revokeSessionsTarget = null }) { Text(text("إلغاء", "Cancel")) } }) }
        // 1.0.108: سجل الأعطال (للمشرف) — من الإعدادات أو من إشعار «عطل جديد»
        if (showErrorLog && session?.admin == true) ErrorLogDialog(session!!, errorLogFocus, text, onDismiss = { showErrorLog = false; errorLogFocus = "" })
        // 1.0.107: التخزين في الجهاز
        if (showStorage && session != null) StorageDialog(session!!.username, cachePrefs, itemsState.size, maint.size, handovers.size, text,
            onRedownload = {
                clearDeltaCursors(cachePrefs, session!!.username)
                showStorage = false
                loadPage("home", force = true, navigate = false); loadPage("inventory", force = true, navigate = false); loadPage("maintenance", force = true, navigate = false)
                announce("save", "جارٍ إعادة تنزيل البيانات كاملة", "Re-downloading all data")
            },
            onDismiss = { showStorage = false })
        reportProgress?.let { ReportProgressDialog(it) }
        if (cameraPermissionDialog) AlertDialog(
            onDismissRequest={cameraPermissionDialog=false},
            icon={Icon(SvgIcons.Scan,null,tint=Teal)},
            title={Text(text("إذن الكاميرا مطلوب للمسح","Camera access needed"),fontWeight=FontWeight.Bold)},
            text={DialogNoticeHost();Text(text("لم يُمنح إذن الكاميرا. اسمح به لإعادة تشغيل ماسح الباركود، أو أدخِل الرمز في البحث.","Camera permission was denied. Allow it to retry the barcode scanner, or enter the code in search."))},
            confirmButton={TextButton(onClick={cameraPermissionDialog=false;cameraPermissionLauncher.launch(Manifest.permission.CAMERA)}){Text(text("إعادة المحاولة","Try again"))}},
            dismissButton={TextButton(onClick={cameraPermissionDialog=false;try { ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:${ctx.packageName}"))) } catch (_:Exception) {}}){Text(text("إعدادات التطبيق","App settings"))}}
        )
        if(showLogoutConfirm) AlertDialog(
            onDismissRequest={showLogoutConfirm=false},
            title={Text(text("تأكيد تسجيل الخروج","Confirm sign out"),fontWeight=FontWeight.Bold)},
            text={DialogNoticeHost();Text(text("هل تريد تسجيل الخروج؟ ستبقى الجلسة كما هي إذا ألغيت.","Do you want to sign out? Cancel keeps your session active."))},
            confirmButton={TextButton(onClick={confirmLogout()}){Text(text("تسجيل الخروج","Sign out"),color=Danger)}},
            dismissButton={TextButton(onClick={showLogoutConfirm=false}){Text(text("إلغاء","Cancel"))}}
        )
        deleteConfirmRequest?.let { request ->
            DeleteConfirmationDialog(request.title,request.itemName,request.consequence,english,
                onDismiss={deleteConfirmRequest=null;UiHaptics.vibrate(ctx,vibrationEnabled,vibrationIntensity,HapticFeedbackKind.CANCEL)},
                onConfirm={deleteConfirmRequest=null;scheduleDelete(request)})
        }
        if(showUpdateDialog && latestUpdateVersion.isNotBlank() && updateStatus!="current") InventoryUpdateDialog(
            installedVersion=installedAppVersion,latestVersion=latestUpdateVersion,status=updateStatus,message=updateStatusMessage,english=english,
            progress=updateProgress,soFar=updateBytes.first,total=updateBytes.second,
            onDownload={downloadInventoryUpdate()},onInstall={installDownloadedInventoryUpdate()},
            onLater={if(updateStatus!="downloading")uiPrefs.edit().putString("update_dismissed_version",latestUpdateVersion).apply();showUpdateDialog=false})
        stockNotification?.let { alert ->
            StockNotificationDialog(alert, english, reduceMotion, onDismiss={ stockNotification=null }, onOpenInventory={
                stockNotification=null
                search=alert.itemName
                lowStockOnly=false
                loadPage("inventory")
                inventoryListState.requestScrollToItem(0)
            })
        }
        maintenanceNotification?.let { alert ->
            MaintenanceNotificationDialog(alert,english,reduceMotion,onDismiss={maintenanceNotification=null},onOpenMaintenance={
                maintenanceNotification=null
                loadPage("maintenance")
            })
        }
        localAlert?.let { alert ->
            ProfessionalEventDialog(alert, english, text, onDismiss={ localAlert=null }, onOpenDetails={
                localAlert=null
                // 1.0.147: كل نوع يفتح مكانه.
                when (alert.family) {
                    FamilyParts -> { loadPage("maintenance"); selectMaintenanceTab(5) }
                    FamilyMaintenance -> { loadPage("maintenance"); selectMaintenanceTab(1) }
                    FamilyHandover -> { loadPage("maintenance"); selectMaintenanceTab(6) }
                    FamilyInventory -> loadPage("inventory")
                    FamilyUpdates -> loadPage("settings")
                    FamilySummary -> { showWeeklySummary = true }
                    else -> loadPage("home")
                }
            }, onOpenLocation={
                localAlertMapsUrl(alert.location)?.let { url ->
                    try { ctx.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                }
            })
        }
        if(imagePreviewItem!=null) ImagePreviewDialog(imagePreviewItem!!,text,onDismiss={imagePreviewItem=null},onShare={share(ctx,text("${imagePreviewItem!!.ar.ifBlank{imagePreviewItem!!.en}} · الكمية ${imagePreviewItem!!.qty} · $it","${imagePreviewItem!!.en.ifBlank{imagePreviewItem!!.ar}} · Qty ${imagePreviewItem!!.qty} · $it"))},onDownload={item->withDownloadNotifications { try { downloadImage(ctx,item); showToast(if(Build.VERSION.SDK_INT>=29)text("بدأ تنزيل الصورة إلى التنزيلات","Image download started to Downloads") else text("بدأ تنزيل الصورة إلى مساحة التطبيق","Image download started to app storage"), ToastKind.INFO) } catch(e:Exception){showToast(e.localizedMessage?:text("تعذر بدء التنزيل","Could not start download"), ToastKind.ERROR)} }},onCopy={item-> val clip=android.content.ClipData.newPlainText("النظام المتكامل-مخزن وصيانة item", listOf(item.ar,item.en).filter{it.isNotBlank()}.joinToString(" · "));(ctx.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(clip);showToast(text("تم نسخ اسم الصنف","Item name copied"), ToastKind.INFO)})
        if(inventoryImagePreview!=null) InventoryImagePreviewDialog(inventoryImagePreview!!,inventoryReportPage,((inventoryReportItems.size+INVENTORY_IMAGE_PAGE_SIZE-1)/INVENTORY_IMAGE_PAGE_SIZE).coerceAtLeast(1),english,text,onDismiss={inventoryImagePreview?.recycle();inventoryImagePreview=null},onPage={newPage ->
            inventoryImagePreview?.recycle(); inventoryImagePreview=null; inventoryReportPage=newPage
            reportProgress=ReportProgress(text("جاري تجهيز الصفحة…","Preparing the page…"),0,0); exportInventoryImagePage(inventoryReportItems,inventoryReportItems.size,newPage,english,inventoryReportWithImages,onProgress={d,t->reportProgress=ReportProgress(text("استخدام الصور المحفوظة…","Using cached photos…"),d,t)}){ result->reportProgress=null;result.fold({inventoryImagePreview=it},{showToast(it.message?:text("تعذر تجهيز صفحة التقرير","Could not prepare report page"), ToastKind.ERROR)}) }
        },onSave={
            withDownloadNotifications { reportProgress=ReportProgress(text("جاري حفظ التقرير…","Saving the report…"),0,0); saveInventoryImagePages(ctx,inventoryReportItems,english,inventoryReportWithImages,onProgress={label,d,t->reportProgress=ReportProgress(label,d,t)}){result->reportProgress=null;result.fold({showToast(it, ToastKind.SAVE);inventoryImagePreview?.recycle();inventoryImagePreview=null},{showToast(it.message?:text("تعذر حفظ التقرير","Could not save report"), ToastKind.ERROR)})} }
        })
        if(session?.admin == true && accountActivityUser!=null) AccountActivityDialog(accountActivityUser!!,movements,text,onDismiss={accountActivityUser=null},onShare={share(ctx,it,text("مشاركة سجل النشاط","Share activity log"))})
        announcementDetail?.let { card -> AnnouncementDetailDialog(card, text, onDismiss = { announcementDetail = null }) }
        if (session != null) WhatsNewAutoShow() // 1.0.171: «ما الجديد» مرة واحدة بعد كل تحديث
        if(maintenanceDetail!=null) MaintenanceDetailsDialog(maintenanceDetail!!,itemsState,orders,text,canManage=canManageMaintenanceRecord(maintenanceDetail!!,session!!),onDismiss={maintenanceDetail=null},onEdit={entry->maintenanceDetail=null;selectedMaintenance=entry;dialog="editMaintenance"},onDelete={entry->maintenanceDetail=null;deleteConfirmRequest=maintenanceDeleteRequest(entry)},titles=allTitles)
        if (session != null) handoverDetail?.let { h ->
            HandoverDetailsDialog(h, handoverEvents, session!!, false, text,
                onDismiss = { handoverDetail = null },
                onAccept = { handoverAction(h, "accept", JSONObject(), "تم استلام العمل", "Work picked up") },
                onSaveProgress = { items, comment, photos -> handoverAction(h, "progress", JSONObject().put("items", items).put("comment", comment).put("photosAfter", photos), "تم حفظ التحديث", "Progress saved") },
                onComplete = { items, comment, photos, reason -> handoverAction(h, "complete", JSONObject().put("items", items).put("comment", comment).put("photosAfter", photos).put("reason", reason), "تم إغلاق التسليم", "Handover closed") { handoverDetail = null } },
                onReturn = { reason -> handoverAction(h, "return", JSONObject().put("reason", reason), "تم إرجاع التسليم", "Handover returned") { handoverDetail = null } },
                onAcknowledge = { handoverAction(h, "acknowledge", JSONObject(), "تم إخفاء البطاقة؛ تجدها في سجل التسليمات", "Card hidden; find it in the handover log") { handoverDetail = null } },
                onCancel = { handoverAction(h, "cancel", JSONObject(), "تم إلغاء التسليم", "Handover cancelled") { handoverDetail = null } },
                onResend = { handoverDetail = null; openHandoverCreate(h) },
                onDelete = { requestHandoverDelete(h) },
                onRetrySync = { retryHandoverOp(h.optString("_opId")) },
                onDiscardSync = { discardHandoverOp(h.optString("_opId")) },
                onEdit = { handoverDetail = null; openHandoverCreate(); handoverEditing = h })
        }
        if (showWeeklySummary) WeeklySummaryDialog(maintenanceConfig, maint, orders, itemsState, text) { showWeeklySummary = false }
        if (session != null && showHandoverCreate) HandoverCreateDialog(session!!, handoverUsers.ifEmpty { employeeNames.filter { session!!.admin || !sameUserName(it, "admin") } }, handoverUsersLoading, handoverTemplate, text,
            onDismiss = { showHandoverCreate = false; handoverEditing = null },
            onSubmit = { payload ->
                val editing = handoverEditing
                if (editing != null) handoverAction(editing, "edit", payload, "تم تحديث التسليم", "Handover updated") { showHandoverCreate = false; handoverEditing = null }
                else createHandover(payload)
            },
            editing = handoverEditing, shiftLogs = maint, openOrders = orders)
        if (confirmDiscardQueue) AlertDialog(
            onDismissRequest = { confirmDiscardQueue = false },
            title = { Text(text("تجاهل العمليات العالقة؟", "Discard stuck operations?")) },
            text = {DialogNoticeHost(); Text(text("ستُحذف هذه العمليات من هذا الجهاز ولن تُرفع إلى الخادم، ولا يمكن التراجع.", "These operations will be deleted from this device and never uploaded. This cannot be undone.")) },
            confirmButton = { TextButton(onClick = { confirmDiscardQueue = false; discardQueueProblems() }) { Text(text("تجاهل", "Discard")) } },
            dismissButton = { TextButton(onClick = { confirmDiscardQueue = false }) { Text(text("إلغاء", "Cancel")) } }
        )
        SectionFontBoost(if(page=="inventory"||page=="maintenance")1.2f else 1f){
        // 1.0.112: قائمة الموظفين لاقتراح أسماء طاقم المساعدين (من الجهاز أولًا ثم الخادم).
        LaunchedEffect(dialog) { if (dialog == "maintenance" || dialog == "editMaintenance") loadTeamUsers() }
        // 1.0.113: تحديث قائمة الموظفين ومسمياتهم مرة عند الدخول.
        LaunchedEffect(session?.username) { if (session != null) loadTeamUsers() }
        if (dialog.isNotEmpty()) when(dialog) {
            "item" -> ItemDialog(session!!,selected,text,barcodeValue=itemBarcodeDraft,onBarcodeChange={itemBarcodeDraft=it},onScanBarcode={scanForItemBarcode=true;scanBarcode()},onDismiss={scanForItemBarcode=false;dialog=""},onQueueNext={item->queueNewInventoryItem(item)},onSave={item ->
                if(selected==null) { queueNewInventoryItem(item); dialog="" }
                else {
                    val old = selected!!
                    val refreshedOld = refreshedInventoryVersions[inventoryRefreshIdentity(old)] ?: old
                    val expected = refreshedOld.updatedAt
                    if (refreshedOld.id <= 0L || expected.isBlank()) {
                        staleRefreshPrompt = SafeListRefreshPrompt(section="inventory", inventoryItem=old)
                    } else {
                        val itemPayload = JSONObject(item.toString()).put("id", refreshedOld.id).put("updated_at", expected)
                        val delta = item.optInt("qty") - refreshedOld.qty
                        queueOfflineOperation("item_update", JSONObject().put("expectedUpdatedAt", expected).put("base", JSONObject().put("name_ar", refreshedOld.ar).put("name_en", refreshedOld.en).put("barcode", refreshedOld.barcode).put("minimum_quantity", refreshedOld.min).put("imageUrl", refreshedOld.image)).put("delta", delta).put("item", itemPayload))
                        dialog=""
                        announce("save", "حُفظ التعديل على الجهاز", "Changes saved on this device")
                        scope.launch { syncOutboxAndConfirm() }
                    }
                }
            })
            "maintenance" -> MaintenanceDialog(text,session=session!!,inventoryItems=itemsState,allLogs=maint,username=session!!.username,isAdmin=session!!.admin,employeeOptions=maintenanceEmployeeOptions,pumpOptions=selectablePumpOptions(parseConfigOptions(maintenanceConfig.optJSONArray("availablePumps")),assets),partTypes=configPartTypes(maintenanceConfig),positionOptions=configPositions(maintenanceConfig),partAlertDays=configPartAlertDays(maintenanceConfig),titleOf={u->titleOfUser(allTitles,u)},typeOptions=parseConfigOptions(maintenanceConfig.optJSONArray("availableWorkTypes")),initial=null,onDismiss={dialog=""},onSaveExtras={extras->saveHelperExtrasLocally(uiPrefs,session!!.username,extras);runRequest { persistHelperExtras(session!!,extras);announce("save","تم حفظ إعدادات الصيانة","Maintenance settings saved") }},onSave={entry ->
                val s=session ?: return@MaintenanceDialog
                val eventAt = Instant.now().toString()
                val opId = UUID.randomUUID().toString()
                // 1.0.100: المشرف يسجّل العمل باسم الموظف الذي اختاره، ويبقى اسمه كمُدخِل للسجل.
                val assignee = if (s.admin) entry.optString("employee").trim().ifBlank { s.username } else s.username
                if (!sameUserName(assignee, s.username)) entry.put("recordedBy", s.username)
                entry.put("employee",assignee).put("createdBy",assignee).put("timestamp",maintenanceTimestampMillis(entry).takeIf{it>0L}?:System.currentTimeMillis()).put("createdAt",eventAt).put("siteLocationAtSave",maintenanceConfig.optString("siteLocation")).put("workOrderNo",maintenanceWorkOrderNumber(opId))
                queueOfflineOperation("maintenance_create", JSONObject().put("entry", JSONObject(entry.toString())), operationId=opId, eventAt=eventAt)
                entry.put("_offlineOperationId", opId).put("_localPending", true)
                maint = listOf(MaintenanceEntry(entry.optString("workType", "عمل صيانة"), assignee, entry.optString("timestamp"), entry.optString("workStatus", "Pending"), entry.optString("workDetails"), JSONObject(entry.toString()))) + maint
                val localData = JSONObject(maintenanceConfig.toString())
                val log = JSONArray(localData.optJSONArray("maintenanceLog")?.toString() ?: "[]").put(JSONObject(entry.toString()))
                localData.put("maintenanceLog", log)
                saveCachedJson(cachePrefs, cacheKey("maintenance_data"), JSONObject().put("data", localData))
                dialog=""
                announce("save", "حُفظ سجل الصيانة على الجهاز", "Maintenance record saved on this device")
                scope.launch { syncOutboxAndConfirm() }
            })
            "editMaintenance" -> selectedMaintenance?.let { entry -> MaintenanceDialog(text,session=session!!,inventoryItems=itemsState,allLogs=maint,username=session!!.username,isAdmin=session!!.admin,employeeOptions=maintenanceEmployeeOptions,pumpOptions=selectablePumpOptions(parseConfigOptions(maintenanceConfig.optJSONArray("availablePumps")),assets,entry.raw.optString("pump",entry.raw.optString("assetCode"))),partTypes=configPartTypes(maintenanceConfig),positionOptions=configPositions(maintenanceConfig),partAlertDays=configPartAlertDays(maintenanceConfig),titleOf={u->titleOfUser(allTitles,u)},typeOptions=parseConfigOptions(maintenanceConfig.optJSONArray("availableWorkTypes")),initial=entry,onDismiss={dialog=""},onSaveExtras={extras->saveHelperExtrasLocally(uiPrefs,session!!.username,extras);runRequest { persistHelperExtras(session!!,extras);announce("save","تم حفظ إعدادات الصيانة","Maintenance settings saved") }},onSave={updated->
                val s=session!!
                val refreshedVersion=refreshedMaintenanceVersions[maintenanceRefreshIdentity(entry.raw)]
                val targetKey=refreshedVersion?.first ?: maintenanceRecordKey(entry.raw)
                val expected=refreshedVersion?.second ?: entry.raw.optString("_recordUpdatedAt")
                if(targetKey.isBlank() || expected.isBlank()) { staleRefreshPrompt=SafeListRefreshPrompt(section="maintenance",maintenanceEntry=entry); return@MaintenanceDialog }
                val pendingEdit=readOfflineOutbox(cachePrefs,s.username).firstOrNull { it.optString("type")=="maintenance_edit" && it.optJSONObject("payload")?.optString("entryKey")==targetKey && it.optString("status")!="synced" }
                if(pendingEdit!=null) {
                    // 1.0.148: إن كان التعديل السابق متوقفًا بسبب رفض/تعارض (لا يُعاد تلقائيًا) نعيد إظهار شريط
                    // «إعادة المحاولة / تجاهل العملية» حتى لو أُغلق سابقًا، ونذكر السبب بدل «انتظر» بلا نهاية.
                    if(isQueueProblem(pendingEdit)) {
                        dismissedProblemId=""
                        offlineQueueMessage=queueProblemMessage(cachePrefs,s.username,"")
                        val why=pendingEdit.optString("statusMessage").ifBlank { text("تعذر الإرسال","Sending failed") }
                        error=text("تعديلك السابق لهذا السجل متوقف: $why — اضغط «إعادة المحاولة» أو «تجاهل العملية» في الشريط بالأعلى.","Your previous edit is stopped: $why — tap Retry or Discard in the banner above.")
                    } else error=text("هذا السجل لديه تعديل ينتظر المزامنة؛ انتظر تأكيده قبل تعديل جديد.","This record already has an edit waiting to sync; wait for confirmation before editing again.")
                    return@MaintenanceDialog
                }
                val eventAt=Instant.now().toString()
                val currentSiteLocation=maintenanceConfig.optString("siteLocation").trim()
                val siteLocationForEdit=if(currentSiteLocation.isNotBlank()) currentSiteLocation else updated.optString("siteLocationAtSave").ifBlank { updated.optString("siteLocation",updated.optString("site")) }
                updated.put("_entryKey",targetKey).put("_recordUpdatedAt",expected).put("createdBy",maintenanceRecordOwner(entry.raw)).put("updatedBy",s.username).put("updatedAt",eventAt).put("siteLocationAtSave",siteLocationForEdit)
                if(!s.admin) updated.put("employee",entry.person)
                val opId=queueOfflineOperation("maintenance_edit",JSONObject().put("entryKey",targetKey).put("expectedUpdatedAt",expected).put("entry",JSONObject(updated.toString())),eventAt=eventAt)
                val local=JSONObject(updated.toString()).put("_localPending",true).put("_offlineOperationId",opId)
                val edited=maintenanceEntryFromRaw(local)
                maint=maint.map { if(maintenanceRecordKey(it.raw)==targetKey) edited else it }
                val cached=JSONObject(maintenanceConfig.toString())
                val cachedRows=cached.optJSONArray("maintenanceLog")?:JSONArray()
                val replacement=JSONArray(); var replaced=false
                for(i in 0 until cachedRows.length()) { val row=cachedRows.optJSONObject(i)?:JSONObject(); if(!replaced && maintenanceRecordKey(row)==targetKey){replacement.put(JSONObject(local.toString()));replaced=true}else replacement.put(row) }
                if(!replaced) replacement.put(JSONObject(local.toString()))
                cached.put("maintenanceLog",replacement); maintenanceConfig=cached
                saveCachedJson(cachePrefs,cacheKey("maintenance_data"),JSONObject().put("data",cached))
                dialog=""
                announce("save", "حُفظ تعديل الصيانة على الجهاز", "Maintenance edit saved on this device")
                scope.launch { syncOutboxAndConfirm() }
            }) }
            "order" -> WorkOrderDialog(text,assets=assets.filterNot{isArchivedAsset(it)},employees=employeeNames,onDismiss={dialog=""},onSave={x->runRequest { Api.request("/maintenance/work-orders","POST",JSONObject().put("workOrder",x.put("created_by",session!!.username)),session);dialog="";announce("save","تم إنشاء أمر العمل","Work order created");loadPage("maintenance",force=true) }})
            "asset" -> AssetDialog(text,onDismiss={dialog=""},onSave={x->runRequest { Api.request("/maintenance/assets","POST",JSONObject().put("asset",x.put("created_by",session!!.username)),session);dialog="";announce("save","تمت إضافة الأصل","Asset added");loadPage("maintenance",force=true) }})
            "account" -> if(session?.admin == true) AccountDialog(text,titleSuggestions=allTitles.values.toList(),onDismiss={dialog=""},onSave={u,p,section,title,code,access->runRequest { val admin=adminAuthJson(session!!);Api.request("/users/add","POST",JSONObject().put("user",access.putTo(JSONObject().put("userName",u).put("secret",p).put("section",section).put("jobTitle",title).put("shiftCode",code))).put("adminAuth",admin),session);dialog="";announce("save","تمت إضافة الحساب","Account added");loadPage("accounts",force=true) }})
            "editAccount" -> if(session?.admin == true) accountToEdit?.let { old -> AccountEditDialog(old,text,titleSuggestions=allTitles.values.toList(),onDismiss={dialog=""},onSave={u,p,section,title,code,access->runRequest { val admin=adminAuthJson(session!!);Api.request("/users/update","PUT",JSONObject().put("originalUserName",old.optString("userName")).put("user",access.putTo(JSONObject().put("userName",u).put("secret",p).put("section",section).put("jobTitle",title).put("shiftCode",code))).put("adminAuth",admin),session);dialog="";announce("save","تم حفظ تعديل الحساب","Account updated");loadPage("accounts",force=true) }}) }
            "movements" -> MovementDialog(movements,text,titles=allTitles){dialog=""}
            "announcementPhoto" -> if(session?.admin==true) AnnouncementPhotoDialog(session!!,maint,announcements,announcementDisplayCount,announcementAutoRotate,announcementRotationSeconds,text,onDismiss={dialog=""},
                onSetDisplayCount={count -> val safe=count.coerceIn(1,5); announcementDisplayCount=safe; uiPrefs.edit().putInt("announcementDisplayCount",safe).apply(); runRequest { val response=Api.request("/announcements/settings","PUT",JSONObject().put("displayCount",safe),session); val saved=response.optJSONObject("settings")?.optInt("displayCount",safe)?.coerceIn(1,5)?:safe; announcementDisplayCount=saved;uiPrefs.edit().putInt("announcementDisplayCount",saved).apply();announce("save",text("تم حفظ إعدادات الإعلانات","Announcement settings saved"),"Announcement settings saved") }},
                onSetAutoRotate={enabled -> announcementAutoRotate=enabled; uiPrefs.edit().putBoolean("announcementAutoRotate",enabled).apply(); runRequest { val response=Api.request("/announcements/settings","PUT",JSONObject().put("autoRotate",enabled),session); val settings=response.optJSONObject("settings")?:throw IllegalStateException(tr("لم يؤكد الخادم حفظ إعداد التبديل","Server didn't confirm the rotation setting")); announcementAutoRotate=settings.optBoolean("autoRotate",enabled);uiPrefs.edit().putBoolean("announcementAutoRotate",announcementAutoRotate).apply();announce("save",if(announcementAutoRotate)"تم تشغيل التبديل التلقائي للجميع" else "تم إيقاف التبديل التلقائي للجميع",if(announcementAutoRotate)"Automatic rotation enabled for everyone" else "Automatic rotation disabled for everyone") }},
                onSetRotationInterval={seconds -> val safeS=seconds.coerceIn(5,30); announcementRotationSeconds=safeS; uiPrefs.edit().putInt("announcementRotationSeconds",safeS).apply(); runRequest { val response=Api.request("/announcements/settings","PUT",JSONObject().put("rotationIntervalSeconds",safeS),session); val settings=response.optJSONObject("settings")?:throw IllegalStateException(tr("لم يؤكد الخادم حفظ مدة العرض","Server didn't confirm the display duration")); announcementRotationSeconds=settings.optInt("rotationIntervalSeconds",seconds).coerceIn(5,30);uiPrefs.edit().putInt("announcementRotationSeconds",announcementRotationSeconds).apply();announce("save","تم حفظ مدة العرض للجميع","Display duration saved for everyone") }},
                onPublish={id,relatedTimestamp,title,body,url,display,autoMode,autoCount,tapOpenRecord,subtype,shortText,pinned,showNewBadge,showDateSource,expiresAt,websiteLink,linkMode,onSaved -> runRequest {
                    val active=session ?: throw IllegalStateException(tr("انتهت الجلسة؛ سجّل الدخول مجددًا","Session ended; sign in again"))
                    val timestamp=relatedTimestamp.orEmpty()
                    val isMaint = timestamp.isNotBlank() || autoMode == "lastN" || autoMode == "last24h"
                    val category=if(isMaint) "maintenance" else "general"
                    val payload=JSONObject().put("title",title.trim().take(120)).put("message",body.trim().take(2000)).put("imageUrl",url.trim())
                        .put("category",category).put("relatedType",if(isMaint)"maintenance" else "").put("relatedId",timestamp)
                        .put("enabled",display).put("notifyUsers",false).put("soundEnabled",false).put("sortOrder",0)
                        .put("autoMode",autoMode).put("autoCount",autoCount.coerceIn(1,20)).put("tapOpenRecord",tapOpenRecord).put("subtype",subtype).put("shortText",shortText.trim().take(400)).put("pinned",pinned).put("showNewBadge",showNewBadge).put("showDateSource",showDateSource).put("expiresAt",expiresAt.trim()).put("link",websiteLink.trim().take(2048)).put("linkMode",linkMode)
                    val current=Api.request("/announcements?limit=100",session=active).optJSONArray("announcements") ?: JSONArray()
                    val existingId=id
                    if(existingId!=null) payload.put("id",existingId)
                    val write=if(existingId!=null) Api.request("/announcements","PUT",JSONObject().put("id",existingId).put("announcement",payload),active)
                        else Api.request("/announcements","POST",JSONObject().put("announcement",payload),active)
                    val written=write.optJSONObject("announcement") ?: throw IllegalStateException(tr("لم يُرجع الخادم الإعلان المحفوظ","Server didn't return the saved announcement"))
                    val refreshed=Api.request("/announcements?limit=100",session=active)
                    val rows=refreshed.optJSONArray("announcements") ?: JSONArray()
                    val persisted=(0 until rows.length()).mapNotNull { rows.optJSONObject(it) }.firstOrNull { it.optLong("id")==written.optLong("id") }
                        ?: throw IllegalStateException(tr("أُرسل الإعلان لكن لم يظهر في قراءة التحقق؛ افحصه قبل إعادة المحاولة","Announcement sent but not found on verification; check it before retrying"))
                    if((title.isNotBlank()&&persisted.optString("title")!=title.trim().take(120))||persisted.optString("relatedId")!=timestamp||persisted.optBoolean("enabled",true)!=display||persisted.optString("imageUrl")!=url.trim()||persisted.optString("message")!=body.trim().take(2000)||persisted.optString("link")!=websiteLink.trim().take(2048))
                        throw IllegalStateException(tr("بيانات الإعلان لم تُحفظ كما أُرسلت؛ تحقق قبل تكرار الحفظ","Announcement wasn't saved as sent; check before saving again"))
                    announcements=JSONArray(rows.toString())
                    withContext(Dispatchers.IO){saveCachedJson(cachePrefs,cacheKey("announcements"),JSONObject().put("announcements",rows))}
                    onSaved()
                    announce("upload", if(display) "تم النشر" else "تم حفظ الإعلان", if(display) "Published" else "Announcement saved")
                }},
                onToggle={id,enabled -> val optimistic=JSONArray(announcements.toString()); var found=false; for(i in 0 until optimistic.length()){val it2=optimistic.optJSONObject(i); if(it2!=null && it2.optLong("id")==id){it2.put("enabled",enabled); found=true}}; if(found){announcements=optimistic; saveCachedJson(cachePrefs,cacheKey("announcements"),JSONObject().put("announcements",optimistic))}; announce("save",if(enabled)"تم إظهار الإعلان" else "تم إخفاء الإعلان",if(enabled)"Announcement shown" else "Announcement hidden"); runRequest { Api.request("/announcements","PUT",JSONObject().put("id",id).put("announcement",JSONObject().put("enabled",enabled)),session);val rows=Api.request("/announcements?limit=100",session=session).optJSONArray("announcements")?:JSONArray();announcements=JSONArray(rows.toString());saveCachedJson(cachePrefs,cacheKey("announcements"),JSONObject().put("announcements",rows)) }},
                onDisable={id ->
                    val row=(0 until announcements.length()).mapNotNull{announcements.optJSONObject(it)}.firstOrNull{it.optLong("id")==id}
                    val announcementName=row?.optString("title").orEmpty().ifBlank{text("الإعلان رقم $id", "Announcement #$id")}
                    deleteConfirmRequest=DeleteRequest(text("حذف الإعلان؟", "Delete announcement?"),announcementName,
                        text("سيُحذف نهائيًا من القائمة والرئيسية.", "It will be permanently removed from the list and home."),
                        action={
                            val beforeDelete=JSONArray(announcements.toString())
                            val optimistic=JSONArray(); for(i in 0 until beforeDelete.length()){val item=beforeDelete.optJSONObject(i); if(item==null || item.optLong("id")!=id) item?.let{optimistic.put(it)}}
                            announcements=optimistic; saveCachedJson(cachePrefs,cacheKey("announcements"),JSONObject().put("announcements",optimistic))
                            var deleted=false; var networkFailed=false
                            try {
                                val response=Api.request("/announcements","DELETE",JSONObject().put("id",id),session)
                                deleted=response.optBoolean("deleted", response.optLong("deletedId",0L)==id || response.optString("status")=="success")
                            } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                              catch (e: Exception) { networkFailed=true; val msg=e.message.orEmpty(); if(e is ApiHttpException) error=msg }
                            if(deleted){
                                try { val rows=Api.request("/announcements?limit=100",session=session).optJSONArray("announcements")?:JSONArray(); announcements=JSONArray(rows.toString()); saveCachedJson(cachePrefs,cacheKey("announcements"),JSONObject().put("announcements",rows)) } catch (_:Exception) {}
                                announce("delete","تم حذف الإعلان","Announcement deleted")
                            } else {
                                announcements=beforeDelete; saveCachedJson(cachePrefs,cacheKey("announcements"),JSONObject().put("announcements",beforeDelete))
                                if(networkFailed){
                                    if(error.isBlank()) announce("error","تعذر الاتصال بالخادم؛ لم يتم الحذف","Could not reach the server; not deleted",notify=false)
                                    else announce("error",error,"Could not complete the request",notify=false)
                                } else announce("error","تعذر حذف الإعلان؛ أعد المحاولة","Could not delete the announcement; try again",notify=false)
                            }
                        })
                },
                onReorder={id,newIndex -> val localList=(0 until announcements.length()).mapNotNull{announcements.optJSONObject(it)?.let{JSONObject(it.toString())}}.sortedWith(compareBy<JSONObject>{it.optInt("sortOrder",0)}.thenByDescending{it.optString("updatedAt",it.optString("createdAt",""))}).toMutableList(); val localItem=localList.firstOrNull{it.optLong("id")==id}; if(localItem!=null){localList.remove(localItem); localList.add(newIndex.coerceIn(0,localList.size),localItem); localList.forEachIndexed{i,row->row.put("sortOrder",i)}; val localArr=JSONArray(localList.map{it.toString()}); announcements=localArr; saveCachedJson(cachePrefs,cacheKey("announcements"),JSONObject().put("announcements",localArr))}; runRequest { val current=Api.request("/announcements?limit=100",session=session).optJSONArray("announcements")?:JSONArray();val list=(0 until current.length()).mapNotNull{current.optJSONObject(it)?.let{JSONObject(it.toString())}}.sortedWith(compareBy<JSONObject>{it.optInt("sortOrder",0)}.thenByDescending{it.optString("updatedAt",it.optString("createdAt",""))}).toMutableList();val item=list.firstOrNull{it.optLong("id")==id}?:throw IllegalStateException(tr("الإعلان غير موجود","Announcement not found"));list.remove(item);list.add(newIndex.coerceIn(0,list.size),item);list.forEachIndexed{i,row->Api.request("/announcements","PUT",JSONObject().put("id",row.optLong("id")).put("announcement",JSONObject().put("sortOrder",i)),session)};val rows=Api.request("/announcements?limit=100",session=session).optJSONArray("announcements")?:JSONArray();announcements=JSONArray(rows.toString());saveCachedJson(cachePrefs,cacheKey("announcements"),JSONObject().put("announcements",rows));announce("save","تم ترتيب الإعلانات","Announcement order saved") }})
            "about" -> AboutDialog(text,onDismiss={dialog=""})
            "backup" -> if (session?.admin == true) BackupDialog(
                itemsState.size, text,
                onDismiss = { dialog = "" },
                onCloudSave = {
                    if (session?.admin != true) {
                        dialog = ""
                        showToast(text("النسخ الاحتياطي متاح للمشرف فقط.", "Backups are available to admins only."), ToastKind.ERROR)
                    } else runRequest {
                        val active = session ?: throw IllegalStateException(tr("انتهت الجلسة؛ سجّل الدخول مجددًا","Session ended; sign in again"))
                        if (!active.admin) throw IllegalStateException(text("النسخ الاحتياطي متاح للمشرف فقط.", "Backups are available to admins only."))
                        val data = Api.request("/inventory", session=active).optJSONObject("data") ?: JSONObject()
                        if ((data.optJSONArray("inventory")?.length() ?: 0) == 0) throw IllegalStateException(text("لا توجد أصناف لحفظها في النسخة السحابية", "There are no inventory items to save to cloud backup"))
                        val result = Api.request("/backup", "PUT", JSONObject().put("data", data), active)
                        if (result.optString("status") != "success") throw IllegalStateException(text("لم يؤكد الخادم حفظ النسخة", "The service did not confirm the backup"))
                        announce("save", "حُفظت نسخة المخزون على الخدمة الحالية", "Inventory backup saved to the current service")
                        dialog = ""
                    }
                },
                onLocalSave = {
                    if (session?.admin != true) {
                        dialog = ""
                        showToast(text("النسخ الاحتياطي متاح للمشرف فقط.", "Backups are available to admins only."), ToastKind.ERROR)
                    } else if (itemsState.isEmpty()) {
                        showToast(text("لا توجد أصناف محمّلة لإنشاء نسخة محلية.", "No loaded inventory items are available for a local backup."), ToastKind.INFO)
                    } else withDownloadNotifications {
                        try {
                            val filename = "النظام-المتكامل-مخزن-وصيانة-نسخة-احتياطية-${System.currentTimeMillis()}.json"
                            val fileLocation = saveJsonBackup(ctx, filename, inventoryBackupJson(itemsState).toString(2))
                            showToast(if (Build.VERSION.SDK_INT >= 29) text("حُفظ ملف JSON في التنزيلات", "JSON backup saved to Downloads") else text("حُفظ ملف JSON في مساحة تنزيلات التطبيق: $fileLocation", "JSON backup saved in app downloads: $fileLocation"), ToastKind.SAVE)
                            dialog = ""
                        } catch (e: Exception) {
                            showToast(text("تعذر حفظ الملف: ${e.localizedMessage ?: "خطأ"}", "Could not save file: ${e.localizedMessage ?: "error"}"), ToastKind.ERROR)
                        }
                    }
                }
            )
            "editOrder" -> selectedOrder?.let { o ->
                val active=session
                if(active!=null && canEditWorkOrder(o,active)) WorkOrderEditDialog(o,active.admin,text,employees=employeeNames,onDismiss={dialog="orderDetails"},onSave={data->
                    val current=session
                    if(current==null || !canEditWorkOrder(o,current)){dialog="orderDetails";showToast(text("لا يمكنك تعديل أمر عمل أنشأه موظف آخر.","You can only edit work orders you created."),ToastKind.ERROR)}
                    else runRequest { Api.request("/maintenance/work-orders/${o.id}","PATCH",JSONObject().put("workOrder",data.put("actor",current.username)),current);dialog="orderDetails";announce("save","تم حفظ تعديل أمر العمل","Work order updated");loadPage("maintenance",force=true) }
                }) else {dialog="orderDetails";showToast(text("تعديل أمر العمل متاح لمنشئه أو للمشرف فقط.","Only its creator or an admin can edit this work order."),ToastKind.ERROR)}
            }
            "orderDetails" -> selectedOrder?.let { o -> WorkOrderDetailsDialog(o,itemsState,orderComments,orderParts,session!!,text,canEdit=canEditWorkOrder(o,session!!),onDismiss={dialog=""},onEdit={dialog="editOrder"},onStatus={status->runRequest {
                val active=session ?: throw IllegalStateException(tr("انتهت الجلسة؛ سجّل الدخول مجددًا","Session ended; sign in again"))
                val base="/maintenance/work-orders/${o.id}"
                var completionLogReady = true
                if(status=="closed") {
                    val first=Api.request("/maintenance",session=active)
                    val firstRows=first.optJSONObject("data")?.optJSONArray("maintenanceLog")?:first.optJSONArray("maintenanceLog")?:JSONArray()
                    var linked=hasWorkOrderMaintenanceLog(firstRows,o.id,o.number) || o.raw.optString("source")=="legacy"
                    if(!linked) {
                        val issued=Api.request("$base/parts",session=active).optJSONArray("parts")?:JSONArray()
                        val resolvedAsset=assets.firstOrNull{it.optLong("id")==o.raw.optLong("asset_id")}
                        val assetCode=o.raw.optString("asset_code").ifBlank{resolvedAsset?.optString("asset_code").orEmpty()}
                        val entry=workOrderMaintenanceEntry(o.raw,issued,active.username,assetCode)
                        val operationId=workOrderCompletionOperationId(o.id)
                        val eventAt=Instant.now().toString()
                        queueOfflineOperation("maintenance_create",JSONObject().put("entry",entry),operationId,eventAt)
                        withContext(Dispatchers.IO) { syncOfflineOutboxNow(cachePrefs,active.username.trim(),active,ctx.applicationContext) }
                        confirmSyncedOperations()
                        val confirmed=Api.request("/maintenance",session=active)
                        val confirmedRows=confirmed.optJSONObject("data")?.optJSONArray("maintenanceLog")?:confirmed.optJSONArray("maintenanceLog")?:JSONArray()
                        linked=hasWorkOrderMaintenanceLog(confirmedRows,o.id,o.number)
                        if(!linked) {
                            completionLogReady=false
                            error=text("لم يصل تأكيد سجل الصيانة؛ لم أُغلق أمر العمل. أعد المحاولة بعد عودة الاتصال.","Maintenance log confirmation is still missing; the work order remains open. Retry when connected.")
                        }
                    }
                }
                if(completionLogReady) {
                    val patch=JSONObject().put("status",status).put("actor",active.username)
                    if(status=="closed") patch.put("completed_at",Instant.now().toString())
                    Api.request(base,"PATCH",JSONObject().put("workOrder",patch),active)
                    announce("save","تم تحديث الحالة وربط سجل الصيانة دون خصم القطع مجددًا","Status updated and maintenance log linked without a second stock deduction",notify=false)
                    loadPage("maintenance",force=true)
                }
            }},onComment={comment->runRequest { Api.request("/maintenance/work-orders/${o.id}/comments","POST",JSONObject().put("comment",comment).put("userName",session!!.username),session);val a=Api.request("/maintenance/work-orders/${o.id}/comments",session=session).optJSONArray("comments")?:JSONArray();orderComments=(0 until a.length()).map{a.getJSONObject(it)};announce("save","تم حفظ التعليق","Comment saved") }},onIssuePart={item,qty->runRequest { Api.request("/maintenance/work-orders/${o.id}/parts","POST",JSONObject().put("inventoryItemId",item.id).put("itemName",item.ar).put("quantity",qty).put("userName",session!!.username),session);val a=Api.request("/maintenance/work-orders/${o.id}/parts",session=session).optJSONArray("parts")?:JSONArray();orderParts=(0 until a.length()).map{a.getJSONObject(it)};val j=Api.request("/inventory/items",session=session).optJSONArray("items")?:JSONArray();itemsState=(0 until j.length()).map{j.getJSONObject(it).toItem()};saveCachedJson(cachePrefs,cacheKey("inventory_items"),JSONObject().put("items",j));announce("save","تم حفظ صرف القطعة","Part issue saved") }}) }
        }
        staleRefreshPrompt?.let { prompt -> SafeListRefreshDialog(prompt,english,text,onRefresh={refreshStaleList()},onDismiss={staleRefreshPrompt=null}) }
        }
        }
    }
}
