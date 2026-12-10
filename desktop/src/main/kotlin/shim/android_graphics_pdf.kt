@file:Suppress("unused", "UNUSED_PARAMETER")
package android.graphics.pdf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Rect
import android.os.ParcelFileDescriptor
import org.apache.pdfbox.Loader
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory
import org.apache.pdfbox.rendering.PDFRenderer
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.OutputStream

/**
 * PdfDocument: كل صفحة تُرسم بأوامر Canvas نفسها على صورة عالية الدقة (3×)، ثم تُجمع في ملف PDF بمقاس الصفحة.
 * النتيجة مطابقة شكليًا لتقارير أندرويد، والنص العربي يُرسم بالخط المضمّن في البرنامج.
 */
open class PdfDocument {
    class PageInfo internal constructor(val pageWidth: Int, val pageHeight: Int, val pageNumber: Int) {
        val contentRect: Rect get() = Rect(0, 0, pageWidth, pageHeight)
        class Builder(private val w: Int, private val h: Int, private val n: Int) {
            fun setContentRect(r: Rect?): Builder = this
            fun create(): PageInfo = PageInfo(w, h, n)
        }
    }
    class Page internal constructor(val info: PageInfo, internal val image: BufferedImage, val canvas: Canvas)

    private val pages = ArrayList<Pair<PageInfo, BufferedImage>>()
    private var closed = false
    open val scale: Float get() = 3f

    fun startPage(pageInfo: PageInfo): Page {
        val s = scale
        val img = BufferedImage((pageInfo.pageWidth * s).toInt(), (pageInfo.pageHeight * s).toInt(), BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.color = java.awt.Color.WHITE; g.fillRect(0, 0, img.width, img.height)
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.scale(s.toDouble(), s.toDouble())
        return Page(pageInfo, img, Canvas(g, pageInfo.pageWidth, pageInfo.pageHeight))
    }
    fun finishPage(page: Page) { page.canvas.dispose(); pages += page.info to page.image }
    val pageCount: Int get() = pages.size

    fun writeTo(out: OutputStream) {
        PDDocument().use { doc ->
            pages.forEach { (info, img) ->
                val page = PDPage(PDRectangle(info.pageWidth.toFloat(), info.pageHeight.toFloat()))
                doc.addPage(page)
                val x = JPEGFactory.createFromImage(doc, img, 0.92f)
                PDPageContentStream(doc, page).use { it.drawImage(x, 0f, 0f, info.pageWidth.toFloat(), info.pageHeight.toFloat()) }
            }
            doc.save(out)
        }
        out.flush()
    }
    fun close() { closed = true; pages.clear() }
}

/** معاينة ملفات PDF (عرض الصفحات كصور) عبر PDFBox. */
class PdfRenderer(input: ParcelFileDescriptor) : java.io.Closeable {
    private val doc: PDDocument = Loader.loadPDF(input.file)
    private val renderer = PDFRenderer(doc)
    val pageCount: Int get() = doc.numberOfPages
    fun shouldScaleForPrinting(): Boolean = false
    fun openPage(index: Int): Page = Page(index)
    override fun close() { runCatching { doc.close() } }

    inner class Page internal constructor(val index: Int) : java.io.Closeable {
        private val box = doc.getPage(index).mediaBox
        val width: Int get() = box.width.toInt()
        val height: Int get() = box.height.toInt()
        fun render(destination: Bitmap, destClip: Rect?, transform: Matrix?, renderMode: Int) {
            val sx = destination.width / box.width
            val sy = destination.height / box.height
            val img = renderer.renderImage(index, minOf(sx, sy).coerceAtLeast(0.1f))
            val g = destination.image.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            g.drawImage(img, 0, 0, destination.width, destination.height, null); g.dispose()
        }
        override fun close() {}
    }
    companion object { const val RENDER_MODE_FOR_DISPLAY = 1; const val RENDER_MODE_FOR_PRINT = 2 }
}
