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

// العمل بدون إنترنت: صندوق «الانتظار» والمزامنة التلقائية وحركات المخزون المعلّقة.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

internal fun offlineOutboxKey(actor: String) = "${actor}_offline_outbox"
internal fun readOfflineOutbox(prefs: android.content.SharedPreferences, actor: String): MutableList<JSONObject> {
    val rows = cachedJson(prefs, offlineOutboxKey(actor))?.optJSONArray("operations") ?: JSONArray()
    return (0 until rows.length()).mapNotNull { rows.optJSONObject(it)?.let { row -> JSONObject(row.toString()) } }.toMutableList()
}
internal val offlineOutboxLock = Any()
internal fun mutateOfflineOutbox(prefs: android.content.SharedPreferences, actor: String, block: (MutableList<JSONObject>) -> Unit) {
    synchronized(offlineOutboxLock) {
        val rows = readOfflineOutbox(prefs, actor)
        block(rows)
        DataCache.putDurable(prefs, offlineOutboxKey(actor), JSONObject().put("operations", JSONArray().apply { rows.forEach { put(JSONObject(it.toString())) } }))
    }
}
internal fun updateOfflineReceipt(prefs: android.content.SharedPreferences, actor: String, update: JSONObject) {
    val id = update.optString("operationId")
    mutateOfflineOutbox(prefs, actor) { rows ->
        val current = rows.firstOrNull { it.optString("operationId") == id && it.optString("actor") == actor }
        if (current != null) {
            for (key in listOf("status", "statusMessage", "serverResult")) if (update.has(key)) current.put(key, update.opt(key))
        }
    }
}
internal fun claimConfirmedUploadNotices(prefs: android.content.SharedPreferences, actor: String): List<JSONObject> {
    if (actor.isBlank()) return emptyList()
    val claimed = mutableListOf<JSONObject>()
    mutateOfflineOutbox(prefs, actor) { rows ->
        rows.filter { it.optString("actor") == actor && it.optString("status") == "synced" && !it.optBoolean("uploadNotified", false) }
            .forEach { row ->
                row.put("uploadNotified", true)
                // التسليم يُرفع بصمت: علامته الوحيدة هي الساعة على البطاقة.
                if (!row.optString("type").startsWith("handover_")) claimed.add(JSONObject(row.toString()))
            }
    }
    return claimed
}

/** Claim each confirmed operation once before notifying, so UI and WorkManager cannot double-alert. */
internal fun notifyConfirmedUploads(context: Context, prefs: android.content.SharedPreferences, actor: String, allowInAppOnly: Boolean = false): Int {
    val systemPermissionGranted = Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    if (!allowInAppOnly && (isAndroidPlusForeground() || !systemPermissionGranted)) return 0
    val rows = claimConfirmedUploadNotices(prefs, actor)
    if (rows.isEmpty()) return 0
    val uiPrefs = context.getSharedPreferences("androidplus_ui", Context.MODE_PRIVATE)
    val soundEnabled = uiPrefs.getBoolean("soundEnabled", true)
    UiSound.enabled = soundEnabled
    val count = rows.size
    val body = if (count == 1) tr("تم الرفع","Uploaded") else tr("تم رفع $count عمليات","$count operations uploaded")
    val batchKey = rows.map { it.optString("operationId") }.sorted().joinToString("|")
    val stableNotificationId = (batchKey.hashCode() and 0x7fffffff).coerceAtLeast(1)
    if (!allowInAppOnly && !isAndroidPlusForeground()) AppAlerts.post(context, "upload", "النظام المتكامل", body, stableNotificationId)
    if (soundEnabled) UiSound.play(context, "upload")
    return count
}

internal fun isQueueProblem(op: JSONObject) = op.optString("status") == "conflict" || op.optString("status") == "needs_login"
// مشكلات التسليم تظهر كنقطة برتقالية على البطاقة نفسها، لا في شريط التنبيه العام.
internal fun isBannerQueueProblem(op: JSONObject) = isQueueProblem(op) && !op.optString("type").startsWith("handover_")
internal fun firstQueueProblem(prefs: android.content.SharedPreferences, actor: String): JSONObject? =
    readOfflineOutbox(prefs, actor).firstOrNull { isBannerQueueProblem(it) }
