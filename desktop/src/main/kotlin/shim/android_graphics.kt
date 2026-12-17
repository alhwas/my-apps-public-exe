@file:Suppress("unused", "UNUSED_PARAMETER", "MemberVisibilityCanBePrivate")
package android.graphics

import android.net.Uri
import java.awt.AlphaComposite
import java.awt.BasicStroke
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.font.TextLayout
import java.awt.geom.AffineTransform
import java.awt.geom.Ellipse2D
import java.awt.geom.Line2D
import java.awt.geom.Rectangle2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam

object Color {
    const val BLACK = -0x1000000; const val WHITE = -0x1; const val TRANSPARENT = 0; const val RED = -0x10000
    const val GREEN = -0xff0100; const val BLUE = -0xffff01; const val GRAY = -0x777778; const val DKGRAY = -0xbbbbbc
    const val LTGRAY = -0x333334; const val YELLOW = -0x100; const val CYAN = -0xff0001; const val MAGENTA = -0xff01
    @JvmStatic fun rgb(red: Int, green: Int, blue: Int): Int = (0xFF shl 24) or ((red and 0xFF) shl 16) or ((green and 0xFF) shl 8) or (blue and 0xFF)
    @JvmStatic fun argb(alpha: Int, red: Int, green: Int, blue: Int): Int = ((alpha and 0xFF) shl 24) or ((red and 0xFF) shl 16) or ((green and 0xFF) shl 8) or (blue and 0xFF)
    @JvmStatic fun alpha(c: Int) = (c ushr 24) and 0xFF
    @JvmStatic fun red(c: Int) = (c shr 16) and 0xFF
    @JvmStatic fun green(c: Int) = (c shr 8) and 0xFF
    @JvmStatic fun blue(c: Int) = c and 0xFF
    @JvmStatic fun parseColor(s: String): Int {
        val h = s.removePrefix("#")
        val v = h.toLong(16)
        return if (h.length <= 6) (0xFF000000L or v).toInt() else v.toInt()
    }
    internal fun awt(c: Int): java.awt.Color = java.awt.Color(red(c), green(c), blue(c), alpha(c))
}

class Rect(@JvmField var left: Int = 0, @JvmField var top: Int = 0, @JvmField var right: Int = 0, @JvmField var bottom: Int = 0) {
    constructor(r: Rect) : this(r.left, r.top, r.right, r.bottom)
    fun width() = right - left
    fun height() = bottom - top
    fun centerX() = (left + right) / 2
    fun centerY() = (top + bottom) / 2
    fun set(l: Int, t: Int, r: Int, b: Int) { left = l; top = t; right = r; bottom = b }
    fun isEmpty() = left >= right || top >= bottom
    fun contains(x: Int, y: Int) = x in left until right && y in top until bottom
    fun offset(dx: Int, dy: Int) { left += dx; right += dx; top += dy; bottom += dy }
    fun inset(dx: Int, dy: Int) { left += dx; right -= dx; top += dy; bottom -= dy }
}

class RectF(@JvmField var left: Float = 0f, @JvmField var top: Float = 0f, @JvmField var right: Float = 0f, @JvmField var bottom: Float = 0f) {
    constructor(r: Rect) : this(r.left.toFloat(), r.top.toFloat(), r.right.toFloat(), r.bottom.toFloat())
    constructor(r: RectF) : this(r.left, r.top, r.right, r.bottom)
    fun width() = right - left
    fun height() = bottom - top
    fun centerX() = (left + right) / 2f
    fun centerY() = (top + bottom) / 2f
    fun set(l: Float, t: Float, r: Float, b: Float) { left = l; top = t; right = r; bottom = b }
    fun inset(dx: Float, dy: Float) { left += dx; right -= dx; top += dy; bottom -= dy }
    fun offset(dx: Float, dy: Float) { left += dx; right += dx; top += dy; bottom += dy }
    fun isEmpty() = left >= right || top >= bottom
}

class PointF(@JvmField var x: Float = 0f, @JvmField var y: Float = 0f)
class Point(@JvmField var x: Int = 0, @JvmField var y: Int = 0)

