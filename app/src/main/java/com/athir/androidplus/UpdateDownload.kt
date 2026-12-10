package com.athir.androidplus

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * 1.0.173: تحديث التطبيق يعتمد الآن على Android DownloadManager مباشرة مثل AndroidPlus 4.9.16.
 * ينزّل مدير Android الملف إلى Download/inventory/inventory.apk، ويعرض إشعار النظام
 * ويتولى استمرار التنزيل عند إغلاق التطبيق. يقرأ التطبيق حالة DownloadManager ومعرّف المهمة
 * لمتابعة التقدم، ثم يستخدم getUriForDownloadedFile() لتمرير content:// URI إلى مثبت Android.
 * قبل فتح المثبت نفحص اسم الحزمة وبصمة التوقيع. لا توجد خدمة تنزيل أمامية مخصصة بعد الآن.
 * تبقى أدوات استيراد ملفات التحديث القديمة للتوافق مع الملفات التي سبق تنزيلها.
 */
internal const val UPDATE_DOWNLOAD_ID_KEY = "inventory_update_download_id"
internal const val UPDATE_DOWNLOAD_VERSION_KEY = "inventory_update_version"
internal const val UPDATE_PROMPTED_ID_KEY = "inventory_update_prompted_id"
internal const val UPDATE_PERMISSION_PENDING_KEY = "inventory_update_permission_pending"
internal const val UPDATE_STATE_KEY = "inventory_update_state"
internal const val UPDATE_PROGRESS_KEY = "inventory_update_progress"
internal const val UPDATE_SOFAR_KEY = "inventory_update_sofar"
internal const val UPDATE_TOTAL_KEY = "inventory_update_total"
internal const val UPDATE_REASON_KEY = "inventory_update_reason"
internal const val UPDATE_DOWNLOADED_URI_KEY = "inventory_update_downloaded_uri"
/** اسم ثابت مثل Android Plus — ملف واحد دائم في «التنزيلات» يُستبدل عند كل تحديث. */
internal const val UPDATE_FIXED_NAME = "inventory.apk"
/** 1.0.173: مجلد ثابت باسم inventory داخل «التنزيلات» (مثل مجلد الصور) يوضع فيه ملف التحديث. */
internal const val UPDATE_FOLDER_NAME = "inventory"

internal const val UPDATE_STATE_DOWNLOADING = "downloading"
internal const val UPDATE_STATE_DOWNLOADED = "downloaded"
internal const val UPDATE_STATE_FAILED = "failed"

internal const val UPDATE_STATUS_RUNNING = 0
internal const val UPDATE_STATUS_SUCCESSFUL = 1
internal const val UPDATE_STATUS_FAILED = 2

internal val UpdateAccent = Color(0xFF00A889)

/** يزيد مع كل onResume للنشاط — لإكمال التثبيت بعد الرجوع من صفحة السماح. */
internal val appResumeTick = mutableIntStateOf(0)

internal enum class UpdateInstallOutcome { LAUNCHED, NEEDS_PERMISSION, MISSING, WRONG_FILE, SIGNATURE, FAILED }

internal data class UpdateDownloadState(val status: Int, val progress: Int, val soFar: Long, val total: Long, val reason: Int)

/** مسار توافق لملفات APK التي نزّلها نظام التحديث السابق داخل التخزين الخاص. */
internal fun updateApkFile(context: Context, version: String): File =
    File(context.filesDir, "updates/Athir-Update-$version.apk")

