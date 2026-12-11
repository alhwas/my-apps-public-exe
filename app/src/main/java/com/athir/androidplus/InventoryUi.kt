package com.athir.androidplus
import androidx.compose.foundation.focusable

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
import androidx.compose.foundation.gestures.scrollBy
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

// المخزون: القائمة، الصنف، الحركات، التحليلات، «المزيد».
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

@Composable internal fun SafeListRefreshDialog(
    prompt: SafeListRefreshPrompt,
    english: Boolean,
    text: (String, String) -> String,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    val loading = prompt.status == "loading"
    val section = if (prompt.section == "maintenance") text("الصيانة", "maintenance") else text("المخزون", "inventory")
    val title = when (prompt.status) {
        "loading" -> text("جارٍ تحديث $section", "Updating $section")
        "success_continue" -> text("تم التحديث", "Updated")
        "success_reopen" -> text("تم تحديث القائمة", "List updated")
        "failure" -> text("تعذّر التحديث", "Refresh failed")
        else -> text("تحديث مطلوب", "Refresh needed")
    }
    val body = if (prompt.status == "prompt") {
        if (prompt.section == "maintenance") text("حدّث قائمة الصيانة أولًا حتى أتحقق من نسخة السجل، ثم تابع الحفظ. لم يُحفظ تعديلك بعد.", "Refresh the maintenance list so I can verify this record, then continue saving. Your edit has not been saved yet.")
        else text("حدّث قائمة المخزون أولًا حتى أتحقق من نسخة الصنف، ثم تابع الحفظ. لم يُحفظ تعديلك بعد.", "Refresh inventory so I can verify this item, then continue saving. Your edit has not been saved yet.")
    } else prompt.detail
    Dialog(
        onDismissRequest = { if (!loading) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = !loading, dismissOnClickOutside = !loading)
    ) {DialogNoticeHost();
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max=360.dp),
            shape = RoundedCornerShape(24.dp),
            color = dialogSurface(),
            tonalElevation = 8.dp,
            shadowElevation = 18.dp
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    Surface(shape=CircleShape, color=Teal.copy(alpha=.12f), modifier=Modifier.size(42.dp)) {
                        Box(contentAlignment=Alignment.Center) { Icon(Icons.Default.Refresh, null, tint=Teal, modifier=Modifier.size(23.dp)) }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(title, fontWeight=FontWeight.Bold, fontSize=17.sp, color=MaterialTheme.colorScheme.onSurface)
                        Text(section, fontSize=11.sp, color=MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(body, fontSize=13.sp, lineHeight=19.sp, color=MaterialTheme.colorScheme.onSurfaceVariant)
                when (prompt.status) {
                    "prompt" -> Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick=onDismiss, modifier=Modifier.weight(1f)) { Text(text("لاحقًا", "Later")) }
                        Button(onClick=onRefresh, modifier=Modifier.weight(1.35f), shape=RoundedCornerShape(13.dp), colors=ButtonDefaults.buttonColors(containerColor=Teal)) {
                            Icon(Icons.Default.Refresh, null, modifier=Modifier.size(17.dp)); Spacer(Modifier.width(6.dp)); Text(text("تحديث القائمة", "Refresh list"))
                        }
                    }
                    "loading" -> Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.Center, verticalAlignment=Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), color=Teal, strokeWidth=2.dp); Spacer(Modifier.width(9.dp)); Text(text("انتظر قليلًا…", "Please wait…"), fontSize=12.sp, color=MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    "failure" -> Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick=onDismiss, modifier=Modifier.weight(1f)) { Text(text("إغلاق", "Close")) }
                        Button(onClick=onRefresh, modifier=Modifier.weight(1.2f), shape=RoundedCornerShape(13.dp), colors=ButtonDefaults.buttonColors(containerColor=Teal)) { Text(text("إعادة المحاولة", "Try again")) }
                    }
                    else -> Button(onClick=onDismiss, modifier=Modifier.fillMaxWidth(), shape=RoundedCornerShape(13.dp), colors=ButtonDefaults.buttonColors(containerColor=Teal)) {
                        Text(if (prompt.status == "success_continue") text("متابعة التعديل", "Continue editing") else text("فهمت", "Got it"))
                    }
                }
            }
        }
    }
}

