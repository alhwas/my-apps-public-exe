@file:Suppress("unused")
package androidx.compose.ui.graphics

/** Bitmap (أندرويد) → صورة Compose. */
fun android.graphics.Bitmap.asImageBitmap(): ImageBitmap = this.image.toComposeImageBitmap()
fun ImageBitmap.asAndroidBitmap(): android.graphics.Bitmap = android.graphics.Bitmap.fromImage(this.toAwtImage())
