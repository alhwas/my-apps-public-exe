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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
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
import androidx.compose.ui.text.input.VisualTransformation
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

// شاشة الدخول والرئيسية وبطاقاتها.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

@Composable internal fun LoginScreen(busy:Boolean,error:String,english:Boolean,onLanguage:()->Unit,onLogin:(String,String)->Unit) {
    var secret by remember { mutableStateOf("") }
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val enabled = !busy && secret.isNotBlank()
    val cardShape = RoundedCornerShape(28.dp)
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Navy, Color(0xFF1E3A5F), Color(0xFF0F2D5C)))).systemBarsPadding().imePadding(), contentAlignment=Alignment.Center) {
        DiamondPatternBackground(dark=true,modifier=Modifier.matchParentSize())
        Box(Modifier.align(Alignment.TopStart).offset(x=(-90).dp,y=(-60).dp).size(300.dp).background(Brush.radialGradient(listOf(Blue.copy(alpha=.26f), Color.Transparent))))
        Box(Modifier.align(Alignment.BottomEnd).offset(x=100.dp,y=80.dp).size(320.dp).background(Brush.radialGradient(listOf(Cyan.copy(alpha=.18f), Color.Transparent))))
        RiseIn(entered, 0) {
            Column(Modifier.padding(horizontal=24.dp).widthIn(max=420.dp).fillMaxWidth().clip(cardShape).background(Color.White.copy(alpha=.07f)).border(1.dp, Color.White.copy(alpha=.14f), cardShape).padding(26.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.End) { TextButton(onClick=onLanguage, colors=ButtonDefaults.textButtonColors(contentColor=Color(0xFF93C5FD))) { Text(if (english) "العربية" else "English") } }
                Image(painterResource(R.drawable.app_logo), contentDescription="النظام المتكامل-مخزن وصيانة", modifier=Modifier.size(92.dp).clip(RoundedCornerShape(24.dp)))
                Spacer(Modifier.height(12.dp))
                Text("النظام المتكامل-مخزن وصيانة", fontSize=24.sp, fontWeight=FontWeight.ExtraBold, color=Color.White)
                Text(if (english) "One sign-in for inventory & maintenance" else "تسجيل موحّد للمخزون والصيانة", color=Color.White.copy(alpha=.6f), fontSize=13.sp, textAlign=TextAlign.Center, modifier=Modifier.padding(top=2.dp))
                Spacer(Modifier.height(22.dp))
                // 1.0.157: عين لإظهار/إخفاء كلمة المرور.
                var showSecret by remember { mutableStateOf(false) }
                OutlinedTextField(secret, { secret = it }, Modifier.fillMaxWidth(), shape=RoundedCornerShape(14.dp), label={ Text(if (english) "Password / PIN" else "كلمة المرور / الرقم السري") }, singleLine=true, visualTransformation=if (showSecret) VisualTransformation.None else PasswordVisualTransformation(), keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Password),
                    trailingIcon={ IconButton(onClick={ showSecret = !showSecret }) { Icon(if (showSecret) SvgIcons.EyeOff else SvgIcons.Eye, if (showSecret) (if (english) "Hide password" else "إخفاء كلمة المرور") else (if (english) "Show password" else "إظهار كلمة المرور"), tint=Color.White.copy(alpha=.75f)) } },
                    colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White, unfocusedTextColor=Color.White, focusedBorderColor=Color(0xFF60A5FA), unfocusedBorderColor=Color.White.copy(alpha=.25f), focusedLabelColor=Color(0xFF93C5FD), unfocusedLabelColor=Color.White.copy(alpha=.6f), cursorColor=Color.White))
                if (error.isNotBlank()) Text(error, color=Color(0xFFF87171), fontSize=13.sp, modifier=Modifier.padding(top=10.dp))
                Spacer(Modifier.height(20.dp))
                Box(Modifier.fillMaxWidth().height(52.dp).pressable { if (enabled) onLogin("", secret) }.clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(Blue.copy(alpha=if (enabled) 1f else .4f), Color(0xFF1D4ED8).copy(alpha=if (enabled) 1f else .4f)))), contentAlignment=Alignment.Center) {
                    if (busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth=2.dp, color=Color.White) else Text(if (english) "Sign in" else "دخول موحّد", fontSize=16.sp, fontWeight=FontWeight.Bold, color=Color.White)
                }
                Text(if (english) "Your existing service and accounts remain in use" else "يستخدم التطبيق حساباتك وخدمتك الحالية دون تغيير الخادم", fontSize=11.sp, color=Color.White.copy(alpha=.45f), textAlign=TextAlign.Center, modifier=Modifier.padding(top=18.dp))
            }
        }
    }
}

/* 1.0.176/W: حدّ لعرض محتوى الشاشات الكبيرة في ويندوز فلا تمتدّ البطاقات والقوائم على الشاشة كلّها. */
internal val WindowsContentMaxWidth = 1180.dp
internal fun Modifier.windowsContentMaxWidth(): Modifier = this.widthIn(max = WindowsContentMaxWidth).fillMaxWidth()

/*
 * 1.0.176/W: في ويندوز لا تنال منطقة التمرير التركيز وحدها.
 * نلتقط الأسهم وPageUp/PageDown من سلسلة التمرير نفسها (بعد أن تكون الشاشة أو عنصر داخلها مركّزة)
 * ونتحرّك بمقدار خطوة لصق، مع إبقاء بقية مفاتيح التركيز كما هي.
 */
internal fun Modifier.windowsKeyScroll(scroll: (Float) -> Unit): Modifier = this.onPreviewKeyEvent { event ->
    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
    val delta = when(event.key) {
        Key.DirectionDown -> 260f
        Key.DirectionUp -> -260f
        Key.PageDown -> 760f
        Key.PageUp -> -760f
        else -> return@onPreviewKeyEvent false
    }
    scroll(delta); true
}

/*
 * 1.0.176/W: تمرير لين بالكيبورد داخل النوافذ — الأسهم وPageUp/PageDown وHome/End
 * بتحريك متحرك (animateScrollBy) بدل القفز الفوري، فتكون الاستجابة سلسة وسريعة.
 * يُلتقط في مرحلة onPreview قبل الحقول النصية، فلا تبتلع الحقول مفاتيح التمرير.
 */
/*
 * 1.0.176/W fix: طلب التركيز من خارج نافذة الحوار يطلق
 * "FocusRequester is not initialized" لأن Modifier.focusRequester داخل
 * AlertDialog/Dialog لم يُرفق بعد عند تشغيل LaunchedEffect في المكوّن الأب.
 * هذا المساعد يلتقط الاستثناء ويعيد المحاولة حتى يُرفق المُعدِّل داخل النافذة،
 * فلا ينهار فتح التعديل/التفاصيل أبدًا، ويبقى التمرير بالكيبورد فوريًا.
 */
