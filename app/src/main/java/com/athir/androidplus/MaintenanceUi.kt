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
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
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
import androidx.compose.ui.text.input.ImeAction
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
import androidx.compose.ui.text.withStyle

// الصيانة: السجلات، أوامر العمل، المعدات، الإعدادات، أجزاء المضخات، نافذة التسجيل.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

@OptIn(ExperimentalMaterial3Api::class)
// 1.0.155: نوافذ أوامر العمل (جديد/تفاصيل/تعديل) انتقلت إلى WorkOrdersUi.kt بتصميم موحّد.
internal val MaintenanceLifecycleChoices = listOf("open", "in_progress", "pending", "completed")

/** One lifecycle vocabulary shared by direct maintenance records and work orders. */
internal fun maintenanceStatusGroup(value:String):String = when(value.trim().lowercase(Locale.ROOT).replace("_"," ").replace("-"," ").replace(Regex("\\s+")," ")) {
    "completed","complete","closed","done","مكتمل","مكتملة","منجز","منجزة" -> "completed"
    "in progress","inprogress","needsfollowup","needs follow up","follow up","followup","متابعة","يحتاج متابعة","تحتاج متابعة","قيد التنفيذ" -> "in_progress"
    "pending","waiting","on hold","معلق","معلّق","معلقه","معلّقه","مؤجل","مؤجلة" -> "pending"
    "open","new","جديد","مفتوح","مفتوحة" -> "open"
    else -> "other"
}

internal fun maintenanceStatusLabel(value:String,text:(String,String)->String):String = when(maintenanceStatusGroup(value)) {
    "open" -> text("مفتوح","Open")
    "in_progress" -> text("قيد التنفيذ","In progress")
    "pending" -> text("معلّق","On hold")
    "completed" -> text("مكتمل","Completed")
    else -> value.ifBlank { text("غير محدد","Unspecified") }
}

/** Preserve the Worker's existing terminal state token: `closed` triggers linked-log creation. */
internal fun workOrderApiStatus(lifecycleStatus:String):String = when(maintenanceStatusGroup(lifecycleStatus)) {
    "completed" -> "closed"
    "in_progress" -> "in_progress"
    "pending" -> "pending"
    else -> "open"
}

/** Persist direct maintenance choices using the established legacy-compatible values. */
internal fun maintenanceRecordStatusValue(lifecycleStatus:String):String = when(maintenanceStatusGroup(lifecycleStatus)) {
    "open" -> "Open"
    "in_progress" -> "NeedsFollowUp"
    "pending" -> "Pending"
    else -> "Completed"
}

/** Localize only recognized maintenance work-type labels; preserve custom/server text verbatim. */
internal fun maintenanceTypeLabel(value:String,text:(String,String)->String):String {
    val key=value.trim().lowercase(Locale.ROOT).replace("_"," ").replace("-"," ").replace(Regex("\\s+")," ")
    return when(key) {
        "repair","repair work","corrective repair","إصلاح","اصلاح" -> text("إصلاح","Repair")
        "maintenance","صيانة" -> text("صيانة","Maintenance")
        "preventive maintenance","صيانة وقائية" -> text("صيانة وقائية","Preventive maintenance")
        "corrective maintenance","صيانة تصحيحية" -> text("صيانة تصحيحية","Corrective maintenance")
        "inspection","فحص","معاينة" -> text("فحص","Inspection")
        "installation","تركيب" -> text("تركيب","Installation")
        "replacement","replace","replaced","part replacement","استبدال" -> text("استبدال","Replacement")
        "cleaning","clean","تنظيف" -> text("تنظيف","Cleaning")
        "troubleshooting","استكشاف الأعطال","استكشاف الاعطال" -> text("استكشاف الأعطال","Troubleshooting")
        "emergency","طارئ","طوارئ" -> text("طارئ","Emergency")
        "overhaul","عمرة" -> text("عمرة","Overhaul")
        else -> value
    }
}

internal fun maintenancePriorityLabel(value:String,text:(String,String)->String):String = when(value.trim().lowercase(Locale.ROOT)) {
    "low","منخفض","منخفضة" -> text("منخفضة","Low")
    "medium","متوسط","متوسطة" -> text("متوسطة","Medium")
    "high","مرتفع","مرتفعة" -> text("مرتفعة","High")
    "urgent","عاجل","عاجلة" -> text("عاجلة","Urgent")
    else -> value
}

internal fun workOrderCompletionOperationId(workOrderId:Long):String = "work-order-completion-$workOrderId"

internal fun hasWorkOrderMaintenanceLog(rows:JSONArray,workOrderId:Long,workOrderNo:String):Boolean = (0 until rows.length()).any { i ->
    val row=rows.optJSONObject(i) ?: return@any false
    row.optLong("workOrderId",0L)==workOrderId || (workOrderNo.isNotBlank() && row.optString("workOrderNo")==workOrderNo)
}

internal fun workOrderMaintenanceEntry(order:JSONObject,issuedParts:JSONArray,actor:String,assetCode:String):JSONObject {
    val description=order.optString("description").trim()
    val problem=order.optString("problem_type").trim()
    val root=order.optString("root_cause").trim()
    val solution=order.optString("solution").trim()
    val details=listOf(description,root.takeIf{it.isNotBlank()&&it!=description}?.let{"السبب: $it"},solution.takeIf{it.isNotBlank()&&it!=description&&it!=root}?.let{"الحل: $it"}).filterNotNull().distinct().joinToString("\n")
    val safeParts=JSONArray()
    for(i in 0 until issuedParts.length()) {
        val part=issuedParts.optJSONObject(i) ?: continue
        if(part.optString("status").isNotBlank() && part.optString("status")!="issued") continue
        safeParts.put(JSONObject().put("itemId",part.optLong("inventory_item_id",part.optLong("itemId"))).put("item_name",part.optString("item_name",part.optString("name_ar"))).put("name_ar",part.optString("item_name",part.optString("name_ar"))).put("quantity",part.optInt("quantity",part.optInt("qty",0))).put("qty",part.optInt("quantity",part.optInt("qty",0))))
    }
    val workOrderNo=order.optString("work_order_no")
    val timestamp=System.currentTimeMillis()
    return JSONObject().put("timestamp",timestamp).put("createdAt",Instant.now().toString()).put("employee",order.optString("assigned_to").ifBlank{actor}).put("createdBy",actor)
        .put("pump",assetCode.ifBlank{order.optString("asset_id")}).put("assetCode",assetCode)
        .put("workType",problem.ifBlank{"أمر عمل"}).put("workStatus","Completed").put("workDetails",details.ifBlank{description})
        .put("workOrderId",order.optLong("id")).put("workOrderNo",workOrderNo).put("workOrderCreatedBy",order.optString("created_by")).put("workOrderIssuedParts",safeParts)
        .put("usedParts",JSONArray()).put("pumpParts",JSONArray()).put("rating",0)
}

internal fun isPersistentHighPriorityMaintenanceAlert(priority:String,status:String):Boolean {
    val priorityKey=priority.trim().lowercase(Locale.ROOT).replace("_"," ").replace("-"," ")
    val statusKey=status.trim().lowercase(Locale.ROOT).replace("_"," ").replace("-"," ")
    val highest=priorityKey in setOf("urgent","critical","highest","very high","بالغ الأهمية","بالغ الاهمية","عاجل","عاجلة")
    val cancelled=statusKey in setOf("cancelled","canceled","ملغي","ملغى")
    val lifecycle=maintenanceStatusGroup(status)
    return highest && !cancelled && lifecycle in setOf("open","in_progress","pending")
}

internal fun maintenanceOrderStatusLabel(value:String,text:(String,String)->String):String = when(value.trim().lowercase(Locale.ROOT)) {
    "issued" -> text("مصروف","Issued")
    "cancelled","canceled" -> text("ملغي","Cancelled")
    else -> maintenanceStatusLabel(value,text)
}

internal fun maintenanceSearchText(entry:MaintenanceEntry):String {
    val values=mutableListOf(entry.title,entry.person,entry.date,entry.status,entry.details)
    fun add(value:Any?) {
        when(value) {
            null, JSONObject.NULL -> Unit
            is JSONObject -> value.keys().forEach { key -> values += key; add(value.opt(key)) }
            is JSONArray -> for(i in 0 until value.length()) add(value.opt(i))
            else -> value.toString().takeIf { it.isNotBlank() && !it.equals("null",true) }?.let(values::add)
        }
    }
    add(entry.raw)
    return values.joinToString(" ")
}

internal fun maintenanceRecordOwner(raw:JSONObject):String = raw.optString("createdBy").ifBlank { raw.optString("created_by").ifBlank { raw.optString("creator").ifBlank { raw.optString("employee",raw.optString("person")) } } }
internal fun workOrderOwner(order:WorkOrder):String = order.raw.optString("created_by").ifBlank { order.raw.optString("createdBy") }.trim()
internal fun canEditWorkOrder(order:WorkOrder,session:Session):Boolean = !session.viewer && (session.admin || workOrderOwner(order).equals(session.username.trim(),ignoreCase=true))
internal fun maintenanceRecordKey(raw:JSONObject):String = raw.optString("_entryKey").ifBlank { raw.optString("id").ifBlank { raw.optString("timestamp").ifBlank { raw.optString("legacy_key") } } }
internal fun canManageMaintenanceRecord(entry:MaintenanceEntry,session:Session):Boolean = !session.viewer && (session.admin || maintenanceRecordOwner(entry.raw) == session.username)

/**
 * 1.0.159: بطاقة السجل بتصميم لوحتين (مثل التصميم المرسل):
 * - جهة النص: نوع العمل كبير بلونه، المسؤول · المسمى، التاريخ والوقت بأيقونات، سطر التفاصيل.
 * - اللوحة الملونة بحافة مائلة: أيقونة العمل كبيرة + شارة الحالة (+ عدد الصور).
 * الضغط يفتح نافذة «تفاصيل العمل» الكاملة (لا توسيع داخل القائمة بعد الآن). التعديل والحذف داخل النافذة.
 */
@Composable internal fun MaintenanceRecordCard(entry:MaintenanceEntry,orders:List<WorkOrder>,statusColor:Color,canEdit:Boolean,text:(String,String)->String,onOpen:()->Unit,onEdit:()->Unit,onDelete:()->Unit,titles:Map<String,String> = emptyMap()){
    val photos=remember(entry.raw){maintenanceImageUrls(entry.raw)}
    val stamp=entry.raw.optString("timestamp",entry.date)
    val dateLabel=remember(entry.raw){formatLocalTimestamp(stamp).substringBefore(' ').ifBlank{stamp.take(10)}}
    val clockLabel=remember(entry.raw){formatLocalTimestamp(stamp).substringAfter(' ',"").ifBlank{stamp.drop(11).take(5)}}
    val equipment=entry.raw.optString("pump",entry.raw.optString("assetCode")).trim()
    val workType=maintenanceTypeLabel(entry.raw.optString("workType").ifBlank { entry.title },text)
    val typeColor=maintenanceTypeColor(entry.raw.optString("workType").ifBlank{workType})
    val statusLabel=maintenanceStatusLabel(entry.status,text)
    val responsible=entry.raw.optString("assigned_to").ifBlank { entry.raw.optString("employee").ifBlank { entry.person } }.trim()
    val ownerTitle=remember(entry.raw,titles,appEnglish){recordJobTitle(entry.raw,entry.raw.optString("employee").ifBlank{entry.person},titles,appEnglish)}
    val crewCount=remember(entry.raw){maintenanceTeam(entry.raw).size}
    val muted=MaterialTheme.colorScheme.onSurfaceVariant
    val rtl=LocalLayoutDirection.current==LayoutDirection.Rtl
    Card(
        Modifier.fillMaxWidth().clickable{ uiTick(); onOpen() },
        shape=RoundedCornerShape(18.dp),
        colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),
        elevation=CardDefaults.cardElevation(defaultElevation=2.dp)
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            // جهة النص
            Column(Modifier.weight(1f).padding(start=12.dp,end=6.dp,top=8.dp,bottom=8.dp),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                Text(workType,fontSize=16.sp,lineHeight=20.sp,fontWeight=FontWeight.Black,color=typeColor,maxLines=1,overflow=TextOverflow.Ellipsis)
                Text(androidx.compose.ui.text.buildAnnotatedString {
                    val name=nameWithTitle(responsible,if(responsible.equals(entry.raw.optString("employee").ifBlank{entry.person},ignoreCase=true))ownerTitle else "")
                    if(responsible.isNotBlank()) withStyle(androidx.compose.ui.text.SpanStyle(color=HeadingResponsible,fontWeight=FontWeight.Bold)){ append(name) }
                    else withStyle(androidx.compose.ui.text.SpanStyle(color=muted)){ append(text("المسؤول غير محدد","Responsible not set")) }
                    if(crewCount>0) withStyle(androidx.compose.ui.text.SpanStyle(color=HeadingWorkerCount,fontWeight=FontWeight.SemiBold)){ append(text("  · +$crewCount مساعد","  · +$crewCount crew")) }
                },fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                // 1.0.162: التاريخ والوقت والفترة والمعدة في سطر واحد، والتفاصيل سطر واحد — بطاقة مدمجة.
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                    Icon(SvgIcons.Calendar,null,tint=HeadingDate,modifier=Modifier.size(12.dp))
                    Text(listOf(dateLabel,clockLabel).filter{it.isNotBlank()}.joinToString("  "),fontSize=11.sp,fontWeight=FontWeight.SemiBold,color=HeadingDate,maxLines=1)
                    RecordShiftMiniIcon(entry.raw)
                    if(equipment.isNotBlank()) {
                        Text("·",fontSize=11.sp,color=muted)
                        Icon(SvgIcons.Excavator,null,tint=HeadingEquipment,modifier=Modifier.size(12.dp))
                        Text(equipment,fontSize=11.sp,fontWeight=FontWeight.Bold,color=HeadingEquipment,maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                }
                if(entry.details.isNotBlank()) Text(entry.details.lineSequence().map{it.trim()}.filter{it.isNotEmpty()}.joinToString(" "),fontSize=11.sp,lineHeight=14.sp,color=muted,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            // 1.0.162: لوحة الحالة بحافة منحنية ثلاثية الأبعاد (طبقة حافة فاتحة خلفها + لمعة) مع زخرفة المعيّنات.
            CurvedStatusPanel(statusColor,rtl,Modifier.width(92.dp).fillMaxHeight()) {
                Column(Modifier.padding(vertical=6.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                    Icon(SvgIcons.Wrench,null,tint=Color.White,modifier=Modifier.size(22.dp))
                    Text(statusLabel,fontSize=9.5.sp,fontWeight=FontWeight.ExtraBold,color=Color.White,maxLines=1,
                        modifier=Modifier.clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha=.22f)).padding(horizontal=6.dp,vertical=2.dp))
                    if(photos.isNotEmpty()) Row(verticalAlignment=Alignment.CenterVertically){ Icon(SvgIcons.Photo,null,tint=Color.White.copy(alpha=.9f),modifier=Modifier.size(10.dp)); Text(" ${photos.size}",fontSize=9.sp,fontWeight=FontWeight.Bold,color=Color.White.copy(alpha=.9f)) }
                }
            }
        }
    }
}

/**
 * لوحة الحالة في بطاقة السجل: حافة منحنية نحو النص، وخلفها طبقة أفتح (عمق ثلاثي الأبعاد)،
 * وتدرج لوني + لمعة علوية + زخرفة المعيّنات. المحتوى في الجزء الممتلئ عند طرف البطاقة.
 */
@Composable internal fun CurvedStatusPanel(color:Color,rtl:Boolean,modifier:Modifier=Modifier,content:@Composable ()->Unit) {
    val deep=lerp(color,Color.Black,.36f)
    val rimPx=with(androidx.compose.ui.platform.LocalDensity.current){ 7.dp.toPx() }
    val diamondPitch=with(androidx.compose.ui.platform.LocalDensity.current){ 20.dp.toPx() }
    Box(modifier) {
        androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
            val w=size.width; val h=size.height
            fun curve(shift:Float)=androidx.compose.ui.graphics.Path().apply {
                val top=w*.80f-rimPx+shift; val bottom=w*.50f-rimPx+shift
                moveTo(0f,0f); lineTo(top,0f)
                cubicTo(top-w*.20f,h*.08f,bottom+w*.26f,h*.72f,bottom,h)
                lineTo(0f,h); close()
            }
            // في RTL اللوحة يسار البطاقة والحافة يمينها؛ في LTR نعكس الرسم.
            withTransform({ if(!rtl) scale(-1f,1f) }) {
                drawPath(curve(rimPx),color.copy(alpha=.32f))
                val front=curve(0f)
                drawPath(front,Brush.linearGradient(listOf(color,deep),start=androidx.compose.ui.geometry.Offset(0f,0f),end=androidx.compose.ui.geometry.Offset(w,h)))
                clipPath(front) {
                    drawDiamondGrid(Color.White.copy(alpha=.17f),diamondPitch)
                    drawRect(Brush.radialGradient(listOf(Color.White.copy(alpha=.22f),Color.Transparent),center=androidx.compose.ui.geometry.Offset(w*.15f,h*.05f),radius=w*.9f))
                }
            }
        }
        // الجزء الممتلئ عند طرف البطاقة (End في RTL = اليسار).
        Box(Modifier.fillMaxHeight().fillMaxWidth(.62f).align(Alignment.CenterEnd),contentAlignment=Alignment.Center) { content() }
    }
}



@Composable internal fun FlatDetailRow(label:String,value:String,labelColor:Color?,icon:androidx.compose.ui.graphics.vector.ImageVector?){
    val c=labelColor ?: MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth()){
        Row(Modifier.fillMaxWidth().padding(vertical=7.dp),verticalAlignment=Alignment.Top){
            Box(Modifier.size(26.dp).clip(CircleShape).background(c.copy(alpha=.12f)),contentAlignment=Alignment.Center){
                Icon(icon ?: SvgIcons.Wrench,null,tint=c,modifier=Modifier.size(14.dp))
            }
            Column(Modifier.weight(1f).padding(start=9.dp)){
                Text(label,fontSize=11.sp,fontWeight=FontWeight.Bold,color=c)
                Text(value,fontSize=14.sp,color=MaterialTheme.colorScheme.onSurface,lineHeight=20.sp)
            }
        }
        HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.45f))
    }
}

@Composable internal fun FlatNumberedRow(label:String,value:String,number:Int,labelColor:Color?,icon:androidx.compose.ui.graphics.vector.ImageVector?){
    val c=labelColor ?: MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth()){
        Row(Modifier.fillMaxWidth().padding(vertical=7.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Box(Modifier.width(3.dp).height(46.dp).clip(CircleShape).background(c))
            Box(Modifier.size(26.dp).clip(CircleShape).background(c),contentAlignment=Alignment.Center){
                Text(number.toString(),fontSize=12.sp,fontWeight=FontWeight.ExtraBold,color=Color.White)
            }
            Column(Modifier.weight(1f)){
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    Icon(icon ?: SvgIcons.Wrench,null,tint=c,modifier=Modifier.size(14.dp))
                    Text(label,fontSize=12.sp,fontWeight=FontWeight.Bold,color=c)
                }
                Text(value,fontSize=15.sp,fontWeight=FontWeight.Medium,color=MaterialTheme.colorScheme.onSurface,lineHeight=21.sp)
            }
        }
        HorizontalDivider(color=c.copy(alpha=.28f))
    }
}


/** 1.0.116: قائمة طاقم المساعدين مرقّمة ومرتبة — كل مساعد في سطر مستقل بدل سلسلة مفصولة بفواصل. */
/** 1.0.164: عنوان قسم مرقّم في نافذة التفاصيل (رقم ممتلئ + أيقونة + عنوان ملون). */
@Composable internal fun DetailSectionHeader(number:Int,title:String,color:Color,icon:androidx.compose.ui.graphics.vector.ImageVector){
    Row(Modifier.fillMaxWidth().padding(top=8.dp,bottom=2.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
        Box(Modifier.size(24.dp).clip(CircleShape).background(color),contentAlignment=Alignment.Center){Text("$number",fontSize=12.sp,fontWeight=FontWeight.ExtraBold,color=Color.White)}
        Icon(icon,null,tint=color,modifier=Modifier.size(15.dp))
        Text(title,fontSize=13.sp,fontWeight=FontWeight.ExtraBold,color=color)
    }
}
@Composable internal fun DetailInlineLine(icon:androidx.compose.ui.graphics.vector.ImageVector,value:String,color:Color){
    Row(verticalAlignment=Alignment.CenterVertically){ Icon(icon,null,tint=color,modifier=Modifier.size(14.dp)); Text(value,Modifier.padding(start=6.dp),fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface) }
}
/** فرد في فريق العمل: علامة SVG (المسؤول ممتلئة، المساعد بإطار) + الاسم + المسمى بلونه — بلا أرقام ولا حروف. */
@Composable internal fun TeamMemberRow(name:String,role:String,color:Color,lead:Boolean){
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)){
        Box(Modifier.size(26.dp).clip(CircleShape).then(if(lead) Modifier.background(color) else Modifier.border(1.5.dp,color.copy(alpha=.7f),CircleShape)),contentAlignment=Alignment.Center){
            Icon(SvgIcons.Person,null,tint=if(lead) Color.White else color,modifier=Modifier.size(15.dp))
        }
        Text(name,Modifier.weight(1f),fontSize=14.sp,fontWeight=if(lead) FontWeight.Bold else FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface)
        if(role.isNotBlank()) Text(role,fontSize=11.sp,fontWeight=FontWeight.Bold,color=color,modifier=Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha=.10f)).padding(horizontal=7.dp,vertical=2.dp))
    }
}


