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

// نماذج البيانات (Item, WorkOrder, MaintenanceEntry…) وتحويل ردود الخادم.
// (نُقل من MainActivity.kt في 1.0.106 دون تغيير في السلوك)

internal data class Item(val id: Long, val ar: String, val en: String, val barcode: String, val qty: Int, val min: Int, val image: String, val updatedAt: String = "")
internal data class HelperPartName(val ar: String, val en: String)
internal data class WorkOrder(val id: Long, val number: String, val description: String, val status: String, val priority: String, val asset: String, val date: String, val assigned: String, val raw: JSONObject = JSONObject())
internal data class MaintenanceEntry(val title: String, val person: String, val date: String, val status: String, val details: String, val raw: JSONObject = JSONObject())
internal data class SafeListRefreshPrompt(
    val section: String,
    val maintenanceEntry: MaintenanceEntry? = null,
    val inventoryItem: Item? = null,
    val status: String = "prompt",
    val detail: String = ""
)
internal data class AnnouncementCardData(val raw: JSONObject, val linkedRecord: MaintenanceEntry?, val linkedOrder: WorkOrder? = null)

internal fun JSONObject.toItem()=Item(optLong("id"),optString("name_ar",optString("name")),optString("name_en"),optString("barcode"),optInt("qty",optInt("quantity")),optInt("minimum_quantity",optInt("min_qty")),optString("imageUrl",optString("image_url")),optString("updated_at",optString("updatedAt")))

/** JSON -> model parsing. Pure functions, safe to run on Dispatchers.Default. */
internal fun parseItemsArray(rows: JSONArray?): List<Item> =
    if (rows == null) emptyList() else (0 until rows.length()).mapNotNull { rows.optJSONObject(it)?.toItem() }

internal fun maintenanceEntryFromRaw(x: JSONObject): MaintenanceEntry = MaintenanceEntry(
    x.optString("workType", x.optString("title", "عمل صيانة")),
    x.optString("employee", x.optString("person", "")),
    x.optString("timestamp", x.optString("date", "")),
    x.optString("workStatus", x.optString("status", "Pending")),
    x.optString("workDetails", x.optString("notes", x.optString("description", ""))),
    JSONObject(x.toString())
)

internal fun mergePendingMaintenanceRows(serverRows: List<MaintenanceEntry>, outbox: List<JSONObject>): List<MaintenanceEntry> {
    val pending=outbox.filter { it.optString("status")!="synced" }
    val edits=linkedMapOf<String,JSONObject>()
    pending.filter { it.optString("type")=="maintenance_edit" }.forEach { op ->
        val payload=op.optJSONObject("payload")?:return@forEach
        val key=payload.optString("entryKey")
        payload.optJSONObject("entry")?.let { row -> if(key.isNotBlank()) edits[key]=JSONObject(row.toString()).put("_localPending",true).put("_offlineOperationId",op.optString("operationId")) }
    }
    val result=serverRows.map { row -> edits.remove(maintenanceRecordKey(row.raw))?.let(::maintenanceEntryFromRaw) ?: row }.toMutableList()
    edits.values.forEach { result.add(0,maintenanceEntryFromRaw(it)) }
    pending.filter { it.optString("type")=="maintenance_create" }.forEach { op ->
        val row=op.optJSONObject("payload")?.optJSONObject("entry") ?: return@forEach
        val local=JSONObject(row.toString()).put("_localPending",true).put("_offlineOperationId",op.optString("operationId"))
        val key="offline-${op.optString("operationId")}" 
        result.removeAll { maintenanceRecordKey(it.raw)==key }
        result.add(0,maintenanceEntryFromRaw(local))
    }
    return result
}

internal fun parseMaintenanceRows(rows: JSONArray?): List<MaintenanceEntry> =
    if (rows == null) emptyList() else (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }.map { x ->
        MaintenanceEntry(
            x.optString("workType", x.optString("title", "عمل صيانة")),
            x.optString("employee", x.optString("person", "")),
            x.optString("timestamp", x.optString("date", "")),
            x.optString("workStatus", x.optString("status", "Pending")),
            x.optString("workDetails", x.optString("notes", x.optString("description", ""))),
            x
        )
    }