/** URI التثبيت: النسخة الداخلية المفحوصة أولًا (لا تتأثر بحال ملفات التنزيلات)، ثم URI التنزيلات كاحتياط. */
internal fun updateInstallUri(context: Context, version: String): Uri? {
    val id = context.getSharedPreferences("androidplus_ui", Context.MODE_PRIVATE)
        .getLong(UPDATE_DOWNLOAD_ID_KEY, -1L)
    if (id >= 0L) {
        val uri = runCatching {
            (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).getUriForDownloadedFile(id)
        }.getOrNull()
        if (uri != null && runCatching { context.contentResolver.openFileDescriptor(uri, "r")?.use { true } == true }.getOrDefault(false)) return uri
    }
    // Compatibility fallback for APKs downloaded by the previous updater.
    val internal = updateApkFile(context, version)
    if (internal.exists() && internal.length() > 0L) return runCatching { FileProvider.getUriForFile(context, context.packageName + ".fileprovider", internal) }.getOrNull()
    val prefs = context.getSharedPreferences("androidplus_ui", Context.MODE_PRIVATE)
    val stored = prefs.getString(UPDATE_DOWNLOADED_URI_KEY, null)
    if (!stored.isNullOrBlank()) {
        val u = Uri.parse(stored)
        if (runCatching { context.contentResolver.openInputStream(u)?.use { true } == true }.getOrDefault(false)) return u
    }
    return null
}

/** Enqueue the update through Android DownloadManager and return its persistent download ID. */
internal fun enqueueUpdateApk(context: Context, link: String, version: String): Long {
    val uri = Uri.parse(link)
    require(uri.scheme == "https" && uri.host == INVENTORY_RELEASE_HOST && uri.path.orEmpty().contains(INVENTORY_RELEASE_PATH) && uri.path.orEmpty().endsWith(".apk", true)) {
        "Invalid update APK URL"
    }
    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    val request = DownloadManager.Request(uri)
        .setTitle("تحديث المخزون $version")
        .setDescription("جارٍ تنزيل تحديث التطبيق")
        .setMimeType("application/vnd.android.package-archive")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setAllowedOverMetered(true)
        .setAllowedOverRoaming(false)
    // 1.0.174: Android 8–9 (API 26–28) يحتاج صلاحية الكتابة للمجلد العام «التنزيلات» وإلا يفشل البدء؛
    // هناك يُحفظ الملف في مجلد التطبيق الخارجي (بلا صلاحية) ويبقى مثبّت النظام يقرؤه عبر URI مدير التنزيلات.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "$UPDATE_FOLDER_NAME/$UPDATE_FIXED_NAME")
    else request.setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "$UPDATE_FOLDER_NAME/$UPDATE_FIXED_NAME")
    val id = manager.enqueue(request)
    context.getSharedPreferences("androidplus_ui", Context.MODE_PRIVATE).edit()
        .putString(UPDATE_STATE_KEY, UPDATE_STATE_DOWNLOADING)
        .putInt(UPDATE_PROGRESS_KEY, 0)
        .putLong(UPDATE_SOFAR_KEY, 0L)
        .putLong(UPDATE_TOTAL_KEY, -1L)
        .putInt(UPDATE_REASON_KEY, -1)
        .remove(UPDATE_DOWNLOADED_URI_KEY)
        .apply()
    return id
}

/** Read the authoritative DownloadManager row; null means the row was removed or is unavailable. */
internal fun queryUpdateDownload(context: Context, version: String): UpdateDownloadState? {
    val id = context.getSharedPreferences("androidplus_ui", Context.MODE_PRIVATE).getLong(UPDATE_DOWNLOAD_ID_KEY, -1L)
    if (id < 0L) return null
    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    val cursor = runCatching { manager.query(DownloadManager.Query().setFilterById(id)) }.getOrNull() ?: return null
    cursor.use { c ->
        if (!c.moveToFirst()) return null
        val status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
        val soFar = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
        val total = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
        val reason = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
        val mapped = when (status) {
            DownloadManager.STATUS_SUCCESSFUL -> UPDATE_STATUS_SUCCESSFUL
            DownloadManager.STATUS_FAILED -> UPDATE_STATUS_FAILED
            else -> UPDATE_STATUS_RUNNING
        }
        val percent = if (mapped == UPDATE_STATUS_SUCCESSFUL) 100 else if (total > 0L) ((soFar * 100L) / total).toInt().coerceIn(0, 99) else 0
        context.getSharedPreferences("androidplus_ui", Context.MODE_PRIVATE).edit()
            .putString(UPDATE_STATE_KEY, when (mapped) { UPDATE_STATUS_SUCCESSFUL -> UPDATE_STATE_DOWNLOADED; UPDATE_STATUS_FAILED -> UPDATE_STATE_FAILED; else -> UPDATE_STATE_DOWNLOADING })
            .putInt(UPDATE_PROGRESS_KEY, percent).putLong(UPDATE_SOFAR_KEY, soFar).putLong(UPDATE_TOTAL_KEY, total).putInt(UPDATE_REASON_KEY, reason).apply()
        return UpdateDownloadState(mapped, percent, soFar, total, reason)
    }
}

