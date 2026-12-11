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

// التقارير: الطباعة، CSV، الصور، المخططات.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

@Composable internal fun MaintenanceReports(summary:JSONObject,orders:List<WorkOrder>,logs:List<MaintenanceEntry>,config:JSONObject,text:(String,String)->String,onShare:(String)->Unit,onExportCsv:(Boolean)->Unit,reporter:String="") {
    var period by remember { mutableStateOf("day") }
    var csvDialog by remember { mutableStateOf(false) }
    var includeLinks by remember { mutableStateOf(true) }
    val today=java.time.LocalDate.now()
    val from=when(period){"week"->today.minusDays(6);"month"->today.withDayOfMonth(1);"all"->java.time.LocalDate.MIN;else->today}
    val visible=logs.filter{try{val d=java.time.LocalDate.parse(logDateKey(it.raw));!d.isBefore(from)&&!d.isAfter(today)}catch(_:Exception){false}}
    val reportText=buildString { append("*${text("تقرير الصيانة","Maintenance report")} · ${text(when(period){"day"->"اليوم";"week"->"الأسبوع";"month"->"الشهر";else->"الكل"},when(period){"day"->"Today";"week"->"Week";"month"->"Month";else->"All time"})}*\n"); append("━━━━━━━━━━━━━━━━\n"); append("${text("جهاز الحفر","Rig")}: ${config.optString("rigName", "—")}\n${text("الموقع","Location")}: ${config.optString("siteLocation", "—")}\n${text("المستخدم","User")}: ${visible.map{it.person}.filter{it.isNotBlank()}.distinct().joinToString().ifBlank{"—"}}\n${text("السجلات","Records")}: ${visible.size}\n\n"); visible.forEachIndexed{i,row->append("${i+1}. ${row.title} · ${row.person.ifBlank{"—"}}\n${formatLocalTimestamp(row.raw.optString("timestamp",row.date))} · ${row.status}\n");val pump=row.raw.optString("pump",row.raw.optString("assetCode"));if(pump.isNotBlank())append("${text("المعدة","Equipment")}: $pump\n");if(row.details.isNotBlank())append("${row.details}\n");val parts=if(row.raw.has("workOrderId"))row.raw.optJSONArray("workOrderIssuedParts") else row.raw.optJSONArray("usedParts");if(parts!=null&&parts.length()>0){append("${text("القطع","Parts")}: ");append((0 until parts.length()).mapNotNull{j->parts.optJSONObject(j)?.let{p->"${p.optString("name_ar",p.optString("name",p.optString("item_name")))} ×${p.optInt("qty",p.optInt("quantity",0))}"}}.joinToString("، "));append("\n")};append("\n")} }
    val totals=summary.optJSONObject("totals")?:JSONObject()
    val tech=summary.optJSONArray("technicians")?:JSONArray()
    val parts=summary.optJSONArray("parts")?:JSONArray()
    val assets=summary.optJSONArray("assets")?:JSONArray()
    val repListState=rememberLazyListState();val repScrollFocus=remember{FocusRequester()};val repScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(repScrollFocus)};LazyColumn(state=repListState,modifier=Modifier.fillMaxSize().focusRequester(repScrollFocus).focusable().windowsSmoothListScroll(repListState,repScrollScope),contentPadding=PaddingValues(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item { Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){MaintenanceCardHeaderIcon(SvgIcons.Chart,Teal,44.dp);Column{Text(text("تقارير الصيانة","Maintenance reports"),fontSize=20.sp,fontWeight=FontWeight.Bold);Text(text("تقرير من السجلات المحمّلة للفترة المحددة","Report generated from loaded records for the selected period"),fontSize=12.sp,color=Muted)}} }
        // 1.0.174: ملخص الأسبوع (للإدارة والمراقبين) — يفتح نفس نافذة إشعار الأحد.
        if(Access.rules.admin||Access.rules.viewer) item {
            OutlinedButton(onClick={ uiTick(); pendingNotificationOpen.value=NotificationOpenRequest("summary",0L,""); notificationOpenTick.intValue++ },Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,SummaryAccent.copy(alpha=.5f))){
                Icon(SvgIcons.Chart,null,tint=SummaryAccent,modifier=Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                Text(text("ملخص الأسبوع","Weekly summary"),Modifier.weight(1f),fontWeight=FontWeight.Bold,color=SummaryAccent)
                Text(text("آخر 7 أيام","Last 7 days"),fontSize=11.sp,color=Muted)
            }
        }
        // 1.0.156: التقرير الاحترافي PDF أولًا (الأكثر فائدة للإدارة).
        // 1.0.172: تحميل التقارير ومشاركتها حسب صلاحية الحساب (المراقب بلا الصلاحية يرى الملخص فقط).
        val canReport = Access.rules.permReports
        if (canReport) item { ProReportCard(logs,orders,config,text,reporter) }
        if (canReport) item { Card(shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFEAF8EF)),border=BorderStroke(1.dp,Success.copy(alpha=.25f))){Column(Modifier.fillMaxWidth().padding(15.dp)){Text(text("مشاركة التقرير","Share report"),fontWeight=FontWeight.Bold,color=Ink);Text(text("يعرض معاينة التقرير الفعلي؛ المشاركة تفتح خيارات Android ومنها واتساب إذا كان مثبتاً.","Preview the real report; Android sharing offers WhatsApp if installed."),fontSize=11.sp,color=Muted,modifier=Modifier.padding(top=3.dp));Button(onClick={onShare(reportText)},modifier=Modifier.fillMaxWidth().padding(top=8.dp),colors=ButtonDefaults.buttonColors(containerColor=Success)){Icon(SvgIcons.Share,null);Text(text("مشاركة عبر التطبيقات","Share via apps"),modifier=Modifier.padding(start=7.dp))}}} }
        if (canReport) item { SettingsAction(SvgIcons.Download,text("تصدير سجلات الصيانة CSV","Export maintenance CSV"),text("يحفظ السجلات المحمّلة؛ روابط الصور اختيارية.","Exports loaded records; image links are optional."),Teal){csvDialog=true} }
        // 1.0.166: الفترة ← معاينة منسقة ← المؤشرات ← الفنيون ← القطع ← الأصول؛ كل قسم مسطح بلونه وأيقونته.
        item { ReportPeriodSelector(period,text){ period=it } }
        item { ReportPreviewSheet(visible,config,text) }
        item {
            val partsTotal=(0 until parts.length()).sumOf{ parts.optJSONObject(it)?.optInt("quantity",0)?:0 }
            val stats=listOf(
                Triple(text("سجلات الفترة","Period records"),visible.size.toString(),Blue) to SvgIcons.Document,
                Triple(text("أوامر العمل","Work orders"),totals.optString("total",orders.size.toString()),Cyan) to SvgIcons.Clipboard,
                Triple(text("مفتوحة","Open"),totals.optString("open",orders.count{it.status!="closed"}.toString()),Warning) to SvgIcons.Clock,
                Triple(text("مغلقة","Closed"),totals.optString("closed",orders.count{it.status=="closed"}.toString()),Success) to SvgIcons.Check,
                Triple(text("عاجلة","Urgent"),totals.optString("urgent","0"),Danger) to SvgIcons.Bell,
                Triple(text("قطع مصروفة","Parts issued"),partsTotal.toString(),HeadingParts) to SvgIcons.Inventory)
            ReportSection(text("ملخص الصيانة وأوامر العمل","Maintenance & work-order summary"),SvgIcons.Chart,TealPrimary){
                stats.chunked(3).forEach{ row -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){ row.forEach{ (t,ic)-> ReportStat(t.first,t.second,t.third,Modifier.weight(1f),ic) } } }
            }
        }
        item {
            val rows=(0 until tech.length()).mapNotNull{ tech.optJSONObject(it) }
            val top=rows.maxOfOrNull{ it.optInt("total",0) }?.coerceAtLeast(1)?:1
            ReportSection(text("أفضل الفنيين","Top technicians"),SvgIcons.Users,HeadingResponsible,"${rows.size}"){
                if(rows.isEmpty()) ReportEmptyLine(text("لا توجد بيانات كافية","No data yet"))
                rows.forEachIndexed{ i,x -> ReportRankRow(i+1,x.optString("assigned_to").ifBlank{"—"},text("${x.optInt("closed")}/${x.optInt("total")} مغلق","${x.optInt("closed")}/${x.optInt("total")} closed"),x.optInt("total",0).toFloat()/top,HeadingResponsible,first=i==0,done=if(x.optInt("total")>0) x.optInt("closed").toFloat()/x.optInt("total") else 0f) }
            }
        }
        item {
            val rows=(0 until parts.length()).mapNotNull{ parts.optJSONObject(it) }
            val top=rows.maxOfOrNull{ it.optInt("quantity",0) }?.coerceAtLeast(1)?:1
            ReportSection(text("قطع الغيار المصروفة","Parts issued"),SvgIcons.Inventory,HeadingParts,"${rows.size}"){
                if(rows.isEmpty()) ReportEmptyLine(text("لا توجد بيانات","No data"))
                rows.forEachIndexed{ i,x -> ReportRankRow(i+1,x.optString("item_name").ifBlank{"—"},"× ${x.optInt("quantity")}",x.optInt("quantity",0).toFloat()/top,HeadingParts,first=i==0) }
            }
        }
        item {
            val rows=(0 until assets.length()).mapNotNull{ assets.optJSONObject(it) }
            val top=rows.maxOfOrNull{ it.optInt("total",0) }?.coerceAtLeast(1)?:1
            ReportSection(text("الأصول الأكثر ارتباطًا بأوامر العمل","Assets with most work orders"),SvgIcons.Excavator,HeadingEquipment,"${rows.size}"){
                if(rows.isEmpty()) ReportEmptyLine(text("لا توجد بيانات","No data"))
                rows.forEachIndexed{ i,x -> ReportRankRow(i+1,x.optString("asset_code").ifBlank{"—"},text("${x.optInt("total")} أمر","${x.optInt("total")} orders"),x.optInt("total",0).toFloat()/top,HeadingEquipment,first=i==0) }
            }
        }
        item { Row(Modifier.fillMaxWidth().padding(bottom=8.dp),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){ Icon(SvgIcons.Database,null,tint=Muted,modifier=Modifier.size(13.dp)); Text(text("سجلات الصيانة المحمّلة: ${logs.size}","Loaded maintenance records: ${logs.size}"),Modifier.padding(start=5.dp),fontSize=11.sp,color=Muted) } }
    }
    if(csvDialog) AlertDialog(onDismissRequest={csvDialog=false},containerColor=dialogSurface(),title={Text(text("تصدير سجلات الصيانة","Export maintenance records"),fontWeight=FontWeight.Bold)},text={DialogNoticeHost();Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(text("إضافة روابط الصور","Include image links"),fontWeight=FontWeight.SemiBold);Text(text("الملف يتضمن السجلات المحمّلة فقط.","Includes only loaded records."),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Switch(includeLinks,{includeLinks=it})}},confirmButton={Button(onClick={csvDialog=false;onExportCsv(includeLinks)}){Text(text("حفظ CSV","Save CSV"))}},dismissButton={TextButton(onClick={csvDialog=false}){Text(text("إلغاء","Cancel"))}})

}
// 1.0.166: مؤشر مسطح: أيقونة SVG في مربع بلون المؤشر + الرقم بلونه + العنوان — نفس الشكل في كل الشاشات.
@Composable internal fun ReportStat(label:String,value:String,color:Color,modifier:Modifier=Modifier,icon:ImageVector=SvgIcons.Chart){
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(color.copy(alpha=.08f)).border(1.dp,color.copy(alpha=.20f),RoundedCornerShape(16.dp)).padding(horizontal=10.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
        Box(Modifier.size(28.dp).clip(RoundedCornerShape(9.dp)).background(color.copy(alpha=.15f)),contentAlignment=Alignment.Center){ Icon(icon,null,tint=color,modifier=Modifier.size(16.dp)) }
        Text(value,fontWeight=FontWeight.ExtraBold,fontSize=22.sp,color=color,maxLines=1)
        Text(label,fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=2,lineHeight=14.sp)
    }
}

