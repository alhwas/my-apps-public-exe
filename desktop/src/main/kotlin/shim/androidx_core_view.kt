@file:Suppress("unused", "UNUSED_PARAMETER")
package androidx.core.view

import android.view.View
import android.view.Window

object WindowCompat {
    @JvmStatic fun setDecorFitsSystemWindows(window: Window, decorFitsSystemWindows: Boolean) {}
    @JvmStatic fun getInsetsController(window: Window, view: View): WindowInsetsControllerCompat = WindowInsetsControllerCompat(window, view)
}

class WindowInsetsCompat private constructor() {
    object Type {
        @JvmStatic fun statusBars(): Int = 1
        @JvmStatic fun navigationBars(): Int = 2
        @JvmStatic fun systemBars(): Int = 3
        @JvmStatic fun ime(): Int = 8
    }
}

class WindowInsetsControllerCompat(window: Window, view: View) {
    var isAppearanceLightStatusBars: Boolean = false
    var isAppearanceLightNavigationBars: Boolean = false
    var systemBarsBehavior: Int = 0
    fun show(types: Int) {}
    fun hide(types: Int) {}
    companion object { const val BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE = 2; const val BEHAVIOR_DEFAULT = 1 }
}