internal suspend fun safeRequestScrollFocus(requester: FocusRequester) {
    repeat(10) {
        try { requester.requestFocus(); return } catch (_: Exception) { }
        if (it < 9) kotlinx.coroutines.delay(60)
    }
}

internal fun Modifier.windowsSmoothScroll(scrollState: ScrollState, scope: CoroutineScope): Modifier = this.onPreviewKeyEvent { event ->
    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
    when (event.key) {
        Key.DirectionDown -> { scope.launch { scrollState.animateScrollBy(260f) }; true }
        Key.DirectionUp -> { scope.launch { scrollState.animateScrollBy(-260f) }; true }
        Key.PageDown -> { scope.launch { scrollState.animateScrollBy(760f) }; true }
        Key.PageUp -> { scope.launch { scrollState.animateScrollBy(-760f) }; true }
        Key.MoveHome -> { scope.launch { scrollState.animateScrollTo(0) }; true }
        Key.MoveEnd -> { scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }; true }
        else -> false
    }
}

internal fun Modifier.windowsSmoothListScroll(listState: LazyListState, scope: CoroutineScope): Modifier = this.onPreviewKeyEvent { event ->
    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
    when (event.key) {
        Key.DirectionDown -> { scope.launch { listState.animateScrollBy(260f) }; true }
        Key.DirectionUp -> { scope.launch { listState.animateScrollBy(-260f) }; true }
        Key.PageDown -> { scope.launch { listState.animateScrollBy(760f) }; true }
        Key.PageUp -> { scope.launch { listState.animateScrollBy(-760f) }; true }
        Key.MoveHome -> { scope.launch { listState.animateScrollToItem(0) }; true }
        Key.MoveEnd -> { scope.launch { listState.animateScrollToItem(Int.MAX_VALUE) }; true }
        else -> false
    }
}