internal fun queueProblemMessage(prefs: android.content.SharedPreferences, actor: String, dismissedId: String): String {
    val problems = readOfflineOutbox(prefs, actor).filter { isBannerQueueProblem(it) }
    val first = problems.firstOrNull() ?: return ""
    if (first.optString("operationId") == dismissedId) return ""
    val message = first.optString("statusMessage").ifBlank { tr("عملية تحتاج مراجعة","Operation needs review") }
    return if (problems.size > 1) tr("${problems.size} عمليات تحتاج مراجعة — $message","${problems.size} operations need review — $message") else message
}
internal fun enqueueOfflineSync(context: Context, actor: String) {
    if (actor.isBlank()) return
    val request = OneTimeWorkRequestBuilder<OfflineOutboxSyncWorker>()
        .setInputData(workDataOf("actor" to actor))
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, java.util.concurrent.TimeUnit.SECONDS)
        .build()
    WorkManager.getInstance(context).enqueueUniqueWork("androidplus_offline_${actor.hashCode()}", ExistingWorkPolicy.REPLACE, request)
}

internal val outboxSyncMutex = Mutex()
internal enum class OutboxSyncResult { DONE, RETRY, LOGIN }

/** A deterministic server-unique order number derived from the durable maintenance outbox ID. */
internal fun maintenanceWorkOrderNumber(operationId:String):String =
    "MNT-" + operationId.filter { it.isLetterOrDigit() }.take(20).uppercase(Locale.ROOT)

/** Human-facing sequential label; the opaque idempotency key stays unchanged in storage. */
internal fun displayWorkOrderNumber(orderId:Long, fallback:String=""):String =
    if(orderId>0L) "MNT-${orderId.toString().padStart(6,'0')}" else fallback.trim()

/**
 * The maintenance log is committed first through the Worker's idempotent offline-operation
 * ledger. This second write uses the same stable key; the Worker's UNIQUE work_order_no constraint
 * prevents duplicates, and a lost POST response is reconciled by reading the existing order.
 * No parts are sent here: usedParts were already deducted atomically with maintenance_create.
 */
internal suspend fun syncMaintenanceWorkOrderForRecord(session:Session, operation:JSONObject) {
    val entry=operation.optJSONObject("payload")?.optJSONObject("entry")
        ?: throw java.io.IOException(tr("سجل الصيانة لا يحتوي بيانات إنشاء أمر العمل","Maintenance record lacks work-order data"))
    // Work-order completion already has an order ID/number and must not create a second order.
    if(entry.optLong("workOrderId",0L)>0L) return
    val operationId=operation.optString("operationId").trim()
    if(operationId.isBlank()) throw java.io.IOException(tr("معرّف سجل الصيانة غير متاح لإنشاء أمر العمل","Maintenance record ID unavailable for the work order"))
    val number=entry.optString("workOrderNo").trim().ifBlank { maintenanceWorkOrderNumber(operationId) }
    val lifecycle=entry.optString("workStatus",entry.optString("status","open"))
    val apiStatus=workOrderApiStatus(lifecycle)
    val assigned=entry.optString("employee").trim()
    suspend fun findExisting():JSONObject? {
        // The list API caps each response at 1,000; narrow retries by the known status/assignee too.
        val paths=linkedSetOf("/maintenance/work-orders")
        val encodedStatus=java.net.URLEncoder.encode(apiStatus,"UTF-8")
        val encodedAssignee=java.net.URLEncoder.encode(assigned,"UTF-8")
        paths.add("/maintenance/work-orders?status=$encodedStatus")
        if(assigned.isNotBlank()) {
            paths.add("/maintenance/work-orders?assigned_to=$encodedAssignee")
            paths.add("/maintenance/work-orders?status=$encodedStatus&assigned_to=$encodedAssignee")
        }
        for(path in paths) {
            val rows=Api.request(path,session=session).optJSONArray("workOrders")
                ?: throw java.io.IOException(tr("استجابة أوامر العمل لا تحتوي القائمة","Work-order response has no list"))
            val found=(0 until rows.length()).asSequence().mapNotNull { rows.optJSONObject(it) }
                .firstOrNull { it.optString("work_order_no").trim()==number }
            if(found!=null) return found
        }
        return null
    }
    if(findExisting()!=null) return

    val priorityRaw=entry.optString("priority").trim().lowercase(Locale.ROOT)
    val priority=when {
        priorityRaw in setOf("urgent","critical","highest","very high","عاجل","عاجلة","بالغ الأهمية","بالغ الاهمية") -> "urgent"
        priorityRaw in setOf("high","مرتفع","مرتفعة") -> "high"
        priorityRaw in setOf("low","منخفض","منخفضة") -> "low"
        else -> "medium"
    }
    val workType=entry.optString("workType",entry.optString("title")).trim()
    val description=entry.optString("workDetails",entry.optString("details",entry.optString("notes"))).trim()
        .ifBlank { workType.ifBlank { "سجل صيانة $number" } }
    val order=JSONObject()
        .put("work_order_no",number)
        .put("asset_code",entry.optString("assetCode").trim().ifBlank { entry.optString("pump").trim() })
        .put("site",entry.optString("siteLocationAtSave").trim())
        .put("problem_type",workType)
        .put("priority",priority)
        .put("status",apiStatus)
        .put("assigned_to",assigned)
        .put("created_by",session.username)
        .put("description",description)
        // 1.0.113: للإشعار فقط (لا تُخزَّن في أمر العمل): مسمى المسؤول وطاقم المساعدين.
        .put("notify_title",entry.optString("employeeTitle").trim())
        .put("notify_crew",teamToJson(maintenanceTeam(entry)))
    try {
        val response=Api.request("/maintenance/work-orders","POST",JSONObject().put("workOrder",order),session)
        val created=response.optJSONObject("workOrder")
        if(created?.optString("work_order_no")==number) return
        // A successful HTTP response without the stable key is not enough; reconcile by key.
        if(findExisting()!=null) return
        throw java.io.IOException(tr("استجابة إنشاء أمر العمل لم تؤكد رقمه","Work-order creation didn't confirm its number"))
    } catch (e:kotlinx.coroutines.CancellationException) { throw e }
    catch (e:Exception) {
        // The POST may have committed before a timeout/connection loss. Read before any retry.
        if(runCatching { findExisting() }.getOrNull()!=null) return
        throw e
    }
}