/** قسم تقرير مسطح: ورقة واحدة بحد بلون القسم، رأس بأيقونة SVG وعنوان وعدّاد. */
@Composable internal fun ReportSection(title:String,icon:ImageVector,color:Color,count:String="",content:@Composable ColumnScope.()->Unit){
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surface.copy(alpha=.97f)).border(1.dp,color.copy(alpha=.20f),RoundedCornerShape(20.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(color),contentAlignment=Alignment.Center){ Icon(icon,null,tint=Color.White,modifier=Modifier.size(19.dp)) }
            Text(title,Modifier.weight(1f).padding(horizontal=10.dp),fontSize=15.sp,fontWeight=FontWeight.ExtraBold,color=color,maxLines=2,overflow=TextOverflow.Ellipsis)
            if(count.isNotBlank()) Text(count,Modifier.clip(CircleShape).background(color.copy(alpha=.12f)).padding(horizontal=10.dp,vertical=3.dp),fontSize=12.sp,fontWeight=FontWeight.ExtraBold,color=color)
        }
        HorizontalDivider(color=color.copy(alpha=.14f))
        content()
    }
}
@Composable internal fun ReportEmptyLine(message:String){
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.45f)).padding(11.dp),verticalAlignment=Alignment.CenterVertically){ Icon(SvgIcons.Info,null,tint=Muted,modifier=Modifier.size(16.dp)); Text(message,Modifier.padding(start=8.dp),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant) }
}
/** صف ترتيب: رقم في دائرة + الاسم + القيمة، وتحته شريط نسبي (ونسبة الإغلاق للفنيين). */
@Composable internal fun ReportRankRow(rank:Int,label:String,value:String,fraction:Float,color:Color,first:Boolean=false,done:Float=-1f){
    if(!first) HorizontalDivider(color=color.copy(alpha=.08f))
    Column(Modifier.fillMaxWidth().padding(vertical=5.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.size(24.dp).clip(CircleShape).background(if(rank==1) color else color.copy(alpha=.13f)),contentAlignment=Alignment.Center){ Text("$rank",fontSize=11.sp,fontWeight=FontWeight.ExtraBold,color=if(rank==1) Color.White else color) }
            Text(label,Modifier.weight(1f).padding(horizontal=9.dp),fontSize=14.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface,maxLines=1,overflow=TextOverflow.Ellipsis)
            Text(value,fontSize=13.sp,fontWeight=FontWeight.ExtraBold,color=color)
        }
        Box(Modifier.padding(start=33.dp).fillMaxWidth().height(5.dp).clip(CircleShape).background(color.copy(alpha=.10f))){
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0f,1f)).fillMaxHeight().clip(CircleShape).background(color.copy(alpha=.45f)))
            if(done>=0f) Box(Modifier.fillMaxWidth((fraction*done).coerceIn(0f,1f)).fillMaxHeight().clip(CircleShape).background(color))
        }
    }
}
/** اختيار الفترة: شريط مقسّم بأيقونة لكل فترة. */
@Composable internal fun ReportPeriodSelector(period:String,text:(String,String)->String,onPick:(String)->Unit){
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surface.copy(alpha=.95f)).border(1.dp,TealPrimary.copy(alpha=.18f),RoundedCornerShape(16.dp)).padding(4.dp),horizontalArrangement=Arrangement.spacedBy(4.dp)){
        listOf(Triple("day",text("اليوم","Today"),SvgIcons.Sun),Triple("week",text("الأسبوع","Week"),SvgIcons.Calendar),Triple("month",text("الشهر","Month"),SvgIcons.Calendar),Triple("all",text("الكل","All"),SvgIcons.Database)).forEach{ (key,label,ic) ->
            val on=period==key
            Row(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if(on) TealPrimary else Color.Transparent).clickable{ uiTick(); onPick(key) }.padding(vertical=9.dp),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){
                Icon(ic,null,tint=if(on) Color.White else TealPrimary,modifier=Modifier.size(14.dp))
                Text(label,Modifier.padding(start=4.dp),fontSize=12.sp,fontWeight=if(on) FontWeight.Bold else FontWeight.Medium,color=if(on) Color.White else MaterialTheme.colorScheme.onSurface,maxLines=1)
            }
        }
    }
}
/** معاينة التقرير منسقة (نفس محتوى نص المشاركة): بيانات الموقع ثم السجلات بأيقونات وألوان النوع والحالة. */
@Composable internal fun ReportPreviewSheet(visible:List<MaintenanceEntry>,config:JSONObject,text:(String,String)->String){
    ReportSection(text("معاينة التقرير","Report preview"),SvgIcons.Document,HeadingDetails,"${visible.size}"){
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(HeadingDetails.copy(alpha=.06f)).padding(10.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
            DetailInlineLine(SvgIcons.Excavator,text("جهاز الحفر: ","Rig: ")+config.optString("rigName").ifBlank{"—"},HeadingEquipment)
            DetailInlineLine(SvgIcons.Home,text("الموقع: ","Location: ")+config.optString("siteLocation").ifBlank{"—"},HeadingLocation)
            DetailInlineLine(SvgIcons.Users,text("المنفذون: ","People: ")+visible.map{it.person}.filter{it.isNotBlank()}.distinct().joinToString("، ").ifBlank{"—"},HeadingResponsible)
        }
        if(visible.isEmpty()) ReportEmptyLine(text("لا توجد سجلات في هذه الفترة","No records in this period"))
        visible.forEachIndexed{ i,row ->
            if(i>0) HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.5f))
            val type=row.raw.optString("workType").ifBlank{row.title}
            val typeColor=maintenanceTypeColor(type)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(vertical=4.dp)){
                Box(Modifier.width(4.dp).fillMaxHeight().clip(CircleShape).background(typeColor))
                Column(Modifier.weight(1f).padding(start=10.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Text("${i+1}. "+maintenanceTypeLabel(type,text),Modifier.weight(1f),fontSize=15.sp,fontWeight=FontWeight.ExtraBold,color=typeColor,maxLines=1,overflow=TextOverflow.Ellipsis)
                        val sc=orderStatusColor(row.status)
                        Text(maintenanceStatusLabel(row.status,text),Modifier.clip(CircleShape).background(sc.copy(alpha=.12f)).padding(horizontal=9.dp,vertical=2.dp),fontSize=11.sp,fontWeight=FontWeight.Bold,color=sc)
                    }
                    if(row.person.isNotBlank()) DetailInlineLine(SvgIcons.Person,row.person,HeadingResponsible)
                    DetailInlineLine(SvgIcons.Clock,formatLocalTimestamp(row.raw.optString("timestamp",row.date)),HeadingDate)
                    row.raw.optString("pump",row.raw.optString("assetCode")).takeIf(String::isNotBlank)?.let{ DetailInlineLine(SvgIcons.Excavator,it,HeadingEquipment) }
                    if(row.details.isNotBlank()) Text(row.details,fontSize=13.sp,lineHeight=19.sp,color=MaterialTheme.colorScheme.onSurface,maxLines=3,overflow=TextOverflow.Ellipsis)
                    val used=if(row.raw.has("workOrderId")) row.raw.optJSONArray("workOrderIssuedParts") else row.raw.optJSONArray("usedParts")
                    if(used!=null&&used.length()>0) DetailInlineLine(SvgIcons.Inventory,(0 until used.length()).mapNotNull{j->used.optJSONObject(j)?.let{p->"${p.optString("name_ar",p.optString("name",p.optString("item_name")))} ×${p.optInt("qty",p.optInt("quantity",0))}"}}.joinToString("، "),HeadingParts)
                }
            }
        }
    }
}

