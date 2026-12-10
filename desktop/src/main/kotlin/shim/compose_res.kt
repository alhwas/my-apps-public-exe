@file:Suppress("unused")
package androidx.compose.ui.res

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.athir.desktop.DesktopRuntime

private val bitmapCache = java.util.concurrent.ConcurrentHashMap<Int, ImageBitmap>()

fun imageBitmapForResource(id: Int): ImageBitmap = bitmapCache.getOrPut(id) {
    val path = DesktopRuntime.resourcePath(id) ?: error("مورد غير معروف: $id")
    val bytes = DesktopRuntime::class.java.getResourceAsStream(path)?.use { it.readBytes() } ?: error("المورد غير موجود: $path")
    org.jetbrains.skia.Image.makeFromEncoded(bytes).toComposeImageBitmap()
}

@Composable
fun painterResource(id: Int): Painter = remember(id) { BitmapPainter(imageBitmapForResource(id)) }
