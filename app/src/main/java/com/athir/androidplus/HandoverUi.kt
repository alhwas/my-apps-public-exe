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

// تسليم واستلام الشفت: المنطق والشاشات.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

// ───────────── v1.0.94: تسليم واستلام الشفت (Handover) ─────────────
// البطاقة في الرئيسية + شاشة التفاصيل + نافذة الإنشاء + تبويب «التسليمات» في الصيانة.
internal val HandoverTeal = Color(0xFF0F8F7A)
internal val HandoverOrange = Color(0xFFF2762E)
internal fun sameUserName(a:String,b:String):Boolean = a.trim().isNotEmpty() && a.trim().equals(b.trim(),ignoreCase=true)
// ───── 1.0.103: مدة التسليم (افتراضي 12 ساعة) وسجل الأعمال المنجزة ─────
internal const val HANDOVER_DEFAULT_HOURS = 12
internal fun handoverExpiresMillis(h:JSONObject):Long =
    handoverMillis(h.optString("expiresAt")) ?: ((handoverMillis(h.optString("createdAt")) ?: System.currentTimeMillis()) + h.optInt("durationHours",HANDOVER_DEFAULT_HOURS).coerceIn(1,72)*3_600_000L)
/** انتهت المدة ولم يُغلق: يُعامل كـ«انتهت المدة» فورًا حتى قبل أن يحدّثه الخادم. */
internal fun handoverTimedOut(h:JSONObject):Boolean = h.optString("status") in setOf("pending","in_progress") && System.currentTimeMillis()>=handoverExpiresMillis(h)
internal fun handoverStatus(h:JSONObject):String = if(handoverTimedOut(h)) "expired" else h.optString("status")
internal fun handoverIsActive(h:JSONObject):Boolean = handoverStatus(h) in setOf("pending","in_progress")
internal fun handoverIsFinal(h:JSONObject):Boolean = handoverStatus(h) in setOf("completed","partial","returned","expired")
internal fun handoverWorks(h:JSONObject):List<JSONObject> = h.optJSONArray("works")?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it) }.filter { it.optString("text").isNotBlank() } } ?: emptyList()
/** تقرير أعمال فقط: لا مهام للمستلم، يكفي «اطّلعت». */
internal fun handoverIsReport(h:JSONObject):Boolean = handoverItems(h).isEmpty() && handoverWorks(h).isNotEmpty()
internal fun handoverClock(iso:String):String = handoverMillis(iso)?.let { java.text.SimpleDateFormat("HH:mm",Locale.ROOT).format(Date(it)) }.orEmpty()
internal fun handoverRemaining(h:JSONObject,text:(String,String)->String):String {
    val left=(handoverExpiresMillis(h)-System.currentTimeMillis())/60_000L
    return when { left<=0L -> ""; left<60L -> text("يختفي بعد $left د","Hides in $left min"); else -> text("يختفي بعد ${left/60L} س","Hides in ${left/60L} h") }
}
internal fun handoverStatusColor(h:JSONObject):Color = if(h.optBoolean("overdue") && !handoverTimedOut(h)) Danger else when(handoverStatus(h)) {
    "pending" -> HandoverTeal; "in_progress" -> HandoverOrange; "completed" -> Success; "partial" -> Warning; "returned" -> Danger; else -> Muted
}
internal fun handoverStatusLabel(h:JSONObject,text:(String,String)->String):String = if(h.optBoolean("overdue") && !handoverTimedOut(h)) text("متأخر الاستلام","Overdue pickup") else when(handoverStatus(h)) {
    "pending" -> if(handoverIsReport(h)) text("بانتظار الاطلاع","Awaiting view") else text("بانتظار الاستلام","Awaiting pickup"); "in_progress" -> text("جارٍ التنفيذ","In progress")
    "completed" -> if(handoverIsReport(h)) text("تم الاطلاع","Viewed") else text("تم الإنجاز","Completed"); "partial" -> text("إنجاز جزئي","Partly done")
    "returned" -> text("مُرجَع","Returned"); "cancelled" -> text("ملغى","Cancelled"); "expired" -> text("انتهت المدة","Expired"); else -> h.optString("status")
}
internal fun handoverStatusIcon(h:JSONObject):ImageVector = when(handoverStatus(h)) {
    "pending" -> Icons.Default.HourglassEmpty; "in_progress" -> Icons.Default.Schedule; "completed" -> Icons.Default.DoneAll
    "partial" -> Icons.Default.Warning; "returned" -> Icons.Default.Undo; "expired" -> Icons.Default.TimerOff; else -> Icons.Default.Close
}
internal fun handoverItems(h:JSONObject):List<JSONObject> = h.optJSONArray("items")?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it) } } ?: emptyList()
internal fun handoverPhotos(h:JSONObject,key:String):List<String> = h.optJSONArray(key)?.let { a -> (0 until a.length()).map { a.optString(it) }.filter { it.startsWith("https://") || it.startsWith("local:") } } ?: emptyList()
internal fun handoverMillis(iso:String):Long? = if(iso.isBlank()) null else runCatching { Instant.parse(iso).toEpochMilli() }.getOrNull()
internal fun handoverRelativeTime(iso:String,text:(String,String)->String):String {
    val millis=handoverMillis(iso) ?: return ""
    val minutes=((System.currentTimeMillis()-millis)/60_000L).coerceAtLeast(0L)
    return when {
        minutes < 1L -> text("الآن","just now")
        minutes < 60L -> text("منذ $minutes دقيقة","$minutes min ago")
        minutes < 60L*24L -> text("منذ ${minutes/60L} ساعة","${minutes/60L} h ago")
        else -> text("منذ ${minutes/(60L*24L)} يوم","${minutes/(60L*24L)} d ago")
    }
}
internal fun handoverDateTime(iso:String):String = handoverMillis(iso)?.let { java.text.SimpleDateFormat("yyyy/MM/dd HH:mm",Locale("ar")).format(Date(it)) }.orEmpty()
internal fun handoverEventLabel(action:String,text:(String,String)->String):String = when(action) {
    "created" -> text("أنشأ التسليم","Created the handover"); "accepted" -> text("استلم العمل","Picked up the work")
    "progress" -> text("حدّث الإنجاز","Updated progress"); "completed" -> text("أكمل العمل وأغلق التسليم","Completed and closed")
    "partial" -> text("أغلق التسليم كإنجاز جزئي","Closed as partly done"); "returned" -> text("أرجع التسليم","Returned the handover")
    "acknowledged" -> text("اطّلع على النتيجة","Acknowledged the result"); "cancelled" -> text("ألغى التسليم","Cancelled the handover")
    "reminder" -> text("تذكير تلقائي للمستلم","Automatic reminder"); "edited" -> text("عدّل التسليم","Edited the handover")
    "seen" -> text("اطّلع على التقرير","Viewed the report"); "expired" -> text("انتهت مدة التسليم","Handover expired"); else -> action
}