/** 1.0.117: ألوان العناوين مميزة لكل قسم — درجات متوسطة هادئة من ثيم التطبيق، مقروءة في الوضعين الفاتح والداكن. */
/** 1.0.157: لون نوع العمل في السجل — ثابت لكل نوع ليُعرف من النظرة الأولى. */
internal fun maintenanceTypeColor(type:String):Color {
    val t=type.trim().lowercase(Locale.ROOT)
    return when {
        t.contains("استبدال")||t.contains("replace") -> Color(0xFFBE185D) // 1.0.160: وردي غامق بدل البنفسجي
        t.contains("تسريب")||t.contains("leak") -> Color(0xFFDC2626)
        t.contains("إصلاح")||t.contains("اصلاح")||t.contains("repair")||t.contains("عطل") -> Color(0xFFEA580C)
        t.contains("فحص")||t.contains("inspect")||t.contains("check") -> Color(0xFF0284C7)
        t.contains("تشحيم")||t.contains("تزييت")||t.contains("lubric") -> Color(0xFFCA8A04)
        t.contains("تركيب")||t.contains("install") -> Color(0xFF2563EB)
        t.contains("صيانة")||t.contains("maint") -> Color(0xFF0F766E)
        t.isBlank() -> Color(0xFF475569)
        else -> listOf(Color(0xFF0F766E),Color(0xFF4F46E5),Color(0xFFBE185D),Color(0xFF0369A1),Color(0xFF65A30D))[Math.floorMod(t.hashCode(),5)]
    }
}
internal val HeadingOrderNumber = Color(0xFF2563EB)
internal val HeadingResponsible = Color(0xFFB45309)
internal val HeadingCrew = Teal
internal val HeadingWorkerCount = Color(0xFF115E59)
internal val HeadingCreator = Color(0xFF64748B)
internal val HeadingDate = Color(0xFF0369A1)
internal val HeadingEquipment = Color(0xFF1E3A5F) // 1.0.160: كحلي بدل البنفسجي
internal val HeadingStatus = Color(0xFF059669)
internal val HeadingDetails = Color(0xFF0E7490)
internal val HeadingPumpParts = Color(0xFFA21CAF)
internal val HeadingRating = Color(0xFFCA8A04)
internal val HeadingParts = Color(0xFFBE185D)
internal val HeadingPhotos = Color(0xFFEA580C)
internal val HeadingLocation = Color(0xFF0284C7)
internal val SectionRecord = Color(0xFF0369A1)
internal val SectionHandovers = Color(0xFF0E7490)
internal val SectionWorkOrders = Color(0xFF4F46E5)
internal val SectionAssets = Color(0xFF6D28D9)
internal val SectionReports = Color(0xFF0F766E)
internal val SectionInsights = Color(0xFFB45309)
internal val SectionPartAge = Color(0xFF9D174D)
internal fun maintenanceSectionColor(tab:Int):Color = when(tab){0->SectionRecord;1->SectionWorkOrders;2->SectionAssets;3->SectionReports;4->SectionInsights;5->SectionPartAge;6->SectionHandovers;7->SectionChecklist;else->SectionRecord}



/** 1.0.117: أيقونة SVG حديثة موحّدة لعناوين كل البطاقات/القوائم — صندوق متدرّج بنفس لون البطاقة. */
@Composable internal fun MaintenanceCardHeaderIcon(icon:androidx.compose.ui.graphics.vector.ImageVector,accent:Color,size:androidx.compose.ui.unit.Dp=38.dp){
    Box(Modifier.size(size).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(accent,accent.copy(alpha=.72f)))),contentAlignment=Alignment.Center){
        Icon(icon,contentDescription=null,tint=Color.White,modifier=Modifier.size(size*.55f))
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable internal fun MaintenanceScreen(logs:List<MaintenanceEntry>,listState:LazyListState,orders:List<WorkOrder>,assets:List<JSONObject>,summary:JSONObject,config:JSONObject,text:(String,String)->String,username:String,localSaveMillis:Long,isAdmin:Boolean,dateFilter:String,onDateFilter:(String)->Unit,tab:Int,onTabChange:(Int)->Unit,onAdd:()->Unit,onAddOrder:()->Unit,onAddAsset:()->Unit,onUpdateAsset:(Long,JSONObject)->Unit,onArchiveAsset:(Long)->Unit,onRestoreAsset:(Long)->Unit,onRefresh:()->Unit,onEditLog:(MaintenanceEntry)->Unit,onDeleteLog:(MaintenanceEntry)->Unit,onOpenLog:(MaintenanceEntry)->Unit,onAdminSettings:()->Unit,onOrder:(WorkOrder)->Unit,onShare:(String)->Unit,onExportCsv:(Boolean)->Unit,handovers:List<JSONObject> =emptyList(),onOpenHandover:(JSONObject)->Unit={},onCreateHandover:()->Unit={},titles:Map<String,String> = emptyMap()) {
    var logQuery by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf("") }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showSearchDialog by rememberSaveable { mutableStateOf(false) }
    var statusMenu by remember { mutableStateOf(false) }
    // Return from transient maintenance search/filter state before leaving the module.
    BackHandler(enabled = showSearchDialog || showDatePicker || logQuery.isNotBlank() || statusFilter.isNotBlank() || dateFilter.isNotBlank()) {
        when {
            showSearchDialog -> showSearchDialog = false
            showDatePicker -> showDatePicker = false
            else -> {
                logQuery = ""
                statusFilter = ""
                if (dateFilter.isNotBlank()) onDateFilter("")
                listState.requestScrollToItem(0)
            }
        }
    }
    val listScope=rememberCoroutineScope()
    val maintenanceScrollFocus=remember { FocusRequester() }
    val partLifeScrollFocus=remember { FocusRequester() }
    val partLifeScrollState=rememberLazyListState()
    LaunchedEffect(tab) {
        if(tab == 0 && !showSearchDialog && !showDatePicker) safeRequestScrollFocus(maintenanceScrollFocus)
        if(tab == 5) safeRequestScrollFocus(partLifeScrollFocus)
    }
    val orderedLogs=remember(logs){ logs.map { it to maintenanceTimestampMillis(it.raw) }.sortedByDescending { it.second }.map { it.first } }
    val visibleLogs=remember(orderedLogs,logQuery,statusFilter,dateFilter){ orderedLogs.filter { (logQuery.isBlank() || maintenanceSearchText(it).contains(logQuery.trim(),ignoreCase=true)) && (statusFilter.isBlank() || (if(statusFilter.startsWith("shift:")) recordShiftMatches(it.raw,statusFilter.removePrefix("shift:")) else maintenanceStatusGroup(it.status)==maintenanceStatusGroup(statusFilter))) && (dateFilter.isBlank() || logDateKey(it.raw)==dateFilter) } }
    val filterAccent=if(statusFilter=="shift:day") RotationDayColor else if(statusFilter=="shift:night") RotationNightColor else when(maintenanceStatusGroup(statusFilter)){"completed"->Success;"pending"->Warning;"in_progress"->Cyan;else->Blue}
    val sectionColor=maintenanceSectionColor(tab)
    Box(Modifier.fillMaxSize()) {
    DiamondPatternBackground(dark=isDarkUi(),modifier=Modifier.matchParentSize())
    Box(Modifier.matchParentSize().background(sectionColor.copy(alpha=.05f)))
    Column(Modifier.fillMaxSize(), horizontalAlignment=Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().shadow(6.dp,RoundedCornerShape(bottomStart=17.dp,bottomEnd=17.dp)).background(Brush.horizontalGradient(listOf(sectionColor,sectionColor.copy(alpha=.88f),sectionColor.copy(alpha=.72f))))) {
            Column {
                Box(Modifier.fillMaxWidth().height(3.dp).background(Brush.horizontalGradient(listOf(Color.White.copy(alpha=.5f),Color.Transparent))))
                // «التسليمات» رقمه الداخلي 6 حتى لا تتغير أرقام التبويبات القديمة، ويُعرض بجانب «السجل».
                val tabTitles=listOf(text("السجل","Logs"),text("أوامر العمل","Work orders"),text("الأصول","Assets"),text("التقارير","Reports"),text("الإنجازات والتحليل","Insights"),text("عمر الأجزاء","Part lifespan"))
                val activeHandovers=handovers.count{ handoverIsActive(it) && (sameUserName(it.optString("receiver"),username)||sameUserName(it.optString("sender"),username)) }
                // 1.0.172: التسليمات بين المنفذين والإدارة فقط — لا تظهر لحساب المراقبة.
                val shownTabs=(if(Access.rules.viewer) listOf(0 to tabTitles[0]) else listOf(0 to tabTitles[0],6 to (text("التسليمات","Handovers")+if(activeHandovers>0)" ($activeHandovers)" else "")))+(7 to text("قائمة الفحص","Checklists"))+(1..5).map{it to tabTitles[it]}
                ScrollableTabRow(selectedTabIndex=shownTabs.indexOfFirst{it.first==tab}.coerceAtLeast(0),edgePadding=5.dp,containerColor=Color.Transparent,contentColor=Color.White,divider={}) {
                    shownTabs.forEach{(i,t)->
                        Tab(selected=tab==i,onClick={if(tab!=i)uiTick();onTabChange(i)},icon={Icon(maintenanceTabIcon(i),null,tint=Color.White.copy(alpha=if(tab==i)1f else .78f),modifier=Modifier.size(17.dp))},text={Text(t,fontWeight=if(tab==i)FontWeight.ExtraBold else FontWeight.Medium,maxLines=1,fontSize=12.sp,color=Color.White.copy(alpha=if(tab==i)1f else .78f))})
                    }
                }
            }
        }
        CacheStampWithGuide(localSaveMillis,maintenanceGuideTopic(tab),text) // 1.0.168: دليل التبويب المفتوح
        Row(Modifier.windowsContentMaxWidth().padding(horizontal=8.dp,vertical=7.dp),horizontalArrangement=Arrangement.spacedBy(3.dp),verticalAlignment=Alignment.CenterVertically){
            if((tab<3||tab==6) && Access.rules.canEdit) Button(onClick=when(tab){0->onAdd;1->onAddOrder;6->onCreateHandover;else->onAddAsset},modifier=Modifier.weight(1f).height(42.dp),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=sectionColor),contentPadding=PaddingValues(horizontal=7.dp,vertical=4.dp)){
                Icon(SvgIcons.Plus,null,modifier=Modifier.size(18.dp));Spacer(Modifier.width(4.dp));Text(when(tab){0->text("تسجيل صيانة","New maintenance");1->text("أمر عمل جديد","New work order");6->text("تسليم عمل للشفت","Hand over work");else->text("إضافة أصل","Add asset")},fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis,fontWeight=FontWeight.Bold)
            } else Spacer(Modifier.weight(1f))
            if(tab==0) Box {
                Surface(onClick={statusMenu=true},shape=RoundedCornerShape(13.dp),color=filterAccent.copy(alpha=.12f),border=BorderStroke(1.dp,filterAccent.copy(alpha=.28f)),modifier=Modifier.height(38.dp)) {
                    Row(Modifier.padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(filterAccent))
                        Text(if(statusFilter.isBlank())text("الكل","All") else if(statusFilter=="shift:day") text("أعمال النهار","Day work") else if(statusFilter=="shift:night") text("أعمال الليل","Night work") else maintenanceStatusLabel(statusFilter,text),fontSize=10.sp,fontWeight=FontWeight.Bold,color=filterAccent,maxLines=1)
                        Icon(Icons.Default.ArrowDropDown,null,tint=filterAccent,modifier=Modifier.size(17.dp))
                    }
                }
                DropdownMenu(expanded=statusMenu,onDismissRequest={statusMenu=false}) {
                    listOf("" to text("الكل","All"),"open" to text("مفتوح","Open"),"in_progress" to text("قيد التنفيذ","In progress"),"pending" to text("معلّق","On hold"),"completed" to text("مكتمل","Completed")).forEach{(value,label)->
                        val color=when(maintenanceStatusGroup(value)){"completed"->Success;"pending"->Warning;"in_progress"->Cyan;else->Blue}
                        DropdownMenuItem(text={Text(label,color=color,fontWeight=if(statusFilter==value)FontWeight.Bold else FontWeight.Medium)},leadingIcon={Box(Modifier.size(9.dp).clip(CircleShape).background(color))},trailingIcon={if(statusFilter==value)Icon(Icons.Default.Check,null,tint=color)},onClick={
                            statusMenu=false
                            if(statusFilter!=value){uiTick();statusFilter=value;listState.requestScrollToItem(0)}
                        })
                    }
                    // 1.0.140: تصفية بفترة العمل (من ختم الشفت المحفوظ في السجل)
                    HorizontalDivider()
                    listOf("shift:day" to text("أعمال النهار","Day work"),"shift:night" to text("أعمال الليل","Night work")).forEach{(value,label)->
                        val color=if(value=="shift:day") RotationDayColor else RotationNightColor
                        DropdownMenuItem(text={Text(label,color=color,fontWeight=if(statusFilter==value)FontWeight.Bold else FontWeight.Medium)},leadingIcon={Icon(if(value=="shift:day") Icons.Default.WbSunny else SvgIcons.Moon,null,tint=color,modifier=Modifier.size(16.dp))},trailingIcon={if(statusFilter==value)Icon(Icons.Default.Check,null,tint=color)},onClick={
                            statusMenu=false
                            if(statusFilter!=value){uiTick();statusFilter=value;listState.requestScrollToItem(0)}
                        })
                    }
                }
            }
            if(tab==0) IconButton(onClick={showDatePicker=true},modifier=Modifier.size(36.dp)) { Icon(Icons.Default.CalendarMonth,contentDescription=text("تصفية بالتاريخ","Filter by date"),tint=if(dateFilter.isBlank())TealPrimary else Warning,modifier=Modifier.size(20.dp)) }
            if(isAdmin) IconButton(onClick=onAdminSettings,modifier=Modifier.size(36.dp)){Icon(SvgIcons.Settings,contentDescription=text("إعدادات الصيانة","Maintenance settings"),tint=TealDeep,modifier=Modifier.size(20.dp))}
            if(tab==0) IconButton(onClick={showSearchDialog=true},modifier=Modifier.size(36.dp)){Icon(SvgIcons.Search,contentDescription=text("البحث في السجلات","Search records"),tint=TealDeep,modifier=Modifier.size(22.dp))}
            IconButton(onClick=onRefresh,modifier=Modifier.size(36.dp)){Icon(Icons.Default.Refresh,contentDescription=text("تحديث","Refresh"),tint=TealDeep,modifier=Modifier.size(20.dp))}
        }
        when(tab){
            0 -> {
                Column(Modifier.weight(1f), horizontalAlignment=Alignment.CenterHorizontally) {
                    Row(Modifier.windowsContentMaxWidth().padding(horizontal=14.dp,vertical=2.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
                        Text(text("${visibleLogs.size} من ${logs.size} سجل","${visibleLogs.size} of ${logs.size} records"),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        if(dateFilter.isNotBlank())AssistChip(onClick={onDateFilter("")},label={Text(dateFilter,fontSize=10.sp)},leadingIcon={Icon(Icons.Default.Close,null,modifier=Modifier.size(14.dp))},modifier=Modifier.height(29.dp))
                        else if(logQuery.isNotBlank())Text(text("بحث مفعّل","Search active"),fontSize=10.sp,color=TealPrimary)
                    }
                    LazyColumn(state=listState,modifier=Modifier.weight(1f).windowsContentMaxWidth().focusRequester(maintenanceScrollFocus).focusable().windowsSmoothListScroll(listState, listScope),contentPadding=PaddingValues(horizontal=12.dp,vertical=7.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
                        if(visibleLogs.isEmpty()) item(key="maintenance-empty"){EmptyState(text("لا توجد سجلات مطابقة","No matching maintenance records"))}
                        items(visibleLogs,key={"maintenance-${it.raw.optString("id",it.date+it.person+it.title)}"}){e->
                            val statusColor=when(maintenanceStatusGroup(e.status)){"completed"->Success;"pending"->Warning;"in_progress"->Cyan;else->Blue}
                            FeedCardEnter("maintenance-${e.raw.optString("id", e.date+e.person+e.title)}") { MaintenanceRecordCard(e, orders, statusColor, Access.rules.canEdit && (isAdmin || maintenanceRecordOwner(e.raw) == username) && !e.raw.has("workOrderId"), text, onOpen = { onOpenLog(e) }, onEdit = { onEditLog(e) }, onDelete = { onDeleteLog(e) }, titles = titles) }
                        }
                    }
                }
            }
            1 -> WorkOrdersTab(orders,text,onOrder)
            6 -> HandoversTab(handovers,username,isAdmin,text,onOpenHandover)
            7 -> ChecklistsTab(config,username,isAdmin,text) // 1.0.175
            2 -> AssetsTab(assets,orders,logs,text,isAdmin,onOrder,onUpdateAsset,onArchiveAsset,onRestoreAsset)
            3 -> MaintenanceReports(summary,orders,logs,config,text,onShare,onExportCsv,reporter=username)
            4 -> MaintenanceInsights(logs,orders,text){picked->onDateFilter(picked);onTabChange(0)}
            5 -> LazyColumn(state=partLifeScrollState,modifier=Modifier.windowsContentMaxWidth().focusRequester(partLifeScrollFocus).focusable().windowsSmoothListScroll(partLifeScrollState, listScope),contentPadding=PaddingValues(horizontal=12.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
                item(key="pump-life-upcoming") { PartLifeUpcomingSection(config,logs,text) }
                item(key="pump-life-monitor") {
                    PumpPartsMonitoringSection(
                        pumps=parseConfigOptions(config.optJSONArray("availablePumps")).ifEmpty { listOf("pump" to text("المضخة الأساسية","Main pump")) },
                        parts=configPartTypes(config),positions=configPositions(config),logs=logs,
                        installations=config.optJSONArray("pumpPartInstallations")?.let{JSONArray(it.toString())},lifespanHours=config.optJSONObject("pumpPartLifespanHours")?.let{JSONObject(it.toString())}?:JSONObject(),text=text
                    )
                }
            }
        }
    }
    }
    if(showSearchDialog) AlertDialog(
        onDismissRequest={showSearchDialog=false},containerColor=dialogSurface(),
        title={Text(text("البحث في سجلات الصيانة","Search maintenance records"),fontWeight=FontWeight.Bold)},
        text={DialogNoticeHost();OutlinedTextField(value=logQuery,onValueChange={logQuery=it},modifier=Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(14.dp),label={Text(text("العمل أو الموظف أو المعدة أو التفاصيل","Work, employee, equipment or details"))},leadingIcon={Icon(SvgIcons.Search,null)},trailingIcon={if(logQuery.isNotBlank())IconButton(onClick={logQuery=""}){Icon(Icons.Default.Close,contentDescription=text("مسح البحث","Clear search"))}})},
        confirmButton={TextButton(onClick={showSearchDialog=false}){Text(text("تم","Done"))}},
        dismissButton={TextButton(onClick={showSearchDialog=false}){Text(text("إلغاء","Cancel"))}}
    )
    if(showDatePicker){
        var selectedCalendarDate by remember(dateFilter) { mutableStateOf(dateFilter) }
        AlertDialog(
            onDismissRequest={showDatePicker=false},containerColor=dialogSurface(),
            title={Text(text("اختيار تاريخ الصيانة","Choose a maintenance date"),fontWeight=FontWeight.Bold)},
            text={DialogNoticeHost();MaintenanceCalendarCard(logs,text,onPickDate={selectedCalendarDate=it},selectedDate=selectedCalendarDate,showHint=false)},
            confirmButton={TextButton(onClick={onDateFilter(selectedCalendarDate);showDatePicker=false}){Text(text("تطبيق","Apply"))}},
            dismissButton={Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){
                if(dateFilter.isNotBlank())TextButton(onClick={onDateFilter("");showDatePicker=false}){Text(text("مسح التاريخ","Clear date"))}
                TextButton(onClick={showDatePicker=false}){Text(text("إلغاء","Cancel"))}
            }}
        )
    }
}

// ───────────── v77: work orders / assets / maintenance-settings UI ─────────────
internal fun maintenanceTabIcon(tab:Int)=when(tab){0->SvgIcons.History;1->SvgIcons.Clipboard;2->SvgIcons.Inventory;3->SvgIcons.Chart;4->SvgIcons.Shield;5->SvgIcons.Wrench;6->SvgIcons.Share;7->SvgIcons.Checklist;else->SvgIcons.History}
internal fun isActiveOrder(o:WorkOrder):Boolean = maintenanceStatusGroup(o.status)!="completed" && !o.status.lowercase(Locale.ROOT).contains("cancel")
internal fun orderStatusColor(value:String):Color = when(maintenanceStatusGroup(value)){"completed"->Success;"pending"->Warning;"in_progress"->Cyan;"open"->Blue;else->Muted}
internal fun orderPriorityColor(value:String):Color = when(value.trim().lowercase(Locale.ROOT)){"urgent","عاجل","عاجلة"->Danger;"high","مرتفع","مرتفعة"->Color(0xFFF97316);"low","منخفض","منخفضة"->Muted;else->Blue}
internal fun orderPriorityRank(value:String):Int = when(value.trim().lowercase(Locale.ROOT)){"urgent","عاجل","عاجلة"->0;"high","مرتفع","مرتفعة"->1;"low","منخفض","منخفضة"->3;else->2}
internal fun orderAgeDays(date:String):Long? = try { java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.parse(date.trim().take(10)),java.time.LocalDate.now()).coerceAtLeast(0L) } catch(_:Exception) { null }

internal data class AssetStats(val orders:List<WorkOrder>,val open:Int,val logs:List<MaintenanceEntry>,val lastDate:String)

internal fun buildAssetStats(a:JSONObject,orders:List<WorkOrder>,logs:List<MaintenanceEntry>):AssetStats {
    val code=a.optString("asset_code").trim()
    val id=a.optLong("id",0L)
    val mine=orders.filter{o-> (code.isNotBlank() && o.asset.trim().equals(code,ignoreCase=true)) || (id>0L && o.raw.optLong("asset_id",0L)==id)}
    val ids=mine.map{it.id}.filter{it>0L}.toSet()
    val related=logs.filter{val w=it.raw.optLong("workOrderId",0L);w>0L && ids.contains(w)}.sortedByDescending{maintenanceTimestampMillis(it.raw)}
    return AssetStats(mine,mine.count{isActiveOrder(it)},related,related.firstOrNull()?.let{logDateKey(it.raw)}.orEmpty())
}

@Composable internal fun OrderChip(label:String,color:Color){
    Text(label,fontSize=10.sp,fontWeight=FontWeight.Bold,color=color,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.clip(CircleShape).background(color.copy(alpha=.14f)).padding(horizontal=9.dp,vertical=4.dp))
}

