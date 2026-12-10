@file:Suppress("unused", "UNUSED_PARAMETER", "MemberVisibilityCanBePrivate")
package android.content

import android.content.pm.PackageManager
import android.content.res.AssetManager
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.os.ParcelFileDescriptor
import com.athir.desktop.DesktopPrefs
import com.athir.desktop.DesktopRuntime
import com.athir.desktop.DesktopServices
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

// ───────────────────────── Context ─────────────────────────
abstract class Context {
    companion object {
        const val MODE_PRIVATE = 0
        const val MODE_APPEND = 0x8000
        const val NOTIFICATION_SERVICE = "notification"
        const val DOWNLOAD_SERVICE = "download"
        const val CLIPBOARD_SERVICE = "clipboard"
        const val CONNECTIVITY_SERVICE = "connectivity"
        const val PRINT_SERVICE = "print"
        const val ALARM_SERVICE = "alarm"
        const val VIBRATOR_SERVICE = "vibrator"
        const val VIBRATOR_MANAGER_SERVICE = "vibrator_manager"
        const val AUDIO_SERVICE = "audio"
        const val POWER_SERVICE = "power"
        const val INPUT_METHOD_SERVICE = "input_method"
        const val WINDOW_SERVICE = "window"
        const val RECEIVER_EXPORTED = 2
        const val RECEIVER_NOT_EXPORTED = 4
    }
    open fun getSharedPreferences(name: String, mode: Int): SharedPreferences = DesktopPrefs.get(name, encrypted = false)
    open fun getSystemService(name: String): Any? = DesktopServices.get(name)
    open fun <T> getSystemService(serviceClass: Class<T>): T? = DesktopServices.byClass(serviceClass)
    open val filesDir: File get() = DesktopRuntime.filesDir
    open val cacheDir: File get() = DesktopRuntime.cacheDir
    open val noBackupFilesDir: File get() = DesktopRuntime.filesDir
    open val dataDir: File get() = DesktopRuntime.dataDir
    open val externalCacheDir: File? get() = DesktopRuntime.cacheDir
    open fun getExternalFilesDir(type: String?): File? = (if (type == null) File(DesktopRuntime.dataDir, "external") else File(DesktopRuntime.dataDir, "external/$type")).apply { mkdirs() }
    open fun getDir(name: String, mode: Int): File = File(DesktopRuntime.dataDir, "app_$name").apply { mkdirs() }
    open fun getDatabasePath(name: String): File = File(DesktopRuntime.dataDir, "databases/$name").apply { parentFile.mkdirs() }
    open fun openFileOutput(name: String, mode: Int): FileOutputStream = FileOutputStream(File(filesDir, name), mode and MODE_APPEND != 0)
    open fun openFileInput(name: String): FileInputStream = FileInputStream(File(filesDir, name))
    open fun deleteFile(name: String): Boolean = File(filesDir, name).delete()
    open fun fileList(): Array<String> = filesDir.list() ?: emptyArray()
    open val contentResolver: ContentResolver get() = ContentResolver.instance
    open fun startActivity(intent: Intent) { com.athir.desktop.DesktopIntents.start(intent) }
    open fun startActivity(intent: Intent, options: Bundle?) = startActivity(intent)
    open fun sendBroadcast(intent: Intent) { com.athir.desktop.DesktopIntents.broadcast(intent) }
    open fun startService(intent: Intent): ComponentName? = null
    open fun registerReceiver(receiver: BroadcastReceiver?, filter: IntentFilter?): Intent? = null
    open fun registerReceiver(receiver: BroadcastReceiver?, filter: IntentFilter?, flags: Int): Intent? = null
    open fun unregisterReceiver(receiver: BroadcastReceiver?) {}
    open val packageName: String get() = DesktopRuntime.APP_ID
    open val packageManager: PackageManager get() = PackageManager.instance
    open fun checkSelfPermission(permission: String): Int = PackageManager.PERMISSION_GRANTED
    open fun checkCallingOrSelfPermission(permission: String): Int = PackageManager.PERMISSION_GRANTED
    open val applicationContext: Context get() = DesktopRuntime.appContext
    open val assets: AssetManager get() = AssetManager.instance
    open val mainLooper: Looper get() = Looper.getMainLooper()
    open val resources: android.content.res.Resources get() = android.content.res.Resources.instance
    open fun getString(resId: Int): String = ""
    open fun getColor(resId: Int): Int = 0
    open val theme: Any? get() = null
}