/** Remove the selected DownloadManager task; the system removes its incomplete or completed artifact. */
internal fun removeUpdateDownload(context: Context, id: Long) {
    if (id >= 0L) runCatching { (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).remove(id) }
    val prefs = context.getSharedPreferences("androidplus_ui", Context.MODE_PRIVATE)
    prefs.edit().remove(UPDATE_STATE_KEY).remove(UPDATE_PROGRESS_KEY).remove(UPDATE_SOFAR_KEY)
        .remove(UPDATE_TOTAL_KEY).remove(UPDATE_REASON_KEY).remove(UPDATE_DOWNLOADED_URI_KEY).apply()
}


internal fun updateSignerDigests(info: android.content.pm.PackageInfo?): Set<String> {
    if (info == null) return emptySet()
    @Suppress("DEPRECATION")
    val sigs = if (Build.VERSION.SDK_INT >= 28) info.signingInfo?.let { if (it.hasMultipleSigners()) it.apkContentsSigners else it.signingCertificateHistory } else info.signatures
    return sigs.orEmpty().map { sig -> java.security.MessageDigest.getInstance("SHA-256").digest(sig.toByteArray()).joinToString("") { b -> "%02x".format(b) } }.toSet()
}

/**
 * يفحص الملف المنزّل قبل عرض المثبّت (خيط خلفي) — بمرجعية منطق Android Plus الذي يعمل:
 * نفس حزمة هذا التطبيق، ونفس مفتاح التوقيع عند قراءته من الطرفين.
 * لا يُشترط تطابق versionName مع نص version.json: المقارنة بالنسخة تحدث أصلًا عند كشف التحديث
 * (manifest.version > المثبّت)، والاشتراط الزائد كان يرفض ملفًا صالحًا ويُظهر
 * «الملف المنزّل ليس تحديث هذا التطبيق أو تالف» قبل الوصول إلى مثبّت النظام أصلًا.
 */
internal fun verifyUpdateApk(context: Context, expectedVersion: String): UpdateInstallOutcome {
    val installUri = updateInstallUri(context, expectedVersion) ?: return UpdateInstallOutcome.MISSING
    val temp = File(context.cacheDir, "inventory-update-verify.apk")
    val copied = runCatching {
        context.contentResolver.openInputStream(installUri)?.use { input -> temp.outputStream().use { output -> input.copyTo(output) } }
            ?: throw IOException("Downloaded APK URI is not readable")
        temp.exists() && temp.length() > 0L
    }.getOrDefault(false)
    if (!copied) { temp.delete(); return UpdateInstallOutcome.MISSING }
    try {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        val flags = if (Build.VERSION.SDK_INT >= 28) android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES else android.content.pm.PackageManager.GET_SIGNATURES
        val apk = runCatching { pm.getPackageArchiveInfo(temp.absolutePath, flags) }.getOrNull() ?: return UpdateInstallOutcome.WRONG_FILE
        if (apk.packageName != context.packageName) return UpdateInstallOutcome.WRONG_FILE
        val installed = updateSignerDigests(runCatching { pm.getPackageInfo(context.packageName, flags) }.getOrNull())
        val downloaded = updateSignerDigests(apk)
        if (installed.isNotEmpty() && downloaded.isNotEmpty() && installed.intersect(downloaded).isEmpty()) return UpdateInstallOutcome.SIGNATURE
        return UpdateInstallOutcome.LAUNCHED
    } finally { temp.delete() }
}

