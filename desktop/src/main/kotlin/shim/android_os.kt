@file:Suppress("unused", "UNUSED_PARAMETER")
package android.os

import com.athir.desktop.DesktopRuntime
import java.io.Closeable
import java.io.File
import java.io.FileDescriptor
import java.io.RandomAccessFile
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import javax.swing.SwingUtilities

object Build {
    object VERSION {
        @JvmField val SDK_INT: Int = 34
        @JvmField val RELEASE: String = "14"
        @JvmField val CODENAME: String = "REL"
        @JvmField val INCREMENTAL: String = "windows"
    }
    object VERSION_CODES {
        const val LOLLIPOP = 21; const val M = 23; const val N = 24; const val N_MR1 = 25; const val O = 26; const val O_MR1 = 27
        const val P = 28; const val Q = 29; const val R = 30; const val S = 31; const val S_V2 = 32; const val TIRAMISU = 33
        const val UPSIDE_DOWN_CAKE = 34; const val VANILLA_ICE_CREAM = 35
    }
    @JvmField val MODEL: String = "Windows PC"
    @JvmField val MANUFACTURER: String = System.getProperty("os.name") ?: "Windows"
    @JvmField val BRAND: String = "Windows"
    @JvmField val DEVICE: String = runCatching { java.net.InetAddress.getLocalHost().hostName }.getOrDefault("PC")
    @JvmField val PRODUCT: String = "desktop"
    @JvmField val HARDWARE: String = System.getProperty("os.arch") ?: "x64"
    @JvmField val FINGERPRINT: String = "windows/desktop"
    @JvmField val ID: String = "desktop"
    @JvmField val SUPPORTED_ABIS: Array<String> = arrayOf("x86_64")
}

object SystemClock {
    private val start = System.nanoTime()
    fun elapsedRealtime(): Long = (System.nanoTime() - start) / 1_000_000L + 60_000L
    fun elapsedRealtimeNanos(): Long = System.nanoTime() - start
    fun uptimeMillis(): Long = elapsedRealtime()
    fun currentThreadTimeMillis(): Long = System.currentTimeMillis()
    fun sleep(ms: Long) { try { Thread.sleep(ms) } catch (_: InterruptedException) {} }
}

open class Bundle() {
    private val map = LinkedHashMap<String, Any?>()
    constructor(other: Bundle?) : this() { if (other != null) map.putAll(other.map) }
    constructor(capacity: Int) : this()
    val isEmpty: Boolean get() = map.isEmpty()
    fun size(): Int = map.size
    fun keySet(): Set<String> = map.keys
    fun containsKey(key: String?): Boolean = map.containsKey(key)
    fun remove(key: String?) { map.remove(key) }
    fun clear() = map.clear()
    fun putAll(other: Bundle) { map.putAll(other.map) }
    fun get(key: String?): Any? = map[key]
    fun putAny(key: String?, value: Any?) { if (key != null) map[key] = value }
    fun putString(key: String?, value: String?) = putAny(key, value)
    fun putCharSequence(key: String?, value: CharSequence?) = putAny(key, value?.toString())
    fun putInt(key: String?, value: Int) = putAny(key, value)
    fun putLong(key: String?, value: Long) = putAny(key, value)
    fun putBoolean(key: String?, value: Boolean) = putAny(key, value)
    fun putDouble(key: String?, value: Double) = putAny(key, value)
    fun putFloat(key: String?, value: Float) = putAny(key, value)
    fun putBundle(key: String?, value: Bundle?) = putAny(key, value)
    fun putStringArray(key: String?, value: Array<String>?) = putAny(key, value)
    fun putStringArrayList(key: String?, value: ArrayList<String>?) = putAny(key, value)
    fun putSerializable(key: String?, value: java.io.Serializable?) = putAny(key, value)
    fun getString(key: String?): String? = map[key]?.toString()
    fun getString(key: String?, defaultValue: String): String = map[key]?.toString() ?: defaultValue
    fun getCharSequence(key: String?): CharSequence? = map[key]?.toString()
    fun getInt(key: String?): Int = getInt(key, 0)
    fun getInt(key: String?, defaultValue: Int): Int = (map[key] as? Number)?.toInt() ?: map[key]?.toString()?.toIntOrNull() ?: defaultValue
    fun getLong(key: String?): Long = getLong(key, 0L)
    fun getLong(key: String?, defaultValue: Long): Long = (map[key] as? Number)?.toLong() ?: map[key]?.toString()?.toLongOrNull() ?: defaultValue
    fun getBoolean(key: String?): Boolean = getBoolean(key, false)
    fun getBoolean(key: String?, defaultValue: Boolean): Boolean = (map[key] as? Boolean) ?: map[key]?.toString()?.toBooleanStrictOrNull() ?: defaultValue
    fun getDouble(key: String?): Double = getDouble(key, 0.0)
    fun getDouble(key: String?, defaultValue: Double): Double = (map[key] as? Number)?.toDouble() ?: defaultValue
    fun getFloat(key: String?): Float = getFloat(key, 0f)
    fun getFloat(key: String?, defaultValue: Float): Float = (map[key] as? Number)?.toFloat() ?: defaultValue
    fun getBundle(key: String?): Bundle? = map[key] as? Bundle
    @Suppress("UNCHECKED_CAST") fun getStringArray(key: String?): Array<String>? = map[key] as? Array<String>
    @Suppress("UNCHECKED_CAST") fun getStringArrayList(key: String?): ArrayList<String>? = map[key] as? ArrayList<String>
    override fun toString(): String = "Bundle$map"
}

