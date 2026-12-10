package com.athir.desktop

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * بديل SharedPreferences: ملف JSON لكل مجموعة إعدادات داخل %APPDATA%\AthirSystem\shared_prefs.
 * المجموعة المشفّرة (جلسة الدخول) تُحفظ مشفّرة بحماية ويندوز DPAPI لحساب المستخدم الحالي.
 */
object DesktopPrefs {
    private val cache = ConcurrentHashMap<String, Store>()
    fun get(name: String, encrypted: Boolean): SharedPreferences = cache.getOrPut(name + if (encrypted) "#enc" else "") { Store(name, encrypted) }

    private fun protect(data: ByteArray): ByteArray = runCatching { com.sun.jna.platform.win32.Crypt32Util.cryptProtectData(data) }.getOrElse { data }
    private fun unprotect(data: ByteArray): ByteArray = runCatching { com.sun.jna.platform.win32.Crypt32Util.cryptUnprotectData(data) }.getOrElse { data }

    class Store(private val name: String, private val encrypted: Boolean) : SharedPreferences {
        private val file = File(DesktopRuntime.prefsDir, if (encrypted) "$name.dat" else "$name.json")
        private val map: MutableMap<String, Any?> = java.util.Collections.synchronizedMap(LinkedHashMap())
        private val listeners = java.util.concurrent.CopyOnWriteArrayList<SharedPreferences.OnSharedPreferenceChangeListener>()
        init { load() }

        private fun load() {
            if (!file.exists()) return
            runCatching {
                val raw = file.readBytes()
                val text = String(if (encrypted) unprotect(raw) else raw, Charsets.UTF_8)
                val json = JSONObject(text)
                for (k in json.keys()) {
                    val o = json.getJSONObject(k)
                    map[k] = when (o.getString("t")) {
                        "s" -> o.getString("v")
                        "i" -> o.getInt("v")
                        "l" -> o.getLong("v")
                        "f" -> o.getDouble("v").toFloat()
                        "b" -> o.getBoolean("v")
                        "set" -> o.getJSONArray("v").let { a -> (0 until a.length()).map { a.getString(it) }.toSet() }
                        else -> null
                    }
                }
            }.onFailure { System.err.println("prefs $name: ${it.message}") }
        }

        @Synchronized private fun save() {
            val json = JSONObject()
            synchronized(map) {
                map.forEach { (k, v) ->
                    val o = JSONObject()
                    when (v) {
                        is String -> o.put("t", "s").put("v", v)
                        is Int -> o.put("t", "i").put("v", v)
                        is Long -> o.put("t", "l").put("v", v)
                        is Float -> o.put("t", "f").put("v", v.toDouble())
                        is Boolean -> o.put("t", "b").put("v", v)
                        is Set<*> -> o.put("t", "set").put("v", JSONArray(v.map { it.toString() }))
                        else -> return@forEach
                    }
                    json.put(k, o)
                }
            }
            val bytes = json.toString().toByteArray(Charsets.UTF_8)
            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeBytes(if (encrypted) protect(bytes) else bytes)
            if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
        }

        override fun getString(key: String, defValue: String?): String? = map[key] as? String ?: defValue
        @Suppress("UNCHECKED_CAST") override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? = (map[key] as? Set<String>)?.toSet() ?: defValues
        override fun getInt(key: String, defValue: Int): Int = (map[key] as? Number)?.toInt() ?: defValue
        override fun getLong(key: String, defValue: Long): Long = (map[key] as? Number)?.toLong() ?: defValue
        override fun getFloat(key: String, defValue: Float): Float = (map[key] as? Number)?.toFloat() ?: defValue
        override fun getBoolean(key: String, defValue: Boolean): Boolean = map[key] as? Boolean ?: defValue
        override fun contains(key: String): Boolean = map.containsKey(key)
        override val all: Map<String, *> get() = synchronized(map) { LinkedHashMap(map) }
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) { listeners.addIfAbsent(listener) }
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) { listeners.remove(listener) }

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val changes = LinkedHashMap<String, Any?>()
            private val removed = LinkedHashSet<String>()
            private var clear = false
            override fun putString(key: String, value: String?) = apply { if (value == null) remove(key) else { changes[key] = value; removed -= key } }
            override fun putStringSet(key: String, values: Set<String>?) = apply { if (values == null) remove(key) else { changes[key] = values.toSet(); removed -= key } }
            override fun putInt(key: String, value: Int) = apply { changes[key] = value; removed -= key }
            override fun putLong(key: String, value: Long) = apply { changes[key] = value; removed -= key }
            override fun putFloat(key: String, value: Float) = apply { changes[key] = value; removed -= key }
            override fun putBoolean(key: String, value: Boolean) = apply { changes[key] = value; removed -= key }
            override fun remove(key: String) = apply { removed += key; changes.remove(key) }
            override fun clear() = apply { clear = true }
            override fun commit(): Boolean {
                val changedKeys = LinkedHashSet<String>()
                synchronized(map) {
                    if (clear) { changedKeys += map.keys; map.clear() }
                    removed.forEach { if (map.remove(it) != null || clear) changedKeys += it }
                    changes.forEach { (k, v) -> if (map[k] != v) changedKeys += k; map[k] = v }
                }
                val ok = runCatching { save() }.isSuccess
                if (changedKeys.isNotEmpty() && listeners.isNotEmpty()) DesktopRuntime.onMain { changedKeys.forEach { k -> listeners.forEach { it.onSharedPreferenceChanged(this@Store, k) } } }
                return ok
            }
            override fun apply() { commit() }
        }
    }
}