@Composable
internal fun BarChart(labels: List<String>, values: List<Int>, color: Color) {
    Column(Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Canvas(Modifier.fillMaxWidth().height(105.dp)) {
            if (values.isEmpty()) return@Canvas
            val maxValue = (values.maxOrNull() ?: 0).coerceAtLeast(1)
            val slot = size.width / values.size
            val barWidth = slot * .48f
            values.forEachIndexed { index, value ->
                val barHeight = size.height * .88f * (value.toFloat() / maxValue)
                val left = slot * index + (slot - barWidth) / 2
                drawRoundRect(color.copy(alpha = .14f), topLeft = androidx.compose.ui.geometry.Offset(left, 0f), size = androidx.compose.ui.geometry.Size(barWidth, size.height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f))
                drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(left, size.height - barHeight), size = androidx.compose.ui.geometry.Size(barWidth, barHeight.coerceAtLeast(3f)), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f))
            }
        }
        Row(Modifier.fillMaxWidth()) {
            labels.forEachIndexed { index, label ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(values.getOrNull(index)?.toString() ?: "0", fontSize = 9.sp, color = color, fontWeight = FontWeight.Bold)
                    Text(label.take(3), fontSize = 9.sp, color = Color.Gray)
                }
            }
        }
    }
}

/** Report order: RED (0-1) first, then YELLOW (2-3), then GREEN (4+); inside each group by quantity ascending, then name. */
internal fun inventoryStockGroup(qty:Int):Int = when { qty<=1 -> 0; qty<=3 -> 1; else -> 2 }
internal fun sortInventoryForReport(items:List<Item>):List<Item> =
    items.sortedWith(compareBy<Item>({inventoryStockGroup(it.qty)},{it.qty},{it.ar.ifBlank{it.en}.lowercase()}))