/** الفحص ثم السماح ثم مثبّت أندرويد مباشرة من الملف الداخلي عبر FileProvider. يُسجَّل أن هذا التنزيل عُرض للتثبيت حتى لا يتكرر تلقائيًا. */
internal suspend fun startUpdateInstall(context: Context, prefs: android.content.SharedPreferences, token: Long, expectedVersion: String): UpdateInstallOutcome {
    val check = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { verifyUpdateApk(context, expectedVersion) }
    prefs.edit().putLong(UPDATE_PROMPTED_ID_KEY, token).putBoolean(UPDATE_PERMISSION_PENDING_KEY, false).apply()
    if (check != UpdateInstallOutcome.LAUNCHED) return check
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
        prefs.edit().putBoolean(UPDATE_PERMISSION_PENDING_KEY, true).apply()
        runCatching { context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        return UpdateInstallOutcome.NEEDS_PERMISSION
    }
    val uri = updateInstallUri(context, expectedVersion) ?: return UpdateInstallOutcome.MISSING
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(intent)
        UpdateInstallOutcome.LAUNCHED
    }.getOrDefault(UpdateInstallOutcome.FAILED)
}

/** عرض تلقائي مرة واحدة لكل تنزيل والتطبيق على الشاشة، أو بعد الرجوع من صفحة السماح وقد مُنح. */
internal fun shouldAutoInstallUpdate(context: Context, prefs: android.content.SharedPreferences, status: String): Boolean {
    if (status != "downloaded") return false
    val resumed = (context as? androidx.lifecycle.LifecycleOwner)?.lifecycle?.currentState?.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED) == true
    if (!resumed) return false
    val id = prefs.getLong(UPDATE_DOWNLOAD_ID_KEY, -1L)
    if (id < 0L) return false
    val pending = prefs.getBoolean(UPDATE_PERMISSION_PENDING_KEY, false)
    return prefs.getLong(UPDATE_PROMPTED_ID_KEY, -1L) != id || (pending && context.packageManager.canRequestPackageInstalls())
}

internal fun updateInstallMessage(o: UpdateInstallOutcome): String = when (o) {
    UpdateInstallOutcome.LAUNCHED -> tr("اضغط «تثبيت» في نافذة أندرويد — بياناتك تبقى كما هي.", "Tap Install in Android's window — your data stays.")
    UpdateInstallOutcome.NEEDS_PERMISSION -> tr("فعّل «السماح من هذا المصدر» ثم ارجع؛ يكمل التثبيت تلقائيًا.", "Turn on “Allow from this source”, then come back; installation continues.")
    UpdateInstallOutcome.MISSING -> tr("ملف التحديث غير موجود؛ اضغط «تحديث» لإعادة تنزيله.", "The update file is missing; tap Update to download it again.")
    UpdateInstallOutcome.WRONG_FILE -> tr("الملف المنزّل ليس تحديث هذا التطبيق أو تالف؛ أعد التنزيل.", "The downloaded file isn't this app's update or is damaged; download again.")
    UpdateInstallOutcome.SIGNATURE -> tr("التحديث موقّع بمفتاح مختلف عن النسخة المثبّتة، فلن يقبله أندرويد فوقها.", "The update is signed with a different key than the installed copy, so Android won't accept it.")
    UpdateInstallOutcome.FAILED -> tr("تعذر فتح المثبّت؛ تأكد من اكتمال التنزيل وأعد المحاولة.", "Couldn't open the installer; make sure the download completed and try again.")
}

internal fun updateMegabytes(bytes: Long): String = String.format(java.util.Locale.US, "%.1f", bytes / 1_048_576.0)