class Matrix() {
    internal var t = AffineTransform()
    constructor(src: Matrix?) : this() { if (src != null) t = AffineTransform(src.t) }
    fun reset() { t = AffineTransform() }
    fun setRotate(degrees: Float) { t = AffineTransform.getRotateInstance(Math.toRadians(degrees.toDouble())) }
    fun setRotate(degrees: Float, px: Float, py: Float) { t = AffineTransform.getRotateInstance(Math.toRadians(degrees.toDouble()), px.toDouble(), py.toDouble()) }
    fun setScale(sx: Float, sy: Float) { t = AffineTransform.getScaleInstance(sx.toDouble(), sy.toDouble()) }
    fun setScale(sx: Float, sy: Float, px: Float, py: Float) { t = AffineTransform().apply { translate(px.toDouble(), py.toDouble()); scale(sx.toDouble(), sy.toDouble()); translate(-px.toDouble(), -py.toDouble()) } }
    fun setTranslate(dx: Float, dy: Float) { t = AffineTransform.getTranslateInstance(dx.toDouble(), dy.toDouble()) }
    fun postRotate(degrees: Float): Boolean { t.preConcatenate(AffineTransform.getRotateInstance(Math.toRadians(degrees.toDouble()))); return true }
    fun postRotate(degrees: Float, px: Float, py: Float): Boolean { t.preConcatenate(AffineTransform.getRotateInstance(Math.toRadians(degrees.toDouble()), px.toDouble(), py.toDouble())); return true }
    fun postScale(sx: Float, sy: Float): Boolean { t.preConcatenate(AffineTransform.getScaleInstance(sx.toDouble(), sy.toDouble())); return true }
    fun postScale(sx: Float, sy: Float, px: Float, py: Float): Boolean { t.preConcatenate(AffineTransform().apply { translate(px.toDouble(), py.toDouble()); scale(sx.toDouble(), sy.toDouble()); translate(-px.toDouble(), -py.toDouble()) }); return true }
    fun postTranslate(dx: Float, dy: Float): Boolean { t.preConcatenate(AffineTransform.getTranslateInstance(dx.toDouble(), dy.toDouble())); return true }
    fun preRotate(degrees: Float): Boolean { t.rotate(Math.toRadians(degrees.toDouble())); return true }
    fun preScale(sx: Float, sy: Float): Boolean { t.scale(sx.toDouble(), sy.toDouble()); return true }
    fun preTranslate(dx: Float, dy: Float): Boolean { t.translate(dx.toDouble(), dy.toDouble()); return true }
    fun isIdentity(): Boolean = t.isIdentity
}

/** الخطوط: تُسجَّل خطوط التطبيق (IBM Plex Sans Arabic وغيرها) عند التشغيل، ومنها يُرسم النص العربي. */
class Typeface private constructor(internal val family: String, val style: Int) {
    val isBold: Boolean get() = style and BOLD != 0
    val isItalic: Boolean get() = style and ITALIC != 0
    companion object {
        const val NORMAL = 0; const val BOLD = 1; const val ITALIC = 2; const val BOLD_ITALIC = 3
        @Volatile var defaultFamily: String = "Segoe UI"
        @JvmField val DEFAULT: Typeface = Typeface("", NORMAL)
        @JvmField val DEFAULT_BOLD: Typeface = Typeface("", BOLD)
        @JvmField val SANS_SERIF: Typeface = Typeface("", NORMAL)
        @JvmField val SERIF: Typeface = Typeface("Serif", NORMAL)
        @JvmField val MONOSPACE: Typeface = Typeface("Monospaced", NORMAL)
        @JvmStatic fun create(familyName: String?, style: Int): Typeface = Typeface(if (familyName.isNullOrBlank() || familyName.startsWith("sans")) "" else familyName, style)
        @JvmStatic fun create(family: Typeface?, style: Int): Typeface = Typeface(family?.family ?: "", style)
        @JvmStatic fun create(family: Typeface?, weight: Int, italic: Boolean): Typeface = Typeface(family?.family ?: "", (if (weight >= 600) BOLD else NORMAL) or (if (italic) ITALIC else 0))
        @JvmStatic fun defaultFromStyle(style: Int): Typeface = Typeface("", style)
        @JvmStatic fun createFromFile(path: String?): Typeface = DEFAULT
    }
    internal fun awtFont(size: Float, fakeBold: Boolean): Font {
        val fam = family.ifEmpty { defaultFamily }
        val st = (if (isBold || fakeBold) Font.BOLD else Font.PLAIN) or (if (isItalic) Font.ITALIC else 0)
        return Font(fam, st, 12).deriveFont(st, size.coerceAtLeast(1f))
    }
}