/** Shrinks the text size until it fits maxWidth (down to minSize), then trims with an ellipsis if still too wide. */
internal fun fitReportText(paint:android.graphics.Paint,text:String,maxWidth:Float,maxSize:Float,minSize:Float):String {
    var size=maxSize;paint.textSize=size
    while(paint.measureText(text)>maxWidth&&size>minSize){size-=1f;paint.textSize=size}
    if(paint.measureText(text)<=maxWidth) return text
    var t=text
    while(t.length>1&&paint.measureText("$t…")>maxWidth) t=t.dropLast(1)
    return "$t…"
}

internal fun inventoryShareReport(rows:List<Item>,user:String,english:Boolean):String {
    val sortedRows=sortInventoryForReport(rows);val red=sortedRows.filter{it.qty<=1};val yellow=sortedRows.filter{it.qty in 2..3};val green=sortedRows.filter{it.qty>=4}
    val totalQty=rows.sumOf{it.qty};val now=java.text.SimpleDateFormat(if(english)"yyyy-MM-dd HH:mm" else "yyyy/MM/dd HH:mm",if(english)Locale.US else Locale("ar")).format(Date())
    fun list(title:String,items:List<Item>)=buildString { append("\n$title (${items.size})\n");items.forEach{append("- ${if(english)it.en.ifBlank{it.ar} else it.ar.ifBlank{it.en}}: ${it.qty}\n")} }
    return buildString { append("${if(english)"Mud Pump Inventory" else "مخزون مضخة الطين"}\n");append("${if(english)"Employee" else "الموظف"}: $user\n${if(english)"Date" else "التاريخ"}: $now\n\n");append("${if(english)"Summary" else "ملخص المخزون"}\n${if(english)"Total items" else "إجمالي الأصناف"}: ${rows.size}\n${if(english)"Total quantity" else "إجمالي الكمية"}: $totalQty\n${if(english)"Red (0–1)" else "أحمر (0–1)"}: ${red.size}\n${if(english)"Yellow (2–3)" else "أصفر (2–3)"}: ${yellow.size}\n${if(english)"Green (4+)" else "أخضر (4+)"}: ${green.size}\n");append(list(if(english)"Red (0–1)" else "أحمر (0–1)",red));append(list(if(english)"Yellow (2–3)" else "أصفر (2–3)",yellow));append(list(if(english)"Green (4+)" else "أخضر (4+)",green));append("\n${if(english)"Sent from AndroidPlus" else "تم الإرسال من النظام المتكامل-مخزن وصيانة"}") }
}

internal fun inventoryBackupJson(items:List<Item>):JSONObject = JSONObject().put("format","AndroidPlus inventory backup").put("createdAt",System.currentTimeMillis()).put("inventory",JSONArray().apply {
    items.forEach { item -> put(JSONObject().put("id",item.id).put("name_ar",item.ar).put("name_en",item.en).put("barcode",item.barcode).put("qty",item.qty).put("minimum_quantity",item.min).put("imageUrl",item.image)) }
})
internal fun writeScopedDownload(context:Context,filename:String,mime:String,writer:(java.io.OutputStream)->Unit):String {
    if(Build.VERSION.SDK_INT>=29) {
        val values=ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME,filename)
            put(MediaStore.MediaColumns.MIME_TYPE,mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.MediaColumns.IS_PENDING,1)
        }
        val uri=context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values) ?: throw IllegalStateException(tr("تعذر إنشاء الملف في التنزيلات","Couldn't create the file in Downloads"))
        try {
            context.contentResolver.openOutputStream(uri,"w")?.use(writer) ?: throw IllegalStateException(tr("تعذر فتح الملف للكتابة","Couldn't open the file for writing"))
            val publish=ContentValues().apply{put(MediaStore.MediaColumns.IS_PENDING,0)}
            if(context.contentResolver.update(uri,publish,null,null)<=0) throw IllegalStateException(tr("تعذر إظهار الملف في التنزيلات","Couldn't publish the file in Downloads"))
            return "Downloads/$filename"
        } catch(e:Exception) { context.contentResolver.delete(uri,null,null); throw e }
    }
    val dir=context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: File(context.filesDir,"Downloads")
    if(!dir.exists()&&!dir.mkdirs()) throw IllegalStateException(tr("تعذر إنشاء مساحة تنزيلات التطبيق","Couldn't create the app downloads folder"))
    val file=File(dir,filename)
    try { file.outputStream().use(writer) } catch(e:Exception) { file.delete(); throw e }
    return file.absolutePath
}
internal fun saveJsonBackup(context:Context,filename:String,content:String):String { val path=writeScopedDownload(context,filename,"application/json"){ out -> out.writer(Charsets.UTF_8).use{it.write(content)} };AppDownloadNotices.saved(context,"تم حفظ النسخة الاحتياطية","$filename");return path }

internal fun csvEscape(value:String)= "\""+value.replace("\"","\"\"")+"\""
internal fun inventoryCsv(rows:List<Item>,english:Boolean,includeImageLinks:Boolean=true):String = buildString {
    appendLine(if(english) (if(includeImageLinks)"id,name_ar,name_en,barcode,quantity,min_quantity,image_url" else "id,name_ar,name_en,barcode,quantity,min_quantity") else (if(includeImageLinks)"id,الاسم_العربي,الاسم_الإنجليزي,الباركود,الكمية,الحد_الأدنى,رابط_الصورة" else "id,الاسم_العربي,الاسم_الإنجليزي,الباركود,الكمية,الحد_الأدنى"))
    rows.forEach { row ->
        val fields=mutableListOf(row.id.toString(),row.ar,row.en,row.barcode,row.qty.toString(),row.min.toString())
        if(includeImageLinks)fields.add(row.image)
        appendLine(fields.joinToString(",",transform=::csvEscape))
    }
}
internal fun maintenanceCsv(rows:List<MaintenanceEntry>,english:Boolean,includeImageLinks:Boolean=true):String = buildString {
    val imageHeader=if(includeImageLinks)if(english)"image_urls" else "روابط_الصور" else null
    val base=if(english)listOf("timestamp","employee","job_title","workers_count","helper_crew","work_type","status","details","rating","equipment","location","shift","shift_period") else listOf("التاريخ","الموظف","المسمى_الوظيفي","عدد_المنفذين","طاقم_المساعدين","نوع_العمل","الحالة","التفاصيل","التقييم","المعدة","الموقع","الشفت","فترة_العمل")
    appendLine((base+(imageHeader?.let(::listOf)?: emptyList())).joinToString(","))
    rows.forEach { e ->
        val fields=mutableListOf(e.date,e.person,jobTitleDisplay(e.raw.optString("employeeTitle"),english),maintenanceWorkerCount(e.raw).toString(),maintenanceTeamNames(e.raw,english),e.title,e.status,e.details,e.raw.optString("rating"),e.raw.optString("pump",e.raw.optString("assetCode")),e.raw.optString("siteLocationAtSave"),normalizeShiftCode(e.raw.optString("shiftCode")),rotationPhaseFromKey(e.raw.optString("shiftPhase"))?.let{rotationPhaseLabel(it,english)}.orEmpty())
        if(includeImageLinks)fields.add(maintenanceImageUrls(e.raw).joinToString(" | "))
        appendLine(fields.joinToString(",",transform=::csvEscape))
    }
}
internal fun saveCsv(context:Context,filename:String,content:String):String { val path=writeScopedDownload(context,filename,"text/csv"){ out -> out.writer(Charsets.UTF_8).use{it.write(content)} };AppDownloadNotices.saved(context,"تم حفظ ملف التصدير","$filename");return path }


