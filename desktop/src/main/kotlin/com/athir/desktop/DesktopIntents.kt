package com.athir.desktop

import android.content.BroadcastReceiver
import android.content.Intent
import android.net.Uri
import java.io.File

/** ترجمة Intent أندرويد إلى أفعال ويندوز: فتح رابط/ملف، مشاركة = نسخ، إشعارات داخلية. */
object DesktopIntents {
    private fun fileOf(uri: Uri?): File? = runCatching { if (uri?.scheme == "file") File(java.net.URI(uri.toString())) else null }.getOrNull()

    fun start(intent: Intent) {
        when (intent.action) {
            Intent.ACTION_CHOOSER -> { intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)?.let { start(it) }; return }
            Intent.ACTION_VIEW -> {
                val uri = intent.data ?: return
                val f = fileOf(uri)
                if (f != null) { if (!DesktopRuntime.openFile(f)) DesktopRuntime.toast("تعذر فتح الملف: ${f.name}") }
                else if (!DesktopRuntime.browse(uri.toString())) DesktopRuntime.toast("تعذر فتح الرابط")
                return
            }
            Intent.ACTION_DIAL, Intent.ACTION_SENDTO -> { intent.data?.let { DesktopRuntime.browse(it.toString()) }; return }
            Intent.ACTION_SEND, Intent.ACTION_SEND_MULTIPLE -> { share(intent); return }
        }
        val action = intent.action.orEmpty()
        if (action.startsWith("android.settings.")) return // إعدادات أندرويد لا مقابل لها
        val cls = intent.component?.className
        if (cls != null && DesktopRuntime.activity?.javaClass?.name == cls) {
            DesktopRuntime.bringToFront(); DesktopRuntime.onMain { DesktopRuntime.activity?.performNewIntent(intent) }
            return
        }
        intent.data?.let { DesktopRuntime.browse(it.toString()) }
    }

    private fun share(intent: Intent) {
        val raw: Any? = intent.extras?.get(Intent.EXTRA_STREAM)
        val stream = (raw as? Uri) ?: (raw as? List<*>)?.firstOrNull() as? Uri
        val file = fileOf(stream)
        if (file != null && file.exists()) {
            runCatching { ProcessBuilder("explorer.exe", "/select,", file.absolutePath).start() }
            DesktopRuntime.toast("الملف جاهز في: ${file.parentFile?.name}/${file.name}", longDuration = true)
            return
        }
        val text = intent.getStringExtra(Intent.EXTRA_TEXT)
        if (!text.isNullOrBlank()) { DesktopRuntime.copyToClipboard(text); DesktopRuntime.toast("تم النسخ — الصقه حيث تريد") }
    }

    fun broadcast(intent: Intent) {
        val cls = intent.component?.className ?: return
        runCatching {
            val r = Class.forName(cls).getDeclaredConstructor().apply { isAccessible = true }.newInstance() as BroadcastReceiver
            Thread { runCatching { r.onReceive(DesktopRuntime.appContext, intent) }.onFailure { it.printStackTrace() } }.apply { isDaemon = true }.start()
        }.onFailure { it.printStackTrace() }
    }
}