class Paint() {
    enum class Align { LEFT, CENTER, RIGHT }
    enum class Style { FILL, STROKE, FILL_AND_STROKE }
    enum class Cap { BUTT, ROUND, SQUARE }
    enum class Join { MITER, ROUND, BEVEL }
    class FontMetrics { @JvmField var top = 0f; @JvmField var ascent = 0f; @JvmField var descent = 0f; @JvmField var bottom = 0f; @JvmField var leading = 0f }
    companion object { const val ANTI_ALIAS_FLAG = 1; const val FILTER_BITMAP_FLAG = 2; const val DITHER_FLAG = 4; const val FAKE_BOLD_TEXT_FLAG = 32 }

    var color: Int = Color.BLACK
    var textSize: Float = 12f
    var typeface: Typeface? = null
    var textAlign: Align = Align.LEFT
    var strokeWidth: Float = 0f
    var style: Style = Style.FILL
    var strokeCap: Cap = Cap.BUTT
    var strokeJoin: Join = Join.MITER
    var isAntiAlias: Boolean = false
    var isFilterBitmap: Boolean = false
    var isDither: Boolean = false
    var isFakeBoldText: Boolean = false
    var isUnderlineText: Boolean = false
    var letterSpacing: Float = 0f
    var flags: Int = 0
    var alpha: Int
        get() = Color.alpha(color)
        set(v) { color = (color and 0x00FFFFFF) or ((v and 0xFF) shl 24) }
    var shader: Any? = null
    var xfermode: Any? = null

    constructor(flags: Int) : this() { this.flags = flags; isAntiAlias = flags and ANTI_ALIAS_FLAG != 0; isFilterBitmap = flags and FILTER_BITMAP_FLAG != 0; isFakeBoldText = flags and FAKE_BOLD_TEXT_FLAG != 0 }
    constructor(p: Paint) : this() { set(p) }
    fun set(p: Paint) {
        color = p.color; textSize = p.textSize; typeface = p.typeface; textAlign = p.textAlign; strokeWidth = p.strokeWidth; style = p.style
        strokeCap = p.strokeCap; strokeJoin = p.strokeJoin; isAntiAlias = p.isAntiAlias; isFilterBitmap = p.isFilterBitmap; isFakeBoldText = p.isFakeBoldText
        letterSpacing = p.letterSpacing; flags = p.flags
    }
    fun setARGB(a: Int, r: Int, g: Int, b: Int) { color = Color.argb(a, r, g, b) }
    fun setShadowLayer(radius: Float, dx: Float, dy: Float, shadowColor: Int) {}
    fun clearShadowLayer() {}

    internal fun font(): Font = (typeface ?: Typeface.DEFAULT).awtFont(textSize, isFakeBoldText)
    internal fun layout(text: String): TextLayout? = if (text.isEmpty()) null else TextLayout(text, font(), frc)
    fun measureText(text: String?): Float = text?.let { layout(it)?.advance } ?: 0f
    fun measureText(text: CharSequence?, start: Int, end: Int): Float = measureText(text?.subSequence(start, end)?.toString())
    fun measureText(text: CharArray, index: Int, count: Int): Float = measureText(String(text, index, count))
    fun getTextBounds(text: String, start: Int, end: Int, bounds: Rect) {
        val l = layout(text.substring(start, end)) ?: run { bounds.set(0, 0, 0, 0); return }
        val b = l.bounds
        bounds.set(b.x.toInt(), b.y.toInt(), (b.x + b.width).toInt(), (b.y + b.height).toInt())
    }
    fun breakText(text: String, measureForwards: Boolean, maxWidth: Float, measuredWidth: FloatArray?): Int {
        var n = text.length
        while (n > 0 && measureText(text.substring(0, n)) > maxWidth) n--
        measuredWidth?.let { if (it.isNotEmpty()) it[0] = measureText(text.substring(0, n)) }
        return n
    }
    fun ascent(): Float = -font().getLineMetrics("Ag", frc).ascent
    fun descent(): Float = font().getLineMetrics("Ag", frc).descent
    val fontMetrics: FontMetrics get() = FontMetrics().also { val lm = font().getLineMetrics("Ag", frc); it.ascent = -lm.ascent; it.top = -lm.ascent * 1.1f; it.descent = lm.descent; it.bottom = lm.descent * 1.1f; it.leading = lm.leading }
    fun getFontMetrics(metrics: FontMetrics?): Float { val m = fontMetrics; metrics?.let { it.ascent = m.ascent; it.top = m.top; it.descent = m.descent; it.bottom = m.bottom; it.leading = m.leading }; return m.descent - m.ascent + m.leading }
    val fontSpacing: Float get() = descent() - ascent()

