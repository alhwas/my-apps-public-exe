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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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

// الإعدادات، الحسابات، الإعلانات، التحديث، النسخ الاحتياطي.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

@Composable internal fun AccountEditDialog(account:JSONObject,text:(String,String)->String,onDismiss:()->Unit,onSave:(String,String,String,String,String,AccountAccess)->Unit,titleSuggestions:List<String> = emptyList()){val editingAdmin=account.optBoolean("isAdmin")||account.optInt("isAdmin")==1;var access by remember(account){mutableStateOf(AccountAccess.of(account))};var shiftCode by remember(account){mutableStateOf(normalizeShiftCode(account.optString("shift_code",account.optString("shiftCode"))))};var name by remember(account){mutableStateOf(account.optString("userName"))};var jobTitle by remember(account){mutableStateOf(account.optString("job_title",account.optString("jobTitle")))};var secret by remember{mutableStateOf("")};val section="both";val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)};AlertDialog(onDismissRequest=onDismiss,title={Text(text("تعديل الحساب","Edit account"))},text={DialogNoticeHost();Column(Modifier.fillMaxWidth().heightIn(max=560.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState),verticalArrangement=Arrangement.spacedBy(8.dp)){FormField(text("اسم الحساب","Account name"),name,{name=it});PasswordField(secret,{secret=it},text("كلمة المرور الجديدة (اختياري)","New password / PIN (optional)"),text);JobTitleField(jobTitle,{jobTitle=it},titleSuggestions,text);ShiftCodeField(shiftCode,{shiftCode=it},text);if(!editingAdmin)AccountAccessField(access,{access=it},text);Text(text("اترك كلمة المرور فارغة للإبقاء عليها كما هي. تغييرها يُخرج الحساب من كل الأجهزة.","Leave the password empty to keep it. Changing it signs the account out everywhere."),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}},confirmButton={TextButton(onClick={if(name.isNotBlank())onSave(name,secret,section,jobTitle.trim(),shiftCode,access)},enabled=name.isNotBlank()){Text(text("حفظ التعديل","Save changes"))}},dismissButton={TextButton(onClick=onDismiss){Text(text("إلغاء","Cancel"))}})}

@Composable internal fun AccountsScreen(users:List<JSONObject>,session:Session,text:(String,String)->String,onAdd:()->Unit,onRefresh:()->Unit,onActivity:(JSONObject)->Unit,onEdit:(JSONObject)->Unit,onDelete:(JSONObject)->Unit,onRevokeSessions:(JSONObject)->Unit={},onBack:()->Unit={}) {
    if (!session.admin) return
    Column(Modifier.fillMaxSize().padding(16.dp)){Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick=onBack){Icon(if(LocalLayoutDirection.current==LayoutDirection.Rtl)Icons.Default.ArrowForward else Icons.Default.ArrowBack,text("رجوع","Back"),tint=Blue)};Text(text("رجوع","Back"),fontWeight=FontWeight.Bold,fontSize=13.sp,color=Blue)}
        Card(shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=SoftBlue),border=BorderStroke(1.dp,Color(0xFFD6E6FB))){Text(text("إدارة الحسابات الموحّدة: هذه القائمة من السحابة. الإضافة والحذف متاحان للمشرف فقط.","Unified accounts: this list comes from the cloud. Add/delete requires administrator access."),Modifier.padding(15.dp),fontSize=12.sp,color=Navy)}
        Row(Modifier.fillMaxWidth().padding(vertical=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick=onAdd,enabled=session.admin,modifier=Modifier.weight(1f)){Icon(Icons.Default.PersonAdd,null);Text(text("إضافة حساب","Add account"))};OutlinedButton(onClick=onRefresh){Icon(Icons.Default.Refresh,null)}}
        if(!session.admin) Text(text("حساب المشرف مطلوب لإدارة الحسابات.","Administrator sign-in is required to manage accounts."),color=Color.Gray,fontSize=12.sp)
        val accListState=rememberLazyListState();val accScrollFocus=remember{FocusRequester()};val accScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(accScrollFocus)};LazyColumn(state=accListState,modifier=Modifier.weight(1f).focusRequester(accScrollFocus).focusable().windowsSmoothListScroll(accListState,accScrollScope),verticalArrangement=Arrangement.spacedBy(8.dp)){items(users,key={u->"user-"+u.optString("userName").lowercase(Locale.ROOT)+"-"+users.indexOf(u)}){u->Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(16.dp)){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.AccountCircle,null,tint=Blue,modifier=Modifier.size(30.dp));Column(Modifier.weight(1f).padding(horizontal=10.dp)){Text(u.optString("userName"),fontWeight=FontWeight.Bold);u.optString("job_title").takeIf{it.isNotBlank()}?.let{t->Text(jobTitleDisplay(t,appEnglish),fontSize=12.sp,fontWeight=FontWeight.SemiBold,color=Teal)};normalizeShiftCode(u.optString("shift_code")).takeIf{it.isNotBlank()}?.let{c->Text(text("الشفت $c","Shift $c"),fontSize=11.sp,fontWeight=FontWeight.ExtraBold,color=Color.White,modifier=Modifier.clip(CircleShape).background(Navy).padding(horizontal=8.dp,vertical=1.dp))};Text("${if(u.optBoolean("isAdmin")||u.optInt("isAdmin")==1)text("مشرف","Admin") else if(u.optString("account_role")=="viewer")text("مراقب · عرض فقط","Viewer · read only") else text("موظف","Employee")}"+(if(u.has("sessions")) text(" · ${u.optInt("sessions")} أجهزة"," · ${u.optInt("sessions")} devices") else ""),fontSize=11.sp,color=Color.Gray)};IconButton(onClick={onActivity(u)}){Icon(SvgIcons.History,null,tint=Teal)};if(u.optInt("sessions")>0)IconButton(onClick={onRevokeSessions(u)}){Icon(Icons.Default.Logout,text("خروج من كل الأجهزة","Sign out everywhere"),tint=Color(0xFFE07B00))};if(session.admin&&u.optString("userName")!="admin"){IconButton(onClick={onEdit(u)}){Icon(SvgIcons.Edit,null,tint=Blue)};IconButton(onClick={onDelete(u)}){Icon(SvgIcons.Trash,null,tint=Color(0xFFB3261E))}}}}}}
    }
}

@Composable internal fun AccountActivityDialog(user:JSONObject,movements:List<JSONObject>,text:(String,String)->String,onDismiss:()->Unit,onShare:(String)->Unit) {
    val name=user.optString("userName")
    fun movementUser(row:JSONObject)=row.optString("user_name",row.optString("userName",row.optString("actor")))
    fun movementDate(row:JSONObject):java.time.LocalDate?=try { val raw=row.optString("created_at",row.optString("timestamp")); try { java.time.Instant.parse(raw).atZone(java.time.ZoneId.systemDefault()).toLocalDate() } catch(_:Exception){ java.time.LocalDate.parse(raw.take(10)) } } catch(_:Exception){null}
    val own=movements.filter{movementUser(it).equals(name,true)}
    val today=java.time.LocalDate.now(); val week=own.filter{movementDate(it)?.let{d->!d.isBefore(today.minusDays(6))&&!d.isAfter(today)}==true};val month=own.filter{movementDate(it)?.let{d->d.year==today.year&&d.month==today.month}==true}
    val allDelta=own.sumOf{it.optInt("delta")}; val message=text("سجل الحساب $name: ${week.size} حركة خلال أسبوع، ${month.size} خلال الشهر، ${own.size} حركة ظاهرة، صافي التغيير $allDelta.","Account activity for $name: ${week.size} movements in 7 days, ${month.size} this month, ${own.size} shown, net quantity change $allDelta.")
    val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)}
    AlertDialog(onDismissRequest=onDismiss,title={Text(text("تفاصيل سجل المستخدم","User activity details"))},text={DialogNoticeHost();Column(Modifier.fillMaxWidth().heightIn(max=500.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState),verticalArrangement=Arrangement.spacedBy(8.dp)){
        Text(name,fontWeight=FontWeight.Bold,fontSize=17.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){ReportStat(text("الأسبوع","7 days"),week.size.toString(),Blue,Modifier.weight(1f));ReportStat(text("الشهر","Month"),month.size.toString(),Teal,Modifier.weight(1f));ReportStat(text("الإجمالي الظاهر","Shown"),own.size.toString(),Color(0xFF8E66C1),Modifier.weight(1f))}
        Text(text("حركات المخزون المسجلة لهذا الحساب فقط؛ يعرض الخادم آخر 100 حركة متاحة.","Recorded inventory movements for this account only; the API returns up to the latest 100 movements."),fontSize=10.sp,color=Color.Gray)
        if(own.isEmpty())Text(text("لا توجد حركات لهذا الحساب ضمن السجل المتاح.","No movements for this account in the available log."),fontSize=12.sp,color=Color.Gray)
        own.take(50).forEach{row->Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.35f)).padding(9.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(row.optString("item_name",row.optString("itemName",text("صنف","Item"))),fontWeight=FontWeight.SemiBold,fontSize=12.sp);Text("${movementDate(row)?:"—"} · ${row.optString("operation")}",fontSize=10.sp,color=Color.Gray)};val d=row.optInt("delta");Text((if(d>0)"+" else "")+d,color=if(d<0)Color(0xFFB3261E)else Teal,fontWeight=FontWeight.Bold)}}
    }},confirmButton={Row{TextButton(onClick={onShare(message)}){Icon(SvgIcons.Share,null);Text(text("مشاركة","Share"))};TextButton(onClick=onDismiss){Text(text("إغلاق","Close"))}}})
}



@Composable internal fun AnnouncementSectionHeader(n:Int,title:String,desc:String,color:Color=Color(0xFF1769AA)){
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(4.dp)){
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Box(Modifier.size(22.dp).clip(RoundedCornerShape(7.dp)).background(color),contentAlignment=Alignment.Center){Text(n.toString(),fontSize=11.sp,fontWeight=FontWeight.ExtraBold,color=Color.White)}
            Text(title,fontWeight=FontWeight.ExtraBold,fontSize=14.sp,color=MaterialTheme.colorScheme.onSurface)
        }
        Text(desc,fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
        Box(Modifier.fillMaxWidth().height(1.dp).background(color.copy(alpha=.22f)))
    }
}

