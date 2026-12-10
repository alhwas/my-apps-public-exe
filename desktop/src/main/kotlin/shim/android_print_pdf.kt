@file:Suppress("unused", "UNUSED_PARAMETER")
package android.print.pdf

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.print.PrintAttributes

class PrintedPdfDocument(context: Context, private val attributes: PrintAttributes) : PdfDocument() {
    private val size = attributes.mediaSize ?: PrintAttributes.MediaSize.ISO_A4
    val pageWidth: Int get() = size.widthMils * 72 / 1000
    val pageHeight: Int get() = size.heightMils * 72 / 1000
    val pageContentRect: android.graphics.Rect get() = android.graphics.Rect(0, 0, pageWidth, pageHeight)
    fun startPage(pageNumber: Int): Page = startPage(PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
}