open class ContextWrapper(base: Context?) : Context() {
    private var mBase: Context? = base
    open val baseContext: Context? get() = mBase
    protected fun attachBaseContext(base: Context?) { mBase = base }
}

open class ComponentName(val packageName: String, val className: String) {
    constructor(context: Context, cls: Class<*>) : this(context.packageName, cls.name)
    fun flattenToString(): String = "$packageName/$className"
    override fun toString(): String = "ComponentInfo{$packageName/$className}"
    override fun equals(other: Any?) = other is ComponentName && other.packageName == packageName && other.className == className
    override fun hashCode() = packageName.hashCode() * 31 + className.hashCode()
}

class IntentFilter() {
    private val actions = ArrayList<String>()
    constructor(action: String) : this() { actions += action }
    fun addAction(action: String) { actions += action }
    fun hasAction(action: String) = action in actions
}

// ───────────────────────── SharedPreferences ─────────────────────────
interface SharedPreferences {
    fun getString(key: String, defValue: String?): String?
    fun getStringSet(key: String, defValues: Set<String>?): Set<String>?
    fun getInt(key: String, defValue: Int): Int
    fun getLong(key: String, defValue: Long): Long
    fun getFloat(key: String, defValue: Float): Float
    fun getBoolean(key: String, defValue: Boolean): Boolean
    fun contains(key: String): Boolean
    fun edit(): Editor
    val all: Map<String, *>
    fun registerOnSharedPreferenceChangeListener(listener: OnSharedPreferenceChangeListener)
    fun unregisterOnSharedPreferenceChangeListener(listener: OnSharedPreferenceChangeListener)

    fun interface OnSharedPreferenceChangeListener { fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences, key: String?) }

    interface Editor {
        fun putString(key: String, value: String?): Editor
        fun putStringSet(key: String, values: Set<String>?): Editor
        fun putInt(key: String, value: Int): Editor
        fun putLong(key: String, value: Long): Editor
        fun putFloat(key: String, value: Float): Editor
        fun putBoolean(key: String, value: Boolean): Editor
        fun remove(key: String): Editor
        fun clear(): Editor
        fun commit(): Boolean
        fun apply()
    }
}

// ───────────────────────── Intent ─────────────────────────
open class Intent() {
    @set:JvmName("assignAction") var action: String? = null
    @set:JvmName("assignData") var data: Uri? = null
    @set:JvmName("assignType") var type: String? = null
    var flags: Int = 0
    @set:JvmName("assignComponent") var component: ComponentName? = null
    @set:JvmName("assignPackage") var `package`: String? = null
    private val bundle = Bundle()
    private val categories = LinkedHashSet<String>()

    constructor(action: String?) : this() { this.action = action }
    constructor(action: String?, uri: Uri?) : this() { this.action = action; this.data = uri }
    constructor(packageContext: Context, cls: Class<*>) : this() { component = ComponentName(packageContext, cls) }
    constructor(action: String?, uri: Uri?, packageContext: Context, cls: Class<*>) : this() { this.action = action; data = uri; component = ComponentName(packageContext, cls) }
    constructor(o: Intent) : this() { action = o.action; data = o.data; type = o.type; flags = o.flags; component = o.component; `package` = o.`package`; bundle.putAll(o.bundle); categories += o.categories }

    val extras: Bundle? get() = if (bundle.isEmpty) null else Bundle(bundle)
    val dataString: String? get() = data?.toString()

    fun setAction(action: String?): Intent { this.action = action; return this }
    fun setData(data: Uri?): Intent { this.data = data; return this }
    fun setType(type: String?): Intent { this.type = type; return this }
    fun setDataAndType(data: Uri?, type: String?): Intent { this.data = data; this.type = type; return this }
    fun setPackage(packageName: String?): Intent { `package` = packageName; return this }
    fun setClass(packageContext: Context, cls: Class<*>): Intent { component = ComponentName(packageContext, cls); return this }
    fun setComponent(component: ComponentName?): Intent { this.component = component; return this }
    fun addFlags(flags: Int): Intent { this.flags = this.flags or flags; return this }
    fun addCategory(category: String): Intent { categories += category; return this }
    fun hasCategory(category: String) = category in categories