@Composable internal fun AnnouncementPhotoDialog(
    session:Session, logs:List<MaintenanceEntry>, announcements:JSONArray, displayCount:Int, autoRotate:Boolean, rotationIntervalSeconds:Int,
    text:(String,String)->String, onDismiss:()->Unit, onSetDisplayCount:(Int)->Unit,
    onSetAutoRotate:(Boolean)->Unit, onSetRotationInterval:(Int)->Unit,
    onPublish:(Long?,String?,String,String,String,Boolean,String,Int,Boolean,String,String,Boolean,Boolean,Boolean,String,String,String,()->Unit)->Unit,
    onToggle:(Long,Boolean)->Unit, onDisable:(Long)->Unit, onReorder:(Long,Int)->Unit
){
    val ar:(String,String)->String={a,_->a}
    val eligible=remember(logs){logs.filter{it.raw.optString("timestamp",it.raw.optString("date","")).isNotBlank()}}
    val rows=remember(announcements){(0 until announcements.length()).mapNotNull{announcements.optJSONObject(it)?.let{row->JSONObject(row.toString())}}}
        .sortedWith(compareBy<JSONObject>{it.optInt("sortOrder",0)}.thenByDescending{it.optString("updatedAt",it.optString("createdAt",""))})
    var editingId by remember{mutableStateOf<Long?>(null)}
    var showEditor by remember{mutableStateOf(false)}
    var chosenTimestamp by remember{mutableStateOf("")}
    var title by remember{mutableStateOf("")}
    var body by remember{mutableStateOf("")}
    var imageUrl by remember{mutableStateOf("")}
    var display by remember{mutableStateOf(true)}
    var autoMode by remember{mutableStateOf("manual")}
    var autoCount by remember{mutableStateOf(3)}
    var tapOpenRecord by remember{mutableStateOf(true)}
    var subtype by remember{mutableStateOf("awareness")}
    var shortText by remember{mutableStateOf("")}
    var pinned by remember{mutableStateOf(false)}
    var showNewBadge by remember{mutableStateOf(false)}
    var showDateSource by remember{mutableStateOf(true)}
    var expiresAt by remember{mutableStateOf("")}
    var websiteLink by remember{mutableStateOf("")}
    var linkMode by remember{mutableStateOf("preview")} // 1.0.132: preview | direct | external
    var busy by remember{mutableStateOf(false)}
    var status by remember{mutableStateOf("")}
    var publishHint by remember{mutableStateOf("")} // 1.0.131: سبب رفض الحفظ يظهر بجوار زر الحفظ نفسه
    var search by remember{mutableStateOf("")}
    val ctx=LocalContext.current
    val scope=rememberCoroutineScope()
    suspend fun upload(uri:Uri){
        if(busy)return
        busy=true;status=ar("جارٍ رفع الصورة…","Uploading image…")
        try{imageUrl=uploadMaintenanceImageToImgBB(ctx,uri,session);status=ar("تم رفع الصورة؛ ستظهر في المعاينة بعد تحديثها.","Image uploaded; it will appear in the preview.")}
        catch(e:Exception){status=e.message?.takeIf{it.isNotBlank()}?:ar("تعذر رفع الصورة؛ تحقق من الاتصال ثم أعد المحاولة.","Image upload failed; check your connection and retry.")}
        finally{busy=false}
    }
    val gallery=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null)scope.launch{upload(uri)}}
    fun clearForm(){publishHint="";editingId=null;chosenTimestamp="";title="";body="";imageUrl="";display=true;status="";search="";autoMode="manual";autoCount=3;tapOpenRecord=true;subtype="awareness";shortText="";pinned=false;showNewBadge=false;showDateSource=true;expiresAt="";websiteLink="";linkMode="preview"}
    fun newEditor(){clearForm();showEditor=true}
    fun edit(item:JSONObject){
        editingId=item.optLong("id").takeIf{it>0}
        autoMode=item.optString("autoMode","manual")
        autoCount=item.optInt("autoCount",3).coerceIn(1,20)
        tapOpenRecord=item.optBoolean("tapOpenRecord",true)
        chosenTimestamp=if(autoMode!="manual") "" else if(item.optString("relatedType")=="maintenance")item.optString("relatedId") else ""
        title=item.optString("title");body=item.optString("message");imageUrl=item.optString("imageUrl")
        subtype=item.optString("subtype","awareness").ifBlank{"awareness"};shortText=item.optString("shortText","");pinned=item.optBoolean("pinned",false);showNewBadge=item.optBoolean("showNewBadge",false);showDateSource=item.optBoolean("showDateSource",true);expiresAt=item.optString("expiresAt","");websiteLink=item.optString("link","").ifBlank{item.optString("websiteUrl","")}
        linkMode=announcementLinkMode(item)
        display=item.optBoolean("enabled",true);status="";search="";showEditor=true
    }
    val linked=eligible.firstOrNull{it.raw.optString("timestamp",it.raw.optString("date",""))==chosenTimestamp}
    val chosenWork=linked?.let{maintenanceTypeLabel(it.raw.optString("workType").ifBlank{it.title},ar)}.orEmpty()
    val resolvedTitle=title.trim().ifBlank{chosenWork.ifBlank{ar("مستجدات جديدة","Latest update")}}
    val filtered=remember(eligible,search){eligible.filter{entry->
        val q=search.trim()
        q.isBlank()||listOf(entry.title,entry.person,entry.raw.optString("workType"),entry.raw.optString("pump"),entry.raw.optString("assetCode")).any{it.contains(q,true)}
    }.sortedByDescending{it.raw.optString("timestamp",it.date)}}
    Dialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false)){DialogNoticeHost();
        PatternColumn(Modifier.fillMaxSize()){
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart=24.dp,bottomEnd=24.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF123E7A),Color(0xFF1769AA),Color(0xFF1A8DA8)))).padding(horizontal=14.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically){
                IconButton(onClick={if(showEditor){showEditor=false;status=""}else onDismiss()}){Icon(if(showEditor)Icons.Default.ArrowBack else Icons.Default.Close,null,tint=Color.White)}
                Column(Modifier.weight(1f)){Text(ar("إدارة الإعلانات","Announcement management"),fontWeight=FontWeight.ExtraBold,fontSize=18.sp,color=Color.White);Text(if(showEditor)ar(if(editingId==null)"إعلان جديد" else "تعديل الإعلان",if(editingId==null)"New announcement" else "Edit announcement") else ar("بطاقات مختصرة وواضحة للمستخدمين","Compact, clear cards for users"),fontSize=11.sp,color=Color.White.copy(alpha=.86f))}
                if(!showEditor)TextButton(onClick={newEditor()}){Icon(Icons.Default.Add,null,tint=Color.White);Text(ar("جديد","New"),color=Color.White,fontWeight=FontWeight.Bold)}
            }
            val annScrollState=rememberScrollState();val annScrollFocus=remember{FocusRequester()};val annScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(annScrollFocus)};if(showEditor){
                Column(Modifier.weight(1f).fillMaxWidth().focusRequester(annScrollFocus).focusable().windowsSmoothScroll(annScrollState,annScrollScope).verticalScroll(annScrollState).padding(horizontal=14.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                    val isMaintenanceAuto = autoMode=="lastN" || autoMode=="last24h"
                    val isStandalone = chosenTimestamp.isBlank() && !isMaintenanceAuto
                    val previewBody = if(isStandalone) shortText.ifBlank{ body.take(160) } else body
                    val linkTrimmed=websiteLink.trim()
                    val linkInvalid=linkTrimmed.isNotBlank() && !(linkTrimmed.startsWith("http://",true)||linkTrimmed.startsWith("https://",true))
                    val validationMessage = when{
                        !isStandalone && autoMode=="manual" && chosenTimestamp.isBlank() -> ar("اختر عمل صيانة من القائمة أو غيّر النوع إلى خبر مستقل","Pick a maintenance record or switch to standalone")
                        !isStandalone && autoMode=="lastN" -> ar("سيُعرض آخر $autoCount أعمال تلقائيًا من الأحدث.","The latest $autoCount works will be shown automatically.")
                        !isStandalone && autoMode=="last24h" -> ar("سيُعرض كل ما جاء خلال آخر 24 ساعة من الأحدث.","Everything from the last 24 hours will be shown, newest first.")
                        isStandalone && body.isBlank() -> ar("اكتب نص المقال.","Write the article text.")
                        else -> ""
                    }
                    AnnouncementLivePreview(title=resolvedTitle,body=previewBody,work=chosenWork,person=linked?.person.orEmpty(),date=linked?.let{formatAnnouncementTimestamp(it.raw.optString("timestamp",it.date),false)}.orEmpty(),imageUrl=imageUrl,standalone=isStandalone)
                    AnnouncementSectionHeader(1,ar("نوع الإعلان","Announcement type"),ar("اختر: عمل صيانة يفتح سجلًا، أو خبر وتوعية يُقرأ في تفاصيل منظمة.","Pick: maintenance opens a record, or news/awareness opens an organized article."),Color(0xFF1769AA))
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(ar("يرتبط بـ","Link to"),Modifier.weight(1f),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);FilterChip(selected=isStandalone,onClick={chosenTimestamp="";autoMode="manual"},label={Text(ar("خبر مستقل","Standalone"))});Spacer(Modifier.width(6.dp));FilterChip(selected=!isStandalone,onClick={if(!isMaintenanceAuto){if(eligible.isNotEmpty()&&chosenTimestamp.isBlank())chosenTimestamp=eligible.first().raw.optString("timestamp",eligible.first().date)}},label={Text(ar("عمل صيانة","Maintenance"))})}
                    if(!isStandalone){
                        AnnouncementSectionHeader(2,ar("وضع الصيانة","Maintenance mode"),ar("يدوي لعمل واحد، أو تلقائي لآخر N / آخر 24 ساعة (كل الأعمال — مهم للمتابعة).","Manual for one record, or automatic latest N / last 24h (all works — important for follow-up)."),Color(0xFF1A8DA8))
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(ar("وضع العرض","Display mode"),Modifier.weight(1f),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);FilterChip(selected=autoMode=="manual",onClick={autoMode="manual";if(eligible.isNotEmpty()&&chosenTimestamp.isBlank())chosenTimestamp=eligible.first().raw.optString("timestamp",eligible.first().date)},label={Text(ar("يدوي","Manual"))});Spacer(Modifier.width(4.dp));FilterChip(selected=autoMode=="lastN",onClick={autoMode="lastN"},label={Text(ar("تلقائي آخر N","Auto latest N"))});Spacer(Modifier.width(4.dp));FilterChip(selected=autoMode=="last24h",onClick={autoMode="last24h"},label={Text(ar("آخر 24 ساعة","Last 24h"))})}
                        if(autoMode=="lastN"){
                            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(ar("عدد البطاقات","Card count"),Modifier.weight(1f),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface);listOf(1,3,5,10).forEach{n->FilterChip(selected=autoCount==n,onClick={autoCount=n},label={Text(n.toString())});Spacer(Modifier.width(4.dp))}}
                        }
                        if(autoMode=="last24h"){
                            Text(ar("يعرض تلقائيًا كل أعمال آخر 24 ساعة من الأحدث، بلا اختصار — مهمة لمتابعة المستجدات.","Automatically shows all works from the last 24 hours, newest first, in full — important for follow-up."),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surface).padding(horizontal=12.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(ar("الضغط يفتح السجل مباشرة","Tap opens the record directly"),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(ar("أوقفه = للعرض فقط بدون فتح السجل","Off = display only, no navigation"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Switch(tapOpenRecord,{tapOpenRecord=it})}
                    }
                    if(chosenTimestamp.isNotBlank()){
                        OutlinedTextField(search,{search=it},Modifier.fillMaxWidth().heightIn(min=48.dp),singleLine=true,label={Text(ar("ابحث عن العمل أو الموظف","Search work or employee"))},leadingIcon={Icon(Icons.Default.Search,null)},shape=RoundedCornerShape(14.dp))
                        if(linked!=null){
                            val thumb=maintenanceImageUrls(linked.raw).firstOrNull()
                            Card(shape=RoundedCornerShape(14.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFEAF3FC)),border=BorderStroke(1.dp,Color(0xFF2F79B7).copy(alpha=.24f))){Row(Modifier.fillMaxWidth().padding(9.dp),verticalAlignment=Alignment.CenterVertically){if(thumb!=null)RemoteThumb(thumb,Modifier.size(48.dp).clip(RoundedCornerShape(11.dp)),maxPx=ImageCache.THUMB_PX)else Box(Modifier.size(48.dp).clip(RoundedCornerShape(11.dp)).background(Color(0xFFD8E9F8)),contentAlignment=Alignment.Center){Icon(Icons.Default.Build,null,tint=Color(0xFF24629A))};Column(Modifier.weight(1f).padding(horizontal=9.dp)){Text(chosenWork,fontWeight=FontWeight.Bold,color=Color(0xFF163A63),maxLines=1,overflow=TextOverflow.Ellipsis);Text(ar("المسؤول: ${linked.person.ifBlank{tr("غير محدد","Unspecified")}} · ${formatAnnouncementTimestamp(linked.raw.optString("timestamp",linked.date),false)}","Assigned: ${linked.person.ifBlank{"—"}}"),fontSize=10.sp,color=Color(0xFF48647F),maxLines=1,overflow=TextOverflow.Ellipsis)};IconButton(onClick={chosenTimestamp=""}){Icon(Icons.Default.Close,contentDescription=ar("إلغاء الربط","Clear link"),tint=Color(0xFF48647F))}}}
                        }
                        val linkListState=rememberScrollState();val linkListScope=rememberCoroutineScope();Column(Modifier.fillMaxWidth().heightIn(max=150.dp).focusable().windowsSmoothScroll(linkListState,linkListScope).verticalScroll(linkListState),verticalArrangement=Arrangement.spacedBy(5.dp)){
                            filtered.take(30).forEach{entry->
                                val ts=entry.raw.optString("timestamp",entry.raw.optString("date",""))
                                val work=maintenanceTypeLabel(entry.raw.optString("workType").ifBlank{entry.title},ar)
                                val photo=maintenanceImageUrls(entry.raw).firstOrNull()
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if(ts==chosenTimestamp)Color(0xFFE1F0FF)else MaterialTheme.colorScheme.surface).border(1.dp,if(ts==chosenTimestamp)Color(0xFF2580C6)else MaterialTheme.colorScheme.outlineVariant,RoundedCornerShape(12.dp)).clickable{chosenTimestamp=ts}.padding(7.dp),verticalAlignment=Alignment.CenterVertically){
                                    if(photo!=null)RemoteThumb(photo,Modifier.size(40.dp).clip(RoundedCornerShape(9.dp)),maxPx=ImageCache.THUMB_PX)else Box(Modifier.size(40.dp).clip(RoundedCornerShape(9.dp)).background(Color(0xFFE8EEF5)),contentAlignment=Alignment.Center){Icon(Icons.Default.Build,null,tint=Color(0xFF607B99),modifier=Modifier.size(18.dp))}
                                    Column(Modifier.weight(1f).padding(horizontal=8.dp)){Text(work,fontSize=12.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface,maxLines=1,overflow=TextOverflow.Ellipsis);Text("${entry.person.ifBlank{tr("غير محدد","Unspecified")}}  ·  ${formatAnnouncementTimestamp(ts.ifBlank{entry.date},false)}",fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis)}
                                    if(ts==chosenTimestamp)Icon(Icons.Default.CheckCircle,null,tint=Color(0xFF1976B9),modifier=Modifier.size(19.dp)) else RadioButton(false,{chosenTimestamp=ts},modifier=Modifier.size(28.dp))
                                }
                            }
                            if(filtered.isEmpty())Text(ar("لا توجد أعمال مطابقة للبحث.","No matching work records."),Modifier.padding(8.dp),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    AnnouncementSectionHeader(3,ar("المحتوى","Content"),ar("العنوان والنص والصورة — و للتوعية: النوع الفرعي ورابط الموقع.","Title, text and image — and for awareness: subtype and website link."),Color(0xFF137A52))
                    OutlinedTextField(title,{title=it;publishHint=""},Modifier.fillMaxWidth(),label={Text(ar("عنوان الإعلان","Announcement title"))},singleLine=true,isError=publishHint.isNotBlank()&&body.isBlank()&&imageUrl.isBlank()&&chosenTimestamp.isBlank()&&websiteLink.isBlank(),supportingText=if(publishHint.isNotBlank()&&body.isBlank()&&imageUrl.isBlank()&&chosenTimestamp.isBlank()&&websiteLink.isBlank()){{Text(ar("اكتب عنوانًا للإعلان","Write a title for the announcement"))}}else null,shape=RoundedCornerShape(14.dp))
                    OutlinedTextField(body,{body=it},Modifier.fillMaxWidth(),label={Text(if(chosenTimestamp.isBlank()){ar("تعليمات / نص المقال الكامل للتوعية","Full awareness instructions / article")}else{ar("تفاصيل مختصرة","Short details")})},minLines=if(chosenTimestamp.isBlank())5 else 2,maxLines=if(chosenTimestamp.isBlank())10 else 3,shape=RoundedCornerShape(14.dp))
                    OutlinedButton(onClick={gallery.launch("image/*")},enabled=!busy,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(13.dp)){if(busy)CircularProgressIndicator(Modifier.size(17.dp),strokeWidth=2.dp)else Icon(Icons.Default.PhotoLibrary,null);Spacer(Modifier.width(8.dp));Text(if(imageUrl.isBlank())ar("إضافة صورة إلى الإعلان (اختياري)","Add an image (optional)") else ar("تغيير صورة الإعلان","Change announcement image"))}
                    if(isStandalone){
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(ar("نوع التوعية","Awareness type"),Modifier.weight(1f),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);FilterChip(selected=subtype=="awareness",onClick={subtype="awareness"},label={Text(ar("توعية سلامة","Safety"))});Spacer(Modifier.width(4.dp));FilterChip(selected=subtype=="religious",onClick={subtype="religious"},label={Text(ar("تذكير ديني","Islamic reminder"))})}
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text("",Modifier.weight(1f));FilterChip(selected=subtype=="operation",onClick={subtype="operation"},label={Text(ar("تعليمات تشغيل","Operation"))});Spacer(Modifier.width(4.dp));FilterChip(selected=subtype=="alert",onClick={subtype="alert"},label={Text(ar("تنبيه سريع","Quick alert"))})}
                        OutlinedTextField(websiteLink,{websiteLink=it},Modifier.fillMaxWidth(),label={Text(ar("رابط الموقع (اختياري)","Website link (optional)"))},singleLine=true,shape=RoundedCornerShape(14.dp))
                        if(linkInvalid) Text(ar("رابط الموقع يجب أن يبدأ بـ http:// أو https://","Website link must start with http:// or https://"),fontSize=11.sp,fontWeight=FontWeight.SemiBold,color=Color(0xFF9A6700))
                        else if(linkTrimmed.isNotBlank()){
                            LinkModePicker(linkMode){linkMode=it}
                            if(linkTrimmed.startsWith("http://",true)&&linkMode!="external") Text(ar("الرابط غير مشفّر (http)؛ سيُفتح في متصفح الهاتف.","Unencrypted link (http); it will open in the phone browser."),fontSize=10.sp,fontWeight=FontWeight.SemiBold,color=Color(0xFF9A6700))
                            else Text(ar("عنوان الموقع وصورته يُجلبان تلقائيًا عند الحفظ.","The site's title and image are fetched automatically on save."),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        else Text(ar("مثال: https://example.com — بعد كتابة الرابط اختر طريقة عرضه.","Example: https://example.com — then choose how it opens."),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(shortText,{shortText=it},Modifier.fillMaxWidth(),label={Text(ar("مقدمة قصيرة للبطاقة (تظهر في الرئيسية)","Short card intro (shown on Home)"))},minLines=2,maxLines=3,shape=RoundedCornerShape(14.dp))
                        Text(ar("إذا تركتها فارغة، تُؤخذ من أول سطر في النص الكامل.","If left blank, taken from the first line of the full text."),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        AnnouncementSectionHeader(4,ar("إعدادات العرض","Display settings"),ar("كيف يتصفح المستخدم البطاقة: فتح للقراءة أو للعرض فقط، مع خيارات إبراز.","How users open the card: open for reading or display only, plus highlight options."),Color(0xFF8E66C1))
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surface).padding(horizontal=12.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(ar("الضغط يفتح للقراءة","Tap opens for reading"),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(ar("أوقفه = للعرض فقط بدون فتح التفاصيل","Off = display only, no details"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Switch(tapOpenRecord,{tapOpenRecord=it})}
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surface).padding(horizontal=12.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(ar("تثبيت أعلى","Pin to top"),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(ar("يظهر أولًا دائمًا","Always shown first"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Switch(pinned,{pinned=it})}
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surface).padding(horizontal=12.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(ar("شارة جديد","New badge"),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(ar("تظهر شارة جديد على البطاقة","Shows a New badge on the card"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Switch(showNewBadge,{showNewBadge=it})}
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surface).padding(horizontal=12.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(ar("إظهار التاريخ والمصدر","Show date & source"),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(ar("يظهر التاريخ في بطاقة الرئيسية، والتاريخ والمصدر في التفاصيل","Date on the home card; date and source in details"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Switch(showDateSource,{showDateSource=it})}
                        OutlinedTextField(expiresAt,{expiresAt=it.trim()},Modifier.fillMaxWidth(),label={Text(ar("تاريخ انتهاء الظهور YYYY-MM-DD (اختياري)","Expiry date YYYY-MM-DD (optional)"))},singleLine=true,shape=RoundedCornerShape(14.dp))
                    }
                    if(status.isNotBlank())Text(status,fontSize=11.sp,color=if(imageUrl.isNotBlank())Color(0xFF167B57)else MaterialTheme.colorScheme.error)
                    AnnouncementSectionHeader(5,ar("النشر","Publish"),ar("لملمة سريعة لما اخترته، ثم احفظ في زر واحد.","A quick summary of your choices, then save with one button."),Color(0xFF123E7A))
                    val sumType=if(isStandalone) ar("النوع: خبر وتوعية (يُفتح للقراءة)","Type: News and awareness (opens for reading)") else ar("النوع: عمل صيانة","Type: Maintenance")
                    val sumMode=when(autoMode){"lastN"->ar("الوضع: تلقائي آخر $autoCount","Mode: Auto latest $autoCount");"last24h"->ar("الوضع: تلقائي آخر 24 ساعة (الكل)","Mode: Auto last 24h (all)");else->ar("الوضع: يدوي (عمل واحد)","Mode: Manual (one record)")}
                    val sumTapMaint=if(tapOpenRecord) ar("الضغط: يفتح السجل مباشرة","Tap: opens the record directly") else ar("الضغط: للعرض فقط","Tap: display only")
                    val sumSrc=if(linkTrimmed.isBlank()) ar("رابط الموقع: بدون رابط","Website link: none") else ar("رابط الموقع: "+linkTrimmed.take(60),"Website link: "+linkTrimmed.take(60))
                    val sumTapAws=if(tapOpenRecord) ar("الضغط: يفتح للتوسعة والقراءة","Tap: opens the expanded detail") else ar("الضغط: للعرض فقط","Tap: display only")
                    val sumPub=if(display) ar("النشر: منشور للمستخدمين","Publish: live for users") else ar("النشر: مخفي (مسودة)","Publish: hidden (draft)")
                    Card(shape=RoundedCornerShape(14.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFF0F6FD)),border=BorderStroke(1.dp,Color(0xFF1769AA).copy(alpha=.25f))){Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){
                        Text(ar("لملمة","Summary"),fontWeight=FontWeight.ExtraBold,fontSize=12.sp,color=Color(0xFF123E7A))
                        Text(sumType,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface)
                        if(!isStandalone) Text(sumMode,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface)
                        if(!isStandalone) Text(sumTapMaint,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface)
                        if(isStandalone) Text(sumSrc,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface)
                        if(isStandalone) Text(sumTapAws,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface)
                        Text(sumPub,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface)
                        if(validationMessage.isNotBlank()) Text(validationMessage,fontSize=11.sp,fontWeight=FontWeight.SemiBold,color=Color(0xFF9A6700))
                    }}
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surface).padding(horizontal=12.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(ar("نشر للمستخدمين","Publish to users"),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(ar("يظهر عند فتح الرئيسية فقط","Shown only when Home opens"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Switch(display,{display=it})}
                    Button(onClick={if(title.isBlank()&&body.isBlank()&&imageUrl.isBlank()&&chosenTimestamp.isBlank()&&websiteLink.isBlank()){publishHint=ar("لم يُحفظ: أضف عنوانًا أو نصًا أو صورة أو رابط موقع، أو اربط الإعلان بسجل صيانة.","Not saved: add a title, text, image or website link, or link the announcement to a maintenance record.")}else{publishHint="";onPublish(editingId,chosenTimestamp.takeIf{it.isNotBlank()},title,body,imageUrl,display,autoMode,autoCount,tapOpenRecord,subtype,shortText,pinned,showNewBadge,showDateSource,expiresAt,websiteLink,linkMode){showEditor=false;clearForm()}}},enabled=!busy&&!linkInvalid,modifier=Modifier.fillMaxWidth().height(48.dp),shape=RoundedCornerShape(15.dp)){Text(if(editingId==null)ar("حفظ وإضافة إلى القائمة","Save and add to list") else ar("حفظ التعديلات","Save changes"),fontWeight=FontWeight.Bold)}
                    InlineFormNotice(if(title.isBlank()&&body.isBlank()&&imageUrl.isBlank()&&chosenTimestamp.isBlank()&&websiteLink.isBlank()) publishHint else "")
                }
            } else {
                Column(Modifier.weight(1f).fillMaxWidth().focusRequester(annScrollFocus).focusable().windowsSmoothScroll(annScrollState,annScrollScope).verticalScroll(annScrollState).padding(horizontal=14.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                    Card(shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,Color(0xFF2E78B7).copy(alpha=.2f))){Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(ar("عدد الإعلانات في الرئيسية","Home display count"),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(ar("اختر من 1 إلى 5 بطاقات","Choose 1 to 5 cards"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};IconButton(onClick={onSetDisplayCount((displayCount-1).coerceAtLeast(1))},enabled=displayCount>1){Icon(Icons.Default.RemoveCircleOutline,null,tint=Color(0xFF1769AA))};Surface(shape=RoundedCornerShape(10.dp),color=Color(0xFFE6F2FB)){Text(displayCount.toString(),Modifier.padding(horizontal=13.dp,vertical=6.dp),fontWeight=FontWeight.ExtraBold,color=Color(0xFF15558B))};IconButton(onClick={onSetDisplayCount((displayCount+1).coerceAtMost(5))},enabled=displayCount<5){Icon(Icons.Default.AddCircleOutline,null,tint=Color(0xFF1769AA))}}}
                    Card(shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,Color(0xFF2E78B7).copy(alpha=.2f))){
                        Column(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(ar("تبديل الإعلانات تلقائيًا","Automatically rotate announcements"),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(ar("يظهر إعلان ثم ينتقل للتالي لدى جميع المستخدمين","Shows each ad in turn for all users"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};Switch(checked=autoRotate,onCheckedChange=onSetAutoRotate)}
                            if(autoRotate) Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(ar("مدة ظهور كل إعلان","Time per announcement"),fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface);Text(ar("الثواني قبل الانتقال للإعلان التالي","Seconds before moving to the next ad"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)};IconButton(onClick={onSetRotationInterval((rotationIntervalSeconds-5).coerceAtLeast(5))},enabled=rotationIntervalSeconds>5){Icon(Icons.Default.RemoveCircleOutline,null,tint=Color(0xFF1769AA))};Surface(shape=RoundedCornerShape(10.dp),color=Color(0xFFE6F2FB)){Text("${rotationIntervalSeconds} ${tr("ث","s")}",Modifier.padding(horizontal=11.dp,vertical=6.dp),fontWeight=FontWeight.ExtraBold,color=Color(0xFF15558B))};IconButton(onClick={onSetRotationInterval((rotationIntervalSeconds+5).coerceAtMost(30))},enabled=rotationIntervalSeconds<30){Icon(Icons.Default.AddCircleOutline,null,tint=Color(0xFF1769AA))}}
                        }
                    }
                    if(rows.isEmpty()){
                        Card(shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){Column(Modifier.fillMaxWidth().padding(22.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)){Icon(Icons.Default.Campaign,null,tint=Color(0xFF2C7DB8),modifier=Modifier.size(32.dp));Text(ar("ابدأ بأول إعلان","Create your first announcement"),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(ar("أنشئ إعلانًا مرتبطًا بالصيانة أو خبرًا مستقلًا، ثم راجعه قبل الحفظ.","Create a maintenance update or standalone news, then preview it before saving."),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,textAlign=TextAlign.Center);Button(onClick={newEditor()}){Text(ar("إنشاء إعلان","Create announcement"))}}}
                    }else rows.forEachIndexed{index,item->
                        val id=item.optLong("id")
                        val related=if(item.optString("relatedType")=="maintenance")eligible.firstOrNull{it.raw.optString("timestamp",it.raw.optString("date",""))==item.optString("relatedId")}else null
                        val name=item.optString("title").trim().ifBlank{related?.let{maintenanceTypeLabel(it.raw.optString("workType").ifBlank{it.title},ar)}?:ar("مستجد جديد","Latest update")}
                        val photo=item.optString("imageUrl").takeIf{it.isNotBlank()}?:related?.let{maintenanceImageUrls(it.raw).firstOrNull()}
                        Card(shape=RoundedCornerShape(17.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,Color(0xFF347DB1).copy(alpha=.18f)),elevation=CardDefaults.cardElevation(2.dp)){
                            Row(Modifier.fillMaxWidth().padding(9.dp),verticalAlignment=Alignment.CenterVertically){
                                if(photo!=null)RemoteThumb(photo,Modifier.size(62.dp).clip(RoundedCornerShape(12.dp)),maxPx=ImageCache.THUMB_PX)else Box(Modifier.size(62.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(Color(0xFF1A5795),Color(0xFF2FA1B8)))),contentAlignment=Alignment.Center){Icon(Icons.Default.Campaign,null,tint=Color.White,modifier=Modifier.size(25.dp))}
                                Column(Modifier.weight(1f).padding(horizontal=9.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text(name,Modifier.weight(1f),fontWeight=FontWeight.ExtraBold,fontSize=13.sp,color=MaterialTheme.colorScheme.onSurface,maxLines=1,overflow=TextOverflow.Ellipsis);Surface(shape=CircleShape,color=if(item.optBoolean("enabled",true))Color(0xFFE3F5EC)else MaterialTheme.colorScheme.surfaceVariant){Text(if(item.optBoolean("enabled",true))ar("منشور","Live")else ar("مخفي","Hidden"),Modifier.padding(horizontal=7.dp,vertical=3.dp),fontSize=9.sp,fontWeight=FontWeight.Bold,color=if(item.optBoolean("enabled",true))Color(0xFF137A52)else MaterialTheme.colorScheme.onSurfaceVariant)}};Text(if(related!=null)"${related.person.ifBlank{tr("غير محدد","Unspecified")}} · ${formatAnnouncementTimestamp(related.raw.optString("timestamp",related.date),false)}" else ar("خبر مستقل","Standalone news"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis);if(item.optString("message").isNotBlank())Text(item.optString("message"),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis)}
                            }
                            HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.55f))
                            Row(Modifier.fillMaxWidth().padding(horizontal=4.dp),verticalAlignment=Alignment.CenterVertically){IconButton(onClick={onReorder(id,(index-1).coerceAtLeast(0))},enabled=index>0){Icon(Icons.Default.KeyboardArrowUp,null,tint=Color(0xFF1769AA))};IconButton(onClick={onReorder(id,(index+1).coerceAtMost(rows.lastIndex))},enabled=index<rows.lastIndex){Icon(Icons.Default.KeyboardArrowDown,null,tint=Color(0xFF1769AA))};Spacer(Modifier.weight(1f));IconButton(onClick={onToggle(id,!item.optBoolean("enabled",true))},modifier=Modifier.size(40.dp).clip(CircleShape).background(if(item.optBoolean("enabled",true))Color(0xFFE3F5EC) else MaterialTheme.colorScheme.surfaceVariant)){Icon(if(item.optBoolean("enabled",true))Icons.Default.Visibility else Icons.Default.VisibilityOff,contentDescription=if(item.optBoolean("enabled",true))ar("إخفاء الإعلان","Hide announcement") else ar("إظهار الإعلان","Show announcement"),tint=if(item.optBoolean("enabled",true))Color(0xFF137A52) else Color(0xFF8A9BAE))};IconButton(onClick={edit(item)}){Icon(Icons.Default.Edit,contentDescription=ar("تعديل الإعلان","Edit"),tint=Color(0xFF1769AA))};IconButton(onClick={onDisable(id)}){Icon(Icons.Default.DeleteOutline,contentDescription=ar("حذف الإعلان","Delete"),tint=MaterialTheme.colorScheme.error)}}
                        }
                    }
                    Text(ar("يظهر الإعلان للمستخدمين عند دخول الرئيسية فقط. لا توجد إشعارات هاتف أو Firebase.","Announcements appear when users open Home. No push notifications or Firebase."),Modifier.padding(horizontal=3.dp),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable internal fun AnnouncementLivePreview(title:String,body:String,work:String,person:String,date:String,imageUrl:String,standalone:Boolean){
    val shape=RoundedCornerShape(20.dp)
    Box(Modifier.fillMaxWidth().height(170.dp).shadow(5.dp,shape).clip(shape).background(Brush.linearGradient(listOf(Color(0xFF103B73),Color(0xFF155A98),Color(0xFF082C5A))))){
        if(imageUrl.isNotBlank())RemoteThumb(imageUrl,Modifier.fillMaxSize(),maxPx=768)
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xFF061C38).copy(alpha=.06f),Color(0xFF06254A).copy(alpha=.80f)))))
        Box(Modifier.align(Alignment.TopStart).padding(12.dp).clip(CircleShape).background(Color(0xFF1676D2)).padding(horizontal=10.dp,vertical=6.dp)){Text(if(standalone)tr("خبر وتوعية","News & awareness") else tr("مستجدات الصيانة","Maintenance updates"),fontWeight=FontWeight.Bold,fontSize=10.sp,color=Color.White)}
        Column(Modifier.align(Alignment.CenterEnd).fillMaxWidth(.74f).padding(horizontal=15.dp,vertical=12.dp),horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.spacedBy(6.dp)){
            Text(title.ifBlank{tr("عنوان الإعلان","Announcement title")},fontWeight=FontWeight.ExtraBold,fontSize=19.sp,color=Color.White,maxLines=2,overflow=TextOverflow.Ellipsis,textAlign=TextAlign.End)
            if(body.isNotBlank())Text(body,fontSize=11.sp,color=Color.White.copy(alpha=.94f),maxLines=2,overflow=TextOverflow.Ellipsis,textAlign=TextAlign.End)
            if(work.isNotBlank())Text(listOf(work,person,date).filter{it.isNotBlank()}.joinToString("  ·  "),fontSize=10.sp,color=Color.White.copy(alpha=.9f),maxLines=1,overflow=TextOverflow.Ellipsis,textAlign=TextAlign.End)
        }
        Row(Modifier.align(Alignment.BottomStart).padding(12.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Campaign,null,tint=Color.White,modifier=Modifier.size(15.dp));Text(tr("  معاينة الإعلان","  Announcement preview"),fontSize=10.sp,color=Color.White.copy(alpha=.93f))}
        Box(Modifier.align(Alignment.BottomEnd).padding(12.dp).clip(CircleShape).background(Color.White.copy(alpha=.16f)).padding(horizontal=10.dp,vertical=6.dp)){Text(tr("عرض التفاصيل  ‹","View details  ›"),fontWeight=FontWeight.Bold,fontSize=10.sp,color=Color.White)}
    }
}

@Composable internal fun SettingsScreen(dark:Boolean,english:Boolean,text:(String,String)->String,isAdmin:Boolean,itemCount:Int,scrollState:ScrollState,installedVersion:String,updateStatus:String,latestVersion:String,updateMessage:String,updateProgress:Int,onCheckUpdates:()->Unit,onDownloadUpdate:()->Unit,onInstallUpdate:()->Unit,onDark:()->Unit,onEnglish:()->Unit,keepLastSystem:Boolean,onKeepLastSystem:()->Unit,reduceMotion:Boolean,onReduceMotion:()->Unit,soundEnabled:Boolean,onSoundEnabled:()->Unit,vibrationEnabled:Boolean,vibrationIntensity:Int,vibrationSupported:Boolean,onVibrationEnabled:(Boolean)->Unit,onVibrationIntensity:(Float)->Unit,onAdminDashboard:()->Unit,onAbout:()->Unit,onStorage:()->Unit={},textScale:Float=1f,onTextScale:(Float)->Unit={},fontKey:String="system",fontOptions:List<AppFontOption> = emptyList(),onFont:(String)->Unit={},onBack:()->Unit={}){
    // 1.0.147: صفحة إعدادات موحّدة — أقسام مسطّحة بسطور متطابقة، وكل خيار يفتح نافذة عائمة بنفس الشكل.
    var popup by rememberSaveable { mutableStateOf("") }
    var alertsRev by remember { mutableIntStateOf(0) }
    val ctx = LocalContext.current
    val pct = Math.round(textScale * 100)
    val localizedFontOptions = fontOptions.filter { it.language == "both" || it.language == if (english) "en" else "ar" }
    val selectedFont = localizedFontOptions.firstOrNull { it.key == fontKey }
    fun onOff(v: Boolean) = if (v) text("تشغيل", "On") else text("إيقاف", "Off")
    val themeAccent = Color(0xFF8B5CF6); val sizeAccent = Color(0xFF0EA5E9); val fontAccent = Color(0xFF6366F1)
    val notifAccent = Color(0xFF4F46E5); val adminAccent = Color(0xFF8E66C1); val dataAccent = Color(0xFF0F9D8A)
    val settingsScrollFocus = remember { FocusRequester() }
    val settingsScrollScope = rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(settingsScrollFocus) }
    Column(Modifier.fillMaxSize().focusRequester(settingsScrollFocus).focusable().windowsSmoothScroll(scrollState, settingsScrollScope).verticalScroll(scrollState).padding(horizontal=14.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Card(shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=BlueDeep),elevation=CardDefaults.cardElevation(8.dp)) {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF5B3A92),Color(0xFF7652B5),Color(0xFF9A72CF))))) {
                Box(Modifier.fillMaxWidth().height(3.dp).background(Brush.horizontalGradient(listOf(Color.White.copy(alpha=.55f),Color.Transparent))))
                Row(Modifier.fillMaxWidth().padding(horizontal=17.dp,vertical=15.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(13.dp)) {
                    // 1.0.176/W: زر رجوع واضح — سهمه نحو البداية: يمين في العربية، يسار في الإنجليزية.
                    TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                        Icon(if (english) Icons.Default.ArrowBack else Icons.Default.ArrowForward, contentDescription = text("رجوع", "Back"), tint = Color.White, modifier = Modifier.size(20.dp))
                        Text(text("رجوع", "Back"), color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 2.dp))
                    }
                    Box(Modifier.size(48.dp).shadow(3.dp,RoundedCornerShape(15.dp)).clip(RoundedCornerShape(15.dp)).background(Color.White.copy(alpha=.20f)),contentAlignment=Alignment.Center){Icon(SvgIcons.Sliders,null,tint=Color.White,modifier=Modifier.size(25.dp))}
                    Column { Text(text("ضبط التطبيق","App settings"),fontWeight=FontWeight.ExtraBold,fontSize=20.sp,color=Color.White);Text(text("إعدادات واضحة وموزعة حسب وظيفتها","Settings grouped by purpose"),fontSize=11.sp,color=Color.White.copy(alpha=.9f),modifier=Modifier.padding(top=3.dp)) }
                }
            }
        }
        InventoryUpdateCard(installedVersion,updateStatus,latestVersion,updateMessage,english,updateProgress,onCheckUpdates,onDownloadUpdate,onInstallUpdate)
        SettingsSectionTitle(text("المظهر واللغة", "Appearance & language"), Blue, "appearance")
        SettingsSheet(Blue) {
            SettingsItem(SvgIcons.Moon, themeAccent, text("المظهر", "Theme"), if (dark) text("داكن", "Dark") else text("فاتح", "Light"), first = true) { popup = "theme" }
            SettingsItem(SvgIcons.Globe, Blue, text("لغة الواجهة", "Interface language"), if (english) "English" else "العربية") { popup = "lang" }
            SettingsItem(SvgIcons.TextSize, sizeAccent, text("حجم الخط", "Text size"), if (pct == 100) text("عادي", "Normal") else "$pct%") { popup = "textsize" }
            if (localizedFontOptions.size > 1) SettingsItem(SvgIcons.Font, fontAccent, text("نوع الخط", "Font"), selectedFont?.let { if (english) it.en else it.ar } ?: text("خط النظام", "System font")) { popup = "font" }
        }
        SettingsSectionTitle(text("الإشعارات والصوت", "Notifications & sound"), notifAccent, "alerts")
        SettingsSheet(notifAccent) {
            SettingsItem(SvgIcons.Volume, notifAccent, text("أصوات التطبيق", "App sounds"), onOff(soundEnabled), first = true) { popup = "sound" }
            SettingsItem(SvgIcons.Vibrate, Teal, text("الاهتزاز", "Vibration"), if (!vibrationSupported) text("غير مدعوم", "Unavailable") else if (vibrationEnabled) onOff(true) + " · $vibrationIntensity%" else onOff(false)) { popup = "vibration" }
            // 1.0.149: الأنواع الثمانية ملمومة في سطر واحد — تنبثق قائمتها عند الضغط.
            val offCount = remember(alertsRev) { visibleAlertFamilies().count { !AlertDisplayStore.enabled(ctx, it) } }
            SettingsItem(SvgIcons.Bell, notifAccent, text("أنواع الإشعارات", "Notification types"),
                text("${visibleAlertFamilies().size - offCount} مفعّلة · $offCount موقوفة", "${visibleAlertFamilies().size - offCount} on · $offCount off"),
                valueColor = if (offCount > 0) Warning else Color.Unspecified) { popup = "families" }
        }
        SettingsSectionTitle(text("الحركة والتنقل", "Motion & navigation"), Teal, "motion")
        SettingsSheet(Teal) {
            SettingsItem(SvgIcons.Motion, Teal, text("تقليل الحركة", "Reduce motion"), onOff(reduceMotion), first = true) { popup = "motion" }
            SettingsItem(SvgIcons.Restore, dataAccent, text("فتح آخر قسم", "Reopen last section"), onOff(keepLastSystem)) { popup = "restore" }
        }
        if (isAdmin) {
            SettingsSectionTitle(text("الإدارة", "Administration"), adminAccent, "admin")
            SettingsSheet(adminAccent) {
                // 1.0.177: سطر واحد للأدمن — كل الأدوات والتنبيهات داخل «مركز التحكم» (بلا تكرار في الإعدادات)
                val ctx = androidx.compose.ui.platform.LocalContext.current
                val attention = remember { runCatching { CurrentSession.value?.username?.let { u -> ctx.getSharedPreferences("androidplus_data_cache", android.content.Context.MODE_PRIVATE).getString(controlCenterCacheKey(u), null)?.let { org.json.JSONObject(it) } } }.getOrNull().let { controlCenterAttention(it) } }
                SettingsItem(SvgIcons.Shield, adminAccent, text("مركز التحكم", "Control center"),
                    if (attention > 0) text("$attention أمور تحتاج تدخلًا", "$attention items need attention") else text("التنبيهات والطاقم والحسابات وأدوات الأدمن", "Alerts, crew, accounts and admin tools"),
                    first = true, valueColor = if (attention > 0) Danger else Color.Unspecified, onClick = onAdminDashboard)
            }
        }
        SettingsSectionTitle(text("البيانات والتطبيق", "Data & app"), dataAccent, "data")
        SettingsSheet(dataAccent) {
            SettingsItem(SvgIcons.Database, dataAccent, text("التخزين والمزامنة", "Storage & sync"), text("حجم البيانات والصور وعمليات الانتظار", "Data, images and pending work"), first = true, onClick = onStorage)
            SettingsItem(SvgIcons.Guide, dataAccent, text("دليل الاستخدام", "User guide"), text("شرح كل قسم وخطوات استخدامه", "Every section explained step by step"), first = false) { popup = "guide" }
            // 1.0.170: أزرار الدليل في الرئيسية والأقسام — تختفي بعد 10 أيام استخدام؛ الضغط يخفيها الآن أو يعيدها 10 أيام.
            val guideCtx = LocalContext.current
            SettingsItem(SvgIcons.Eye, dataAccent, text("أزرار الدليل في الشاشات", "Guide buttons on screens"),
                if (GuideButtons.visible) text("ظاهرة · تختفي بعد ${GuideButtons.daysLeft} أيام استخدام · اضغط لإخفائها", "Shown · hide after ${GuideButtons.daysLeft} days of use · tap to hide")
                else text("مخفية · اضغط لإظهارها ${GuideButtons.DAYS} أيام استخدام", "Hidden · tap to show for ${GuideButtons.DAYS} days of use"),
                valueColor = if (GuideButtons.visible) Color.Unspecified else Muted) {
                if (GuideButtons.visible) { GuideButtons.hideNow(guideCtx); showAppToast(text("أُخفيت أزرار الدليل؛ الدليل باقٍ هنا في الإعدادات", "Guide buttons hidden; the guide stays here in Settings")) }
                else { GuideButtons.showAgain(guideCtx); showAppToast(text("ستظهر أزرار الدليل ${GuideButtons.DAYS} أيام استخدام", "Guide buttons will show for ${GuideButtons.DAYS} days of use")) }
            }
            SettingsItem(SvgIcons.Info, dataAccent, text("حول التطبيق", "About"), text("الإصدار $installedVersion والمطوّر", "Version $installedVersion and developer"), onClick = onAbout)
        }
        Spacer(Modifier.height(8.dp))
    }
    val close = { popup = "" }
    // 1.0.150: نفس نقرة الاختيار الموحّدة في التطبيق كله (uiTick).
    val tick: () -> Unit = ::uiTick
    when {
        popup == "theme" -> SettingsPopup(SvgIcons.Moon, themeAccent, text("المظهر", "Theme"), text("اختر مظهر التطبيق", "Choose the app appearance"), close) {
            SettingsChoiceRow(text("فاتح", "Light"), text("خلفيات فاتحة وواضحة نهارًا", "Bright, clear backgrounds"), !dark, themeAccent) { if (dark) onDark() }
            SettingsChoiceRow(text("داكن", "Dark"), text("مريح للعين ليلًا", "Easy on the eyes at night"), dark, themeAccent) { if (!dark) onDark() }
        }
        popup == "lang" -> SettingsPopup(SvgIcons.Globe, Blue, text("لغة الواجهة", "Interface language"), text("لغة القوائم والنصوص", "Language of menus and text"), close) {
            SettingsChoiceRow("العربية", "", !english, Blue) { if (english) onEnglish() }
            SettingsChoiceRow("English", "", english, Blue) { if (!english) onEnglish() }
        }
        popup == "textsize" -> SettingsPopup(SvgIcons.TextSize, sizeAccent, text("حجم الخط", "Text size"), text("تكبير أو تصغير النصوص في كل التطبيق", "Make all text larger or smaller"), close) {
            // السحب يغيّر المعاينة فقط؛ الحجم يُطبَّق عند رفع الإصبع (كما في 1.0.125).
            var draftScale by remember(textScale) { mutableFloatStateOf(textScale) }
            val draftPct = Math.round(draftScale * 100)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("A", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$draftPct%", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = sizeAccent)
                Text("A", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Slider(value = draftScale, onValueChange = { draftScale = Math.round(it * 20) / 20f }, onValueChangeFinished = { if (draftScale != textScale) onTextScale(draftScale) }, valueRange = TEXT_SCALE_MIN..TEXT_SCALE_MAX, steps = 9, modifier = Modifier.fillMaxWidth(), colors = SliderDefaults.colors(thumbColor = sizeAccent, activeTrackColor = sizeAccent))
            Text(text("معاينة: نظام إدارة المخزون والصيانة", "Preview: Inventory & maintenance system"), fontSize = (13f * draftScale / textScale.coerceAtLeast(.5f)).sp, color = MaterialTheme.colorScheme.onSurface)
            if (pct != 100) TextButton(onClick = { onTextScale(1f) }) { Text(text("إرجاع للحجم العادي", "Reset to normal"), color = sizeAccent) }
        }
        popup == "font" -> SettingsPopup(SvgIcons.Font, fontAccent, text("نوع الخط", "Font"), text("تظهر خطوط اللغة الحالية فقط", "Fonts for the current language"), close) {
            localizedFontOptions.forEach { o ->
                val family = remember(o.key) { appFontFamily(ctx, o.key) }
                val sel = o.key == fontKey
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (sel) fontAccent.copy(alpha = .08f) else Color.Transparent).clickable { if (!sel) tick(); onFont(o.key) }.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (english) o.en else o.ar, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, fontFamily = family)
                        Text(if (english) o.sampleEn else o.sampleAr, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, fontFamily = family)
                    }
                    Box(Modifier.size(20.dp).clip(CircleShape).border(2.dp, if (sel) fontAccent else Muted.copy(alpha = .5f), CircleShape), contentAlignment = Alignment.Center) { if (sel) Box(Modifier.size(10.dp).clip(CircleShape).background(fontAccent)) }
                }
            }
        }
        popup == "sound" -> SettingsPopup(SvgIcons.Volume, notifAccent, text("أصوات التطبيق", "App sounds"), text("أصوات الحفظ والحذف والتنبيهات داخل التطبيق", "Save, delete and in-app alert sounds"), close) {
            SettingsSwitchLine(text("الأصوات", "Sounds"), onOff(soundEnabled), soundEnabled, notifAccent) { onSoundEnabled() }
            SettingsNote(text("صوت إشعارات الهاتف يُضبط لكل نوع من قائمة الإشعارات.", "Phone notification sound is set per type in the notifications list."), notifAccent)
        }
        popup == "vibration" -> SettingsPopup(SvgIcons.Vibrate, Teal, text("الاهتزاز", "Vibration"), text("اهتزاز خفيف للحفظ والإلغاء والرفع", "Light feedback for save, cancel and upload"), close) {
            SettingsSwitchLine(text("الاهتزاز", "Vibration"), if (vibrationSupported) onOff(vibrationEnabled) else text("هذا الجهاز لا يدعم الاهتزاز", "Not supported on this device"), vibrationEnabled && vibrationSupported, Teal, enabled = vibrationSupported) { onVibrationEnabled(it) }
            if (vibrationSupported && vibrationEnabled) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text("القوة", "Strength"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Text("$vibrationIntensity%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Teal)
                }
                Slider(value = vibrationIntensity.toFloat(), onValueChange = onVibrationIntensity, valueRange = 10f..100f, steps = 8, modifier = Modifier.fillMaxWidth(), colors = SliderDefaults.colors(thumbColor = Teal, activeTrackColor = Teal))
            }
        }
        popup == "motion" -> SettingsPopup(SvgIcons.Motion, Teal, text("تقليل الحركة", "Reduce motion"), text("حركات أهدأ ومؤشر تحميل ثابت", "Calmer motion and a steady loader"), close) {
            SettingsSwitchLine(text("تقليل الحركة", "Reduce motion"), onOff(reduceMotion), reduceMotion, Teal) { onReduceMotion() }
        }
        popup == "restore" -> SettingsPopup(SvgIcons.Restore, dataAccent, text("فتح آخر قسم", "Reopen last section"), text("استعادة المخزون أو الصيانة عند التشغيل", "Restore inventory or maintenance on launch"), close) {
            SettingsSwitchLine(text("فتح آخر قسم", "Reopen last section"), onOff(keepLastSystem), keepLastSystem, dataAccent) { onKeepLastSystem() }
        }
        popup == "families" -> SettingsPopup(SvgIcons.Bell, notifAccent, text("أنواع الإشعارات", "Notification types"), text("اضغط النوع لتغيير تشغيله وطريقة عرضه", "Tap a type to change it"), close) {
            visibleAlertFamilies().forEachIndexed { i, fam ->
                val on = remember(alertsRev, fam) { AlertDisplayStore.enabled(ctx, fam) }
                val mode = remember(alertsRev, fam) { AlertDisplayStore.mode(ctx, fam) }
                SettingsItem(localAlertIconVector(fam), localAlertColor(fam), localAlertFamilyLabel(fam), if (on) alertModeShort(mode) else text("موقوف", "Off"), first = i == 0, valueColor = if (on) Color.Unspecified else Danger) { popup = "fam:$fam" }
            }
        }
        // إغلاق نافذة النوع يعود إلى قائمة الأنواع.
        popup == "guide" -> HelpGuideScreen(isAdmin = isAdmin, onDismiss = close)
        popup.startsWith("fam:") -> NotificationFamilyPopup(popup.removePrefix("fam:"), text, onChanged = { alertsRev++ }, onDismiss = { popup = "families" })
    }
}