internal fun fetchInventoryBitmap(url:String):Bitmap? = try {
    // Report rendering is local-only: use memory/disk cache, never wait for network on a photo.
    ImageCache.peekOrDisk(url,REPORT_IMAGE_PX)
} catch(_:Exception){null}

/** 1.0.177: حالة الصنف في التقارير — نفس حدود الشاشة (0–1 أحمر، 2–3 أصفر، 4+ أخضر). */
internal fun inventoryReportStatus(qty:Int,english:Boolean):String = when {
    qty<=0 -> if(english)"Out" else "نافد"
    qty==1 -> if(english)"Critical" else "شبه نافد"
    qty<=3 -> if(english)"Low" else "منخفض"
    else -> if(english)"In stock" else "متوفر"
}

/** صورة مصغّرة مضمّنة (data URI) من الصور المحفوظة في الجهاز فقط — الطباعة لا تنتظر الإنترنت. */
internal fun inventoryThumbDataUri(url:String):String? = try {
    val src=url.takeIf{it.isNotBlank()}?.let(::fetchInventoryBitmap)
    if(src==null) null else {
        val side=120;val thumb=Bitmap.createBitmap(side,side,Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(thumb).drawBitmap(src,centerCropRect(src),android.graphics.Rect(0,0,side,side),android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG))
        val out=java.io.ByteArrayOutputStream();thumb.compress(Bitmap.CompressFormat.JPEG,82,out);thumb.recycle()
        "data:image/jpeg;base64,"+java.util.Base64.getEncoder().encodeToString(out.toByteArray())
    }
} catch(_:Throwable){null}

/** تقرير المخزون للطباعة/PDF: ترويسة + مؤشرات + جدول مرقّم مقسّم بحسب الحالة (رأس الجدول يتكرر في كل صفحة). */
internal fun buildInventoryReportHtml(items:List<Item>,english:Boolean,includeImages:Boolean,preparedBy:String):String {
    fun t(ar:String,en:String)=if(english)en else ar
    val now=java.time.LocalDateTime.now()
    val issued="${now.dayOfMonth}/${now.monthValue}/${now.year} ${"%02d:%02d".format(Locale.US,now.hour,now.minute)}"
    val groups=items.groupBy{inventoryStockGroup(it.qty)}
    val out=items.count{it.qty<=1};val low=items.count{it.qty in 2..3}
    val cols=if(includeImages)7 else 6
    val sb=StringBuilder()
    sb.append("""<!DOCTYPE html><html lang='${if(english)"en" else "ar"}' dir='${if(english)"ltr" else "rtl"}'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width'>
<style>
@page{size:A4;margin:11mm 10mm}
*{box-sizing:border-box}body{font-family:'Noto Naskh Arabic','Noto Sans Arabic','Segoe UI',sans-serif;color:#0F172A;margin:0;font-size:11.5px;line-height:1.45}
.hero{background:linear-gradient(120deg,#1E3A8A,#2563EB);color:#fff;border-radius:14px;padding:14px 18px;margin-bottom:10px;display:flex;align-items:center;gap:14px}
.hero h1{margin:0;font-size:21px}.hero .sub{opacity:.9;font-size:11.5px;margin-top:2px}.hero .meta{margin-inline-start:auto;font-size:10.5px;opacity:.95;text-align:end;line-height:1.6}
.kpis{display:grid;grid-template-columns:repeat(4,1fr);gap:7px;margin-bottom:10px}
.kpi{background:#F8FAFC;border:1px solid #E2E8F0;border-radius:10px;padding:7px 6px;text-align:center}
.kv{font-size:19px;font-weight:800}.kl{font-size:10.5px;color:#475569;font-weight:600}
table{width:100%;border-collapse:collapse;font-size:11px}
thead{display:table-header-group}
th{background:#1E40AF;color:#fff;padding:6px 6px;font-weight:700;text-align:center;font-size:10.5px}
th.name{text-align:start}
td{padding:5px 6px;border-bottom:1px solid #E8EEF5;vertical-align:middle;text-align:center}
td.name{text-align:start}
tr{page-break-inside:avoid}
tbody tr.row:nth-child(even) td{background:#F8FBFF}
tr.grp td{background:#F1F5F9;font-weight:800;font-size:11px;text-align:start;padding:6px 8px;border-bottom:2px solid}
.n{color:#64748B;font-size:10px}
.en{color:#64748B;font-size:10px}
.bc{font-family:monospace;color:#334155;font-size:10px;direction:ltr}
.q{font-size:15px;font-weight:800}
.ph{width:38px;height:38px;border-radius:7px;object-fit:cover;display:block;margin:auto;background:#E2E8F0}
.tag{display:inline-block;border-radius:20px;padding:1px 9px;font-size:9.5px;font-weight:700}
.s0{background:#FEE2E2;color:#B91C1C}.s1{background:#FEF3C7;color:#92400E}.s2{background:#DCFCE7;color:#166534}
.foot{margin-top:12px;padding-top:6px;border-top:1px solid #E2E8F0;font-size:9.5px;color:#94A3B8;display:flex;justify-content:space-between}
</style></head><body>""")
    sb.append("<div class='hero'><div><h1>${t("تقرير المخزون","Inventory report")}</h1><div class='sub'>${reportEsc(t("النظام المتكامل – مخزن وصيانة","Integrated system – inventory & maintenance"))}</div></div>")
    sb.append("<div class='meta'>${t("أعدّه","Prepared by")}: <b>${reportEsc(preparedBy.ifBlank{"—"})}</b><br>${t("تاريخ الإصدار","Issued")}: <b>$issued</b></div></div>")
    fun kpi(label:String,v:String,color:String)="<div class='kpi'><div class='kv' style='color:$color'>$v</div><div class='kl'>${reportEsc(label)}</div></div>"
    sb.append("<div class='kpis'>")
    sb.append(kpi(t("الأصناف","Items"),items.size.toString(),"#1E40AF"))
    sb.append(kpi(t("إجمالي الكمية","Total quantity"),items.sumOf{it.qty}.toString(),"#0F172A"))
    sb.append(kpi(t("منخفض","Low"),low.toString(),"#D97706"))
    sb.append(kpi(t("نافد أو شبه نافد","Out / critical"),out.toString(),"#DC2626"))
    sb.append("</div>")
    sb.append("<table><thead><tr><th style='width:26px'>#</th>")
    if(includeImages) sb.append("<th style='width:50px'>${t("صورة","Photo")}</th>")
    sb.append("<th class='name'>${t("الصنف","Item")}</th><th style='width:92px'>${t("الباركود","Barcode")}</th><th style='width:52px'>${t("الكمية","Qty")}</th><th style='width:52px'>${t("الحد الأدنى","Min")}</th><th style='width:72px'>${t("الحالة","Status")}</th></tr></thead><tbody>")
    var n=0
    listOf(0 to (t("أحمر · نافد أو شبه نافد","Red · out or critical") to "#DC2626"),1 to (t("أصفر · كمية محدودة","Yellow · low") to "#D97706"),2 to (t("أخضر · متوفر","Green · in stock") to "#16A34A")).forEach { (g,meta) ->
        val rows=groups[g].orEmpty(); if(rows.isEmpty()) return@forEach
        sb.append("<tr class='grp'><td colspan='$cols' style='border-color:${meta.second};color:${meta.second}'>${reportEsc(meta.first)} (${rows.size})</td></tr>")
        rows.forEach { item ->
            n++
            val main=if(english&&item.en.isNotBlank())item.en else item.ar.ifBlank{item.en}
            val second=if(english) item.ar.takeIf{it.isNotBlank()&&it!=main} else item.en.takeIf{it.isNotBlank()&&it!=main}
            val color=when(g){0->"#DC2626";1->"#D97706";else->"#16A34A"}
            sb.append("<tr class='row'><td class='n'>$n</td>")
            if(includeImages){ val img=inventoryThumbDataUri(item.image); sb.append("<td>${if(img!=null)"<img class='ph' src='$img'>" else "<div class='ph'></div>"}</td>") }
            sb.append("<td class='name'><b>${reportEsc(main)}</b>${second?.let{"<div class='en'>${reportEsc(it)}</div>"}?:""}</td>")
            sb.append("<td><span class='bc'>${reportEsc(item.barcode.ifBlank{"—"})}</span></td>")
            sb.append("<td class='q' style='color:$color'>${item.qty}</td><td>${item.min}</td><td><span class='tag s$g'>${reportEsc(inventoryReportStatus(item.qty,english))}</span></td></tr>")
        }
    }
    if(items.isEmpty()) sb.append("<tr><td colspan='$cols' class='n'>${t("لا توجد أصناف","No items")}</td></tr>")
    sb.append("</tbody></table>")
    sb.append("<div class='foot'><span>${reportEsc(t("أُنشئ من بيانات المخزون المحفوظة في التطبيق","Generated from the inventory saved in the app"))}</span><span>${items.size} ${t("صنف","items")} · $issued</span></div></body></html>")
    return sb.toString()
}