    fun putExtra(name: String, value: String?): Intent { bundle.putString(name, value); return this }
    fun putExtra(name: String, value: CharSequence?): Intent { bundle.putString(name, value?.toString()); return this }
    fun putExtra(name: String, value: Int): Intent { bundle.putInt(name, value); return this }
    fun putExtra(name: String, value: Long): Intent { bundle.putLong(name, value); return this }
    fun putExtra(name: String, value: Boolean): Intent { bundle.putBoolean(name, value); return this }
    fun putExtra(name: String, value: Double): Intent { bundle.putDouble(name, value); return this }
    fun putExtra(name: String, value: Float): Intent { bundle.putFloat(name, value); return this }
    fun putExtra(name: String, value: Bundle?): Intent { bundle.putBundle(name, value); return this }
    fun putExtra(name: String, value: Uri?): Intent { bundle.putAny(name, value); return this }
    fun putExtra(name: String, value: Array<String>?): Intent { bundle.putAny(name, value); return this }
    fun putExtra(name: String, value: IntArray?): Intent { bundle.putAny(name, value); return this }
    fun putExtra(name: String, value: LongArray?): Intent { bundle.putAny(name, value); return this }
    fun putStringArrayListExtra(name: String, value: ArrayList<String>?): Intent { bundle.putAny(name, value); return this }
    fun putParcelableArrayListExtra(name: String, value: ArrayList<*>?): Intent { bundle.putAny(name, value); return this }
    fun putExtras(extras: Bundle?): Intent { if (extras != null) bundle.putAll(extras); return this }
    fun putExtras(src: Intent): Intent { bundle.putAll(src.bundle); return this }
    fun replaceExtras(extras: Bundle?): Intent { bundle.clear(); if (extras != null) bundle.putAll(extras); return this }
    fun removeExtra(name: String) { bundle.remove(name) }
    fun hasExtra(name: String): Boolean = bundle.containsKey(name)

    fun getStringExtra(name: String): String? = bundle.getString(name)
    fun getCharSequenceExtra(name: String): CharSequence? = bundle.getString(name)
    fun getIntExtra(name: String, defaultValue: Int): Int = bundle.getInt(name, defaultValue)
    fun getLongExtra(name: String, defaultValue: Long): Long = bundle.getLong(name, defaultValue)
    fun getBooleanExtra(name: String, defaultValue: Boolean): Boolean = bundle.getBoolean(name, defaultValue)
    fun getDoubleExtra(name: String, defaultValue: Double): Double = bundle.getDouble(name, defaultValue)
    fun getFloatExtra(name: String, defaultValue: Float): Float = bundle.getFloat(name, defaultValue)
    fun getBundleExtra(name: String): Bundle? = bundle.getBundle(name)
    fun getStringArrayListExtra(name: String): ArrayList<String>? = @Suppress("UNCHECKED_CAST") (bundle.get(name) as? ArrayList<String>)
    fun getStringArrayExtra(name: String): Array<String>? = @Suppress("UNCHECKED_CAST") (bundle.get(name) as? Array<String>)
    @Suppress("UNCHECKED_CAST") fun <T> getParcelableExtra(name: String): T? = bundle.get(name) as? T
    @Suppress("UNCHECKED_CAST") fun <T> getParcelableExtra(name: String, clazz: Class<T>): T? = bundle.get(name) as? T

    override fun toString(): String = "Intent { act=$action dat=$data cmp=$component extras=${bundle.keySet()} }"

    companion object {
        const val ACTION_VIEW = "android.intent.action.VIEW"
        const val ACTION_SEND = "android.intent.action.SEND"
        const val ACTION_SEND_MULTIPLE = "android.intent.action.SEND_MULTIPLE"
        const val ACTION_MAIN = "android.intent.action.MAIN"
        const val ACTION_DIAL = "android.intent.action.DIAL"
        const val ACTION_SENDTO = "android.intent.action.SENDTO"
        const val ACTION_CHOOSER = "android.intent.action.CHOOSER"
        const val ACTION_BOOT_COMPLETED = "android.intent.action.BOOT_COMPLETED"
        const val ACTION_MY_PACKAGE_REPLACED = "android.intent.action.MY_PACKAGE_REPLACED"
        const val ACTION_OPEN_DOCUMENT = "android.intent.action.OPEN_DOCUMENT"
        const val ACTION_GET_CONTENT = "android.intent.action.GET_CONTENT"
        const val CATEGORY_LAUNCHER = "android.intent.category.LAUNCHER"
        const val CATEGORY_DEFAULT = "android.intent.category.DEFAULT"
        const val CATEGORY_BROWSABLE = "android.intent.category.BROWSABLE"
        const val CATEGORY_OPENABLE = "android.intent.category.OPENABLE"
        const val EXTRA_TEXT = "android.intent.extra.TEXT"
        const val EXTRA_SUBJECT = "android.intent.extra.SUBJECT"
        const val EXTRA_STREAM = "android.intent.extra.STREAM"
        const val EXTRA_TITLE = "android.intent.extra.TITLE"
        const val EXTRA_INTENT = "android.intent.extra.INTENT"
        const val EXTRA_EMAIL = "android.intent.extra.EMAIL"
        const val FLAG_ACTIVITY_NEW_TASK = 0x10000000
        const val FLAG_ACTIVITY_SINGLE_TOP = 0x20000000
        const val FLAG_ACTIVITY_CLEAR_TOP = 0x04000000
        const val FLAG_ACTIVITY_CLEAR_TASK = 0x00008000
        const val FLAG_ACTIVITY_NO_HISTORY = 0x40000000
        const val FLAG_GRANT_READ_URI_PERMISSION = 0x00000001
        const val FLAG_GRANT_WRITE_URI_PERMISSION = 0x00000002
        fun createChooser(target: Intent?, title: CharSequence?): Intent = Intent(ACTION_CHOOSER).also { if (target != null) it.bundle.putAny(EXTRA_INTENT, target); it.bundle.putString(EXTRA_TITLE, title?.toString()) }
    }
}

