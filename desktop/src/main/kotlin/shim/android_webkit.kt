@file:Suppress("unused", "UNUSED_PARAMETER")
package android.webkit

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import com.athir.desktop.DesktopRuntime
import java.io.File

class WebSettings {
    var javaScriptEnabled = false
    var domStorageEnabled = false
    var databaseEnabled = false
    var loadWithOverviewMode = false
    var useWideViewPort = false
    var builtInZoomControls = false
    var displayZoomControls = true
    var allowFileAccess = false
    var allowContentAccess = false
    var mediaPlaybackRequiresUserGesture = true
    var loadsImagesAutomatically = true
    var javaScriptCanOpenWindowsAutomatically = false
    var userAgentString: String? = "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
    var mixedContentMode = 1
    var cacheMode = -1
    var textZoom = 100
    var defaultTextEncodingName: String? = "utf-8"
    var safeBrowsingEnabled = true
    fun setSupportZoom(b: Boolean) {}
    fun setSupportMultipleWindows(b: Boolean) {}
    fun setGeolocationEnabled(b: Boolean) {}
    companion object { const val LOAD_DEFAULT = -1; const val LOAD_NO_CACHE = 2; const val MIXED_CONTENT_NEVER_ALLOW = 1; const val MIXED_CONTENT_ALWAYS_ALLOW = 0; const val MIXED_CONTENT_COMPATIBILITY_MODE = 2 }
}

interface WebResourceRequest { val url: Uri; val isForMainFrame: Boolean; val method: String; val requestHeaders: Map<String, String>; val isRedirect: Boolean; fun hasGesture(): Boolean }
class WebResourceError(val description: CharSequence?, val errorCode: Int)
class WebResourceResponse(val mimeType: String?, val encoding: String?, val data: java.io.InputStream?)

open class WebViewClient {
    open fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = false
    @Deprecated("") open fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean = false
    open fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {}
    open fun onPageFinished(view: WebView, url: String?) {}
    open fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {}
    open fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse) {}
}
open class WebChromeClient {
    open fun onProgressChanged(view: WebView, newProgress: Int) {}
    open fun onReceivedTitle(view: WebView, title: String?) {}
    open fun onReceivedIcon(view: WebView, icon: Bitmap?) {}
}
fun interface DownloadListener { fun onDownloadStart(url: String, userAgent: String, contentDisposition: String, mimetype: String, contentLength: Long) }
fun interface ValueCallback<T> { fun onReceiveValue(value: T) }

/**
 * لا يوجد متصفح مدمج في نسخة ويندوز: الروابط تُفتح في متصفح الكمبيوتر الافتراضي،
 * وتقارير HTML تُفتح فيه للطباعة. شاشة المعاينة تعرض زر «فتح في المتصفح».
 */
open class WebView(context: Context) : android.view.View(context) {
    val settings = WebSettings()
    var webViewClient: WebViewClient? = null
    var webChromeClient: WebChromeClient? = null
    var url: String? = null; private set
    var title: String? = null; private set
    var progress: Int = 0; private set
    internal var html: String? = null
    private var download: DownloadListener? = null
    var isVerticalScrollBarEnabled = true
    var isHorizontalScrollBarEnabled = true
    var overScrollMode = 0
    var scrollBarStyle = 0
    fun setDownloadListener(l: DownloadListener?) { download = l }
    fun loadUrl(u: String) {
        url = u; progress = 100
        DesktopRuntime.onMain { webChromeClient?.onProgressChanged(this, 100); webViewClient?.onPageFinished(this, u) }
    }
    fun loadUrl(u: String, headers: Map<String, String>) = loadUrl(u)
    fun loadData(data: String, mimeType: String?, encoding: String?) = loadDataWithBaseURL(null, data, mimeType, encoding, null)
    fun loadDataWithBaseURL(baseUrl: String?, data: String, mimeType: String?, encoding: String?, historyUrl: String?) {
        html = data; url = "about:blank"; progress = 100
        DesktopRuntime.onMain { webChromeClient?.onProgressChanged(this, 100); webViewClient?.onPageFinished(this, "about:blank") }
    }
    fun openInBrowser() { val u = url; val h = html; if (h != null) HtmlPrintAdapter(h).openInBrowser("page") else if (!u.isNullOrBlank() && u != "about:blank") DesktopRuntime.browse(u) }
    fun reload() {}
    fun stopLoading() {}
    fun goBack() {}
    fun goForward() {}
    fun canGoBack(): Boolean = false
    fun canGoForward(): Boolean = false
    fun destroy() {}
    fun onPause() {}
    fun onResume() {}
    fun clearHistory() {}
    fun clearCache(b: Boolean) {}
    fun evaluateJavascript(script: String, callback: ValueCallback<String>?) { callback?.onReceiveValue("null") }
    fun addJavascriptInterface(obj: Any, name: String) {}
    fun setInitialScale(s: Int) {}
    fun zoomIn(): Boolean = false
    fun zoomOut(): Boolean = false
    fun createPrintDocumentAdapter(documentName: String): PrintDocumentAdapter = HtmlPrintAdapter(html.orEmpty())
    @Deprecated("") fun createPrintDocumentAdapter(): PrintDocumentAdapter = createPrintDocumentAdapter("document")
    companion object { @JvmStatic fun setWebContentsDebuggingEnabled(b: Boolean) {} }
}

/** تقارير HTML: تُحفظ في ملف مؤقت وتُفتح في المتصفح، ومنه تُطبع (Ctrl+P) أو تُحفظ PDF. */
class HtmlPrintAdapter(private val html: String) : PrintDocumentAdapter() {
    fun openInBrowser(name: String) {
        val safe = name.replace(Regex("[\\\\/:*?\"<>|]"), "-").take(60).ifBlank { "report" }
        val f = File(DesktopRuntime.cacheDir, "$safe-${System.currentTimeMillis()}.html")
        val doc = if (html.contains("<script", true)) html else html.replaceFirst(Regex("(?i)</body>"), "<script>window.onload=function(){setTimeout(function(){window.print()},400)}</script></body>")
        f.writeText(doc, Charsets.UTF_8)
        if (!DesktopRuntime.openFile(f)) DesktopRuntime.browse(f.toURI().toString())
    }
    override fun onLayout(oldAttributes: PrintAttributes?, newAttributes: PrintAttributes?, cancellationSignal: CancellationSignal?, callback: LayoutResultCallback, extras: Bundle?) {}
    override fun onWrite(pages: Array<PageRange>?, destination: ParcelFileDescriptor?, cancellationSignal: CancellationSignal?, callback: WriteResultCallback) {}
}

object CookieManager { @JvmStatic fun getInstance(): CookieManager = this; fun setAcceptCookie(b: Boolean) {}; fun setAcceptThirdPartyCookies(w: WebView?, b: Boolean) {}; fun flush() {} }
object URLUtil { @JvmStatic fun guessFileName(url: String?, contentDisposition: String?, mimeType: String?): String = url?.substringAfterLast('/')?.substringBefore('?')?.ifBlank { null } ?: "download"; @JvmStatic fun isNetworkUrl(u: String?) = u?.startsWith("http") == true }
object MimeTypeMap { @JvmStatic fun getSingleton(): MimeTypeMap = this; fun getMimeTypeFromExtension(ext: String?): String? = null; fun getExtensionFromMimeType(m: String?): String? = null; @JvmStatic fun getFileExtensionFromUrl(u: String?): String = u?.substringAfterLast('.', "")?.substringBefore('?').orEmpty() }