// ───── v1.0.96: صور التسليم بدون إنترنت ─────
// الصورة تُنسخ أولًا إلى ملفات التطبيق وتُعرض بمرجع local:، ثم تُرفع فورًا إن توفر الاتصال أو عند المزامنة لاحقًا.
internal const val HANDOVER_LOCAL_PREFIX = "local:"
internal fun handoverPhotoDir(context: Context): File = File(context.filesDir, "handover_photos").apply { mkdirs() }
internal fun handoverLocalFile(context: Context, ref: String): File = File(handoverPhotoDir(context), ref.removePrefix(HANDOVER_LOCAL_PREFIX).substringAfterLast('/'))
internal fun saveHandoverPhotoLocally(context: Context, uri: Uri): String? = try {
    val name = "${UUID.randomUUID()}.jpg"
    val file = File(handoverPhotoDir(context), name)
    val copied = context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) }; true } ?: false
    if (!copied || file.length() == 0L) { file.delete(); null } else HANDOVER_LOCAL_PREFIX + name
} catch (_: Exception) { null }
internal fun decodeHandoverLocalPhoto(file: File, maxPx: Int): Bitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxPx) sample *= 2
    val raw = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
    val orientation = runCatching { androidx.exifinterface.media.ExifInterface(file.path).getAttributeInt(androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION, 1) }.getOrDefault(1)
    val degrees = when (orientation) { 6 -> 90f; 3 -> 180f; 8 -> 270f; else -> 0f }
    if (raw != null && degrees != 0f) Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, android.graphics.Matrix().apply { setRotate(degrees) }, true) else raw
} catch (_: Exception) { null }
internal suspend fun uploadLocalHandoverPhoto(context: Context, session: Session, ref: String): String? {
    val file = handoverLocalFile(context, ref)
    if (!file.exists()) return null
    val uri = Uri.fromFile(file)
    return try {
        val url = uploadMaintenanceImageToImgBB(context, uri, session)
        runCatching { ImageCache.saveUploaded(url, context, uri) }
        url
    } catch (e: IllegalArgumentException) { null } // ملف تالف أو ليس صورة: يُرسل التسليم بدونه بدل أن يعلق
}
/** يرفع كل مرجع local: داخل الحمولة ويستبدله برابط الصورة؛ أي خطأ اتصال يرمي استثناء فتبقى العملية في الانتظار. */
internal suspend fun resolveLocalHandoverPhotos(context: Context, session: Session, value: Any?, replacements: MutableMap<String, String?>): Any? = when (value) {
    is JSONObject -> { value.keys().asSequence().toList().forEach { k -> value.put(k, resolveLocalHandoverPhotos(context, session, value.opt(k), replacements)) }; value }
    is JSONArray -> {
        val out = JSONArray()
        for (i in 0 until value.length()) {
            val v = value.opt(i)
            if (v is String && v.startsWith(HANDOVER_LOCAL_PREFIX)) {
                val url = if (replacements.containsKey(v)) replacements[v] else uploadLocalHandoverPhoto(context, session, v).also { replacements[v] = it }
                if (url != null) out.put(url)
            } else out.put(resolveLocalHandoverPhotos(context, session, v, replacements))
        }
        out
    }
    else -> value
}
internal fun substituteHandoverPhotos(value: Any?, map: Map<String, String?>): Any? = when (value) {
    is JSONObject -> { value.keys().asSequence().toList().forEach { k -> value.put(k, substituteHandoverPhotos(value.opt(k), map)) }; value }
    is JSONArray -> {
        val out = JSONArray()
        for (i in 0 until value.length()) {
            val v = value.opt(i)
            if (v is String && map.containsKey(v)) map[v]?.let { out.put(it) } else out.put(substituteHandoverPhotos(v, map))
        }
        out
    }
    else -> value
}
@Composable internal fun HandoverThumb(ref:String,modifier:Modifier,contentScale:ContentScale=ContentScale.Crop,maxPx:Int=500){
    if(!ref.startsWith(HANDOVER_LOCAL_PREFIX)){ RemoteThumb(ref,modifier,contentScale,maxPx); return }
    val ctx=LocalContext.current
    val bitmap by produceState<Bitmap?>(null,ref,maxPx){ value=withContext(Dispatchers.IO){ decodeHandoverLocalPhoto(handoverLocalFile(ctx,ref),maxPx) } }
    val shown=bitmap
    if(shown!=null){ val image=remember(shown){shown.asImageBitmap()}; Image(image,contentDescription=null,modifier=modifier,contentScale=contentScale) }
    else Box(modifier.background(Color(0xFFE8EDF2)))
}
// 1.0.176: العارض الموحّد (خلفية مزخرفة + شريط بلون القسم + تكبير + تنزيل) — لون التسليمات افتراضيًا.
@Composable internal fun HandoverPhotoViewer(urls:List<String>,startIndex:Int,text:(String,String)->String,accent:Color=SectionHandovers,onDismiss:()->Unit) = ProjectPhotoViewer(urls,startIndex,text,accent,onDismiss)
/** نافذة مميزة قصيرة: لا يوجد إنترنت، والصورة في الانتظار وتُرفع تلقائيًا. تُغلق وحدها بعد 4 ثوانٍ. */
@Composable internal fun HandoverOfflineNotice(text:(String,String)->String,onDismiss:()->Unit){
    LaunchedEffect(Unit){ delay(4000L); onDismiss() }
    Dialog(onDismissRequest=onDismiss){DialogNoticeHost();
        val reduce=LocalReduceMotion.current
        val t=rememberInfiniteTransition(label="handover_offline_notice")
        val ring by t.animateFloat(.82f,1.38f,infiniteRepeatable(tween(1300),RepeatMode.Restart),label="handover_offline_ring")
        val ringAlpha by t.animateFloat(.55f,0f,infiniteRepeatable(tween(1300),RepeatMode.Restart),label="handover_offline_ring_alpha")
        Column(Modifier.widthIn(max=320.dp).shadow(18.dp,RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surface).padding(horizontal=22.dp,vertical=20.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)){
            Box(Modifier.size(80.dp),contentAlignment=Alignment.Center){
                if(!reduce) Box(Modifier.size(60.dp).graphicsLayer{scaleX=ring;scaleY=ring;alpha=ringAlpha}.border(2.dp,HandoverOrange,CircleShape))
                Box(Modifier.size(60.dp).clip(CircleShape).background(Brush.linearGradient(listOf(HandoverOrange,Color(0xFFE0533A)))),contentAlignment=Alignment.Center){ Icon(Icons.Default.CloudOff,null,tint=Color.White,modifier=Modifier.size(30.dp)) }
            }
            Text(text("لا يوجد اتصال بالإنترنت","No internet connection"),fontSize=17.sp,fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.onSurface,textAlign=TextAlign.Center)
            Text(text("الصورة محفوظة في الجهاز وستوضع في الانتظار، وتُرفع تلقائيًا عند توفر الاتصال.","The photo is saved on this device and queued. It uploads automatically when you're back online."),fontSize=13.sp,lineHeight=19.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,textAlign=TextAlign.Center)
            Row(Modifier.clip(CircleShape).background(HandoverTeal.copy(alpha=.10f)).padding(horizontal=12.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                HandoverClockGlyph(HandoverTeal,14.dp)
                Text(text("في الانتظار","Queued"),fontSize=12.sp,fontWeight=FontWeight.Bold,color=HandoverTeal)
            }
            TextButton(onClick=onDismiss){Text(text("حسنًا","OK"),color=HandoverTeal,fontWeight=FontWeight.Bold)}
        }
    }
}

// ───── v1.0.95: تسليم بدون إنترنت ─────
internal fun sameHandover(a:JSONObject,b:JSONObject):Boolean {
    val ca=a.optString("clientId"); val cb=b.optString("clientId")
    if(ca.isNotBlank() && ca==cb) return true
    return a.optLong("id")>0L && a.optLong("id")==b.optLong("id")
}
internal fun handoverKey(h:JSONObject):String = h.optString("clientId").ifBlank { "id-${h.optLong("id")}" }
internal fun handoverTitle(h:JSONObject):String = h.optString("title").ifBlank { h.optString("equipment") }.ifBlank { handoverItems(h).firstOrNull()?.optString("text").orEmpty() }.ifBlank { if(handoverWorks(h).isNotEmpty()) "تقرير أعمال الشفت" else "" }
/** يدمج نسخة الخادم مع العمليات التي ما زالت في صندوق الانتظار، فتظهر البطاقة فورًا ولو بلا إنترنت. */
internal fun mergePendingHandovers(server:List<JSONObject>,outbox:List<JSONObject>):List<JSONObject> {
    val ops=outbox.filter{ it.optString("type").startsWith("handover_") && it.optString("status")!="synced" }
    if(ops.isEmpty()) return server
    val result=server.toMutableList()
    ops.forEach{ op ->
        val local=op.optJSONObject("localHandover") ?: return@forEach
        val copy=JSONObject(local.toString()).put("_pending",true).put("_opId",op.optString("operationId")).put("_queuedAt",op.optString("eventAt"))
        if(isQueueProblem(op)) copy.put("_syncProblem",op.optString("statusMessage").ifBlank{tr("تعذر الإرسال","Sending failed")})
        val index=result.indexOfFirst{ sameHandover(it,copy) }
        if(index>=0) result[index]=copy else result.add(0,copy)
    }
    // المحذوف بانتظار الإرسال يختفي فورًا من البطاقة والسجل.
    return result.filter{ it.optString("deletedAt").isBlank() }
}
internal fun recountHandover(h:JSONObject):JSONObject {
    val items=handoverItems(h)
    return h.put("doneCount",items.count{it.optBoolean("done")}).put("totalCount",items.size)
}
internal fun localHandoverFromPayload(payload:JSONObject,me:String,operationId:String):JSONObject {
    val now=Instant.now().toString()
    val works=payload.optJSONArray("works")?:JSONArray()
    val raw=payload.optJSONArray("items")?.let{a->(0 until a.length()).mapNotNull{ i-> val o=a.optJSONObject(i); if(o!=null) o.optString("text").trim().takeIf{it.isNotBlank()}?.let{ it to o.optBoolean("urgent") } else a.optString(i).trim().takeIf{it.isNotBlank()}?.let{ it to false } }}.orEmpty()
        .ifEmpty{ if(works.length()>0 || (payload.optJSONArray("checklists")?.length()?:0)>0) emptyList() else listOf(payload.optString("title")).filter{it.isNotBlank()}.map{ it to false } }
    val items=JSONArray().apply{ raw.forEachIndexed{i,(t,u)-> put(JSONObject().put("id","p${i+1}").put("text",t).put("urgent",u).put("done",false).put("doneBy","").put("doneAt","").put("comment","")) } }
    val hours=payload.optInt("durationHours",HANDOVER_DEFAULT_HOURS).coerceIn(1,72)
    return recountHandover(JSONObject().put("id",-((operationId.hashCode().toLong() and 0x7fffffffL)+1L)).put("clientId",operationId).put("equipment","")
        .put("title",payload.optString("title")).put("note",payload.optString("note")).put("priority",payload.optString("priority","normal"))
        .put("sender",me).put("receiver",payload.optString("receiver")).put("status","pending").put("items",items)
        .put("photosBefore",payload.optJSONArray("photos")?:JSONArray()).put("photosAfter",JSONArray()).put("receiverComment","").put("closeReason","")
        .put("works",works).put("checklists",payload.optJSONArray("checklists")?:JSONArray()).put("durationHours",hours).put("expiresAt",Instant.now().plusSeconds(hours*3600L).toString())
        .put("createdAt",now).put("updatedAt",now).put("homeVisible",true))
}
/** نسخة تفاؤلية لما سيفعله الخادم، تُعرض حتى يصل الرد الحقيقي. */
internal fun applyHandoverLocally(source:JSONObject,action:String,body:JSONObject,me:String):JSONObject {
    val h=JSONObject(source.toString())
    listOf("_pending","_opId","_queuedAt","_syncProblem").forEach{h.remove(it)}
    val now=Instant.now().toString()
    fun mergeItems(){
        val submitted=body.optJSONArray("items")?:return
        val byId=(0 until submitted.length()).mapNotNull{submitted.optJSONObject(it)}.associateBy{it.optString("id")}
        val merged=JSONArray()
        handoverItems(h).forEach{ item ->
            val s=byId[item.optString("id")]
            if(s!=null){
                item.put("comment",s.optString("comment"))
                val done=s.optBoolean("done")
                if(done && !item.optBoolean("done")) item.put("done",true).put("doneBy",me).put("doneAt",now)
                else if(!done && item.optBoolean("done")) item.put("done",false).put("doneBy","").put("doneAt","")
            }
            merged.put(item)
        }
        h.put("items",merged)
        if(body.has("comment")) h.put("receiverComment",body.optString("comment"))
        body.optJSONArray("photosAfter")?.let{h.put("photosAfter",it)}
        if(h.optString("status")=="pending") h.put("status","in_progress").put("acceptedAt",now)
    }
    val iAmSender=sameUserName(h.optString("sender"),me)
    when(action){
        "accept" -> h.put("status","in_progress").put("acceptedAt",now)
        "progress" -> mergeItems()
        "complete" -> { mergeItems(); val remaining=handoverItems(h).count{!it.optBoolean("done")}; h.put("status",if(remaining>0)"partial" else "completed").put("closeReason",if(remaining>0)body.optString("reason") else "").put("completedAt",now).put("homeVisible",iAmSender) }
        "return" -> h.put("status","returned").put("closeReason",body.optString("reason")).put("completedAt",now).put("homeVisible",iAmSender)
        "acknowledge" -> h.put("acknowledgedAt",now).put("homeVisible",false)
        "cancel" -> h.put("status","cancelled").put("completedAt",now).put("homeVisible",false)
        "delete" -> h.put("deletedAt",now).put("homeVisible",false)
        "edit" -> {
            // نسخة تفاؤلية لتعديل المُسلِّم: النقاط المنجزة تبقى كما هي.
            val current=handoverItems(h); val byId=current.associateBy{it.optString("id")}
            body.optJSONArray("items")?.let{ a ->
                var maxN=current.maxOfOrNull{ it.optString("id").filter(Char::isDigit).toIntOrNull()?:0 }?:0
                val kept=mutableSetOf<String>(); val next=JSONArray()
                current.filter{ it.optBoolean("done") }.forEach{ kept+=it.optString("id"); next.put(JSONObject(it.toString()).put("isNew",false)) }
                (0 until a.length()).mapNotNull{a.optJSONObject(it)}.forEach{ s ->
                    val ex=byId[s.optString("id")]
                    if(ex!=null){ if(!ex.optBoolean("done") && s.optString("text").isNotBlank()) next.put(JSONObject(ex.toString()).put("text",s.optString("text")).put("urgent",s.optBoolean("urgent")).put("isNew",false)) }
                    else if(s.optString("text").isNotBlank()){ maxN++; next.put(JSONObject().put("id","p$maxN").put("text",s.optString("text")).put("urgent",s.optBoolean("urgent")).put("done",false).put("doneBy","").put("doneAt","").put("comment","").put("isNew",true)) }
                }
                h.put("items",next)
            }
            listOf("title","note").forEach{ k -> if(body.has(k)) h.put(k,body.optString(k)) }
            body.optJSONArray("works")?.let{ h.put("works",it) }
            body.optJSONArray("photos")?.let{ h.put("photosBefore",it) }
            if(body.has("durationHours")){ val hrs=body.optInt("durationHours",HANDOVER_DEFAULT_HOURS).coerceIn(1,72); h.put("durationHours",hrs).put("expiresAt",Instant.ofEpochMilli((handoverMillis(h.optString("createdAt"))?:System.currentTimeMillis())+hrs*3_600_000L).toString()) }
        }
    }
    return recountHandover(h.put("updatedAt",now))
}

/** ساعة انتظار مرسومة: حلقة متقطعة تدور ببطء وعقرب واحد، بلا أرقام ولا إطار تقليدي. */
@Composable internal fun HandoverClockGlyph(color:Color,glyph:androidx.compose.ui.unit.Dp=16.dp){
    val reduce=LocalReduceMotion.current
    val t=rememberInfiniteTransition(label="handover_clock")
    val spin by t.animateFloat(0f,360f,infiniteRepeatable(tween(2800,easing=androidx.compose.animation.core.LinearEasing)),label="handover_clock_spin")
    val hand by t.animateFloat(0f,360f,infiniteRepeatable(tween(1600,easing=androidx.compose.animation.core.LinearEasing)),label="handover_clock_hand")
    val ring=if(reduce)0f else spin
    val angle=if(reduce)300f else hand
    Canvas(Modifier.size(glyph)){
        val stroke=this.size.minDimension*0.11f
        val inset=stroke/2f
        val arcSize=androidx.compose.ui.geometry.Size(this.size.width-stroke,this.size.height-stroke)
        val cap=androidx.compose.ui.graphics.StrokeCap.Round
        // ثلاثة أقواس قصيرة تدور حول المركز بدل دائرة الساعة المعتادة
        for(k in 0 until 3) drawArc(color.copy(alpha=if(k==0)1f else .45f),ring+k*120f,78f,false,topLeft=Offset(inset,inset),size=arcSize,style=Stroke(stroke,cap=cap))
        val c=center
        val r=this.size.minDimension/2f
        val rad=Math.toRadians((angle-90f).toDouble())
        drawLine(color,c,Offset(c.x+(r*0.48f*kotlin.math.cos(rad)).toFloat(),c.y+(r*0.48f*kotlin.math.sin(rad)).toFloat()),strokeWidth=stroke,cap=cap)
        drawLine(color.copy(alpha=.8f),c,Offset(c.x,c.y-r*0.32f),strokeWidth=stroke,cap=cap)
        drawCircle(color,radius=stroke*0.75f,center=c)
    }
}
/** علامة المزامنة في زاوية البطاقة: ساعة أثناء الانتظار، ✓ لحظة الإرسال ثم تختفي، ونقطة برتقالية عند مشكلة. */
@Composable internal fun HandoverSyncMark(h:JSONObject){
    val pending=h.optBoolean("_pending")
    val queuedMillis=handoverMillis(h.optString("_queuedAt"))
    val stale=pending && queuedMillis!=null && System.currentTimeMillis()-queuedMillis>60L*60L*1000L
    val problem=h.optString("_syncProblem").isNotBlank() || stale
    var wasPending by remember { mutableStateOf(pending) }
    var showDone by remember { mutableStateOf(false) }
    LaunchedEffect(pending){ if(wasPending && !pending){ showDone=true; delay(1400); showDone=false }; wasPending=pending }
    val state=when{ problem->"problem"; pending->"pending"; showDone->"done"; else->"" }
    AnimatedContent(targetState=state,transitionSpec={ fadeIn(tween(220)) togetherWith fadeOut(tween(260)) },label="handover_sync_mark"){ st ->
        when(st){
            "pending" -> Box(Modifier.size(22.dp).clip(CircleShape).background(Muted.copy(alpha=.10f)),contentAlignment=Alignment.Center){ HandoverClockGlyph(Muted,14.dp) }
            "done" -> Box(Modifier.size(22.dp).clip(CircleShape).background(Success.copy(alpha=.14f)),contentAlignment=Alignment.Center){ Icon(Icons.Default.Check,null,tint=Success,modifier=Modifier.size(14.dp)) }
            "problem" -> {
                val pulseT=rememberInfiniteTransition(label="handover_problem")
                val a by pulseT.animateFloat(.45f,1f,infiniteRepeatable(tween(900),RepeatMode.Reverse),label="handover_problem_alpha")
                val reduceMotion=LocalReduceMotion.current
                Box(Modifier.size(22.dp),contentAlignment=Alignment.Center){ Box(Modifier.size(9.dp).graphicsLayer{alpha=if(reduceMotion)1f else a}.clip(CircleShape).background(HandoverOrange)) }
            }
            else -> Spacer(Modifier.size(0.dp))
        }
    }
}

@Composable internal fun HandoverStatusChip(h:JSONObject,text:(String,String)->String,compact:Boolean=false){
    val color=handoverStatusColor(h)
    val pulse=if(LocalReduceMotion.current || h.optString("status")!="pending") 1f else {
        val t=rememberInfiniteTransition(label="handover_pending_pulse")
        val v by t.animateFloat(.55f,1f,animationSpec=infiniteRepeatable(tween(900),RepeatMode.Reverse),label="handover_pending_alpha")
        v
    }
    Row(Modifier.clip(CircleShape).background(color.copy(alpha=.13f)).border(1.dp,color.copy(alpha=.30f),CircleShape).padding(horizontal=if(compact)8.dp else 10.dp,vertical=if(compact)3.dp else 5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
        Icon(handoverStatusIcon(h),null,tint=color,modifier=Modifier.size(if(compact)12.dp else 14.dp).graphicsLayer{alpha=pulse})
        Text(handoverStatusLabel(h,text),fontSize=if(compact)9.sp else 11.sp,fontWeight=FontWeight.Bold,color=color,maxLines=1)
    }
}

@Composable internal fun HandoverProgress(h:JSONObject,text:(String,String)->String,color:Color){
    val total=h.optInt("totalCount"); val done=h.optInt("doneCount")
    if(total<=0) return
    val target=(done.toFloat()/total).coerceIn(0f,1f)
    val shown by animateFloatAsState(target,if(LocalReduceMotion.current) snap() else tween(600,easing=RefEase),label="handover_progress")
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
        Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(color.copy(alpha=.14f))){Box(Modifier.fillMaxWidth(shown).fillMaxHeight().clip(CircleShape).background(color))}
        Text(text("$done من $total نقاط","$done of $total points"),fontSize=10.sp,fontWeight=FontWeight.Bold,color=color,maxLines=1)
    }
}