/**
 * 1.0.109: بطاقة التحديث المختصرة — سطر واحد أنيق في الحالة العادية:
 * أيقونة بحلقة متحركة أثناء الفحص، رقم الإصدار، حالة قصيرة، وزر فحص دائري.
 * تتمدد فقط عند وجود إصدار جديد (زر «تحديث») أو عند الخطأ (زر «إعادة»).
 */
@Composable internal fun InventoryUpdateCard(installedVersion:String,status:String,latestVersion:String,message:String,english:Boolean,progress:Int,onCheck:()->Unit,onDownload:()->Unit,onInstall:()->Unit){
    fun t(ar:String,en:String)=if(english)en else ar
    // 1.0.173: تنزيل Android DownloadManager — الحلقة المتموجة أثناء التنزيل، و«تثبيت» عند الاكتمال.
    val downloading=status=="downloading"
    val available=status=="available"||status=="downloaded"||downloading
    val busy=status=="checking"
    val accent=when(status){"available","downloaded","downloading"->Color(0xFF00A889);"error"->Color(0xFFD65353);"current"->Teal;else->Color(0xFF4D73D9)}
    val reduceMotion=LocalReduceMotion.current
    val spin=rememberInfiniteTransition(label="update_ring")
    val pulse by spin.animateFloat(.55f,1f,infiniteRepeatable(tween(900),RepeatMode.Reverse),label="update_dot")
    val shape=RoundedCornerShape(22.dp)
    Column(Modifier.fillMaxWidth().clip(shape)
        .background(if(available) Brush.linearGradient(listOf(Color(0xFF0E7C66),Color(0xFF14A37F),Color(0xFF3DBE9A))) else Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface,MaterialTheme.colorScheme.surface)))
        .border(1.dp,if(available)Color.Transparent else accent.copy(alpha=.22f),shape)
        .animateContentSize().padding(horizontal=12.dp,vertical=10.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            // أيقونة: حلقة دوّارة أثناء الفحص، ونقطة نابضة عند وجود تحديث
            Box(Modifier.size(42.dp),contentAlignment=Alignment.Center){
                if(busy) CircularProgressIndicator(Modifier.size(42.dp),strokeWidth=2.dp,color=accent.copy(alpha=.6f))
                if(downloading) WavyDownloadRing(progress,Modifier.size(42.dp),Color.White,indeterminate=progress<=0)
                Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(if(available)Color.White.copy(alpha=.18f) else accent.copy(alpha=.12f)),contentAlignment=Alignment.Center){
                    Icon(when(status){"available"->Icons.Default.NewReleases;"downloading"->Icons.Default.Download;"downloaded"->Icons.Default.Verified;"current"->Icons.Default.Verified;"error"->Icons.Default.CloudOff;else->Icons.Default.SystemUpdateAlt},null,tint=if(available)Color.White else accent,modifier=Modifier.size(19.dp))
                }
                if(status=="available") Box(Modifier.align(Alignment.TopEnd).size(10.dp).graphicsLayer{ alpha=if(reduceMotion)1f else pulse }.clip(CircleShape).background(Color(0xFFFFD54F)))
            }
            Column(Modifier.weight(1f).padding(horizontal=10.dp)){
                Text(if(available) t("إصدار جديد $latestVersion","New version $latestVersion") else t("الإصدار $installedVersion","Version $installedVersion"),
                    fontSize=14.sp,fontWeight=FontWeight.ExtraBold,color=if(available)Color.White else MaterialTheme.colorScheme.onSurface)
                Text(when(status){
                        "available"->t("من $installedVersion · اضغط للتنزيل","From $installedVersion · tap to download")
                        "downloading"->t("جارٍ التنزيل ${progress}%","Downloading ${progress}%")
                        "downloaded"->t("اكتمل التنزيل · جاهز للتثبيت","Downloaded · ready to install")
                        "current"->t("محدّث ✓","Up to date ✓")
                        "checking"->t("جارٍ الفحص…","Checking…")
                        "error"->t("تعذر الفحص","Couldn't check")
                        else->t("اضغط للفحص عن تحديث","Tap to check for updates")
                    },fontSize=11.sp,color=if(available)Color.White.copy(alpha=.88f) else MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            if(available&&!downloading) Button(onClick=if(status=="downloaded")onInstall else onDownload,shape=RoundedCornerShape(14.dp),contentPadding=PaddingValues(horizontal=14.dp,vertical=8.dp),colors=ButtonDefaults.buttonColors(containerColor=Color.White,contentColor=Color(0xFF0E7C66))){
                Icon(if(status=="downloaded")Icons.Default.Verified else Icons.Default.Download,null,modifier=Modifier.size(17.dp));Text(if(status=="downloaded")t("تثبيت","Install") else t("تحديث","Update"),Modifier.padding(start=5.dp),fontWeight=FontWeight.ExtraBold)
            } else if(!downloading) IconButton(onClick=onCheck,enabled=!busy,modifier=Modifier.size(40.dp).clip(CircleShape).background(accent.copy(alpha=.10f))){
                Icon(Icons.Default.Refresh,t("تحقق من التحديثات","Check for updates"),tint=accent,modifier=Modifier.size(20.dp))
            }
        }
        // تفاصيل تظهر عند الحاجة فقط
        if(status=="error" && message.isNotBlank()) Text(message,Modifier.padding(start=52.dp,top=4.dp),fontSize=10.sp,lineHeight=14.sp,color=Danger)
        if(downloading) LinearProgressIndicator(progress={progress/100f},Modifier.padding(start=52.dp,top=6.dp).fillMaxWidth().clip(CircleShape),color=Color.White,trackColor=Color.White.copy(alpha=.25f))
        if(available) Text(if(status=="downloaded") t("اضغط «تثبيت» لتظهر نافذة تثبيت أندرويد — بياناتك تبقى كما هي.","Tap Install to open Android's installer — your data stays.") else t("ينزّل مدير Android الملف في الخلفية، ثم ثبّته — بياناتك تبقى كما هي.","Android DownloadManager downloads in the background — your data stays."),
            Modifier.padding(start=52.dp,top=4.dp),fontSize=10.sp,lineHeight=14.sp,color=Color.White.copy(alpha=.85f))
    }
}

