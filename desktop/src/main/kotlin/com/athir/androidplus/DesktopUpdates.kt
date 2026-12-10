package com.athir.androidplus

import android.content.Context
import android.content.SharedPreferences
import com.athir.desktop.DesktopRuntime
import java.io.File

/*
 * نسخة ويندوز من دوال تثبيت التحديث (تحلّ محل نسخ أندرويد المحذوفة من UpdateDownload.kt عند البناء).
 * الفرق الوحيد: الملف المنزّل مثبّت ويندوز (.msi) يُشغَّل بـ msiexec، ثم يُغلق البرنامج ليُستبدل ويُعاد فتحه.
 */

private fun updateFile(context: Context, expectedVersion: String): File? {
    val uri = updateInstallUri(context, expectedVersion) ?: return null
    return runCatching { File(java.net.URI(uri.toString())) }.getOrNull()?.takeIf { it.exists() && it.length() > 0L }
}

/** ملف MSI حقيقي يبدأ بتوقيع الحاوية المركّبة D0 CF 11 E0. */
internal fun verifyUpdateApk(context: Context, expectedVersion: String): UpdateInstallOutcome {
    val f = updateFile(context, expectedVersion) ?: return UpdateInstallOutcome.MISSING
    val head = runCatching { f.inputStream().use { s -> ByteArray(4).also { s.read(it) } } }.getOrNull() ?: return UpdateInstallOutcome.MISSING
    val msi = (head[0].toInt() and 0xFF) == 0xD0 && (head[1].toInt() and 0xFF) == 0xCF && (head[2].toInt() and 0xFF) == 0x11 && (head[3].toInt() and 0xFF) == 0xE0
    return if (msi) UpdateInstallOutcome.LAUNCHED else UpdateInstallOutcome.WRONG_FILE
}

internal suspend fun startUpdateInstall(context: Context, prefs: SharedPreferences, token: Long, expectedVersion: String): UpdateInstallOutcome {
    val check = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { verifyUpdateApk(context, expectedVersion) }
    prefs.edit().putLong(UPDATE_PROMPTED_ID_KEY, token).putBoolean(UPDATE_PERMISSION_PENDING_KEY, false).commit()
    if (check != UpdateInstallOutcome.LAUNCHED) return check
    val f = updateFile(context, expectedVersion) ?: return UpdateInstallOutcome.MISSING
    return runCatching {
        // تثبيت لكل مستخدم بلا صلاحيات مسؤول؛ واجهة مختصرة بشريط تقدّم، ثم يُعاد تشغيل البرنامج.
        val exe = File(System.getProperty("java.home")).parentFile?.parentFile?.listFiles()?.firstOrNull { it.name.equals("AthirSystem.exe", true) }
        val relaunch = exe?.let { " & start \"\" \"${it.absolutePath}\"" } ?: ""
        ProcessBuilder("cmd", "/c", "timeout /t 2 /nobreak >nul & msiexec /i \"${f.absolutePath}\" /passive /norestart$relaunch")
            .redirectErrorStream(true).start()
        DesktopRuntime.onMain { javax.swing.Timer(1200) { DesktopRuntime.exitApp() }.apply { isRepeats = false; start() } }
        UpdateInstallOutcome.LAUNCHED
    }.getOrDefault(UpdateInstallOutcome.FAILED)
}