/**
 * Keep a generated work order aligned with edits to its source maintenance log. The stable
 * workOrderNo is the link; only PATCH an exact match, never create a replacement order here.
 * If the server cannot return the match, keep the outbox operation retryable rather than silently
 * marking the two records as synchronized.
 */
internal suspend fun syncMaintenanceWorkOrderForEdit(session:Session, operation:JSONObject) {
    val entry=operation.optJSONObject("payload")?.optJSONObject("entry") ?: return
    val number=entry.optString("workOrderNo",entry.optString("work_order_no")).trim()
    if(number.isBlank()) return // Older, unlinked maintenance records have no generated order.
    val statuses=listOf("open","in_progress","pending","closed")
    var found:JSONObject?=null
    for(status in listOf("")+statuses) {
        val path=if(status.isBlank()) "/maintenance/work-orders" else "/maintenance/work-orders?status=${java.net.URLEncoder.encode(status,"UTF-8")}"
        val rows=Api.request(path,session=session).optJSONArray("workOrders")
            ?: throw java.io.IOException(tr("استجابة أوامر العمل لا تحتوي القائمة","Work-order response has no list"))
        found=(0 until rows.length()).asSequence().mapNotNull { rows.optJSONObject(it) }
            .firstOrNull { it.optString("work_order_no").trim()==number }
        if(found!=null) break
    }
    val order=found ?: throw java.io.IOException(tr("تعذر العثور على أمر العمل المرتبط $number لتحديثه","Linked work order $number not found for update"))
    val type=entry.optString("workType",entry.optString("title")).trim()
    val description=entry.optString("workDetails",entry.optString("details",entry.optString("notes"))).trim()
        .ifBlank { type.ifBlank { "سجل صيانة $number" } }
    val priorityRaw=entry.optString("priority").trim().lowercase(Locale.ROOT)
    val priority=when {
        priorityRaw in setOf("urgent","critical","highest","very high","عاجل","عاجلة","بالغ الأهمية","بالغ الاهمية") -> "urgent"
        priorityRaw in setOf("high","مرتفع","مرتفعة") -> "high"
        priorityRaw in setOf("low","منخفض","منخفضة") -> "low"
        else -> "medium"
    }
    val status=workOrderApiStatus(entry.optString("workStatus",entry.optString("status","open")))
    val completedAt=if(status=="closed") {
        found.optString("completed_at").takeIf { it.isNotBlank() } ?: Instant.now().toString()
    } else JSONObject.NULL
    val patch=JSONObject()
        .put("asset_code",entry.optString("assetCode").trim().ifBlank { entry.optString("pump").trim() })
        .put("site",entry.optString("siteLocationAtSave").trim())
        .put("problem_type",type)
        .put("priority",priority)
        .put("status",status)
        .put("assigned_to",entry.optString("employee").trim())
        .put("description",description)
        .put("completed_at",completedAt)
        .put("actor",session.username)
        .put("notify_title",entry.optString("employeeTitle").trim())
        .put("notify_crew",teamToJson(maintenanceTeam(entry)))
    val response=Api.request("/maintenance/work-orders/${order.optLong("id")}","PATCH",JSONObject().put("workOrder",patch),session)
    val updated=response.optJSONObject("workOrder")
    if(updated?.optString("work_order_no")!=number || updated.optString("status")!=status)
        throw java.io.IOException(tr("لم يؤكد الخادم تحديث أمر العمل المرتبط $number","Server didn't confirm updating work order $number"))
}