@Composable internal fun HandoverHomeSection(handovers:List<JSONObject>,me:String,dark:Boolean,busy:Boolean,text:(String,String)->String,onOpen:(JSONObject)->Unit,onAccept:(JSONObject)->Unit,onAcknowledge:(JSONObject)->Unit,onCreate:()->Unit,onOpenLog:()->Unit){
    val visible=remember(handovers,me){
        // 1.0.103: لا يبقى على الرئيسية بعد انتهاء مدته (افتراضي 12 ساعة) حتى لو لم يصل تحديث الخادم.
        handovers.filter{it.optBoolean("homeVisible") && System.currentTimeMillis()<handoverExpiresMillis(it)}.sortedWith(compareBy<JSONObject>(
            { if(sameUserName(it.optString("receiver"),me)&&handoverStatus(it)=="pending") 0 else if(handoverIsFinal(it)) 1 else 2 },
            { -it.optLong("id") }))
    }
    val ink=if(dark)Color(0xFFEAF1FA)else Color(0xFF19365A)
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)){
        Row(Modifier.fillMaxWidth().padding(horizontal=3.dp),verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(listOf(HandoverTeal,TealDeep))),contentAlignment=Alignment.Center){Icon(Icons.Default.SwapHoriz,null,tint=Color.White,modifier=Modifier.size(18.dp))}
            Text(text("تسليم واستلام الشفت","Shift handover"),Modifier.padding(horizontal=8.dp),fontSize=14.sp,fontWeight=FontWeight.Bold,color=ink,maxLines=1)
            if(visible.isNotEmpty()) Text("${visible.size}",fontSize=10.sp,fontWeight=FontWeight.ExtraBold,color=Color.White,modifier=Modifier.clip(CircleShape).background(HandoverOrange).padding(horizontal=7.dp,vertical=2.dp))
            Spacer(Modifier.weight(1f))
            TextButton(onClick=onOpenLog,contentPadding=PaddingValues(horizontal=8.dp)){Icon(Icons.Default.History,null,tint=HandoverTeal,modifier=Modifier.size(16.dp));Text(text("السجل","Log"),Modifier.padding(start=3.dp),fontSize=11.sp,color=HandoverTeal,fontWeight=FontWeight.Bold)}
            Surface(onClick=onCreate,shape=CircleShape,color=HandoverTeal){Row(Modifier.padding(horizontal=10.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically){Icon(SvgIcons.Plus,null,tint=Color.White,modifier=Modifier.size(15.dp));Text(text("تسليم","Hand over"),Modifier.padding(start=3.dp),fontSize=11.sp,fontWeight=FontWeight.Bold,color=Color.White)}}
        }
        if(visible.isEmpty()){
            val shape=RoundedCornerShape(16.dp)
            Row(Modifier.fillMaxWidth().clip(shape).background(if(dark)DarkSurface else Color.White.copy(alpha=.94f)).border(1.dp,HandoverTeal.copy(alpha=.22f),shape).clickable(onClick=onCreate).padding(horizontal=12.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically){
                Icon(Icons.Default.PlaylistAddCheck,null,tint=HandoverTeal,modifier=Modifier.size(20.dp))
                Column(Modifier.weight(1f).padding(horizontal=9.dp)){
                    Text(text("لا توجد تسليمات حالية","No active handovers"),fontSize=12.sp,fontWeight=FontWeight.Bold,color=if(dark)Color.White else Ink)
                    Text(text("سلّم ما أنجزته في شفتك والمهام المتبقية للشفت التالي","Hand over what you did and what's left for the next shift"),fontSize=10.sp,color=if(dark)Color(0xFF94A3B8)else Muted,maxLines=2)
                }
            }
        } else {
            val pager=rememberPagerState(pageCount={visible.size})
            HorizontalPager(state=pager,modifier=Modifier.fillMaxWidth(),key={index->"handover-${handoverKey(visible[index])}"},pageSpacing=8.dp,verticalAlignment=Alignment.Top){index->
                HandoverHomeCard(visible[index],me,dark,busy,text,onOpen,onAccept,onAcknowledge)
            }
            if(visible.size>1) Row(Modifier.align(Alignment.CenterHorizontally),horizontalArrangement=Arrangement.spacedBy(5.dp)){visible.indices.forEach{i->Box(Modifier.size(if(i==pager.currentPage)16.dp else 6.dp,6.dp).clip(CircleShape).background(if(i==pager.currentPage)HandoverTeal else HandoverTeal.copy(alpha=.3f)))}}
        }
    }
}

@Composable internal fun HandoverHomeCard(h:JSONObject,me:String,dark:Boolean,busy:Boolean,text:(String,String)->String,onOpen:(JSONObject)->Unit,onAccept:(JSONObject)->Unit,onAcknowledge:(JSONObject)->Unit){
    val shape=RoundedCornerShape(22.dp)
    val color=handoverStatusColor(h)
    val isReceiver=sameUserName(h.optString("receiver"),me)
    val status=handoverStatus(h)
    val report=handoverIsReport(h)
    val works=handoverWorks(h)
    val photo=handoverPhotos(h,"photosAfter").firstOrNull().takeIf{handoverIsFinal(h)} ?: handoverPhotos(h,"photosBefore").firstOrNull()
    val ink=if(dark)Color(0xFFF1F5F9)else Ink
    val sub=if(dark)Color(0xFF94A3B8)else Muted
    Box(Modifier.fillMaxWidth().height(IntrinsicSize.Min).shadow(8.dp,shape,ambientColor=color.copy(alpha=.18f),spotColor=color.copy(alpha=.26f)).clip(shape).background(if(dark)DarkSurface else Color.White).border(1.dp,color.copy(alpha=.30f),shape).clickable{onOpen(h)}){
        Box(Modifier.align(Alignment.CenterStart).width(5.dp).fillMaxHeight().background(Brush.verticalGradient(listOf(color,color.copy(alpha=.45f)))))
        Column(Modifier.fillMaxWidth().padding(start=16.dp,end=12.dp,top=11.dp,bottom=11.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                HandoverStatusChip(h,text)
                if(h.optString("priority")=="urgent") Text(text("عاجل","Urgent"),fontSize=10.sp,fontWeight=FontWeight.ExtraBold,color=Color.White,modifier=Modifier.clip(CircleShape).background(Danger).padding(horizontal=8.dp,vertical=3.dp))
                Spacer(Modifier.weight(1f))
                HandoverSyncMark(h)
                Text(handoverRemaining(h,text).ifBlank{handoverRelativeTime(h.optString("createdAt"),text)},fontSize=10.sp,color=sub,maxLines=1)
            }
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
                    Text(handoverTitle(h),fontSize=18.sp,fontWeight=FontWeight.ExtraBold,color=ink,maxLines=1,overflow=TextOverflow.Ellipsis)
                    val total=h.optInt("totalCount")
                    val subLine=if(h.optString("equipment").isNotBlank()&&h.optString("title").isNotBlank()) h.optString("equipment") else listOfNotNull(
                        if(works.isNotEmpty()) text("${works.size} أعمال منجزة","${works.size} done") else null,
                        if(total>0) text("$total مهام","$total tasks") else null).joinToString(" · ").ifBlank{ text("تسليم مهام العمل","Handed-over tasks") }
                    Text(subLine,fontSize=13.sp,fontWeight=FontWeight.Bold,color=HandoverTeal,maxLines=1,overflow=TextOverflow.Ellipsis)
                    val line=when{
                        handoverIsFinal(h) -> h.optString("receiverComment").ifBlank{h.optString("closeReason")}
                        else -> h.optString("note")
                    }
                    if(line.isNotBlank()) Text(line,fontSize=11.sp,color=sub,maxLines=2,overflow=TextOverflow.Ellipsis,lineHeight=15.sp)
                }
                Box(Modifier.padding(start=8.dp).size(width=86.dp,height=74.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(HandoverTeal.copy(alpha=.16f),Blue.copy(alpha=.12f)))),contentAlignment=Alignment.Center){
                    if(photo!=null) HandoverThumb(photo,Modifier.fillMaxSize(),ContentScale.Crop,maxPx=400) else Icon(Icons.Default.PlaylistAddCheck,null,tint=HandoverTeal,modifier=Modifier.size(34.dp))
                }
            }
            HandoverProgress(h,text,color)
            Box(Modifier.fillMaxWidth().height(1.dp).background(if(dark)Color.White.copy(alpha=.08f)else Hairline))
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                Icon(Icons.Default.CalendarMonth,null,tint=sub,modifier=Modifier.size(14.dp))
                Text(text("تسليم: ${h.optString("sender")}  |  استلام: ${h.optString("receiver")}","From ${h.optString("sender")}  |  To ${h.optString("receiver")}"),Modifier.padding(start=5.dp).weight(1f),fontSize=11.sp,color=sub,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
                when {
                    isReceiver && status=="pending" && report -> Button(onClick={onOpen(h)},modifier=Modifier.weight(1f).height(42.dp),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=HandoverTeal)){Icon(Icons.Default.Visibility,null,modifier=Modifier.size(17.dp));Text(text("عرض التقرير","View report"),Modifier.padding(start=5.dp),fontWeight=FontWeight.Bold)}
                    isReceiver && status=="pending" -> Button(onClick={onAccept(h)},enabled=!busy,modifier=Modifier.weight(1f).height(42.dp),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=HandoverTeal)){Icon(Icons.Default.Check,null,modifier=Modifier.size(17.dp));Text(text("استلام العمل","Pick up work"),Modifier.padding(start=5.dp),fontWeight=FontWeight.Bold)}
                    isReceiver && status=="in_progress" -> Button(onClick={onOpen(h)},modifier=Modifier.weight(1f).height(42.dp),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=HandoverOrange)){Icon(Icons.Default.PlaylistAddCheck,null,modifier=Modifier.size(17.dp));Text(text("متابعة العمل","Continue work"),Modifier.padding(start=5.dp),fontWeight=FontWeight.Bold)}
                    handoverIsFinal(h) && !isReceiver -> {
                        OutlinedButton(onClick={onOpen(h)},modifier=Modifier.weight(1f).height(42.dp),shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,color.copy(alpha=.6f))){Text(text("عرض النتيجة","View result"),color=color,fontWeight=FontWeight.Bold)}
                        Button(onClick={onAcknowledge(h)},enabled=!busy,modifier=Modifier.height(42.dp),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=color)){Icon(Icons.Default.Visibility,null,modifier=Modifier.size(16.dp));Text(text("اطّلعت","Got it"),Modifier.padding(start=4.dp),fontWeight=FontWeight.Bold)}
                    }
                    else -> OutlinedButton(onClick={onOpen(h)},modifier=Modifier.weight(1f).height(42.dp),shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,HandoverTeal.copy(alpha=.5f))){Text(text("عرض التسليم","View handover"),color=HandoverTeal,fontWeight=FontWeight.Bold)}
                }
            }
        }
    }
}

@Composable internal fun HandoverStepper(h:JSONObject,text:(String,String)->String){
    val status=h.optString("status")
    val finalLabel=when(status){"returned"->text("أُرجع","Returned");"partial"->text("جزئي","Partial");"cancelled"->text("أُلغي","Cancelled");else->text("أُنجز","Done")}
    val finalColor=when(status){"returned","cancelled"->Danger;"partial"->Warning;else->Success}
    val steps=listOf(
        Triple(text("أُرسل","Sent"),h.optString("createdAt"),HandoverTeal),
        Triple(text("استُلم","Picked up"),h.optString("acceptedAt"),HandoverOrange),
        Triple(finalLabel,h.optString("completedAt"),finalColor)
    )
    Row(Modifier.fillMaxWidth().padding(vertical=4.dp),verticalAlignment=Alignment.Top){
        steps.forEachIndexed{index,(label,time,color)->
            val reached=time.isNotBlank()
            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    Box(Modifier.weight(1f).height(2.dp).background(if(index==0)Color.Transparent else if(reached)color.copy(alpha=.6f) else Hairline))
                    Box(Modifier.size(26.dp).clip(CircleShape).background(if(reached)color else MaterialTheme.colorScheme.surfaceVariant).border(1.dp,if(reached)color else Hairline,CircleShape),contentAlignment=Alignment.Center){
                        if(reached) Icon(Icons.Default.Check,null,tint=Color.White,modifier=Modifier.size(15.dp)) else Text("${index+1}",fontSize=11.sp,color=Muted,fontWeight=FontWeight.Bold)
                    }
                    Box(Modifier.weight(1f).height(2.dp).background(if(index==steps.lastIndex)Color.Transparent else if(steps[index+1].second.isNotBlank())steps[index+1].third.copy(alpha=.6f) else Hairline))
                }
                Text(label,fontSize=11.sp,fontWeight=FontWeight.Bold,color=if(reached)color else Muted,modifier=Modifier.padding(top=3.dp))
                Text(if(reached)handoverDateTime(time) else "—",fontSize=9.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1)
            }
        }
    }
}

@Composable internal fun HandoverSectionCard(title:String,icon:ImageVector,accent:Color=HandoverTeal,trailing:(@Composable ()->Unit)?=null,content:@Composable ColumnScope.()->Unit){
    val shape=RoundedCornerShape(18.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(MaterialTheme.colorScheme.surface).border(1.dp,accent.copy(alpha=.22f),shape).padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.size(30.dp).clip(CircleShape).background(accent.copy(alpha=.12f)),contentAlignment=Alignment.Center){Icon(icon,null,tint=accent,modifier=Modifier.size(17.dp))}
            Text(title,Modifier.padding(horizontal=8.dp).weight(1f),fontSize=14.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
            trailing?.invoke()
        }
        content()
    }
}


@Composable internal fun HandoverPhotoStrip(urls:List<String>,text:(String,String)->String,editable:Boolean=false,onRemove:(String)->Unit={},onGallery:()->Unit={},onCamera:()->Unit={},accent:Color=SectionHandovers){
    var viewer by remember { mutableStateOf<Int?>(null) }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
        if(editable){
            HandoverAddPhotoTile(text("إضافة صور","Add photos"),Icons.Default.Add,onGallery)
            HandoverAddPhotoTile(text("الكاميرا","Camera"),Icons.Default.CameraAlt,onCamera)
        }
        urls.forEachIndexed{index,url->
            Box(Modifier.size(width=112.dp,height=92.dp).clip(RoundedCornerShape(14.dp)).clickable{viewer=index}){
                HandoverThumb(url,Modifier.fillMaxSize(),ContentScale.Crop,maxPx=500)
                // صورة محفوظة في الجهاز بانتظار الرفع: نفس الساعة الصغيرة الموجودة على البطاقة.
                if(url.startsWith(HANDOVER_LOCAL_PREFIX)) Box(Modifier.align(Alignment.BottomStart).padding(5.dp).size(22.dp).clip(CircleShape).background(Color.White.copy(alpha=.9f)),contentAlignment=Alignment.Center){ HandoverClockGlyph(Muted,13.dp) }
                if(editable) Box(Modifier.align(Alignment.TopStart).padding(4.dp).size(24.dp).clip(CircleShape).background(Color.Black.copy(alpha=.55f)).clickable{onRemove(url)},contentAlignment=Alignment.Center){Icon(Icons.Default.Close,text("إزالة الصورة","Remove photo"),tint=Color.White,modifier=Modifier.size(15.dp))}
            }
        }
    }
    viewer?.let{start->HandoverPhotoViewer(urls,start,text,accent,onDismiss={viewer=null})}
}