@Composable internal fun OrderMeta(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,color:Color=Muted){
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)){
        Icon(icon,null,tint=color,modifier=Modifier.size(13.dp))
        Text(label,fontSize=11.sp,color=color,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.widthIn(max=170.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable internal fun OrderFilterStat(label:String,count:Int,color:Color,selected:Boolean,modifier:Modifier,onClick:()->Unit){
    Surface(onClick=onClick,modifier=modifier,shape=RoundedCornerShape(16.dp),color=color.copy(alpha=if(selected).22f else .10f),border=BorderStroke(if(selected)1.5.dp else 1.dp,color.copy(alpha=if(selected).85f else .22f))){
        Column(Modifier.padding(vertical=9.dp,horizontal=4.dp),horizontalAlignment=Alignment.CenterHorizontally){
            Text(count.toString(),fontSize=20.sp,fontWeight=FontWeight.ExtraBold,color=color)
            Text(label,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable internal fun WorkOrderCard(o:WorkOrder,text:(String,String)->String,onClick:()->Unit){
    // 1.0.155: العنوان هو وصف المشكلة (الأهم)، ورقم الأمر والمعدة سطر ثانوي؛ الأولوية شارة ملونة، والحالة بلون الشريط.
    val statusColor=orderStatusColor(o.status)
    val prioColor=orderPriorityColor(o.priority)
    val age=if(isActiveOrder(o)) orderAgeDays(o.date) else null
    Card(Modifier.fillMaxWidth().clickable(onClick=onClick),shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),elevation=CardDefaults.cardElevation(2.dp)){
        Row(Modifier.height(IntrinsicSize.Min)){
            Box(Modifier.fillMaxHeight().width(5.dp).background(statusColor))
            Column(Modifier.weight(1f).padding(horizontal=13.dp,vertical=11.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
                Row(verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(10.dp)){
                    MaintenanceCardHeaderIcon(SvgIcons.Clipboard,statusColor)
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
                        Text(o.description.ifBlank{text("بدون وصف","No description")},fontWeight=FontWeight.ExtraBold,fontSize=14.sp,maxLines=2,overflow=TextOverflow.Ellipsis,color=MaterialTheme.colorScheme.onSurface)
                        Text(listOf(displayWorkOrderNumber(o.id,o.number),o.asset).filter{it.isNotBlank()}.joinToString("  ·  "),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                    Text(maintenancePriorityLabel(o.priority,text),fontSize=10.sp,fontWeight=FontWeight.ExtraBold,color=Color.White,maxLines=1,modifier=Modifier.clip(CircleShape).background(prioColor).padding(horizontal=9.dp,vertical=4.dp))
                }
                HorizontalDivider(color=statusColor.copy(alpha=.10f))
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
                    OrderChip(maintenanceOrderStatusLabel(o.status,text),statusColor)
                    OrderMeta(SvgIcons.Users,o.assigned.ifBlank{text("بدون مسؤول","Unassigned")},if(o.assigned.isBlank())Muted.copy(alpha=.7f) else Muted)
                    Spacer(Modifier.weight(1f))
                    if(age!=null && age>=1L) OrderMeta(SvgIcons.Clock,text("$age يوم","$age d"),if(age>=7L)Warning else Muted) else OrderMeta(SvgIcons.History,o.date.take(10))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable internal fun WorkOrdersTab(orders:List<WorkOrder>,text:(String,String)->String,onOrder:(WorkOrder)->Unit){
    var filter by rememberSaveable{mutableStateOf("")}
    var query by rememberSaveable{mutableStateOf("")}
    var workSearchFocused by remember { mutableStateOf(false) }
    val workScrollFocus=remember { FocusRequester() }
    val workScrollState=rememberLazyListState()
    val workScrollScope=rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(workScrollFocus) }
    val counts=remember(orders){orders.groupingBy{maintenanceStatusGroup(it.status)}.eachCount()}
    val visible=remember(orders,filter,query){
        orders.filter{o-> (filter.isBlank()||maintenanceStatusGroup(o.status)==filter) && (query.isBlank()||listOf(o.number,displayWorkOrderNumber(o.id,o.number),o.id.toString(),o.description,o.asset,o.assigned).any{it.contains(query.trim(),ignoreCase=true)})}
            .sortedWith(compareBy<WorkOrder>{if(isActiveOrder(it))0 else 1}.thenBy{orderPriorityRank(it.priority)}.thenByDescending{it.date})
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment=Alignment.CenterHorizontally){
        Row(Modifier.windowsContentMaxWidth().padding(horizontal=12.dp,vertical=4.dp),horizontalArrangement=Arrangement.spacedBy(7.dp)){
            listOf("open" to text("مفتوح","Open"),"in_progress" to text("قيد التنفيذ","In progress"),"pending" to text("معلّق","On hold"),"completed" to text("مكتمل","Done")).forEach{(key,label)->
                OrderFilterStat(label,counts[key]?:0,orderStatusColor(key),filter==key,Modifier.weight(1f)){filter=if(filter==key)"" else key}
            }
        }
        OutlinedTextField(query,{query=it},Modifier.windowsContentMaxWidth().onFocusChanged { workSearchFocused = it.isFocused }.padding(horizontal=12.dp,vertical=2.dp),singleLine=true,shape=RoundedCornerShape(14.dp),placeholder={Text(text("بحث برقم الأمر أو الوصف أو الأصل","Search number, description or asset"),fontSize=12.sp)},leadingIcon={Icon(SvgIcons.Search,null,modifier=Modifier.size(19.dp))},trailingIcon={if(query.isNotBlank())IconButton(onClick={query=""}){Icon(Icons.Default.Close,contentDescription=text("مسح","Clear"))}})
        if(orders.isNotEmpty()) Text(text("${visible.size} من ${orders.size} أمر","${visible.size} of ${orders.size} orders"),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.padding(horizontal=14.dp,vertical=3.dp))
        if(visible.isEmpty()) Box(Modifier.weight(1f)){EmptyState(if(orders.isEmpty())text("لا توجد أوامر عمل بعد؛ ابدأ بإنشاء أول أمر","No work orders yet - create the first one") else text("لا توجد أوامر مطابقة","No matching work orders"))}
        else LazyColumn(state=workScrollState,modifier=Modifier.weight(1f).windowsContentMaxWidth().focusRequester(workScrollFocus).focusable().windowsSmoothListScroll(workScrollState, workScrollScope),contentPadding=PaddingValues(horizontal=12.dp,vertical=6.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
            // 1.0.108: مفتاح ثابت لكل أمر (تمرير أنعم)، فقط إن كانت المفاتيح فريدة حتى لا يتعطل العرض
            val orderKeysUnique=visible.map{it.id}.toSet().size==visible.size
            val orderKey:((WorkOrder)->Any)? = if(orderKeysUnique) ({ o -> "wo-${o.id}" }) else null
            items(visible,key=orderKey,contentType={"work-order"}){o->WorkOrderCard(o,text){onOrder(o)}}
        }
    }
}

internal fun isArchivedAsset(a:JSONObject):Boolean = a.optString("status").trim().equals("archived",ignoreCase=true)
internal fun assetField(a:JSONObject,key:String):String = if(a.isNull(key)) "" else a.optString(key).trim()
// Archived assets stay in old records, but are hidden from pickers used for new work.
// `keep` is the value already stored on a record being edited, so it still shows up there.
internal fun selectablePumpOptions(options:List<Pair<String,String>>,assets:List<JSONObject>,keep:String=""):List<Pair<String,String>> {
    val hidden=assets.filter{isArchivedAsset(it)}.map{it.optString("asset_code").trim().lowercase(Locale.ROOT)}.filter{it.isNotBlank()}.toSet()
    if(hidden.isEmpty()) return options
    val kept=keep.trim().lowercase(Locale.ROOT)
    return options.filter{o->val v=o.first.trim().lowercase(Locale.ROOT);v !in hidden || (kept.isNotBlank() && v==kept)}
}

@Composable internal fun AssetCard(a:JSONObject,st:AssetStats,text:(String,String)->String,onClick:()->Unit){
    val busy=st.open>0
    val archived=isArchivedAsset(a)
    Card(Modifier.fillMaxWidth().graphicsLayer{alpha=if(archived).72f else 1f}.clickable(onClick=onClick),shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),elevation=CardDefaults.cardElevation(2.dp)){
        Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically){
            MaintenanceCardHeaderIcon(SvgIcons.Inventory,if(archived)Muted else TealPrimary,48.dp)
            Column(Modifier.weight(1f).padding(horizontal=12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                Text(a.optString("name"),fontWeight=FontWeight.ExtraBold,fontSize=14.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    OrderChip(a.optString("asset_code"),TealPrimary)
                    if(archived) OrderChip(text("مؤرشف","Archived"),Muted)
                    if(a.optString("site").isNotBlank()) OrderMeta(SvgIcons.Home,a.optString("site"))
                }
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    if(!archived) OrderChip(if(busy)text("${st.open} أمر مفتوح","${st.open} open") else text("لا أوامر مفتوحة","No open orders"),if(busy)Warning else Success)
                    OrderMeta(SvgIcons.History,if(st.lastDate.isNotBlank())text("آخر صيانة ${st.lastDate}","Last service ${st.lastDate}") else text("لا صيانة مسجلة","No service yet"))
                }
            }
        }
    }
}

@Composable internal fun AssetDetailsDialog(a:JSONObject,st:AssetStats,text:(String,String)->String,isAdmin:Boolean,onDismiss:()->Unit,onOrder:(WorkOrder)->Unit,onEdit:()->Unit,onArchive:()->Unit,onRestore:()->Unit){
    // 1.0.166: نفس إطار تفاصيل السجل — رأس مزخرف وأقسام مرقّمة بأيقونات SVG، والأزرار ثابتة في الأسفل.
    val archived=isArchivedAsset(a)
    DetailDialogFrame(SvgIcons.Excavator,HeadingEquipment,a.optString("name").ifBlank{a.optString("asset_code")},listOf(a.optString("asset_code"),a.optString("site")).filter{it.isNotBlank()}.joinToString(" · "),onDismiss,
        headerExtra={
            OrderHeaderPill(text("الأوامر: ${st.orders.size}","Orders: ${st.orders.size}"))
            OrderHeaderPill(text("مفتوحة: ${st.open}","Open: ${st.open}"))
            if(archived) OrderHeaderPill(text("مؤرشف","Archived"))
        },
        footer={
            if(isAdmin){
                if(!archived){
                    OutlinedButton(onClick=onEdit,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,HeadingEquipment.copy(alpha=.5f)),contentPadding=PaddingValues(horizontal=10.dp,vertical=4.dp)){Icon(SvgIcons.Edit,null,tint=HeadingEquipment,modifier=Modifier.size(16.dp));Text(text("تعديل","Edit"),Modifier.padding(start=5.dp),color=HeadingEquipment,fontWeight=FontWeight.Bold)}
                    TextButton(onClick=onArchive){Icon(Icons.Default.Archive,null,tint=Danger,modifier=Modifier.size(16.dp));Text(text("أرشفة","Archive"),Modifier.padding(start=4.dp),color=Danger)}
                } else OutlinedButton(onClick=onRestore,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,TealPrimary.copy(alpha=.5f))){Icon(Icons.Default.Unarchive,null,tint=TealPrimary,modifier=Modifier.size(16.dp));Text(text("استعادة","Restore"),Modifier.padding(start=5.dp),color=TealPrimary,fontWeight=FontWeight.Bold)}
            }
            Spacer(Modifier.weight(1f))
            Button(onClick=onDismiss,shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=HeadingEquipment)){Text(text("إغلاق","Close"),fontWeight=FontWeight.Bold)}
        }){
        var no=1
        Column(Modifier.fillMaxWidth()){
            if(archived) Text(text("هذا الأصل مؤرشف: سجلاته وأوامره القديمة محفوظة، ولا يمكن اختياره لأعمال جديدة.","This asset is archived: its old records and orders are kept, but it can't be picked for new work."),Modifier.fillMaxWidth().padding(bottom=6.dp).clip(RoundedCornerShape(12.dp)).background(Muted.copy(alpha=.10f)).padding(10.dp),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
            // 1) بيانات الأصل
            val serial=assetField(a,"serial_number"); val barcode=assetField(a,"barcode"); val notes=assetField(a,"notes")
            DetailSectionHeader(no++,text("بيانات الأصل","Asset details"),HeadingEquipment,SvgIcons.Document)
            Column(Modifier.fillMaxWidth().padding(start=33.dp,top=2.dp,bottom=6.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                DetailInlineLine(SvgIcons.Clipboard,text("الرمز: ","Code: ")+a.optString("asset_code").ifBlank{"—"},HeadingEquipment)
                a.optString("site").takeIf(String::isNotBlank)?.let{ DetailInlineLine(SvgIcons.Home,it,HeadingLocation) }
                if(serial.isNotBlank()) DetailInlineLine(SvgIcons.Info,text("الرقم التسلسلي: ","Serial: ")+serial,HeadingDate)
                if(barcode.isNotBlank()) DetailInlineLine(SvgIcons.Scan,text("الباركود: ","Barcode: ")+barcode,HeadingDetails)
                if(notes.isNotBlank()) Text(notes,Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(HeadingDetails.copy(alpha=.07f)).padding(10.dp),fontSize=13.sp,lineHeight=20.sp,color=MaterialTheme.colorScheme.onSurface)
            }
            HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.5f))
            // 2) أوامر العمل
            DetailSectionHeader(no++,text("أوامر العمل (${st.orders.size})","Work orders (${st.orders.size})"),HeadingOrderNumber,SvgIcons.Clipboard)
            Column(Modifier.fillMaxWidth().padding(start=33.dp,top=2.dp,bottom=6.dp)){
                if(st.orders.isEmpty()) Text(text("لا توجد أوامر عمل لهذا الأصل","No work orders for this asset"),fontSize=12.sp,color=Muted)
                st.orders.sortedByDescending{it.date}.take(8).forEachIndexed{i,o->
                    if(i>0) HorizontalDivider(color=HeadingOrderNumber.copy(alpha=.08f))
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable{uiTick();onOrder(o)}.padding(vertical=7.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        Box(Modifier.size(9.dp).clip(CircleShape).background(orderStatusColor(o.status)))
                        Column(Modifier.weight(1f)){
                            Text(displayWorkOrderNumber(o.id,o.number),fontWeight=FontWeight.Bold,fontSize=13.sp)
                            Text(o.description,fontSize=11.sp,color=Muted,maxLines=1,overflow=TextOverflow.Ellipsis)
                        }
                        OrderChip(maintenanceOrderStatusLabel(o.status,text),orderStatusColor(o.status))
                    }
                }
            }
            HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.5f))
            // 3) آخر أعمال الصيانة
            DetailSectionHeader(no++,text("آخر أعمال الصيانة","Recent maintenance"),TealPrimary,SvgIcons.Wrench)
            Column(Modifier.fillMaxWidth().padding(start=33.dp,top=2.dp,bottom=4.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                if(st.logs.isEmpty()) Text(text("لا توجد أعمال صيانة مرتبطة بأوامر هذا الأصل","No maintenance linked to this asset's orders"),fontSize=12.sp,color=Muted)
                st.logs.take(5).forEach{e->
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Icon(SvgIcons.Calendar,null,tint=HeadingDate,modifier=Modifier.size(14.dp))
                        Text(logDateKey(e.raw),Modifier.padding(horizontal=6.dp),fontSize=12.sp,fontWeight=FontWeight.Bold,color=HeadingDate)
                        Text(maintenanceTypeLabel(e.raw.optString("workType").ifBlank{e.title},text),fontSize=12.sp,fontWeight=FontWeight.SemiBold,color=maintenanceTypeColor(e.raw.optString("workType").ifBlank{e.title}),maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable internal fun AssetEditDialog(a:JSONObject,text:(String,String)->String,onDismiss:()->Unit,onSave:(JSONObject)->Unit){
    // keyed by id (not by the JSONObject) so a background refresh doesn't wipe what the admin is typing
    val key=a.optLong("id")
    var name by remember(key){mutableStateOf(assetField(a,"name"))}
    var site by remember(key){mutableStateOf(assetField(a,"site"))}
    var serial by remember(key){mutableStateOf(assetField(a,"serial_number"))}
    var barcode by remember(key){mutableStateOf(assetField(a,"barcode"))}
    var notes by remember(key){mutableStateOf(assetField(a,"notes"))}
    val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)}
    AlertDialog(
        onDismissRequest=onDismiss,containerColor=dialogSurface(),
        title={Text(text("تعديل الأصل","Edit asset"))},
        text={DialogNoticeHost();
            Column(Modifier.fillMaxWidth().heightIn(max=560.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState),verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text("${text("الرمز","Code")}: ${a.optString("asset_code")} · ${text("ثابت لا يتغير","fixed")}",fontSize=12.sp,color=Muted)
                FormField(text("اسم الأصل","Asset name"),name,{name=it})
                FormField(text("الموقع","Site"),site,{site=it})
                FormField(text("الرقم التسلسلي","Serial number"),serial,{serial=it})
                FormField(text("الباركود","Barcode"),barcode,{barcode=it})
                FormField(text("ملاحظات","Notes"),notes,{notes=it})
            }
        },
        confirmButton={TextButton(onClick={onSave(JSONObject().put("name",name.trim()).put("site",site.trim()).put("serial_number",serial.trim()).put("barcode",barcode.trim()).put("notes",notes.trim()))},enabled=name.isNotBlank()){Text(text("حفظ","Save"))}},
        dismissButton={TextButton(onClick=onDismiss){Text(text("إلغاء","Cancel"))}}
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable internal fun AssetsTab(assets:List<JSONObject>,orders:List<WorkOrder>,logs:List<MaintenanceEntry>,text:(String,String)->String,isAdmin:Boolean,onOrder:(WorkOrder)->Unit,onUpdateAsset:(Long,JSONObject)->Unit,onArchiveAsset:(Long)->Unit,onRestoreAsset:(Long)->Unit){
    var query by rememberSaveable{mutableStateOf("")}
    var selectedId by rememberSaveable{mutableStateOf(-1L)}
    var showArchived by rememberSaveable{mutableStateOf(false)}
    var editing by remember{mutableStateOf<JSONObject?>(null)}
    var archiving by remember{mutableStateOf<Pair<JSONObject,Int>?>(null)}
    val assetsListState=rememberLazyListState();val assetsScrollFocus=remember{FocusRequester()};val assetsScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(assetsScrollFocus)}
    val rows=remember(assets,orders,logs){assets.map{it to buildAssetStats(it,orders,logs)}.sortedByDescending{it.second.open}.sortedBy{isArchivedAsset(it.first)}}
    val activeRows=rows.filterNot{isArchivedAsset(it.first)}
    val archivedCount=rows.size-activeRows.size
    val pool=if(showArchived) rows else activeRows
    val visible=pool.filter{(a,_)->query.isBlank()||listOf(a.optString("name"),a.optString("asset_code"),a.optString("site"),a.optString("notes")).any{it.contains(query.trim(),ignoreCase=true)}}
    val selected=rows.firstOrNull{it.first.optLong("id")==selectedId}
    Column(Modifier.fillMaxSize()){
        if(rows.isNotEmpty()){
            Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=4.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                ReportStat(text("الأصول","Assets"),activeRows.size.toString(),Teal,Modifier.weight(1f))
                ReportStat(text("بأوامر مفتوحة","With open orders"),activeRows.count{it.second.open>0}.toString(),Warning,Modifier.weight(1f))
                ReportStat(text("إجمالي الأوامر","Total orders"),activeRows.sumOf{it.second.orders.size}.toString(),Blue,Modifier.weight(1f))
            }
            OutlinedTextField(query,{query=it},Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=2.dp),singleLine=true,shape=RoundedCornerShape(14.dp),placeholder={Text(text("بحث بالاسم أو الرمز أو الموقع","Search name, code or site"),fontSize=12.sp)},leadingIcon={Icon(SvgIcons.Search,null,modifier=Modifier.size(19.dp))},trailingIcon={if(query.isNotBlank())IconButton(onClick={query=""}){Icon(Icons.Default.Close,contentDescription=text("مسح","Clear"))}})
            if(archivedCount>0) Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=2.dp)){
                FilterChip(selected=showArchived,onClick={uiTick();showArchived=!showArchived},label={Text(text("عرض المؤرشفة ($archivedCount)","Show archived ($archivedCount)"),fontSize=11.sp)},leadingIcon={Icon(Icons.Default.Archive,null,modifier=Modifier.size(16.dp))})
            }
        }
        if(visible.isEmpty()) Box(Modifier.weight(1f)){EmptyState(if(rows.isEmpty())text("لا توجد أصول بعد؛ أضف أول معدة لتربطها بأوامر العمل","No assets yet - add the first equipment to link work orders") else text("لا توجد أصول مطابقة","No matching assets"))}
        else LazyColumn(state=assetsListState,modifier=Modifier.weight(1f).focusRequester(assetsScrollFocus).focusable().windowsSmoothListScroll(assetsListState,assetsScrollScope),contentPadding=PaddingValues(horizontal=12.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
            val assetKeysUnique=visible.map{it.first.optLong("id")}.toSet().size==visible.size
            val assetKey:((Pair<JSONObject,AssetStats>)->Any)? = if(assetKeysUnique) ({ p -> "asset-${p.first.optLong("id")}" }) else null
            items(visible,key=assetKey,contentType={"asset"}){(a,st)->AssetCard(a,st,text){selectedId=a.optLong("id")}}
        }
    }
    if(selected!=null) AssetDetailsDialog(selected.first,selected.second,text,isAdmin,onDismiss={selectedId=-1L},onOrder={o->selectedId=-1L;onOrder(o)},onEdit={editing=selected.first},onArchive={archiving=selected.first to selected.second.open},onRestore={onRestoreAsset(selected.first.optLong("id"))})
    editing?.let{a->AssetEditDialog(a,text,onDismiss={editing=null},onSave={x->onUpdateAsset(a.optLong("id"),x);editing=null})}
    archiving?.let{(a,openCount)->
        AlertDialog(
            onDismissRequest={archiving=null},containerColor=dialogSurface(),
            title={Text(text("أرشفة الأصل؟","Archive this asset?"))},
            text={DialogNoticeHost();Text(text("سيبقى «${a.optString("name")}» ظاهرًا في سجلاته وأوامر عمله القديمة، ولن يمكن اختياره لأعمال جديدة. يمكنك استعادته لاحقًا.${if(openCount>0)" ملاحظة: عليه $openCount أمر عمل مفتوح." else ""}","\"${a.optString("name")}\" stays visible in its old records and work orders but can't be picked for new work. You can restore it later.${if(openCount>0)" Note: it has $openCount open work order(s)." else ""}"))},
            confirmButton={TextButton(onClick={onArchiveAsset(a.optLong("id"));archiving=null;selectedId=-1L}){Text(text("أرشفة","Archive"),color=Danger)}},
            dismissButton={TextButton(onClick={archiving=null}){Text(text("إلغاء","Cancel"))}}
        )
    }
}

@Composable internal fun ConfigSection(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,subtitle:String,accent:Color,expanded:Boolean,onToggle:()->Unit,content:@Composable ColumnScope.()->Unit){
    Card(Modifier.fillMaxWidth().animateContentSize(),shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,accent.copy(alpha=if(expanded).45f else .18f)),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),elevation=CardDefaults.cardElevation(if(expanded)3.dp else 1.dp)){
        Column {
            Row(Modifier.fillMaxWidth().clickable(onClick=onToggle).padding(14.dp),verticalAlignment=Alignment.CenterVertically){
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(accent,accent.copy(alpha=.7f)))),contentAlignment=Alignment.Center){Icon(icon,null,tint=Color.White,modifier=Modifier.size(22.dp))}
                Column(Modifier.weight(1f).padding(horizontal=12.dp)){
                    Text(title,fontWeight=FontWeight.ExtraBold,fontSize=14.sp)
                    Text(subtitle,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(if(expanded)Icons.Default.ExpandLess else Icons.Default.ExpandMore,null,tint=accent)
            }
            if(expanded){
                HorizontalDivider(color=accent.copy(alpha=.2f))
                Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(accent.copy(alpha=.06f),Color.Transparent))).padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)
            }
        }
    }
}

@Composable internal fun MaintenanceConfigNotLoaded(text:(String,String)->String,onLoad:()->Unit){
    Column(Modifier.fillMaxSize().padding(28.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
        Icon(SvgIcons.Settings,null,tint=TealPrimary,modifier=Modifier.size(44.dp))
        Spacer(Modifier.height(12.dp))
        Text(text("بيانات الصيانة لم تُحمَّل بعد","Maintenance data isn't loaded yet"),fontWeight=FontWeight.Bold,fontSize=16.sp)
        Text(text("حمّلها أولًا حتى لا تُحفظ الإعدادات فوق بيانات غير مكتملة.","Load it first so settings are never saved over incomplete data."),fontSize=12.sp,color=Muted,textAlign=TextAlign.Center,modifier=Modifier.padding(top=6.dp))
        Spacer(Modifier.height(16.dp))
        Button(onClick=onLoad){Text(text("تحميل بيانات الصيانة","Load maintenance data"))}
    }
}

internal fun maintenanceTimestampMillis(raw:JSONObject):Long {
    val value=raw.opt("timestamp")
    try {
        when(value) {
            is Number -> return value.toLong()
            else -> {
                val timestamp=value?.toString().orEmpty().trim()
                if(timestamp.isNotEmpty()) {
                    timestamp.toLongOrNull()?.let { return it }
                    try { return java.time.Instant.parse(timestamp).toEpochMilli() } catch(_:Exception) {}
                    try { return java.time.OffsetDateTime.parse(timestamp).toInstant().toEpochMilli() } catch(_:Exception) {}
                    try { return java.time.LocalDateTime.parse(timestamp.replace(' ','T')).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() } catch(_:Exception) {}
                    try { return java.time.LocalDate.parse(timestamp.take(10)).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() } catch(_:Exception) {}
                }
            }
        }
    } catch(_:Exception) {}
    val date=raw.optString("date").trim()
    return try { java.time.LocalDate.parse(date.take(10)).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() } catch(_:Exception) { 0L }
}

internal fun logDateKey(raw:JSONObject):String = maintenanceTimestampMillis(raw).takeIf { it > 0L }?.let { java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString() } ?: raw.optString("date").take(10)

@Composable
internal fun MaintenanceInsights(
    logs: List<MaintenanceEntry>,
    orders: List<WorkOrder>,
    text: (String, String) -> String,
    onPickDate: (String) -> Unit
) {
    val done = logs.count { it.status.equals("Completed", true) || it.status.equals("closed", true) }
    val today = java.time.LocalDate.now()
    val dateCounts = (6 downTo 0).map { offset ->
        val day = today.minusDays(offset.toLong())
        day to logs.count { logDateKey(it.raw) == day.toString() }
    }
    val monthly = (5 downTo 0).map { offset ->
        val month = today.minusMonths(offset.toLong())
        month to logs.count { logDateKey(it.raw).startsWith(month.toString().take(7)) }
    }
    val days = logs.map { logDateKey(it.raw) }.filter { it.length >= 10 }.toSet()
    var streak = 0
    var cursor = today
    while (days.contains(cursor.toString()) && streak < 60) {
        streak++
        cursor = cursor.minusDays(1)
    }
    // Match the original achievement rule: any five maintenance entries on one day.
    val bestDay = logs.groupingBy { logDateKey(it.raw) }.eachCount().values.maxOrNull() ?: 0
    val rated = logs.count { it.raw.optInt("rating") == 5 }
    val withParts = logs.count { (it.raw.optJSONArray("usedParts")?.length() ?: 0) > 0 }
    val badges = listOf(
        AchievementMetric("🔧",text("أول خطوة","First step"),text("تسجيل أول عمل صيانة","Record first maintenance work"),logs.size,1,text("برونزي","Bronze")),
        AchievementMetric("⚙️",text("منجز نشط","Active achiever"),text("10 أعمال مكتملة","10 completed works"),done,10,text("برونزي","Bronze")),
        AchievementMetric("🔥",text("سلسلة مستمرة","Work streak"),text("3 أيام متتالية من العمل","3 consecutive work days"),streak,3,text("زمردي","Emerald")),
        AchievementMetric("⭐",text("يوم مثالي","Perfect day"),text("5 أعمال في يوم واحد","5 works in one day"),bestDay,5,text("فضي","Silver")),
        AchievementMetric("🌟",text("جودة عالية","High quality"),text("5 تقييمات بخمس نجوم","5 five-star ratings"),rated,5,text("ذهبي","Gold")),
        AchievementMetric("🏆",text("خبير الصيانة","Maintenance expert"),text("50 عملاً مكتملاً","50 completed works"),done,50,text("ذهبي","Gold")),
        AchievementMetric("🧰",text("مستخدم القطع","Parts user"),text("استخدام قطع المخزون في 5 أعمال","Use inventory parts in 5 works"),withParts,5,text("زمردي","Emerald"))
    )
    val byEmployee = logs.groupBy { it.person.ifBlank { text("غير محدد", "Unassigned") } }
        .entries.sortedByDescending { entry -> entry.value.count { it.status.equals("Completed", true) } }
    var selectedEmployee by remember { mutableStateOf<String?>(null) }
    var employeePhotoPreview by remember { mutableStateOf<String?>(null) }
    val perfListState=rememberLazyListState();val perfScrollFocus=remember{FocusRequester()};val perfScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(perfScrollFocus)}

    LazyColumn(state=perfListState,modifier=Modifier.fillMaxSize().focusRequester(perfScrollFocus).focusable().windowsSmoothListScroll(perfListState,perfScrollScope), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){MaintenanceCardHeaderIcon(SvgIcons.Chart,Blue,44.dp);Text(text("لوحة الأداء", "Performance dashboard"), fontSize = 21.sp, fontWeight = FontWeight.Bold)}
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                ReportStat(text("السجلات", "Logs"), logs.size.toString(), Blue, Modifier.weight(1f))
                ReportStat(text("مكتملة", "Completed"), done.toString(), Teal, Modifier.weight(1f))
                ReportStat(text("أوامر العمل", "Work orders"), orders.size.toString(), Color(0xFF8E66C1), Modifier.weight(1f))
            }
        }
        item { MaintenanceCalendarCard(logs, text, onPickDate) }
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(15.dp)) {
                    Text(text("آخر 7 أيام", "Last 7 days"), fontWeight = FontWeight.Bold)
                    BarChart(dateCounts.map { it.first.dayOfMonth.toString() }, dateCounts.map { it.second }, Blue)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(15.dp)) {
                    Text(text("الأداء الشهري · 6 أشهر", "Monthly activity · 6 months"), fontWeight = FontWeight.Bold)
                    BarChart(monthly.map { it.first.month.name.take(3) }, monthly.map { it.second }, Teal)
                }
            }
        }
        item {
            val achieved=badges.count{it.unlocked}; val pct=if(badges.isEmpty())0f else achieved.toFloat()/badges.size
            Card(shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFEAF7FF)),border=BorderStroke(1.dp,Cyan.copy(alpha=.25f))) {
                Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                    Box(contentAlignment=Alignment.Center){CircularProgressIndicator(progress={pct},modifier=Modifier.size(78.dp),strokeWidth=8.dp,color=Blue,trackColor=Color(0xFFD6E7F3));Column(horizontalAlignment=Alignment.CenterHorizontally){Text("${(pct*100).toInt()}%",fontWeight=FontWeight.ExtraBold,color=Blue,fontSize=17.sp);Text(text("التقدم","Progress"),fontSize=9.sp,color=Muted)}}
                    Column(Modifier.weight(1f)){Text(text("مسار الإنجازات","Achievement path"),fontWeight=FontWeight.Bold,fontSize=17.sp);Text(text("فتحت $achieved من ${badges.size} إنجاز · $done عمل مكتمل · سلسلة $streak يوم","$achieved of ${badges.size} achievements · $done completed · $streak-day streak"),fontSize=12.sp,color=Muted,modifier=Modifier.padding(top=4.dp));Row(Modifier.padding(top=9.dp),horizontalArrangement=Arrangement.spacedBy(7.dp)){ReportStat(text("أيام متتالية","Streak days"),streak.toString(),Cyan,Modifier.weight(1f));ReportStat(text("مكتملة","Completed"),done.toString(),Success,Modifier.weight(1f))}}
                }
            }
            Card(shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(14.dp)){Text(text("الإنجازات والمستويات","Achievements & tiers"),fontWeight=FontWeight.Bold);badges.forEach { badge ->
                val lineColor=if(badge.unlocked) Warning else Blue
                Column(Modifier.fillMaxWidth().padding(top=9.dp).clip(RoundedCornerShape(15.dp)).background(if(badge.unlocked)Color(0xFFFFF7E7) else Color(0xFFF3F7FB)).padding(11.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically){Text(badge.icon,fontSize=22.sp);Column(Modifier.weight(1f).padding(horizontal=9.dp)){Text(badge.title,fontWeight=FontWeight.Bold,fontSize=13.sp);Text(badge.description,fontSize=10.sp,color=Muted);Text(badge.tier,fontSize=10.sp,color=if(badge.unlocked)Color(0xFFB66A00) else Muted)};Text(if(badge.unlocked)"✓" else "${badge.value}/${badge.target}",fontWeight=FontWeight.Bold,color=if(badge.unlocked)Success else Blue,fontSize=12.sp)}
                    LinearProgressIndicator(progress={badge.progress},modifier=Modifier.fillMaxWidth().padding(top=8.dp),color=lineColor,trackColor=Color(0xFFE3EAF0))
                }
            }}}
        }
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(15.dp)) {
                    Text(text("أعمال الموظفين", "Employee work details"), fontWeight = FontWeight.Bold)
                    if (byEmployee.isEmpty()) Text(text("لا توجد بيانات بعد", "No data yet"), color = Color.Gray)
                    byEmployee.forEach { (name, rows) ->
                        val completed = rows.count { it.status.equals("Completed", true) }
                        val average = rows.map { it.raw.optInt("rating", 0) }.filter { it > 0 }.average()
                        val rating = if (average.isNaN()) "—" else String.format("%.1f", average)
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { selectedEmployee = name }.padding(vertical = 9.dp)) {
                            HorizontalDivider(Modifier.padding(bottom = 8.dp))
                            Text(name, fontWeight = FontWeight.Bold)
                            Text(text("${rows.size} سجلات · $completed مكتملة · التقييم $rating", "${rows.size} records · $completed completed · rating $rating"), fontSize = 12.sp, color = Color.Gray)
                            rows.sortedByDescending { logDateKey(it.raw) }.take(3).forEach { row ->
                                Text("${logDateKey(row.raw)} · ${maintenanceTypeLabel(row.raw.optString("workType").ifBlank { row.title },text)} · ${maintenanceStatusLabel(row.status,text)}", fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                            Text(text("اضغط لعرض سجل الموظف كاملاً","Tap to see the employee's full record"),fontSize=11.sp,color=Blue,modifier=Modifier.padding(top=6.dp))
                        }
                    }
                }
            }
        }
    }
    selectedEmployee?.let { employee ->
        val employeeRows = logs.filter { it.person.ifBlank { text("غير محدد", "Unassigned") } == employee }
            .sortedByDescending { logDateKey(it.raw) }
        val empScrollState = rememberScrollState()
        val empScrollFocus = remember { FocusRequester() }
        val empScrollScope = rememberCoroutineScope()
        LaunchedEffect(Unit) { safeRequestScrollFocus(empScrollFocus) }
        AlertDialog(
            onDismissRequest = { selectedEmployee = null },containerColor=dialogSurface(),
            title = { Text(employee) },
            text = {DialogNoticeHost();
                Column(Modifier.fillMaxWidth().heightIn(max = 480.dp).focusRequester(empScrollFocus).focusable().windowsSmoothScroll(empScrollState, empScrollScope).verticalScroll(empScrollState), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val completed = employeeRows.count { it.status.equals("Completed", true) }
                    val ratings = employeeRows.map { it.raw.optInt("rating", 0) }.filter { it > 0 }
                    Text(text("${employeeRows.size} أعمال · $completed مكتملة${if (ratings.isNotEmpty()) " · التقييم ${String.format("%.1f", ratings.average())}" else ""}", "${employeeRows.size} works · $completed completed${if (ratings.isNotEmpty()) " · average rating ${String.format("%.1f", ratings.average())}" else ""}"), fontSize = 12.sp, color = Color.Gray)
                    employeeRows.forEach { row ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(row.title, fontWeight = FontWeight.Bold)
                                Text("${logDateKey(row.raw)} · ${maintenanceStatusLabel(row.status,text)}", fontSize = 11.sp, color = Color.Gray)
                                val equipment = row.raw.optString("pump", row.raw.optString("assetCode"))
                                if (equipment.isNotBlank()) Text(text("المعدة: $equipment", "Equipment: $equipment"), fontSize = 12.sp)
                                if (row.details.isNotBlank()) Text(row.details, fontSize = 13.sp)
                                val photoUrls = maintenanceImageUrls(row.raw)
                                if (photoUrls.isNotEmpty()) {
                                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                        photoUrls.take(3).forEach { photoUrl ->
                                            RemoteThumb(photoUrl, Modifier.size(54.dp).clip(RoundedCornerShape(9.dp)).clickable { employeePhotoPreview = photoUrl })
                                        }
                                        if (photoUrls.size > 3) Text("+${photoUrls.size - 3}", Modifier.align(Alignment.CenterVertically), fontSize = 11.sp, color = Blue)
                                    }
                                }
                                val score = row.raw.optInt("rating", 0).coerceIn(0, 5)
                                if (score > 0) Text("${"★".repeat(score)}${"☆".repeat(5-score)}", color = Color(0xFFDA9B19))
                                val parts = row.raw.optJSONArray("usedParts")
                                if (parts != null && parts.length() > 0) {
                                    val names = (0 until parts.length()).mapNotNull { i ->
                                        val part = parts.optJSONObject(i)
                                        part?.optString("itemName")?.takeIf { it.isNotBlank() }
                                            ?: part?.optString("name")?.takeIf { it.isNotBlank() }
                                    }
                                    if (names.isNotEmpty()) Text(text("القطع: ${names.joinToString("، ")}", "Parts: ${names.joinToString(", ")}"), fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedEmployee = null }) { Text(text("إغلاق", "Close")) } }
        )
    }
    employeePhotoPreview?.let { photoUrl ->
        PhotoViewerDialog(listOf(photoUrl),0,text){ employeePhotoPreview = null }
    }
}