/** Quantity uploads use the existing full-inventory GET/PUT contract.
 * Re-read before every write so an uncertain previous response is reconciled by absolute quantity,
 * not by blindly replaying a delta. The Worker contract has no atomic compare-and-set, so the
 * expected-quantity check narrows (but cannot eliminate) the race with a simultaneous writer.
 */
internal suspend fun syncQuantityOperationViaInventory(
    prefs: android.content.SharedPreferences,
    actor: String,
    session: Session,
    op: JSONObject
): OutboxSyncResult {
    val payload = op.optJSONObject("payload") ?: JSONObject()
    val itemId = payload.optLong("itemId", -1L)
    if (itemId <= 0L || !payload.has("expectedQuantity") || !payload.has("targetQuantity")) {
        op.put("status", "conflict").put("statusMessage", tr("عملية كمية قديمة بلا كمية أصلية وهدف؛ حدّث المخزون قبل إعادة إدخالها","Old quantity operation without base/target; refresh inventory before re-entering"))
        updateOfflineReceipt(prefs, actor, op)
        return OutboxSyncResult.DONE
    }
    val expected = payload.optInt("expectedQuantity", Int.MIN_VALUE)
    val target = payload.optInt("targetQuantity", Int.MIN_VALUE)
    if (expected == Int.MIN_VALUE || target == Int.MIN_VALUE) {
        op.put("status", "conflict").put("statusMessage", tr("بيانات كمية العملية غير مكتملة؛ حدّث المخزون قبل إعادة إدخالها","Incomplete quantity data; refresh inventory before re-entering"))
        updateOfflineReceipt(prefs, actor, op)
        return OutboxSyncResult.DONE
    }

    val snapshot = Api.request("/inventory", session = session)
    val data = snapshot.optJSONObject("data") ?: throw java.io.IOException(tr("استجابة المخزون لا تحتوي البيانات","Inventory response has no data"))
    val serverItems = data.optJSONArray("inventory") ?: throw java.io.IOException(tr("استجابة المخزون لا تحتوي قائمة الأصناف","Inventory response has no item list"))
    var matchIndex = -1
    var serverQty = Int.MIN_VALUE
    var serverUpdatedAt = ""
    for (index in 0 until serverItems.length()) {
        val candidate = serverItems.optJSONObject(index) ?: continue
        if (candidate.optLong("id", -1L) == itemId) {
            matchIndex = index
            serverQty = candidate.optInt("qty", candidate.optInt("quantity", Int.MIN_VALUE))
            serverUpdatedAt = candidate.optString("updated_at", candidate.optString("updatedAt"))
            break
        }
    }
    if (matchIndex < 0 || serverQty == Int.MIN_VALUE) {
        op.put("status", "conflict").put("statusMessage", tr("الصنف لم يعد موجودًا في مخزون الخادم؛ راجعه قبل إعادة إدخال الكمية","Item no longer exists on the server; review before re-entering the quantity"))
        updateOfflineReceipt(prefs, actor, op)
        return OutboxSyncResult.DONE
    }
    if (serverQty == target) {
        op.put("status", "synced").put("serverResult", JSONObject().put("status", "already_at_target").put("itemId", itemId).put("quantity", target)).put("statusMessage", "")
        updateOfflineReceipt(prefs, actor, op)
        return OutboxSyncResult.DONE
    }
    // Delayed/offline retries compare the saved event time with the Worker's item timestamp.
    // The immediate online attempt skips this guard; quantity checks still protect both paths.
    if (!op.optBoolean("directAttempt", false)) {
        val savedAt = runCatching { Instant.parse(op.optString("eventAt")) }.getOrNull()
        val workerAt = runCatching { Instant.parse(serverUpdatedAt) }.getOrNull()
        if (savedAt != null && workerAt != null && workerAt.isAfter(savedAt)) {
            op.put("status", "conflict").put("statusMessage", tr("تحديث الخادم للصنف أحدث من وقت التعديل المحفوظ؛ راجعه قبل إعادة المحاولة","Server has a newer update for this item; review before retrying"))
            updateOfflineReceipt(prefs, actor, op)
            return OutboxSyncResult.DONE
        }
    }
    if (serverQty != expected) {
        op.put("status", "conflict").put("statusMessage", tr("تغيرت كمية الصنف على الخادم من $expected إلى $serverQty؛ راجعها قبل إعادة المحاولة","Server quantity changed from $expected to $serverQty; review before retrying"))
        updateOfflineReceipt(prefs, actor, op)
        return OutboxSyncResult.DONE
    }

    // Preserve the server's full current snapshot; only the chosen item's absolute quantity changes.
    val updatedData = JSONObject(data.toString())
    val updatedItems = JSONArray()
    for (index in 0 until serverItems.length()) {
        val item = serverItems.optJSONObject(index) ?: continue
        val copy = JSONObject(item.toString())
        if (index == matchIndex) copy.put("qty", target)
        updatedItems.put(copy)
    }
    updatedData.put("inventory", updatedItems).put("userName", actor)
    val result = Api.request("/inventory", "PUT", JSONObject().put("data", updatedData), session)
    val returnedItems = result.optJSONArray("items") ?: throw java.io.IOException(tr("استجابة حفظ المخزون لا تؤكد الكمية","Inventory save didn't confirm the quantity"))
    val returnedQuantity = (0 until returnedItems.length()).asSequence()
        .mapNotNull { returnedItems.optJSONObject(it) }
        .firstOrNull { it.optLong("id", -1L) == itemId }
        ?.optInt("qty", Int.MIN_VALUE) ?: Int.MIN_VALUE
    if (returnedQuantity != target) throw java.io.IOException(tr("الخادم لم يؤكد الكمية المطلوبة؛ ستُراجع حالته قبل أي إعادة محاولة","Server didn't confirm the quantity; it will be checked before any retry"))
    op.put("status", "synced").put("serverResult", JSONObject().put("status", "updated").put("itemId", itemId).put("quantity", target).put("workerResult", result)).put("statusMessage", "")
    updateOfflineReceipt(prefs, actor, op)
    return OutboxSyncResult.DONE
}