@Composable internal fun SettingsGroup(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,accent:Color,content:@Composable ColumnScope.()->Unit){Card(shape=RoundedCornerShape(23.dp),border=BorderStroke(1.dp,accent.copy(alpha=.19f)),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),elevation=CardDefaults.cardElevation(3.dp)){Column(Modifier.padding(13.dp)){Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.padding(bottom=7.dp)){Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(accent.copy(alpha=.2f),accent.copy(alpha=.08f)))),contentAlignment=Alignment.Center){Icon(icon,null,tint=accent)};Text(title,fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.onSurface,modifier=Modifier.padding(horizontal=10.dp))};content()}}}
@Composable internal fun SettingsAction(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,subtitle:String,color:Color,onClick:()->Unit){Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick=onClick).padding(horizontal=6.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(color,color.copy(alpha=.82f)))),contentAlignment=Alignment.Center){Icon(icon,null,tint=Color.White)};Column(Modifier.weight(1f).padding(horizontal=11.dp)){Text(title,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(subtitle,fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,lineHeight=16.sp)};Icon(Icons.Default.ChevronLeft,null,tint=MaterialTheme.colorScheme.onSurfaceVariant)}}

@Composable internal fun AboutDialog(text:(String,String)->String,onDismiss:()->Unit){
    val ctx=LocalContext.current
    val version=remember{try{ctx.packageManager.getPackageInfo(ctx.packageName,0).versionName?:"—"}catch(_:Exception){"—"}}
    val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)}
    AlertDialog(onDismissRequest=onDismiss,shape=RoundedCornerShape(28.dp),containerColor=dialogSurface(),title={Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.verticalGradient(listOf(Blue.copy(alpha=.14f),Cyan.copy(alpha=.06f),Color.Transparent))).padding(vertical=12.dp)){Box(Modifier.size(66.dp).clip(RoundedCornerShape(21.dp)).background(Brush.linearGradient(listOf(Blue,Cyan))),contentAlignment=Alignment.Center){Icon(SvgIcons.Inventory,null,tint=Color.White,modifier=Modifier.size(33.dp))};Text("النظام المتكامل-مخزن وصيانة",fontWeight=FontWeight.Black,fontSize=22.sp,modifier=Modifier.padding(top=8.dp));Text(text("إدارة المخزون والصيانة بواجهة ذكية وسهلة","Inventory and maintenance with a simple, smart interface"),fontSize=11.sp,color=Muted,textAlign=TextAlign.Center)}},text={DialogNoticeHost();Column(Modifier.fillMaxWidth().heightIn(max=520.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState),verticalArrangement=Arrangement.spacedBy(8.dp)){
        DetailValue(text("الإصدار الحالي","Current build"),version);DetailValue(text("المطوّر","Developer"),text("الحواس · تطوير وتصميم النظام","Alhwas · System design & development"));
        Text(text("حول البرنامج","About"),fontWeight=FontWeight.Bold,color=Blue);Text(text("برنامج لإدارة المخزون وأعمال الصيانة، مع أدوات عملية للوصول إلى البيانات وإدارتها.","A tool for managing inventory and maintenance work, with practical ways to access and manage data."),fontSize=12.sp,color=Ink,lineHeight=19.sp)
        Text(text("مميزات الإصدار","Release features"),fontWeight=FontWeight.Bold,color=Blue);Text("• ${text("واجهة حديثة","Modern interface")}  • ${text("إدارة المخزون","Inventory management")}  • ${text("قسم الصيانة","Maintenance section")}  • ${text("حفظ البيانات","Data saving")}  • ${text("دعم العربية والإنجليزية","Arabic and English support")}",fontSize=12.sp,color=Ink,lineHeight=20.sp)
        DetailValue(text("واجهة التطبيق","Application UI"),text("أندرويد","Android"));Text(text("تختلف بعض الوظائف التي تعتمد على واجهات خدمة غير متاحة في هذا الإصدار.","Some functions that depend on unavailable service routes differ from the original."),fontSize=10.sp,color=Muted)
    }},confirmButton={TextButton(onClick=onDismiss){Text(text("إغلاق","Close"))}})
}