internal fun maintenanceImageUrls(raw: JSONObject): List<String> {
    val images = raw.optJSONArray("imageUrls")
    val values = if (images != null && images.length() > 0) {
        (0 until images.length()).mapNotNull { images.optString(it).trim().takeIf(String::isNotBlank) }
    } else listOf(raw.optString("imageUrl").trim()).filter(String::isNotBlank)
    return values.distinct().filter { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
}

@Composable
internal fun MaintenanceCalendarCard(
    logs: List<MaintenanceEntry>,
    text: (String, String) -> String,
    onPickDate: (String) -> Unit,
    selectedDate: String = "",
    showHint: Boolean = true
) {
    val selectedMonth = remember(selectedDate) {
        runCatching { java.time.YearMonth.from(java.time.LocalDate.parse(selectedDate)) }.getOrNull()
    }
    var month by remember(selectedDate) { mutableStateOf(selectedMonth ?: java.time.YearMonth.now()) }
    val offset = month.atDay(1).dayOfWeek.value % 7
    val cells = (0 until 42).map { index ->
        val day = index - offset + 1
        if (day in 1..month.lengthOfMonth()) month.atDay(day) else null
    }
    // Mark only dates represented by valid maintenance records currently loaded in the app.
    val counts = remember(logs) {
        logs.mapNotNull { log ->
            runCatching { java.time.LocalDate.parse(logDateKey(log.raw)).toString() }.getOrNull()
        }.groupingBy { it }.eachCount()
    }
    val arabic = text("م", "M") == "م"
    val monthName = if (arabic) listOf("", "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")[month.monthValue] else month.month.name.lowercase().replaceFirstChar { it.uppercase() }
    val weekDays = if (arabic) listOf("ح", "ن", "ث", "ر", "خ", "ج", "س") else listOf("S", "M", "T", "W", "T", "F", "S")
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { month = month.minusMonths(1) }) { Icon(Icons.Default.ChevronRight, null) }
                Text("$monthName ${month.year}", Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                IconButton(onClick = { month = month.plusMonths(1) }) { Icon(Icons.Default.ChevronLeft, null) }
            }
            Row(Modifier.fillMaxWidth()) {
                weekDays.forEach { day -> Text(day, Modifier.weight(1f), fontSize = 10.sp, color = Color.Gray, textAlign = TextAlign.Center) }
            }
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        if (day == null) {
                            Spacer(Modifier.weight(1f).height(42.dp))
                        } else {
                            val key = day.toString()
                            val count = counts[key] ?: 0
                            val selected = selectedDate == key
                            val marked = count > 0
                            Column(
                                Modifier.weight(1f).padding(2.dp).height(42.dp).clip(RoundedCornerShape(10.dp))
                                    .background(when { selected -> TealPrimary; marked -> Teal.copy(alpha = .16f); else -> Color.Transparent })
                                    .clickable { onPickDate(key) }.padding(3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                            ) {
                                Text(day.dayOfMonth.toString(), fontSize = 12.sp, fontWeight = if (marked || selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
                                if (marked) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(4.dp).clip(CircleShape).background(if (selected) Color.White else TealPrimary))
                                        Text(count.toString(), fontSize = 8.sp, lineHeight = 9.sp, color = if (selected) Color.White else TealPrimary, fontWeight = FontWeight.Bold)
                                    }
                                } else Spacer(Modifier.height(9.dp))
                            }
                        }
                    }
                }
            }
            if (showHint) Text(text("الأيام المعلّمة فيها سجلات صيانة؛ اضغط يومًا لعرض سجلاته", "Marked days have maintenance records; tap a day to filter"), fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 5.dp))
            else Text(text("العدد بجانب العلامة يوضح سجلات الصيانة في ذلك اليوم", "The count beside each marker shows records for that day"), fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 5.dp))
        }
    }
}