@Composable internal fun HomeScreen(session:Session,itemCount:Int,maintCount:Int,orderCount:Int,lowStockCount:Int,openOrderCount:Int,dashboardImageUrl:String?,dashboardImageCaption:String?,dashboardAnnouncementText:String?,announcements:List<AnnouncementCardData>,criticalAlerts:List<AnnouncementCardData>,announcementDisplayCount:Int,announcementAutoRotate:Boolean,announcementRotationSeconds:Int,lowRedCount:Int,lowYellowCount:Int,dark:Boolean,soundEnabled:Boolean,text:(String,String)->String,onDark:()->Unit,onSoundToggle:()->Unit,onLogout:()->Unit,onOpen:(String)->Unit,onOpenWorkOrder:(WorkOrder)->Unit,onOpenMaintenanceRecord:(MaintenanceEntry)->Unit,onLowStock:()->Unit,onBackup:()->Unit,onOpenAnnouncement:(AnnouncementCardData)->Unit={},handoverSection:@Composable ()->Unit={},rotationBadge:@Composable ()->Unit={},partLifeSection:@Composable ()->Unit={},onOpenAlert:(LocalAlertPayload)->Unit={}) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val ink = if (dark) Color(0xFFF1F5F9) else Color(0xFF1A202C)
    val sub = if (dark) Color(0xFF94A3B8) else Muted
    val pillShape = RoundedCornerShape(999.dp)
    var accountMenu by remember { mutableStateOf(false) }
    // 1.0.146: عدّاد التنبيهات غير المقروءة + قائمة التنبيهات ونافذة الحدث (محلية).
    val alertsCtx = LocalContext.current
    val alertsTick = localAlertsTick.intValue
    val alertsUnread = remember(alertsTick) { LocalAlertStore.unreadCount(alertsCtx) }
    var showAlerts by remember { mutableStateOf(false) }
    val homeScrollState = rememberScrollState()
    val homeScrollFocus = remember { FocusRequester() }
    val homeScrollScope = rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(homeScrollFocus) }
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(sectionAccent("home")))
        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds(), contentAlignment=Alignment.TopCenter) {
            Column(Modifier.windowsContentMaxWidth().fillMaxHeight().focusRequester(homeScrollFocus).focusable().windowsKeyScroll { delta -> if(!accountMenu) homeScrollScope.launch { homeScrollState.scrollBy(delta) } }.verticalScroll(homeScrollState).navigationBarsPadding().padding(horizontal=16.dp,vertical=12.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                RiseIn(entered, 0) {
                    Row(Modifier.fillMaxWidth().shadow(12.dp,pillShape,ambientColor=Navy.copy(alpha=.08f),spotColor=Navy.copy(alpha=.14f)).clip(pillShape).background(if (dark) DarkSurface.copy(alpha=.96f) else Color.White.copy(alpha=.96f)).border(1.dp,Color(0xFF94A3B8).copy(alpha=.18f),pillShape).padding(horizontal=12.dp,vertical=6.dp), verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            Row(Modifier.clip(pillShape).clickable { accountMenu = true }.padding(vertical=3.dp), verticalAlignment=Alignment.CenterVertically) {
                                Box(Modifier.size(30.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Blue, BlueDeep))), contentAlignment=Alignment.Center) { Text(session.username.take(1).uppercase().ifBlank { "?" }, color=Color.White, fontWeight=FontWeight.ExtraBold, fontSize=15.sp) }
                                Text(session.username, Modifier.padding(horizontal=10.dp), fontWeight=FontWeight.Bold, fontSize=13.sp, color=if (dark) Color(0xFFE2E8F0) else Color(0xFF1E293B), maxLines=1, overflow=TextOverflow.Ellipsis)
                            }
                            DropdownMenu(expanded=accountMenu,onDismissRequest={accountMenu=false}) {
                                DropdownMenuItem(text={Text(text("تسجيل الخروج","Sign out"), color=Danger)},leadingIcon={Icon(SvgIcons.Logout,null,tint=Danger)},onClick={accountMenu=false;onLogout()})
                            }
                        }
                        // 1.0.146: جرس التنبيهات مع عدّاد غير المقروء — يفتح قائمة التنبيهات. أيقونة الجدول بجانبه تظل لجدول الدوام.
                        // 1.0.147: الجرس يظهر وقت وجود إشعار جديد فقط، ويختفي بعد قراءته.
                        AnimatedVisibility(visible = alertsUnread > 0, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                            AlertsBellButton(alertsUnread, dark, text("التنبيهات", "Alerts")) { showAlerts = true }
                        }
                        // 1.0.139: شارة نهار/ليل + أيقونة الجدول (تفتح «جدول دوامي») بدل البطاقة الكبيرة.
                        rotationBadge()
                        TopIconButton(if(soundEnabled) SvgIcons.Volume else SvgIcons.VolumeMute, dark, if(soundEnabled) text("إيقاف الصوت","Mute sounds") else text("تشغيل الصوت","Enable sounds")) { onSoundToggle() }
                        GuideInfoButton("home", Modifier.padding(start = 4.dp))
                        TopIconButton(SvgIcons.Settings, dark, text("الإعدادات","Settings")) { onOpen("settings") }
                        if (session.admin) TopIconButton(SvgIcons.Users, dark, text("إدارة الحسابات","Accounts")) { onOpen("accounts") }
                    }
                }
                Column(Modifier.fillMaxWidth(), horizontalAlignment=Alignment.CenterHorizontally) {
                    RiseIn(entered, 70) {
                        Column(Modifier.fillMaxWidth().padding(top=16.dp,bottom=2.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                            Text(text("النظام المتكامل","Integrated system"), fontSize=26.sp, fontWeight=FontWeight.Black, color=ink, textAlign=TextAlign.Center)
                            Box(Modifier.padding(top=6.dp).width(46.dp).height(4.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(Blue, Cyan))))
                            Text(text("اختر القسم للدخول أو التبديل بين الأنظمة","Pick a section to enter or switch systems"), fontSize=12.sp, color=sub, textAlign=TextAlign.Center, modifier=Modifier.widthIn(max=360.dp).padding(top=8.dp))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    RiseIn(entered, 160) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                            SystemTile(Modifier.weight(1f), SvgIcons.Inventory, listOf(Color(0xFF3B82F6), Color(0xFF1E40AF)), text("المخزون","Inventory"), text("مضخة الطين والكميات","Pump stock & levels"), { onOpen("inventory") }) {
                                TileStat(itemCount, text("صنف","items"))
                            }
                            SystemTile(Modifier.weight(1f), SvgIcons.Wrench, listOf(Color(0xFF34D399), Color(0xFF047857)), text("الصيانة","Maintenance"), text("السجلات وأوامر العمل","Logs & work orders"), { onOpen("maintenance") }) {
                                TileStat(maintCount, text("سجل","logs"))
                                TileStat(orderCount, text("أمر","orders"))
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    RiseIn(entered, 280) {
                        HomeAnnouncementDeck(announcements,criticalAlerts,announcementDisplayCount,announcementAutoRotate,announcementRotationSeconds,dashboardImageUrl,dashboardImageCaption,dashboardAnnouncementText,lowRedCount,lowYellowCount,dark,text,onOpenMaintenance={onOpen("maintenance")},onOpenWorkOrder={order->onOpenWorkOrder(order)},onOpenMaintenanceRecord={entry->onOpenMaintenanceRecord(entry)},onLowStock=onLowStock,onOpenAnnouncement={onOpenAnnouncement(it)})
                    }
                    Spacer(Modifier.height(14.dp))
                    RiseIn(entered, 320) { partLifeSection() }
                    RiseIn(entered, 360) { handoverSection() }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
    if (showAlerts) {
        AlertsListDialog(LocalAlertStore.load(alertsCtx), english = appEnglish, text = text, onDismiss = { showAlerts = false },
            onSelect = { item -> LocalAlertStore.markRead(alertsCtx, item.id); showAlerts = false; onOpenAlert(item.toPayload()) },
            onOpened = { LocalAlertStore.markAllRead(alertsCtx) })
    }
}

@Composable internal fun AlertsBellButton(unreadCount: Int, dark: Boolean, description: String = "", onClick: () -> Unit) {
    val badge = localAlertBadgeText(unreadCount)
    Box(Modifier.padding(start = 6.dp).size(38.dp).semantics { contentDescription = description }.pressable(onClick).clip(CircleShape).background(if (dark) Color(0xFF334155).copy(alpha = .9f) else Color(0xFFF1F5F9)), contentAlignment = Alignment.Center) {
        Icon(SvgIcons.Bell, null, tint = Color(0xFF4F46E5), modifier = Modifier.size(18.dp))
        if (badge != null) Box(Modifier.align(Alignment.TopEnd).size(17.dp).clip(CircleShape).background(Color(0xFFDC2626)).border(1.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
            Text(badge, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
    }
}


internal fun announcementIsNew(item:org.json.JSONObject):Boolean{
    if(!item.optBoolean("showNewBadge",false))return false
    val raw=item.optString("updatedAt",item.optString("createdAt","")).trim()
    if(raw.isBlank())return false
    return try{
        val ms=Instant.parse(raw).toEpochMilli()
        (System.currentTimeMillis()-ms) in 0..(48L*60*60*1000)
    }catch(_:Exception){
        try{val d=java.time.LocalDate.parse(raw.take(10)); !d.isBefore(java.time.LocalDate.now().minusDays(1)) && !d.isAfter(java.time.LocalDate.now())}catch(_:Exception){false}
    }
}

@Composable internal fun HomeAnnouncementDeck(announcements:List<AnnouncementCardData>,criticalAlerts:List<AnnouncementCardData>,displayCount:Int,autoRotate:Boolean,rotationIntervalSeconds:Int,imageUrl:String?,imageCaption:String?,announcementText:String?,lowRedCount:Int,lowYellowCount:Int,dark:Boolean,text:(String,String)->String,onOpenMaintenance:()->Unit,onOpenWorkOrder:(WorkOrder)->Unit,onOpenMaintenanceRecord:(MaintenanceEntry)->Unit,onLowStock:()->Unit,onOpenAnnouncement:(AnnouncementCardData)->Unit={}){
    val shape=RoundedCornerShape(22.dp)
    val deckCtx=LocalContext.current
    var webPage by remember{mutableStateOf<Pair<String,String>?>(null)} // 1.0.132: صفحة الموقع داخل التطبيق
    webPage?.let{(u,t)->AnnouncementWebPage(u,t){webPage=null}}
    val openWeb:(String,String)->Unit={u,t->webPage=u to t}
    val fallback=remember(announcements,imageUrl,imageCaption,announcementText){
        if(announcements.isEmpty() && (!imageUrl.isNullOrBlank() || !imageCaption.isNullOrBlank() || !announcementText.isNullOrBlank())) {
            val raw=JSONObject().put("title",imageCaption?.takeIf{it.isNotBlank()}?:"مستجدات الصيانة").put("message",announcementText.orEmpty()).put("imageUrl",imageUrl.orEmpty())
            listOf(AnnouncementCardData(raw,null))
        } else emptyList()
    }
    val hasAuto=announcements.any{it.raw.optString("autoMode")=="lastN"||it.raw.optString("autoMode")=="last24h"}
    val cards=criticalAlerts + (if(hasAuto) announcements else announcements.take(displayCount.coerceIn(1,5))).ifEmpty{fallback}
    if(cards.isEmpty()){
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(if(dark)DarkSurface else Color.White.copy(alpha=.92f)).border(1.dp,if(dark)Color.White.copy(alpha=.09f)else Hairline,RoundedCornerShape(15.dp)).padding(horizontal=12.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Campaign,null,tint=Blue,modifier=Modifier.size(18.dp));Text(text("لا توجد مستجدات جديدة","No new updates"),Modifier.padding(horizontal=8.dp),fontSize=11.sp,color=if(dark)Color.White else Muted)}
        return
    }
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(5.dp)){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(text("المستجدات","Updates"),fontSize=14.sp,fontWeight=FontWeight.Bold,color=if(dark)Color(0xFFEAF1FA)else Color(0xFF19365A),modifier=Modifier.padding(horizontal=3.dp));
            val new24=cards.count{it.raw.optString("autoMode")=="last24h"}
            if(new24>0){Spacer(Modifier.width(8.dp));Box(Modifier.clip(CircleShape).background(Color(0xFFE8F4EC)).padding(horizontal=8.dp,vertical=3.dp)){Text(text("جديد خلال 24 ساعة — $new24 أعمال","New in last 24h — $new24 works"),fontSize=9.sp,fontWeight=FontWeight.Bold,color=Color(0xFF16794C))}}}
        val pager=rememberPagerState(pageCount={cards.size})
        var userHold by remember{androidx.compose.runtime.mutableStateOf(false)}
        LaunchedEffect(pager){ try{ pager.interactionSource.interactions.collect{it-> userHold = it is androidx.compose.foundation.interaction.DragInteraction.Start } }catch(_:Exception){} }
        LaunchedEffect(autoRotate,rotationIntervalSeconds,cards.size){
            if(autoRotate && cards.size>1){
                while(true){
                    delay(rotationIntervalSeconds.coerceIn(5,30)*1000L)
                    if(pager.isScrollInProgress || userHold)continue
                    val nextPage=(pager.currentPage+1)%cards.size
                    pager.animateScrollToPage(nextPage)
                }
            }
        }
        HorizontalPager(state=pager,modifier=Modifier.fillMaxWidth(),key={index->cards[index].raw.optString("id",index.toString())},pageSpacing=8.dp){page->
            val card=cards[page];val item=card.raw;val record=card.linkedRecord;val order=card.linkedOrder
            val tapOpen=item.optBoolean("tapOpenRecord",true)
            // 1.0.132: إعلان برابط موقع — النقر حسب طريقة العرض التي اختارها الأدمن.
            val linkUrl=announcementLinkUrl(item)
            val standaloneLink=order==null&&record==null&&linkUrl.isNotBlank()
            val linkMode=announcementLinkMode(item)
            val openCard={if(tapOpen){if(order!=null)onOpenWorkOrder(order) else if(record!=null)onOpenMaintenanceRecord(record) else if(standaloneLink&&linkMode=="external")openLinkExternally(deckCtx,linkUrl) else if(standaloneLink&&linkMode=="direct"){if(announcementOpensInApp(item))openWeb(linkUrl,item.optString("title").trim().ifBlank{item.optString("linkTitle")}) else openLinkExternally(deckCtx,linkUrl)} else onOpenAnnouncement(card)}}
            val photo=item.optString("imageUrl").takeIf{it.isNotBlank()}?:record?.let{maintenanceImageUrls(it.raw).firstOrNull()}?:order?.let{maintenanceImageUrls(it.raw).firstOrNull()}?:item.optString("linkImage").takeIf{it.isNotBlank()&&standaloneLink}
            val work=record?.let{maintenanceTypeLabel(it.raw.optString("workType").ifBlank{it.title},text)}?:order?.description?.takeIf{it.isNotBlank()}
            val title=item.optString("title").trim().takeIf{it.isNotBlank()}?:work?:text("مستجدات جديدة","Latest update")
            val stdBody=item.optString("message").trim()
            val shortPref=item.optString("shortText").trim()
            val body=shortPref.ifBlank{stdBody.lineSequence().firstOrNull{it.isNotBlank()}?.trim().orEmpty()}
            val subtype=item.optString("subtype","awareness")
            val subtypeLabel=when(subtype){"religious"->text("تذكير ديني","Islamic reminder");"operation"->text("تعليمات تشغيل","Operation");"alert"->text("تنبيه سريع","Quick alert");else->text("خبر أو توعية","News & awareness")}
            val dateValue=record?.raw?.optString("timestamp",record.date)?:order?.raw?.optString("created_at")?:item.optString("createdAt",item.optString("updatedAt",""))
            // 1.0.137: خيار «إظهار التاريخ والمصدر» يشمل بطاقة الرئيسية أيضًا، لا التفاصيل فقط.
            val date=if(!item.optBoolean("showDateSource",true)) null else dateValue.takeIf{it.isNotBlank()}?.let{formatAnnouncementTimestamp(it,false)}
            val status=record?.let{maintenanceStatusLabel(it.status,text)}?:order?.let{maintenanceOrderStatusLabel(it.status,text)}
            Box(Modifier.fillMaxWidth().height(206.dp).shadow(7.dp,shape,ambientColor=BlueDeep.copy(alpha=.14f),spotColor=BlueDeep.copy(alpha=.18f)).clip(shape).border(1.dp,Color.White.copy(alpha=.4f),shape).clickable{openCard()}){
                if(photo!=null)RemoteThumb(photo,Modifier.fillMaxSize(),ContentScale.Crop,maxPx=1000,placeholder=Color(0xFF17365D)) else Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF2878B8),Color(0xFF0D376D)))))
                Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0x00051B38),Color(0x40051B38),Color(0xE6082C59)))))
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent,Color(0x15051B38),Color(0x99051B38)))))
                Row(Modifier.align(Alignment.TopEnd).padding(11.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    if(announcementIsNew(item))Box(Modifier.clip(CircleShape).background(Color(0xFFFF8A3D)).padding(horizontal=8.dp,vertical=4.dp)){Text(text("جديد","NEW"),fontSize=9.sp,fontWeight=FontWeight.ExtraBold,color=Color.White)}
                    Row(Modifier.clip(CircleShape).background(Color(0xD91662B8)).padding(horizontal=10.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                        if(order!=null || record!=null) Icon(Icons.Default.PriorityHigh,null,tint=Color.White,modifier=Modifier.size(13.dp))
                        Text(if(order!=null||record!=null)text("تنبيه صيانة مهم","High-priority maintenance")else subtypeLabel,fontSize=10.sp,fontWeight=FontWeight.Bold,color=Color.White)
                    }
                    if(standaloneLink)Row(Modifier.clip(CircleShape).background(Color(0xD9137A52)).padding(horizontal=9.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                        Icon(Icons.Default.Public,null,tint=Color.White,modifier=Modifier.size(12.dp))
                        Text(linkHostOf(linkUrl).ifBlank{text("موقع","Website")},fontSize=10.sp,fontWeight=FontWeight.Bold,color=Color.White,maxLines=1)
                    }
                }
                Column(Modifier.align(Alignment.BottomEnd).fillMaxWidth().padding(horizontal=14.dp,vertical=11.dp),horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.spacedBy(4.dp)){
                    Text(title,fontSize=18.sp,fontWeight=FontWeight.ExtraBold,color=Color.White,maxLines=1,overflow=TextOverflow.Ellipsis,textAlign=TextAlign.End)
                    if(body.isNotBlank())Text(body,fontSize=11.sp,color=Color.White.copy(alpha=.95f),maxLines=1,overflow=TextOverflow.Ellipsis,textAlign=TextAlign.End)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
                        if(status!=null){Box(Modifier.size(7.dp).clip(CircleShape).background(if(maintenanceStatusGroup(record?.status?:order?.status.orEmpty())=="completed")Color(0xFF39D98A)else Color(0xFFFFC65C)));Text(status,fontSize=10.sp,color=Color.White,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(start=4.dp))}
                        if(date!=null){if(status!=null)Text("  |  ",fontSize=10.sp,color=Color.White.copy(alpha=.72f));Text(date,fontSize=10.sp,color=Color.White,fontWeight=FontWeight.Medium)}
                        if(record!=null&&record.person.isNotBlank())Text("  |  ${record.person}",fontSize=10.sp,color=Color.White.copy(alpha=.92f),maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                    Box(Modifier.fillMaxWidth().padding(top=2.dp).height(1.dp).background(Color.White.copy(alpha=.36f)))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(Modifier.fillMaxWidth().padding(top=1.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
                            if(lowRedCount>0 || lowYellowCount>0) Surface(onClick=onLowStock,shape=CircleShape,color=Color(0xCC061F40),border=BorderStroke(1.dp,Color.White.copy(alpha=.28f))) {
                                Row(Modifier.padding(horizontal=8.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                                    if(lowRedCount>0){Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFFF5A5F)));Text("$lowRedCount",fontSize=10.sp,fontWeight=FontWeight.ExtraBold,color=Color.White)}
                                    if(lowYellowCount>0){Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFFFC24A)));Text("$lowYellowCount",fontSize=10.sp,fontWeight=FontWeight.ExtraBold,color=Color.White)}
                                    Text(text("منخفض المخزون","Low stock"),fontSize=9.sp,fontWeight=FontWeight.Bold,color=Color.White)
                                }
                            } else Spacer(Modifier.width(8.dp))
                            if(tapOpen){Row(Modifier.clickable(onClick=openCard).padding(horizontal=3.dp,vertical=2.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.ArrowBack,null,tint=Color.White,modifier=Modifier.size(16.dp));Text(if(order!=null)text("فتح أمر العمل","Open work order") else if(standaloneLink)(when(linkMode){"external"->text("فتح في المتصفح","Open in browser");"direct"->text("فتح الموقع","Open website");else->text("معاينة الموقع","Preview website")}) else text("عرض التفاصيل","View details"),fontSize=11.sp,fontWeight=FontWeight.Bold,color=Color.White,modifier=Modifier.padding(start=5.dp))}}
                            else{Text(text("للعرض فقط","View only"),fontSize=11.sp,fontWeight=FontWeight.Bold,color=Color.White.copy(alpha=.85f))}
                        }
                    }
                }
            }
        }
        if(cards.size>1) Row(Modifier.align(Alignment.CenterHorizontally).padding(top=1.dp),horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.CenterVertically){cards.indices.forEach{index->Box(Modifier.size(if(index==pager.currentPage)16.dp else 6.dp,6.dp).clip(CircleShape).background(if(index==pager.currentPage)Blue else (if(dark)Color.White else Blue).copy(alpha=.32f)))} }
    }
}

