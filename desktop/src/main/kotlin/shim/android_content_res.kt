@file:Suppress("unused", "UNUSED_PARAMETER")
package android.content.res

import java.io.InputStream

/** ملفات assets (الخطوط) تُقرأ من موارد البرنامج؛ الفهرس يُكتب أثناء البناء في assets/.index. */
open class AssetManager {
    companion object { val instance = AssetManager() }
    private val index: List<String> by lazy {
        AssetManager::class.java.getResourceAsStream("/assets/.index")?.bufferedReader(Charsets.UTF_8)?.readLines()?.filter { it.isNotBlank() } ?: emptyList()
    }
    fun list(path: String): Array<String>? {
        val p = path.trim('/')
        val prefix = if (p.isEmpty()) "" else "$p/"
        return index.filter { it.startsWith(prefix) }.map { it.removePrefix(prefix).substringBefore('/') }.distinct().toTypedArray()
    }
    fun open(fileName: String): InputStream = AssetManager::class.java.getResourceAsStream("/assets/" + fileName.trim('/'))
        ?: throw java.io.FileNotFoundException(fileName)
    fun open(fileName: String, accessMode: Int): InputStream = open(fileName)
    fun close() {}
}

class Configuration {
    @JvmField var screenWidthDp: Int = 1280
    @JvmField var screenHeightDp: Int = 860
    @JvmField var smallestScreenWidthDp: Int = 860
    @JvmField var orientation: Int = ORIENTATION_LANDSCAPE
    @JvmField var fontScale: Float = 1f
    @JvmField var densityDpi: Int = 160
    @JvmField var uiMode: Int = UI_MODE_NIGHT_NO or UI_MODE_TYPE_NORMAL
    @JvmField var keyboard: Int = 2
    fun isNightModeActive(): Boolean = uiMode and UI_MODE_NIGHT_MASK == UI_MODE_NIGHT_YES
    companion object {
        const val ORIENTATION_PORTRAIT = 1
        const val ORIENTATION_LANDSCAPE = 2
        const val UI_MODE_NIGHT_MASK = 0x30
        const val UI_MODE_NIGHT_NO = 0x10
        const val UI_MODE_NIGHT_YES = 0x20
        const val UI_MODE_TYPE_NORMAL = 1
    }
}

class DisplayMetrics { @JvmField var density: Float = 1f; @JvmField var widthPixels: Int = 1280; @JvmField var heightPixels: Int = 860; @JvmField var densityDpi: Int = 160; @JvmField var scaledDensity: Float = 1f }

open class Resources {
    companion object { val instance = Resources(); fun getSystem(): Resources = instance }
    val displayMetrics: DisplayMetrics = DisplayMetrics()
    val configuration: Configuration = Configuration()
    fun getString(id: Int): String = ""
    fun getColor(id: Int): Int = 0
    fun getDimension(id: Int): Float = 0f
    fun openRawResource(id: Int): InputStream = com.athir.desktop.DesktopRuntime.resourcePath(id)?.let { Resources::class.java.getResourceAsStream(it) }
        ?: throw java.io.FileNotFoundException("res $id")
}