/** One shared uploader used by BOTH the foreground UI and WorkManager. */
internal suspend fun syncOfflineOutboxNow(prefs: android.content.SharedPreferences, actor: String, session: Session, context: Context? = null): OutboxSyncResult = outboxSyncMutex.withLock {
    val rows = readOfflineOutbox(prefs, actor)
    for (op in rows) {
        if (op.optString("actor") != actor) continue
        val status = op.optString("status", "pending")
        if (status == "synced") continue
        // A conflicted operation waits for the user's Retry/Discard choice; it must not block unrelated operations behind it.
        if (status == "conflict") continue
        if (op.optString("type") == "movement") {
            try {
                when (syncQuantityOperationViaInventory(prefs, actor, session, op)) {
                    OutboxSyncResult.RETRY -> return@withLock OutboxSyncResult.RETRY
                    OutboxSyncResult.LOGIN -> return@withLock OutboxSyncResult.LOGIN
                    OutboxSyncResult.DONE -> continue
                }
            } catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) {
                if (e is ApiHttpException && e.statusCode == 401) {
                    op.put("status", "needs_login").put("statusMessage", tr("سجّل الدخول بالحساب نفسه لمتابعة المزامنة","Sign in with the same account to continue syncing"))
                    updateOfflineReceipt(prefs, actor, op)
                    return@withLock OutboxSyncResult.LOGIN
                }
                if (e is ApiHttpException && (e.statusCode == 408 || e.statusCode == 425 || e.statusCode == 429)) return@withLock OutboxSyncResult.RETRY
                if (e is ApiHttpException && e.statusCode in 400..499) {
                    op.put("status", "conflict").put("statusMessage", e.message ?: tr("تعارض يحتاج مراجعة","Conflict needs review"))
                    updateOfflineReceipt(prefs, actor, op)
                    continue
                }
                // Keep the absolute target pending; next attempt re-reads the server before writing.
                return@withLock OutboxSyncResult.RETRY
            }
        }
        // صور التسليم الملتقطة بدون إنترنت تُرفع أولًا، ثم تُرسل العملية بروابطها الحقيقية.
        if (op.optString("type").startsWith("handover_") && context != null && op.optJSONObject("payload")?.toString()?.contains("\"$HANDOVER_LOCAL_PREFIX") == true) {
            try {
                val replacements = mutableMapOf<String, String?>()
                val payload = resolveLocalHandoverPhotos(context, session, JSONObject(op.optJSONObject("payload").toString()), replacements) as JSONObject
                val local = op.optJSONObject("localHandover")?.let { substituteHandoverPhotos(JSONObject(it.toString()), replacements) as JSONObject }
                op.put("payload", payload)
                if (local != null) op.put("localHandover", local)
                mutateOfflineOutbox(prefs, actor) { rows -> rows.firstOrNull { it.optString("operationId") == op.optString("operationId") }?.let { row -> row.put("payload", payload); if (local != null) row.put("localHandover", local) } }
                replacements.keys.forEach { ref -> runCatching { handoverLocalFile(context, ref).delete() } }
            } catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (_: Exception) { return@withLock OutboxSyncResult.RETRY }
        }
        val request = JSONObject().put("operationId", op.optString("operationId"))
            .put("type", op.optString("type"))
            .put("eventAt", op.optString("eventAt"))
            .put("payload", op.optJSONObject("payload") ?: JSONObject())
        try {
            val result = Api.request("/offline/operations", "POST", request, session)
            if (op.optString("type") == "maintenance_create") syncMaintenanceWorkOrderForRecord(session, op)
            if (op.optString("type") == "maintenance_edit") syncMaintenanceWorkOrderForEdit(session, op)
            op.put("status", "synced").put("serverResult", result).put("statusMessage", "")
            updateOfflineReceipt(prefs, actor, op)
        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: Exception) {
            if (e is ApiHttpException && e.statusCode == 401) {
                op.put("status", "needs_login").put("statusMessage", tr("سجّل الدخول بالحساب نفسه لمتابعة المزامنة","Sign in with the same account to continue syncing"))
                updateOfflineReceipt(prefs, actor, op)
                return@withLock OutboxSyncResult.LOGIN
            }
            // 408 / 425 / 429 are temporary (timeout, too early, rate limit): keep the operation pending and back off.
            if (e is ApiHttpException && (e.statusCode == 408 || e.statusCode == 425 || e.statusCode == 429)) return@withLock OutboxSyncResult.RETRY
            if (e is ApiHttpException && e.statusCode in 400..499) {
                op.put("status", "conflict").put("statusMessage", e.message ?: tr("تعارض يحتاج مراجعة","Conflict needs review"))
                updateOfflineReceipt(prefs, actor, op)
                continue
            }
            // Network / 5xx: keep the same operation ID; retry after recovery is idempotent.
            return@withLock OutboxSyncResult.RETRY
        }
    }
    // تنظيف صور التسليم المحلية القديمة التي لم تعد مرتبطة بأي عملية في الانتظار.
    context?.let { c -> runCatching {
        val referenced = readOfflineOutbox(prefs, actor).joinToString("\n") { it.toString() }
        handoverPhotoDir(c).listFiles()?.forEach { f -> if (System.currentTimeMillis() - f.lastModified() > 3L * 24 * 60 * 60 * 1000 && !referenced.contains(f.name)) f.delete() }
    } }
    OutboxSyncResult.DONE
}