@Composable internal fun InventoryScreen(items:List<Item>,sortPins:Map<Long,Int>,editingItemId:Long?,quantityText:String,saveBusy:Boolean,keypadOpen:Boolean,quantityHasInput:Boolean,listState:LazyListState,logs:List<MaintenanceEntry>,localSaveMillis:Long,lowStockOnly:Boolean,search:String,onSearch:(String)->Unit,onClearLowStock:()->Unit,text:(String,String)->String,onImage:(Item)->Unit,onAdd:()->Unit,onEdit:(Item)->Unit,onMove:(Item,Int)->Unit,onSaveQuantity:()->Unit,onCancelQuantity:()->Unit,onStartQuantityEdit:(Item)->Unit,onOpenQuantityKeypad:()->Unit,onCloseQuantityKeypad:()->Unit,onKeypadDigit:(Int)->Unit,onKeypadBackspace:()->Unit,onKeypadClear:()->Unit,onDelete:(Item)->Unit,onMovements:()->Unit,onScan:()->Unit,onInsights:()->Unit,onMore:()->Unit,exactBarcode:Boolean=false) {
    var toolsMenu by remember { mutableStateOf(false) }
    var searchOpen by rememberSaveable { mutableStateOf(search.isNotBlank()) }
    val searchFocusRequester=remember { FocusRequester() }
    val windowsListFocusRequester=remember { FocusRequester() }
    val windowsScrollScope=rememberCoroutineScope()
    LaunchedEffect(searchOpen, editingItemId) { if(searchOpen && editingItemId == null) safeRequestScrollFocus(searchFocusRequester) }
    LaunchedEffect(Unit) { safeRequestScrollFocus(windowsListFocusRequester) }
    LaunchedEffect(search) { if(search.isNotBlank()) searchOpen=true }
    // System Back first closes the active search/filter and returns to the Inventory root.
    // A second Back is then handled by the activity and leaves the module for integrated Home.
    BackHandler(enabled = editingItemId != null || search.isNotBlank() || lowStockOnly || searchOpen) {
        if (editingItemId != null) {
            if (!saveBusy) onCancelQuantity()
        } else {
            onSearch("")
            onClearLowStock()
            searchOpen = false
            listState.requestScrollToItem(0)
        }
    }
    val filtered = remember(items,search,sortPins,lowStockOnly,exactBarcode) { items.filter { (!lowStockOnly || it.qty <= 3) && (search.isBlank() || (if(exactBarcode) it.barcode.trim().equals(search.trim(),true) else (it.ar.contains(search,true) || it.en.contains(search,true) || it.barcode.contains(search,true)))) } }
    val red = remember(filtered,sortPins) { filtered.filter { (sortPins[it.id] ?: it.qty) <= 1 }.sortedWith(compareBy<Item> { sortPins[it.id] ?: it.qty }.thenBy { it.ar.lowercase() }) }
    val yellow = remember(filtered,sortPins) { filtered.filter { (sortPins[it.id] ?: it.qty) in 2..3 }.sortedWith(compareBy<Item> { sortPins[it.id] ?: it.qty }.thenBy { it.ar.lowercase() }) }
    val green = remember(filtered,sortPins) { filtered.filter { (sortPins[it.id] ?: it.qty) >= 4 }.sortedWith(compareByDescending<Item> { sortPins[it.id] ?: it.qty }.thenBy { it.ar.lowercase() }) }
    Column(Modifier.fillMaxSize(), horizontalAlignment=Alignment.CenterHorizontally) {
        Row(Modifier.windowsContentMaxWidth().padding(horizontal=10.dp,vertical=3.dp),verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.weight(1f)){Column { SectionHeader(SvgIcons.Inventory,text("مخزون مضخة الطين","Slurry pump inventory"),text("الأصناف والكميات المسجلة","Items and recorded quantities"),Blue); CacheStampWithGuide(localSaveMillis,"inventory",text) }}
            Box {
                IconButton(onClick={toolsMenu=true},modifier=Modifier.size(40.dp)){Icon(Icons.Default.MoreVert,contentDescription=text("أدوات المخزون","Inventory tools"),tint=Blue)}
                DropdownMenu(expanded=toolsMenu,onDismissRequest={toolsMenu=false}) {
                    DropdownMenuItem(text={Text(text("تحليل الاستخدام","Usage insights"))},leadingIcon={Icon(SvgIcons.Chart,null)},onClick={toolsMenu=false;onInsights()})
                    DropdownMenuItem(text={Text(text("سجل الحركات","Movement log"))},leadingIcon={Icon(SvgIcons.History,null)},onClick={toolsMenu=false;onMovements()})
                    if(Access.rules.permExport) DropdownMenuItem(text={Text(text("خيارات المخزون","Inventory options"))},leadingIcon={Icon(SvgIcons.Sliders,null)},onClick={toolsMenu=false;onMore()})
                }
            }
        }
        if(lowStockOnly) Row(Modifier.windowsContentMaxWidth().padding(horizontal=12.dp,vertical=4.dp).clip(RoundedCornerShape(11.dp)).background(Color(0xFFFFF4E5)).padding(start=9.dp,end=4.dp,top=3.dp,bottom=3.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.FilterAlt,null,tint=Color(0xFFB66A00),modifier=Modifier.size(16.dp));Text(text("أصناف المخزون المنخفض · أحمر وأصفر","Low-stock items · red & yellow"),Modifier.weight(1f).padding(horizontal=6.dp),fontSize=10.sp,fontWeight=FontWeight.Bold,color=Color(0xFF8D5200),maxLines=1,overflow=TextOverflow.Ellipsis);IconButton(onClick=onClearLowStock,modifier=Modifier.size(28.dp)){Icon(Icons.Default.Close,contentDescription=text("إظهار كل الأصناف","Show all items"),tint=Color(0xFF8D5200),modifier=Modifier.size(15.dp))}}
        Row(Modifier.windowsContentMaxWidth().padding(horizontal=9.dp,vertical=1.dp),horizontalArrangement=Arrangement.spacedBy(2.dp),verticalAlignment=Alignment.CenterVertically){
            if(editingItemId != null) {
                Button(onClick=onSaveQuantity,enabled=!saveBusy && (quantityText.toIntOrNull()!=null || quantityText.isBlank()),modifier=Modifier.height(36.dp),shape=RoundedCornerShape(11.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFF28C28),contentColor=Color.White),contentPadding=PaddingValues(horizontal=13.dp,vertical=0.dp)) {
                    if(saveBusy) CircularProgressIndicator(Modifier.size(15.dp),strokeWidth=2.dp,color=Color.White) else Text(text("حفظ","Save"),fontSize=12.sp,fontWeight=FontWeight.Bold)
                }
                OutlinedButton(onClick=onCancelQuantity,enabled=!saveBusy,modifier=Modifier.height(32.dp),shape=RoundedCornerShape(10.dp),colors=ButtonDefaults.outlinedButtonColors(contentColor=Color(0xFFC62828)),border=BorderStroke(1.dp,Color(0xFFC62828)),contentPadding=PaddingValues(horizontal=9.dp,vertical=0.dp)) {
                    Text(text("إلغاء","Cancel"),fontSize=10.sp,fontWeight=FontWeight.SemiBold)
                }
                Spacer(Modifier.weight(1f))
            } else if(searchOpen) {
                OutlinedTextField(
                    value=search,onValueChange=onSearch,
                    modifier=Modifier.weight(1f).heightIn(min=48.dp).focusRequester(searchFocusRequester),
                    singleLine=true,shape=RoundedCornerShape(14.dp),
                    placeholder={Text(text("بحث بالاسم أو الباركود","Search name or barcode"),fontSize=11.sp,maxLines=1)},
                    leadingIcon={Icon(SvgIcons.Search,null,modifier=Modifier.size(18.dp))},
                    trailingIcon={if(search.isNotBlank())IconButton(onClick={onSearch("");searchOpen=false},modifier=Modifier.size(28.dp)){Icon(Icons.Default.Close,contentDescription=text("مسح البحث","Clear search"),modifier=Modifier.size(16.dp))}}
                )
            } else {
                Text(text("${filtered.size} أصناف · أحمر 0–1 · أصفر 2–3 · أخضر 4+","${filtered.size} items · Red 0–1 · Yellow 2–3 · Green 4+"),modifier=Modifier.weight(1f),fontSize=9.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            if(editingItemId == null) {
                if(!searchOpen) IconButton(onClick={searchOpen=true},modifier=Modifier.size(36.dp)){Icon(SvgIcons.Search,contentDescription=text("بحث بالاسم أو الباركود","Search name or barcode"),tint=Blue,modifier=Modifier.size(21.dp))}
                else if(search.isBlank()) IconButton(onClick={searchOpen=false},modifier=Modifier.size(30.dp)){Icon(Icons.Default.Close,contentDescription=text("إغلاق البحث","Close search"),tint=Muted,modifier=Modifier.size(18.dp))}
            }
            IconButton(onClick=onScan,modifier=Modifier.size(36.dp)){Icon(SvgIcons.Scan,contentDescription=text("مسح الباركود أو QR","Scan barcode or QR code"),tint=Teal,modifier=Modifier.size(21.dp))}
            if(Access.rules.canEdit) IconButton(onClick=onAdd,modifier=Modifier.size(36.dp)){Icon(SvgIcons.AddCircle,contentDescription=text("إضافة صنف","Add item"),tint=Blue,modifier=Modifier.size(22.dp))}
        }
        if(items.isEmpty()) EmptyState(text("لا توجد بيانات مخزون محفوظة على هذا الجهاز بعد","No inventory data is saved on this device yet"))
        else if(filtered.isEmpty()) EmptyState(text("لا توجد أصناف مطابقة للبحث","No items match this search"))
        val scrollingProbe = remember(listState){ { listState.isScrollInProgress } }
        CompositionLocalProvider(LocalListScrolling provides scrollingProbe) {
        LazyColumn(state=listState,modifier=Modifier.weight(1f).windowsContentMaxWidth().focusRequester(windowsListFocusRequester).focusable().windowsSmoothListScroll(listState, windowsScrollScope).padding(horizontal=9.dp),contentPadding=PaddingValues(top=1.dp,bottom=7.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
            item { InventoryCategoryHeader(text("أحمر · نافد أو شبه نافد","RED · EMPTY / CRITICAL"),red.size,Color(0xFFEF4444)) }
            items(red,key={"inventory-${it.id}"},contentType={"inventory-row"}) { item -> FeedCardEnter("inventory-${item.id}"){InventoryItemRow(item,sortPins[item.id],editingItemId,quantityText,true,saveBusy,text,onImage,onEdit,onMove,onStartQuantityEdit,onOpenQuantityKeypad,onDelete)} }
            item { InventoryCategoryHeader(text("أصفر · كمية محدودة","YELLOW · LOW"),yellow.size,Color(0xFFF59E0B)) }
            items(yellow,key={"inventory-${it.id}"},contentType={"inventory-row"}) { item -> FeedCardEnter("inventory-${item.id}"){InventoryItemRow(item,sortPins[item.id],editingItemId,quantityText,true,saveBusy,text,onImage,onEdit,onMove,onStartQuantityEdit,onOpenQuantityKeypad,onDelete)} }
            item { InventoryCategoryHeader(text("أخضر · متوفر","GREEN · AVAILABLE"),green.size,Color(0xFF10B981)) }
            items(green,key={"inventory-${it.id}"},contentType={"inventory-row"}) { item -> FeedCardEnter("inventory-${item.id}"){InventoryItemRow(item,sortPins[item.id],editingItemId,quantityText,true,saveBusy,text,onImage,onEdit,onMove,onStartQuantityEdit,onOpenQuantityKeypad,onDelete)} }
        }
        }
    }
    if(editingItemId != null && keypadOpen) {
        Dialog(onDismissRequest=onCloseQuantityKeypad,properties=DialogProperties(usePlatformDefaultWidth=false)) {DialogNoticeHost();
            Surface(modifier=Modifier.fillMaxWidth(.94f),shape=RoundedCornerShape(26.dp),color=MaterialTheme.colorScheme.surface,shadowElevation=10.dp) {
                Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(text("إدخال الكمية", "Enter quantity"),fontSize=18.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
                            Text(text("حتى 5 خانات", "Up to 5 digits"),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(quantityText.ifBlank { "0" },fontSize=26.sp,fontWeight=FontWeight.ExtraBold,color=Blue,modifier=Modifier.padding(horizontal=12.dp))
                    }
                    val keypadRows = listOf(listOf(1,2,3),listOf(4,5,6),listOf(7,8,9))
                    keypadRows.forEach { row ->
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                            row.forEach { digit ->
                                Surface(onClick={onKeypadDigit(digit)},enabled=!saveBusy && (quantityHasInput.not() || quantityText.length<5),modifier=Modifier.weight(1f).height(60.dp),shape=RoundedCornerShape(16.dp),color=MaterialTheme.colorScheme.surfaceVariant,border=BorderStroke(1.dp,MaterialTheme.colorScheme.outline.copy(alpha=.25f)),shadowElevation=2.dp) {
                                    Box(contentAlignment=Alignment.Center){Text(digit.toString(),fontSize=23.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)}
                                }
                            }
                        }
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                            Surface(onClick=onKeypadClear,enabled=!saveBusy,modifier=Modifier.weight(1f).height(60.dp),shape=RoundedCornerShape(16.dp),color=Color(0xFFE3F5F0),border=BorderStroke(1.dp,Teal.copy(alpha=.24f))) { Box(contentAlignment=Alignment.Center){Text(tr("مسح","Clear"),fontSize=15.sp,fontWeight=FontWeight.Bold,color=Teal)} }
                            Surface(onClick={onKeypadDigit(0)},enabled=!saveBusy && (quantityHasInput.not() || quantityText.length<5),modifier=Modifier.weight(1f).height(60.dp),shape=RoundedCornerShape(16.dp),color=MaterialTheme.colorScheme.surfaceVariant,border=BorderStroke(1.dp,MaterialTheme.colorScheme.outline.copy(alpha=.25f)),shadowElevation=2.dp) { Box(contentAlignment=Alignment.Center){Text("0",fontSize=23.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)} }
                            Surface(onClick=onKeypadBackspace,enabled=!saveBusy,modifier=Modifier.weight(1f).height(60.dp),shape=RoundedCornerShape(16.dp),color=Color(0xFFFFEEEE),border=BorderStroke(1.dp,Color(0xFFDC4C4C).copy(alpha=.24f))) { Box(contentAlignment=Alignment.Center){Icon(Icons.Default.Backspace,null,tint=Color(0xFFB3261E))} }
                        }
                    }
                    Text(text("تظهر إعادة الترتيب بعد الحفظ أو الحفظ التلقائي.", "The list re-sorts after saving or auto-save."),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable internal fun InventoryCategoryHeader(label:String,count:Int,color:Color){
    Row(Modifier.fillMaxWidth().padding(top=3.dp,bottom=1.dp).clip(RoundedCornerShape(11.dp)).background(color.copy(alpha=.12f)).border(1.dp,color.copy(alpha=.28f),RoundedCornerShape(11.dp)).padding(horizontal=10.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label,Modifier.weight(1f).padding(horizontal=8.dp),fontSize=10.sp,fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.onSurface)
        Surface(color=color,shape=CircleShape){Text(count.toString(),Modifier.padding(horizontal=8.dp,vertical=2.dp),fontSize=10.sp,fontWeight=FontWeight.Black,color=Color.White)}
    }
}

@Composable internal fun OfflineStatusBanner(text:(String,String)->String,cached:Boolean){
    Row(Modifier.fillMaxWidth().padding(horizontal=11.dp,vertical=4.dp).clip(RoundedCornerShape(11.dp)).background(Color(0xFFFFF3D1)).border(1.dp,Color(0xFFE6B94D),RoundedCornerShape(11.dp)).padding(horizontal=10.dp,vertical=7.dp),verticalAlignment=Alignment.CenterVertically){
        Icon(Icons.Default.CloudOff,null,tint=Color(0xFF8A5B00),modifier=Modifier.size(16.dp))
        Text(if(cached)text("دون اتصال: تعرض آخر بيانات محفوظة؛ التغييرات تحتاج اتصالاً.","Offline: showing saved data; changes need internet.") else text("دون اتصال: لا توجد بيانات محفوظة بعد؛ الاتصال مطلوب لتحميلها.","Offline: no saved data yet; internet is needed to load it."),Modifier.padding(start=7.dp),fontSize=10.sp,color=Color(0xFF684600),lineHeight=14.sp)
    }
}

@Composable internal fun InventoryItemRow(item: Item,pinnedQty:Int?,editingItemId:Long?,quantityText:String,quantityEnabled:Boolean,saveBusy:Boolean,text:(String,String)->String,onImage:(Item)->Unit,onEdit:(Item)->Unit,onMove:(Item,Int)->Unit,onStartQuantityEdit:(Item)->Unit,onOpenQuantityKeypad:()->Unit,onDelete:(Item)->Unit) {
    val positionQty = pinnedQty ?: item.qty
    val editingThis = editingItemId == item.id
    val accent = when { positionQty >= 4 -> Color(0xFF10B981); positionQty in 2..3 -> Color(0xFFF59E0B); else -> Color(0xFFEF4444) }
    val deep = when { positionQty >= 4 -> Color(0xFF047857); positionQty in 2..3 -> Color(0xFFD97706); else -> Color(0xFFB91F28) }
    val tier = if(positionQty>=4)2 else if(positionQty in 2..3)1 else 0
    val rowBrush = remember(tier){ Brush.verticalGradient(listOf(when(tier){2->Color(0xFF34D399);1->Color(0xFFFBBF24);else->Color(0xFFFF5252)},accent,deep)) }
    var menu by remember(item.id){mutableStateOf(false)}
    Card(
        Modifier.fillMaxWidth().heightIn(min=58.dp).clickable(onClick={onImage(item)},role=Role.Button),
        shape=RoundedCornerShape(16.dp),
        colors=CardDefaults.cardColors(containerColor=accent),
        border=BorderStroke(1.dp,Color.White.copy(alpha=.72f)),
        elevation=CardDefaults.cardElevation(defaultElevation=0.dp,pressedElevation=0.dp)
    ) {
        Column {
            Row(Modifier.fillMaxWidth().background(rowBrush).padding(horizontal=6.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(Color.White).border(1.dp,Color.White,CircleShape),contentAlignment=Alignment.Center) {
                    if(item.image.isNotBlank()) RemoteThumb(item.image,Modifier.fillMaxSize().clip(CircleShape),maxPx=ImageCache.THUMB_PX) else Icon(SvgIcons.Inventory,contentDescription=text("لا توجد صورة للصنف","No item image"),tint=accent,modifier=Modifier.size(22.dp))
                }
                Column(Modifier.widthIn(max=380.dp).padding(start=3.dp),horizontalAlignment=Alignment.Start,verticalArrangement=Arrangement.Center) {
                    val englishUi = text("العربية", "English") == "English"
                    val itemLabel = if(englishUi) item.en.ifBlank{item.ar} else item.ar.ifBlank{item.en}
                    Text(itemLabel,fontWeight=FontWeight.ExtraBold,fontSize=14.sp,color=Color.White,maxLines=1,overflow=TextOverflow.Ellipsis)
                    Text(text("الحد ${item.min}${if(item.barcode.isNotBlank())" · ${item.barcode}" else ""}","Min ${item.min}${if(item.barcode.isNotBlank())" · ${item.barcode}" else ""}"),fontSize=9.sp,color=Color.White.copy(alpha=.9f),maxLines=1,overflow=TextOverflow.Ellipsis)
                }
                Spacer(Modifier.weight(1f))
                val canEdit = Access.rules.canEdit // 1.0.172: المراقب يرى الكمية فقط
                if(canEdit) InventoryStepButton("+",deep,enabled=!saveBusy){onMove(item,1)}
                Surface(color=Color.White,shape=RoundedCornerShape(10.dp),modifier=Modifier.widthIn(min=42.dp).height(36.dp).clickable(enabled=canEdit && quantityEnabled && !saveBusy){if(!editingThis)onStartQuantityEdit(item);onOpenQuantityKeypad()},border=BorderStroke(1.dp,deep.copy(alpha=.18f))) {
                    Box(Modifier.padding(horizontal=4.dp),contentAlignment=Alignment.Center) {
                        Text(if(editingThis)quantityText.ifBlank { "0" } else item.qty.toString(),fontSize=16.sp,fontWeight=FontWeight.Black,color=deep,maxLines=1)
                    }
                }
                if(canEdit) InventoryStepButton("−",deep,enabled=!saveBusy&&item.qty>0){onMove(item,-1)}
                if(canEdit) Box {
                    Box(Modifier.size(30.dp).clip(CircleShape).clickable{menu=true},contentAlignment=Alignment.Center) { Icon(Icons.Default.MoreVert,contentDescription=text("إجراءات الصنف","Item actions"),tint=Color.White,modifier=Modifier.size(20.dp)) }
                    DropdownMenu(expanded=menu,onDismissRequest={menu=false}) {
                        DropdownMenuItem(text={Text(text("تعديل الصنف","Edit item"))},leadingIcon={Icon(SvgIcons.Edit,null)},onClick={menu=false;onEdit(item)})
                        DropdownMenuItem(text={Text(text("أرشفة الصنف","Archive item"))},leadingIcon={Icon(Icons.Default.Archive,null)},onClick={menu=false;onDelete(item)})
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(Brush.horizontalGradient(listOf(Color.White.copy(alpha=.35f),Color.White.copy(alpha=.85f),Color.White.copy(alpha=.22f)))))
        }
    }
}

@Composable internal fun InventoryStepButton(label:String,accent:Color,enabled:Boolean=true,onClick:()->Unit){
    Surface(onClick=onClick,enabled=enabled,shape=RoundedCornerShape(11.dp),color=Color.White.copy(alpha=if(enabled) .97f else .62f),border=BorderStroke(1.dp,Color.Black.copy(alpha=.08f)),modifier=Modifier.size(36.dp)) { Box(contentAlignment=Alignment.Center){Text(label,fontSize=20.sp,fontWeight=FontWeight.Black,color=accent.copy(alpha=if(enabled)1f else .35f))} }
}

internal data class PartUse(val name:String,val qty:Int,val employee:String,val timestamp:String,val workType:String,val pump:String,val rating:Int)
internal data class AchievementMetric(val icon:String,val title:String,val description:String,val value:Int,val target:Int,val tier:String) { val unlocked get()=value>=target; val progress get()=if(target<=0) 1f else (value.toFloat()/target).coerceIn(0f,1f) }

internal fun partUses(logs:List<MaintenanceEntry>):List<PartUse> = logs.flatMap { log ->
    val parts=log.raw.optJSONArray("usedParts") ?: JSONArray()
    (0 until parts.length()).mapNotNull { i ->
        val p=parts.optJSONObject(i) ?: return@mapNotNull null
        val qty=p.optInt("qty",p.optInt("quantity",0))
        val name=p.optString("name_ar",p.optString("name",p.optString("item_name"))).ifBlank { tr("قطعة غير مسماة","Unnamed part") }
        if(qty<=0) null else PartUse(name,qty,log.person.ifBlank{tr("غير محدد","Unspecified")},log.raw.optString("timestamp",log.date),log.raw.optString("workType",log.title),log.raw.optString("pump",log.raw.optString("assetCode")),log.raw.optInt("rating"))
    }
}

@Composable
internal fun InventoryInsightsScreen(items:List<Item>,logs:List<MaintenanceEntry>,english:Boolean,text:(String,String)->String,onBack:()->Unit,onShare:(String)->Unit) {
    var period by rememberSaveable { mutableStateOf("week") }
    var selectedPerson by remember { mutableStateOf<String?>(null) }
    var selectedPart by remember { mutableStateOf<String?>(null) }
    val all=remember(logs){partUses(logs)}
    val today=java.time.LocalDate.now()
    val start=when(period){"week"->today.minusDays(6);"month"->today.withDayOfMonth(1);else->java.time.LocalDate.MIN}
    val previousStart=when(period){"week"->today.minusDays(13);"month"->today.withDayOfMonth(1).minusMonths(1);else->java.time.LocalDate.MIN}
    val previousEnd=when(period){"week"->today.minusDays(7);"month"->today.withDayOfMonth(1).minusDays(1);else->java.time.LocalDate.MIN}
    fun recordDay(r:PartUse)=try{java.time.LocalDate.parse(logDateKey(JSONObject().put("timestamp",r.timestamp)))}catch(_:Exception){null}
    val rows=all.filter { r -> if(period=="all") true else recordDay(r)?.let{!it.isBefore(start)&&!it.isAfter(today)}==true }
    val previousRows=if(period=="all") emptyList() else all.filter{r->recordDay(r)?.let{!it.isBefore(previousStart)&&!it.isAfter(previousEnd)}==true}
    val total=rows.sumOf{it.qty}
    val previousTotal=previousRows.sumOf{it.qty}
    val trend=if(previousTotal==0) null else ((total-previousTotal)*100f/previousTotal)
    val itemsByQty=rows.groupBy{it.name}.mapValues{e->e.value.sumOf{it.qty}}.entries.sortedByDescending{it.value}
    val people=rows.groupBy{it.employee}.mapValues{e->e.value.sumOf{it.qty}}.entries.sortedByDescending{it.value}
    val jobs=rows.map{it.employee+"|"+it.timestamp}.distinct().size
    val periodLabel=when(period){"week"->text("آخر 7 أيام","Last 7 days");"month"->text("هذا الشهر","This month");else->text("كل البيانات","All time")}
    val dateFmt=java.time.format.DateTimeFormatter.ofPattern("yyyy/MM/dd",if(english) java.util.Locale.US else java.util.Locale("ar"))
    val insightsListState=rememberLazyListState();val insightsScrollFocus=remember{FocusRequester()};val insightsScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(insightsScrollFocus)}
    Column(Modifier.fillMaxSize()) {
        Card(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=8.dp),shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=BlueDeep)) {
            Row(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF9A5B16),Color(0xFFB97722),Color(0xFFE5A64A)))).padding(start=8.dp,end=10.dp,top=11.dp,bottom=11.dp),verticalAlignment=Alignment.CenterVertically) {
                IconButton(onClick=onBack){Icon(if(english)Icons.Default.ArrowBack else Icons.Default.ArrowForward,text("رجوع","Back"),tint=Color.White)}
                Column(Modifier.weight(1f)) { Text(text("تحليل استخدام المخزون","Inventory usage analysis"),fontWeight=FontWeight.ExtraBold,fontSize=18.sp,color=Color.White);Text(text("استهلاك القطع المسجل في الصيانة","Part usage recorded in maintenance"),fontSize=12.sp,color=Color.White.copy(alpha=.9f),modifier=Modifier.padding(top=2.dp)) }
                if(Access.rules.permExport) IconButton(onClick={onShare(text("تقرير استخدام المخزون: $total قطعة، ${itemsByQty.size} أصناف، ${people.size} موظفين.","Inventory usage: $total pieces, ${itemsByQty.size} items, ${people.size} employees."))}){Icon(SvgIcons.Share,null,tint=Color.White)}
            }
        }
        Surface(Modifier.fillMaxWidth().padding(horizontal=14.dp),shape=RoundedCornerShape(18.dp),color=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.55f)) {
            Row(Modifier.fillMaxWidth().padding(5.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                listOf("week" to text("7 أيام","7 days"),"month" to text("هذا الشهر","This month"),"all" to text("كل البيانات","All data")).forEach{(key,label)->
                    val active=period==key
                    Surface(onClick={period=key;selectedPerson=null;selectedPart=null},modifier=Modifier.weight(1f),shape=RoundedCornerShape(13.dp),color=if(active)Blue else Color.Transparent) { Box(Modifier.padding(horizontal=4.dp,vertical=10.dp),contentAlignment=Alignment.Center){Text(label,fontSize=12.sp,fontWeight=if(active)FontWeight.Bold else FontWeight.Medium,color=if(active)Color.White else MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis)} }
                }
            }
        }
        LazyColumn(state=insightsListState,modifier=Modifier.weight(1f).focusRequester(insightsScrollFocus).focusable().windowsSmoothListScroll(insightsListState,insightsScrollScope),contentPadding=PaddingValues(horizontal=14.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
            item {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.58f)).padding(horizontal=12.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange,null,tint=Blue,modifier=Modifier.size(18.dp));Spacer(Modifier.width(8.dp))
                    Text(if(period=="all")text("الفترة: كل السجلات المحمّلة","Period: all loaded records") else text("الفترة: ${start.format(dateFmt)} – ${today.format(dateFmt)}","Period: ${start.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)} – ${today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)}"),fontSize=12.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface)
                }
            }
            item {
                Card(shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,Blue.copy(alpha=.16f)),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),elevation=CardDefaults.cardElevation(2.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE7F0FF)),contentAlignment=Alignment.Center){Icon(SvgIcons.Inventory,null,tint=Blue)};Column(Modifier.weight(1f).padding(horizontal=10.dp)){Text(text("استهلاك القطع","Parts consumed"),fontWeight=FontWeight.Bold,fontSize=15.sp,color=MaterialTheme.colorScheme.onSurface);Text(periodLabel,fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Text(total.toString(),fontSize=27.sp,fontWeight=FontWeight.ExtraBold,color=Blue)}
                        HorizontalDivider(color=Blue.copy(alpha=.12f))
                        Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.CompareArrows,null,tint=if(trend==null)Muted else if(trend!!>0)Danger else Success,modifier=Modifier.size(18.dp));Spacer(Modifier.width(6.dp));Text(if(trend==null)text("لا توجد بيانات كافية للمقارنة","Not enough data to compare") else text("${if(trend!!>0)"زاد" else if(trend!!<0)"انخفض" else "لم يتغير"} ${kotlin.math.abs(trend!!).toInt()}% عن الفترة السابقة","${if(trend!!>0)"Up" else if(trend!!<0)"Down" else "Unchanged"} ${kotlin.math.abs(trend!!).toInt()}% vs previous period"),fontSize=12.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurfaceVariant)}
                        if(period!="all")Text(text("الفترة السابقة: $previousTotal قطعة","Previous period: $previousTotal pieces"),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.padding(start=24.dp))
                    }
                }
            }
            item {
                Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text(text("ملخص الفترة","Period summary"),fontSize=16.sp,fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.onSurface,modifier=Modifier.padding(start=3.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){InsightsMetric(text("أنواع القطع","Item types"),itemsByQty.size.toString(),Teal,Modifier.weight(1f));InsightsMetric(text("الموظفون","Employees"),people.size.toString(),Color(0xFF8057B7),Modifier.weight(1f))}
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){InsightsMetric(text("عمليات الصرف","Issue records"),jobs.toString(),Color(0xFFD28A16),Modifier.weight(1f));InsightsMetric(text("سجلات الصيانة","Maintenance logs"),rows.map{it.timestamp}.distinct().size.toString(),Cyan,Modifier.weight(1f))}
                }
            }
            item {
                Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,Teal.copy(alpha=.16f))) {
                    Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Star,null,tint=Color(0xFFD89B18));Text(text("الأكثر استخداماً","Most used"),Modifier.weight(1f).padding(horizontal=8.dp),fontWeight=FontWeight.Bold,fontSize=15.sp,color=MaterialTheme.colorScheme.onSurface);Text("${itemsByQty.size} ${text("أنواع","types")}",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}
                        if(itemsByQty.isEmpty())InsightsEmpty(text("لا توجد قطع مستخدمة في السجلات لهذه الفترة.","No part usage in the records for this period."))
                        else itemsByQty.take(8).forEachIndexed{index,entry->
                            val ratio=if(total>0)entry.value.toFloat()/total else 0f
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).clickable{selectedPart=entry.key}.background(if(index%2==0)MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.58f) else Color.Transparent).padding(horizontal=10.dp,vertical=8.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically){RankBadge(index+1,Blue);Text(entry.key,Modifier.weight(1f).padding(horizontal=8.dp),fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface,maxLines=1,overflow=TextOverflow.Ellipsis);Text("${entry.value} ${text("قطعة","pcs")}",fontWeight=FontWeight.Bold,color=Blue,fontSize=12.sp)}
                                LinearProgressIndicator(progress={ratio},modifier=Modifier.fillMaxWidth().padding(start=34.dp,top=6.dp),color=Blue,trackColor=Blue.copy(alpha=.12f))
                            }
                        }
                    }
                }
            }
            item {
                Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,Color(0xFF8057B7).copy(alpha=.17f))) {
                    Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically){Icon(SvgIcons.Users,null,tint=Color(0xFF8057B7));Text(text("استهلاك الموظفين","Employee usage"),Modifier.weight(1f).padding(horizontal=8.dp),fontWeight=FontWeight.Bold,fontSize=15.sp,color=MaterialTheme.colorScheme.onSurface);Text("${people.size}",fontWeight=FontWeight.Bold,color=Color(0xFF8057B7))}
                        if(people.isEmpty())InsightsEmpty(text("لا توجد سجلات صرف للموظفين في هذه الفترة.","No employee issue records for this period."))
                        else people.take(8).forEachIndexed{index,entry->
                            val own=rows.filter{it.employee==entry.key};val ratio=if(total>0)entry.value.toFloat()/total else 0f
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).clickable{selectedPerson=entry.key}.background(if(index%2==0)MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.58f) else Color.Transparent).padding(horizontal=10.dp,vertical=8.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically){RankBadge(index+1,Color(0xFF8057B7));Column(Modifier.weight(1f).padding(horizontal=8.dp)){Text(entry.key.ifBlank{text("غير محدد","Unspecified")},fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface);Text(text("${own.size} عملية · ${own.map{it.name}.distinct().size} أنواع قطع","${own.size} records · ${own.map{it.name}.distinct().size} item types"),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Text("${entry.value}",fontWeight=FontWeight.Bold,color=Color(0xFF8057B7))}
                                LinearProgressIndicator(progress={ratio},modifier=Modifier.fillMaxWidth().padding(start=34.dp,top=6.dp),color=Color(0xFF8057B7),trackColor=Color(0xFF8057B7).copy(alpha=.12f))
                            }
                        }
                    }
                }
            }
            item {
                val low=items.filter{it.qty<=it.min}.sortedBy{it.qty}
                Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,Warning.copy(alpha=.3f))) {
                    Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.WarningAmber,null,tint=Warning);Text(text("مخزون يحتاج متابعة","Stock to review"),Modifier.weight(1f).padding(horizontal=8.dp),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text("${low.size}",fontWeight=FontWeight.ExtraBold,color=Warning)}
                        Text(text("يعرض الرصيد الحالي وحد التنبيه المسجل فقط.","Shows current quantity and the saved alert threshold only."),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        if(low.isEmpty())InsightsEmpty(text("لا توجد أصناف عند حد التنبيه أو دونه.","No items are at or below their alert threshold."))
                        else low.take(8).forEach{item->Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.55f)).padding(horizontal=10.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(8.dp).clip(CircleShape).background(if(item.qty==0)Danger else Warning));Text(if(item.ar.isNotBlank())item.ar else item.en,Modifier.weight(1f).padding(horizontal=8.dp),fontSize=12.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface);Text("${item.qty} / ${item.min}",fontWeight=FontWeight.Bold,color=if(item.qty==0)Danger else Warning)}}
                    }
                }
            }
            if(selectedPerson!=null) item {
                val own=rows.filter{it.employee==selectedPerson}.sortedByDescending{it.timestamp}
                Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,Color(0xFF8057B7).copy(alpha=.25f))) { Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) { Row(verticalAlignment=Alignment.CenterVertically){Text(text("تفاصيل الموظف","Employee details"),Modifier.weight(1f),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);IconButton(onClick={selectedPerson=null}){Icon(Icons.Default.Close,null)}};Text(selectedPerson!!,fontSize=17.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFF69429A));Text(text("${own.sumOf{it.qty}} قطعة · ${own.size} عملية","${own.sumOf{it.qty}} pieces · ${own.size} records"),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant);own.take(8).forEach{use->Text("${formatLocalTimestamp(use.timestamp)}  ·  ${use.name} ×${use.qty}  ·  ${maintenanceTypeLabel(use.workType,text)}",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurface,modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.7f)).padding(9.dp))} } }
            }
            if(selectedPart!=null) item {
                val own=rows.filter{it.name==selectedPart}.sortedByDescending{it.timestamp}
                Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,Blue.copy(alpha=.24f))) { Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) { Row(verticalAlignment=Alignment.CenterVertically){Text(text("تفاصيل القطعة","Part details"),Modifier.weight(1f),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);IconButton(onClick={selectedPart=null}){Icon(Icons.Default.Close,null)}};Text(selectedPart!!,fontSize=17.sp,fontWeight=FontWeight.ExtraBold,color=BlueDeep);Text(text("${own.sumOf{it.qty}} قطعة · ${own.map{it.employee}.distinct().size} موظفين · ${own.size} عمليات","${own.sumOf{it.qty}} pieces · ${own.map{it.employee}.distinct().size} employees · ${own.size} records"),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant);own.take(8).forEach{use->Text("${formatLocalTimestamp(use.timestamp)}  ·  ${use.employee} ×${use.qty}  ·  ${maintenanceTypeLabel(use.workType,text)}",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurface,modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.7f)).padding(9.dp))} } }
            }
            item { Text(text("الإحصاءات مبنية على حقول القطع المستخدمة في سجلات الصيانة المحمّلة، وليست توقعاً للطلب.","Figures use the used-parts fields from loaded maintenance records; they are not a demand forecast."),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,lineHeight=16.sp,modifier=Modifier.padding(horizontal=3.dp,vertical=5.dp)) }
        }
    }
}