@Composable internal fun MaintenanceConfigScreen(config:JSONObject,text:(String,String)->String,onDismiss:()->Unit,onSave:(JSONObject)->Unit) {
    val pumpArray=config.optJSONArray("availablePumps")?:JSONArray()
    val typeArray=config.optJSONArray("availableWorkTypes")?:JSONArray()
    var pumps by remember(config){mutableStateOf(optionRowsBi(pumpArray))}
    var types by remember(config){mutableStateOf(optionRowsBi(typeArray))}
    val lockedPumps=remember(config){optionRows(pumpArray).map{it.first}.toSet()}
    val lockedTypes=remember(config){optionRows(typeArray).map{it.first}.toSet()}
    val partArray=config.optJSONArray("pumpPartTypes")?:JSONArray()
    val posArray=config.optJSONArray("pumpPositions")?:JSONArray()
    // 1.0.114: كل القوائم بالعربية والإنجليزية
    fun withEn(rows:List<Pair<String,String>>,arr:JSONArray?):List<OptionRow>{val en=optionRowsBi(arr).associate{it.key to it.en};return rows.map{(k,l)->OptionRow(k,l,en[k]?.takeIf{it.isNotBlank()}?:DefaultPumpOptionEnglish[k].orEmpty())}}
    var partRows by remember(config){mutableStateOf(withEn(configPartTypesRaw(config),partArray))}
    var posRows by remember(config){mutableStateOf(withEn(parseConfigOptionsRaw(config.optJSONArray("pumpPositions")).ifEmpty { DefaultPumpPositions },posArray))}
    val crewArray=config.optJSONArray("crewRoles")
    var crewRows by remember(config){mutableStateOf(configCrewRoles(config).map{OptionRow(it.first,it.second,it.third)})}
    val lockedCrew=remember(config){configCrewRoles(config).map{it.first}.toSet()}
    val lockedParts=remember(config){configPartTypes(config).map{it.first}.toSet()}
    val lockedPos=remember(config){configPositions(config).map{it.first}.toSet()}
    var partLifespanHours by remember(config){mutableStateOf(config.optJSONObject("pumpPartLifespanHours")?.let{JSONObject(it.toString())}?:JSONObject())}
    var alertDays by remember(config){mutableStateOf(configPartAlertDays(config).toString())}
    var expandedPartLifespan by remember(config){mutableStateOf("")}
    var selectedSettings by remember(config){mutableStateOf("")}
    var rig by remember(config){mutableStateOf(config.optString("rigName"))}
    var location by remember(config){mutableStateOf(config.optString("siteLocation"))}
    var rotationAnchorText by remember(config){mutableStateOf(config.optString("rotationAnchor"))}
    val cfgScrollState=rememberScrollState();val cfgScrollFocus=remember{FocusRequester()};val cfgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(cfgScrollFocus)}
    // 1.0.114: نفس نمط سلة المحذوفات — خلفية التطبيق المزخرفة، ورأس متدرّج.
    Box(Modifier.fillMaxSize()) {
        DiamondPatternBackground(dark=isDarkUi(),modifier=Modifier.matchParentSize())
        Column(Modifier.fillMaxSize().padding(horizontal=12.dp, vertical=10.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                val headerShape=RoundedCornerShape(20.dp)
                Row(Modifier.fillMaxWidth().shadow(7.dp,headerShape,ambientColor=TealDeep.copy(alpha=.2f),spotColor=TealDeep.copy(alpha=.3f)).clip(headerShape).background(Brush.linearGradient(listOf(TealDeep,TealMid))).border(1.dp,Color.White.copy(alpha=.3f),headerShape).padding(horizontal=10.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha=.2f)),contentAlignment=Alignment.Center){Icon(SvgIcons.Settings,null,tint=Color.White)}
                    Column(Modifier.weight(1f).padding(horizontal=10.dp)){
                        Text(text("إعدادات الصيانة","Maintenance settings"),fontSize=18.sp,fontWeight=FontWeight.ExtraBold,color=Color.White)
                        Text(text("للأدمن فقط · تُطبّق على جميع المستخدمين","Admins only · applies to every user"),fontSize=11.sp,color=Color.White.copy(alpha=.86f),maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                    IconButton(onClick=onDismiss){Icon(Icons.Default.Close,contentDescription=text("رجوع","Back"),tint=Color.White)}
                    Button(onClick={val anchorOk=rotationAnchorText.isBlank()||runCatching{java.time.LocalDate.parse(rotationAnchorText.trim()).dayOfWeek==java.time.DayOfWeek.SUNDAY}.getOrDefault(false);if(!anchorOk){selectedSettings="rotation";return@Button};val updated=JSONObject(config.toString()).put("rotationAnchor",rotationAnchorText.trim()).put("rigName",rig.trim()).put("siteLocation",location.trim()).put("availableWorkTypes",optionsFromRowsBi(types,typeArray)).put("availablePumps",optionsFromRowsBi(pumps,pumpArray)).put("pumpPartTypes",optionsFromRowsBi(partRows,partArray)).put("pumpPositions",optionsFromRowsBi(posRows,posArray)).put("crewRoles",optionsFromRowsBi(crewRows.filter{it.ar.isNotBlank()},crewArray)).put("partAlertDays",(alertDays.toIntOrNull()?:configPartAlertDays(config)).coerceIn(1,3650)).put("pumpPartLifespanHours",partLifespanHours);onSave(updated)},shape=RoundedCornerShape(13.dp),colors=ButtonDefaults.buttonColors(containerColor=Color.White,contentColor=TealDeep),contentPadding=PaddingValues(horizontal=12.dp,vertical=8.dp)){Icon(Icons.Default.Save,null,modifier=Modifier.size(17.dp));Spacer(Modifier.width(5.dp));Text(text("حفظ","Save"),fontSize=12.sp,fontWeight=FontWeight.Bold)}
                }
                Column(Modifier.weight(1f).fillMaxWidth().focusRequester(cfgScrollFocus).focusable().windowsSmoothScroll(cfgScrollState,cfgScrollScope).verticalScroll(cfgScrollState),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text(text("اضغط على أي قسم لفتح إعداداته. الحفظ متاح دائمًا من الأعلى وتُطبّق التغييرات على جميع المستخدمين.","Tap a section to open it. Save is always available above; changes apply to every user."),fontSize=11.sp,lineHeight=16.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                listOf("site","rotation","types","crew","parts","positions","equipment").forEach { key ->
                    val sectionSubtitle=when(key){
                        "site"->listOf(rig.trim(),location.trim()).filter{it.isNotBlank()}.joinToString(" · ").ifBlank{text("غير محدد","Not set")}
                        "rotation"->text("وصول الشفت A: ${rotationAnchorText.trim().ifBlank{DefaultRotationAnchor}}","Shift A arrival: ${rotationAnchorText.trim().ifBlank{DefaultRotationAnchor}}")
                        "types"->text("${types.size} نوع عمل","${types.size} work types")
                        "crew"->text("${crewRows.size} وظيفة · ${crewRows.joinToString("، "){it.ar}}","${crewRows.size} roles · ${crewRows.joinToString(", "){it.en.ifBlank{it.ar}}}")
                        "parts"->text("${partRows.size} جزء · ساعات العمر والتنبيه","${partRows.size} parts · lifespan and alerts")
                        "positions"->text("${posRows.size} موضع","${posRows.size} positions")
                        else->text("${pumps.size} معدة","${pumps.size} items")
                    }
                    ConfigSection(settingsIcon(key),settingsTitle(key,text),sectionSubtitle,settingsAccent(key),selectedSettings==key,{selectedSettings=if(selectedSettings==key)"" else key}) {
                        when(key) {
                            "site" -> {
                                OutlinedTextField(rig,{rig=it},Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(14.dp),label={Text(text("اسم جهاز الحفر","Rig name"))},textStyle=LocalTextStyle.current.copy(textAlign=TextAlign.Start))
                                OutlinedTextField(location,{location=it},Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(14.dp),label={Text(text("الموقع","Site location"))},textStyle=LocalTextStyle.current.copy(textAlign=TextAlign.Start))
                            }
                            "rotation" -> {
                                Text(text("دورة الهتش: 14 يوم عمل (7 نهار ثم 7 ليل) و14 إجازة، والتبديل كل أحد. اختر تاريخ وصول الشفت A (يوم أحد)؛ B بعده بأسبوع، ثم C، ثم D. حرف كل موظف من «إدارة الحسابات».","Hitch cycle: 14 on (7 days then 7 nights) and 14 off, changing every Sunday. Pick shift A's arrival date (a Sunday); B is a week later, then C, then D. Each employee's letter is set in Accounts."),fontSize=11.sp,color=Muted)
                                val anchorParsed=runCatching{java.time.LocalDate.parse(rotationAnchorText.trim())}.getOrNull()
                                val anchorBad=rotationAnchorText.isNotBlank()&&(anchorParsed==null||anchorParsed.dayOfWeek!=java.time.DayOfWeek.SUNDAY)
                                // 1.0.165: منتقي تاريخ بدل الكتابة — يقبل الأحد فقط: أي يوم يُختار يُضبط على أحد أسبوعه.
                                val anchorCtx=LocalContext.current
                                val anchorShown=anchorParsed?:rotationAnchorOf(null)
                                val anchorIsDefault=rotationAnchorText.isBlank()||rotationAnchorText.trim()==DefaultRotationAnchor
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).border(1.dp,if(anchorBad)Danger else Muted.copy(alpha=.45f),RoundedCornerShape(14.dp)).clickable{
                                    uiTick()
                                    android.app.DatePickerDialog(anchorCtx,{_,y,m,d->
                                        val picked=java.time.LocalDate.of(y,m+1,d)
                                        val sunday=picked.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.SUNDAY))
                                        rotationAnchorText=sunday.toString()
                                        if(sunday!=picked) showAppToast(text("التبديل يكون يوم أحد؛ اختير أحد نفس الأسبوع $sunday","Rotation changes on Sunday; set to that week's Sunday $sunday"))
                                    },anchorShown.year,anchorShown.monthValue-1,anchorShown.dayOfMonth).apply{ datePicker.firstDayOfWeek=java.util.Calendar.SUNDAY }.show()
                                }.padding(horizontal=14.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
                                    Icon(SvgIcons.Calendar,null,tint=if(anchorBad)Danger else TealPrimary,modifier=Modifier.size(20.dp))
                                    Column(Modifier.weight(1f).padding(horizontal=10.dp)){
                                        Text(text("تاريخ وصول الشفت A","Shift A arrival date"),fontSize=11.sp,color=Muted)
                                        Text(if(anchorBad) rotationAnchorText.trim() else text("الأحد $anchorShown","Sunday $anchorShown"),fontSize=15.sp,fontWeight=FontWeight.Bold,color=if(anchorBad)Danger else MaterialTheme.colorScheme.onSurface)
                                    }
                                    if(anchorIsDefault) Text(text("الافتراضي","Default"),fontSize=10.sp,fontWeight=FontWeight.Bold,color=TealPrimary,modifier=Modifier.clip(CircleShape).background(TealPrimary.copy(alpha=.12f)).padding(horizontal=9.dp,vertical=3.dp))
                                    else TextButton(onClick={uiTick();rotationAnchorText=DefaultRotationAnchor},contentPadding=PaddingValues(horizontal=8.dp,vertical=0.dp)){Text(text("الافتراضي","Default"),fontSize=11.sp,color=TealPrimary)}
                                }
                                Text(if(anchorBad)text("التاريخ المحفوظ لا يوافق يوم أحد؛ اختر تاريخًا جديدًا","The saved date isn't a Sunday; pick a new date") else text("الحالة اليوم تُحسب منه لكل الحروف بتوقيت مسقط","Today's status for every letter is computed from it (Muscat time)"),fontSize=11.sp,color=if(anchorBad)Danger else Muted,modifier=Modifier.padding(horizontal=4.dp))
                                if(!anchorBad) RotationCodes.forEach{c->rotationStatus(c,anchorParsed?:rotationAnchorOf(null))?.let{st->
                                    Row(Modifier.fillMaxWidth().padding(vertical=3.dp),verticalAlignment=Alignment.CenterVertically){
                                        Text(c,fontWeight=FontWeight.Black,color=rotationPhaseColor(st.phase),modifier=Modifier.width(22.dp))
                                        Text(rotationPhaseLabel(st.phase),fontSize=12.sp,fontWeight=FontWeight.Bold,color=rotationPhaseColor(st.phase))
                                        Spacer(Modifier.weight(1f))
                                        Text(if(st.phase==RotationPhase.LEAVE)text("العودة ${rotationWhen(st.nextArrival)}","Back ${rotationWhen(st.nextArrival)}") else text("الإجازة ${rotationWhen(st.leaveAt)}","Leave ${rotationWhen(st.leaveAt)}"),fontSize=10.sp,color=Muted)
                                    }
                                }}
                            }
                            "types" -> BilingualOptionEditor(types,lockedTypes,{types=it},text("إضافة نوع عمل","Add work type"),text,Blue)
                            "crew" -> {
                                Text(text("وظائف طاقم المساعدين التي تظهر عند تسجيل عمل الصيانة (مثل رستبوت، فلور، مدستر).","Helper crew roles shown when recording maintenance work (e.g. Roustabout, Floorman, Mud man)."),fontSize=11.sp,lineHeight=16.sp,color=Muted)
                                BilingualOptionEditor(crewRows,lockedCrew,{crewRows=it},text("إضافة وظيفة","Add role"),text,Color(0xFF0D9488))
                            }
                            "parts" -> {
                                Text(text("الترتيب هنا هو ترتيب الصفوف في نموذج تسجيل الصيانة.","Order here matches the rows in maintenance registration."),fontSize=11.sp,color=Muted)
                                BilingualOptionEditor(partRows,lockedParts,{partRows=it},text("إضافة جزء","Add part"),text,Teal)
                                OutlinedTextField(alertDays,{v->alertDays=v.filter(Char::isDigit).take(4)},Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(12.dp),label={Text(text("تنبيه شبكة التسجيل بعد عدد الأيام","Entry-grid alert in days"))},keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(keyboardType=androidx.compose.ui.text.input.KeyboardType.Number))
                                HorizontalDivider(color=Teal.copy(alpha=.16f))
                                Text(text("العمر الافتراضي لكل جزء · بالساعات","Default lifespan per part · hours"),fontWeight=FontWeight.Bold,fontSize=12.sp,color=Teal)
                                Text(text("لا نضع قيمًا مفترضة؛ أدخل الساعات المعتمدة لكل جزء.","No assumed values; enter the approved hours for each part."),fontSize=10.sp,color=Muted)
                                partRows.forEach { (key,label) ->
                                    val expanded=expandedPartLifespan==key
                                    val value=partLifespanHours.optLong(key,0).takeIf{it>0}?.toString().orEmpty()
                                    Card(shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,Teal.copy(alpha=.16f)),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.35f))) {
                                        Column(Modifier.fillMaxWidth().clickable { expandedPartLifespan=if(expanded) "" else key }.padding(horizontal=11.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                            Row(verticalAlignment=Alignment.CenterVertically){Text(label,Modifier.weight(1f),fontWeight=FontWeight.SemiBold,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface);Text(value.takeIf{it.isNotBlank()}?.let{"$it ${text("ساعة","h")}"}?:text("غير محدد","Not set"),fontSize=10.sp,color=if(value.isBlank())Muted else Teal);Icon(if(expanded)Icons.Default.ExpandLess else Icons.Default.ExpandMore,null,tint=Teal)}
                                            if(expanded) OutlinedTextField(value,{input->val next=JSONObject(partLifespanHours.toString());input.filter(Char::isDigit).take(8).toLongOrNull()?.takeIf{it>0L}?.let{next.put(key,it)}?:next.remove(key);partLifespanHours=next},Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(12.dp),label={Text(text("العمر الافتراضي بالساعات","Lifespan in hours"))},placeholder={Text(text("أدخل الساعات","Enter hours"))},keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(keyboardType=androidx.compose.ui.text.input.KeyboardType.Number))
                                        }
                                    }
                                }
                            }
                            "positions" -> BilingualOptionEditor(posRows,lockedPos,{posRows=it},text("إضافة موضع","Add position"),text,Blue)
                            else -> BilingualOptionEditor(pumps,lockedPumps,{pumps=it},text("إضافة معدة","Add equipment"),text,Warning)
                        }
                    }
                }

                }
        }
    }
}

internal fun settingsAccent(key:String):Color=when(key){"site"->Teal;"rotation"->RotationNightColor;"crew"->Color(0xFF0D9488);"types"->Blue;"parts"->Teal;"positions"->Blue;else->Warning}
internal fun settingsIcon(key:String)=when(key){"site"->SvgIcons.Home;"rotation"->SvgIcons.Moon;"crew"->SvgIcons.Users;"types"->SvgIcons.Table;"parts"->SvgIcons.Wrench;"positions"->SvgIcons.Inventory;"equipment"->SvgIcons.Inventory;else->SvgIcons.Wrench}
internal fun settingsTitle(key:String,text:(String,String)->String)=when(key){"site"->text("الموقع","Site");"rotation"->text("دورة الشفتات A–D","Shift rotation A–D");"crew"->text("وظائف طاقم المساعدين","Helper crew roles");"types"->text("أنواع العمل","Work types");"parts"->text("أجزاء المضخة وساعات العمر","Pump parts and lifespan hours");"positions"->text("مواضع الأسطوانات","Cylinder positions");else->text("المعدات والمضخات","Equipment and pumps")}


@Composable internal fun MaintenanceDetailsDialog(entry:MaintenanceEntry,inventory:List<Item>,orders:List<WorkOrder>,text:(String,String)->String,canManage:Boolean,onDismiss:()->Unit,onEdit:(MaintenanceEntry)->Unit,onDelete:(MaintenanceEntry)->Unit,titles:Map<String,String> = emptyMap()){
    val photos=maintenanceImageUrls(entry.raw);val parts=entry.raw.optJSONArray("usedParts")?:JSONArray();val orderIssued=entry.raw.optJSONArray("workOrderIssuedParts")?:JSONArray()
    val storedOrderNo=entry.raw.optString("workOrderNo",entry.raw.optString("work_order_no")).trim()
    val linkedOrder=orders.firstOrNull { it.id==entry.raw.optLong("workOrderId",0L) && it.id>0L } ?: orders.firstOrNull { storedOrderNo.isNotBlank() && it.number.trim()==storedOrderNo }
    val displayOrderNo=displayWorkOrderNumber(entry.raw.optLong("workOrderId",0L).takeIf{it>0L} ?: linkedOrder?.id ?: 0L,storedOrderNo)
    var viewer by remember(entry.raw){mutableStateOf(-1)}
    if(viewer>=0) PhotoViewerDialog(photos,viewer,text){viewer=-1}
    // 1.0.166: نفس إطار نوافذ التفاصيل في كل أقسام الصيانة (رأس مزخرف + ورقة على خلفية المعيّنات + أزرار ثابتة).
    DetailDialogFrame(SvgIcons.Wrench,TealMid,maintenanceTypeLabel(entry.raw.optString("workType").ifBlank { entry.title },text),text("تفاصيل العمل","Work details")+" · "+maintenanceStatusLabel(entry.status,text),onDismiss,
        footer={
            if(canManage){
                OutlinedButton(onClick={onEdit(entry)},shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,TealMid.copy(alpha=.5f))){Icon(SvgIcons.Edit,null,tint=TealMid,modifier=Modifier.size(16.dp));Text(text("تعديل","Edit"),Modifier.padding(start=5.dp),color=TealMid,fontWeight=FontWeight.Bold)}
                TextButton(onClick={onDelete(entry)}){Icon(SvgIcons.Trash,null,tint=Danger,modifier=Modifier.size(16.dp));Text(text("حذف","Delete"),Modifier.padding(start=4.dp),color=Danger)}
            }
            Spacer(Modifier.weight(1f))
            Button(onClick=onDismiss,shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=TealMid)){Text(text("إغلاق","Close"),fontWeight=FontWeight.Bold)}
        }){
        // 1.0.164: الترتيب: ماذا عُمل ← على أي معدة ← من نفّذ (المسؤول أولًا) ← أمر العمل والتقييم ← القطع والصور.
        // نوع العمل والحالة في رأس النافذة فقط (لا تكرار)، وعدد المنفذين في عنوان «فريق العمل».
        var detailNo=1
        Column(Modifier.fillMaxWidth().padding(vertical=6.dp)){
            // 1) تفاصيل العمل — بارزة
            DetailSectionHeader(detailNo++,text("تفاصيل العمل","Work details"),HeadingDetails,SvgIcons.Document)
            Text(entry.details.ifBlank{"—"},Modifier.fillMaxWidth().padding(top=4.dp,bottom=4.dp).clip(RoundedCornerShape(12.dp)).background(HeadingDetails.copy(alpha=.07f)).padding(horizontal=12.dp,vertical=10.dp),fontSize=15.sp,lineHeight=22.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface)
            pumpPartsSummary(entry.raw.optJSONArray("pumpParts")).takeIf(String::isNotBlank)?.let{ pp ->
                Row(Modifier.padding(start=4.dp,bottom=6.dp),verticalAlignment=Alignment.CenterVertically){ Icon(SvgIcons.Inventory,null,tint=HeadingPumpParts,modifier=Modifier.size(14.dp)); Text(text("أجزاء المضخة: ","Pump parts: "),Modifier.padding(start=5.dp),fontSize=12.sp,fontWeight=FontWeight.Bold,color=HeadingPumpParts); Text(pp,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface) }
            }
            HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.5f))
            // 2) المعدة والمكان والوقت
            DetailSectionHeader(detailNo++,text("المعدة","Equipment"),HeadingEquipment,SvgIcons.Excavator)
            Column(Modifier.fillMaxWidth().padding(start=33.dp,top=2.dp,bottom=6.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                Text(entry.raw.optString("pump",entry.raw.optString("assetCode","—")).ifBlank{"—"},fontSize=16.sp,fontWeight=FontWeight.ExtraBold,color=HeadingEquipment)
                entry.raw.optString("siteLocationAtSave").ifBlank { entry.raw.optString("siteLocation",entry.raw.optString("site")) }.takeIf(String::isNotBlank)?.let{ DetailInlineLine(SvgIcons.Home,it,HeadingLocation) }
                DetailInlineLine(SvgIcons.History,formatLocalTimestamp(entry.raw.optString("timestamp",entry.date)),HeadingDate)
            }
            HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.5f))
            // 3) فريق العمل: المسؤول أولًا ثم المساعدون — علامات SVG بدل الأرقام
            val ownerRole=recordJobTitle(entry.raw,entry.raw.optString("employee").ifBlank{entry.person},titles,appEnglish)
            val crewSorted=maintenanceCrewSorted(entry.raw,appEnglish)
            DetailSectionHeader(detailNo++,text("فريق العمل (${maintenanceWorkerCount(entry.raw)})","Work team (${maintenanceWorkerCount(entry.raw)})"),HeadingResponsible,SvgIcons.Users)
            Column(Modifier.fillMaxWidth().padding(start=33.dp,top=2.dp,bottom=6.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                maintenanceResponsibleSorted(entry.person,ownerRole).forEach{ (name,title) -> TeamMemberRow(name,title.ifBlank{text("المسؤول","Responsible")},HeadingResponsible,lead=true) }
                crewSorted.forEach{ m -> TeamMemberRow(m.name,crewRoleLabel(m.role,appEnglish),HeadingCrew,lead=false) }
                RecordShiftTag(entry.raw)
            }
            // 4) أمر العمل والتقييم
            val creator=entry.raw.optString("workOrderCreatedBy").ifBlank { linkedOrder?.raw?.optString("created_by").orEmpty() }.trim()
            val rating=entry.raw.optInt("rating",0).coerceIn(0,5)
            if(displayOrderNo.isNotBlank() || creator.isNotBlank() || rating>0) {
                HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.5f))
                DetailSectionHeader(detailNo++,text("أمر العمل والتقييم","Work order & rating"),HeadingOrderNumber,SvgIcons.Clipboard)
                Column(Modifier.fillMaxWidth().padding(start=33.dp,top=2.dp,bottom=6.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                    if(displayOrderNo.isNotBlank()) { val ctx=LocalContext.current; Row(verticalAlignment=Alignment.CenterVertically){
                        Text(displayOrderNo,Modifier.weight(1f),fontSize=15.sp,fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.onSurface)
                        IconButton(onClick={ val clip=ctx.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager; clip.setPrimaryClip(android.content.ClipData.newPlainText("رقم أمر العمل",displayOrderNo)); Toast.makeText(ctx,text("تم نسخ رقم أمر العمل","Work order number copied"),Toast.LENGTH_SHORT).show() }){ Icon(Icons.Default.ContentCopy,contentDescription=text("نسخ رقم أمر العمل","Copy work order number"),tint=TealPrimary) }
                    } }
                    if(creator.isNotBlank()) DetailInlineLine(SvgIcons.Person,text("أنشأه: ","Created by: ")+creator,HeadingCreator)
                    if(rating>0) Row(verticalAlignment=Alignment.CenterVertically){ Icon(SvgIcons.Star,null,tint=HeadingRating,modifier=Modifier.size(14.dp)); Text("${"★".repeat(rating)}${"☆".repeat(5-rating)}",Modifier.padding(start=6.dp),fontSize=16.sp,color=Warning) }
                }
            }
        }
        // 1.0.166: الصور والقطع أقسام مرقّمة بنفس الشكل بدل عناوين نصية.
        if(photos.isNotEmpty()){HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.5f));DetailSectionHeader(detailNo++,text("صور العمل (${photos.size})","Work photos (${photos.size})"),HeadingPhotos,SvgIcons.Photo);Row(Modifier.fillMaxWidth().padding(start=33.dp).horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){photos.forEachIndexed{index,url->RemoteThumb(url,Modifier.size(96.dp).clip(RoundedCornerShape(12.dp)).clickable{viewer=index},maxPx=320)}}}
        if(entry.raw.has("workOrderId")) {
            DetailInlineLine(SvgIcons.Clipboard,text("سجل مرتبط بأمر العمل $displayOrderNo","Linked to work order $displayOrderNo"),HeadingOrderNumber)
            Text(text("القطع أدناه صُرفت في أمر العمل؛ لم تُخصم مرة ثانية عند إنشاء السجل.","Parts below were issued on the work order and were not deducted again."),fontSize=11.sp,color=Muted)
            for(i in 0 until orderIssued.length()) { val part=orderIssued.optJSONObject(i)?:continue; Text("${part.optString("item_name",part.optString("name_ar"))} × ${part.optInt("quantity",part.optInt("qty",0))}",fontSize=12.sp) }
        }
        HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.5f))
        DetailSectionHeader(detailNo++,text("القطع المستخدمة من المخزون (${parts.length()})","Parts used from inventory (${parts.length()})"),HeadingParts,SvgIcons.Inventory)
        if(parts.length()==0)Text(text("لا توجد قطع مستخدمة","No parts used"),color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=12.sp) else for(i in 0 until parts.length()){val part=parts.optJSONObject(i)?:continue;Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if(isDarkUi()) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFF4F8FC)).padding(8.dp),verticalAlignment=Alignment.CenterVertically){val image=part.optString("imageUrl");if(image.isNotBlank())RemoteThumb(image,Modifier.size(48.dp).clip(RoundedCornerShape(9.dp)),maxPx=200);Column(Modifier.weight(1f).padding(horizontal=8.dp)){Text(part.optString("name_ar",part.optString("name",part.optString("item_name"))),fontWeight=FontWeight.SemiBold);Text(text("من المخزون","From inventory"),fontSize=10.sp,color=Muted)};Text("×${part.optInt("qty",part.optInt("quantity",0))}",fontWeight=FontWeight.Bold,color=Blue)}}
    }
}
@Composable internal fun DetailValue(label:String,value:String,labelColor:Color? = null,icon:androidx.compose.ui.graphics.vector.ImageVector? = null){ FlatDetailRow(label,value,labelColor,icon) }

