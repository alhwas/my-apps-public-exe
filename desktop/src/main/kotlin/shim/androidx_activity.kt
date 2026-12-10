@file:Suppress("unused", "UNUSED_PARAMETER")
package androidx.activity

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry

open class ComponentActivity : android.app.Activity(), LifecycleOwner {
    private val registry: LifecycleRegistry = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registry
    /** محتوى setContent { } — تعرضه نافذة ويندوز. */
    var desktopContent: (@Composable () -> Unit)? by mutableStateOf(null)
    val onBackPressedDispatcher: OnBackPressedDispatcher = OnBackPressedDispatcher()
    fun moveLifecycle(state: Lifecycle.State) { runCatching { registry.currentState = state } }
}

class OnBackPressedDispatcher { fun onBackPressed() { com.athir.desktop.DesktopRuntime.dispatchBack() }; fun hasEnabledCallbacks(): Boolean = true }

class SystemBarStyle private constructor() {
    companion object {
        @JvmStatic fun auto(lightScrim: Int, darkScrim: Int): SystemBarStyle = SystemBarStyle()
        @JvmStatic fun light(scrim: Int, darkScrim: Int): SystemBarStyle = SystemBarStyle()
        @JvmStatic fun dark(scrim: Int): SystemBarStyle = SystemBarStyle()
    }
}

fun ComponentActivity.enableEdgeToEdge(statusBarStyle: SystemBarStyle? = null, navigationBarStyle: SystemBarStyle? = null) {}