    internal fun awtStroke(): BasicStroke = BasicStroke(strokeWidth.coerceAtLeast(1f),
        when (strokeCap) { Cap.ROUND -> BasicStroke.CAP_ROUND; Cap.SQUARE -> BasicStroke.CAP_SQUARE; else -> BasicStroke.CAP_BUTT },
        when (strokeJoin) { Join.ROUND -> BasicStroke.JOIN_ROUND; Join.BEVEL -> BasicStroke.JOIN_BEVEL; else -> BasicStroke.JOIN_MITER })
}

private val frc = java.awt.font.FontRenderContext(null, true, true)

class Bitmap internal constructor(internal var image: BufferedImage) {
    enum class Config { ALPHA_8, RGB_565, ARGB_4444, ARGB_8888, RGBA_F16, HARDWARE }
    enum class CompressFormat { JPEG, PNG, WEBP, WEBP_LOSSY, WEBP_LOSSLESS }
    val width: Int get() = image.width
    val height: Int get() = image.height
    var isRecycled: Boolean = false; private set
    val config: Config get() = Config.ARGB_8888
    val byteCount: Int get() = width * height * 4
    val allocationByteCount: Int get() = byteCount
    val isMutable: Boolean get() = true
    var density: Int = 160
    fun hasAlpha(): Boolean = image.colorModel.hasAlpha()
    fun recycle() { isRecycled = true }
    fun getPixel(x: Int, y: Int): Int = image.getRGB(x, y)
    fun setPixel(x: Int, y: Int, c: Int) = image.setRGB(x, y, c)
    fun getPixels(pixels: IntArray, offset: Int, stride: Int, x: Int, y: Int, w: Int, h: Int) { image.getRGB(x, y, w, h, pixels, offset, stride) }
    fun setPixels(pixels: IntArray, offset: Int, stride: Int, x: Int, y: Int, w: Int, h: Int) { image.setRGB(x, y, w, h, pixels, offset, stride) }
    fun eraseColor(c: Int) { val g = image.createGraphics(); g.composite = AlphaComposite.Src; g.color = Color.awt(c); g.fillRect(0, 0, width, height); g.dispose() }
    fun copy(config: Config?, isMutable: Boolean): Bitmap = Bitmap(copyImage(image))
    fun compress(format: CompressFormat, quality: Int, stream: OutputStream): Boolean = runCatching {
        if (format == CompressFormat.PNG) return ImageIO.write(image, "png", stream)
        val rgb = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        rgb.createGraphics().apply { color = java.awt.Color.WHITE; fillRect(0, 0, width, height); drawImage(image, 0, 0, null); dispose() }
        val writer = ImageIO.getImageWritersByFormatName("jpg").next()
        val ios = ImageIO.createImageOutputStream(stream)
        writer.output = ios
        val param = writer.defaultWriteParam.apply { compressionMode = ImageWriteParam.MODE_EXPLICIT; compressionQuality = (quality.coerceIn(1, 100) / 100f) }
        writer.write(null, IIOImage(rgb, null, null), param)
        ios.flush(); writer.dispose()
        true
    }.getOrDefault(false)
    fun sameAs(other: Bitmap?): Boolean = other === this
    fun prepareToDraw() {}
    fun extractAlpha(): Bitmap = this