@Composable internal fun TopIconButton(icon:androidx.compose.ui.graphics.vector.ImageVector,dark:Boolean,description:String="",onClick:()->Unit) {
    Box(Modifier.padding(start=6.dp).size(38.dp).semantics { contentDescription = description }.pressable(onClick).clip(CircleShape).background(if (dark) Color(0xFF334155).copy(alpha=.9f) else Color(0xFFF1F5F9)), contentAlignment=Alignment.Center) {
        Icon(icon, null, tint=if (dark) Color(0xFFCBD5E1) else Color(0xFF475569), modifier=Modifier.size(18.dp))
    }
}


/** Compact gradient tile for the home screen: two per row, ~132dp tall. */
@Composable internal fun SystemTile(modifier:Modifier, icon:androidx.compose.ui.graphics.vector.ImageVector, gradient:List<Color>, title:String, desc:String, onClick:()->Unit, stats:@Composable RowScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(modifier.heightIn(min=132.dp).pressable(onClick).shadow(8.dp, shape, ambientColor=gradient.last().copy(alpha=.25f), spotColor=gradient.last().copy(alpha=.35f)).clip(shape).background(Brush.linearGradient(gradient)).border(1.dp, Color.White.copy(alpha=.28f), shape)) {
        Box(Modifier.align(Alignment.BottomEnd).offset(x=28.dp,y=28.dp).size(96.dp).background(Color.White.copy(alpha=.10f), CircleShape))
        Box(Modifier.align(Alignment.TopStart).offset(x=(-22).dp,y=(-22).dp).size(64.dp).background(Color.White.copy(alpha=.08f), CircleShape))
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement=Arrangement.spacedBy(3.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Color.White.copy(alpha=.22f)).border(1.dp, Color.White.copy(alpha=.35f), RoundedCornerShape(13.dp)), contentAlignment=Alignment.Center) { Icon(icon, null, tint=Color.White, modifier=Modifier.size(22.dp)) }
                Spacer(Modifier.weight(1f))
                Icon(if (rtl) Icons.Default.ChevronLeft else Icons.Default.ChevronRight, null, tint=Color.White.copy(alpha=.85f), modifier=Modifier.size(22.dp))
            }
            Text(title, fontSize=17.sp, fontWeight=FontWeight.ExtraBold, color=Color.White, maxLines=1, modifier=Modifier.padding(top=6.dp))
            Text(desc, fontSize=11.sp, color=Color.White.copy(alpha=.88f), lineHeight=14.sp, maxLines=2, overflow=TextOverflow.Ellipsis)
            Row(Modifier.fillMaxWidth().padding(top=5.dp), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically, content=stats)
        }
    }
}