@Composable internal fun InsightsMetric(label:String,value:String,color:Color,modifier:Modifier=Modifier){Card(modifier,shape=RoundedCornerShape(17.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,color.copy(alpha=.2f)),elevation=CardDefaults.cardElevation(1.dp)){Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(color.copy(alpha=.12f)),contentAlignment=Alignment.Center){Icon(SvgIcons.Chart,null,tint=color,modifier=Modifier.size(19.dp))};Column(Modifier.weight(1f).padding(horizontal=9.dp)){Text(value,fontSize=21.sp,fontWeight=FontWeight.ExtraBold,color=color);Text(label,fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,lineHeight=14.sp)}}}}
@Composable internal fun InsightsEmpty(label:String){Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.42f)).padding(11.dp),verticalAlignment=Alignment.CenterVertically){Icon(SvgIcons.Info,null,tint=Muted,modifier=Modifier.size(17.dp));Text(label,Modifier.padding(start=8.dp),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,lineHeight=17.sp)}}
@Composable internal fun RankBadge(number:Int,color:Color){Box(Modifier.size(25.dp).clip(CircleShape).background(color.copy(alpha=.13f)),contentAlignment=Alignment.Center){Text(number.toString(),fontSize=11.sp,fontWeight=FontWeight.Bold,color=color)}}