internal fun parseWorkOrderRows(rows: JSONArray?): List<WorkOrder> =
    if (rows == null) emptyList() else (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }.map { x ->
        WorkOrder(x.optLong("id"), x.optString("work_order_no"), x.optString("description"), x.optString("status", "open"), x.optString("priority", "medium"), x.optString("asset_code").ifBlank{x.optString("asset_id")}, x.optString("created_at"), x.optString("assigned_to"), x)
    }

internal fun parseMaintenancePayload(json: JSONObject, reverse: Boolean): Pair<List<MaintenanceEntry>, JSONObject> {
    val d = json.optJSONObject("data") ?: json
    val rows = parseMaintenanceRows(d.optJSONArray("maintenanceLog"))
    return Pair(if (reverse) rows.reversed() else rows, JSONObject(d.toString()))
}

// ───── 1.0.112: طاقم المساعدين في سجل الصيانة ─────
// المسؤول (employee) يبقى كما هو؛ "team" = المساعدون: اسم + وظيفة (رستبوت/فلور/مدستر).
// يُخزَّن داخل JSON السجل نفسه، فلا يحتاج تعديلًا في Worker ويعمل بدون إنترنت.
internal data class TeamMember(val name: String, val role: String = "roustabout", val external: Boolean = true)

internal val CrewRoles = listOf(
    Triple("roustabout", "رستبوت", "Roustabout"),
    Triple("floorman", "فلور", "Floorman"),
    Triple("mudman", "مدستر", "Mud man")
)

// 1.0.114: وظائف الطاقم قابلة للتعديل من إعدادات الصيانة (crewRoles)؛ CrewRoles هي الافتراضية.
@Volatile internal var appCrewRoles: List<Triple<String, String, String>> = CrewRoles

internal fun configCrewRoles(config: JSONObject): List<Triple<String, String, String>> =
    optionRowsBi(config.optJSONArray("crewRoles")).map { Triple(it.key, it.ar, it.en) }.ifEmpty { CrewRoles }

internal fun crewRoleLabel(role: String, english: Boolean): String =
    (appCrewRoles.firstOrNull { it.first == role } ?: CrewRoles.firstOrNull { it.first == role })
        ?.let { if (english) it.third.ifBlank { it.second } else it.second } ?: role

internal fun maintenanceTeam(raw: JSONObject?): List<TeamMember> {
    val a = raw?.optJSONArray("team") ?: return emptyList()
    return (0 until a.length()).mapNotNull { i ->
        val o = a.optJSONObject(i)
        val name = (o?.optString("name") ?: a.optString(i)).trim()
        if (name.isBlank()) null
        else TeamMember(name.take(60), o?.optString("role")?.trim()?.takeIf { it.isNotBlank() } ?: "roustabout", o?.optBoolean("external", true) ?: true)
    }
}

internal fun teamToJson(team: List<TeamMember>): JSONArray =
    JSONArray().also { arr -> team.forEach { arr.put(JSONObject().put("name", it.name).put("role", it.role).put("roleLabel", crewRoleLabel(it.role, false)).put("external", it.external)) } }

/** عدد المنفذين = المسؤول + المساعدون. */
internal fun maintenanceWorkerCount(raw: JSONObject?): Int = 1 + maintenanceTeam(raw).size

/** "أحمد (رستبوت)، سالم (فلور)" — يبقى للتصدير (CSV) والإشعارات؛ الواجهة تستخدم القائمة المرقّمة. */
internal fun maintenanceTeamNames(raw: JSONObject?, english: Boolean): String =
    maintenanceTeam(raw).joinToString(if (english) ", " else "، ") { "${it.name} (${crewRoleLabel(it.role, english)})" }

/** 1.0.116: طاقم المساعدين مرتبًا بالاسم ثم المسمى الوظيفي لعرض قائمة مرقّمة في الواجهة. */
internal fun maintenanceCrewSorted(raw: JSONObject?, english: Boolean): List<TeamMember> =
    maintenanceTeam(raw).sortedWith(compareBy({ it.name }, { crewRoleLabel(it.role, english) }))

