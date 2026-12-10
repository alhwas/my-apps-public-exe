@file:Suppress("unused")
package androidx.lifecycle

/**
 * حالة البرنامج ككل: STARTED/RESUMED عندما تكون النافذة ظاهرة، CREATED عند التصغير.
 * تُحدَّث من Main.kt عند تغيّر حالة النافذة.
 */
class ProcessLifecycleOwner private constructor() : LifecycleOwner {
    private val registry: LifecycleRegistry = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registry
    fun moveTo(state: Lifecycle.State) { runCatching { registry.currentState = state } }
    companion object {
        private val instance by lazy { ProcessLifecycleOwner() }
        @JvmStatic fun get(): ProcessLifecycleOwner = instance
    }
}