    companion object {
        internal fun copyImage(src: BufferedImage): BufferedImage {
            val out = BufferedImage(src.width, src.height, BufferedImage.TYPE_INT_ARGB)
            out.createGraphics().apply { drawImage(src, 0, 0, null); dispose() }
            return out
        }
        @JvmStatic fun createBitmap(width: Int, height: Int, config: Config?): Bitmap = Bitmap(BufferedImage(width.coerceAtLeast(1), height.coerceAtLeast(1), BufferedImage.TYPE_INT_ARGB))
        @JvmStatic fun createBitmap(src: Bitmap): Bitmap = Bitmap(copyImage(src.image))
        @JvmStatic fun createBitmap(src: Bitmap, x: Int, y: Int, width: Int, height: Int): Bitmap = createBitmap(src, x, y, width, height, null, false)
        @JvmStatic fun createBitmap(src: Bitmap, x: Int, y: Int, width: Int, height: Int, m: Matrix?, filter: Boolean): Bitmap {
            val sub = src.image.getSubimage(x, y, width, height)
            val t = m?.t ?: AffineTransform()
            if (t.isIdentity) return Bitmap(copyImage(sub))
            val bounds = t.createTransformedShape(Rectangle2D.Double(0.0, 0.0, width.toDouble(), height.toDouble())).bounds2D
            val outW = Math.round(bounds.width).toInt().coerceAtLeast(1)
            val outH = Math.round(bounds.height).toInt().coerceAtLeast(1)
            val out = BufferedImage(outW, outH, BufferedImage.TYPE_INT_ARGB)
            val g = out.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, if (filter) RenderingHints.VALUE_INTERPOLATION_BILINEAR else RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR)
            val full = AffineTransform.getTranslateInstance(-bounds.x, -bounds.y)
            full.concatenate(t)
            g.drawImage(sub, full, null); g.dispose()
            return Bitmap(out)
        }
        @JvmStatic fun createScaledBitmap(src: Bitmap, dstWidth: Int, dstHeight: Int, filter: Boolean): Bitmap {
            val out = BufferedImage(dstWidth.coerceAtLeast(1), dstHeight.coerceAtLeast(1), BufferedImage.TYPE_INT_ARGB)
            val g = out.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
            g.drawImage(src.image, 0, 0, out.width, out.height, null); g.dispose()
            return Bitmap(out)
        }
        @JvmStatic fun createBitmap(colors: IntArray, width: Int, height: Int, config: Config?): Bitmap =
            createBitmap(width, height, config).also { it.image.setRGB(0, 0, width, height, colors, 0, width) }
        fun fromImage(img: BufferedImage): Bitmap = Bitmap(if (img.type == BufferedImage.TYPE_INT_ARGB) img else copyImage(img))
    }
}

object BitmapFactory {
    class Options {
        @JvmField var inJustDecodeBounds = false
        @JvmField var inSampleSize = 1
        @JvmField var outWidth = 0
        @JvmField var outHeight = 0
        @JvmField var outMimeType: String? = null
        @JvmField var inPreferredConfig: Bitmap.Config? = Bitmap.Config.ARGB_8888
        @JvmField var inMutable = false
        @JvmField var inScaled = true
        @JvmField var inDensity = 0
        @JvmField var inTargetDensity = 0
        @JvmField var inBitmap: Bitmap? = null
    }
    private fun bounds(bytes: ByteArray, opts: Options): Boolean {
        val iis = ImageIO.createImageInputStream(ByteArrayInputStream(bytes)) ?: return false
        iis.use {
            val readers = ImageIO.getImageReaders(it)
            if (!readers.hasNext()) return false
            val r = readers.next()
            r.input = it
            opts.outWidth = r.getWidth(0); opts.outHeight = r.getHeight(0)
            opts.outMimeType = "image/" + r.formatName.lowercase().replace("jpeg", "jpeg")
            r.dispose()
            return true
        }
    }
    private fun decode(bytes: ByteArray, opts: Options?): Bitmap? {
        if (opts?.inJustDecodeBounds == true) { if (!bounds(bytes, opts)) { opts.outWidth = -1; opts.outHeight = -1 }; return null }
        val img = runCatching { ImageIO.read(ByteArrayInputStream(bytes)) }.getOrNull() ?: return null
        opts?.let { it.outWidth = img.width; it.outHeight = img.height }
        val s = (opts?.inSampleSize ?: 1).coerceAtLeast(1)
        val bmp = Bitmap.fromImage(img)
        return if (s > 1) Bitmap.createScaledBitmap(bmp, (img.width / s).coerceAtLeast(1), (img.height / s).coerceAtLeast(1), true) else bmp
    }
    @JvmStatic fun decodeFile(pathName: String?): Bitmap? = decodeFile(pathName, null)
    @JvmStatic fun decodeFile(pathName: String?, opts: Options?): Bitmap? = pathName?.let { p -> runCatching { File(p).readBytes() }.getOrNull()?.let { decode(it, opts) } }
    @JvmStatic fun decodeStream(input: InputStream?): Bitmap? = decodeStream(input, null, null)
    @JvmStatic fun decodeStream(input: InputStream?, outPadding: Rect?, opts: Options?): Bitmap? = input?.let { runCatching { it.readBytes() }.getOrNull()?.let { b -> decode(b, opts) } }
    @JvmStatic fun decodeByteArray(data: ByteArray, offset: Int, length: Int): Bitmap? = decode(data.copyOfRange(offset, offset + length), null)
    @JvmStatic fun decodeByteArray(data: ByteArray, offset: Int, length: Int, opts: Options?): Bitmap? = decode(data.copyOfRange(offset, offset + length), opts)
    @JvmStatic fun decodeResource(res: Any?, id: Int): Bitmap? = com.athir.desktop.DesktopRuntime.resourcePath(id)?.let { p -> BitmapFactory::class.java.getResourceAsStream(p)?.use { decodeStream(it) } }
}