// 1.0.113: المسمى الوظيفي جزء من الحساب (يشمل المخزون والصيانة وتسليم الشفت).
@Composable internal fun JobTitleField(value:String,onValue:(String)->Unit,suggestions:List<String>,text:(String,String)->String){
    OutlinedTextField(value,{onValue(it.take(60))},Modifier.fillMaxWidth(),singleLine=true,label={Text(text("المسمى الوظيفي","Job title"))},placeholder={Text(text("مثل: دريك مان","e.g. Derrickman"))})
    val opts=(DefaultJobTitles.map{it.second}+suggestions).map{it.trim()}.filter{it.isNotBlank()}.distinct()
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)){
        opts.forEach{o->FilterChip(value==o,{onValue(if(value==o)"" else o)},label={Text(jobTitleDisplay(o,appEnglish),fontSize=12.sp)})}
    }
}
@Composable internal fun AccountDialog(text:(String,String)->String,onDismiss:()->Unit,onSave:(String,String,String,String,String,AccountAccess)->Unit,titleSuggestions:List<String> = emptyList()){var access by remember{mutableStateOf(AccountAccess())};var shiftCode by remember{mutableStateOf("")};var name by remember{mutableStateOf("")};var jobTitle by remember{mutableStateOf("")};var secret by remember{mutableStateOf("")};val section="both";val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)};AlertDialog(onDismissRequest=onDismiss,title={Text(text("إضافة حساب موحّد","Add unified account"))},text={DialogNoticeHost();Column(Modifier.fillMaxWidth().heightIn(max=560.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState),verticalArrangement=Arrangement.spacedBy(8.dp)){FormField(text("اسم الحساب","Account name"),name,{name=it});PasswordField(secret,{secret=it},text("كلمة المرور / PIN","Password / PIN"),text);JobTitleField(jobTitle,{jobTitle=it},titleSuggestions,text);ShiftCodeField(shiftCode,{shiftCode=it},text);AccountAccessField(access,{access=it},text)}},confirmButton={TextButton(onClick={if(name.isNotBlank()&&secret.isNotBlank())onSave(name,secret,section,jobTitle.trim(),shiftCode,access)}){Text(text("إضافة","Add"))}},dismissButton={TextButton(onClick=onDismiss){Text(text("إلغاء","Cancel"))}})}
@Composable internal fun BackupDialog(itemCount:Int,text:(String,String)->String,onDismiss:()->Unit,onCloudSave:()->Unit,onLocalSave:()->Unit){
    AlertDialog(
        onDismissRequest=onDismiss,
        title={Text(text("حفظ نسخة احتياطية","Save a backup"),fontWeight=FontWeight.Bold)},
        text={DialogNoticeHost();Column(verticalArrangement=Arrangement.spacedBy(9.dp)){
            Text(text("تتضمن البيانات المحمّلة حالياً $itemCount صنفاً. النسخة الاحتياطية المتاحة هنا تخص المخزون فقط.","Currently loaded data contains $itemCount items. The backup methods here cover inventory only."),fontSize=13.sp)
            Text(text("اختر مكان الحفظ:","Choose where to save:"),fontWeight=FontWeight.SemiBold,fontSize=13.sp)
            SettingsAction(SvgIcons.Cloud,text("حفظ على الخدمة الحالية","Save to current service"),text("يرفع نسخة المخزون إلى مسار النسخ الاحتياطي الحالي؛ يتطلب الإنترنت.","Saves inventory through the existing backup route; internet required."),Cyan,onCloudSave)
            SettingsAction(SvgIcons.Download,text("حفظ ملف JSON على الجهاز","Save JSON file on device"),text("يحفظ الأصناف المحمّلة محلياً دون اتصال؛ لا يتضمن كلمات مرور أو حسابات.","Saves the loaded items locally, even offline; excludes passwords and accounts."),Blue,onLocalSave)
        }},
        confirmButton={TextButton(onClick=onDismiss){Text(text("إغلاق","Close"))}}
    )
}