/** يحفظ الصورة في الجهاز فورًا ثم يرفعها إن توفر الاتصال؛ بدون إنترنت تبقى في الانتظار وتُرفع عند المزامنة. */
/** 1.0.102: صلاحية الكاميرا تُطلب قبل فتح كاميرا النظام؛ بدونها يرفض Android الفتح (Permission Denial). */
@Composable internal fun rememberCameraGate(text:(String,String)->String):(()->Unit)->Unit {
    val ctx=LocalContext.current
    var pending by remember { mutableStateOf<(()->Unit)?>(null) }
    var denied by remember { mutableStateOf(false) }
    val launcher=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->
        val action=pending; pending=null
        if(granted) action?.invoke() else denied=true
    }
    if(denied) AlertDialog(onDismissRequest={denied=false},icon={Icon(Icons.Default.PhotoCamera,null)},
        title={Text(text("صلاحية الكاميرا مطلوبة","Camera permission needed"),fontWeight=FontWeight.Bold)},
        text={DialogNoticeHost();Text(text("اسمح للتطبيق باستخدام الكاميرا لالتقاط الصور. إن رفضتها سابقًا ففعّلها من الإعدادات ← الأذونات ← الكاميرا.","Allow camera access to take photos. If you denied it before, enable it in Settings → Permissions → Camera."))},
        confirmButton={TextButton(onClick={denied=false;runCatching{ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:${ctx.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}}){Text(text("فتح الإعدادات","Open settings"))}},
        dismissButton={TextButton(onClick={denied=false}){Text(text("لاحقًا","Later"))}})
    return remember(launcher){ { action:()->Unit ->
        if(ctx.checkSelfPermission(Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED) action()
        else { pending=action; launcher.launch(Manifest.permission.CAMERA) }
    } }
}

@Composable internal fun rememberHandoverPhotoPicker(session:Session,text:(String,String)->String,onAdded:(String)->Unit,onReplaced:(String,String)->Unit,onRemoved:(String)->Unit,onStatus:(String)->Unit,onOffline:()->Unit):Pair<()->Unit,()->Unit> {
    val ctx=LocalContext.current
    val scope=rememberCoroutineScope()
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var offlineShown by remember { mutableStateOf(false) }
    fun queuedOffline(){ if(!offlineShown){ offlineShown=true; onOffline() } }
    fun handle(uris:List<Uri>) {
        if(uris.isEmpty()) return
        scope.launch {
            uris.take(8).forEach { uri ->
                val local=withContext(Dispatchers.IO){ saveHandoverPhotoLocally(ctx,uri) }
                if(local==null){ onStatus(text("تعذر قراءة الصورة المختارة","Could not read the selected photo")); return@forEach }
                onAdded(local)
                onStatus("")
                if(!hasValidatedInternet(ctx)){ queuedOffline(); return@forEach }
                try {
                    val fileUri=Uri.fromFile(handoverLocalFile(ctx,local))
                    val url=uploadMaintenanceImageToImgBB(ctx,fileUri,session)
                    ImageCache.saveUploaded(url,ctx,fileUri)
                    onReplaced(local,url)
                } catch(e:kotlinx.coroutines.CancellationException){ throw e }
                catch(e:IllegalArgumentException){ onRemoved(local); runCatching{handoverLocalFile(ctx,local).delete()}; onStatus(e.message ?: text("الملف ليس صورة صالحة","Not a valid image")) }
                catch(_:Exception){ queuedOffline() } // تبقى محفوظة وتُرفع مع المزامنة
            }
        }
    }
    val gallery=rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()){uris->handle(uris)}
    val camera=rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()){ok->
        val uri=cameraUri;cameraUri=null
        if(ok&&uri!=null) handle(listOf(uri)) else if(uri!=null) runCatching{ctx.contentResolver.delete(uri,null,null)}
    }
    val openGallery:()->Unit={ try{gallery.launch("image/*")}catch(e:Exception){onStatus(e.localizedMessage?:text("تعذر فتح المعرض","Could not open gallery"))} }
    val handoverCameraGate=rememberCameraGate(text)
    val openCamera:()->Unit={ handoverCameraGate{
        val values=ContentValues().apply{put(MediaStore.Images.Media.DISPLAY_NAME,"handover-${System.currentTimeMillis()}.jpg");put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");if(Build.VERSION.SDK_INT>=29)put(MediaStore.Images.Media.IS_PENDING,1)}
        val uri=runCatching{ctx.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values)}.getOrNull()
        if(uri==null) onStatus(text("تعذر فتح الكاميرا","Could not open camera"))
        else { cameraUri=uri; try{camera.launch(uri)}catch(e:Exception){cameraUri=null;runCatching{ctx.contentResolver.delete(uri,null,null)};onStatus(e.localizedMessage?:text("تعذر فتح الكاميرا","Could not open camera"))} }
    } }
    return openGallery to openCamera
}

@Composable internal fun HandoverAddPhotoTile(label:String,icon:ImageVector,onClick:()->Unit){
    Column(Modifier.size(width=96.dp,height=92.dp).clip(RoundedCornerShape(14.dp)).border(1.5.dp,HandoverTeal.copy(alpha=.55f),RoundedCornerShape(14.dp)).background(HandoverTeal.copy(alpha=.06f)).clickable(onClick=onClick),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
        Icon(icon,null,tint=HandoverTeal,modifier=Modifier.size(24.dp))
        Text(label,fontSize=11.sp,fontWeight=FontWeight.Bold,color=HandoverTeal,modifier=Modifier.padding(top=4.dp))
    }
}

/** 1.0.100: نافذة استلام مختصرة للمستلم قبل البدء — «استلام المهام» أو «لاحقًا» فقط. */
@Composable internal fun HandoverReceivePrompt(h:JSONObject,busy:Boolean,text:(String,String)->String,onLater:()->Unit,onAccept:()->Unit,onSeen:()->Unit={}){
    val items=remember(h.optString("updatedAt")){handoverItems(h)}
    val works=remember(h.optString("updatedAt")){handoverWorks(h)}
    val report=items.isEmpty() && works.isNotEmpty()
    val photos=handoverPhotos(h,"photosBefore")
    val urgent=h.optString("priority")=="urgent"
    val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)}
    Dialog(onDismissRequest=onLater,properties=DialogProperties(usePlatformDefaultWidth=false)){DialogNoticeHost();
        Column(Modifier.fillMaxWidth(.92f).widthIn(max=460.dp).clip(RoundedCornerShape(28.dp)).background(dialogSurface())){
            Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(TealDeep,TealMid,Color(0xFF31A88D)))).padding(horizontal=18.dp,vertical=18.dp)){
                Row(verticalAlignment=Alignment.CenterVertically){
                    Box(Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha=.18f)),contentAlignment=Alignment.Center){Icon(Icons.Default.SwapHoriz,null,tint=Color.White,modifier=Modifier.size(26.dp))}
                    Column(Modifier.weight(1f).padding(start=12.dp)){
                        Text(if(report)text("وصلك تقرير أعمال الشفت","Shift work report for you") else text("وصلتك مهام شفت","Shift tasks for you"),fontSize=18.sp,fontWeight=FontWeight.ExtraBold,color=Color.White)
                        Text(text("من ${h.optString("sender")} · ${handoverRelativeTime(h.optString("createdAt"),text)}","From ${h.optString("sender")} · ${handoverRelativeTime(h.optString("createdAt"),text)}"),fontSize=12.sp,color=Color.White.copy(alpha=.85f),maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                    if(urgent) Text(text("عاجل","Urgent"),fontSize=11.sp,fontWeight=FontWeight.ExtraBold,color=Color.White,modifier=Modifier.clip(CircleShape).background(Danger).padding(horizontal=10.dp,vertical=4.dp))
                }
            }
            Column(Modifier.fillMaxWidth().heightIn(max=520.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState).padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Text(handoverTitle(h),fontSize=16.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface,maxLines=3,overflow=TextOverflow.Ellipsis)
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    if(works.isNotEmpty()) HandoverPill(Icons.Default.DoneAll,text("${works.size} أعمال منجزة","${works.size} done"),Success)
                    if(items.isNotEmpty()) HandoverPill(Icons.Default.PlaylistAddCheck,text("${items.size} مهام","${items.size} tasks"),HandoverOrange)
                    if(photos.isNotEmpty()) HandoverPill(Icons.Default.PhotoLibrary,text("${photos.size} صور","${photos.size} photos"),Blue)
                }
                if(h.optString("note").isNotBlank()) Text(h.optString("note"),Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(HandoverTeal.copy(alpha=.07f)).padding(10.dp),fontSize=12.sp,lineHeight=18.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=4,overflow=TextOverflow.Ellipsis)
                // التقرير يُعرض كاملًا هنا؛ المهام تظهر بعد الاستلام.
                if(report) HandoverWorksTimeline(works,text)
                Row(Modifier.fillMaxWidth().padding(top=6.dp),horizontalArrangement=Arrangement.spacedBy(10.dp)){
                    OutlinedButton(onClick=onLater,enabled=!busy,modifier=Modifier.weight(1f).height(52.dp),shape=RoundedCornerShape(16.dp)){Text(text("لاحقًا","Later"),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurfaceVariant)}
                    if(report) Button(onClick=onSeen,enabled=!busy,modifier=Modifier.weight(1.6f).height(52.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=HandoverTeal)){Icon(Icons.Default.Visibility,null);Text(text("اطّلعت","Got it"),Modifier.padding(start=6.dp),fontWeight=FontWeight.ExtraBold,fontSize=15.sp)}
                    else Button(onClick=onAccept,enabled=!busy,modifier=Modifier.weight(1.6f).height(52.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=HandoverTeal)){Icon(Icons.Default.Check,null);Text(text("استلام المهام","Pick up tasks"),Modifier.padding(start=6.dp),fontWeight=FontWeight.ExtraBold,fontSize=15.sp)}
                }
            }
        }
    }
}