/** فك الصور الحديثة — في ويندوز عبر ImageIO مع تدوير EXIF. */
object ImageDecoder {
    const val ALLOCATOR_DEFAULT = 0; const val ALLOCATOR_SOFTWARE = 1; const val ALLOCATOR_SHARED_MEMORY = 2; const val ALLOCATOR_HARDWARE = 3
    class Source internal constructor(internal val bytes: () -> ByteArray)
    class ImageInfo internal constructor(val size: android.util.Size, val mimeType: String) { val isAnimated: Boolean get() = false }
    class ImageDecoderHandle internal constructor() {
        var allocator: Int = ALLOCATOR_DEFAULT
        var isMutableRequired: Boolean = false
        var memorySizePolicy: Int = 0
        internal var targetW = 0; internal var targetH = 0
        fun setTargetSize(width: Int, height: Int) { targetW = width; targetH = height }
        fun setTargetSampleSize(sample: Int) {}
    }
    fun interface OnHeaderDecodedListener { fun onHeaderDecoded(decoder: ImageDecoderHandle, info: ImageInfo, source: Source) }
    class DecodeException(msg: String) : java.io.IOException(msg)

    @JvmStatic fun createSource(resolver: android.content.ContentResolver, uri: Uri): Source = Source { resolver.openInputStream(uri)?.use { it.readBytes() } ?: throw DecodeException("unreadable") }
    @JvmStatic fun createSource(file: File): Source = Source { file.readBytes() }
    @JvmStatic fun createSource(bytes: ByteArray): Source = Source { bytes }
    @JvmStatic fun decodeBitmap(source: Source): Bitmap = decodeBitmap(source, null)
    @JvmStatic fun decodeBitmap(source: Source, listener: OnHeaderDecodedListener?): Bitmap {
        val bytes = source.bytes()
        val img = ImageIO.read(ByteArrayInputStream(bytes)) ?: throw DecodeException("unsupported image")
        var bmp = Bitmap.fromImage(img)
        val rot = androidx.exifinterface.media.ExifInterface.orientationDegrees(bytes)
        if (rot != 0) bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { setRotate(rot.toFloat()) }, true)
        val handle = ImageDecoderHandle()
        listener?.onHeaderDecoded(handle, ImageInfo(android.util.Size(bmp.width, bmp.height), "image/jpeg"), source)
        if (handle.targetW > 0 && handle.targetH > 0 && (handle.targetW != bmp.width || handle.targetH != bmp.height)) bmp = Bitmap.createScaledBitmap(bmp, handle.targetW, handle.targetH, true)
        return bmp
    }
}

class Path {
    internal val p = java.awt.geom.Path2D.Float()
    fun moveTo(x: Float, y: Float) = p.moveTo(x, y)
    fun lineTo(x: Float, y: Float) = p.lineTo(x, y)
    fun quadTo(x1: Float, y1: Float, x2: Float, y2: Float) = p.quadTo(x1, y1, x2, y2)
    fun cubicTo(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) = p.curveTo(x1, y1, x2, y2, x3, y3)
    fun close() = p.closePath()
    fun reset() = p.reset()
    fun addRect(l: Float, t: Float, r: Float, b: Float, dir: Direction?) = p.append(Rectangle2D.Float(l, t, r - l, b - t), false)
    fun addRoundRect(rect: RectF, rx: Float, ry: Float, dir: Direction?) = p.append(RoundRectangle2D.Float(rect.left, rect.top, rect.width(), rect.height(), rx * 2, ry * 2), false)
    fun addCircle(x: Float, y: Float, r: Float, dir: Direction?) = p.append(Ellipse2D.Float(x - r, y - r, r * 2, r * 2), false)
    enum class Direction { CW, CCW }
}