// ───── 1.0.107: صفحة «التخزين والمزامنة» ─────
internal fun dirBytes(f: java.io.File): Long = if (!f.exists()) 0L else if (f.isFile) f.length() else (f.listFiles()?.sumOf { dirBytes(it) } ?: 0L)
internal fun dirFiles(f: java.io.File): Int = if (!f.exists()) 0 else if (f.isFile) 1 else (f.listFiles()?.sumOf { dirFiles(it) } ?: 0)
internal fun humanBytes(b: Long): String = when {
    b >= 1024L * 1024 * 1024 -> String.format(Locale.ROOT, "%.1f GB", b / (1024.0 * 1024 * 1024))
    b >= 1024L * 1024 -> String.format(Locale.ROOT, "%.1f MB", b / (1024.0 * 1024))
    b >= 1024L -> String.format(Locale.ROOT, "%.0f KB", b / 1024.0)
    else -> "$b B"
}

@Composable internal fun StorageDialog(account: String, prefs: android.content.SharedPreferences, itemCount: Int, maintenanceCount: Int, handoverCount: Int,
    text: (String, String) -> String, onRedownload: () -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var refreshKey by remember { mutableIntStateOf(0) }
    var dataBytes by remember { mutableStateOf(-1L) }
    var imageBytes by remember { mutableStateOf(-1L) }
    var imageFiles by remember { mutableIntStateOf(0) }
    var queuedPhotoBytes by remember { mutableStateOf(0L) }
    var queuedPhotos by remember { mutableIntStateOf(0) }
    var pending by remember { mutableIntStateOf(0) }
    var problems by remember { mutableIntStateOf(0) }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmRedownload by remember { mutableStateOf(false) }
    LaunchedEffect(refreshKey) {
        withContext(Dispatchers.IO) {
            val files = ctx.filesDir
            dataBytes = dirBytes(java.io.File(files, "data_cache"))
            val img = java.io.File(files, "remote_images"); imageBytes = dirBytes(img); imageFiles = dirFiles(img)
            val hp = java.io.File(files, "handover_photos"); queuedPhotoBytes = dirBytes(hp); queuedPhotos = dirFiles(hp)
            val ops = readOfflineOutbox(prefs, account.trim())
            pending = ops.size; problems = ops.count { isQueueProblem(it) }
        }
    }
    fun syncLabel(what: String): String {
        val full = prefs.getLong(deltaFullAtKey(account, what), 0L)
        val partial = prefs.getString(deltaCursorKey(account, what), null).orEmpty().isNotBlank()
        if (full == 0L) return text("تنزيل كامل في كل تحديث", "Full download every refresh")
        val hours = ((System.currentTimeMillis() - full) / 3_600_000L).coerceAtLeast(0)
        return if (partial) text("التغييرات فقط · آخر تنزيل كامل قبل $hours س", "Changes only · last full download ${hours}h ago") else text("تنزيل كامل", "Full download")
    }
    @Composable fun StatRow(icon: ImageVector, color: Color, title: String, value: String, sub: String = "") {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = .07f)).padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = .15f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = color, modifier = Modifier.size(18.dp)) }
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                if (sub.isNotBlank()) Text(sub, fontSize = 11.sp, color = Muted)
            }
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = color)
        }
    }
    val stoScrollState=rememberScrollState();val stoScrollFocus=remember{FocusRequester()};val stoScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(stoScrollFocus)};AlertDialog(onDismissRequest = onDismiss, shape = RoundedCornerShape(26.dp), containerColor = dialogSurface(),
        icon = { Icon(SvgIcons.Cloud, null, tint = Teal) },
        title = { Text(text("التخزين والمزامنة", "Storage & sync"), fontWeight = FontWeight.ExtraBold) },
        text = {DialogNoticeHost(); Column(Modifier.heightIn(max = 520.dp).focusRequester(stoScrollFocus).focusable().windowsSmoothScroll(stoScrollState,stoScrollScope).verticalScroll(stoScrollState), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            fun size(b: Long) = if (b < 0) "…" else humanBytes(b)
            StatRow(Icons.Default.Inventory2, Blue, text("بيانات العمل", "Work data"), size(dataBytes),
                text("$itemCount صنف · $maintenanceCount سجل صيانة · $handoverCount تسليم", "$itemCount items · $maintenanceCount maintenance · $handoverCount handovers"))
            StatRow(Icons.Default.PhotoLibrary, Color(0xFF8E66C1), text("الصور المؤقتة", "Cached photos"), size(imageBytes), text("$imageFiles صورة · تُنزَّل من جديد عند الحاجة", "$imageFiles photos · re-downloaded when needed"))
            StatRow(Icons.Default.CloudUpload, if (problems > 0) Danger else if (pending > 0) Warning else Success, text("عمليات الانتظار", "Pending work"),
                if (pending == 0) "✓" else "$pending",
                when { problems > 0 -> text("$problems تحتاج مراجعة", "$problems need attention"); pending > 0 -> text("تُرسل تلقائيًا عند توفر الإنترنت", "Sent automatically when online"); else -> text("كل شيء مُرسل", "Everything is sent") })
            if (queuedPhotos > 0) StatRow(Icons.Default.PhotoCamera, Warning, text("صور بانتظار الرفع", "Photos waiting to upload"), humanBytes(queuedPhotoBytes), text("$queuedPhotos صورة", "$queuedPhotos photos"))
            StatRow(Icons.Default.Sync, Teal, text("مزامنة الصيانة", "Maintenance sync"), "", syncLabel("maintenance"))
            StatRow(Icons.Default.Sync, Teal, text("مزامنة المخزون", "Inventory sync"), "", syncLabel("inventory"))
            Spacer(Modifier.height(2.dp))
            OutlinedButton(onClick = { confirmClear = true }, enabled = imageBytes > 0, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Default.DeleteOutline, null, modifier = Modifier.size(18.dp)); Text(text("مسح الصور المؤقتة", "Clear cached photos"), Modifier.padding(start = 6.dp))
            }
            OutlinedButton(onClick = { confirmRedownload = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp)); Text(text("إعادة تنزيل البيانات كاملة", "Re-download all data"), Modifier.padding(start = 6.dp))
            }
            Text(text("عمليات الانتظار والصور التي لم تُرفع بعد لا تُمسح أبدًا من هنا.", "Pending work and photos not yet uploaded are never cleared here."), fontSize = 11.sp, color = Muted)
        } },
        confirmButton = { TextButton(onClick = onDismiss) { Text(text("إغلاق", "Close")) } })
    if (confirmClear) AlertDialog(onDismissRequest = { confirmClear = false },
        title = { Text(text("مسح الصور المؤقتة؟", "Clear cached photos?"), fontWeight = FontWeight.Bold) },
        text = {DialogNoticeHost(); Text(text("تُحذف نسخ الصور المحفوظة في الجهاز فقط، وتُنزَّل من جديد عند فتحها. الصور على الخادم لا تتأثر.", "Only local copies are removed; they download again when opened. Photos on the server are not affected.")) },
        confirmButton = { Button(onClick = { confirmClear = false; scope.launch(Dispatchers.IO) {
            java.io.File(ctx.filesDir, "remote_images").listFiles()?.forEach { runCatching { it.deleteRecursively() } }
            withContext(Dispatchers.Main) { refreshKey++ }
        } }, shape = RoundedCornerShape(14.dp)) { Text(text("مسح", "Clear")) } },
        dismissButton = { TextButton(onClick = { confirmClear = false }) { Text(text("إلغاء", "Cancel")) } })
    if (confirmRedownload) AlertDialog(onDismissRequest = { confirmRedownload = false },
        title = { Text(text("إعادة تنزيل البيانات؟", "Re-download all data?"), fontWeight = FontWeight.Bold) },
        text = {DialogNoticeHost(); Text(text("يُنزَّل المخزون والصيانة كاملين من الخادم. استخدمه إذا ظهر لك شيء غير محدّث. عمليات الانتظار لا تتأثر.", "Inventory and maintenance are downloaded in full. Use it if something looks out of date. Pending work is not affected.")) },
        confirmButton = { Button(onClick = { confirmRedownload = false; onRedownload() }, shape = RoundedCornerShape(14.dp)) { Text(text("إعادة التنزيل", "Re-download")) } },
        dismissButton = { TextButton(onClick = { confirmRedownload = false }) { Text(text("إلغاء", "Cancel")) } })
}