/** حلقة الخيط الرئيسي = خيط واجهة Swing/Compose. */
class Looper private constructor(val thread: Thread?) {
    val isCurrentThread: Boolean get() = if (this === main) SwingUtilities.isEventDispatchThread() else Thread.currentThread() === thread
    fun quit() {}
    fun quitSafely() {}
    companion object {
        private val main = Looper(null)
        private val local = ThreadLocal<Looper?>()
        @JvmStatic fun getMainLooper(): Looper = main
        @JvmStatic fun myLooper(): Looper? = if (SwingUtilities.isEventDispatchThread()) main else local.get()
        @JvmStatic fun prepare() { if (local.get() == null) local.set(Looper(Thread.currentThread())) }
        @JvmStatic fun loop() {}
    }
}

open class Handler(val looper: Looper) {
    constructor() : this(Looper.myLooper() ?: Looper.getMainLooper())
    constructor(looper: Looper, callback: Callback?) : this(looper)
    fun interface Callback { fun handleMessage(msg: Message): Boolean }

    private val pending = ConcurrentHashMap<Runnable, MutableList<Any>>()
    private val isMain get() = looper === Looper.getMainLooper()

    private fun track(r: Runnable, token: Any) { pending.getOrPut(r) { java.util.Collections.synchronizedList(ArrayList()) }.add(token) }
    private fun untrack(r: Runnable, token: Any) { pending[r]?.let { l -> l.remove(token); if (l.isEmpty()) pending.remove(r) } }

    fun post(r: Runnable): Boolean = postDelayed(r, 0L)
    fun postDelayed(r: Runnable, delayMillis: Long): Boolean {
        if (isMain) {
            val timer = javax.swing.Timer(delayMillis.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(), null)
            timer.isRepeats = false
            timer.addActionListener { untrack(r, timer); runCatching { r.run() }.onFailure { it.printStackTrace() } }
            track(r, timer); timer.start()
        } else {
            lateinit var future: ScheduledFuture<*>
            future = background.schedule({ untrack(r, future); runCatching { r.run() }.onFailure { it.printStackTrace() } }, delayMillis.coerceAtLeast(0L), TimeUnit.MILLISECONDS)
            track(r, future)
        }
        return true
    }
    fun postDelayed(r: Runnable, token: Any?, delayMillis: Long): Boolean = postDelayed(r, delayMillis)
    fun postAtFrontOfQueue(r: Runnable): Boolean = post(r)
    fun postAtTime(r: Runnable, uptimeMillis: Long): Boolean = postDelayed(r, (uptimeMillis - SystemClock.uptimeMillis()).coerceAtLeast(0L))
    fun removeCallbacks(r: Runnable) {
        pending.remove(r)?.toList()?.forEach { t -> when (t) { is javax.swing.Timer -> t.stop(); is ScheduledFuture<*> -> t.cancel(false) } }
    }
    fun removeCallbacks(r: Runnable, token: Any?) = removeCallbacks(r)
    fun removeCallbacksAndMessages(token: Any?) { pending.keys.toList().forEach { removeCallbacks(it) } }
    fun hasCallbacks(r: Runnable): Boolean = pending.containsKey(r)
    fun sendEmptyMessage(what: Int): Boolean = true
    fun sendEmptyMessageDelayed(what: Int, delayMillis: Long): Boolean = true
    fun removeMessages(what: Int) {}

    companion object {
        private val background = Executors.newScheduledThreadPool(2) { r -> Thread(r, "handler-bg").apply { isDaemon = true } }
        @JvmStatic fun createAsync(looper: Looper): Handler = Handler(looper)
    }
}

