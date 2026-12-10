@file:Suppress("unused")
package androidx.compose.ui.text.font

import android.content.res.AssetManager

/** نفس دالة أندرويد Font(path, assetManager, weight): تقرأ ملف الخط من assets المضمّنة في البرنامج. */
fun Font(path: String, assetManager: AssetManager, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font {
    val bytes = assetManager.open(path).use { it.readBytes() }
    return androidx.compose.ui.text.platform.Font(identity = "asset:$path", data = bytes, weight = weight, style = style)
}