/** 1.0.103: الأعمال المنجزة مرتبة بالوقت كخط زمني. */
@Composable internal fun HandoverWorksTimeline(works:List<JSONObject>,text:(String,String)->String){
    if(works.isEmpty()) return
    val sorted=remember(works){ works.sortedBy{ it.optString("time") } }
    Column(Modifier.fillMaxWidth()){
        sorted.forEachIndexed{ index,w ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),verticalAlignment=Alignment.Top){
                Text(handoverClock(w.optString("time")).ifBlank{"—"},Modifier.width(48.dp).padding(top=1.dp),fontSize=12.sp,fontWeight=FontWeight.ExtraBold,color=Success,textAlign=TextAlign.Center)
                Column(Modifier.fillMaxHeight(),horizontalAlignment=Alignment.CenterHorizontally){
                    Box(Modifier.padding(top=4.dp).size(10.dp).clip(CircleShape).background(Success))
                    if(index<sorted.lastIndex) Box(Modifier.width(2.dp).weight(1f).background(Success.copy(alpha=.25f)))
                }
                Text(w.optString("text"),Modifier.weight(1f).padding(start=10.dp,bottom=if(index<sorted.lastIndex)12.dp else 0.dp),fontSize=13.sp,lineHeight=19.sp,color=MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable internal fun HandoverPill(icon:ImageVector,label:String,color:Color){
    Row(Modifier.clip(CircleShape).background(color.copy(alpha=.11f)).padding(horizontal=10.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically){
        Icon(icon,null,tint=color,modifier=Modifier.size(14.dp))
        Text(label,Modifier.padding(start=4.dp),fontSize=11.sp,fontWeight=FontWeight.Bold,color=color)
    }
}

@Composable internal fun HandoverPerson(label:String,name:String,color:Color,modifier:Modifier=Modifier){
    Column(modifier,horizontalAlignment=Alignment.CenterHorizontally){
        Box(Modifier.size(42.dp).clip(CircleShape).background(color.copy(alpha=.14f)),contentAlignment=Alignment.Center){Text(name.take(1).uppercase(),fontSize=17.sp,fontWeight=FontWeight.ExtraBold,color=color)}
        Text(label,Modifier.padding(top=4.dp),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text(name,fontSize=13.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface,maxLines=1,overflow=TextOverflow.Ellipsis)
        // 1.0.113: المسمى الوظيفي تحت الاسم
        val title=jobTitleDisplay(titleOfUser(appUserTitles,name),appEnglish)
        if(title.isNotBlank()) Text(title,fontSize=10.sp,fontWeight=FontWeight.SemiBold,color=color,maxLines=1,overflow=TextOverflow.Ellipsis)
    }
}

@Composable internal fun HandoverDetailsDialog(
    h:JSONObject,events:List<JSONObject>,session:Session,busy:Boolean,text:(String,String)->String,
    onDismiss:()->Unit,onAccept:()->Unit,onSaveProgress:(JSONArray,String,JSONArray)->Unit,onComplete:(JSONArray,String,JSONArray,String)->Unit,
    onReturn:(String)->Unit,onAcknowledge:()->Unit,onCancel:()->Unit,onResend:()->Unit,
    onRetrySync:()->Unit={},onDiscardSync:()->Unit={},onDelete:()->Unit={},onEdit:()->Unit={}
){
    val me=session.username
    val isReceiver=sameUserName(h.optString("receiver"),me)
    val isSender=sameUserName(h.optString("sender"),me)
    val status=handoverStatus(h)
    // المستلم يرى أولًا نافذة مختصرة فقط، لا التقرير الكامل.
    if(isReceiver && status=="pending"){ HandoverReceivePrompt(h,busy,text,onLater=onDismiss,onAccept=onAccept,onSeen={ onComplete(JSONArray(),"",JSONArray(),"") }); return }
    val works=remember(h.optString("updatedAt")){ handoverWorks(h) }
    val editable=isReceiver && status=="in_progress"
    val version=h.optString("updatedAt")
    val items=remember(version){handoverItems(h)}
    val doneState=remember(version){ mutableStateMapOf<String,Boolean>().apply{ items.forEach{ put(it.optString("id"),it.optBoolean("done")) } } }
    val commentState=remember(version){ mutableStateMapOf<String,String>().apply{ items.forEach{ put(it.optString("id"),it.optString("comment")) } } }
    val noteOpen=remember(version){ mutableStateMapOf<String,Boolean>() }
    var receiverComment by remember(version){ mutableStateOf(h.optString("receiverComment")) }
    var extrasOpen by remember(version){ mutableStateOf(h.optString("receiverComment").isNotBlank() || handoverPhotos(h,"photosAfter").isNotEmpty()) }
    val photosAfter=remember(version){ mutableStateListOf<String>().apply{ addAll(handoverPhotos(h,"photosAfter")) } }
    var uploadStatus by remember { mutableStateOf("") }
    var showOfflineNotice by remember { mutableStateOf(false) }
    var closeDialog by remember { mutableStateOf(false) }
    var confirmCancel by remember { mutableStateOf(false) }
    var timelineOpen by remember { mutableStateOf(false) }
    val (openGallery,openCamera)=rememberHandoverPhotoPicker(session,text,onAdded={photosAfter.add(it)},onReplaced={old,new->val i=photosAfter.indexOf(old);if(i>=0)photosAfter[i]=new},onRemoved={photosAfter.remove(it)},onStatus={uploadStatus=it},onOffline={showOfflineNotice=true})
    fun itemsPayload():JSONArray = JSONArray().apply{ items.forEach{ val id=it.optString("id"); put(JSONObject().put("id",id).put("done",doneState[id]==true).put("comment",commentState[id].orEmpty().trim())) } }
    fun photosPayload():JSONArray = JSONArray().apply{ photosAfter.forEach{ put(it) } }
    val doneCount=items.count{ doneState[it.optString("id")]==true }
    val color=handoverStatusColor(h)
    val rtl=LocalLayoutDirection.current==LayoutDirection.Rtl
    // الحذف للمُسلِّم أو المشرف فقط، والمستلم لا يملكه.
    val canDelete=isSender || session.admin
    var confirmDelete by remember { mutableStateOf(false) }
    val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)}
    Dialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){DialogNoticeHost();
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()){
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart=24.dp,bottomEnd=24.dp)).background(Brush.horizontalGradient(listOf(TealDeep,TealMid,Color(0xFF31A88D))))){
                DetailHeaderDecor(Modifier.matchParentSize()) // 1.0.166: نفس زخرفة رؤوس نوافذ التفاصيل
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(start=6.dp,end=6.dp,top=10.dp,bottom=16.dp),verticalAlignment=Alignment.CenterVertically){
                    IconButton(onClick=onDismiss){Icon(if(rtl)Icons.Default.ArrowForward else Icons.Default.ArrowBack,text("رجوع","Back"),tint=Color.White)}
                    Column(Modifier.weight(1f)){
                        Text(if(editable)text("مهام الشفت","Shift tasks") else text("تسليم واستلام الشفت","Shift handover"),fontSize=19.sp,fontWeight=FontWeight.ExtraBold,color=Color.White)
                        Text(if(editable)text("من ${h.optString("sender")} · #${h.optLong("id")}","From ${h.optString("sender")} · #${h.optLong("id")}") else "#${h.optLong("id")} · ${handoverRelativeTime(h.optString("createdAt"),text)}",fontSize=11.sp,color=Color.White.copy(alpha=.82f),maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                    if(busy) CircularProgressIndicator(Modifier.padding(end=10.dp).size(22.dp),color=Color.White,strokeWidth=2.dp)
                    // 1.0.103: المُسلِّم يعدّل التسليم ما دام مفتوحًا ولم تنتهِ مدته.
                    if((isSender||session.admin) && handoverIsActive(h) && h.optLong("id")>0L) IconButton(onClick=onEdit,enabled=!busy){Icon(Icons.Default.Edit,text("تعديل التسليم","Edit handover"),tint=Color.White)}
                    if(canDelete) IconButton(onClick={confirmDelete=true}){Icon(Icons.Default.DeleteOutline,text("حذف التسليم","Delete handover"),tint=Color.White)}
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.TopCenter){
            Column(Modifier.widthIn(max=640.dp).fillMaxWidth().focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState).padding(horizontal=14.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(11.dp)){
                val syncProblem=h.optString("_syncProblem")
                if(syncProblem.isNotBlank()) Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(HandoverOrange.copy(alpha=.09f)).padding(start=11.dp,end=4.dp,top=4.dp,bottom=4.dp),verticalAlignment=Alignment.CenterVertically){
                    Text(syncProblem,Modifier.weight(1f),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface,maxLines=3,overflow=TextOverflow.Ellipsis)
                    TextButton(onClick=onRetrySync){Text(text("إعادة","Retry"),color=HandoverTeal,fontWeight=FontWeight.Bold)}
                    TextButton(onClick=onDiscardSync){Text(text("حذف","Discard"),color=Danger)}
                }
                if(editable){
                    // ——— واجهة العمل: المهمة ثم النقاط فقط ———
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surface).border(1.dp,HandoverTeal.copy(alpha=.2f),RoundedCornerShape(18.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                        Row(verticalAlignment=Alignment.CenterVertically){
                            Text(handoverTitle(h),Modifier.weight(1f),fontSize=16.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
                            if(h.optString("priority")=="urgent") Text(text("عاجل","Urgent"),fontSize=11.sp,fontWeight=FontWeight.ExtraBold,color=Color.White,modifier=Modifier.clip(CircleShape).background(Danger).padding(horizontal=10.dp,vertical=4.dp))
                        }
                        if(h.optString("note").isNotBlank()) Text(h.optString("note"),Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(HandoverTeal.copy(alpha=.07f)).padding(10.dp),fontSize=12.sp,lineHeight=18.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        val before=handoverPhotos(h,"photosBefore")
                        if(before.isNotEmpty()) HandoverPhotoStrip(before,text)
                    }
                    handoverChecklistRefs(h).takeIf{ it.isNotEmpty() }?.let{ refs -> HandoverSectionCard(text("الفحص المرفق","Attached check"),SvgIcons.Checklist,accent=SectionChecklist){ refs.forEach{ ChecklistAttachCard(it,text) } } } // 1.0.175
                    if(works.isNotEmpty()) HandoverSectionCard(text("ما أنجزه ${h.optString("sender")}","What ${h.optString("sender")} did"),Icons.Default.DoneAll,accent=Success){ HandoverWorksTimeline(works,text) }
                    if(items.isNotEmpty()) Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)){
                        Row(verticalAlignment=Alignment.CenterVertically){
                            Text(text("النقاط","Points"),Modifier.weight(1f),fontSize=15.sp,fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.onSurface)
                            Text("$doneCount/${items.size}",fontSize=13.sp,fontWeight=FontWeight.ExtraBold,color=if(doneCount==items.size)Success else HandoverOrange)
                        }
                        LinearProgressIndicator(progress={ if(items.isEmpty()) 0f else doneCount.toFloat()/items.size },modifier=Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),color=if(doneCount==items.size)Success else HandoverOrange,trackColor=HandoverOrange.copy(alpha=.12f))
                        items.forEach{item->
                            val id=item.optString("id")
                            val done=doneState[id]==true
                            val hasNote=commentState[id].orEmpty().isNotBlank()
                            val shape=RoundedCornerShape(16.dp)
                            Column(Modifier.fillMaxWidth().clip(shape).background(if(done)Success.copy(alpha=.08f) else MaterialTheme.colorScheme.surface).border(1.dp,if(done)Success.copy(alpha=.35f) else Hairline,shape).animateContentSize()){
                                Row(Modifier.fillMaxWidth().clickable{doneState[id]=!done}.padding(start=4.dp,end=6.dp,top=4.dp,bottom=4.dp),verticalAlignment=Alignment.CenterVertically){
                                    Checkbox(checked=done,onCheckedChange={doneState[id]=it},colors=CheckboxDefaults.colors(checkedColor=Success))
                                    Text(item.optString("text"),Modifier.weight(1f),fontSize=14.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface)
                                    if(item.optBoolean("isNew")) Text(text("جديد","New"),Modifier.padding(horizontal=3.dp).clip(CircleShape).background(Blue.copy(alpha=.14f)).padding(horizontal=7.dp,vertical=2.dp),fontSize=10.sp,fontWeight=FontWeight.Bold,color=Blue)
                                    if(item.optBoolean("urgent")) Text(text("عاجل","Urgent"),Modifier.padding(horizontal=3.dp).clip(CircleShape).background(Danger).padding(horizontal=7.dp,vertical=2.dp),fontSize=10.sp,fontWeight=FontWeight.Bold,color=Color.White)
                                    if(!(noteOpen[id]==true || hasNote)) TextButton(onClick={noteOpen[id]=true},contentPadding=PaddingValues(horizontal=8.dp)){Icon(Icons.Default.Add,null,modifier=Modifier.size(15.dp),tint=Muted);Text(text("ملاحظة","Note"),fontSize=11.sp,color=Muted)}
                                }
                                if(noteOpen[id]==true || hasNote) OutlinedTextField(commentState[id].orEmpty(),{commentState[id]=it.take(500)},Modifier.fillMaxWidth().padding(start=12.dp,end=12.dp,bottom=10.dp),placeholder={Text(text("ملاحظة (اختياري)","Note (optional)"),fontSize=12.sp)},singleLine=true,textStyle=MaterialTheme.typography.bodySmall,shape=RoundedCornerShape(12.dp))
                            }
                        }
                    }
                    val extrasShape=RoundedCornerShape(16.dp)
                    Column(Modifier.fillMaxWidth().clip(extrasShape).background(MaterialTheme.colorScheme.surface).border(1.dp,Hairline,extrasShape).animateContentSize()){
                        Row(Modifier.fillMaxWidth().clickable{extrasOpen=!extrasOpen}.padding(horizontal=14.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically){
                            Icon(Icons.Default.Comment,null,tint=Blue,modifier=Modifier.size(18.dp))
                            Text(text("تعليق أو صور للمُسلِّم (اختياري)","Comment or photos for the sender (optional)"),Modifier.weight(1f).padding(horizontal=8.dp),fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface)
                            Icon(if(extrasOpen)Icons.Default.ExpandLess else Icons.Default.ExpandMore,null,tint=Muted)
                        }
                        if(extrasOpen) Column(Modifier.fillMaxWidth().padding(start=12.dp,end=12.dp,bottom=12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                            OutlinedTextField(receiverComment,{receiverComment=it.take(2000)},Modifier.fillMaxWidth().heightIn(min=84.dp),placeholder={Text(text("اكتب ما تريد إيصاله للمُسلِّم…","Anything to tell the sender…"))},shape=RoundedCornerShape(14.dp))
                            HandoverPhotoStrip(photosAfter.toList(),text,editable=true,onRemove={url->photosAfter.remove(url)},onGallery=openGallery,onCamera=openCamera)
                            if(uploadStatus.isNotBlank()) Text(uploadStatus,fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    // ——— التقرير (المُسلِّم، المشرف، أو بعد الإغلاق) ———
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        HandoverStatusChip(h,text)
                        if(h.optString("priority")=="urgent") Text(text("عاجل","Urgent"),fontSize=11.sp,fontWeight=FontWeight.ExtraBold,color=Color.White,modifier=Modifier.clip(CircleShape).background(Danger).padding(horizontal=10.dp,vertical=4.dp))
                        Spacer(Modifier.weight(1f))
                        val left=if(handoverIsActive(h)||(handoverIsFinal(h)&&status!="expired")) handoverRemaining(h,text) else ""
                        if(left.isNotBlank()) Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Timer,null,tint=Muted,modifier=Modifier.size(14.dp));Text(left,Modifier.padding(start=3.dp),fontSize=11.sp,color=Muted)}
                        HandoverSyncMark(h)
                    }
                    if(isSender && handoverIsActive(h) && h.has("receiverDevices") && h.optInt("receiverDevices")==0) Row(verticalAlignment=Alignment.CenterVertically){
                        Icon(Icons.Default.Info,null,tint=Muted,modifier=Modifier.size(14.dp))
                        Text(text("المستلم لم يفتح التطبيق بحسابه بعد التحديث؛ سيرى التسليم عند فتحه","The receiver hasn't opened the app since the update; they'll see it when they do"),Modifier.padding(start=5.dp),fontSize=11.sp,color=Muted)
                    }
                    val card=RoundedCornerShape(18.dp)
                    Column(Modifier.fillMaxWidth().clip(card).background(MaterialTheme.colorScheme.surface).border(1.dp,HandoverTeal.copy(alpha=.2f),card).padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                            HandoverPerson(text("من","From"),h.optString("sender"),HandoverTeal,Modifier.weight(1f))
                            Icon(if(rtl)Icons.Default.ArrowBack else Icons.Default.ArrowForward,null,tint=Muted,modifier=Modifier.size(22.dp))
                            HandoverPerson(text("إلى","To"),h.optString("receiver"),HandoverOrange,Modifier.weight(1f))
                        }
                        Text(handoverTitle(h),Modifier.fillMaxWidth(),fontSize=16.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface,textAlign=TextAlign.Center)
                        HandoverStepper(h,text)
                    }
                    if(works.isNotEmpty()) HandoverSectionCard(text("الأعمال المنجزة","Work done"),Icons.Default.DoneAll,accent=Success){ HandoverWorksTimeline(works,text) }
                    handoverChecklistRefs(h).takeIf{ it.isNotEmpty() }?.let{ refs -> HandoverSectionCard(text("الفحص المرفق","Attached check"),SvgIcons.Checklist,accent=SectionChecklist){ refs.forEach{ ChecklistAttachCard(it,text) } } } // 1.0.175
                    if(h.optString("note").isNotBlank()) HandoverSectionCard(text("ملاحظة التسليم","Handover note"),Icons.Default.Notes){
                        Text(h.optString("note"),fontSize=13.sp,lineHeight=19.sp,color=MaterialTheme.colorScheme.onSurface)
                    }
                    if(items.isNotEmpty()) HandoverSectionCard(text("مهام للشفت التالي","Tasks for next shift"),Icons.Default.PlaylistAddCheck,trailing={Text("$doneCount/${items.size}",fontSize=12.sp,fontWeight=FontWeight.ExtraBold,color=if(doneCount==items.size)Success else HandoverOrange)}){
                        val closed=handoverIsFinal(h)
                        items.forEach{item->
                            val done=item.optBoolean("done")
                            Row(Modifier.fillMaxWidth().padding(vertical=2.dp),verticalAlignment=Alignment.Top){
                                Icon(if(done)Icons.Default.CheckCircle else if(closed)Icons.Default.Cancel else Icons.Default.RadioButtonUnchecked,null,tint=if(done)Success else if(closed)Warning else Muted,modifier=Modifier.padding(top=1.dp).size(19.dp))
                                Column(Modifier.weight(1f).padding(start=8.dp)){
                                    Text(item.optString("text"),fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface)
                                    val c=item.optString("comment")
                                    if(c.isNotBlank()) Text(if(!done&&closed)text("السبب: $c","Reason: $c") else c,fontSize=12.sp,color=if(!done&&closed)Warning else MaterialTheme.colorScheme.onSurfaceVariant)
                                    if(done&&item.optString("doneBy").isNotBlank()) Text("✓ ${item.optString("doneBy")} · ${handoverDateTime(item.optString("doneAt"))}",fontSize=10.sp,color=Success)
                                }
                            }
                        }
                    }
                    val before=handoverPhotos(h,"photosBefore")
                    if(before.isNotEmpty()) HandoverSectionCard(text("صور التسليم","Handover photos"),Icons.Default.PhotoLibrary){ HandoverPhotoStrip(before,text) }
                    if(photosAfter.isNotEmpty()) HandoverSectionCard(text("صور العمل","Work photos"),Icons.Default.PhotoLibrary){ HandoverPhotoStrip(photosAfter.toList(),text) }
                    if(h.optString("receiverComment").isNotBlank()) HandoverSectionCard(text("رد المستلم","Receiver reply"),Icons.Default.Comment,accent=Success){
                        Text(h.optString("receiverComment"),fontSize=13.sp,lineHeight=19.sp,color=MaterialTheme.colorScheme.onSurface)
                    }
                    val anyReasonOnPoints=items.any{ !it.optBoolean("done") && it.optString("comment").isNotBlank() }
                    if(h.optString("closeReason").isNotBlank() && (status=="returned" || !anyReasonOnPoints)) HandoverSectionCard(if(status=="returned")text("سبب الإرجاع","Return reason") else text("سبب عدم إغلاق النقاط","Why points stayed open"),Icons.Default.Warning,accent=color){
                        Text(h.optString("closeReason"),fontSize=13.sp,lineHeight=19.sp,color=MaterialTheme.colorScheme.onSurface)
                    }
                    if(events.isNotEmpty()){
                        val tShape=RoundedCornerShape(16.dp)
                        Column(Modifier.fillMaxWidth().clip(tShape).background(MaterialTheme.colorScheme.surface).border(1.dp,Hairline,tShape).animateContentSize()){
                            Row(Modifier.fillMaxWidth().clickable{timelineOpen=!timelineOpen}.padding(horizontal=14.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically){
                                Icon(Icons.Default.History,null,tint=Blue,modifier=Modifier.size(18.dp))
                                Text(text("السجل الزمني (${events.size})","Timeline (${events.size})"),Modifier.weight(1f).padding(horizontal=8.dp),fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface)
                                Icon(if(timelineOpen)Icons.Default.ExpandLess else Icons.Default.ExpandMore,null,tint=Muted)
                            }
                            if(timelineOpen) Column(Modifier.padding(start=14.dp,end=14.dp,bottom=12.dp)){
                                events.forEachIndexed{index,e->
                                    Row(verticalAlignment=Alignment.Top){
                                        Column(horizontalAlignment=Alignment.CenterHorizontally){
                                            Box(Modifier.padding(top=4.dp).size(10.dp).clip(CircleShape).background(if(index==events.lastIndex)Blue else Blue.copy(alpha=.4f)))
                                            if(index<events.lastIndex) Box(Modifier.width(2.dp).height(30.dp).background(Blue.copy(alpha=.18f)))
                                        }
                                        Column(Modifier.padding(start=9.dp).weight(1f)){
                                            Text("${e.optString("actor")} — ${handoverEventLabel(e.optString("action"),text)}",fontSize=12.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface)
                                            val details=e.optString("details")
                                            Text(listOf(handoverDateTime(e.optString("created_at")),details).filter{it.isNotBlank()}.joinToString(" · "),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=2,overflow=TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            }
            val showAck=isSender && handoverIsFinal(h) && h.optString("acknowledgedAt").isBlank()
            val showResend=isSender && handoverIsFinal(h) && status!="completed"
            val actionsVisible=editable || (isSender && status=="pending") || showAck || showResend
            if(actionsVisible) Surface(shadowElevation=10.dp,color=MaterialTheme.colorScheme.surface){
                Box(Modifier.fillMaxWidth().navigationBarsPadding(),contentAlignment=Alignment.Center){
                Column(Modifier.widthIn(max=640.dp).fillMaxWidth().padding(horizontal=14.dp,vertical=10.dp)){
                    when {
                        editable -> Button(onClick={
                                if(items.any{ doneState[it.optString("id")]!=true }) closeDialog=true
                                else onComplete(itemsPayload(),receiverComment.trim(),photosPayload(),"")
                            },enabled=!busy,modifier=Modifier.fillMaxWidth().height(54.dp),shape=RoundedCornerShape(18.dp),colors=ButtonDefaults.buttonColors(containerColor=HandoverTeal)){
                                Icon(if(items.isEmpty())Icons.Default.Visibility else Icons.Default.DoneAll,null);Text(if(items.isEmpty())text("اطّلعت","Got it") else text("تم العمل — إرسال الرد","Done — send reply"),Modifier.padding(start=8.dp),fontWeight=FontWeight.ExtraBold,fontSize=15.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                            }
                        isSender && status=="pending" -> OutlinedButton(onClick={confirmCancel=true},enabled=!busy,modifier=Modifier.fillMaxWidth().height(50.dp),shape=RoundedCornerShape(16.dp)){Icon(Icons.Default.Close,null,tint=Danger);Text(text("إلغاء التسليم","Cancel handover"),Modifier.padding(start=4.dp),color=Danger)}
                        else -> Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                            if(showResend) OutlinedButton(onClick=onResend,enabled=!busy,modifier=Modifier.weight(1f).height(50.dp),shape=RoundedCornerShape(16.dp)){Icon(Icons.Default.SwapHoriz,null,tint=HandoverTeal);Text(text("إعادة التسليم","Hand over again"),Modifier.padding(start=4.dp),color=HandoverTeal,maxLines=1)}
                            if(showAck) Button(onClick=onAcknowledge,enabled=!busy,modifier=Modifier.weight(1f).height(50.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=color)){Icon(Icons.Default.Visibility,null);Text(text("اطّلعت","Got it"),Modifier.padding(start=6.dp),fontWeight=FontWeight.ExtraBold)}
                        }
                    }
                }
                }
            }
        }
    }
    if(showOfflineNotice) HandoverOfflineNotice(text){ showOfflineNotice=false }
    if(confirmDelete) DeleteConfirmationDialog(text("حذف التسليم؟","Delete handover?"),handoverTitle(h),
        text("سينتقل إلى سلة المحذوفات ويختفي عند الطرفين. يستطيع المشرف استعادته خلال 30 يومًا.","It moves to the trash and disappears for both people. An admin can restore it within 30 days."),
        LocalLayoutDirection.current==LayoutDirection.Ltr,onDismiss={confirmDelete=false},onConfirm={confirmDelete=false;onDelete()})
    if(closeDialog) {
        // النقاط غير المغلقة: علّمها كمنجزة أو اكتب سبب عدم إغلاقها.
        val open=remember{ items.filter{ doneState[it.optString("id")]!=true } }
        val fixDone=remember{ mutableStateMapOf<String,Boolean>() }
        val reasons=remember{ mutableStateMapOf<String,String>().apply{ open.forEach{ put(it.optString("id"),commentState[it.optString("id")].orEmpty()) } } }
        val ready=open.all{ val id=it.optString("id"); fixDone[id]==true || reasons[id].orEmpty().isNotBlank() }
        val closeScrollState=rememberScrollState();val closeScrollFocus=remember{FocusRequester()};val closeScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(closeScrollFocus)};AlertDialog(onDismissRequest={closeDialog=false},icon={Icon(Icons.Default.Warning,null,tint=Warning)},shape=RoundedCornerShape(24.dp),containerColor=dialogSurface(),
            title={Text(text("بقيت ${open.size} نقاط لم تُغلق","${open.size} points are still open"),fontWeight=FontWeight.Bold)},
            text={DialogNoticeHost();Column(Modifier.heightIn(max=440.dp).focusRequester(closeScrollFocus).focusable().windowsSmoothScroll(closeScrollState,closeScrollScope).verticalScroll(closeScrollState),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Text(text("علّم النقطة إن أنجزتها، أو اكتب سبب عدم إغلاقها.","Tick a point if you did it, or write why it stayed open."),fontSize=13.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                open.forEach{item->
                    val id=item.optString("id")
                    val fixed=fixDone[id]==true
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if(fixed)Success.copy(alpha=.08f) else Warning.copy(alpha=.07f)).padding(6.dp)){
                        Row(Modifier.fillMaxWidth().clickable{fixDone[id]=!fixed},verticalAlignment=Alignment.CenterVertically){
                            Checkbox(checked=fixed,onCheckedChange={fixDone[id]=it},colors=CheckboxDefaults.colors(checkedColor=Success))
                            Text(item.optString("text"),Modifier.weight(1f),fontSize=13.sp,fontWeight=FontWeight.SemiBold)
                        }
                        if(!fixed) OutlinedTextField(reasons[id].orEmpty(),{reasons[id]=it.take(300)},Modifier.fillMaxWidth().padding(horizontal=6.dp,vertical=2.dp),placeholder={Text(text("سبب عدم الإغلاق","Why it stayed open"),fontSize=12.sp)},singleLine=true,textStyle=MaterialTheme.typography.bodySmall,shape=RoundedCornerShape(12.dp))
                    }
                }
            }},
            confirmButton={Button(onClick={
                closeDialog=false
                val reasonLines=mutableListOf<String>()
                open.forEach{ val id=it.optString("id"); if(fixDone[id]==true) doneState[id]=true else { val r=reasons[id].orEmpty().trim(); commentState[id]=r; reasonLines+="• ${it.optString("text")}: $r" } }
                onComplete(itemsPayload(),receiverComment.trim(),photosPayload(),reasonLines.joinToString("\n").take(600))
            },enabled=ready && !busy,shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=HandoverTeal)){Text(text("إرسال الرد","Send reply"),fontWeight=FontWeight.Bold)}},
            dismissButton={TextButton(onClick={closeDialog=false}){Text(text("رجوع","Back"))}})
    }
    if(confirmCancel) AlertDialog(onDismissRequest={confirmCancel=false},
        title={Text(text("إلغاء التسليم؟","Cancel this handover?"),fontWeight=FontWeight.Bold)},
        text={DialogNoticeHost();Text(text("سيختفي التسليم من بطاقة المستلم ويصله إشعار بالإلغاء.","It will disappear from the receiver's card and they'll be notified."))},
        confirmButton={TextButton(onClick={confirmCancel=false;onCancel()}){Text(text("إلغاء التسليم","Cancel handover"),color=Danger)}},
        dismissButton={TextButton(onClick={confirmCancel=false}){Text(text("رجوع","Back"))}})
}

/** 1.0.103: شاشة تسليم الشفت — «ما أنجزته» بخط زمني + «مهام للشفت التالي» + مدة الظهور. تُستخدم للإنشاء والتعديل. */
/**
 * 1.0.153: ملخص الشفت — أعمالك من سجلات الصيانة في آخر 13 ساعة (شفت 12 ساعة + هامش)،
 * وأوامر العمل المفتوحة المسندة إليك. بديل «الأعمال الأخيرة» المحفوظة نصيًا (أُزيلت).
 */
internal data class ShiftSummaryWork(val key:String, val time:String, val text:String)
internal fun shiftSummaryWorks(logs:List<MaintenanceEntry>, username:String, now:Long=System.currentTimeMillis(), text:(String,String)->String):List<ShiftSummaryWork> =
    logs.asSequence().filter{ e ->
        val t=maintenanceTimestampMillis(e.raw)
        t in (now-13*3_600_000L)..(now+5*60_000L) && (sameUserName(maintenanceRecordOwner(e.raw),username) || sameUserName(e.raw.optString("employee"),username))
    }.sortedBy{ maintenanceTimestampMillis(it.raw) }.map{ e ->
        val type=maintenanceTypeLabel(e.raw.optString("workType").ifBlank{ e.title },text)
        val equip=e.raw.optString("pump",e.raw.optString("assetCode")).trim()
        val detail=e.details.lineSequence().map{ it.trim() }.firstOrNull{ it.isNotEmpty() }.orEmpty()
        val line=listOf(type,equip).filter{ it.isNotBlank() }.joinToString(" · ")+(if(detail.isNotBlank()) " — $detail" else "")
        ShiftSummaryWork("log:"+e.raw.optString("timestamp")+":"+equip, java.time.Instant.ofEpochMilli(maintenanceTimestampMillis(e.raw)).toString(), line.take(300))
    }.toList()
internal fun shiftOpenOrders(orders:List<WorkOrder>, username:String):List<WorkOrder> =
    orders.filter{ maintenanceStatusGroup(it.status)!="completed" && sameUserName(it.assigned,username) }.take(12)

@Composable internal fun HandoverCreateDialog(session:Session,users:List<String>,usersLoading:Boolean,template:JSONObject?,text:(String,String)->String,onDismiss:()->Unit,onSubmit:(JSONObject)->Unit,editing:JSONObject?=null,shiftLogs:List<MaintenanceEntry> = emptyList(),openOrders:List<WorkOrder> = emptyList()){
    val ctx=LocalContext.current
    val prefs=remember{ ctx.getSharedPreferences("handover_prefs",Context.MODE_PRIVATE) }
    val source=editing ?: template
    val receivers=remember(users,session.username){ users.filter{ !sameUserName(it,session.username) }.distinctBy{ it.lowercase(Locale.ROOT) }.sortedBy{ it.lowercase(Locale.ROOT) } }
    var receiver by remember { mutableStateOf(source?.optString("receiver").orEmpty()) }
    var receiverQuery by remember { mutableStateOf("") }
    // 1.0.140: اقتراح المستلم من جدول الدوام (صاحب الدوام التالي بنفس الحرف/المسمى) — يبقى الاختيار اليدوي متاحًا.
    val suggestedReceiver=remember(receivers){ if(editing!=null) null else suggestedHandoverReceiver(session.username,receivers) }
    LaunchedEffect(suggestedReceiver){ if(receiver.isBlank()&&suggestedReceiver!=null) receiver=suggestedReceiver }
    var title by remember { mutableStateOf(editing?.optString("title").orEmpty()) }
    var note by remember { mutableStateOf(source?.optString("note").orEmpty()) }
    var extrasOpen by remember { mutableStateOf(note.isNotBlank()) }
    val works=remember { mutableStateListOf<JSONObject>().apply{ editing?.let{ addAll(handoverWorks(it).map{ w -> JSONObject(w.toString()) }) } } }
    // المهام: عند التعديل تُحمّل كلها (المنجزة مقفلة)، وعند إعادة التسليم تُنقل غير المنجزة فقط.
    val tasks=remember { mutableStateListOf<JSONObject>().apply{
        editing?.let{ addAll(handoverItems(it).map{ i -> JSONObject().put("id",i.optString("id")).put("text",i.optString("text")).put("urgent",i.optBoolean("urgent")).put("done",i.optBoolean("done")) }) }
        if(editing==null) template?.let{ t -> addAll(handoverItems(t).filter{ !it.optBoolean("done") }.map{ JSONObject().put("text",it.optString("text")).put("urgent",it.optBoolean("urgent")) }) }
    } }
    val photos=remember { mutableStateListOf<String>().apply{ source?.let{ addAll(handoverPhotos(it,"photosBefore")) } } }
    // 1.0.175: فحوصات مرفقة كبطاقات ملخص (حتى 5)
    val attached=remember { mutableStateListOf<JSONObject>().apply{ editing?.let{ addAll(handoverChecklistRefs(it)) } } }
    var pickChecklist by remember { mutableStateOf(false) }
    var hours by remember { mutableIntStateOf(editing?.optInt("durationHours",HANDOVER_DEFAULT_HOURS) ?: HANDOVER_DEFAULT_HOURS) }
    var customHours by remember { mutableStateOf(false) }
    var newWork by remember { mutableStateOf("") }
    var newTask by remember { mutableStateOf("") }
    var newTaskUrgent by remember { mutableStateOf(false) }
    var uploadStatus by remember { mutableStateOf("") }
    var showOfflineNotice by remember { mutableStateOf(false) }
    val summaryWorks=remember(shiftLogs){ if(editing!=null) emptyList() else shiftSummaryWorks(shiftLogs,session.username,text=text) }
    val summaryOrders=remember(openOrders){ if(editing!=null) emptyList() else shiftOpenOrders(openOrders,session.username) }
    val (openGallery,openCamera)=rememberHandoverPhotoPicker(session,text,onAdded={photos.add(it)},onReplaced={old,new->val i=photos.indexOf(old);if(i>=0)photos[i]=new},onRemoved={photos.remove(it)},onStatus={uploadStatus=it},onOffline={showOfflineNotice=true})
    if(showOfflineNotice) HandoverOfflineNotice(text){ showOfflineNotice=false }
    if(pickChecklist) ChecklistAttachPicker(session.username,attached.map{ it.optString("clientId") }.toSet(),text,onDismiss={ pickChecklist=false }){ ref -> attached.add(ref); pickChecklist=false }
    fun addWork(v:String=newWork){ val t=v.trim(); if(t.isNotEmpty() && works.size<40){ works.add(JSONObject().put("id","w${System.currentTimeMillis()}").put("time",Instant.now().toString()).put("text",t.take(300))); if(v===newWork) newWork="" } }
    fun addTask(){ val t=newTask.trim(); if(t.isNotEmpty() && tasks.size<30){ tasks.add(JSONObject().put("text",t.take(300)).put("urgent",newTaskUrgent)); newTask=""; newTaskUrgent=false } }
    fun pickTime(index:Int){
        val cur=handoverMillis(works[index].optString("time")) ?: System.currentTimeMillis()
        val cal=java.util.Calendar.getInstance().apply{ timeInMillis=cur }
        TimePickerDialog(ctx,{_,hh,mm->
            val c=java.util.Calendar.getInstance().apply{ set(java.util.Calendar.HOUR_OF_DAY,hh); set(java.util.Calendar.MINUTE,mm); set(java.util.Calendar.SECOND,0) }
            // وقت بعد الآن يعني أمس (شفت ليلي)
            if(c.timeInMillis>System.currentTimeMillis()+5*60_000L) c.add(java.util.Calendar.DAY_OF_YEAR,-1)
            works[index]=JSONObject(works[index].toString()).put("time",Instant.ofEpochMilli(c.timeInMillis).toString())
        },cal.get(java.util.Calendar.HOUR_OF_DAY),cal.get(java.util.Calendar.MINUTE),true).show()
    }
    val sortedWorks=works.sortedBy{ it.optString("time") }
    val canSubmit=receiver.isNotBlank() && (works.isNotEmpty() || tasks.isNotEmpty() || newWork.isNotBlank() || newTask.isNotBlank() || title.isNotBlank() || attached.isNotEmpty())
    val rtl=LocalLayoutDirection.current==LayoutDirection.Rtl
    val dlgScrollState=rememberScrollState();val dlgScrollFocus=remember{FocusRequester()};val dlgScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(dlgScrollFocus)}
    Dialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){DialogNoticeHost();
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()){
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart=24.dp,bottomEnd=24.dp)).background(Brush.horizontalGradient(listOf(TealDeep,TealMid,Color(0xFF31A88D)))).statusBarsPadding()){
                Row(Modifier.fillMaxWidth().padding(horizontal=6.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
                    IconButton(onClick=onDismiss){Icon(Icons.Default.Close,text("إغلاق","Close"),tint=Color.White)}
                    Column(Modifier.weight(1f)){
                        Text(when{ editing!=null->text("تعديل التسليم","Edit handover"); template!=null->text("إعادة التسليم","Hand over again"); else->text("تسليم الشفت","Shift handover") },fontSize=19.sp,fontWeight=FontWeight.ExtraBold,color=Color.White)
                        Text(text("ما أنجزته، وما بقي للشفت التالي","What you did, and what's left for the next shift"),fontSize=11.sp,color=Color.White.copy(alpha=.82f),maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.TopCenter){
            Column(Modifier.widthIn(max=640.dp).fillMaxWidth().focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState,dlgScrollScope).verticalScroll(dlgScrollState).padding(horizontal=14.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                // ——— 1. إلى ———
                HandoverFormSection(text("إلى","To"),Icons.Default.Person,HandoverTeal){
                    if(editing!=null) Row(verticalAlignment=Alignment.CenterVertically){
                        HandoverAvatar(receiver,HandoverTeal,34.dp); Text(receiver,Modifier.padding(start=10.dp),fontSize=15.sp,fontWeight=FontWeight.Bold)
                    } else {
                        if(receivers.size>6) OutlinedTextField(receiverQuery,{receiverQuery=it},Modifier.fillMaxWidth(),placeholder={Text(text("ابحث عن موظف","Search a colleague"),fontSize=13.sp)},leadingIcon={Icon(SvgIcons.Search,null,modifier=Modifier.size(18.dp))},singleLine=true,shape=RoundedCornerShape(14.dp))
                        if(suggestedReceiver!=null) Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                            Icon(Icons.Default.CalendarMonth,null,tint=HandoverTeal,modifier=Modifier.size(14.dp))
                            Text(text("مقترح حسب جدول الدوام: $suggestedReceiver","Suggested by the rota: $suggestedReceiver"),fontSize=11.sp,fontWeight=FontWeight.SemiBold,color=HandoverTeal)
                        }
                        val shown=receivers.filter{ receiverQuery.isBlank() || it.contains(receiverQuery.trim(),ignoreCase=true) }
                        if(shown.isEmpty()) Text(if(usersLoading)text("جارٍ تحميل الموظفين…","Loading colleagues…") else text("لا يوجد موظفون","No colleagues"),fontSize=12.sp,color=Muted)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                            shown.forEach{ u ->
                                val sel=sameUserName(u,receiver)
                                Column(Modifier.width(78.dp).clip(RoundedCornerShape(16.dp)).background(if(sel)HandoverTeal.copy(alpha=.14f) else Color.Transparent).border(1.5.dp,if(sel)HandoverTeal else Hairline,RoundedCornerShape(16.dp)).clickable{ receiver=u }.padding(vertical=9.dp,horizontal=4.dp),horizontalAlignment=Alignment.CenterHorizontally){
                                    Box{ HandoverAvatar(u,if(sel)HandoverTeal else Muted,38.dp); if(sel) Box(Modifier.align(Alignment.BottomEnd).size(15.dp).clip(CircleShape).background(HandoverTeal),contentAlignment=Alignment.Center){Icon(Icons.Default.Check,null,tint=Color.White,modifier=Modifier.size(11.dp))} }
                                    Text(u,Modifier.padding(top=5.dp),fontSize=11.sp,fontWeight=if(sel)FontWeight.Bold else FontWeight.Normal,maxLines=1,overflow=TextOverflow.Ellipsis,textAlign=TextAlign.Center)
                                }
                            }
                        }
                    }
                }
                // ——— 2. ما أنجزته ———
                HandoverFormSection(text("ما أنجزته في شفتي","What I did this shift"),Icons.Default.DoneAll,Success,hint=text("للاطلاع فقط — لا يحتاج إجراء من المستلم","For information — no action needed")){
                    sortedWorks.forEach{ w ->
                        val index=works.indexOf(w)
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Success.copy(alpha=.07f)).padding(start=6.dp),verticalAlignment=Alignment.CenterVertically){
                            Surface(onClick={ pickTime(index) },shape=RoundedCornerShape(10.dp),color=Success.copy(alpha=.15f)){ Row(Modifier.padding(horizontal=8.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically){ Icon(Icons.Default.Schedule,null,tint=Success,modifier=Modifier.size(13.dp)); Text(handoverClock(w.optString("time")),Modifier.padding(start=4.dp),fontSize=12.sp,fontWeight=FontWeight.ExtraBold,color=Success) } }
                            Text(w.optString("text"),Modifier.weight(1f).padding(horizontal=9.dp),fontSize=13.sp)
                            IconButton(onClick={ works.remove(w) }){Icon(Icons.Default.Close,text("حذف","Remove"),tint=Muted,modifier=Modifier.size(17.dp))}
                        }
                    }
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        OutlinedTextField(newWork,{newWork=it.take(300)},Modifier.weight(1f),placeholder={Text(text("عمل أنجزته… (يُسجَّل بوقت الآن)","Something you did… (timed now)"),fontSize=13.sp)},singleLine=true,shape=RoundedCornerShape(14.dp),keyboardOptions=KeyboardOptions(imeAction=androidx.compose.ui.text.input.ImeAction.Done),keyboardActions=androidx.compose.foundation.text.KeyboardActions(onDone={addWork()}))
                        IconButton(onClick={addWork()},enabled=newWork.isNotBlank(),modifier=Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Success.copy(alpha=.13f))){Icon(Icons.Default.Add,text("إضافة","Add"),tint=Success)}
                    }
                    // 1.0.153: ملخص الشفت من سجلاتك — يُضاف بوقته الحقيقي، بضغطة لكل عمل أو للكل.
                    val pendingSummary=summaryWorks.filter{ sw -> works.none{ it.optString("src")==sw.key || it.optString("text").equals(sw.text,ignoreCase=true) } }
                    if(pendingSummary.isNotEmpty()) Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(4.dp)){
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                            Icon(SvgIcons.Wrench,null,tint=Success,modifier=Modifier.size(15.dp))
                            Text(text("من سجلاتك في هذا الشفت (${pendingSummary.size})","From your records this shift (${pendingSummary.size})"),Modifier.weight(1f).padding(horizontal=6.dp),fontSize=12.sp,fontWeight=FontWeight.Bold,color=Success)
                            TextButton(onClick={ uiTick(); pendingSummary.forEach{ sw -> if(works.size<40) works.add(JSONObject().put("id","w${System.nanoTime()}").put("time",sw.time).put("text",sw.text).put("src",sw.key)) } }){ Text(text("إضافة الكل","Add all"),fontSize=12.sp,color=Success,fontWeight=FontWeight.Bold) }
                        }
                        pendingSummary.take(6).forEach{ sw -> Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable{ uiTick(); if(works.size<40) works.add(JSONObject().put("id","w${System.nanoTime()}").put("time",sw.time).put("text",sw.text).put("src",sw.key)) }.padding(horizontal=4.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically){
                            Icon(Icons.Default.Add,null,tint=Success,modifier=Modifier.size(15.dp))
                            Text(handoverClock(sw.time),Modifier.padding(horizontal=6.dp),fontSize=11.sp,fontWeight=FontWeight.Bold,color=Success)
                            Text(sw.text,Modifier.weight(1f),fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                        } }
                    }
                }
                // ——— الفحص المرفق (1.0.175) ———
                HandoverFormSection(text("إرفاق فحص","Attach a check"),SvgIcons.Checklist,SectionChecklist,hint=text("اختياري — يظهر للمستلم كبطاقة ملخص تفتح التفاصيل","Optional — the receiver sees a summary card that opens the details")){
                    attached.toList().forEach{ ref -> ChecklistAttachCard(ref,text,onRemove={ attached.remove(ref) }) }
                    if(attached.size<5) OutlinedButton(onClick={ uiTick(); pickChecklist=true },Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,SectionChecklist.copy(alpha=.45f))){
                        Icon(SvgIcons.Plus,null,Modifier.size(16.dp),tint=SectionChecklist); Spacer(Modifier.width(6.dp)); Text(text("اختر من فحوصاتك","Pick from your checks"),color=SectionChecklist,fontWeight=FontWeight.SemiBold)
                    }
                }
                // ——— 3. مهام للشفت التالي ———
                HandoverFormSection(text("مهام للشفت التالي","Tasks for the next shift"),Icons.Default.PlaylistAddCheck,HandoverOrange,hint=text("اختياري — يعلّمها المستلم عند إنجازها","Optional — the receiver ticks them off")){
                    tasks.forEachIndexed{ index,t ->
                        val locked=t.optBoolean("done")
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if(locked)Success.copy(alpha=.07f) else HandoverOrange.copy(alpha=.07f)).padding(start=10.dp),verticalAlignment=Alignment.CenterVertically){
                            if(locked) Icon(Icons.Default.CheckCircle,null,tint=Success,modifier=Modifier.size(18.dp)) else Text("${index+1}.",fontWeight=FontWeight.Bold,color=HandoverOrange,fontSize=12.sp)
                            Text(t.optString("text"),Modifier.weight(1f).padding(horizontal=8.dp),fontSize=13.sp,color=if(locked)Muted else MaterialTheme.colorScheme.onSurface)
                            if(locked) Text(text("منجزة","Done"),Modifier.padding(end=12.dp),fontSize=10.sp,color=Success,fontWeight=FontWeight.Bold)
                            else {
                                val u=t.optBoolean("urgent")
                                IconButton(onClick={ tasks[index]=JSONObject(t.toString()).put("urgent",!u) }){Icon(Icons.Default.PriorityHigh,text("عاجل","Urgent"),tint=if(u)Danger else Muted.copy(alpha=.5f),modifier=Modifier.size(18.dp))}
                                IconButton(onClick={ tasks.removeAt(index) }){Icon(Icons.Default.Close,text("حذف","Remove"),tint=Muted,modifier=Modifier.size(17.dp))}
                            }
                        }
                    }
                    // 1.0.155: أوامر العمل لا تُنسخ كمهام (كان تكرارًا قد يختلف). تُعرض للعلم فقط بحالتها الحية،
                    // والمستلم يتابعها من «أوامر العمل»؛ المهام هنا للتذكيرات القصيرة فقط.
                    if(summaryOrders.isNotEmpty()) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(OrderAccent.copy(alpha=.06f)).padding(horizontal=10.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                        Row(verticalAlignment=Alignment.CenterVertically){
                            Icon(SvgIcons.Clipboard,null,tint=OrderAccent,modifier=Modifier.size(15.dp))
                            Text(text("${summaryOrders.size} أمر عمل مفتوح باسمك — يبقى في «أوامر العمل» ويراه المستلم هناك","${summaryOrders.size} open work orders assigned to you — they stay in Work orders"),Modifier.weight(1f).padding(horizontal=6.dp),fontSize=11.sp,fontWeight=FontWeight.SemiBold,color=OrderAccent)
                        }
                        summaryOrders.take(4).forEach{ o -> Row(verticalAlignment=Alignment.CenterVertically){
                            Box(Modifier.size(7.dp).clip(CircleShape).background(orderPriorityColor(o.priority)))
                            Text(listOf(o.description.lineSequence().firstOrNull().orEmpty().trim(),o.asset).filter{ it.isNotBlank() }.joinToString(" · "),Modifier.weight(1f).padding(horizontal=6.dp),fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                            Text(maintenanceOrderStatusLabel(o.status,text),fontSize=10.sp,fontWeight=FontWeight.Bold,color=orderStatusColor(o.status))
                        } }
                    }
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        IconButton(onClick={ newTaskUrgent=!newTaskUrgent },modifier=Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(if(newTaskUrgent)Danger.copy(alpha=.14f) else Color.Transparent)){Icon(Icons.Default.PriorityHigh,text("عاجل","Urgent"),tint=if(newTaskUrgent)Danger else Muted)}
                        OutlinedTextField(newTask,{newTask=it.take(300)},Modifier.weight(1f),placeholder={Text(text("مهمة للشفت التالي…","Task for the next shift…"),fontSize=13.sp)},singleLine=true,shape=RoundedCornerShape(14.dp),keyboardOptions=KeyboardOptions(imeAction=androidx.compose.ui.text.input.ImeAction.Done),keyboardActions=androidx.compose.foundation.text.KeyboardActions(onDone={addTask()}))
                        IconButton(onClick={addTask()},enabled=newTask.isNotBlank(),modifier=Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(HandoverOrange.copy(alpha=.13f))){Icon(Icons.Default.Add,text("إضافة","Add"),tint=HandoverOrange)}
                    }
                }
                // ——— 4. مدة الظهور ———
                HandoverFormSection(text("مدة الظهور على الرئيسية","Show on home for"),Icons.Default.Timer,Blue,hint=text("بعدها يختفي التسليم ويبقى في السجل","Then it hides and stays in the log")){
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically){
                        listOf(4,8,12,24).forEach{ v -> FilterChip(!customHours && hours==v,{ hours=v; customHours=false },label={Text(text("$v ساعة","$v h"),fontWeight=if(hours==v&&!customHours)FontWeight.Bold else FontWeight.Normal)}) }
                        FilterChip(customHours,{ customHours=true },label={Text(text("مخصص","Custom"))})
                    }
                    if(customHours) Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        IconButton(onClick={ hours=(hours-1).coerceAtLeast(1) }){Icon(Icons.Default.Remove,null)}
                        Text(text("$hours ساعة","$hours h"),fontSize=16.sp,fontWeight=FontWeight.ExtraBold)
                        IconButton(onClick={ hours=(hours+1).coerceAtMost(72) }){Icon(Icons.Default.Add,null)}
                    }
                }
                // ——— 5. عنوان وملاحظة وصور (مطوي) ———
                val shape=RoundedCornerShape(18.dp)
                Column(Modifier.fillMaxWidth().clip(shape).background(MaterialTheme.colorScheme.surface).border(1.dp,Hairline,shape).animateContentSize()){
                    Row(Modifier.fillMaxWidth().clickable{ extrasOpen=!extrasOpen }.padding(horizontal=14.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically){
                        Icon(Icons.Default.Notes,null,tint=Muted,modifier=Modifier.size(18.dp))
                        Text(text("عنوان وملاحظة وصور (اختياري)","Title, note and photos (optional)"),Modifier.weight(1f).padding(horizontal=8.dp),fontSize=13.sp,fontWeight=FontWeight.SemiBold)
                        if(photos.isNotEmpty()) Text("${photos.size}",fontSize=11.sp,color=Muted)
                        Icon(if(extrasOpen)Icons.Default.ExpandLess else Icons.Default.ExpandMore,null,tint=Muted)
                    }
                    if(extrasOpen) Column(Modifier.fillMaxWidth().padding(start=12.dp,end=12.dp,bottom=12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                        OutlinedTextField(title,{title=it.take(200)},Modifier.fillMaxWidth(),label={Text(text("عنوان (مثل: شفت الصباح)","Title (e.g. morning shift)"))},singleLine=true,shape=RoundedCornerShape(14.dp))
                        OutlinedTextField(note,{note=it.take(2000)},Modifier.fillMaxWidth(),label={Text(text("ملاحظة","Note"))},minLines=2,shape=RoundedCornerShape(14.dp))
                        HandoverPhotoStrip(photos.toList(),text,editable=true,onRemove={url->photos.remove(url)},onGallery=openGallery,onCamera=openCamera)
                        if(uploadStatus.isNotBlank()) Text(uploadStatus,fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
            }
            Surface(shadowElevation=10.dp,color=MaterialTheme.colorScheme.surface){
                Box(Modifier.fillMaxWidth().navigationBarsPadding(),contentAlignment=Alignment.Center){
                Row(Modifier.widthIn(max=640.dp).fillMaxWidth().padding(horizontal=14.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
                    val wc=works.size+(if(newWork.isNotBlank())1 else 0); val tc=tasks.size+(if(newTask.isNotBlank())1 else 0)
                    Column(Modifier.weight(1f)){
                        Text(listOfNotNull(if(wc>0)text("$wc أعمال","$wc done") else null,if(tc>0)text("$tc مهام","$tc tasks") else null).joinToString(" · ").ifBlank{ text("لم تُضف شيئًا بعد","Nothing added yet") },fontSize=13.sp,fontWeight=FontWeight.Bold,maxLines=1)
                        Text(text("يظهر $hours ساعة","Shown for $hours h")+(if(receiver.isNotBlank()) text(" · إلى $receiver"," · to $receiver") else ""),fontSize=11.sp,color=Muted,maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                    Button(onClick={
                        if(newWork.isNotBlank()) addWork()
                        if(newTask.isNotBlank()) addTask()
                        val items=JSONArray().apply{ tasks.forEach{ t -> put(JSONObject().put("text",t.optString("text")).put("urgent",t.optBoolean("urgent")).apply{ if(t.optString("id").isNotBlank()) put("id",t.optString("id")) }) } }
                        val ws=JSONArray().apply{ works.sortedBy{ it.optString("time") }.forEach{ put(JSONObject(it.toString()).apply{ remove("src") }) } }
                        val payload=JSONObject().put("receiver",receiver).put("title",title.trim()).put("note",note.trim())
                            .put("priority",if(tasks.any{ it.optBoolean("urgent") && !it.optBoolean("done") })"urgent" else "normal")
                            .put("items",items).put("works",ws).put("checklists",JSONArray().apply{ attached.forEach{ put(it) } }).put("durationHours",hours).put("photos",JSONArray().apply{photos.forEach{put(it)}})
                        prefs.edit().remove("recent_works").apply()
                        onSubmit(payload)
                    },enabled=canSubmit,modifier=Modifier.height(50.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=HandoverTeal)){
                        Icon(if(editing!=null)Icons.Default.Save else Icons.Default.SwapHoriz,null,modifier=Modifier.size(18.dp))
                        Text(if(editing!=null)text("حفظ التعديل","Save changes") else text("إرسال","Send"),Modifier.padding(start=6.dp),fontWeight=FontWeight.ExtraBold)
                    }
                }
                }
            }
        }
    }
}

@Composable internal fun HandoverAvatar(name:String,color:Color,size:androidx.compose.ui.unit.Dp){
    Box(Modifier.size(size).clip(CircleShape).background(color.copy(alpha=.15f)),contentAlignment=Alignment.Center){Text(name.trim().take(1).uppercase(),fontSize=(size.value*0.42f).sp,fontWeight=FontWeight.ExtraBold,color=color)}
}

@Composable internal fun HandoverFormSection(title:String,icon:ImageVector,accent:Color,hint:String="",content:@Composable ColumnScope.()->Unit){
    val shape=RoundedCornerShape(18.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(MaterialTheme.colorScheme.surface).border(1.dp,accent.copy(alpha=.22f),shape).padding(14.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha=.13f)),contentAlignment=Alignment.Center){Icon(icon,null,tint=accent,modifier=Modifier.size(18.dp))}
            Column(Modifier.weight(1f).padding(start=10.dp)){
                Text(title,fontSize=15.sp,fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.onSurface)
                if(hint.isNotBlank()) Text(hint,fontSize=11.sp,color=Muted)
            }
        }
        content()
    }
}

@Composable internal fun HandoversTab(handovers:List<JSONObject>,me:String,isAdmin:Boolean,text:(String,String)->String,onOpen:(JSONObject)->Unit){
    var filter by rememberSaveable { mutableStateOf("") }
    var person by rememberSaveable { mutableStateOf("") }
    var personMenu by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    // الخادم لا يرسل لغير المشرف إلا تسليماته؛ المشرف يرى الكل ويصفّي بالموظف.
    val people=remember(handovers){ handovers.flatMap{ listOf(it.optString("sender"),it.optString("receiver")) }.filter{it.isNotBlank()}.distinctBy{it.lowercase(Locale.ROOT)}.sortedBy{it.lowercase(Locale.ROOT)} }
    val scoped=remember(handovers,person){ if(person.isBlank()) handovers else handovers.filter{ sameUserName(it.optString("sender"),person)||sameUserName(it.optString("receiver"),person) } }
    fun group(h:JSONObject):String = when(handoverStatus(h)){"pending"->"pending";"in_progress"->"in_progress";"completed"->"completed";"partial","returned","expired"->"closed_other";else->"cancelled"}
    val visible=remember(scoped,filter,query){ scoped.filter{ h -> (filter.isBlank()||group(h)==filter) && (query.isBlank()||listOf("equipment","title","note","sender","receiver","receiverComment").any{ h.optString(it).contains(query.trim(),ignoreCase=true) }||(handoverItems(h)+handoverWorks(h)).any{ it.optString("text").contains(query.trim(),ignoreCase=true) }) } }
    val hovListState=rememberLazyListState();val hovScrollFocus=remember{FocusRequester()};val hovScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(hovScrollFocus)};LazyColumn(state=hovListState,modifier=Modifier.fillMaxSize().focusRequester(hovScrollFocus).focusable().windowsSmoothListScroll(hovListState,hovScrollScope),contentPadding=PaddingValues(horizontal=12.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
        item(key="handover-filters"){
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    listOf(Triple("pending",text("بانتظار","Waiting"),HandoverTeal),Triple("in_progress",text("جارٍ","Active"),HandoverOrange),Triple("completed",text("مكتمل","Done"),Success),Triple("closed_other",text("جزئي/منتهٍ","Partial/expired"),Warning)).forEach{(key,label,color)->
                        OrderFilterStat(label,scoped.count{group(it)==key},color,filter==key,Modifier.weight(1f)){ filter=if(filter==key) "" else key }
                    }
                }
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    OutlinedTextField(query,{query=it},Modifier.weight(1f).heightIn(min=48.dp),placeholder={Text(text("بحث بالمعدة أو الموظف","Search equipment or person"),fontSize=12.sp)},leadingIcon={Icon(SvgIcons.Search,null,modifier=Modifier.size(18.dp))},singleLine=true,shape=RoundedCornerShape(14.dp))
                    if(isAdmin) Box {
                        FilterChip(person.isNotBlank(),{personMenu=true},label={Text(person.ifBlank{text("كل الموظفين","Everyone")},fontSize=11.sp,maxLines=1)},trailingIcon={Icon(Icons.Default.ArrowDropDown,null,modifier=Modifier.size(16.dp))})
                        DropdownMenu(expanded=personMenu,onDismissRequest={personMenu=false}){
                            DropdownMenuItem(text={Text(text("كل الموظفين","Everyone"))},onClick={person="";personMenu=false})
                            people.forEach{p->DropdownMenuItem(text={Text(p)},onClick={person=p;personMenu=false})}
                        }
                    }
                }
            }
        }
        if(visible.isEmpty()) item(key="handover-empty"){ Box(Modifier.fillMaxWidth().height(220.dp)){ EmptyState(text("لا توجد تسليمات مطابقة","No matching handovers")) } }
        items(visible,key={"handover-row-${handoverKey(it)}"}){h->
            val color=handoverStatusColor(h)
            val shape=RoundedCornerShape(16.dp)
            val arrow=if(LocalLayoutDirection.current==LayoutDirection.Rtl) "←" else "→"
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(shape).background(MaterialTheme.colorScheme.surface).border(1.dp,color.copy(alpha=.22f),shape).clickable{onOpen(h)},verticalAlignment=Alignment.CenterVertically){
                Box(Modifier.width(5.dp).fillMaxHeight().background(color))
                Column(Modifier.weight(1f).padding(horizontal=11.dp,vertical=9.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Text(handoverTitle(h),Modifier.weight(1f),fontSize=14.sp,fontWeight=FontWeight.ExtraBold,maxLines=1,overflow=TextOverflow.Ellipsis,color=MaterialTheme.colorScheme.onSurface)
                        HandoverSyncMark(h)
                        HandoverStatusChip(h,text,compact=true)
                    }
                    if(h.optString("equipment").isNotBlank()&&h.optString("title").isNotBlank()) Text(h.optString("equipment"),fontSize=12.sp,color=HandoverTeal,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis)
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Text("${h.optString("sender")} $arrow ${h.optString("receiver")}",Modifier.weight(1f),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1)
                        Text(handoverDateTime(h.optString("createdAt")),fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1)
                    }
                    HandoverProgress(h,text,color)
                }
            }
        }
    }
}