class Message { @JvmField var what: Int = 0; @JvmField var arg1: Int = 0; @JvmField var arg2: Int = 0; @JvmField var obj: Any? = null }

object Environment {
    const val DIRECTORY_DOWNLOADS = "Download"
    const val DIRECTORY_PICTURES = "Pictures"
    const val DIRECTORY_DOCUMENTS = "Documents"
    const val DIRECTORY_DCIM = "DCIM"
    const val DIRECTORY_MUSIC = "Music"
    const val MEDIA_MOUNTED = "mounted"
    @JvmStatic fun getExternalStoragePublicDirectory(type: String?): java.io.File = when (type) {
        DIRECTORY_PICTURES, DIRECTORY_DCIM -> DesktopRuntime.picturesDir
        DIRECTORY_DOCUMENTS -> java.io.File(System.getProperty("user.home"), "Documents")
        else -> DesktopRuntime.downloadsDir
    }
    @JvmStatic fun getExternalStorageDirectory(): java.io.File = java.io.File(System.getProperty("user.home"))
    @JvmStatic fun getExternalStorageState(): String = MEDIA_MOUNTED
    @JvmStatic fun isExternalStorageLegacy(): Boolean = false
}

class ParcelFileDescriptor private constructor(val file: File, private val raf: RandomAccessFile) : Closeable {
    val fileDescriptor: FileDescriptor get() = raf.fd
    val statSize: Long get() = runCatching { raf.length() }.getOrDefault(-1L)
    fun getFd(): Int = -1
    fun detachFd(): Int = -1
    fun checkError() {}
    override fun close() { runCatching { raf.close() } }
    companion object {
        const val MODE_READ_ONLY = 0x10000000
        const val MODE_WRITE_ONLY = 0x20000000
        const val MODE_READ_WRITE = 0x30000000
        const val MODE_CREATE = 0x08000000
        const val MODE_TRUNCATE = 0x04000000
        const val MODE_APPEND = 0x02000000
        @JvmStatic fun open(file: File, mode: Int): ParcelFileDescriptor {
            val write = mode and MODE_WRITE_ONLY != 0
            if (write) file.parentFile?.mkdirs()
            val raf = RandomAccessFile(file, if (write) "rw" else "r")
            if (write && mode and MODE_TRUNCATE != 0) raf.setLength(0)
            return ParcelFileDescriptor(file, raf)
        }
    }
}

class CancellationSignal {
    fun interface OnCancelListener { fun onCancel() }
    @Volatile var isCanceled: Boolean = false; private set
    private var listener: OnCancelListener? = null
    fun cancel() { if (!isCanceled) { isCanceled = true; listener?.onCancel() } }
    fun setOnCancelListener(l: OnCancelListener?) { listener = l; if (isCanceled) l?.onCancel() }
    fun throwIfCanceled() { if (isCanceled) throw OperationCanceledException() }
}
class OperationCanceledException : RuntimeException()

/** لا يوجد اهتزاز في الكمبيوتر: كل الأوامر تُتجاهل بأمان. */
open class Vibrator {
    open fun hasVibrator(): Boolean = false
    open fun hasAmplitudeControl(): Boolean = false
    open fun vibrate(effect: VibrationEffect) {}
    open fun vibrate(effect: VibrationEffect, attrs: Any?) {}
    open fun vibrate(milliseconds: Long) {}
    open fun vibrate(pattern: LongArray, repeat: Int) {}
    open fun cancel() {}
}
open class VibratorManager { open val defaultVibrator: Vibrator = Vibrator(); fun getVibratorIds(): IntArray = IntArray(0) }
class VibrationEffect private constructor() {
    companion object {
        const val DEFAULT_AMPLITUDE = -1
        const val EFFECT_CLICK = 0; const val EFFECT_DOUBLE_CLICK = 1; const val EFFECT_TICK = 2; const val EFFECT_HEAVY_CLICK = 5
        @JvmStatic fun createOneShot(milliseconds: Long, amplitude: Int): VibrationEffect = VibrationEffect()
        @JvmStatic fun createWaveform(timings: LongArray, repeat: Int): VibrationEffect = VibrationEffect()
        @JvmStatic fun createWaveform(timings: LongArray, amplitudes: IntArray, repeat: Int): VibrationEffect = VibrationEffect()
        @JvmStatic fun createPredefined(effectId: Int): VibrationEffect = VibrationEffect()
    }
}

class PowerManager { fun isIgnoringBatteryOptimizations(pkg: String): Boolean = true; val isInteractive: Boolean get() = true; val isPowerSaveMode: Boolean get() = false }
interface Parcelable