/** Loads cached photos on a background thread (with progress), builds the HTML report, then opens the print dialog on the main thread. */
internal fun printInventoryReport(context:Context,items:List<Item>,english:Boolean,includeImages:Boolean,preparedBy:String="",onProgress:(Int,Int)->Unit={_,_->},onReady:()->Unit={}) {
    val handler=Handler(Looper.getMainLooper())
    val job=if(english)"Inventory report" else "تقرير المخزون"
    Thread {
        val html=try {
            if(includeImages) preloadReportImages(items,REPORT_IMAGE_PX){d,t->handler.post{onProgress(d,t)}}
            buildInventoryReportHtml(items,english,includeImages,preparedBy)
        } catch(_:OutOfMemoryError){ buildInventoryReportHtml(items,english,false,preparedBy) }
        handler.post{ onReady(); printHtmlReport(context,html,job) { msg -> Toast.makeText(context,msg,Toast.LENGTH_LONG).show() } }
    }.start()
}

internal const val INVENTORY_IMAGE_PAGE_SIZE = 40
// Photos are drawn ~112px wide; 320px is plenty and decodes/caches much faster than 640.
internal const val REPORT_IMAGE_PX = 320

/** 1.0.177: صورة التقرير بنفس تصميم تقرير الطباعة — ترويسة ومؤشرات وجدول بأعمدة. */
internal fun renderInventoryImagePage(items:List<Item>,totalItems:Int,pageIndex:Int,english:Boolean,includeImages:Boolean):Bitmap {
    val P=android.graphics.Paint.ANTI_ALIAS_FLAG
    val pageCount=((totalItems+INVENTORY_IMAGE_PAGE_SIZE-1)/INVENTORY_IMAGE_PAGE_SIZE).coerceAtLeast(1)
    val first=pageIndex*INVENTORY_IMAGE_PAGE_SIZE
    val pageItems=items.drop(first).take(INVENTORY_IMAGE_PAGE_SIZE)
    val W=1200;val M=30f;val rowH=if(includeImages)104 else 78;val headTop=380
    val H=(headTop+64+pageItems.size*rowH+90).coerceAtLeast(720)
    val bitmap=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);val c=android.graphics.Canvas(bitmap);c.drawColor(android.graphics.Color.WHITE)
    val bold=android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.BOLD);val reg=android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.NORMAL)
    // اتجاه الأعمدة: من اليمين بالعربي، ومن اليسار بالإنجليزي
    fun x(fromStart:Float)=if(english)fromStart else W-fromStart
    val alignStart=if(english)android.graphics.Paint.Align.LEFT else android.graphics.Paint.Align.RIGHT
    val alignEnd=if(english)android.graphics.Paint.Align.RIGHT else android.graphics.Paint.Align.LEFT
    fun paint(color:Int,size:Float,tf:android.graphics.Typeface=reg,align:android.graphics.Paint.Align=alignStart)=android.graphics.Paint(P).apply{this.color=color;textSize=size;typeface=tf;textAlign=align}
    fun rgb(h:Long)=(0xFF000000L or h).toInt()
    // ---- الترويسة ----
    val hp=android.graphics.Paint(P).apply{shader=android.graphics.LinearGradient(0f,0f,W.toFloat(),0f,rgb(0x1E3A8A),rgb(0x2563EB),android.graphics.Shader.TileMode.CLAMP)}
    c.drawRoundRect(M,24f,W-M,206f,30f,30f,hp)
    c.drawText(if(english)"Inventory report" else "تقرير المخزون",x(70f),102f,paint(android.graphics.Color.WHITE,54f,bold))
    c.drawText(if(english)"Integrated system – inventory & maintenance" else "النظام المتكامل – مخزن وصيانة",x(70f),150f,paint(rgb(0xDBEAFE),28f))
    val now=java.text.SimpleDateFormat("yyyy-MM-dd  HH:mm",Locale.US).format(Date())
    c.drawText(now,x(W-70f),102f,paint(android.graphics.Color.WHITE,27f,bold,alignEnd))
    c.drawText(if(english)"Page ${pageIndex+1} of $pageCount" else "الصفحة ${pageIndex+1} من $pageCount",x(W-70f),150f,paint(rgb(0xDBEAFE),26f,reg,alignEnd))
    // ---- المؤشرات ----
    val kpis=listOf(
        (if(english)"Items" else "الأصناف") to (totalItems.toString() to rgb(0x1E40AF)),
        (if(english)"Total quantity" else "إجمالي الكمية") to (items.sumOf{it.qty}.toString() to rgb(0x0F172A)),
        (if(english)"Low" else "منخفض") to (items.count{it.qty in 2..3}.toString() to rgb(0xD97706)),
        (if(english)"Out / critical" else "نافد أو شبه نافد") to (items.count{it.qty<=1}.toString() to rgb(0xDC2626)))
    val gap=14f;val kw=(W-2*M-3*gap)/4f
    kpis.forEachIndexed { i,(label,v) ->
        val l=x(M+i*(kw+gap)).let{ if(english) it else it-kw }
        c.drawRoundRect(l,228f,l+kw,350f,20f,20f,android.graphics.Paint(P).apply{color=rgb(0xF8FAFC)})
        c.drawRoundRect(l,228f,l+kw,350f,20f,20f,android.graphics.Paint(P).apply{color=rgb(0xE2E8F0);style=android.graphics.Paint.Style.STROKE;strokeWidth=2f})
        c.drawText(v.first,l+kw/2,292f,paint(v.second,46f,bold,android.graphics.Paint.Align.CENTER))
        c.drawText(label,l+kw/2,330f,paint(rgb(0x475569),23f,bold,android.graphics.Paint.Align.CENTER))
    }
    // ---- أعمدة الجدول (مسافات من بداية السطر) ----
    val cNum=M+46f; val cPhoto=M+80f; val nameStart=if(includeImages)M+178f else M+96f
    val cStatus=W-M-100f; val cMin=W-M-230f; val cQty=W-M-340f; val nameEnd=W-M-420f
    c.drawRoundRect(M,headTop.toFloat(),W-M,headTop+56f,14f,14f,android.graphics.Paint(P).apply{color=rgb(0x1E40AF)})
    val th=paint(android.graphics.Color.WHITE,24f,bold,android.graphics.Paint.Align.CENTER);val tY=headTop+37f
    c.drawText("#",x(cNum),tY,th)
    if(includeImages) c.drawText(if(english)"Photo" else "صورة",x(cPhoto+40f),tY,th)
    c.drawText(if(english)"Item" else "الصنف",x(nameStart),tY,paint(android.graphics.Color.WHITE,24f,bold))
    c.drawText(if(english)"Qty" else "الكمية",x(cQty),tY,th)
    c.drawText(if(english)"Min" else "الحد",x(cMin),tY,th)
    c.drawText(if(english)"Status" else "الحالة",x(cStatus),tY,th)
    val line=android.graphics.Paint(P).apply{color=rgb(0xE8EEF5);strokeWidth=2f}
    val nameP=paint(rgb(0x0F172A),30f,bold);val subP=paint(rgb(0x64748B),22f)
    pageItems.forEachIndexed { i,item ->
        val top=headTop+56f+i*rowH;val mid=top+rowH/2f
        if(i%2==1) c.drawRect(M,top,W-M,top+rowH,android.graphics.Paint(P).apply{color=rgb(0xF8FBFF)})
        c.drawLine(M,top+rowH,W-M,top+rowH,line)
        val g=inventoryStockGroup(item.qty)
        val col=when(g){0->rgb(0xDC2626);1->rgb(0xD97706);else->rgb(0x16A34A)}
        c.drawText((first+i+1).toString(),x(cNum),mid+9f,paint(rgb(0x64748B),24f,reg,android.graphics.Paint.Align.CENTER))
        if(includeImages){
            val l=x(cPhoto).let{ if(english) it else it-80f };val r=android.graphics.RectF(l,mid-40f,l+80f,mid+40f)
            val photo=item.image.takeIf{it.isNotBlank()}?.let(::fetchInventoryBitmap)
            if(photo!=null){ c.save();c.clipPath(android.graphics.Path().apply{addRoundRect(r,14f,14f,android.graphics.Path.Direction.CW)});c.drawBitmap(photo,centerCropRect(photo),r,android.graphics.Paint(P or android.graphics.Paint.FILTER_BITMAP_FLAG));c.restore() }
            else c.drawRoundRect(r,14f,14f,android.graphics.Paint(P).apply{color=rgb(0xE2E8F0)})
        }
        val main=if(english&&item.en.isNotBlank())item.en else item.ar.ifBlank{item.en}
        val second=(if(english) item.ar.takeIf{it.isNotBlank()&&it!=main} else item.en.takeIf{it.isNotBlank()&&it!=main}).orEmpty()
        val sub=listOf(second,item.barcode).filter{it.isNotBlank()}.joinToString("  ·  ")
        val w=nameEnd-nameStart
        c.drawText(fitReportText(nameP,main,w,30f,22f),x(nameStart),if(sub.isBlank())mid+11f else mid-4f,nameP)
        if(sub.isNotBlank()) c.drawText(fitReportText(subP,sub,w,22f,17f),x(nameStart),mid+28f,subP)
        c.drawText(item.qty.toString(),x(cQty),mid+14f,paint(col,40f,bold,android.graphics.Paint.Align.CENTER))
        c.drawText(item.min.toString(),x(cMin),mid+10f,paint(rgb(0x475569),27f,reg,android.graphics.Paint.Align.CENTER))
        val label=inventoryReportStatus(item.qty,english)
        val tagBg=when(g){0->rgb(0xFEE2E2);1->rgb(0xFEF3C7);else->rgb(0xDCFCE7)};val tagFg=when(g){0->rgb(0xB91C1C);1->rgb(0x92400E);else->rgb(0x166534)}
        val tp=paint(tagFg,22f,bold,android.graphics.Paint.Align.CENTER);val tw=tp.measureText(label)/2f+18f
        c.drawRoundRect(x(cStatus)-tw,mid-20f,x(cStatus)+tw,mid+20f,20f,20f,android.graphics.Paint(P).apply{color=tagBg})
        c.drawText(label,x(cStatus),mid+8f,tp)
    }
    val fy=headTop+56f+pageItems.size*rowH+50f
    c.drawText(if(english)"Items ${first+1}–${first+pageItems.size} of $totalItems" else "الأصناف ${first+1}–${first+pageItems.size} من $totalItems",x(M+6f),fy,paint(rgb(0x94A3B8),22f))
    c.drawText(if(english)"Integrated system" else "النظام المتكامل",x(W-M-6f),fy,paint(rgb(0x94A3B8),22f,reg,alignEnd))
    return bitmap
}