/** سلة محذوفات التسليمات (للمشرف): استعادة أو حذف نهائي، وتُفرَّغ تلقائيًا بعد 30 يومًا. */
@Composable internal fun HandoverTrashScreen(rows:List<JSONObject>,loading:Boolean,english:Boolean,text:(String,String)->String,onRefresh:()->Unit,onRestore:(JSONObject)->Unit,onPurge:(JSONObject)->Unit,onEmpty:()->Unit,onBack:()->Unit={}){
    var confirmPurge by remember { mutableStateOf<JSONObject?>(null) }
    var confirmEmpty by remember { mutableStateOf(false) }
    val trashListState=rememberLazyListState();val trashScrollFocus=remember{FocusRequester()};val trashScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(trashScrollFocus)};LazyColumn(state=trashListState,modifier=Modifier.fillMaxSize().focusRequester(trashScrollFocus).focusable().windowsSmoothListScroll(trashListState,trashScrollScope),contentPadding=PaddingValues(horizontal=12.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
        item(key="trash-header"){
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick=onBack){Icon(if(english)Icons.Default.ArrowBack else Icons.Default.ArrowForward,text("رجوع","Back"),tint=Danger)};Text(text("رجوع","Back"),fontWeight=FontWeight.Bold,fontSize=13.sp,color=Danger)}
                SectionHeader(SvgIcons.Trash,text("سلة محذوفات التسليمات","Handover trash"),text("تُحذف نهائيًا تلقائيًا بعد 30 يومًا من الحذف","Permanently removed 30 days after deletion"),Danger)
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    Text(text("${rows.size} تسليم في السلة","${rows.size} in the trash"),Modifier.weight(1f),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                    IconButton(onClick=onRefresh){Icon(Icons.Default.Refresh,text("تحديث","Refresh"),tint=Muted)}
                    if(rows.isNotEmpty()) OutlinedButton(onClick={confirmEmpty=true},shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,Danger.copy(alpha=.5f))){Text(text("إفراغ السلة","Empty trash"),color=Danger,fontWeight=FontWeight.Bold)}
                }
            }
        }
        if(loading && rows.isEmpty()) item(key="trash-loading"){ Box(Modifier.fillMaxWidth().padding(30.dp),contentAlignment=Alignment.Center){ CircularProgressIndicator(color=HandoverTeal) } }
        else if(rows.isEmpty()) item(key="trash-empty"){ Box(Modifier.fillMaxWidth().height(260.dp)){ EmptyState(text("سلة المحذوفات فارغة","The trash is empty")) } }
        items(rows,key={"trash-${it.optLong("id")}"}){h->
            val shape=RoundedCornerShape(18.dp)
            val daysLeft=handoverMillis(h.optString("purgeAt"))?.let{ ((it-System.currentTimeMillis())/(24L*60L*60L*1000L)).coerceAtLeast(0L) }
            val arrow=if(LocalLayoutDirection.current==LayoutDirection.Rtl) "←" else "→"
            Column(Modifier.fillMaxWidth().clip(shape).background(MaterialTheme.colorScheme.surface).border(1.dp,Danger.copy(alpha=.18f),shape).padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                Row(verticalAlignment=Alignment.CenterVertically){
                    Text(handoverTitle(h),Modifier.weight(1f),fontSize=15.sp,fontWeight=FontWeight.ExtraBold,maxLines=1,overflow=TextOverflow.Ellipsis,color=MaterialTheme.colorScheme.onSurface)
                    HandoverStatusChip(h,text,compact=true)
                }
                Text("${h.optString("sender")} $arrow ${h.optString("receiver")}",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text("حذفه ${h.optString("deletedBy")} · ${handoverDateTime(h.optString("deletedAt"))}","Deleted by ${h.optString("deletedBy")} · ${handoverDateTime(h.optString("deletedAt"))}"),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                if(daysLeft!=null) Text(text("يُحذف نهائيًا بعد $daysLeft يوم","Permanently deleted in $daysLeft days"),fontSize=11.sp,fontWeight=FontWeight.Bold,color=if(daysLeft<=3)Danger else Warning)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    Button(onClick={onRestore(h)},modifier=Modifier.weight(1f).height(42.dp),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=HandoverTeal)){Icon(Icons.Default.Restore,null,modifier=Modifier.size(17.dp));Text(text("استعادة","Restore"),Modifier.padding(start=5.dp),fontWeight=FontWeight.Bold)}
                    OutlinedButton(onClick={confirmPurge=h},modifier=Modifier.weight(1f).height(42.dp),shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,Danger.copy(alpha=.5f))){Icon(Icons.Default.DeleteForever,null,tint=Danger,modifier=Modifier.size(17.dp));Text(text("حذف نهائي","Delete forever"),Modifier.padding(start=5.dp),color=Danger,fontWeight=FontWeight.Bold)}
                }
            }
        }
    }
    confirmPurge?.let{h-> DeleteConfirmationDialog(text("حذف نهائي؟","Delete forever?"),handoverTitle(h),text("لا يمكن التراجع؛ سيُحذف التسليم وسجله الزمني نهائيًا.","This can't be undone; the handover and its timeline are removed for good."),english,onDismiss={confirmPurge=null},onConfirm={confirmPurge=null;onPurge(h)}) }
    if(confirmEmpty) DeleteConfirmationDialog(text("إفراغ سلة المحذوفات؟","Empty the trash?"),text("${rows.size} تسليم","${rows.size} handovers"),text("ستُحذف كل التسليمات في السلة نهائيًا ولا يمكن التراجع.","Every handover in the trash will be permanently deleted. This can't be undone."),english,onDismiss={confirmEmpty=false},onConfirm={confirmEmpty=false;onEmpty()})
}
