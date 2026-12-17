package com.athir.androidplus

import android.content.Context
import android.content.SharedPreferences
import com.athir.desktop.DesktopRuntime
import java.io.File

/*
 * نسخة ويندوز من دوال تثبيت التحديث (تحلّ محل نسخ أندرويد المحذوفة من UpdateDownload.kt عند البناء).
 * - المثبّت: الملف مثبّت ويندوز (.msi) يُشغَّل بـ msiexec، ثم يُغلق البرنامج ليُستبدل ويُعاد فتحه.
 * - المحمولة: الملف zip يُفك فوق مجلد البرنامج نفسه بعد إغلاقه (مجلد data لا يُمس)، ثم يُعاد فتحه.
 */

private fun updateFile(context: Context, expectedVersion: String): File? {
    val uri = updateInstallUri(context, expectedVersion) ?: return null
    return runCatching { File(java.net.URI(uri.toString())) }.getOrNull()?.takeIf { it.exists() && it.length() > 0L }
}

private fun head4(f: File): IntArray? = runCatching { f.inputStream().use { s -> ByteArray(4).also { s.read(it) } } }.getOrNull()?.map { it.toInt() and 0xFF }?.toIntArray()

/** المثبّت: ملف MSI يبدأ بـ D0 CF 11 E0. المحمولة: ملف zip يبدأ بـ PK 03 04. */
internal fun verifyUpdateApk(context: Context, expectedVersion: String): UpdateInstallOutcome {
    val f = updateFile(context, expectedVersion) ?: return UpdateInstallOutcome.MISSING
    val h = head4(f) ?: return UpdateInstallOutcome.MISSING
    val ok = if (DesktopRuntime.portable) h.contentEquals(intArrayOf(0x50, 0x4B, 0x03, 0x04))
             else h.contentEquals(intArrayOf(0xD0, 0xCF, 0x11, 0xE0))
    return if (ok) UpdateInstallOutcome.LAUNCHED else UpdateInstallOutcome.WRONG_FILE
}

private fun psQuote(s: String) = "'" + s.replace("'", "''") + "'"

internal suspend fun startUpdateInstall(context: Context, prefs: SharedPreferences, token: Long, expectedVersion: String): UpdateInstallOutcome {
    val check = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { verifyUpdateApk(context, expectedVersion) }
    prefs.edit().putLong(UPDATE_PROMPTED_ID_KEY, token).putBoolean(UPDATE_PERMISSION_PENDING_KEY, false).commit()
    if (check != UpdateInstallOutcome.LAUNCHED) return check
    val f = updateFile(context, expectedVersion) ?: return UpdateInstallOutcome.MISSING
    val exe = DesktopRuntime.launcherExe
    return runCatching {
        if (DesktopRuntime.portable) {
            val dir = DesktopRuntime.appDir ?: return UpdateInstallOutcome.FAILED
            // ينتظر إغلاق البرنامج، يفك الملف في مجلد مؤقت، ينسخه فوق مجلد البرنامج (data و portable يبقيان)، ثم يعيد فتحه.
            val script = listOf(
                "Wait-Process -Id ${ProcessHandle.current().pid()} -Timeout 30 -ErrorAction SilentlyContinue",
                "\$t = Join-Path \$env:TEMP 'athir-portable-update'",
                "Remove-Item \$t -Recurse -Force -ErrorAction SilentlyContinue",
                "Expand-Archive -LiteralPath ${psQuote(f.absolutePath)} -DestinationPath \$t -Force",
                "\$src = if (Test-Path (Join-Path \$t 'AthirSystem.exe')) { \$t } else { (Get-ChildItem \$t -Directory | Select-Object -First 1).FullName }",
                "robocopy \$src ${psQuote(dir.absolutePath)} /E /R:10 /W:1 /NFL /NDL /NJH /NJS | Out-Null",
                "Remove-Item \$t -Recurse -Force -ErrorAction SilentlyContinue",
                "Start-Process ${psQuote((exe ?: File(dir, "AthirSystem.exe")).absolutePath)}",
            ).joinToString("; ")
            ProcessBuilder("powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-WindowStyle", "Hidden", "-Command", script).start()
        } else {
            // تثبيت لكل مستخدم بلا صلاحيات مسؤول؛ واجهة مختصرة بشريط تقدّم، ثم يُعاد تشغيل البرنامج.
            val relaunch = exe?.let { " & start \"\" \"${it.absolutePath}\"" } ?: ""
            ProcessBuilder("cmd", "/c", "timeout /t 2 /nobreak >nul & msiexec /i \"${f.absolutePath}\" /passive /norestart$relaunch")
                .redirectErrorStream(true).start()
        }
        DesktopRuntime.onMain { javax.swing.Timer(1200) { DesktopRuntime.exitApp() }.apply { isRepeats = false; start() } }
        UpdateInstallOutcome.LAUNCHED
    }.getOrDefault(UpdateInstallOutcome.FAILED)
}