internal fun exportInventoryImagePage(items:List<Item>,totalItems:Int,pageIndex:Int,english:Boolean,includeImages:Boolean,onProgress:(Int,Int)->Unit={_,_->},onComplete:(Result<Bitmap>)->Unit) {
    val handler=Handler(Looper.getMainLooper())
    Thread { try {
        val count=((totalItems+INVENTORY_IMAGE_PAGE_SIZE-1)/INVENTORY_IMAGE_PAGE_SIZE).coerceAtLeast(1)
        if(pageIndex !in 0 until count) throw IllegalArgumentException("Invalid report page")
        if(includeImages) preloadReportImages(items.drop(pageIndex*INVENTORY_IMAGE_PAGE_SIZE).take(INVENTORY_IMAGE_PAGE_SIZE),REPORT_IMAGE_PX){d,t->handler.post{onProgress(d,t)}}
        val bitmap=renderInventoryImagePage(items,totalItems,pageIndex,english,includeImages)
        handler.post{onComplete(Result.success(bitmap))}
    } catch(e:Throwable){handler.post{onComplete(Result.failure(if(e is OutOfMemoryError) IllegalStateException(if(english)"Not enough memory; try without photos" else "الذاكرة غير كافية؛ جرّب التقرير بدون صور") else e))}} }.start()
}