// ───────────────────────── ContentValues ─────────────────────────
class ContentValues() {
    private val map = LinkedHashMap<String, Any?>()
    constructor(size: Int) : this()
    fun put(key: String, value: String?) { map[key] = value }
    fun put(key: String, value: Int?) { map[key] = value }
    fun put(key: String, value: Long?) { map[key] = value }
    fun put(key: String, value: Boolean?) { map[key] = value }
    fun put(key: String, value: Double?) { map[key] = value }
    fun put(key: String, value: Float?) { map[key] = value }
    fun put(key: String, value: ByteArray?) { map[key] = value }
    fun putNull(key: String) { map[key] = null }
    fun get(key: String): Any? = map[key]
    fun getAsString(key: String): String? = map[key]?.toString()
    fun getAsInteger(key: String): Int? = (map[key] as? Number)?.toInt() ?: map[key]?.toString()?.toIntOrNull()
    fun getAsLong(key: String): Long? = (map[key] as? Number)?.toLong() ?: map[key]?.toString()?.toLongOrNull()
    fun containsKey(key: String) = map.containsKey(key)
    fun remove(key: String) { map.remove(key) }
    fun clear() = map.clear()
    fun size() = map.size
    fun keySet(): Set<String> = map.keys
}

// ───────────────────────── ContentResolver ─────────────────────────
/** يحوّل مسارات «MediaStore» إلى ملفات حقيقية في مجلدات المستخدم (التنزيلات/الصور). */
open class ContentResolver {
    companion object {
        val instance = ContentResolver()
        const val SCHEME_FILE = "file"
        const val SCHEME_CONTENT = "content"
    }

    private fun fileOf(uri: Uri): File? = when (uri.scheme) {
        "file" -> runCatching { File(java.net.URI(uri.toString())) }.getOrNull() ?: uri.path?.let { File(it.removePrefix("/").takeIf { p -> p.length > 1 && p[1] == ':' } ?: it) }
        null -> uri.toString().takeIf { it.isNotBlank() }?.let(::File)
        else -> null
    }

    open fun openInputStream(uri: Uri): InputStream? {
        fileOf(uri)?.let { return if (it.exists()) FileInputStream(it) else throw java.io.FileNotFoundException(it.path) }
        if (uri.scheme == "http" || uri.scheme == "https") return java.net.URL(uri.toString()).openStream()
        throw java.io.FileNotFoundException(uri.toString())
    }

    open fun openOutputStream(uri: Uri): OutputStream? = openOutputStream(uri, "w")
    open fun openOutputStream(uri: Uri, mode: String): OutputStream? {
        val f = fileOf(uri) ?: throw java.io.FileNotFoundException(uri.toString())
        f.parentFile?.mkdirs()
        return FileOutputStream(f, mode.contains('a'))
    }

    open fun openFileDescriptor(uri: Uri, mode: String): ParcelFileDescriptor? {
        val f = fileOf(uri) ?: return null
        if (mode.startsWith("r") && !mode.contains('w') && !f.exists()) throw java.io.FileNotFoundException(f.path)
        return ParcelFileDescriptor.open(f, if (mode.contains('w')) ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE else ParcelFileDescriptor.MODE_READ_ONLY)
    }