/** 1.0.117: المسؤول عن العمل مرتبًا ومرقّمًا مثل الطاقم — تُقسم السلسلة على الفواصل فقط (وليس "·" لأنه فاصل الاسم عن المسمى).
 * المسمى يظهر مع الشخص الوحيد؛ السلسلة الواحدة تبقى سطرًا مرقّمًا واحدًا بنفس أسلوب الطاقم. */
internal fun maintenanceResponsibleSorted(responsible: String, ownerTitle: String): List<Pair<String, String>> {
    val parts = responsible.split("،", ",", "\n").map { it.trim() }.filter { it.isNotBlank() }
    val sorted = parts.sortedWith(compareBy({ it.lowercase() }, { it }))
    return sorted.map { name -> name to if (sorted.size == 1) ownerTitle else "" }
}

// ───── 1.0.113: المسمى الوظيفي جزء من حساب المستخدم ─────
// المشرف يكتبه أو يختاره عند إضافة الحساب أو تعديله (users.job_title في الخادم)، ويظهر في المخزون والصيانة وتسليم الشفت.
// كل سجل صيانة يحفظ نسخة من مسمى صاحبه وقت التسجيل (employeeTitle) حتى يبقى التاريخ صحيحًا لو تغيّر المسمى لاحقًا.
internal val DefaultJobTitles = listOf(
    "rig_manager" to "رج منجر",
    "toolpusher" to "تول بوشر",
    "night_toolpusher" to "نايت تول بوشر",
    "driller" to "دريلر",
    "derrickman" to "دريك مان"
)
internal val DefaultJobTitleEnglish = mapOf(
    "rig_manager" to "Rig Manager", "toolpusher" to "Toolpusher", "night_toolpusher" to "Night Toolpusher",
    "driller" to "Driller", "derrickman" to "Derrickman"
)

/** المسميات الافتراضية تظهر بالإنجليزية في الوضع الإنجليزي؛ المسمى المكتوب يدويًا يبقى كما هو. */
internal fun jobTitleDisplay(label: String, english: Boolean): String {
    val t = label.trim()
    if (!english || t.isBlank()) return t
    val key = DefaultJobTitles.firstOrNull { it.second == t }?.first ?: return t
    return DefaultJobTitleEnglish[key] ?: t
}

/** نسخة عامة من المسميات لشاشات لا تُمرَّر لها (تسليم الشفت). */
@Volatile internal var appUserTitles: Map<String, String> = emptyMap()

/** المسميات المحفوظة في الجهاز (handover_users.titles). */
internal fun cachedUserTitles(cache: JSONObject?): Map<String, String> {
    val o = cache?.optJSONObject("titles") ?: return emptyMap()
    val out = LinkedHashMap<String, String>()
    val keys = o.keys()
    while (keys.hasNext()) { val k = keys.next(); val v = o.optString(k).trim(); if (k.isNotBlank() && v.isNotBlank()) out[k] = v }
    return out
}

/** خريطة (اسم المستخدم بحروف صغيرة ← المسمى) من صفوف /users. */
internal fun jobTitlesFromUsers(rows: JSONArray?): Map<String, String> =
    (0 until (rows?.length() ?: 0)).mapNotNull { i ->
        rows?.optJSONObject(i)?.let { o ->
            val n = o.optString("userName").trim(); val t = o.optString("job_title").trim()
            if (n.isBlank() || t.isBlank()) null else n.lowercase(java.util.Locale.ROOT) to t
        }
    }.toMap()

internal fun titleOfUser(titles: Map<String, String>, user: String): String =
    titles[user.trim().lowercase(java.util.Locale.ROOT)].orEmpty()

/** مسمى صاحب السجل: المحفوظ في السجل أولًا، ثم مسماه الحالي في حسابه. */
internal fun recordJobTitle(raw: JSONObject, owner: String, titles: Map<String, String>, english: Boolean): String =
    jobTitleDisplay(raw.optString("employeeTitle").ifBlank { titleOfUser(titles, owner) }, english)

/** "أحمد · دريك مان" */
internal fun nameWithTitle(name: String, title: String): String = if (title.isBlank()) name else "$name · $title"
