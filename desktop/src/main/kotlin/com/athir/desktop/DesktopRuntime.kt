package com.athir.desktop

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import java.awt.Desktop
import java.awt.Frame
import java.awt.SystemTray
import java.awt.TrayIcon
import java.io.File
import java.net.URI
import java.util.Properties
import javax.imageio.ImageIO
import javax.swing.SwingUtilities

/**
 * قلب نسخة ويندوز: مجلدات البيانات، النوافذ المنبثقة الصغيرة (Toast)، منتقي التاريخ والوقت،
 * زر الرجوع (Esc)، وإشعارات ويندوز. كل طبقة التوافق تمر من هنا.
 */
object DesktopRuntime {
    const val APP_ID = "com.athir.androidplus"

    /** ملف البرنامج AthirSystem.exe الذي شُغّل منه (المشغّل يحمل جافا داخله، فالعملية نفسها هي الـ exe). */
    val launcherExe: File? by lazy {
        val cmd = runCatching { ProcessHandle.current().info().command().orElse(null) }.getOrNull()?.let(::File)
        cmd?.takeIf { it.name.equals("AthirSystem.exe", true) && it.isFile }
            ?: File(System.getProperty("java.home")).let { listOfNotNull(it.parentFile, it.parentFile?.parentFile) }
                .firstNotNullOfOrNull { d -> File(d, "AthirSystem.exe").takeIf { it.isFile } }
    }

    /** مجلد البرنامج (فيه AthirSystem.exe و app و runtime). */
    val appDir: File? by lazy { launcherExe?.parentFile }

    /** النسخة المحمولة: ملف «portable» بجانب AthirSystem.exe (يضعه بناء GitHub في ملف zip المحمول فقط). */
    val portable: Boolean by lazy { appDir?.let { File(it, "portable").isFile } == true }

    /**
     * مجلد بيانات البرنامج:
     * - المثبّت: %APPDATA%\AthirSystem (لكل مستخدم ويندوز، لا يحتاج صلاحيات مسؤول).
     * - المحمولة: مجلد data بجانب البرنامج، فتنتقل البيانات معه في الفلاش.
     */
    val dataDir: File by lazy {
        val dir = appDir?.takeIf { portable }?.let { File(it, "data") }
            ?: File(System.getenv("APPDATA")?.let(::File) ?: File(System.getProperty("user.home"), ".athir"), "AthirSystem")
        dir.apply { mkdirs() }
    }

    /** ملف التحديث: مثبّت .msi للنسخة المثبّتة، و .zip للمحمولة. */
    val updateExt: String get() = if (portable) ".zip" else ".msi"
    val updateFileName: String get() = if (portable) "inventory-portable.zip" else "inventory-setup.msi"
    val updateLinkKey: String get() = if (portable) "windowsPortableLink" else "windowsLink"
    val filesDir: File by lazy { File(dataDir, "files").apply { mkdirs() } }
    val cacheDir: File by lazy { File(dataDir, "cache").apply { mkdirs() } }
    val prefsDir: File by lazy { File(dataDir, "shared_prefs").apply { mkdirs() } }

    /** مجلد التنزيلات الحقيقي للمستخدم. */
    val downloadsDir: File by lazy {
        val home = File(System.getProperty("user.home"))
        (listOf(File(home, "Downloads"), File(home, "التنزيلات")).firstOrNull { it.isDirectory } ?: File(home, "Downloads")).apply { mkdirs() }
    }
    val picturesDir: File by lazy { File(System.getProperty("user.home"), "Pictures").apply { mkdirs() } }

    val versionName: String
    val versionCode: Long
    init {
        val p = Properties()
        runCatching { DesktopRuntime::class.java.getResourceAsStream("/app-version.properties")?.use { p.load(it.reader(Charsets.UTF_8)) } }
        versionName = p.getProperty("versionName", "1.0.0")
        versionCode = p.getProperty("versionCode", "1").toLongOrNull() ?: 1L
    }

    /** سياق التطبيق العام (يعادل Application في أندرويد). */
    val appContext: Context by lazy { android.app.Application() }

    /** النشاط الرئيسي الوحيد (MainActivity من كود أندرويد نفسه). */
    @Volatile var activity: android.app.Activity? = null

    /** نافذة البرنامج (تُضبط من Main.kt). */
    @Volatile var frame: Frame? = null

    // ── تشغيل على خيط الواجهة ───────────────────────────────────────────────
    fun onMain(block: () -> Unit) { if (SwingUtilities.isEventDispatchThread()) block() else SwingUtilities.invokeLater(block) }

    // ── Toast ───────────────────────────────────────────────────────────────
    data class ToastMsg(val id: Long, val text: String)
    val toasts = mutableStateListOf<ToastMsg>()
    private var toastSeq = 0L
    fun toast(text: CharSequence?, longDuration: Boolean = false) {
        val msg = text?.toString()?.takeIf { it.isNotBlank() } ?: return
        onMain {
            val t = ToastMsg(++toastSeq, msg)
            toasts.add(t)
            if (toasts.size > 3) toasts.removeAt(0)
            javax.swing.Timer(if (longDuration) 3500 else 2200) { toasts.remove(t) }.apply { isRepeats = false; start() }
        }
    }