/** Pending absolute quantity edits overlay the server snapshot only while it still matches their expected value.
 * If a response was lost after the server applied the target, avoid adding the old delta a second time.
 */
internal data class PendingMovement(val delta: Int, val expected: Int? = null, val target: Int? = null)
internal fun pendingMovementDeltas(prefs: android.content.SharedPreferences, actor: String): Map<Long, PendingMovement> {
    if (actor.isBlank()) return emptyMap()
    val result = HashMap<Long, PendingMovement>()
    for (op in readOfflineOutbox(prefs, actor)) {
        if (op.optString("type") != "movement") continue
        val st = op.optString("status", "pending")
        if (st == "synced" || st == "conflict") continue
        val payload = op.optJSONObject("payload") ?: continue
        val id = payload.optLong("itemId", -1L)
        if (id <= 0) continue
        if (payload.has("expectedQuantity") && payload.has("targetQuantity")) {
            result[id] = PendingMovement(
                payload.optInt("targetQuantity") - payload.optInt("expectedQuantity"),
                payload.optInt("expectedQuantity"),
                payload.optInt("targetQuantity")
            )
        } else {
            val prior = result[id]?.delta ?: 0
            result[id] = PendingMovement(prior + payload.optInt("delta", 0))
        }
    }
    return result
}
internal fun withPendingDeltas(items: List<Item>, deltas: Map<Long, PendingMovement>): List<Item> =
    if (deltas.isEmpty()) items else items.map { item ->
        val pending = deltas[item.id] ?: return@map item
        if (pending.target != null && pending.expected != null) {
            when (item.qty) {
                pending.target -> item // server already applied the uncertain write
                pending.expected -> item.copy(qty = pending.target.coerceIn(0, 99_999))
                else -> item // remote value changed independently; show canonical server state until conflict is resolved
            }
        } else item.copy(qty = (item.qty + pending.delta).coerceIn(0, 99_999))
    }