internal fun saveInventoryImagePages(context:Context,items:List<Item>,english:Boolean,includeImages:Boolean,onProgress:(String,Int,Int)->Unit={_,_,_->},onComplete:(Result<String>)->Unit) {
    val handler=Handler(Looper.getMainLooper())
    val appCtx=context.applicationContext
    val key="inventory_png_${System.identityHashCode(items)}"
    Thread {
        try {
            val count=((items.size+INVENTORY_IMAGE_PAGE_SIZE-1)/INVENTORY_IMAGE_PAGE_SIZE).coerceAtLeast(1)
            val title=if(english)"Saving inventory report" else "حفظ تقرير المخزون"
            val imageTotal=if(includeImages) items.map{it.image}.filter{it.isNotBlank()}.distinct().size else 0
            val total=imageTotal+count
            fun report(label:String,done:Int){ AppDownloadNotices.progressText(appCtx,key,title,label,done,total); handler.post{onProgress(label,done,total)} }
            // Instant notification the moment saving starts (indeterminate), then real progress.
            AppDownloadNotices.start(appCtx,key,title,if(english)"Preparing…" else "جاري التحضير…")
            if(imageTotal>0) preloadReportImages(items,REPORT_IMAGE_PX){d,_->report(if(english)"Checking saved photos $d/$imageTotal" else "فحص الصور المحفوظة $d/$imageTotal",d)}
            repeat(count){index ->
                report(if(english)"Saving page ${index+1} of $count" else "حفظ الصفحة ${index+1} من $count",imageTotal+index)
                val bitmap=renderInventoryImagePage(items,items.size,index,english,includeImages)
                val filename="النظام-المتكامل-مخزن-وصيانة-مخزون-${java.text.SimpleDateFormat("yyyyMMdd-HHmm",Locale.US).format(Date())}-${(index+1).toString().padStart(2,'0')}-of-${count.toString().padStart(2,'0')}.png"
                try { writeScopedDownload(appCtx,filename,"image/png"){out->if(!bitmap.compress(Bitmap.CompressFormat.PNG,100,out))throw IllegalStateException(if(english)"Could not write page ${index+1}" else "تعذر حفظ صفحة التقرير ${index+1}")} }
                finally { bitmap.recycle() }
            }
            AppDownloadNotices.complete(appCtx,key,if(english)"Inventory report saved" else "تم حفظ تقرير المخزون",if(english)"$count page(s) saved to Downloads or app storage" else "حُفظت $count صفحة في التنزيلات أو مساحة التطبيق")
            handler.post{onComplete(Result.success(if(english)"Saved $count inventory report page(s)" else "حُفظت $count صفحة من تقرير المخزون"))}
        } catch(e:Throwable){AppDownloadNotices.cancel(appCtx,key);handler.post{onComplete(Result.failure(if(e is OutOfMemoryError) IllegalStateException(if(english)"Not enough memory; try without photos" else "الذاكرة غير كافية؛ جرّب التقرير بدون صور") else e))}}
    }.start()
}

@Composable internal fun InventoryImagePreviewDialog(bitmap:Bitmap,page:Int,pageCount:Int,english:Boolean,text:(String,String)->String,onDismiss:()->Unit,onPage:(Int)->Unit,onSave:()->Unit){
    Dialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false)){DialogNoticeHost();
        Surface(Modifier.fillMaxWidth(.96f).fillMaxHeight(.92f),shape=RoundedCornerShape(24.dp),color=Color(0xFF0B1220)){
            Column(Modifier.fillMaxSize().padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally){
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(text("معاينة تقرير المخزون","Inventory report preview"),Modifier.weight(1f),fontWeight=FontWeight.Bold,color=Color.White);TextButton(onClick=onDismiss){Text(text("إغلاق","Close"),color=Color.White)}}
                Text(text("الصفحة ${page+1} من $pageCount · ${bitmap.width} × ${bitmap.height} px", "Page ${page+1} of $pageCount · ${bitmap.width} × ${bitmap.height} px"),fontSize=11.sp,color=Color.LightGray)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){TextButton(onClick={onPage(page-1)},enabled=page>0){Text(text("السابق","Previous"),color=Color.White)};TextButton(onClick={onPage(page+1)},enabled=page+1<pageCount){Text(text("التالي","Next"),color=Color.White)}}
                val imgScrollState=rememberScrollState();val imgScrollFocus=remember{FocusRequester()};val imgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(imgScrollFocus)};Box(Modifier.weight(1f).fillMaxWidth().padding(vertical=8.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF020617)).focusRequester(imgScrollFocus).focusable().windowsSmoothScroll(imgScrollState,imgScrollScope).verticalScroll(imgScrollState),contentAlignment=Alignment.TopCenter){Image(bitmap.asImageBitmap(),contentDescription=text("معاينة صورة تقرير المخزون","Inventory report image preview"),modifier=Modifier.fillMaxWidth(),contentScale=ContentScale.FillWidth)}
                Button(onClick=onSave,modifier=Modifier.fillMaxWidth()){Icon(SvgIcons.Download,null);Spacer(Modifier.width(8.dp));Text(text("حفظ كل الصفحات إلى التنزيلات","Save all pages to Downloads"))}
            }
        }
    }
}

// ───────────────────────── v33: helpers added ─────────────────────────

internal data class ReportProgress(val label: String, val done: Int, val total: Int)

/** Square centre-crop so item photos are not stretched in reports. */
internal fun centerCropRect(b: Bitmap): android.graphics.Rect {
    val side = minOf(b.width, b.height)
    val left = (b.width - side) / 2
    val top = (b.height - side) / 2
    return android.graphics.Rect(left, top, left + side, top + side)
}

/**
 * Warms report bitmaps only from existing in-memory/on-disk image cache.
 * Report generation must not wait for remote image requests; missing photos use the report placeholder.
 * Called from a background thread so disk decode does not block the UI.
 */
internal fun preloadReportImages(items: List<Item>, maxPx: Int, onProgress: (Int, Int) -> Unit) {
    val urls = items.map { it.image }.filter { it.isNotBlank() }.distinct()
    if (urls.isEmpty()) return
    urls.forEachIndexed { index, url ->
        try { ImageCache.peekOrDisk(url, maxPx) } catch (_: Exception) { null }
        onProgress(index + 1, urls.size)
    }
}

@Composable internal fun ReportProgressDialog(p: ReportProgress) {
    Dialog(onDismissRequest = {}, properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)) {DialogNoticeHost();
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
            Column(Modifier.padding(20.dp).widthIn(min = 260.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(p.label, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                if (p.total > 0) {
                    LinearProgressIndicator(progress = { (p.done.toFloat() / p.total).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                    Text("${p.done} / ${p.total}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