@Composable internal fun TileStat(count:Int, label:String) {
    val shown by animateIntAsState(count, if (LocalReduceMotion.current) snap() else tween(650, easing=RefEase), label="tile_count")
    Text("$shown $label", fontSize=10.sp, fontWeight=FontWeight.Bold, color=Color.White, maxLines=1, modifier=Modifier.clip(CircleShape).background(Color.White.copy(alpha=.22f)).padding(horizontal=8.dp,vertical=3.dp))
}



@Composable internal fun LocalCacheTimestamp(value:Long,text:(String,String)->String) {
    if (value > 0L) {
        val formatted = java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT).format(java.util.Date(value))
        Text(text("آخر حفظ محلي: $formatted","Local copy saved: $formatted"),Modifier.fillMaxWidth().padding(start=12.dp,end=12.dp,top=2.dp,bottom=3.dp),fontSize=9.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis)
    }
}

@Composable internal fun SectionHeader(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,subtitle:String,accent:Color) {
    val shape=RoundedCornerShape(19.dp)
    Box(Modifier.fillMaxWidth().shadow(7.dp,shape,ambientColor=accent.copy(alpha=.18f),spotColor=accent.copy(alpha=.28f)).clip(shape)
        .background(Brush.linearGradient(listOf(accent.copy(alpha=.88f),accent,accent.copy(red=(accent.red*.72f).coerceAtLeast(0f),green=(accent.green*.78f).coerceAtLeast(0f),blue=(accent.blue*.88f).coerceAtLeast(0f)))))
        .border(1.dp,Color.White.copy(alpha=.34f),shape)) {
        Box(Modifier.fillMaxWidth().height(3.dp).background(Brush.horizontalGradient(listOf(Color.White.copy(alpha=.62f),Color.Transparent))))
        Row(Modifier.fillMaxWidth().heightIn(min=57.dp).padding(horizontal=11.dp,vertical=7.dp),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).shadow(3.dp,RoundedCornerShape(13.dp)).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Color.White.copy(alpha=.30f),Color.White.copy(alpha=.12f)))),contentAlignment=Alignment.Center){Icon(icon,null,tint=Color.White,modifier=Modifier.size(22.dp))}
            Column(Modifier.weight(1f).padding(horizontal=10.dp)) {
                Text(title,fontSize=15.sp,fontWeight=FontWeight.ExtraBold,color=Color.White,maxLines=1,overflow=TextOverflow.Ellipsis)
                Text(subtitle,fontSize=11.sp,color=Color.White.copy(alpha=.86f),maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            Box(Modifier.width(4.dp).height(30.dp).clip(CircleShape).background(Color.White.copy(alpha=.68f)))
        }
    }
}