    // ── منتقي التاريخ والوقت (بديل DatePickerDialog / TimePickerDialog) ────────
    sealed class PickerRequest {
        class Date(val year: Int, val month0: Int, val day: Int, val minMillis: Long?, val maxMillis: Long?, val onPick: (Int, Int, Int) -> Unit, val onDismiss: () -> Unit) : PickerRequest()
        class Time(val hour: Int, val minute: Int, val is24: Boolean, val onPick: (Int, Int) -> Unit, val onDismiss: () -> Unit) : PickerRequest()
    }
    val picker = mutableStateOf<PickerRequest?>(null)

    // ── زر الرجوع: Esc أو زر الفأرة الخلفي ─────────────────────────────────────
    class BackEntry(var enabled: Boolean, var onBack: () -> Unit)
    val backStack = mutableListOf<BackEntry>()
    /** يُرجع true إن عالجه أحد أزرار الرجوع داخل الشاشات. */
    fun dispatchBack(): Boolean {
        val entry = synchronized(backStack) { backStack.lastOrNull { it.enabled } } ?: return false
        entry.onBack(); return true
    }

    // ── النافذة ─────────────────────────────────────────────────────────────
    fun minimize() { onMain { frame?.state = Frame.ICONIFIED } }
    fun bringToFront() {
        onMain {
            frame?.let { f ->
                if (f.state == Frame.ICONIFIED) f.state = Frame.NORMAL
                f.isVisible = true; f.toFront(); f.requestFocus()
            }
        }
    }

    // ── فتح الروابط والملفات ───────────────────────────────────────────────────
    fun browse(url: String): Boolean = runCatching {
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) { Desktop.getDesktop().browse(URI(url)); true }
        else { ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start(); true }
    }.getOrDefault(false)

    fun openFile(file: File): Boolean = runCatching {
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) { Desktop.getDesktop().open(file); true }
        else { ProcessBuilder("cmd", "/c", "start", "", file.absolutePath).start(); true }
    }.getOrDefault(false)

    fun copyToClipboard(text: String) {
        runCatching { java.awt.Toolkit.getDefaultToolkit().systemClipboard.setContents(java.awt.datatransfer.StringSelection(text), null) }
    }

    // ── إشعارات ويندوز ────────────────────────────────────────────────────────
    private var trayIcon: TrayIcon? = null
    @Volatile private var lastClickIntent: Intent? = null

    private fun ensureTray(): TrayIcon? {
        trayIcon?.let { return it }
        if (!SystemTray.isSupported()) return null
        return runCatching {
            val img = DesktopRuntime::class.java.getResourceAsStream("/drawable/app_logo.jpg")?.use { ImageIO.read(it) }
                ?: java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB)
            val icon = TrayIcon(img, "النظام المتكامل").apply {
                isImageAutoSize = true
                addActionListener { openFromNotification() }
                addMouseListener(object : java.awt.event.MouseAdapter() {
                    override fun mouseClicked(e: java.awt.event.MouseEvent) { if (e.button == java.awt.event.MouseEvent.BUTTON1) openFromNotification() }
                })
            }
            SystemTray.getSystemTray().add(icon)
            trayIcon = icon
            icon
        }.getOrNull()
    }

    private fun openFromNotification() {
        bringToFront()
        val intent = lastClickIntent ?: return
        lastClickIntent = null
        onMain { activity?.performNewIntent(intent) }
    }

    /** يعرض إشعار ويندوز (يظهر في مركز الإشعارات). الضغط عليه يفتح البرنامج على الصفحة المعنية. */
    fun notify(title: String, text: String, clickIntent: Intent?) {
        if (title.isBlank() && text.isBlank()) return
        lastClickIntent = clickIntent
        onMain { ensureTray()?.displayMessage(title.ifBlank { "النظام المتكامل" }, text, TrayIcon.MessageType.NONE) }
    }

    /** إغلاق البرنامج نهائيًا (يُستخدم بعد تشغيل مثبّت التحديث). */
    fun exitApp() {
        runCatching { activity?.performDestroy() }
        removeTray()
        System.exit(0)
    }

    fun removeTray() { runCatching { trayIcon?.let { SystemTray.getSystemTray().remove(it) } }; trayIcon = null }

    // ── موارد التطبيق (R.drawable / R.raw) ───────────────────────────────────
    private val resourceNames = HashMap<Int, String>()
    fun registerResource(id: Int, path: String) { resourceNames[id] = path }
    fun resourcePath(id: Int): String? = resourceNames[id]
}

/** يُستدعى من Main.kt لعرض محتوى setContent الخاص بالنشاط. */
typealias DesktopContent = @Composable () -> Unit