internal suspend fun applyMaintenancePartMovements(session: Session, before: JSONArray, after: JSONArray): List<Item> {
    val response = Api.request("/inventory/items", session = session)
    val rows = response.optJSONArray("items") ?: JSONArray()
    val inventory = (0 until rows.length()).mapNotNull { rows.optJSONObject(it)?.toItem() }
    fun resolve(part: JSONObject): Item? {
        val id = part.optLong("itemId", part.optLong("inventoryItemId", 0L))
        val name = part.optString("name_ar", part.optString("name", part.optString("item_name"))).trim()
        return inventory.firstOrNull { id > 0 && it.id == id }
            ?: inventory.firstOrNull { name.isNotBlank() && it.ar.trim().equals(name, ignoreCase = true) }
    }
    fun totals(parts: JSONArray): LinkedHashMap<Long, Pair<Item, Int>> {
        val result = linkedMapOf<Long, Pair<Item, Int>>()
        for (index in 0 until parts.length()) {
            val part = parts.optJSONObject(index) ?: continue
            val quantity = part.optInt("qty", part.optInt("quantity", 0)).coerceAtLeast(0)
            if (quantity == 0) continue
            val item = resolve(part) ?: throw IllegalStateException(tr("تعذر مطابقة قطعة مستخدمة مع المخزون: ${part.optString("name_ar", part.optString("name"))}","Couldn't match a used part to inventory: ${part.optString("name_ar", part.optString("name"))}"))
            val previous = result[item.id]
            result[item.id] = item to (quantity + (previous?.second ?: 0))
        }
        return result
    }
    val oldItems = totals(before)
    val newItems = totals(after)
    val keys = (oldItems.keys + newItems.keys).toSet()
    val changes = keys.mapNotNull { id ->
        val old = oldItems[id]
        val new = newItems[id]
        val item = new?.first ?: old!!.first
        val delta = (old?.second ?: 0) - (new?.second ?: 0)
        if (delta == 0) null else Triple(item, delta, if (old == null) "maintenance_use" else "maintenance_adjustment")
    }
    for ((item, delta, _) in changes) {
        if (item.qty + delta < 0) throw IllegalStateException(tr("الكمية المتاحة من ${item.ar} لا تكفي للقطع المسجلة","Not enough ${item.ar} in stock for the recorded parts"))
    }
    changes.forEach { (item, delta, operation) ->
        Api.request("/inventory/movement", "POST", JSONObject()
            .put("itemId", item.id)
            .put("itemName", item.ar)
            .put("delta", delta)
            .put("operation", operation)
            .put("userName", session.username), session)
    }
    val refreshed = Api.request("/inventory/items", session = session).optJSONArray("items") ?: JSONArray()
    return (0 until refreshed.length()).mapNotNull { refreshed.optJSONObject(it)?.toItem() }
}

// ───── 1.0.107: مزامنة التغييرات فقط ─────
// الهاتف يحفظ «cursor» لكل قسم؛ التحديث يطلب ما تغيّر بعده فقط ثم يدمجه في النسخة المحفوظة،
// فينتج النص نفسه الذي كان سيأتي من التنزيل الكامل. تنزيل كامل تلقائي كل 24 ساعة للتصحيح الذاتي.
internal const val DELTA_FULL_REFRESH_MS = 24L * 60 * 60 * 1000
internal fun deltaCursorKey(account: String, what: String) = "${account}_${what}_cursor"
internal fun deltaFullAtKey(account: String, what: String) = "${account}_${what}_full_at"
internal fun clearDeltaCursors(prefs: android.content.SharedPreferences, account: String) {
    prefs.edit().apply { listOf("maintenance", "inventory").forEach { remove(deltaCursorKey(account, it)); remove(deltaFullAtKey(account, it)) } }.apply()
}
internal fun rememberFullSync(prefs: android.content.SharedPreferences, account: String, what: String, response: JSONObject) {
    val c = response.optString("cursor")
    if (c.isNotBlank()) prefs.edit().putString(deltaCursorKey(account, what), c).putLong(deltaFullAtKey(account, what), System.currentTimeMillis()).apply()
    else prefs.edit().remove(deltaCursorKey(account, what)).apply() // خادم قديم: يبقى التنزيل الكامل
}
internal fun deltaReady(prefs: android.content.SharedPreferences, account: String, what: String): String {
    val cursor = prefs.getString(deltaCursorKey(account, what), null).orEmpty()
    val fresh = System.currentTimeMillis() - prefs.getLong(deltaFullAtKey(account, what), 0L) < DELTA_FULL_REFRESH_MS
    return if (fresh) cursor else ""
}