/** الرسم على صورة (أو صفحة PDF) بنفس أوامر Canvas في أندرويد. */
open class Canvas() {
    private var bitmap: Bitmap? = null
    internal var g: Graphics2D? = null
    private val stack = ArrayList<Pair<AffineTransform, java.awt.Shape?>>()
    var density: Int = 160

    constructor(bitmap: Bitmap) : this() { setBitmap(bitmap) }
    internal constructor(graphics: Graphics2D, w: Int, h: Int) : this() { g = graphics; extW = w; extH = h; hints(graphics) }
    private var extW = 0
    private var extH = 0

    fun setBitmap(b: Bitmap?) { g?.dispose(); bitmap = b; g = b?.image?.createGraphics()?.also(::hints) }
    private fun hints(gr: Graphics2D) {
        gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        gr.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        gr.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
        gr.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
        gr.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON)
        gr.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
    }
    val width: Int get() = bitmap?.width ?: extW
    val height: Int get() = bitmap?.height ?: extH
    private fun gr(): Graphics2D = g ?: error("Canvas has no target")

    private inline fun paintWith(paint: Paint?, block: (Graphics2D) -> Unit) {
        val gg = gr()
        val lg = paint?.shader as? LinearGradient
        if (lg != null) gg.paint = lg.awt() else gg.color = Color.awt(paint?.color ?: Color.BLACK)
        if (paint != null) gg.stroke = paint.awtStroke()
        block(gg)
    }
    private fun shape(s: java.awt.Shape, paint: Paint?) = paintWith(paint) { gg ->
        when (paint?.style ?: Paint.Style.FILL) {
            Paint.Style.FILL -> gg.fill(s)
            Paint.Style.STROKE -> gg.draw(s)
            Paint.Style.FILL_AND_STROKE -> { gg.fill(s); gg.draw(s) }
        }
    }

    fun drawColor(color: Int) { val gg = gr(); val old = gg.composite; gg.composite = AlphaComposite.Src; gg.color = Color.awt(color); gg.fill(gg.clip ?: Rectangle2D.Float(0f, 0f, width.toFloat() * 4, height.toFloat() * 4)); gg.composite = old }
    fun drawColor(color: Int, mode: Any?) = drawColor(color)
    fun drawARGB(a: Int, r: Int, gC: Int, b: Int) = drawColor(Color.argb(a, r, gC, b))
    fun drawRGB(r: Int, gC: Int, b: Int) = drawColor(Color.rgb(r, gC, b))
    fun drawPaint(paint: Paint) = drawColor(paint.color)
    fun drawRect(left: Float, top: Float, right: Float, bottom: Float, paint: Paint) = shape(Rectangle2D.Float(left, top, right - left, bottom - top), paint)
    fun drawRect(r: RectF, paint: Paint) = drawRect(r.left, r.top, r.right, r.bottom, paint)
    fun drawRect(r: Rect, paint: Paint) = drawRect(r.left.toFloat(), r.top.toFloat(), r.right.toFloat(), r.bottom.toFloat(), paint)
    fun drawRoundRect(left: Float, top: Float, right: Float, bottom: Float, rx: Float, ry: Float, paint: Paint) =
        shape(RoundRectangle2D.Float(left, top, right - left, bottom - top, rx * 2, ry * 2), paint)
    fun drawRoundRect(rect: RectF, rx: Float, ry: Float, paint: Paint) = drawRoundRect(rect.left, rect.top, rect.right, rect.bottom, rx, ry, paint)
    fun drawCircle(cx: Float, cy: Float, radius: Float, paint: Paint) = shape(Ellipse2D.Float(cx - radius, cy - radius, radius * 2, radius * 2), paint)
    fun drawOval(oval: RectF, paint: Paint) = shape(Ellipse2D.Float(oval.left, oval.top, oval.width(), oval.height()), paint)
    fun drawOval(l: Float, t: Float, r: Float, b: Float, paint: Paint) = shape(Ellipse2D.Float(l, t, r - l, b - t), paint)
    fun drawArc(oval: RectF, startAngle: Float, sweepAngle: Float, useCenter: Boolean, paint: Paint) =
        shape(java.awt.geom.Arc2D.Float(oval.left, oval.top, oval.width(), oval.height(), -startAngle, -sweepAngle, if (useCenter) java.awt.geom.Arc2D.PIE else java.awt.geom.Arc2D.OPEN), paint)
    fun drawLine(startX: Float, startY: Float, stopX: Float, stopY: Float, paint: Paint) = paintWith(paint) { it.draw(Line2D.Float(startX, startY, stopX, stopY)) }
    fun drawLines(pts: FloatArray, paint: Paint) { var i = 0; while (i + 3 < pts.size) { drawLine(pts[i], pts[i + 1], pts[i + 2], pts[i + 3], paint); i += 4 } }
    fun drawPath(path: Path, paint: Paint) = shape(path.p, paint)
    fun drawPoint(x: Float, y: Float, paint: Paint) = drawCircle(x, y, (paint.strokeWidth / 2f).coerceAtLeast(0.5f), paint)

    fun drawText(text: String, x: Float, y: Float, paint: Paint) {
        val layout = paint.layout(text) ?: return
        val adv = layout.advance
        val startX = when (paint.textAlign) { Paint.Align.LEFT -> x; Paint.Align.CENTER -> x - adv / 2f; Paint.Align.RIGHT -> x - adv }
        paintWith(paint) { layout.draw(it, startX, y) }
    }
    fun drawText(text: CharSequence, start: Int, end: Int, x: Float, y: Float, paint: Paint) = drawText(text.subSequence(start, end).toString(), x, y, paint)
    fun drawText(text: CharArray, index: Int, count: Int, x: Float, y: Float, paint: Paint) = drawText(String(text, index, count), x, y, paint)

    fun drawBitmap(bitmap: Bitmap, left: Float, top: Float, paint: Paint?) { gr().drawImage(bitmap.image, Math.round(left), Math.round(top), null) }
    fun drawBitmap(bitmap: Bitmap, src: Rect?, dst: RectF, paint: Paint?) {
        val s = src ?: Rect(0, 0, bitmap.width, bitmap.height)
        gr().drawImage(bitmap.image, Math.round(dst.left), Math.round(dst.top), Math.round(dst.right), Math.round(dst.bottom), s.left, s.top, s.right, s.bottom, null)
    }
    fun drawBitmap(bitmap: Bitmap, src: Rect?, dst: Rect, paint: Paint?) = drawBitmap(bitmap, src, RectF(dst), paint)
    fun drawBitmap(bitmap: Bitmap, matrix: Matrix, paint: Paint?) { gr().drawImage(bitmap.image, matrix.t, null) }

    fun save(): Int { val gg = gr(); stack += AffineTransform(gg.transform) to gg.clip; return stack.size }
    fun restore() { val (t, c) = stack.removeLastOrNull() ?: return; val gg = gr(); gg.transform = t; gg.clip = c }
    fun restoreToCount(count: Int) { while (stack.size >= count && stack.isNotEmpty()) restore() }
    val saveCount: Int get() = stack.size + 1
    fun translate(dx: Float, dy: Float) = gr().translate(dx.toDouble(), dy.toDouble())
    fun scale(sx: Float, sy: Float) = gr().scale(sx.toDouble(), sy.toDouble())
    fun scale(sx: Float, sy: Float, px: Float, py: Float) { translate(px, py); scale(sx, sy); translate(-px, -py) }
    fun rotate(degrees: Float) = gr().rotate(Math.toRadians(degrees.toDouble()))
    fun rotate(degrees: Float, px: Float, py: Float) = gr().rotate(Math.toRadians(degrees.toDouble()), px.toDouble(), py.toDouble())
    fun concat(matrix: Matrix?) { if (matrix != null) gr().transform(matrix.t) }
    fun clipRect(left: Float, top: Float, right: Float, bottom: Float): Boolean { gr().clip(Rectangle2D.Float(left, top, right - left, bottom - top)); return true }
    fun clipRect(r: RectF): Boolean = clipRect(r.left, r.top, r.right, r.bottom)
    fun clipRect(r: Rect): Boolean = clipRect(RectF(r))
    fun clipPath(path: Path): Boolean { gr().clip(path.p); return true }
    internal fun dispose() { g?.dispose(); g = null }
}


/** تدرّج خطي من لونين (يكفي تقارير التطبيق). */
open class Shader { enum class TileMode { CLAMP, REPEAT, MIRROR } }
class LinearGradient(val x0: Float, val y0: Float, val x1: Float, val y1: Float, val color0: Int, val color1: Int, val tile: Shader.TileMode) : Shader() {
    fun awt(): java.awt.Paint = java.awt.GradientPaint(x0, y0, Color.awt(color0), x1, y1, Color.awt(color1), tile != Shader.TileMode.CLAMP)
}