@Composable internal fun FormSectionCard(title:String,subtitle:String,accent:Color,icon:androidx.compose.ui.graphics.vector.ImageVector,content:@Composable ColumnScope.()->Unit){
    Column(Modifier.fillMaxWidth().padding(top=4.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.width(4.dp).height(28.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(7.dp))
            Icon(icon,null,tint=accent,modifier=Modifier.size(20.dp))
            Column(Modifier.weight(1f).padding(horizontal=8.dp)){
                Text(title,fontWeight=FontWeight.ExtraBold,fontSize=14.sp,color=accent)
                Text(subtitle,fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            GovStarMark(accent,Modifier.size(22.dp))
        }
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(7.dp),content=content)
        Box(Modifier.fillMaxWidth().padding(top=4.dp).height(1.dp).background(Brush.horizontalGradient(listOf(accent.copy(alpha=.45f),accent.copy(alpha=.0f)))))
    }
}


// ---------- Pump parts picker (part x cylinder position) ----------
internal val DefaultPumpPartTypes = listOf("valve_top" to "فالف علوي", "seat_top" to "مقعد فالف علوي", "piston" to "بستم", "liner" to "لاينر", "seat_bottom" to "مقعد فالف سفلي", "valve_bottom" to "فالف سفلي")
internal val DefaultPumpPositions = listOf("left" to "يسار", "center" to "وسط", "right" to "يمين")
// v1.0.109: أسماء إنجليزية للقطع والمواضع الافتراضية فقط؛ الأسماء المخصصة تبقى كما هي
internal val DefaultPumpOptionEnglish = mapOf("valve_top" to "Upper valve", "seat_top" to "Upper valve seat", "piston" to "Piston", "liner" to "Liner", "seat_bottom" to "Lower valve seat", "valve_bottom" to "Lower valve", "left" to "Left", "center" to "Center", "right" to "Right")
internal fun localizePumpOptions(list: List<Pair<String, String>>): List<Pair<String, String>> {
    if (!appEnglish) return list
    val defaults = (DefaultPumpPartTypes + DefaultPumpPositions).toMap()
    return list.map { (k, label) -> val en = DefaultPumpOptionEnglish[k]; if (en != null && (label == defaults[k] || label.isBlank())) k to en else k to label }
}
internal fun configPartTypes(config: JSONObject): List<Pair<String, String>> = applyEnglishNames(localizePumpOptions(configPartTypesRaw(config)),config.optJSONArray("pumpPartTypes"))
internal fun configPartTypesRaw(config: JSONObject): List<Pair<String, String>> {
    val configured=parseConfigOptionsRaw(config.optJSONArray("pumpPartTypes"))
    if(configured.isEmpty()) return DefaultPumpPartTypes
    // Upgrade old saved configurations in-place at runtime without discarding their custom ordering or labels.
    val result=configured.toMutableList()
    listOf("seat_top" to "مقعد فالف علوي", "seat_bottom" to "مقعد فالف سفلي").forEach { seat ->
        if(result.none{it.first==seat.first}) {
            val insertAt=when(seat.first){"seat_top"->(result.indexOfFirst{it.first=="valve_top"}+1).coerceAtLeast(0);else->result.indexOfFirst{it.first=="valve_bottom"}.let{if(it<0)result.size else it}}
            result.add(insertAt,seat)
        }
    }
    return result
}
internal fun configPositions(config: JSONObject): List<Pair<String, String>> = applyEnglishNames(localizePumpOptions(parseConfigOptionsRaw(config.optJSONArray("pumpPositions")).ifEmpty { DefaultPumpPositions }),config.optJSONArray("pumpPositions"))
internal fun configPartAlertDays(config: JSONObject): Int = config.optInt("partAlertDays", 90).coerceIn(1,3650)
internal fun partDaysSince(logs:List<MaintenanceEntry>,pump:String,part:String,position:String,skipTimestamp:String?):Long? {
    var best=0L
    for(entry in logs){val raw=entry.raw;if(raw.optString("pump",raw.optString("assetCode"))!=pump)continue
        if(skipTimestamp!=null&&raw.optString("timestamp")==skipTimestamp)continue
        val arr=raw.optJSONArray("pumpParts")?:continue
        for(i in 0 until arr.length()){val o=arr.optJSONObject(i)?:continue;if(o.optString("part")==part&&o.optString("position")==position){best=maxOf(best,maintenanceTimestampMillis(raw));break}}
    }
    return best.takeIf{it>0L}?.let{((System.currentTimeMillis()-it)/86_400_000L).coerceAtLeast(0L)}
}

/** Only explicit replacement/install events reset component life; ordinary maintenance selections do not. */
internal fun partInstallationMillis(logs: List<MaintenanceEntry>, installations: JSONArray?, pump: String, part: String, position: String): Long? {
    // Replacement events are explicit and take priority: subsequent maintenance mentions
    // must not restart the component's lifespan clock.
    var newestReplacement=0L
    for(entry in logs){
        val raw=entry.raw
        if(raw.optString("pump",raw.optString("assetCode"))!=pump) continue
        val events=raw.optJSONArray("replacedPumpParts") ?: continue
        for(i in 0 until events.length()){
            val event=events.optJSONObject(i) ?: continue
            if(event.optString("part")==part && event.optString("position")==position){
                val at=if(event.has("installedAt")) maintenanceTimestampMillis(JSONObject().put("timestamp",event.opt("installedAt"))) else maintenanceTimestampMillis(raw)
                newestReplacement=maxOf(newestReplacement,at)
            }
        }
    }
    if(installations!=null) for(i in 0 until installations.length()){
        val event=installations.optJSONObject(i)?:continue
        if(event.optString("pump")==pump&&event.optString("part")==part&&event.optString("position")==position){
            val at=maintenanceTimestampMillis(JSONObject().put("timestamp",event.opt("installedAt")))
            newestReplacement=maxOf(newestReplacement,at)
        }
    }
    if(newestReplacement>0L) return newestReplacement

    // For legacy records, use the first dated entry where the component was recorded,
    // as the initial installation baseline (rather than restarting on every inspection).
    var firstRecorded=Long.MAX_VALUE
    for(entry in logs){
        val raw=entry.raw
        if(raw.optString("pump",raw.optString("assetCode"))!=pump) continue
        val arr=raw.optJSONArray("pumpParts") ?: continue
        for(i in 0 until arr.length()){
            val item=arr.optJSONObject(i) ?: continue
            if(item.optString("part")==part && item.optString("position")==position){
                val at=maintenanceTimestampMillis(raw)
                if(at>0L) firstRecorded=minOf(firstRecorded,at)
                break
            }
        }
    }
    return firstRecorded.takeIf{it!=Long.MAX_VALUE && it>0L}
}
internal fun partAgeHours(installedAt: Long?): Long? = installedAt?.let{((System.currentTimeMillis()-it)/3_600_000L).coerceAtLeast(0L)}
internal fun pumpPartsSummary(arr: JSONArray?): String {
    if (arr == null) return ""
    return (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }.joinToString("، ") { "${it.optString("partLabel", it.optString("part"))} (${it.optString("posLabel", it.optString("position"))})" }
}

// المواضع تُعرض كما تُرى المضخة من أمامها: اليسار يسارًا واليمين يمينًا في العربية والإنجليزية.
// صف Compose في RTL يبدأ من اليمين، فنعكس الترتيب هناك؛ مكان واحد للشبكتين.
@Composable internal fun physicalPumpPositions(positions: List<Pair<String, String>>): List<Pair<String, String>> =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) positions.reversed() else positions

@Composable internal fun PumpPartsPicker(
    parts: List<Pair<String, String>>, positions: List<Pair<String, String>>, selected: Set<String>,
    daysSince: (String, String) -> Long?, alertDays: Int, text: (String, String) -> String, onToggle: (String, String) -> Unit
) {
    val shownPositions = physicalPumpPositions(positions)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(66.dp))
            shownPositions.forEach { (_, label) -> Text(label, Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Muted, textAlign = TextAlign.Center, maxLines = 1) }
        }
        parts.forEach { (partKey, partLabel) ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(partLabel, Modifier.width(66.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                shownPositions.forEach { (posKey, _) ->
                    val on = "$partKey|$posKey" in selected
                    val days = daysSince(partKey, posKey)
                    val tone = when { days == null -> Muted; days >= alertDays -> Danger; days * 10 >= alertDays * 8 -> Warning; else -> Teal }
                    Box(Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(13.dp)).background(if (on) Teal else tone.copy(alpha = .08f)).border(1.dp, if (on) Teal else tone.copy(alpha = .30f), RoundedCornerShape(13.dp)).clickable { uiTick(); onToggle(partKey, posKey) },contentAlignment=Alignment.Center) {
                        if (on) Icon(Icons.Default.Check,null,tint=Color.White,modifier=Modifier.size(22.dp)) else Text(if(days==null)"—" else text("${days}ي","${days}d"),fontSize=11.sp,fontWeight=FontWeight.SemiBold,color=tone)
                    }
                }
            }
        }
        Text(text("تسجيل الجزء المستخدم في هذا العمل فقط؛ لا يغيّر تاريخ التركيب.","Select parts used in this job; this does not change installation dates."),fontSize=10.sp,color=Muted)
    }
}

@Composable internal fun PumpPartsMonitoringSection(
    pumps:List<Pair<String,String>>,parts:List<Pair<String,String>>,positions:List<Pair<String,String>>,
    logs:List<MaintenanceEntry>,installations:JSONArray?,lifespanHours:JSONObject,text:(String,String)->String
){
    val shownPositions = physicalPumpPositions(positions)
    var pump by remember(pumps){mutableStateOf(pumps.firstOrNull()?.first.orEmpty())}
    var detail by remember { mutableStateOf<Pair<String,String>?>(null) }
    Card(Modifier.fillMaxWidth().padding(top=8.dp,bottom=12.dp),shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,Teal.copy(alpha=.2f)),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){
        Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){MaintenanceCardHeaderIcon(SvgIcons.Chart,Teal);Column(Modifier.weight(1f).padding(horizontal=8.dp)){Text(text("أجزاء المضخة والعمر الافتراضي","Pump parts and lifespan"),fontWeight=FontWeight.ExtraBold,fontSize=13.sp,color=Teal);Text(text("عرض ومتابعة بالساعات · اضغط الخانة لعرض تفاصيل التركيب","Hours tracking · tap a cell for installation details"),fontSize=9.sp,color=Muted)} }
            SelectChoiceField(text("المعدة / المضخة","Equipment / pump"),pump,pumps,text,onChoose={pump=it})
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.CenterVertically){Text(text("الجزء","Part"),Modifier.width(78.dp),fontSize=9.sp,fontWeight=FontWeight.Bold,color=Muted);shownPositions.forEach{(_,label)->Text(label,Modifier.weight(1f),fontSize=9.sp,fontWeight=FontWeight.Bold,color=Muted,textAlign=TextAlign.Center,maxLines=1)}}
            parts.forEach{(part,label)->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.CenterVertically){
                    Text(label,Modifier.width(78.dp),fontSize=10.sp,fontWeight=FontWeight.SemiBold,maxLines=2,lineHeight=12.sp)
                    shownPositions.forEach{(position,posLabel)->
                        val installed=partInstallationMillis(logs,installations,pump,part,position);val age=partAgeHours(installed);val life=lifespanHours.optLong(part,0L).takeIf{it>0L}
                        val ratio=if(age!=null&&life!=null)age.toDouble()/life.toDouble() else null
                        val color=when{ratio==null->Muted;ratio>=1.0->Danger;ratio>=.8->Warning;else->Teal}
                        Card(Modifier.weight(1f).heightIn(min=48.dp).clickable { detail=part to position },shape=RoundedCornerShape(9.dp),border=BorderStroke(1.dp,color.copy(alpha=.34f)),colors=CardDefaults.cardColors(containerColor=color.copy(alpha=.07f))){
                            Column(Modifier.fillMaxWidth().padding(horizontal=2.dp,vertical=5.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(2.dp)){
                                Text(if(age==null)"—" else if(age==0L)text("<1 س","<1h") else text("${age} س","${age}h"),fontSize=10.sp,fontWeight=FontWeight.Bold,color=color,maxLines=1)
                                Text(when{life==null->text("حدد العمر","Set life");age==null->text("لا تاريخ","No date");age>=life->text("تجاوز","Overdue");age*10>=life*8->text("قارب","Near");else->text("سليم","OK")},fontSize=7.sp,color=color,maxLines=1)
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){
                Text("● ${text("ضمن الحد","Within")}",fontSize=8.sp,color=Teal);Text("● ${text("قارب 80%","Near 80%")}",fontSize=8.sp,color=Warning);Text("● ${text("تجاوز","Over")}",fontSize=8.sp,color=Danger)
            }
            if(parts.any{lifespanHours.optLong(it.first,0L)<=0L}) Text(text("العمر غير المضبوط يبقى بلا تقدير؛ يحدده الأدمن من إعدادات الصيانة بالساعات.","Unset lifespans are not estimated; the admin configures hours in maintenance settings."),fontSize=9.sp,color=Muted)
        }
    }
    detail?.let { (partKey,posKey) ->
        val installed=partInstallationMillis(logs,installations,pump,partKey,posKey)
        val age=partAgeHours(installed)
        val life=lifespanHours.optLong(partKey,0L).takeIf{it>0L}
        val partLabel=parts.firstOrNull{it.first==partKey}?.second?:partKey
        val posLabel=positions.firstOrNull{it.first==posKey}?.second?:posKey
        AlertDialog(onDismissRequest={detail=null},containerColor=dialogSurface(),title={Text("$partLabel · $posLabel",fontWeight=FontWeight.Bold)},
            text={DialogNoticeHost();Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text(text("المعدة: $pump","Equipment: $pump"))
                Text(text("تاريخ التركيب / آخر استبدال: ${installed?.let{formatLocalTimestamp(java.time.Instant.ofEpochMilli(it).toString())}?:text("غير مسجل","Not recorded")}","Installation / replacement date: ${installed?.let{formatLocalTimestamp(java.time.Instant.ofEpochMilli(it).toString())}?:text("Not recorded","Not recorded")}"))
                Text(text("العمر الحالي: ${age?.let{"$it ${text("ساعة","hours")}" }?:text("لا تاريخ","No date")}","Current age: ${age?.let{"$it h"}?:text("No date","No date")}"))
                Text(text("العمر الافتراضي: ${life?.let{"$it ${text("ساعة","hours")}" }?:text("غير محدد","Not set")}","Lifespan: ${life?.let{"$it h"}?:text("Not set","Not set")}"))
                if(age!=null&&life!=null)Text(text("المتبقي: ${(life-age).coerceAtLeast(0)} ساعة · ${((age.toDouble()/life)*100).toInt()}% مستخدم","Remaining: ${(life-age).coerceAtLeast(0)} h · ${((age.toDouble()/life)*100).toInt()}% used"))
                Text(text("يُعاد العداد عند تسجيل استبدال صريح لهذا الجزء والموضع.","The counter resets when an explicit replacement is recorded."))
            }},confirmButton={TextButton(onClick={detail=null}){Text(text("إغلاق","Close"))}})
    }
}