internal fun announcementSaveToDownloads(ctx:Context,bytes:ByteArray,fileName:String,mime:String):String?{
    return try{
        if(Build.VERSION.SDK_INT>=29){
            val values=ContentValues().apply{put(MediaStore.Downloads.DISPLAY_NAME,fileName);put(MediaStore.Downloads.MIME_TYPE,mime);put(MediaStore.Downloads.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS)}
            val resolver=ctx.contentResolver
            val uri=resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values) ?: return null
            resolver.openOutputStream(uri)?.use{it.write(bytes)} ?: return null
            uri.toString()
        }else{
            val dir=File(ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: ctx.filesDir,"announcements");dir.mkdirs()
            val out=File(dir,fileName);out.writeBytes(bytes);out.absolutePath
        }
    }catch(_:Exception){null}
}

internal fun announcementPdfBytes(title:String,meta:String,body:String,hero:Bitmap?):ByteArray{
    val doc=PdfDocument()
    val pageW=595;val pageH=842;val margin=48
    val titlePaint=android.graphics.Paint().apply{color=0xFF163A63.toInt();textSize=20f;typeface=android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT,android.graphics.Typeface.BOLD);isAntiAlias=true}
    val metaPaint=android.graphics.Paint().apply{color=0xFF48647F.toInt();textSize=11f;isAntiAlias=true}
    val bodyPaint=android.graphics.Paint().apply{color=0xFF24384F.toInt();textSize=13f;isAntiAlias=true}
    fun wrap(text:String,maxW:Float,paint:android.graphics.Paint):List<String>{
        val lines=mutableListOf<String>()
        for(par in text.split("\n")){
            if(par.isBlank()){lines.add("");continue}
            var cur=""
            for(word in par.split(" ")){
                val test=if(cur.isEmpty())word else cur+" "+word
                if(paint.measureText(test)<=maxW||cur.isEmpty())cur=test else{lines.add(cur);cur=word}
            }
            if(cur.isNotEmpty())lines.add(cur)
        }
        return lines
    }
    val allLines=mutableListOf<String>()
    allLines.addAll(wrap(body, (pageW-2*margin).toFloat(), bodyPaint))
    var pageNum=0
    var y=margin+20
    var info=PdfDocument.PageInfo.Builder(pageW,pageH,pageNum+1).create()
    var page=doc.startPage(info)
    var canvas=page.canvas
    canvas.drawText(title,(pageW-margin).toFloat(),y.toFloat(),titlePaint)
    y+=22
    if(meta.isNotBlank()){canvas.drawText(meta,(pageW-margin).toFloat(),y.toFloat(),metaPaint);y+=18}
    y+=8
    if(hero!=null){
        val imgH=220
        canvas.drawBitmap(hero,null,android.graphics.Rect(margin,y,pageW-margin,y+imgH),null)
        y+=imgH+12
    }
    var i=0
    while(i<allLines.size){
        if(y>pageH-margin-20){doc.finishPage(page);pageNum++;y=margin+20;info=PdfDocument.PageInfo.Builder(pageW,pageH,pageNum+1).create();page=doc.startPage(info);canvas=page.canvas}
        val line=allLines[i]
        if(line.isNotBlank())canvas.drawText(line,(pageW-margin).toFloat(),y.toFloat(),bodyPaint)
        y+=18
        i++
        if(i>=allLines.size)break
    }
    doc.finishPage(page)
    val stream=java.io.ByteArrayOutputStream()
    doc.writeTo(stream)
    doc.close()
    return stream.toByteArray()
}