@Composable internal fun InventoryMoreScreen(english:Boolean,text:(String,String)->String,onShare:()->Unit,onPrint:(Boolean)->Unit,onExportCsv:(Boolean)->Unit,onExportImage:(Boolean)->Unit,onBack:()->Unit={}){
    var choice by remember{mutableStateOf("")}
    var withImages by remember{mutableStateOf(true)}
    val moreScrollState=rememberScrollState();val moreScrollFocus=remember{FocusRequester()};val moreScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(moreScrollFocus)}
    Column(Modifier.fillMaxSize().focusRequester(moreScrollFocus).focusable().windowsSmoothScroll(moreScrollState,moreScrollScope).verticalScroll(moreScrollState).padding(horizontal=14.dp,vertical=14.dp),verticalArrangement=Arrangement.spacedBy(13.dp)){
        Card(shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=BlueDeep)){Column(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(BlueDeep,Blue,Cyan))).padding(horizontal=18.dp,vertical=16.dp)){Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick=onBack){Icon(if(english)Icons.Default.ArrowBack else Icons.Default.ArrowForward,text("رجوع","Back"),tint=Color.White)};Text(text("رجوع","Back"),color=Color.White,fontWeight=FontWeight.Bold,fontSize=13.sp)};Text(text("خيارات المخزون","Inventory options"),fontWeight=FontWeight.ExtraBold,fontSize=20.sp,color=Color.White);Text(text("مشاركة وتقارير أصناف المخزون فقط","Inventory sharing and item reports only"),fontSize=12.sp,color=Color.White.copy(alpha=.9f),modifier=Modifier.padding(top=3.dp))}}
        SettingsGroup(SvgIcons.Share,text("مشاركة المخزون","Inventory sharing"),Success){SettingsAction(SvgIcons.Chat,text("مشاركة المخزون عبر واتساب","Share inventory via WhatsApp"),text("يفتح قائمة مشاركة Android؛ اختر واتساب إن كان مثبتاً.","Opens Android sharing; choose WhatsApp if installed."),Success,onShare)}
        SettingsGroup(SvgIcons.Table,text("سجل وتقارير المخزون","Inventory history & reports"),Blue){
            SettingsAction(SvgIcons.Print,text("طباعة جدول المخزون PDF","Print inventory table PDF"),text("PDF متعدد الصفحات مع صور الأصناف اختيارياً.","Multipage PDF with optional item photos."),Warning){choice="pdf"}
            HorizontalDivider()
            SettingsAction(SvgIcons.Photo,text("تنزيل تقرير PNG","Download PNG report"),text("معاينة التقرير ثم حفظ صفحاته؛ صور الأصناف اختيارية.","Preview the report, then save its pages; item photos optional."),Cyan){choice="image"}
            HorizontalDivider()
            SettingsAction(SvgIcons.Download,text("تصدير أصناف المخزون CSV","Export inventory CSV"),text("يحفظ الأصناف المحمّلة؛ روابط الصور اختيارية.","Exports loaded items; image links are optional."),Blue){choice="csv"}
        }
    }
    if(choice.isNotBlank())AlertDialog(
        onDismissRequest={choice=""},shape=RoundedCornerShape(24.dp),
        title={Text(when(choice){"pdf"->text("طباعة جدول المخزون","Print inventory table");"image"->text("تنزيل تقرير المخزون","Download inventory report");else->text("تصدير المخزون CSV","Export inventory CSV")},fontWeight=FontWeight.ExtraBold)},
        text={DialogNoticeHost();Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
            Text(when(choice){"csv"->text("اختر تضمين روابط صور الأصناف في ملف CSV.","Choose whether to include item image links in the CSV.");else->text("اختر إدراج صور الأصناف في التقرير.","Choose whether to include item photos.")},fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(text("صور الأصناف","Item photos"),fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface);Text(if(choice=="csv")text("تُحفظ روابط الصور لا الملفات نفسها.","Saves image links, not image files.") else text("عند إيقافها يظهر الاسم والكمية والحالة فقط.","When off, only name, quantity and status appear."),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Switch(withImages,{withImages=it})}
        }},
        confirmButton={Button(onClick={val useImages=withImages;val action=choice;choice="";when(action){"pdf"->onPrint(useImages);"image"->onExportImage(useImages);else->onExportCsv(useImages)}}){Text(when(choice){"pdf"->text("متابعة للطباعة","Continue to print");"csv"->text("حفظ CSV","Save CSV");else->text("تنزيل PNG","Download PNG")})}},
        dismissButton={TextButton(onClick={choice=""}){Text(text("إلغاء","Cancel"))}}
    )
}