// ───── 1.0.108: سجل الأعطال (للمشرف) ─────
internal fun errorSectionLabel(section: String, text: (String, String) -> String): String = when (section) {
    "inventory" -> text("المخزون", "Inventory"); "maintenance" -> text("الصيانة", "Maintenance"); "handover" -> text("تسليم الشفت", "Shift handover")
    "settings" -> text("الإعدادات", "Settings"); "accounts" -> text("الحسابات", "Accounts"); "background" -> text("الخلفية", "Background")
    "home" -> text("الرئيسية", "Home"); else -> section.ifBlank { text("التطبيق", "App") }
}

@Composable internal fun ErrorLogDialog(session: Session, focus: String, text: (String, String) -> String, onDismiss: () -> Unit) {
    val errStackState=rememberScrollState();val errStackScope=rememberCoroutineScope()
    val scope = rememberCoroutineScope()
    val errListState = rememberLazyListState()
    val errListFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { safeRequestScrollFocus(errListFocus) }
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    var reload by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var failure by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf(emptyList<JSONObject>()) }
    var summary by remember { mutableStateOf(JSONObject()) }
    var filter by remember { mutableStateOf("open") }
    var expanded by remember { mutableStateOf(focus) }
    var busy by remember { mutableStateOf("") }
    var toast by remember { mutableStateOf("") }
    LaunchedEffect(reload) {
        loading = true; failure = ""
        try {
            val j = Api.request("/errors", session = session)
            val a = j.optJSONArray("errors") ?: JSONArray()
            rows = (0 until a.length()).mapNotNull { a.optJSONObject(it) }
            summary = j.optJSONObject("summary") ?: JSONObject()
        } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) {
            failure = e.message ?: text("تعذر تحميل السجل", "Could not load the log")
        }
        loading = false
    }
    LaunchedEffect(toast) { if (toast.isNotBlank()) { kotlinx.coroutines.delay(1800); toast = "" } }
    fun act(fp: String, action: String) {
        busy = fp
        scope.launch {
            try { Api.request("/errors/$fp/$action", "POST", JSONObject(), session); reload++
                toast = when (action) { "fixed" -> text("عُلّم كمُصلَح", "Marked as fixed"); "reopen" -> text("أُعيد فتحه", "Reopened"); else -> text("حُذف", "Deleted") }
            } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) { toast = e.message ?: text("تعذر التنفيذ", "Failed") }
            busy = ""
        }
    }
    fun details(e: JSONObject): String = buildString {
        appendLine("[${if (e.optString("kind") == "crash") "CRASH" else "ERROR"}] ${e.optString("message")}")
        appendLine("Section: ${e.optString("section")} · Count: ${e.optInt("count")}")
        appendLine("Users: ${(0 until (e.optJSONArray("users")?.length() ?: 0)).joinToString { e.optJSONArray("users")!!.optString(it) }}")
        appendLine("Devices: ${(0 until (e.optJSONArray("devices")?.length() ?: 0)).joinToString { e.optJSONArray("devices")!!.optString(it) }}")
        appendLine("Versions: ${(0 until (e.optJSONArray("versions")?.length() ?: 0)).joinToString { e.optJSONArray("versions")!!.optString(it) }}")
        appendLine("First: ${e.optString("firstSeen")} · Last: ${e.optString("lastSeen")}")
        appendLine("Fingerprint: ${e.optString("fingerprint")}")
        appendLine()
        append(e.optString("stack"))
    }
    val shown = remember(rows, filter, focus) {
        rows.filter { filter == "all" || it.optString("status") == filter }
            .sortedByDescending { if (it.optString("fingerprint") == focus) 1 else 0 }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {DialogNoticeHost();
        PatternColumn(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), Color(0xFFB91C1C), Color(0xFFDC2626)))).statusBarsPadding()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, text("إغلاق", "Close"), tint = Color.White) }
                    Column(Modifier.weight(1f)) {
                        Text(text("سجل الأعطال", "Error log"), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text(text("أعطال التطبيق عند الموظفين، مجمّعة حسب النوع", "App errors from every device, grouped by type"), fontSize = 11.sp, color = Color.White.copy(alpha = .85f))
                    }
                    if (loading) CircularProgressIndicator(Modifier.padding(end = 10.dp).size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    else IconButton(onClick = { reload++ }) { Icon(Icons.Default.Refresh, text("تحديث", "Refresh"), tint = Color.White) }
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(state = errListState, modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().focusRequester(errListFocus).focusable().windowsSmoothListScroll(errListState, scope), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item(key = "summary") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(Triple(text("مفتوحة", "Open"), summary.optInt("open"), Danger), Triple(text("اليوم", "Today"), summary.optInt("today"), Warning), Triple(text("هذا الأسبوع", "This week"), summary.optInt("week"), Blue)).forEach { (label, n, c) ->
                                Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(c.copy(alpha = .09f)).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$n", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = c); Text(label, fontSize = 11.sp, color = Muted)
                                }
                            }
                        }
                    }
                    item(key = "filters") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("open" to text("مفتوحة", "Open"), "fixed" to text("تم إصلاحها", "Fixed"), "all" to text("الكل", "All")).forEach { (k, label) ->
                                FilterChip(filter == k, { filter = k }, label = { Text(label) })
                            }
                        }
                    }
                    if (failure.isNotBlank()) item(key = "failure") { Text(failure, color = Danger, fontSize = 13.sp) }
                    if (!loading && failure.isBlank() && shown.isEmpty()) item(key = "empty") {
                        Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CheckCircle, null, tint = Success, modifier = Modifier.size(46.dp))
                            Text(if (filter == "open") text("لا أعطال مفتوحة 🎉", "No open errors 🎉") else text("لا شيء هنا", "Nothing here"), Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                    items(shown, key = { "err-" + it.optString("fingerprint") }, contentType = { "error-card" }) { e ->
                        val fp = e.optString("fingerprint")
                        val crash = e.optString("kind") == "crash"
                        val fixed = e.optString("status") == "fixed"
                        val color = if (fixed) Success else if (crash) Danger else Warning
                        val open = expanded == fp
                        val shape = RoundedCornerShape(18.dp)
                        Column(Modifier.fillMaxWidth().clip(shape).background(MaterialTheme.colorScheme.surface).border(1.dp, if (fp == focus) color else color.copy(alpha = .25f), shape).clickable { expanded = if (open) "" else fp }.padding(14.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                                    Icon(if (fixed) Icons.Default.CheckCircle else if (crash) Icons.Default.BugReport else Icons.Default.Warning, null, tint = color, modifier = Modifier.size(19.dp))
                                }
                                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                    Text(listOf(if (crash) text("انهيار", "Crash") else text("خطأ", "Error"), errorSectionLabel(e.optString("section"), text)).joinToString(" · "), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
                                    Text(e.optString("message"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = if (open) 6 else 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Text("×${e.optInt("count")}", Modifier.clip(CircleShape).background(color.copy(alpha = .12f)).padding(horizontal = 9.dp, vertical = 4.dp), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = color)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (e.optBoolean("reopened") && !fixed) Text(text("عاد للظهور", "Came back"), Modifier.clip(CircleShape).background(Danger).padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(text("آخر مرة ${handoverRelativeTime(e.optString("lastSeen"), text)} · ${e.optJSONArray("users")?.length() ?: 0} موظف · ${e.optJSONArray("devices")?.length() ?: 0} جهاز",
                                    "Last ${handoverRelativeTime(e.optString("lastSeen"), text)} · ${e.optJSONArray("users")?.length() ?: 0} users · ${e.optJSONArray("devices")?.length() ?: 0} devices"), fontSize = 11.sp, color = Muted)
                            }
                            if (open) {
                                fun list(key: String) = (0 until (e.optJSONArray(key)?.length() ?: 0)).joinToString("، ") { e.optJSONArray(key)!!.optString(it) }
                                HorizontalDivider()
                                Text(text("الموظفون: ", "Users: ") + list("users"), fontSize = 12.sp)
                                Text(text("الأجهزة: ", "Devices: ") + list("devices"), fontSize = 12.sp)
                                Text(text("الإصدارات: ", "Versions: ") + list("versions"), fontSize = 12.sp)
                                Text(text("أول ظهور: ", "First seen: ") + handoverDateTime(e.optString("firstSeen")) + "  ·  " + text("آخر ظهور: ", "Last seen: ") + handoverDateTime(e.optString("lastSeen")), fontSize = 11.sp, color = Muted)
                                if (e.optString("stack").isNotBlank()) Text(e.optString("stack"), Modifier.fillMaxWidth().heightIn(max = 220.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF0F172A)).focusable().windowsSmoothScroll(errStackState,errStackScope).verticalScroll(errStackState).padding(10.dp),
                                    fontSize = 10.sp, lineHeight = 14.sp, color = Color(0xFFE2E8F0), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { clipboard.setText(androidx.compose.ui.text.AnnotatedString(details(e))); toast = text("نُسخت التفاصيل — أرسلها للمطوّر", "Details copied — send them to the developer") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                                        Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(16.dp)); Text(text("نسخ التفاصيل", "Copy details"), Modifier.padding(start = 4.dp), maxLines = 1)
                                    }
                                    if (fixed) OutlinedButton(onClick = { act(fp, "reopen") }, enabled = busy != fp, shape = RoundedCornerShape(14.dp)) { Text(text("إعادة فتح", "Reopen")) }
                                    else Button(onClick = { act(fp, "fixed") }, enabled = busy != fp, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Success)) { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)); Text(text("تم الإصلاح", "Fixed"), Modifier.padding(start = 4.dp)) }
                                    IconButton(onClick = { act(fp, "delete") }, enabled = busy != fp) { Icon(Icons.Default.DeleteOutline, text("حذف", "Delete"), tint = Muted) }
                                }
                            }
                        }
                    }
                }
            }
            if (toast.isNotBlank()) Text(toast, Modifier.align(Alignment.CenterHorizontally).padding(12.dp).navigationBarsPadding().clip(CircleShape).background(Color(0xFF111827)).padding(horizontal = 16.dp, vertical = 9.dp), color = Color.White, fontSize = 12.sp)
        }
    }
}