internal fun announcementSummaryImage(title:String,badge:String,body:String,hero:Bitmap?):Bitmap{
    val w=1080;val h=1350
    val bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
    val canvas=android.graphics.Canvas(bmp)
    canvas.drawColor(android.graphics.Color.WHITE)
    val titlePaint=android.graphics.Paint().apply{color=0xFF163A63.toInt();textSize=44f;typeface=android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT,android.graphics.Typeface.BOLD);isAntiAlias=true;textAlign=android.graphics.Paint.Align.RIGHT}
    val metaPaint=android.graphics.Paint().apply{color=0xFF16794C.toInt();textSize=28f;isAntiAlias=true;textAlign=android.graphics.Paint.Align.RIGHT}
    val bodyPaint=android.graphics.Paint().apply{color=0xFF24384F.toInt();textSize=30f;isAntiAlias=true;textAlign=android.graphics.Paint.Align.RIGHT}
    var y=110
    canvas.drawText(badge,(w-60).toFloat(),y.toFloat(),metaPaint);y+=56
    val titleLines=mutableListOf<String>()
    var cur=""
    for(word in title.split(" ")){val test=if(cur.isEmpty())word else cur+" "+word;if(titlePaint.measureText(test)<=(w-120)||cur.isEmpty())cur=test else{titleLines.add(cur);cur=word}}
    if(cur.isNotEmpty())titleLines.add(cur)
    for(line in titleLines.take(3)){canvas.drawText(line,(w-60).toFloat(),y.toFloat(),titlePaint);y+=52}
    y+=12
    if(hero!=null){
        val imgH=520
        val rect=android.graphics.Rect(60,y,w-60,y+imgH)
        canvas.drawBitmap(hero,null,rect,null)
        y+=imgH+36
    }
    var shown=0
    for(par in body.split("\n")){
        var line=""
        for(word in par.split(" ")){
            val test=if(line.isEmpty())word else line+" "+word
            if(bodyPaint.measureText(test)<=(w-120)||line.isEmpty())line=test else{
                canvas.drawText(line,(w-60).toFloat(),y.toFloat(),bodyPaint);y+=42;shown++;line=word
                if(shown>=10||y>h-80)break
            }
            if(shown>=10||y>h-80)break
        }
        if(line.isNotBlank()&&shown<10&&y<=h-80){canvas.drawText(line,(w-60).toFloat(),y.toFloat(),bodyPaint);y+=42;shown++}
        if(shown>=10||y>h-80)break
    }
    return bmp
}