@Composable internal fun ItemDialog(session:Session,item:Item?,text:(String,String)->String,barcodeValue:String,onBarcodeChange:(String)->Unit,onScanBarcode:()->Unit,onDismiss:()->Unit,onQueueNext:(JSONObject)->Unit,onSave:(JSONObject)->Unit){
    val ctx=LocalContext.current
    val scope=rememberCoroutineScope()
    val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dialogScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)}
    var ar by remember{mutableStateOf(item?.ar?:"")};var en by remember{mutableStateOf(item?.en?:"")};var qty by remember{mutableStateOf((item?.qty?:0).toString())};var min by remember{mutableStateOf((item?.min?:0).toString())};var image by remember{mutableStateOf(item?.image?:"")}
    var uploadBusy by remember { mutableStateOf(false) }
    var uploadStatus by remember { mutableStateOf("") }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    suspend fun uploadPhoto(uri:Uri) {
        if(uploadBusy)return
        uploadBusy=true
        uploadStatus=text("جارٍ رفع الصورة…","Uploading photo…")
        try {
            val url=uploadMaintenanceImageToImgBB(ctx,uri,session)
            image=url
            uploadStatus=if(ImageCache.saveUploaded(url,ctx,uri)) text("تم رفع الصورة وحفظ نسخة محلية","Photo uploaded and cached on this device") else text("تم الرفع، لكن تعذر حفظ نسخة محلية؛ ستُنزل عند الاتصال.","Uploaded, but local caching failed; it can download when online.")
        }
        catch(e:Exception){uploadStatus=e.message?:text("تعذر رفع الصورة","Photo upload failed")}
        finally { uploadBusy=false }
    }
    val cameraLauncher=rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()){ok->
        val uri=cameraUri;cameraUri=null
        if(ok&&uri!=null)scope.launch{uploadPhoto(uri)} else if(uri!=null)ctx.contentResolver.delete(uri,null,null)
    }
    val galleryLauncher=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null)scope.launch{uploadPhoto(uri)}}
    val cameraGate=rememberCameraGate(text)
    fun takePhotoNow(){
        if(uploadBusy)return
        val values=ContentValues().apply{put(MediaStore.Images.Media.DISPLAY_NAME,"androidplus-stock-${System.currentTimeMillis()}.jpg");put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");if(Build.VERSION.SDK_INT>=29)put(MediaStore.Images.Media.IS_PENDING,1)}
        val uri=ctx.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values)
        if(uri==null){uploadStatus=text("تعذر فتح الكاميرا","Could not open camera");return}
        cameraUri=uri
        try{cameraLauncher.launch(uri)}catch(e:Exception){cameraUri=null;ctx.contentResolver.delete(uri,null,null);uploadStatus=e.localizedMessage?:text("تعذر فتح الكاميرا","Could not open camera")}
    }
    fun takePhoto(){ if(!uploadBusy) cameraGate{ takePhotoNow() } }
    AlertDialog(onDismissRequest=onDismiss,shape=RoundedCornerShape(26.dp),containerColor=dialogSurface(),tonalElevation=9.dp,
        title={Surface(shape=RoundedCornerShape(16.dp),color=Blue){Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically){Icon(SvgIcons.Inventory,null,tint=Color.White);Column(Modifier.weight(1f).padding(horizontal=10.dp)){Text(text(if(item==null)"إضافة صنف للمخزون" else "تعديل بيانات الصنف",if(item==null)"Add inventory item" else "Edit item"),fontWeight=FontWeight.ExtraBold,color=Color.White);Text(text("الاسم والكمية وحد التنبيه والصورة","Name, quantity, threshold and image"),fontSize=10.sp,color=Color.White.copy(alpha=.85f))};TextButton(onClick=onDismiss){Text("×",fontSize=22.sp,color=Color.White)}}}},
        text={DialogNoticeHost();Column(Modifier.fillMaxWidth().heightIn(max=560.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dialogScrollScope).verticalScroll(dlgScrollState),verticalArrangement=Arrangement.spacedBy(9.dp)){
            FormSectionCard(text("بيانات القطعة","Part identity"),text("استخدم الاسمين لتسهيل البحث والتقارير","Both names help with search and reports"),Blue,Icons.Default.Label){FormField(text("اسم الصنف بالعربية","Arabic name"),ar,{ar=it});FormField(text("الاسم بالإنجليزية","English name"),en,{en=it});Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){OutlinedTextField(barcodeValue,onBarcodeChange,Modifier.weight(1f),label={Text(text("الباركود","Barcode"))},singleLine=true,colors=OutlinedTextFieldDefaults.colors(unfocusedContainerColor=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.4f),focusedContainerColor=MaterialTheme.colorScheme.primary.copy(alpha=.06f),unfocusedBorderColor=MaterialTheme.colorScheme.outline.copy(alpha=.75f)));IconButton(onClick=onScanBarcode,modifier=Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Blue.copy(alpha=.10f)).semantics { contentDescription = text("مسح الباركود بالكاميرا","Scan barcode with camera") }){Icon(Icons.Default.QrCodeScanner,null,tint=Blue)}}}
            FormSectionCard(text("الرصيد والتنبيه","Stock and alert"),text("حد التنبيه يحدد حالة المخزون المنخفض","The threshold controls low-stock status"),Teal,SvgIcons.Inventory){Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Column(Modifier.weight(1f)){FormField(text("الكمية الحالية","Current quantity"),qty,{qty=it},true)};Column(Modifier.weight(1f)){FormField(text("حد التنبيه","Low-stock threshold"),min,{min=it},true)}}}
            FormSectionCard(text("صورة القطعة","Part image"),text("التقط صورة أو اخترها ثم ارفعها للخدمة","Take or choose a photo and upload it"),Blue,Icons.Default.PhotoLibrary){
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick=::takePhoto,enabled=!uploadBusy,modifier=Modifier.weight(1f)){Icon(Icons.Default.PhotoCamera,null);Text(text("الكاميرا","Camera"),fontSize=11.sp)}
                    OutlinedButton(onClick={galleryLauncher.launch("image/*")},enabled=!uploadBusy,modifier=Modifier.weight(1f)){Icon(Icons.Default.PhotoLibrary,null);Text(text("الاستوديو","Gallery"),fontSize=11.sp)}
                }
                OutlinedTextField(image,{image=it},Modifier.fillMaxWidth(),label={Text(text("رابط الصورة","Image URL"),fontSize=11.sp)},singleLine=true,maxLines=1,textStyle=MaterialTheme.typography.bodySmall.copy(fontSize=11.sp),leadingIcon={Icon(Icons.Default.Link,null,modifier=Modifier.size(18.dp))},shape=RoundedCornerShape(13.dp))
                if(uploadStatus.isNotBlank())Text(uploadStatus,fontSize=11.sp,color=if(image.isNotBlank())Teal else Danger)
                if(image.startsWith("http",true))RemoteThumb(image,Modifier.fillMaxWidth().height(116.dp).clip(RoundedCornerShape(15.dp)))
            }
        }},
        confirmButton={Button(onClick={if(ar.isNotBlank())onSave(JSONObject().put("id",item?.id?:0).put("name_ar",ar).put("name_en",en).put("qty",qty.toIntOrNull()?:0).put("minimum_quantity",min.toIntOrNull()?:0).put("barcode",barcodeValue).put("imageUrl",image))},enabled=ar.isNotBlank()&&!uploadBusy,shape=RoundedCornerShape(13.dp)){Text(text("حفظ الصنف","Save item"))}},
        dismissButton={Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
            if(item==null) TextButton(onClick={if(ar.isNotBlank()&&!uploadBusy){onQueueNext(JSONObject().put("name_ar",ar).put("name_en",en).put("qty",qty.toIntOrNull()?:0).put("minimum_quantity",min.toIntOrNull()?:0).put("barcode",barcodeValue).put("imageUrl",image));ar="";en="";qty="0";min="0";image="";onBarcodeChange("")}}){Text(text("إضافة التالي","Add next"),fontSize=11.sp)}
            TextButton(onClick=onDismiss){Text(text("إلغاء","Cancel"))}
        }})
}