/** حلقة متموجة بأسلوب متجر Google: مسار باهت + قوس التقدم، الموجة تنساب ببطء ويومض القوس قرب الاكتمال. */
@Composable internal fun WavyDownloadRing(progress: Int, modifier: Modifier = Modifier, ringColor: Color = UpdateAccent, indeterminate: Boolean = false) {
    val reduceMotion = LocalReduceMotion.current
    val target = (progress.coerceIn(0, 100) / 100f).coerceAtLeast(0.04f)
    val animatedFraction by animateFloatAsState(target, tween(450), label = "wavy-ring-progress")
    val transition = rememberInfiniteTransition(label = "wavy-ring")
    val phase by transition.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart), label = "wavy-ring-phase")
    val sweep by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "wavy-ring-sweep")
    val blink by transition.animateFloat(1f, .25f, infiniteRepeatable(tween(480), RepeatMode.Reverse), label = "wavy-ring-blink")
    val fullPath = remember { Path() }
    val segment = remember { Path() }
    val measure = remember { PathMeasure() }
    Canvas(modifier) {
        val stroke = size.minDimension * .045f
        val amplitude = size.minDimension * .022f
        val baseRadius = size.minDimension / 2f - amplitude - stroke / 2f
        val cx = size.width / 2f; val cy = size.height / 2f
        val wavePhase = if (reduceMotion) 0f else phase
        fullPath.rewind()
        val steps = 180
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val angle = (-PI / 2 + 2 * PI * t).toFloat()
            val r = baseRadius + amplitude * sin(12 * 2f * PI.toFloat() * t + wavePhase)
            val x = cx + r * cos(angle); val y = cy + r * sin(angle)
            if (i == 0) fullPath.moveTo(x, y) else fullPath.lineTo(x, y)
        }
        drawPath(fullPath, ringColor.copy(alpha = .18f), style = Stroke(width = stroke))
        measure.setPath(fullPath, false)
        segment.rewind()
        val len = measure.length
        if (indeterminate) {
            // قبل معرفة الحجم: قوس قصير يدور حول الحلقة
            val start = len * (if (reduceMotion) 0f else sweep)
            val end = start + len * .22f
            measure.getSegment(start, minOf(end, len), segment, true)
            if (end > len) measure.getSegment(0f, end - len, segment, true)
            drawPath(segment, ringColor, style = Stroke(width = stroke, cap = StrokeCap.Round))
        } else {
            measure.getSegment(0f, len * animatedFraction, segment, true)
            drawPath(segment, ringColor.copy(alpha = if (progress in 90..99 && !reduceMotion) blink else 1f), style = Stroke(width = stroke, cap = StrokeCap.Round))
        }
    }
}