@Composable internal fun AnnouncementDetailDialog(card:AnnouncementCardData,text:(String,String)->String,onDismiss:()->Unit){
    val item=card.raw
    val ctx=LocalContext.current
    val scope=rememberCoroutineScope()
    val title=item.optString("title").trim().ifBlank{text("خبر وتوعية","News & awareness")}
    val body=item.optString("message").trim()
    val subtype=item.optString("subtype","awareness")
    val subtypeLabel=when(subtype){"religious"->text("تذكير ديني","Islamic reminder");"operation"->text("تعليمات تشغيل","Operation");"alert"->text("تنبيه سريع","Quick alert");else->text("خبر أو توعية","News & awareness")}
    val showMeta=item.optBoolean("showDateSource",true)
    val photo=item.optString("imageUrl").takeIf{it.isNotBlank()}?:card.linkedRecord?.let{maintenanceImageUrls(it.raw).firstOrNull()}?:card.linkedOrder?.let{maintenanceImageUrls(it.raw).firstOrNull()}
    val dateValue=item.optString("createdAt",item.optString("updatedAt",""))
    val date=dateValue.takeIf{it.isNotBlank()}?.let{formatAnnouncementTimestamp(it,false)}
    val websiteLink=item.optString("link","").ifBlank{item.optString("websiteUrl","")}.trim()
    var busy by remember{mutableStateOf(false)}
    var showWebPage by remember{mutableStateOf(false)} // 1.0.132: المعاينة تتوسع إلى صفحة كاملة داخل التطبيق
    if(showWebPage&&websiteLink.isNotBlank()) AnnouncementWebPage(websiteLink,title){showWebPage=false}
    fun openWebsite(){
        if(websiteLink.isBlank())return
        try{
            val uri=android.net.Uri.parse(websiteLink)
            val intent=Intent(Intent.ACTION_VIEW,uri)
            ctx.startActivity(Intent.createChooser(intent,text("فتح الموقع","Open website")))
        }catch(_:Exception){Toast.makeText(ctx,text("تعذر فتح الموقع","Could not open the website"),Toast.LENGTH_SHORT).show()}
    }
    fun shareWhatsApp(){
        val shareText=(title+"\n\n"+body+(if(websiteLink.isNotBlank()){"\n\n"+websiteLink} else {""})).trim()
        val bmp=photo?.let{ImageCache.peek(it,1000)}
        if(bmp!=null){
            try{
                val dir=File(ctx.cacheDir,"share_images").apply{mkdirs()}
                val file=File(dir,"announcement.jpg")
                FileOutputStream(file).use{out->bmp.compress(Bitmap.CompressFormat.JPEG,90,out)}
                val uri=FileProvider.getUriForFile(ctx,ctx.packageName+".fileprovider",file)
                val intent=Intent(Intent.ACTION_SEND).apply{type="image/jpeg";putExtra(Intent.EXTRA_STREAM,uri);putExtra(Intent.EXTRA_TEXT,shareText);putExtra(Intent.EXTRA_SUBJECT,title);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)}
                ctx.startActivity(Intent.createChooser(intent,text("مشاركة عبر واتساب","Share via WhatsApp")))
                return
            }catch(_:Exception){}
        }
        val fallback=if(!photo.isNullOrBlank()) shareText+"\n"+photo else shareText
        val intent=Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,fallback);putExtra(Intent.EXTRA_SUBJECT,title)}
        ctx.startActivity(Intent.createChooser(intent,text("مشاركة عبر واتساب","Share via WhatsApp")))
    }
    fun copyFullText(){
        try{
            val full=(title+"\n\n"+body+(if(websiteLink.isNotBlank()){"\n\n"+websiteLink} else {""})).trim()
            val clip=ClipData.newPlainText(title,full)
            (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip)
            Toast.makeText(ctx,text("تم نسخ النص الكامل","Full text copied"),Toast.LENGTH_SHORT).show()
        }catch(_:Exception){Toast.makeText(ctx,text("تعذر النسخ","Copy failed"),Toast.LENGTH_SHORT).show()}
    }
    fun downloadPdf(){
        if(busy)return
        busy=true
        scope.launch(Dispatchers.IO){
            try{
                val hero=photo?.let{ImageCache.peek(it,1000)}
                val meta=(if(showMeta)listOfNotNull(date,text("المصدر: إدارة","Source: Admin")).joinToString(" · ") else subtypeLabel)
                val fullBody=(body+(if(websiteLink.isNotBlank()){"\n\n"+websiteLink} else {""})).trim()
                val bytes=announcementPdfBytes(title,meta,fullBody,hero)
                val saved=announcementSaveToDownloads(ctx,bytes,"announcement.pdf","application/pdf")
                withContext(Dispatchers.Main){busy=false;Toast.makeText(ctx,if(saved!=null)text("تم حفظ PDF في التنزيلات","PDF saved to Downloads") else text("تعذر حفظ PDF","Could not save PDF"),Toast.LENGTH_SHORT).show()}
            }catch(_:Exception){withContext(Dispatchers.Main){busy=false;Toast.makeText(ctx,text("تعذر إنشاء PDF","Could not create PDF"),Toast.LENGTH_SHORT).show()}}
        }
    }
    fun downloadImage(){
        if(busy)return
        busy=true
        scope.launch(Dispatchers.IO){
            try{
                val hero=photo?.let{ImageCache.peek(it,1000)}
                val fullBody=(body+(if(websiteLink.isNotBlank()){"\n\n"+websiteLink} else {""})).trim()
                val bmp=announcementSummaryImage(title,subtypeLabel,fullBody,hero)
                val stream=java.io.ByteArrayOutputStream()
                bmp.compress(Bitmap.CompressFormat.JPEG,92,stream)
                val saved=announcementSaveToDownloads(ctx,stream.toByteArray(),"announcement.jpg","image/jpeg")
                withContext(Dispatchers.Main){busy=false;Toast.makeText(ctx,if(saved!=null)text("تم حفظ الصورة في التنزيلات","Image saved to Downloads") else text("تعذر حفظ الصورة","Could not save image"),Toast.LENGTH_SHORT).show()}
            }catch(_:Exception){withContext(Dispatchers.Main){busy=false;Toast.makeText(ctx,text("تعذر إنشاء الصورة","Could not create image"),Toast.LENGTH_SHORT).show()}}
        }
    }
    val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)}
    Dialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false)){DialogNoticeHost();
        PatternColumn(Modifier.fillMaxSize()){
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart=24.dp,bottomEnd=24.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF123E7A),Color(0xFF1769AA),Color(0xFF1A8DA8)))).padding(horizontal=14.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically){
                IconButton(onClick=onDismiss){Icon(Icons.Default.Close,null,tint=Color.White)}
                Column(Modifier.weight(1f)){Text(subtypeLabel,fontWeight=FontWeight.ExtraBold,fontSize=18.sp,color=Color.White);Text(title,fontSize=11.sp,color=Color.White.copy(alpha=.86f),maxLines=1,overflow=TextOverflow.Ellipsis)}
                if(announcementIsNew(item))Box(Modifier.clip(CircleShape).background(Color(0xFFFF8A3D)).padding(horizontal=10.dp,vertical=5.dp)){Text(text("جديد","NEW"),fontSize=10.sp,fontWeight=FontWeight.Bold,color=Color.White)}
            }
            Column(Modifier.weight(1f).fillMaxWidth().focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, scope).verticalScroll(dlgScrollState).padding(horizontal=14.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha=.97f)).border(1.dp,Color(0xFF94A3B8).copy(alpha=.22f),RoundedCornerShape(20.dp)).padding(horizontal=16.dp,vertical=14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                    Text(title,fontSize=20.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFF163A63))
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically){
                        Box(Modifier.clip(CircleShape).background(Color(0xFFE6F2FB)).padding(horizontal=9.dp,vertical=4.dp)){Text(subtypeLabel,fontSize=10.sp,fontWeight=FontWeight.Bold,color=Color(0xFF15558B))}
                        if(showMeta&&date!=null)Text(date,fontSize=11.sp,color=Color(0xFF48647F))
                        if(showMeta)Text(text("المصدر: إدارة","Source: Admin"),fontSize=11.sp,color=Color(0xFF48647F))
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF94A3B8).copy(alpha=.35f)))
                    if(photo!=null){
                        Box(Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF17365D))){
                            RemoteThumb(photo,Modifier.fillMaxSize(),ContentScale.Crop,maxPx=1000,placeholder=Color(0xFF17365D))
                        }
                    }else{
                        Box(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Color(0xFFE6F2FB),Color(0xFFD8E9F8)))),contentAlignment=Alignment.Center){
                            Icon(Icons.Default.Campaign,null,tint=Color(0xFF24629A),modifier=Modifier.size(40.dp))
                        }
                    }
                    if(body.isNotBlank())Text(body,fontSize=14.sp,lineHeight=22.sp,color=Color(0xFF24384F))
                    if(body.isBlank())Text(text("لا توجد تفاصيل إضافية.","No additional details."),fontSize=13.sp,color=Color(0xFF48647F))
                    if(websiteLink.isNotBlank()){
                        val expandWeb:()->Unit={showWebPage=true}
                        AnnouncementLinkPreview(item){if(announcementOpensInApp(item))expandWeb() else openLinkExternally(ctx,websiteLink)}
                    }
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
                    OutlinedButton(onClick={shareWhatsApp()},modifier=Modifier.height(48.dp),shape=RoundedCornerShape(12.dp)){Icon(Icons.Default.Share,null,modifier=Modifier.size(16.dp));Spacer(Modifier.width(5.dp));Text(text("واتساب","WhatsApp"),fontSize=12.sp)}
                    OutlinedButton(onClick={downloadPdf()},enabled=!busy,modifier=Modifier.height(48.dp),shape=RoundedCornerShape(12.dp)){Icon(Icons.Default.Download,null,modifier=Modifier.size(16.dp));Spacer(Modifier.width(5.dp));Text(text("PDF","PDF"),fontSize=12.sp)}
                    OutlinedButton(onClick={downloadImage()},enabled=!busy,modifier=Modifier.height(48.dp),shape=RoundedCornerShape(12.dp)){Icon(Icons.Default.PhotoCamera,null,modifier=Modifier.size(16.dp));Spacer(Modifier.width(5.dp));Text(text("صورة","Image"),fontSize=12.sp)}
                    OutlinedButton(onClick={copyFullText()},modifier=Modifier.height(48.dp),shape=RoundedCornerShape(12.dp)){Icon(Icons.Default.ContentCopy,null,modifier=Modifier.size(16.dp));Spacer(Modifier.width(5.dp));Text(text("نسخ النص","Copy"),fontSize=12.sp)}
                }
                if(busy)Text(text("جارٍ التجهيز…","Preparing…"),fontSize=11.sp,color=Color(0xFF48647F))
            }
        }
    }
}
