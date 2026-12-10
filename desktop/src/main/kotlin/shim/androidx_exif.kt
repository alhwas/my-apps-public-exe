@file:Suppress("unused")
package androidx.exifinterface.media

import java.io.File
import java.io.InputStream

/** قارئ اتجاه الصورة من بيانات EXIF داخل ملفات JPEG (بدون مكتبات خارجية). */
class ExifInterface {
    private val orientation: Int?
    constructor(path: String) { orientation = runCatching { Companion.readOrientation(File(path).readBytes()) }.getOrNull() }
    constructor(stream: InputStream) { orientation = runCatching { Companion.readOrientation(stream.readBytes()) }.getOrNull() }
    constructor(file: File) { orientation = runCatching { Companion.readOrientation(file.readBytes()) }.getOrNull() }

    fun getAttributeInt(tag: String, defaultValue: Int): Int = if (tag == TAG_ORIENTATION) orientation ?: defaultValue else defaultValue
    fun getAttribute(tag: String): String? = if (tag == TAG_ORIENTATION) orientation?.toString() else null
    val rotationDegrees: Int get() = degreesOf(orientation ?: ORIENTATION_NORMAL)

    companion object {
        const val TAG_ORIENTATION = "Orientation"
        const val ORIENTATION_UNDEFINED = 0
        const val ORIENTATION_NORMAL = 1
        const val ORIENTATION_FLIP_HORIZONTAL = 2
        const val ORIENTATION_ROTATE_180 = 3
        const val ORIENTATION_FLIP_VERTICAL = 4
        const val ORIENTATION_TRANSPOSE = 5
        const val ORIENTATION_ROTATE_90 = 6
        const val ORIENTATION_TRANSVERSE = 7
        const val ORIENTATION_ROTATE_270 = 8

        fun degreesOf(o: Int): Int = when (o) { ORIENTATION_ROTATE_90, ORIENTATION_TRANSPOSE -> 90; ORIENTATION_ROTATE_180 -> 180; ORIENTATION_ROTATE_270, ORIENTATION_TRANSVERSE -> 270; else -> 0 }
        fun orientationDegrees(bytes: ByteArray): Int = degreesOf(readOrientation(bytes) ?: ORIENTATION_NORMAL)

        /** يبحث عن مقطع APP1/Exif ثم وسم 0x0112. */
        fun readOrientation(b: ByteArray): Int? {
            if (b.size < 4 || (b[0].toInt() and 0xFF) != 0xFF || (b[1].toInt() and 0xFF) != 0xD8) return null
            var i = 2
            while (i + 4 <= b.size) {
                if ((b[i].toInt() and 0xFF) != 0xFF) return null
                val marker = b[i + 1].toInt() and 0xFF
                if (marker == 0xDA || marker == 0xD9) return null
                val len = ((b[i + 2].toInt() and 0xFF) shl 8) or (b[i + 3].toInt() and 0xFF)
                if (marker == 0xE1 && i + 10 <= b.size && String(b, i + 4, 4, Charsets.ISO_8859_1) == "Exif") {
                    val t = i + 10
                    if (t + 8 > b.size) return null
                    val le = b[t].toInt() == 'I'.code
                    fun u16(p: Int): Int = if (p + 2 > b.size) 0 else if (le) (b[p].toInt() and 0xFF) or ((b[p + 1].toInt() and 0xFF) shl 8) else ((b[p].toInt() and 0xFF) shl 8) or (b[p + 1].toInt() and 0xFF)
                    fun u32(p: Int): Int = if (le) u16(p) or (u16(p + 2) shl 16) else (u16(p) shl 16) or u16(p + 2)
                    val ifd = t + u32(t + 4)
                    val n = u16(ifd)
                    for (k in 0 until n) {
                        val e = ifd + 2 + k * 12
                        if (e + 12 > b.size) break
                        if (u16(e) == 0x0112) return u16(e + 8).takeIf { it in 1..8 }
                    }
                    return null
                }
                i += 2 + len
            }
            return null
        }
    }
}