    open fun getType(uri: Uri): String? {
        val name = (fileOf(uri)?.name ?: uri.lastPathSegment ?: return null).lowercase()
        return when {
            name.endsWith(".jpg") || name.endsWith(".jpeg") -> "image/jpeg"
            name.endsWith(".png") -> "image/png"
            name.endsWith(".webp") -> "image/webp"
            name.endsWith(".gif") -> "image/gif"
            name.endsWith(".bmp") -> "image/bmp"
            name.endsWith(".heic") -> "image/heic"
            name.endsWith(".pdf") -> "application/pdf"
            name.endsWith(".csv") -> "text/csv"
            name.endsWith(".json") -> "application/json"
            name.endsWith(".txt") -> "text/plain"
            name.endsWith(".zip") -> "application/zip"
            name.endsWith(".msi") -> "application/x-msi"
            else -> "application/octet-stream"
        }
    }

    /** إنشاء ملف جديد في التنزيلات أو الصور (بديل MediaStore). */
    open fun insert(uri: Uri, values: ContentValues?): Uri? {
        val name = values?.getAsString("_display_name")?.takeIf { it.isNotBlank() } ?: "file-${System.currentTimeMillis()}"
        val rel = values?.getAsString("relative_path").orEmpty().trim('/')
        val images = uri.toString().contains("images")
        val root = when {
            rel.startsWith("Download", true) -> DesktopRuntime.downloadsDir
            rel.startsWith("Pictures", true) || rel.startsWith("DCIM", true) -> DesktopRuntime.picturesDir
            images -> DesktopRuntime.picturesDir
            else -> DesktopRuntime.downloadsDir
        }
        val sub = rel.substringAfter('/', "").trim('/')
        val dir = if (sub.isBlank()) (if (images && rel.isBlank()) File(root, "النظام المتكامل") else root) else File(root, sub)
        dir.mkdirs()
        var target = File(dir, name)
        if (target.exists()) {
            val base = name.substringBeforeLast('.'); val ext = name.substringAfterLast('.', "")
            var n = 1
            while (target.exists()) { target = File(dir, if (ext.isEmpty()) "$base ($n)" else "$base ($n).$ext"); n++ }
        }
        target.createNewFile()
        return Uri.fromFile(target)
    }

    open fun update(uri: Uri, values: ContentValues?, where: String?, selectionArgs: Array<String>?): Int = if (fileOf(uri)?.exists() == true) 1 else 0
    open fun delete(uri: Uri, where: String?, selectionArgs: Array<String>?): Int = if (fileOf(uri)?.delete() == true) 1 else 0

    open fun query(uri: Uri, projection: Array<String>?, selection: String?, selectionArgs: Array<String>?, sortOrder: String?): Cursor? {
        val f = fileOf(uri) ?: return null
        val c = MatrixCursor(arrayOf("_display_name", "_size", "mime_type"))
        if (f.exists()) c.addRow(arrayOf(f.name, f.length(), getType(uri)))
        return c
    }

    open fun takePersistableUriPermission(uri: Uri, modeFlags: Int) {}
    open fun releasePersistableUriPermission(uri: Uri, modeFlags: Int) {}
}

// ───────────────────────── Clipboard ─────────────────────────
class ClipData(val description: CharSequence?, private val text: CharSequence?) {
    class Item(val text: CharSequence?) { fun coerceToText(context: Context?): CharSequence = text ?: "" }
    val itemCount: Int get() = 1
    fun getItemAt(index: Int): Item = Item(text)
    companion object {
        fun newPlainText(label: CharSequence?, text: CharSequence?): ClipData = ClipData(label, text)
        fun newRawUri(label: CharSequence?, uri: Uri?): ClipData = ClipData(label, uri?.toString())
    }
}

open class ClipboardManager {
    fun setPrimaryClip(clip: ClipData) { DesktopRuntime.copyToClipboard(clip.getItemAt(0).text?.toString().orEmpty()) }
    val primaryClip: ClipData?
        get() = runCatching {
            val t = java.awt.Toolkit.getDefaultToolkit().systemClipboard.getData(java.awt.datatransfer.DataFlavor.stringFlavor) as? String
            t?.let { ClipData("text", it) }
        }.getOrNull()
    fun hasPrimaryClip(): Boolean = primaryClip != null
    fun clearPrimaryClip() { DesktopRuntime.copyToClipboard("") }
}

// ───────────────────────── BroadcastReceiver ─────────────────────────
abstract class BroadcastReceiver {
    abstract fun onReceive(context: Context, intent: Intent)
    class PendingResult { fun finish() {} }
    fun goAsync(): PendingResult = PendingResult()
}
