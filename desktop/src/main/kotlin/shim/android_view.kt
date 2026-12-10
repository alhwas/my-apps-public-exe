@file:Suppress("unused", "UNUSED_PARAMETER")
package android.view

import android.content.Context
import com.athir.desktop.DesktopRuntime

interface ViewParent { val parent: ViewParent? }

open class View(val context: Context) {
    open val parent: ViewParent? get() = null
    var layoutParams: ViewGroup.LayoutParams? = null
    var keepScreenOn: Boolean = false
    var visibility: Int = VISIBLE
    var isHapticFeedbackEnabled: Boolean = false
    var systemUiVisibility: Int = 0
    val rootView: View get() = this
    val width: Int get() = 0
    val height: Int get() = 0
    fun performHapticFeedback(feedbackConstant: Int): Boolean = false
    fun performHapticFeedback(feedbackConstant: Int, flags: Int): Boolean = false
    fun post(action: Runnable): Boolean { DesktopRuntime.onMain { action.run() }; return true }
    fun postDelayed(action: Runnable, delayMillis: Long): Boolean = android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(action, delayMillis)
    fun removeCallbacks(action: Runnable): Boolean = true
    fun setBackgroundColor(color: Int) {}
    fun setPadding(l: Int, t: Int, r: Int, b: Int) {}
    fun invalidate() {}
    fun requestLayout() {}
    fun requestFocus(): Boolean = true
    fun setOnClickListener(l: ((View) -> Unit)?) {}
    companion object { const val VISIBLE = 0; const val INVISIBLE = 4; const val GONE = 8 }
}

open class ViewGroup(context: Context) : View(context) {
    open class LayoutParams(@JvmField var width: Int, @JvmField var height: Int) {
        companion object { const val MATCH_PARENT = -1; const val WRAP_CONTENT = -2; @Deprecated("") const val FILL_PARENT = -1 }
    }
    open class MarginLayoutParams(width: Int, height: Int) : LayoutParams(width, height)
    fun addView(child: View?) {}
    fun removeAllViews() {}
}

class WindowManager { class LayoutParams { @JvmField var width: Int = -1; @JvmField var height: Int = -1; @JvmField var dimAmount: Float = 0f; @JvmField var flags: Int = 0; @JvmField var windowAnimations: Int = 0; @JvmField var gravity: Int = 0
    companion object { const val FLAG_DIM_BEHIND = 2; const val FLAG_KEEP_SCREEN_ON = 128; const val FLAG_SECURE = 8192; const val FLAG_LAYOUT_NO_LIMITS = 512; const val SOFT_INPUT_ADJUST_RESIZE = 16 } } }

open class Window {
    var statusBarColor: Int = 0
    var navigationBarColor: Int = 0
    var isStatusBarContrastEnforced: Boolean = false
    var isNavigationBarContrastEnforced: Boolean = false
    val decorView: View by lazy { View(DesktopRuntime.appContext) }
    val attributes: WindowManager.LayoutParams = WindowManager.LayoutParams()
    fun setAttributes(a: WindowManager.LayoutParams?) {}
    fun addFlags(flags: Int) {}
    fun clearFlags(flags: Int) {}
    fun setFlags(flags: Int, mask: Int) {}
    fun setDimAmount(amount: Float) {}
    fun setWindowAnimations(resId: Int) {}
    fun setSoftInputMode(mode: Int) {}
    fun setLayout(width: Int, height: Int) {}
    fun setGravity(gravity: Int) {}
    fun setBackgroundDrawableResource(id: Int) {}
    fun setBackgroundDrawable(d: Any?) {}
    fun setDecorFitsSystemWindows(b: Boolean) {}
    val insetsController: Any? get() = null
}

object HapticFeedbackConstants { const val CLOCK_TICK = 4; const val CONFIRM = 16; const val REJECT = 17; const val KEYBOARD_TAP = 3; const val LONG_PRESS = 0; const val VIRTUAL_KEY = 1; const val CONTEXT_CLICK = 6 }
object Gravity { const val CENTER = 17; const val BOTTOM = 80; const val TOP = 48 }