@Composable internal fun MovementDialog(records:List<JSONObject>,text:(String,String)->String,titles:Map<String,String> = emptyMap(),onDismiss:()->Unit) {
    val sorted=remember(records){records.sortedByDescending{it.optString("created_at",it.optString("timestamp"))}}
    val moveListState=rememberLazyListState();val moveListFocus=remember{FocusRequester()};val moveListScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(moveListFocus)}
    Dialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false)) {DialogNoticeHost();
        Surface(Modifier.fillMaxWidth(.94f).heightIn(max=700.dp),shape=RoundedCornerShape(28.dp),color=MaterialTheme.colorScheme.surface,shadowElevation=10.dp) {
            Column(Modifier.padding(17.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(SoftBlue),contentAlignment=Alignment.Center){Icon(SvgIcons.History,null,tint=Blue)};Column(Modifier.weight(1f).padding(horizontal=10.dp)){Text(text("سجل حركات المخزون","Inventory movement history"),fontWeight=FontWeight.ExtraBold,fontSize=18.sp,color=MaterialTheme.colorScheme.onSurface);Text(text("الأحدث أولاً · ${sorted.size} حركة","Newest first · ${sorted.size} movements"),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};IconButton(onClick=onDismiss){Icon(Icons.Default.Close,null)}}
                HorizontalDivider(color=MaterialTheme.colorScheme.outline.copy(alpha=.55f))
                if(sorted.isEmpty()) Box(Modifier.weight(1f,false).fillMaxWidth().padding(24.dp),contentAlignment=Alignment.Center){Text(text("لا توجد حركات مسجلة","No movements recorded"),color=MaterialTheme.colorScheme.onSurfaceVariant)}
                else LazyColumn(state = moveListState, modifier = Modifier.weight(1f,false).heightIn(max=515.dp).focusRequester(moveListFocus).focusable().windowsSmoothListScroll(moveListState, moveListScope),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    items(sorted){r->
                        val delta=r.optInt("delta");val positive=delta>=0;val accent=if(positive)Success else Danger
                        val itemName=r.optString("item_name",r.optString("itemName",text("صنف غير مسمى","Unnamed item"))).ifBlank{text("صنف غير مسمى","Unnamed item")}
                        val op=when(r.optString("operation").lowercase(Locale.ROOT)){"add"->text("إضافة","Added");"remove"->text("إزالة","Removed");"increase"->text("زيادة","Increased");"decrease"->text("صرف","Issued");"edit"->text("تعديل","Adjusted");"maintenance_use"->text("استخدام في الصيانة","Maintenance use");"maintenance_adjustment"->text("تسوية صيانة","Maintenance adjustment");else->text("حركة مخزون","Inventory movement")}
                        val stamp=formatLocalTimestamp(r.optString("created_at",r.optString("timestamp"))).ifBlank{"—"}
                        Card(shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,MaterialTheme.colorScheme.outline.copy(alpha=.28f)),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.42f))) {
                            Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically) {
                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                    Text(itemName,fontWeight=FontWeight.Bold,fontSize=14.sp,color=MaterialTheme.colorScheme.onSurface,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically){Surface(color=accent.copy(alpha=.13f),shape=RoundedCornerShape(9.dp)){Text(op,Modifier.padding(horizontal=8.dp,vertical=4.dp),fontSize=10.sp,fontWeight=FontWeight.SemiBold,color=accent)};val user=r.optString("user_name",r.optString("userName"));if(user.isNotBlank())Text(nameWithTitle(user,jobTitleDisplay(titleOfUser(titles,user),appEnglish)),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis)}
                                    Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.CalendarMonth,null,tint=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.size(14.dp));Text(stamp,Modifier.padding(start=5.dp),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}
                                }
                                Surface(color=accent.copy(alpha=.13f),shape=RoundedCornerShape(13.dp)){Text((if(delta>0)"+" else "")+delta,Modifier.padding(horizontal=12.dp,vertical=9.dp),fontWeight=FontWeight.ExtraBold,fontSize=16.sp,color=accent)}
                            }
                        }
                    }
                }
                Button(onClick=onDismiss,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)){Text(text("إغلاق","Close"))}
            }
        }
    }
}