/** 1.0.121: قسم إدخال مسطّح بنمط رسمي — بلا بطاقة داخل بطاقة: عنوان بشريط ولون القسم وأيقونة SVG ونجمة هندسية، ثم الحقول مباشرة، وخط فاصل ملوّن. */
@Composable internal fun MaintenanceFormSection(title:String,subtitle:String,accent:Color,icon:androidx.compose.ui.graphics.vector.ImageVector,content:@Composable ColumnScope.()->Unit){
    Column(Modifier.fillMaxWidth().padding(top=4.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.width(4.dp).height(28.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(7.dp))
            Icon(icon,null,tint=accent,modifier=Modifier.size(20.dp))
            Column(Modifier.weight(1f).padding(horizontal=8.dp)){
                Text(title,fontWeight=FontWeight.ExtraBold,fontSize=14.sp,color=accent)
                Text(subtitle,fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            GovStarMark(accent,Modifier.size(22.dp))
        }
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(7.dp),content=content)
        Box(Modifier.fillMaxWidth().padding(top=4.dp).height(1.dp).background(Brush.horizontalGradient(listOf(accent.copy(alpha=.45f),accent.copy(alpha=.0f)))))
    }
}

/** 1.0.121: نجمة ثمانية هندسية (مربعان متداخلان) — زخرفة رسمية خفيفة في رأس اللوحات. */
@Composable internal fun GovStarMark(color:Color,modifier:Modifier=Modifier){
    Canvas(modifier){
        val c=Offset(size.width/2f,size.height/2f); val r=size.minDimension/2f*.92f; val w=1.3.dp.toPx()
        fun square(rot:Float){
            val pts=(0 until 4).map{i->val ang=Math.toRadians((rot+90.0*i)); Offset(c.x+r*Math.cos(ang).toFloat(),c.y+r*Math.sin(ang).toFloat())}
            for(i in 0 until 4) drawLine(color.copy(alpha=.55f),pts[i],pts[(i+1)%4],w)
        }
        square(0f); square(45f)
        drawCircle(color.copy(alpha=.35f),radius=r*.32f,center=c,style=androidx.compose.ui.graphics.drawscope.Stroke(w))
    }
}

@Composable internal fun MaintenanceDialog(
    text:(String,String)->String, session:Session, inventoryItems:List<Item>, allLogs:List<MaintenanceEntry>, username:String, isAdmin:Boolean,
    employeeOptions:List<String>, pumpOptions:List<Pair<String,String>>, typeOptions:List<Pair<String,String>>, initial:MaintenanceEntry?=null, onDismiss:()->Unit,
    partTypes:List<Pair<String,String>> = DefaultPumpPartTypes, positionOptions:List<Pair<String,String>> = DefaultPumpPositions, partAlertDays:Int=90,
    titleOf:(String)->String = { "" },
    onSaveExtras:(List<HelperPartName>)->Unit, onSave:(JSONObject)->Unit
){
    val ctx=LocalContext.current; val raw=initial?.raw
    val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)}
    var pump by remember(initial){mutableStateOf(raw?.optString("pump",raw.optString("assetCode"))?.takeIf(String::isNotBlank)?:pumpOptions.firstOrNull()?.first.orEmpty())}
    var type by remember(initial){mutableStateOf(raw?.optString("workType")?.takeIf(String::isNotBlank)?:typeOptions.firstOrNull()?.first.orEmpty())}
    var details by remember(initial){mutableStateOf(raw?.optString("workDetails",raw.optString("notes"))?:"")}
    var status by remember(initial){mutableStateOf(raw?.optString("workStatus",raw.optString("status","Completed"))?:"Completed")}
    var employee by remember(initial){mutableStateOf(raw?.optString("employee")?.takeIf(String::isNotBlank)?:username)}
    // 1.0.112: طاقم المساعدين — اسم + وظيفة لكل شخص، وأي موظف يضيفهم.
    var team by remember(initial){mutableStateOf(maintenanceTeam(raw))}
    var crewName by remember{mutableStateOf("")}
    var crewRole by remember{mutableStateOf(appCrewRoles.firstOrNull()?.first?:"roustabout")}
    var rating by remember(initial){mutableIntStateOf((raw?.optInt("rating",0)?:0).coerceIn(0,5))}
    var timestamp by remember(initial){mutableStateOf(raw?.optString("timestamp")?.takeIf(String::isNotBlank)?:Date().toInstant().toString())}
    val existingUrls=remember(initial){
        val a=raw?.optJSONArray("imageUrls")
        if(a!=null) (0 until a.length()).mapNotNull{a.optString(it).takeIf(String::isNotBlank)}
        else listOfNotNull(raw?.optString("imageUrl")?.takeIf(String::isNotBlank))
    }
    var imageLines by remember(initial){mutableStateOf(existingUrls.joinToString("\n"))}
    var imageUrlDraft by remember(initial){mutableStateOf("")}
    var imageUrlError by remember(initial){mutableStateOf("")}
    val uploadScope = rememberCoroutineScope()
    var uploadBusy by remember(initial) { mutableStateOf(false) }
    var uploadStatus by remember(initial) { mutableStateOf("") }
    var cameraCaptureUri by remember(initial) { mutableStateOf<Uri?>(null) }
    suspend fun uploadMaintenanceUris(uris: List<Uri>) {
        if (uris.isEmpty() || uploadBusy) return
        uploadBusy = true
        var uploaded = 0
        var localSaveFailures = 0
        val failures = mutableListOf<String>()
        try {
            // Two concurrent uploads are a good balance for mobile networks; awaitAll keeps pair order.
            uris.chunked(2).forEachIndexed { batchIndex, batch ->
                val firstIndex = batchIndex * 2
                uploadStatus = text(
                    "جارٍ رفع الصور ${firstIndex + 1}–${firstIndex + batch.size} من ${uris.size}…",
                    "Uploading images ${firstIndex + 1}–${firstIndex + batch.size} of ${uris.size}…"
                )
                val results = kotlinx.coroutines.coroutineScope {
                    batch.map { uri ->
                        async {
                        try { Result.success(uploadMaintenanceImageToImgBB(ctx, uri, session)) }
                        catch (e: kotlinx.coroutines.CancellationException) { throw e }
                        catch (e: Exception) { Result.failure(e) }
                    }
                    }.awaitAll()
                }
                results.forEachIndexed { index, result ->
                    val uri = batch[index]
                    result.fold(
                        onSuccess = { url ->
                            if (!ImageCache.saveUploaded(url, ctx, uri)) localSaveFailures++
                            if (imageLines.lines().none { it.trim().equals(url, true) }) {
                                imageLines = (imageLines.lines().map(String::trim).filter(String::isNotBlank) + url).distinct().joinToString("\n")
                            }
                            uploaded++
                        },
                        onFailure = { error ->
                            failures += error.message?.takeIf(String::isNotBlank)
                                ?: text("تعذر رفع الصورة", "Image upload failed")
                        }
                    )
                }
            }
            uploadStatus = when {
                uploaded > 0 && failures.isEmpty() && localSaveFailures == 0 ->
                    text("تم رفع $uploaded صورة وحفظ نسخها على الجهاز", "$uploaded image(s) uploaded and cached on this device")
                uploaded > 0 && failures.isEmpty() ->
                    text("تم رفع الصور، لكن تعذر حفظ بعض النسخ محليًا؛ ستُنزل عند الاتصال.", "Uploaded, but some local copies could not be cached.")
                uploaded > 0 ->
                    text("تم رفع $uploaded صورة؛ فشل ${failures.size}: ${failures.joinToString("؛ ")}",
                        "$uploaded uploaded; ${failures.size} failed: ${failures.joinToString("; ")}")
                else -> text("فشل رفع الصور: ${failures.joinToString("؛ ")}", "Image upload failed: ${failures.joinToString("; ")}")
            }
        } finally { uploadBusy = false }
    }
    val cameraCapture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = cameraCaptureUri
        cameraCaptureUri = null
        if (saved && uri != null) {
            if (Build.VERSION.SDK_INT >= 29) {
                val publish = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                ctx.contentResolver.update(uri, publish, null, null)
            }
            uploadScope.launch { uploadMaintenanceUris(listOf(uri)) }
        } else if (uri != null) { ctx.contentResolver.delete(uri, null, null); uploadStatus = text("أُلغيت الصورة", "Photo capture cancelled") }
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) uploadScope.launch { uploadMaintenanceUris(uris) }
    }
    val maintenanceCameraGate = rememberCameraGate(text)
    fun launchMaintenanceCameraNow() {
        if (uploadBusy) return
        val values = android.content.ContentValues().apply {
            put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "androidplus-maintenance-${System.currentTimeMillis()}.jpg")
            put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= 29) put(android.provider.MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = ctx.contentResolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri == null) {
            uploadStatus = text("تعذر فتح الكاميرا؛ جرّب اختيار صورة من الاستوديو", "Could not open camera; choose a gallery photo instead")
            return
        }
        cameraCaptureUri = uri
        try { cameraCapture.launch(uri) }
        catch (e: Exception) {
            cameraCaptureUri = null
            ctx.contentResolver.delete(uri, null, null)
            uploadStatus = e.localizedMessage ?: text("تعذر فتح الكاميرا", "Could not open camera")
        }
    }
    fun launchMaintenanceCamera() { if (!uploadBusy) maintenanceCameraGate { launchMaintenanceCameraNow() } }
    val previewImageUrls=imageLines.lines().map{it.trim()}.filter{it.startsWith("https://",true)||it.startsWith("http://",true)}.distinct()
    var selectedParts by remember(initial){mutableStateOf((0 until (raw?.optJSONArray("usedParts")?.length()?:0)).mapNotNull { i -> raw?.optJSONArray("usedParts")?.optJSONObject(i)?.let { JSONObject(it.toString()) } })}
    var pumpPartSel by remember(initial){mutableStateOf((0 until (raw?.optJSONArray("pumpParts")?.length()?:0)).mapNotNull{i->raw?.optJSONArray("pumpParts")?.optJSONObject(i)?.let{"${it.optString("part")}|${it.optString("position")}"}}.toSet())}
    val existingReplacementKeys = remember(initial,pump) {
        if (raw?.optString("pump",raw.optString("assetCode")) != pump) emptySet() else buildSet {
            val savedEvents = raw?.optJSONArray("replacedPumpParts") ?: JSONArray()
            for (i in 0 until savedEvents.length()) {
                val event = savedEvents.optJSONObject(i) ?: continue
                val part = event.optString("part")
                val position = event.optString("position")
                if (part.isNotBlank() && position.isNotBlank()) add("$part|$position")
            }
        }
    }
    // Show already-recorded replacements as selected, and allow adding new replacements
    // while editing without silently replacing or deleting the historical events.
    var replacedPumpPartSel by remember(initial,pump){mutableStateOf(existingReplacementKeys)}
    var partsPickerOpen by remember(initial){mutableStateOf(false)}
    var partsQuery by remember(initial){mutableStateOf("")}
    var partsDraft by remember(initial){mutableStateOf(emptyMap<Long,Int>())}
    val previousEquipmentLogs=allLogs.filter { it.raw.optString("pump",it.raw.optString("assetCode"))==pump && it.raw.optString("timestamp")!=raw?.optString("timestamp") }.sortedByDescending { it.raw.optString("timestamp",it.date) }
    var similarHistoryOpen by remember(initial,pump){mutableStateOf(false)}
    var helperOpen by remember{mutableStateOf(false)}
    val uiPrefs=remember{ctx.getSharedPreferences("androidplus_ui",Context.MODE_PRIVATE)}
    var extras by remember(username){mutableStateOf(loadHelperExtras(uiPrefs,username))}
    val dateText=remember(timestamp){formatLocalTimestamp(timestamp)}
    fun chooseDateTime(){
        val cal=calendarForTimestamp(timestamp)
        DatePickerDialog(ctx,{_,year,month,day->
            cal.set(Calendar.YEAR,year);cal.set(Calendar.MONTH,month);cal.set(Calendar.DAY_OF_MONTH,day)
            TimePickerDialog(ctx,{_,hour,minute->cal.set(Calendar.HOUR_OF_DAY,hour);cal.set(Calendar.MINUTE,minute);cal.set(Calendar.SECOND,0);timestamp=cal.time.toInstant().toString()},cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),true).show()
        },cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.get(Calendar.DAY_OF_MONTH)).apply{ datePicker.maxDate=System.currentTimeMillis() }.show()
    }
    fun saveExtraNames(next:List<HelperPartName>){extras=next;saveHelperExtrasLocally(uiPrefs,username,next);onSaveExtras(next)}
    AlertDialog(onDismissRequest=onDismiss,
        modifier=Modifier.widthIn(max=440.dp), shape=RoundedCornerShape(22.dp), containerColor=dialogSurface(), tonalElevation=6.dp,
        title={Row(Modifier.fillMaxWidth().padding(top=3.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(Blue.copy(alpha=.10f)),contentAlignment=Alignment.Center){Icon(SvgIcons.Wrench,null,tint=Blue)};Column(Modifier.weight(1f).padding(horizontal=9.dp)){Text(text(if(initial==null)"تسجيل عمل صيانة" else "تعديل سجل الصيانة",if(initial==null)"Log maintenance" else "Edit maintenance record"),fontWeight=FontWeight.ExtraBold,color=Blue,fontSize=16.sp);Text(text("أدخل التفاصيل الأساسية للعمل","Enter the work details"),fontSize=10.sp,color=Muted)};TextButton(onClick=onDismiss,contentPadding=PaddingValues(horizontal=8.dp,vertical=4.dp)){Text("×",fontSize=22.sp,color=Muted)}}},
        text={DialogNoticeHost();Column(Modifier.fillMaxWidth().heightIn(max=570.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState),verticalArrangement=Arrangement.spacedBy(7.dp)){
            MaintenanceFormSection(text("بيانات العمل","Work details"),text("المعدة والتاريخ والحالة","Equipment, date and status"),HeadingEquipment,Icons.Default.CalendarMonth){
            OutlinedButton(onClick=::chooseDateTime,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)){Icon(Icons.Default.CalendarMonth,null);Spacer(Modifier.width(7.dp));Text(text("التاريخ والوقت: $dateText","Date & time: $dateText"))}
            SelectChoiceField(text("المعدة / المضخة","Equipment / pump"),pump,pumpOptions,text,onChoose={next->if(next!=pump){pump=next;pumpPartSel=emptySet();replacedPumpPartSel=emptySet()}})
            if(initial==null && previousEquipmentLogs.isNotEmpty()) Card(
                modifier=Modifier.fillMaxWidth().clickable { similarHistoryOpen=true },
                colors=CardDefaults.cardColors(containerColor=if(isDarkUi()) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFEAF8F2)),
                shape=RoundedCornerShape(14.dp), border=BorderStroke(1.dp,Teal.copy(alpha=.18f))
            ) { Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
                Icon(Icons.Default.History,null,tint=Teal,modifier=Modifier.size(19.dp));Text(text("سجلات هذه المعدة — تعبئة من عمل سابق","This equipment's records — fill from a past job"),Modifier.weight(1f).padding(horizontal=8.dp),fontSize=12.sp,fontWeight=FontWeight.SemiBold,color=Teal);Text("${previousEquipmentLogs.size}",fontSize=11.sp,fontWeight=FontWeight.Bold,color=Teal)
            } }
            SelectChoiceField(text("نوع العمل","Work type"),type,typeOptions,text,localizeWorkTypes=true,onChoose={type=it})
            // 1.0.100: المشرف يختار الموظف في التسجيل الجديد وفي التعديل؛ الموظف يرى اسمه فقط.
            if(isAdmin&&employeeOptions.isNotEmpty()) SelectStringField(text("الموظف المسؤول","Employee"),employee,(listOf(employee)+employeeOptions).filter{it.isNotBlank()}.distinctBy{it.lowercase(Locale.ROOT)},onChoose={employee=it})
            else if(initial==null) Text(text("الموظف: ","Employee: ")+nameWithTitle(username,jobTitleDisplay(titleOf(username),appEnglish)),fontSize=13.sp)
            else Text(text("الموظف: ","Employee: ")+nameWithTitle(initial.person,jobTitleDisplay(raw?.optString("employeeTitle").orEmpty().ifBlank{titleOf(initial.person)},appEnglish)),fontSize=13.sp)
            if(isAdmin&&employeeOptions.isNotEmpty()) titleOf(employee).takeIf{it.isNotBlank()}?.let{t->Text(text("المسمى الوظيفي: ","Job title: ")+jobTitleDisplay(t,appEnglish),fontSize=11.sp,color=Teal,fontWeight=FontWeight.Bold)}
            Text(text("حالة العمل","Work status"),fontWeight=FontWeight.Bold,color=Muted,fontSize=11.sp);Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(4.dp)){MaintenanceLifecycleChoices.forEach{choice->FilterChip(maintenanceStatusGroup(status)==choice,{uiTick();status=maintenanceRecordStatusValue(choice)},label={Text(maintenanceStatusLabel(choice,text),fontSize=9.sp)})}}
            }
            MaintenanceFormSection(text("طاقم المساعدين","Helper crew"),text("اسم ووظيفة كل من شارك في العمل (اختياري)","Name and role of everyone who helped (optional)"),HeadingCrew,Icons.Default.Groups){
                team.forEachIndexed{ idx, m ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Teal.copy(alpha=.07f)).padding(start=10.dp,end=2.dp,top=2.dp,bottom=2.dp),verticalAlignment=Alignment.CenterVertically){
                        Surface(color=Teal.copy(alpha=.16f),shape=CircleShape){Text(text(crewRoleLabel(m.role,false),crewRoleLabel(m.role,true)),Modifier.padding(horizontal=8.dp,vertical=3.dp),fontSize=10.sp,fontWeight=FontWeight.Bold,color=Teal)}
                        Text(m.name,Modifier.weight(1f).padding(horizontal=8.dp),fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface,maxLines=1,overflow=TextOverflow.Ellipsis)
                        IconButton(onClick={team=team.filterIndexed{i,_->i!=idx}},modifier=Modifier.size(34.dp)){Icon(Icons.Default.Close,text("حذف ${m.name}","Remove ${m.name}"),tint=MaterialTheme.colorScheme.error,modifier=Modifier.size(17.dp))}
                    }
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    appCrewRoles.forEach{(key,ar,en)->
                        val sel=crewRole==key
                        Surface(onClick={crewRole=key},shape=CircleShape,color=if(sel)Teal else Teal.copy(alpha=.08f),border=BorderStroke(1.dp,Teal.copy(alpha=if(sel)1f else .3f))){
                            Text(text(ar,en.ifBlank{ar}),Modifier.padding(horizontal=12.dp,vertical=6.dp),fontSize=12.sp,fontWeight=FontWeight.Bold,color=if(sel)Color.White else Teal)
                        }
                    }
                }
                fun addCrew(){
                    val n=crewName.trim().take(60)
                    if(n.isBlank()) return
                    val known=employeeOptions.firstOrNull{it.equals(n,ignoreCase=true)}
                    team=team+TeamMember(known?:n,crewRole,external=known==null)
                    crewName=""
                }
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    OutlinedTextField(crewName,{crewName=it},Modifier.weight(1f),singleLine=true,shape=RoundedCornerShape(14.dp),
                        label={Text(text("اسم المساعد","Helper name"),fontSize=12.sp)},
                        keyboardOptions=KeyboardOptions(imeAction=ImeAction.Done),keyboardActions=KeyboardActions(onDone={addCrew()}))
                    FilledTonalButton(onClick={addCrew()},enabled=crewName.isNotBlank(),shape=RoundedCornerShape(14.dp)){Icon(Icons.Default.PersonAdd,null,modifier=Modifier.size(18.dp));Spacer(Modifier.width(4.dp));Text(text("إضافة","Add"))}
                }
                val suggestions=remember(crewName,employeeOptions,team){
                    val q=crewName.trim()
                    if(q.isBlank()) emptyList() else employeeOptions.filter{o->o.contains(q,ignoreCase=true)&&!o.equals(q,ignoreCase=true)&&team.none{it.name.equals(o,ignoreCase=true)}}.take(4)
                }
                if(suggestions.isNotEmpty()) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    suggestions.forEach{o->AssistChip(onClick={crewName=o;addCrew()},label={Text(o,fontSize=12.sp)})}
                }
                Text(text("عدد المنفذين: ${1+team.size} (المسؤول + ${team.size} مساعد)","Workers: ${1+team.size} (owner + ${team.size} helpers)"),fontSize=11.sp,fontWeight=FontWeight.Bold,color=Teal)
            }
            MaintenanceFormSection(text("أجزاء المضخة","Pump parts"),text("اختيار أجزاء هذا العمل","Select parts used in this job"),HeadingPumpParts,SvgIcons.Wrench){
                PumpPartsPicker(partTypes,positionOptions,pumpPartSel,{part,pos->partDaysSince(allLogs,pump,part,pos,raw?.optString("timestamp"))},partAlertDays, text){part,pos->
                    val k="$part|$pos";if(k in pumpPartSel){pumpPartSel=pumpPartSel-k;replacedPumpPartSel=replacedPumpPartSel-k}else pumpPartSel=pumpPartSel+k
                }
                Text(text("حدد المواضع التي استُبدلت بقطع جديدة فعليًا؛ اختيار الجزء للعمل وحده لا يصفّر عمره.","Mark positions that were actually replaced with new parts; selecting a part for maintenance alone never resets its age."),fontSize=10.sp,color=Muted)
                val selectedPositions=partTypes.flatMap{(part,label)->positionOptions.mapNotNull{(position,posLabel)->
                    val key="$part|$position";if(key in pumpPartSel) Triple(key,"$label · $posLabel",key in replacedPumpPartSel) else null
                }}
                selectedPositions.forEach{(key,label,checked)->
                    val alreadyRecorded = key in existingReplacementKeys
                    FilterChip(
                        selected=checked,
                        enabled=!alreadyRecorded,
                        onClick={uiTick();replacedPumpPartSel=if(checked)replacedPumpPartSel-key else replacedPumpPartSel+key},
                        label={Text(text(if(alreadyRecorded)"تم تسجيل الاستبدال: $label" else "استبدال: $label",if(alreadyRecorded)"Replacement recorded: $label" else "Replace: $label"),fontSize=10.sp)}
                    )
                }
            }
            MaintenanceFormSection(text("تفاصيل الإصلاح","Repair notes"),text("اكتب ما تم تنفيذه أو ما يحتاج متابعة","Describe work completed or follow-up needed"),HeadingDetails,Icons.Default.Description){
            Row(verticalAlignment=Alignment.CenterVertically){Text(text("الملاحظات الفنية","Technical notes"),Modifier.weight(1f),fontWeight=FontWeight.Bold,color=Teal);TextButton(onClick={helperOpen=true}){Icon(Icons.Default.AutoAwesome,null);Text(text("مساعد أسماء القطع","Part-name helper"),fontSize=10.sp)}}
            OutlinedTextField(details,{details=it},Modifier.fillMaxWidth().heightIn(min=105.dp),minLines=3,label={Text(text("تفاصيل العمل","Work details"))},shape=RoundedCornerShape(16.dp))
            }
            if(raw?.has("workOrderId")==true) {
                MaintenanceFormSection(text("قطع أمر العمل","Work-order parts"),text("سُجلت وصُرفت عبر أمر العمل؛ لا تُخصم مرة أخرى","Already logged and issued by the work order; no second deduction"),HeadingParts,SvgIcons.Inventory){
                    val issued=raw.optJSONArray("workOrderIssuedParts")?:JSONArray()
                    if(issued.length()==0) Text(text("لا توجد قطع مصروفة","No parts issued"),fontSize=12.sp,color=Muted)
                    else for(i in 0 until issued.length()) { val part=issued.optJSONObject(i)?:continue; Text("${part.optString("item_name",part.optString("name_ar"))} × ${part.optInt("quantity",part.optInt("qty",0))}",fontSize=12.sp) }
                }
            } else MaintenanceFormSection(text("القطع المستخدمة","Parts used"),text("تُخصم الكميات المختارة من المخزون عند الحفظ","Selected quantities are deducted from inventory on save"),HeadingParts,SvgIcons.Inventory){
            val selectedPartCount = selectedParts.sumOf { part -> part.optInt("qty", part.optInt("quantity", 0)) }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text("القطع المستخدمة من المخزون", "Parts used from inventory"), Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Blue)
                        Text(selectedPartCount.toString(), fontSize = 12.sp, color = Blue)
                    }
                    OutlinedButton(onClick = {
                        partsDraft = selectedParts.associate { part -> part.optLong("itemId") to part.optInt("qty", part.optInt("quantity", 0)) }
                        partsPickerOpen = true
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(SvgIcons.Plus, null)
                        Text(text("إضافة قطعة من المخزون", "Add inventory part"))
                    }
                    if (selectedParts.isEmpty()) Text(text("لم يتم اختيار قطع بعد", "No parts selected"), color = Muted, fontSize = 12.sp)
                    else selectedParts.forEach { part ->
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(formCardSurface()).padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            val image = part.optString("imageUrl")
                            if (image.isNotBlank()) RemoteThumb(image, Modifier.size(38.dp).clip(RoundedCornerShape(9.dp)))
                            Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                                Text(part.optString("name_ar", part.optString("name")), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text(text("من المخزون · الكمية ${part.optInt("qty", part.optInt("quantity", 0))}", "In stock · qty ${part.optInt("qty", part.optInt("quantity", 0))}"), fontSize = 10.sp, color = Muted)
                            }
                            IconButton(onClick = { selectedParts = selectedParts.filterNot { it.optLong("itemId") == part.optLong("itemId") && it.optString("name_ar") == part.optString("name_ar") } }) {
                                Icon(SvgIcons.Trash, null, tint = Danger)
                            }
                        }
                    }
            }
            }
            MaintenanceFormSection(text("صور العمل · ${previewImageUrls.size}","Work photos · ${previewImageUrls.size}"),text("أضف عدة صور من المعرض أو بالتقاط صور متتابعة؛ أزل أي صورة منفردة","Add multiple gallery photos or take several; remove any photo individually"),HeadingPhotos,Icons.Default.PhotoLibrary){
            Text(text("معرض الصور المرتبط بالسجل", "Images linked to this record"), fontWeight = FontWeight.Bold, color=Blue, fontSize=12.sp)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(
                    value = imageUrlDraft,
                    onValueChange = { imageUrlDraft = it; imageUrlError = "" },
                    modifier = Modifier.weight(1f), singleLine = true,
                    label = { Text("https://example.com/image.jpg") },
                    leadingIcon = { Icon(Icons.Default.Link, null) }
                )
                Button(onClick = {
                    val url = imageUrlDraft.trim()
                    val valid = try { val parsed = java.net.URL(url); parsed.protocol.lowercase() in listOf("http", "https") && parsed.host.isNotBlank() } catch (_: Exception) { false }
                    when {
                        url.isBlank() -> imageUrlError = text("أدخل رابط الصورة أولاً", "Enter an image URL first")
                        !valid -> imageUrlError = text("الرابط غير صالح؛ استخدم http أو https", "Invalid URL; use http or https")
                        previewImageUrls.any { it.equals(url, true) } -> imageUrlError = text("هذا الرابط مضاف مسبقًا", "This URL is already added")
                        else -> { imageLines = (previewImageUrls + url).joinToString("\n"); imageUrlDraft = ""; imageUrlError = "" }
                    }
                }, shape = RoundedCornerShape(13.dp)) {
                    Icon(Icons.Default.AddLink, null)
                    Text(text("إضافة", "Add"))
                }
            }
            if (imageUrlError.isNotBlank()) Text(imageUrlError, color = Danger, fontSize = 11.sp)
            if (previewImageUrls.isNotEmpty()) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                previewImageUrls.forEach { url ->
                    Card(shape = RoundedCornerShape(12.dp)) {
                        Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            RemoteThumb(url, Modifier.size(70.dp).clip(RoundedCornerShape(9.dp)))
                            Text(url, Modifier.width(90.dp), fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            TextButton(onClick = { imageLines = previewImageUrls.filterNot { it.equals(url, true) }.joinToString("\n") }) { Text(text("إزالة", "Remove"), fontSize = 9.sp) }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick={launchMaintenanceCamera()},enabled=!uploadBusy,modifier=Modifier.weight(1f),shape=RoundedCornerShape(13.dp)) {
                    Icon(Icons.Default.PhotoCamera,null); Spacer(Modifier.width(6.dp)); Text(text("التقاط صورة","Take photo"),maxLines=1)
                }
                Button(onClick={imagePicker.launch("image/*")},enabled=!uploadBusy,modifier=Modifier.weight(1f),shape=RoundedCornerShape(13.dp)) {
                    if(uploadBusy){CircularProgressIndicator(Modifier.size(18.dp),strokeWidth=2.dp,color=Color.White);Spacer(Modifier.width(6.dp))}else{Icon(Icons.Default.PhotoLibrary,null);Spacer(Modifier.width(6.dp))}
                    Text(if(uploadBusy)text("جارٍ الرفع…","Uploading…") else text("اختيار صور متعددة","Select multiple photos"),maxLines=1)
                }
            }
            if (uploadStatus.isNotBlank()) Text(uploadStatus, fontSize = 11.sp, color = if (uploadStatus.contains("فشل") || uploadStatus.contains("failed", true)) Danger else Teal)
            }
            MaintenanceFormSection(text("تقييم جودة العمل","Work quality rating"),text("اختر التقييم من نجمة إلى خمس نجوم","Rate this work from one to five stars"),HeadingRating,Icons.Default.Star){
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(2.dp)){Text(text("التقييم","Rating"),Modifier.weight(1f),fontWeight=FontWeight.Bold,color=Warning);(1..5).forEach{n->Box(Modifier.size(34.dp).clickable{rating=n},contentAlignment=Alignment.Center){Text(if(n<=rating)"★" else "☆",fontSize=23.sp,color=Color(0xFFDA9B19))}}}
            }
        }},
        confirmButton={TextButton(onClick={
            val urls=imageLines.lines().map{it.trim()}.filter{it.startsWith("https://",true)||it.startsWith("http://",true)}.distinct()
            if(type.isNotBlank()&&(details.isNotBlank()||pumpPartSel.isNotEmpty())){
                val partsJson=JSONArray()
                partTypes.forEach{(pk,pl)->positionOptions.forEach{(ok,ol)->if("$pk|$ok" in pumpPartSel) partsJson.put(JSONObject().put("part",pk).put("position",ok).put("partLabel",pl).put("posLabel",ol))}}
                val effectiveDetails=details.ifBlank{pumpPartsSummary(partsJson)}
                val images=JSONArray();urls.forEach(images::put)
                val replacementEvents=JSONArray()
                val savedReplacementEvents = if(raw?.optString("pump",raw.optString("assetCode")) == pump) raw?.optJSONArray("replacedPumpParts") ?: JSONArray() else JSONArray()
                for (i in 0 until savedReplacementEvents.length()) {
                    savedReplacementEvents.optJSONObject(i)?.let { replacementEvents.put(JSONObject(it.toString())) }
                }
                partTypes.forEach{(pk,pl)->positionOptions.forEach{(ok,ol)->
                    val key="$pk|$ok"
                    if(key in replacedPumpPartSel && key in pumpPartSel && key !in existingReplacementKeys)
                        replacementEvents.put(JSONObject().put("part",pk).put("position",ok).put("partLabel",pl).put("posLabel",ol).put("installedAt",timestamp).put("recordedBy",username))
                }}
                val out=JSONObject(raw?.toString()?:"{}").put("timestamp",timestamp).put("pump",pump).put("workType",type).put("workStatus",status).put("workDetails",effectiveDetails).put("pumpParts",partsJson).put("replacedPumpParts",replacementEvents).put("employee",if(isAdmin)employee.ifBlank{username} else if(initial==null)username else initial.person).put("team",teamToJson(team)).put("teamCount",1+team.size).put("rating",rating).put("siteLocationAtSave",raw?.optString("siteLocationAtSave")?:"").put("usedParts",JSONArray().also{arr->selectedParts.forEach{arr.put(JSONObject(it.toString()))}}).put("imageUrls",images).put("imageUrl",urls.firstOrNull())
                // 1.0.113: نسخة من المسمى الوظيفي لصاحب السجل وقت الحفظ.
                titleOf(out.optString("employee")).takeIf{it.isNotBlank()}?.let{out.put("employeeTitle",it)}
                // 1.0.138: ختم حرف شفت صاحب السجل وحالته لحظة العمل (نهار/ليل/…) — يبقى للمراجعة مستقبلًا حتى لو تغيّر الحرف.
                if(out.optString("shiftCode").isBlank()){
                    val code=shiftCodeOfUser(appUserShiftCodes,out.optString("employee").ifBlank{username})
                    if(code.isNotBlank()) rotationPhaseAt(code,timestamp)?.let{ph->out.put("shiftCode",code).put("shiftPhase",ph.key)}
                }
                onSave(out)
            }
        },enabled=type.isNotBlank()&&(details.isNotBlank()||pumpPartSel.isNotEmpty())){Text(text("حفظ","Save"))}},dismissButton={TextButton(onClick=onDismiss){Text(text("إلغاء","Cancel"))}})
    // 1.0.153: «السجلات المشابهة» صارت قوالب عملية: كل سجل سابق لهذه المعدة يمكن تعبئة النموذج منه بضغطة
    // (نوع العمل، التفاصيل، أجزاء المضخة، القطع، الطاقم، الحالة) — التاريخ والصور تبقى للعمل الجديد.
    fun fillFrom(prev:JSONObject){
        prev.optString("workType").takeIf(String::isNotBlank)?.let{ type=it }
        details=prev.optString("workDetails",prev.optString("notes"))
        status=prev.optString("workStatus",prev.optString("status","Completed")).ifBlank{"Completed"}
        team=maintenanceTeam(prev)
        pumpPartSel=(0 until (prev.optJSONArray("pumpParts")?.length()?:0)).mapNotNull{i->prev.optJSONArray("pumpParts")?.optJSONObject(i)?.let{"${it.optString("part")}|${it.optString("position")}"}}.toSet()
        selectedParts=(0 until (prev.optJSONArray("usedParts")?.length()?:0)).mapNotNull{i->prev.optJSONArray("usedParts")?.optJSONObject(i)?.let{JSONObject(it.toString())}}
        uiTick(); similarHistoryOpen=false
        showAppToast(text("تمت التعبئة من السجل السابق — راجع القطع والكميات قبل الحفظ","Filled from the previous record — review parts and quantities before saving"))
    }
    val simScrollState=rememberScrollState();val simScrollFocus=remember{FocusRequester()};val simScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(simScrollFocus)}
    if(similarHistoryOpen) AlertDialog(
        onDismissRequest={similarHistoryOpen=false},
        shape=RoundedCornerShape(24.dp),containerColor=dialogSurface(),
        title={Column(verticalArrangement=Arrangement.spacedBy(3.dp)){Text(text("سجلات هذه المعدة","Records for this equipment"),fontWeight=FontWeight.ExtraBold,fontSize=17.sp,color=Teal);Text(text("${previousEquipmentLogs.size} سجلًا، الأحدث أولًا — «تعبئة» تنسخ العمل كقالب","${previousEquipmentLogs.size} records, newest first — “Fill” reuses one as a template"),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}},
        text={DialogNoticeHost();Column(Modifier.fillMaxWidth().heightIn(max=500.dp).focusRequester(simScrollFocus).focusable().windowsSmoothScroll(simScrollState,simScrollScope).verticalScroll(simScrollState)){
            previousEquipmentLogs.forEachIndexed { i, prev ->
                if(i>0) HorizontalDivider(color=Teal.copy(alpha=.12f))
                Row(Modifier.fillMaxWidth().padding(vertical=9.dp),verticalAlignment=Alignment.CenterVertically){
                    Box(Modifier.width(4.dp).height(40.dp).clip(RoundedCornerShape(2.dp)).background(Teal.copy(alpha=.55f)))
                    Column(Modifier.weight(1f).padding(horizontal=9.dp),verticalArrangement=Arrangement.spacedBy(2.dp)){
                        Text(maintenanceTypeLabel(prev.raw.optString("workType").ifBlank { prev.title },text),fontWeight=FontWeight.Bold,fontSize=13.sp,color=MaterialTheme.colorScheme.onSurface)
                        Text("${formatLocalTimestamp(prev.raw.optString("timestamp",prev.date))}  ·  ${prev.person}",fontSize=11.sp,color=Teal)
                        if(prev.details.isNotBlank())Text(prev.details,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=2,overflow=TextOverflow.Ellipsis)
                    }
                    TextButton(onClick={ fillFrom(prev.raw) }){ Icon(SvgIcons.Clipboard,null,tint=Teal,modifier=Modifier.size(16.dp)); Text(text("تعبئة","Fill"),Modifier.padding(start=4.dp),color=Teal,fontWeight=FontWeight.Bold,fontSize=12.sp) }
                }
            }
        }},
        confirmButton={TextButton(onClick={similarHistoryOpen=false}){Text(text("إغلاق","Close"))}}
    )
    if(helperOpen) PartNameHelperDialog(text,inventoryItems,extras,onExtrasChanged=::saveExtraNames,onSelect={name->details=if(details.isBlank())name else details.trimEnd()+"\n"+name;helperOpen=false},onDismiss={helperOpen=false})
    val partsListState=rememberLazyListState();val partsListFocus=remember{FocusRequester()};val partsListScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(partsListFocus)}
    if (partsPickerOpen) AlertDialog(
        onDismissRequest = { partsPickerOpen = false },containerColor=dialogSurface(),
        title = { Text(text("اختيار قطع من المخزون", "Select inventory parts")) },
        text = {DialogNoticeHost();
            Column(Modifier.fillMaxWidth().heightIn(max = 460.dp)) {
                OutlinedTextField(partsQuery, { partsQuery = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(text("ابحث باسم القطعة", "Search parts")) }, leadingIcon = { Icon(SvgIcons.Search, null) })
                LazyColumn(state = partsListState, modifier = Modifier.weight(1f, true).focusRequester(partsListFocus).focusable().windowsSmoothListScroll(partsListState, partsListScope), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(inventoryItems.filter { (partsQuery.isBlank() || it.ar.contains(partsQuery, true) || it.en.contains(partsQuery, true)) && it.qty > 0 }) { item ->
                        val quantity = partsDraft[item.id] ?: 0
                        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (item.image.isNotBlank()) RemoteThumb(item.image, Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)))
                            Column(Modifier.weight(1f).padding(horizontal = 7.dp)) {
                                Text(item.ar, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text(text("المتوفر: ${item.qty}", "Available: ${item.qty}"), fontSize = 10.sp, color = Muted)
                            }
                            IconButton(onClick = { partsDraft = partsDraft + (item.id to (quantity + 1).coerceAtMost(item.qty)) }, enabled = quantity < item.qty) { Icon(Icons.Default.AddCircleOutline, null, tint = Blue) }
                            Text(quantity.toString(), fontWeight = FontWeight.Bold)
                            IconButton(onClick = { partsDraft = partsDraft + (item.id to (quantity - 1).coerceAtLeast(0)) }, enabled = quantity > 0) { Icon(Icons.Default.RemoveCircleOutline, null, tint = Blue) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                selectedParts = inventoryItems.filter { (partsDraft[it.id] ?: 0) > 0 }.map { item ->
                    val quantity = partsDraft[item.id] ?: 0
                    JSONObject().put("itemId", item.id).put("name_ar", item.ar).put("name_en", item.en).put("imageUrl", item.image).put("qty", quantity).put("quantity", quantity)
                }
                partsPickerOpen = false
            }) { Text(text("إضافة المحددة", "Add selected")) }
        },
        dismissButton = { TextButton(onClick = { partsPickerOpen = false }) { Text(text("إلغاء", "Cancel")) } }
    )
}