/** يدمج سجلات الصيانة المتغيرة والمحذوفة في النسخة المحفوظة؛ null = لا يمكن الدمج بأمان (يُنزَّل كاملًا). */
internal fun mergeMaintenanceDelta(cached: JSONObject, delta: JSONObject): JSONObject? {
    val oldLog = (cached.optJSONObject("data") ?: cached).optJSONArray("maintenanceLog") ?: return null
    val deltaData = delta.optJSONObject("data") ?: return null
    val changed = deltaData.optJSONArray("maintenanceLog") ?: JSONArray()
    val deleted = delta.optJSONArray("deletedKeys")?.let { a -> (0 until a.length()).map { a.optString(it) }.toSet() } ?: emptySet()
    val byKey = LinkedHashMap<String, JSONObject>()
    for (i in 0 until oldLog.length()) { val r = oldLog.optJSONObject(i) ?: continue; val k = r.optString("_entryKey"); if (k.isBlank()) return null; byKey[k] = r }
    for (i in 0 until changed.length()) { val r = changed.optJSONObject(i) ?: continue; val k = r.optString("_entryKey"); if (k.isBlank()) return null; byKey[k] = r }
    deleted.forEach { byKey.remove(it) }
    val rows = byKey.values.sortedByDescending { it.optLong("timestamp", 0L) }
    val data = JSONObject(deltaData.toString()).put("maintenanceLog", JSONArray().apply { rows.forEach { put(it) } })
    return JSONObject().put("status", "success").put("data", data).put("updated_at", delta.opt("updated_at") ?: JSONObject.NULL)
}

/** يدمج الأصناف المتغيرة ويحذف المؤرشفة؛ الترتيب بالاسم كما يرسله الخادم. */
internal fun mergeItemsDelta(cached: JSONArray, delta: JSONObject): JSONArray {
    val removed = delta.optJSONArray("removedIds")?.let { a -> (0 until a.length()).map { a.optLong(it) }.toSet() } ?: emptySet()
    val byId = LinkedHashMap<Long, JSONObject>()
    for (i in 0 until cached.length()) cached.optJSONObject(i)?.let { byId[it.optLong("id")] = it }
    val changed = delta.optJSONArray("items") ?: JSONArray()
    for (i in 0 until changed.length()) changed.optJSONObject(i)?.let { byId[it.optLong("id")] = it }
    removed.forEach { byId.remove(it) }
    return JSONArray().apply { byId.values.sortedBy { it.optString("name_ar") }.forEach { put(it) } }
}

/** /maintenance كاملًا أول مرة (ومرة كل 24 ساعة)، وبعدها التغييرات فقط. الناتج بنفس شكل الرد الكامل. */
internal suspend fun fetchMaintenanceSmart(prefs: android.content.SharedPreferences, account: String, session: Session): JSONObject {
    val cursor = deltaReady(prefs, account, "maintenance")
    val cacheKey = "${account}_maintenance_data"
    val cached = if (cursor.isNotBlank()) cachedJson(prefs, cacheKey) else null
    if (cached != null) {
        val r = Api.request("/maintenance?since=" + java.net.URLEncoder.encode(cursor, "UTF-8"), session = session)
        if (!r.optBoolean("delta")) { rememberFullSync(prefs, account, "maintenance", r); return r }
        val merged = mergeMaintenanceDelta(cached, r)
        if (merged != null) {
            saveCachedJson(prefs, cacheKey, merged)
            prefs.edit().putString(deltaCursorKey(account, "maintenance"), r.optString("cursor", cursor)).apply()
            return merged
        }
    }
    val full = Api.request("/maintenance", session = session)
    rememberFullSync(prefs, account, "maintenance", full)
    return full
}

/** /inventory/items كاملًا أول مرة (ومرة كل 24 ساعة)، وبعدها التغييرات فقط. */
internal suspend fun fetchInventoryItemsSmart(prefs: android.content.SharedPreferences, account: String, session: Session): JSONObject {
    val cursor = deltaReady(prefs, account, "inventory")
    val cacheKey = "${account}_inventory_items"
    val cached = if (cursor.isNotBlank()) cachedJson(prefs, cacheKey)?.optJSONArray("items") else null
    if (cached != null) {
        val r = Api.request("/inventory/items?since=" + java.net.URLEncoder.encode(cursor, "UTF-8"), session = session)
        if (!r.optBoolean("delta")) { rememberFullSync(prefs, account, "inventory", r); return r }
        val merged = mergeItemsDelta(cached, r)
        saveCachedJson(prefs, cacheKey, JSONObject().put("items", merged))
        prefs.edit().putString(deltaCursorKey(account, "inventory"), r.optString("cursor", cursor)).apply()
        return JSONObject().put("status", "success").put("items", merged)
    }
    val full = Api.request("/inventory/items", session = session)
    rememberFullSync(prefs, account, "inventory", full)
    return full
}
