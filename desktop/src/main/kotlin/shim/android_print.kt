@file:Suppress("unused", "UNUSED_PARAMETER")
package android.print

import android.content.Context
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import com.athir.desktop.DesktopRuntime
import java.io.File

class PrintAttributes private constructor(val mediaSize: MediaSize?, val resolution: Resolution?, val minMargins: Margins?, val colorMode: Int) {
    class MediaSize(val id: String, val label: String, val widthMils: Int, val heightMils: Int) {
        fun asLandscape(): MediaSize = MediaSize(id, label, maxOf(widthMils, heightMils), minOf(widthMils, heightMils))
        fun asPortrait(): MediaSize = MediaSize(id, label, minOf(widthMils, heightMils), maxOf(widthMils, heightMils))
        val isPortrait: Boolean get() = heightMils >= widthMils
        companion object {
            @JvmField val ISO_A4 = MediaSize("ISO_A4", "A4", 8268, 11693)
            @JvmField val ISO_A5 = MediaSize("ISO_A5", "A5", 5827, 8268)
            @JvmField val ISO_A3 = MediaSize("ISO_A3", "A3", 11693, 16535)
            @JvmField val NA_LETTER = MediaSize("NA_LETTER", "Letter", 8500, 11000)
        }
    }
    class Resolution(val id: String, val label: String, val horizontalDpi: Int, val verticalDpi: Int)
    class Margins(val leftMils: Int, val topMils: Int, val rightMils: Int, val bottomMils: Int) { companion object { @JvmField val NO_MARGINS = Margins(0, 0, 0, 0) } }
    class Builder {
        private var size: MediaSize? = null; private var res: Resolution? = null; private var margins: Margins? = null; private var color = COLOR_MODE_COLOR
        fun setMediaSize(s: MediaSize): Builder { size = s; return this }
        fun setResolution(r: Resolution): Builder { res = r; return this }
        fun setMinMargins(m: Margins): Builder { margins = m; return this }
        fun setColorMode(c: Int): Builder { color = c; return this }
        fun setDuplexMode(d: Int): Builder = this
        fun build(): PrintAttributes = PrintAttributes(size, res, margins, color)
    }
    companion object { const val COLOR_MODE_MONOCHROME = 1; const val COLOR_MODE_COLOR = 2 }
}

class PageRange(val start: Int, val end: Int) { companion object { @JvmField val ALL_PAGES = PageRange(0, Int.MAX_VALUE) } }

class PrintDocumentInfo private constructor(val name: String, val pageCount: Int, val contentType: Int) {
    class Builder(private val name: String) {
        private var count = PAGE_COUNT_UNKNOWN; private var type = CONTENT_TYPE_DOCUMENT
        fun setPageCount(c: Int): Builder { count = c; return this }
        fun setContentType(t: Int): Builder { type = t; return this }
        fun build(): PrintDocumentInfo = PrintDocumentInfo(name, count, type)
    }
    companion object { const val CONTENT_TYPE_DOCUMENT = 0; const val CONTENT_TYPE_PHOTO = 1; const val CONTENT_TYPE_UNKNOWN = -1; const val PAGE_COUNT_UNKNOWN = -1 }
}

abstract class PrintDocumentAdapter {
    abstract class LayoutResultCallback {
        open fun onLayoutFinished(info: PrintDocumentInfo, changed: Boolean) {}
        open fun onLayoutFailed(error: CharSequence?) {}
        open fun onLayoutCancelled() {}
    }
    abstract class WriteResultCallback {
        open fun onWriteFinished(pages: Array<PageRange>) {}
        open fun onWriteFailed(error: CharSequence?) {}
        open fun onWriteCancelled() {}
    }
    open fun onStart() {}
    abstract fun onLayout(oldAttributes: PrintAttributes?, newAttributes: PrintAttributes?, cancellationSignal: CancellationSignal?, callback: LayoutResultCallback, extras: Bundle?)
    abstract fun onWrite(pages: Array<PageRange>?, destination: ParcelFileDescriptor?, cancellationSignal: CancellationSignal?, callback: WriteResultCallback)
    open fun onFinish() {}
    companion object { const val EXTRA_PRINT_PREVIEW = "EXTRA_PRINT_PREVIEW" }
}

class PrintJob internal constructor(val name: String) { val isCompleted: Boolean get() = true; val isFailed: Boolean get() = false; val isCancelled: Boolean get() = false; fun cancel() {} }

/**
 * الطباعة في ويندوز: يُكتب المستند في ملف PDF داخل «التنزيلات» ويُفتح مباشرة،
 * ومن نافذة العرض تطبع بـ Ctrl+P على أي طابعة مربوطة بالكمبيوتر.
 */
open class PrintManager {
    fun print(printJobName: String, documentAdapter: PrintDocumentAdapter, attributes: PrintAttributes?): PrintJob {
        if (documentAdapter is android.webkit.HtmlPrintAdapter) { documentAdapter.openInBrowser(printJobName); return PrintJob(printJobName) }
        val safe = printJobName.replace(Regex("[\\\\/:*?\"<>|]"), "-").take(80).ifBlank { "print" }
        val file = File(DesktopRuntime.downloadsDir, "$safe-${System.currentTimeMillis() / 1000}.pdf")
        val attrs = attributes ?: PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build()
        Thread {
            try {
                documentAdapter.onStart()
                var info: PrintDocumentInfo? = null
                documentAdapter.onLayout(null, attrs, CancellationSignal(), object : PrintDocumentAdapter.LayoutResultCallback() {
                    override fun onLayoutFinished(i: PrintDocumentInfo, changed: Boolean) { info = i }
                    override fun onLayoutFailed(error: CharSequence?) { DesktopRuntime.toast(error ?: "تعذرت الطباعة") }
                }, Bundle())
                if (info == null) return@Thread
                val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_TRUNCATE)
                var ok = false
                pfd.use {
                    documentAdapter.onWrite(arrayOf(PageRange.ALL_PAGES), it, CancellationSignal(), object : PrintDocumentAdapter.WriteResultCallback() {
                        override fun onWriteFinished(pages: Array<PageRange>) { ok = true }
                        override fun onWriteFailed(error: CharSequence?) { DesktopRuntime.toast(error ?: "تعذرت الطباعة") }
                    })
                }
                documentAdapter.onFinish()
                if (ok && file.length() > 0) {
                    DesktopRuntime.toast("تم حفظ ملف الطباعة في التنزيلات — اطبعه بـ Ctrl+P")
                    DesktopRuntime.openFile(file)
                } else file.delete()
            } catch (e: Throwable) { e.printStackTrace(); DesktopRuntime.toast("تعذرت الطباعة: ${e.message.orEmpty()}") }
        }.apply { isDaemon = true; start() }
        return PrintJob(printJobName)
    }
    val printJobs: List<PrintJob> get() = emptyList()
}