/** 1.0.172: نوع الحساب (موظف/مراقب) وصلاحيتا المراقب — تُرسل للخادم مع إضافة الحساب أو تعديله. */
internal data class AccountAccess(val viewer: Boolean = false, val reports: Boolean = true, val export: Boolean = true) {
    fun putTo(o: JSONObject): JSONObject = o.put("accountRole", if (viewer) "viewer" else "member").put("permReports", reports).put("permExport", export)
    companion object { fun of(u: JSONObject) = AccountAccess(u.optString("account_role") == "viewer", u.optInt("perm_reports", 1) == 1, u.optInt("perm_export", 1) == 1) }
}

/** اختيار نوع الحساب: موظف (يسجل ويعدّل) أو مراقب (عرض فقط) + مفتاحا صلاحيات المراقب (مفعّلان افتراضيًا). */
@Composable internal fun AccountAccessField(value: AccountAccess, onChange: (AccountAccess) -> Unit, text: (String, String) -> String) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text("نوع الحساب", "Account type"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .5f)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(Triple(false, text("موظف", "Employee"), SvgIcons.Person), Triple(true, text("مراقب", "Viewer"), SvgIcons.Eye)).forEach { (isViewer, label, icon) ->
                val on = value.viewer == isViewer
                Row(Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(if (on) (if (isViewer) Color(0xFF7652B5) else Teal) else Color.Transparent).clickable { uiTick(); onChange(value.copy(viewer = isViewer)) }.padding(vertical = 9.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null, tint = if (on) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                    Text(label, Modifier.padding(start = 5.dp), fontSize = 13.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, color = if (on) Color.White else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Text(if (value.viewer) text("يشاهد المخزون والصيانة والتقارير ويستخدم التقويم، ولا يضيف ولا يعدّل، ولا يظهر في قوائم المنفذين ولا التسليمات.", "Sees inventory, maintenance and reports and uses the calendar; can't add or edit, and isn't listed among workers or handovers.")
             else text("يسجل ويعدّل حسب صلاحيات الموظف المعتادة.", "Records and edits with the usual employee rights."), fontSize = 11.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (value.viewer) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(SvgIcons.Chart, null, tint = Teal, modifier = Modifier.size(16.dp))
                Text(text("تحميل التقارير ومشاركتها", "Download & share reports"), Modifier.weight(1f).padding(horizontal = 8.dp), fontSize = 13.sp)
                Switch(value.reports, { uiTick(); onChange(value.copy(reports = it)) })
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(SvgIcons.Print, null, tint = Blue, modifier = Modifier.size(16.dp))
                Text(text("طباعة المخزون وتصديره", "Print & export inventory"), Modifier.weight(1f).padding(horizontal = 8.dp), fontSize = 13.sp)
                Switch(value.export, { uiTick(); onChange(value.copy(export = it)) })
            }
        }
    }
}