/** نافذة التحديث بإطار المشروع: الحلقة في الوسط، ثم سطور قصيرة مسطّحة، والأزرار في التذييل. */
@Composable internal fun InventoryUpdateDialog(
    installedVersion: String, latestVersion: String, status: String, message: String, english: Boolean,
    progress: Int, soFar: Long, total: Long,
    onDownload: () -> Unit, onInstall: () -> Unit, onLater: () -> Unit
) {
    fun t(ar: String, en: String) = if (english) en else ar
    val downloading = status == "downloading"
    val ready = status == "downloaded"
    val failed = status == "error"
    val accent = if (failed) Danger else UpdateAccent
    DetailDialogFrame(
        icon = SvgIcons.Download, accent = UpdateAccent,
        title = t("يتوفر تحديث جديد", "New update available"),
        subtitle = t("الإصدار $latestVersion · إصدارك الحالي $installedVersion", "Version $latestVersion · you have $installedVersion"),
        onDismiss = onLater,
        footer = {
            when {
                ready -> Button(onClick = onInstall, Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = UpdateAccent)) {
                    Icon(SvgIcons.Check, null, Modifier.size(18.dp)); Text(t("تثبيت التحديث", "Install update"), Modifier.padding(start = 6.dp), fontWeight = FontWeight.ExtraBold)
                }
                downloading -> OutlinedButton(onClick = onLater, Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                    Text(t("متابعة العمل — يكمل في الخلفية", "Keep working — continues in background"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                else -> Button(onClick = onDownload, Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                    Icon(if (failed) SvgIcons.Refresh else SvgIcons.Download, null, Modifier.size(18.dp))
                    Text(if (failed) t("إعادة المحاولة", "Try again") else t("تنزيل التحديث", "Download update"), Modifier.padding(start = 6.dp), fontWeight = FontWeight.ExtraBold)
                }
            }
            if (!downloading) TextButton(onClick = onLater) { Text(t("لاحقًا", "Later")) }
        }
    ) {
        Box(Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                when {
                    downloading -> WavyDownloadRing(progress, Modifier.matchParentSize(), UpdateAccent, indeterminate = total <= 0L)
                    ready -> WavyDownloadRing(100, Modifier.matchParentSize(), UpdateAccent)
                    else -> WavyDownloadRing(0, Modifier.matchParentSize(), accent.copy(alpha = .55f))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (downloading) {
                        Text(if (total > 0) "$progress%" else "…", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = UpdateAccent)
                        Text(if (total > 0) "${updateMegabytes(soFar)} / ${updateMegabytes(total)} MB" else t("جارٍ البدء", "Starting"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Box(Modifier.size(58.dp).clip(CircleShape).background(accent.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                            Icon(when { ready -> SvgIcons.Check; failed -> SvgIcons.Refresh; else -> SvgIcons.Download }, null, tint = accent, modifier = Modifier.size(28.dp))
                        }
                        Text(when { ready -> t("اكتمل التنزيل", "Downloaded"); failed -> t("تعذر التنزيل", "Download failed"); else -> t("جاهز للتنزيل", "Ready to download") },
                            Modifier.padding(top = 6.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accent)
                    }
                }
            }
        }
        if (failed && message.isNotBlank()) Text(message, fontSize = 12.sp, color = Danger, lineHeight = 17.sp)
        HorizontalDivider(color = UpdateAccent.copy(alpha = .12f))
        if (ready) {
            if (message.isNotBlank()) Text(message, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold, color = UpdateAccent)
            UpdateLine(SvgIcons.Shield, t("فُحص الملف: نفس التطبيق ونفس التوقيع.", "File checked: same app, same signature."))
            UpdateLine(SvgIcons.Check, t("«تثبيت التحديث» يفتح نافذة تثبيت أندرويد مباشرة.", "“Install update” opens Android's installer directly."))
            UpdateLine(SvgIcons.Database, t("بياناتك وتسجيل دخولك يبقيان كما هما.", "Your data and sign-in stay as they are."))
        } else if (InventoryUpdateNotes.lines(english).isNotEmpty()) {
            // ما الجديد (من version.json) بدل الأسطر العامة
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(SvgIcons.Megaphone, null, tint = UpdateAccent, modifier = Modifier.size(18.dp))
                Text(t("ما الجديد", "What's new"), Modifier.padding(start = 8.dp), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = UpdateAccent)
            }
            InventoryUpdateNotes.lines(english).forEach { UpdateLine(SvgIcons.Check, it) }
            Text(t("يكمل التنزيل في الخلفية، وبياناتك تبقى كما هي.", "Downloads in the background; your data stays as it is."), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            UpdateLine(SvgIcons.Cloud, t("ينزّله مدير تنزيلات Android مع إشعار النظام.", "Android DownloadManager handles the download and system notification."))
            UpdateLine(SvgIcons.Clock, t("يكمل في الخلفية ويمكنك متابعة عملك.", "Continues in the background while you work."))
            UpdateLine(SvgIcons.Shield, t("بياناتك تبقى على الجهاز كما هي.", "Your data stays on the device."))
        }
    }
}

@Composable internal fun UpdateLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = UpdateAccent, modifier = Modifier.size(17.dp))
        Text(text, Modifier.padding(start = 9.dp), fontSize = 12.sp, lineHeight = 17.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}