@Composable internal fun PartNameHelperDialog(text:(String,String)->String,inventory:List<Item>,extras:List<HelperPartName>,onExtrasChanged:(List<HelperPartName>)->Unit,onSelect:(String)->Unit,onDismiss:()->Unit){
    var query by remember{mutableStateOf("")};var lang by remember{mutableStateOf("ar")};var editing by remember{mutableIntStateOf(-1)};var editor by remember{mutableStateOf(false)};var ar by remember{mutableStateOf("")};var en by remember{mutableStateOf("")};var confirmDelete by remember{mutableIntStateOf(-1)}
    val rows=remember(inventory,extras,query,lang){
        val q=query.trim().lowercase(Locale.ROOT)
        val base=inventory.map{HelperPartName(it.ar,it.en)}+extras
        base.filter{(it.ar+" "+it.en).lowercase(Locale.ROOT).contains(q)}.mapNotNull{pair->(if(lang=="en")pair.en.ifBlank{pair.ar}else pair.ar.ifBlank{pair.en}).takeIf{it.isNotBlank()}?.let{pair to it}}
    }
    val helperListState=rememberLazyListState();val helperListFocus=remember{FocusRequester()};val helperListScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(helperListFocus)}
    AlertDialog(onDismissRequest=onDismiss,containerColor=dialogSurface(),title={Text(text("مساعد أسماء القطع","Part-name helper"))},
        text={DialogNoticeHost();Column(Modifier.fillMaxWidth().heightIn(max=520.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text(text("ابحث بالعربية أو الإنجليزية، ثم أضف الاسم لتفاصيل العمل.","Search Arabic or English, then insert a name into the work details."),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){FilterChip(lang=="ar",{lang="ar"},label={Text("العربية")});FilterChip(lang=="en",{lang="en"},label={Text("English")})}
            OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),singleLine=true,label={Text(text("بحث","Search"))},leadingIcon={Icon(SvgIcons.Search,null)})
            OutlinedButton(onClick={editor=true;editing=-1;ar="";en=""},modifier=Modifier.fillMaxWidth()){Icon(SvgIcons.Plus,null);Text(text("إضافة اسم مخصص","Add custom name"))}
            if(editor){Card(colors=CardDefaults.cardColors(containerColor=if(isDarkUi()) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFF2F8FF))){Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){Text(text(if(editing>=0)"تعديل اسم مخصص" else "اسم مخصص جديد",if(editing>=0)"Edit custom name" else "New custom name"),fontWeight=FontWeight.SemiBold);FormField(text("الاسم بالعربية","Arabic name"),ar,{ar=it});FormField(text("الاسم بالإنجليزية","English name"),en,{en=it});Row(horizontalArrangement=Arrangement.End,modifier=Modifier.fillMaxWidth()){TextButton(onClick={editor=false}){Text(text("إلغاء","Cancel"))};TextButton(onClick={
                    if(ar.isNotBlank()||en.isNotBlank()){
                        val duplicate=extras.withIndex().any{it.index!=editing&&it.value.ar.trim().equals(ar.trim(),true)&&it.value.en.trim().equals(en.trim(),true)}
                        if(!duplicate){val next=extras.toMutableList();val item=HelperPartName(ar.trim(),en.trim());if(editing>=0&&editing<next.size)next[editing]=item else next.add(item);onExtrasChanged(next);editor=false;ar="";en=""}
                    }
                },enabled=ar.isNotBlank()||en.isNotBlank()){Text(text(if(editing>=0)"حفظ" else "إضافة",if(editing>=0)"Save" else "Add"))}}}}
            }
            LazyColumn(state = helperListState, modifier = Modifier.weight(1f,true).focusRequester(helperListFocus).focusable().windowsSmoothListScroll(helperListState, helperListScope),verticalArrangement=Arrangement.spacedBy(5.dp)){
                if(rows.isEmpty())item{Text(text("لا توجد أسماء مطابقة","No matching names"),Modifier.padding(16.dp),color=MaterialTheme.colorScheme.onSurfaceVariant)}
                items(rows.size){index->val (pair,display)=rows[index];val extraIndex=extras.indexOf(pair)
                    Card(colors=CardDefaults.cardColors(containerColor=formCardSurface())) { Row(Modifier.fillMaxWidth().padding(horizontal=9.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Text(display,Modifier.weight(1f).clickable{onSelect(display)}.padding(vertical=10.dp),fontWeight=FontWeight.Medium);if(extraIndex>=0){IconButton(onClick={editing=extraIndex;ar=pair.ar;en=pair.en;editor=true}){Icon(SvgIcons.Edit,null)};IconButton(onClick={confirmDelete=extraIndex}){Icon(SvgIcons.Trash,null,tint=Color(0xFFB3261E))}}else IconButton(onClick={onSelect(display)}){Icon(SvgIcons.Plus,null,tint=Blue)}} }
                }
            }
        }},confirmButton={TextButton(onClick=onDismiss){Text(text("إغلاق","Close"))}})
    if(confirmDelete>=0) AlertDialog(onDismissRequest={confirmDelete=-1},containerColor=dialogSurface(),title={Text(text("حذف الاسم؟","Delete this name?"))},text={DialogNoticeHost();Text(text("سيُحذف من قائمة المساعدة لهذا الحساب.","Remove it from this account's helper list."))},confirmButton={TextButton(onClick={val i=confirmDelete;if(i in extras.indices)onExtrasChanged(extras.toMutableList().also{it.removeAt(i)});confirmDelete=-1}){Text(text("حذف","Delete"),color=Color(0xFFB3261E))}},dismissButton={TextButton(onClick={confirmDelete=-1}){Text(text("إلغاء","Cancel"))}})
}

internal fun parseConfigOptions(array:JSONArray?): List<Pair<String,String>> = applyEnglishNames(parseConfigOptionsRaw(array),array)
// 1.0.114: نسخة خام (بالعربية دائمًا) لشاشة إعدادات الصيانة حتى لا تُحفظ الأسماء الإنجليزية مكان العربية.
internal fun parseConfigOptionsRaw(array:JSONArray?): List<Pair<String,String>> = (0 until (array?.length()?:0)).mapNotNull{array?.optJSONObject(it)?.let{o->val value=o.optString("value",o.optString("text"));val label=o.optString("text",value);value.takeIf(String::isNotBlank)?.let{it to label}}}
internal fun loadHelperExtras(prefs:android.content.SharedPreferences,user:String):List<HelperPartName>{
    val local=prefs.getString("partNameHelperExtras:$user",null)
    val encoded=local?:return emptyList()
    return try{val a=JSONArray(encoded);(0 until a.length()).mapNotNull{a.optJSONObject(it)?.let{HelperPartName(it.optString("ar"),it.optString("en"))}}}catch(_:Exception){emptyList()}
}
internal fun saveHelperExtrasLocally(prefs:android.content.SharedPreferences,user:String,items:List<HelperPartName>){val a=JSONArray();items.forEach{a.put(JSONObject().put("ar",it.ar).put("en",it.en))};prefs.edit().putString("partNameHelperExtras:$user",a.toString()).apply()}
internal suspend fun persistHelperExtras(session:Session,items:List<HelperPartName>){
    val response=Api.request("/maintenance",session=session);val data=response.optJSONObject("data")?:JSONObject();val map=data.optJSONObject("partNameHelperExtrasByUser")?:JSONObject();val a=JSONArray();items.forEach{a.put(JSONObject().put("ar",it.ar).put("en",it.en))};map.put(session.username,a);data.put("partNameHelperExtrasByUser",map).put("partNameHelperExtras",a).put("maintenanceTimestamp",System.currentTimeMillis());Api.request("/maintenance","PUT",JSONObject().put("data",data),session)
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable internal fun AssetDialog(text:(String,String)->String,onDismiss:()->Unit,onSave:(JSONObject)->Unit){var name by remember{mutableStateOf("")};var code by remember{mutableStateOf("")};var site by remember{mutableStateOf("")};var notes by remember{mutableStateOf("")};val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)};AlertDialog(onDismissRequest=onDismiss,containerColor=dialogSurface(),title={Text(text("إضافة أصل","Add asset"))},text={DialogNoticeHost();Column(Modifier.fillMaxWidth().heightIn(max=560.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState),verticalArrangement=Arrangement.spacedBy(8.dp)){FormField(text("اسم الأصل","Asset name"),name,{name=it});FormField(text("الرمز","Asset code"),code,{code=it});FormField(text("الموقع","Site"),site,{site=it});FormField(text("ملاحظات","Notes"),notes,{notes=it})}},confirmButton={TextButton(onClick={if(name.isNotBlank()&&code.isNotBlank())onSave(JSONObject().put("name",name).put("asset_code",code).put("site",site).put("notes",notes))}){Text(text("حفظ","Save"))}},dismissButton={TextButton(onClick=onDismiss){Text(text("إلغاء","Cancel"))}})}
