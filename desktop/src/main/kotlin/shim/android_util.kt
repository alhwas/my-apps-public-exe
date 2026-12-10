@file:Suppress("unused", "UNUSED_PARAMETER")
package android.util

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

open class LruCache<K : Any, V : Any>(private var maxSize: Int) {
    private val map = LinkedHashMap<K, V>(0, 0.75f, true)
    private var size = 0
    protected open fun sizeOf(key: K, value: V): Int = 1
    protected open fun entryRemoved(evicted: Boolean, key: K, oldValue: V, newValue: V?) {}
    protected open fun create(key: K): V? = null
    @Synchronized fun get(key: K): V? = map[key] ?: create(key)?.also { put(key, it) }
    @Synchronized fun put(key: K, value: V): V? {
        size += sizeOf(key, value)
        val previous = map.put(key, value)
        if (previous != null) { size -= sizeOf(key, previous); entryRemoved(false, key, previous, value) }
        trimToSize(maxSize)
        return previous
    }
    @Synchronized fun remove(key: K): V? = map.remove(key)?.also { size -= sizeOf(key, it); entryRemoved(false, key, it, null) }
    @Synchronized fun trimToSize(max: Int) {
        val it = map.entries.iterator()
        while (size > max && it.hasNext()) { val e = it.next(); it.remove(); size -= sizeOf(e.key, e.value); entryRemoved(true, e.key, e.value, null) }
    }
    @Synchronized fun evictAll() = trimToSize(-1)
    @Synchronized fun size(): Int = size
    @Synchronized fun maxSize(): Int = maxSize
    @Synchronized fun resize(max: Int) { maxSize = max; trimToSize(max) }
    @Synchronized fun snapshot(): Map<K, V> = LinkedHashMap(map)
}

/** كتابة آمنة: تُكتب نسخة مؤقتة ثم تُستبدل بالأصل دفعة واحدة. */
class AtomicFile(val baseFile: File) {
    private val newFile = File(baseFile.path + ".new")
    private val legacyBackup = File(baseFile.path + ".bak")
    fun startWrite(): FileOutputStream { baseFile.parentFile?.mkdirs(); return FileOutputStream(newFile) }
    fun finishWrite(str: FileOutputStream?) {
        if (str == null) return
        runCatching { str.fd.sync() }; runCatching { str.close() }
        runCatching { java.nio.file.Files.move(newFile.toPath(), baseFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE) }
            .onFailure { runCatching { java.nio.file.Files.move(newFile.toPath(), baseFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING) } }
    }
    fun failWrite(str: FileOutputStream?) { runCatching { str?.close() }; newFile.delete() }
    fun openRead(): FileInputStream { if (legacyBackup.exists() && !baseFile.exists()) legacyBackup.renameTo(baseFile); return FileInputStream(baseFile) }
    fun readFully(): ByteArray = openRead().use { it.readBytes() }
    fun delete() { baseFile.delete(); newFile.delete(); legacyBackup.delete() }
    fun exists(): Boolean = baseFile.exists()
    fun getLastModifiedTime(): Long = baseFile.lastModified()
}

class Size(private val w: Int, private val h: Int) {
    val width: Int get() = w
    val height: Int get() = h
    override fun toString() = "${w}x$h"
    override fun equals(other: Any?) = other is Size && other.w == w && other.h == h
    override fun hashCode() = w * 31 + h
}
class SizeF(val width: Float, val height: Float)

object Log {
    const val VERBOSE = 2; const val DEBUG = 3; const val INFO = 4; const val WARN = 5; const val ERROR = 6
    @JvmStatic fun d(tag: String?, msg: String): Int { println("D/$tag: $msg"); return 0 }
    @JvmStatic fun d(tag: String?, msg: String?, tr: Throwable?): Int = d(tag, msg.orEmpty())
    @JvmStatic fun i(tag: String?, msg: String): Int { println("I/$tag: $msg"); return 0 }
    @JvmStatic fun v(tag: String?, msg: String): Int = 0
    @JvmStatic fun w(tag: String?, msg: String): Int { System.err.println("W/$tag: $msg"); return 0 }
    @JvmStatic fun w(tag: String?, msg: String?, tr: Throwable?): Int { System.err.println("W/$tag: $msg"); tr?.printStackTrace(); return 0 }
    @JvmStatic fun w(tag: String?, tr: Throwable?): Int { tr?.printStackTrace(); return 0 }
    @JvmStatic fun e(tag: String?, msg: String): Int { System.err.println("E/$tag: $msg"); return 0 }
    @JvmStatic fun e(tag: String?, msg: String?, tr: Throwable?): Int { System.err.println("E/$tag: $msg"); tr?.printStackTrace(); return 0 }
    @JvmStatic fun getStackTraceString(tr: Throwable?): String = tr?.stackTraceToString().orEmpty()
    @JvmStatic fun isLoggable(tag: String?, level: Int): Boolean = false
}

class TypedValue { companion object { const val COMPLEX_UNIT_DIP = 1; const val COMPLEX_UNIT_SP = 2; fun applyDimension(unit: Int, value: Float, metrics: android.content.res.DisplayMetrics?): Float = value } }
