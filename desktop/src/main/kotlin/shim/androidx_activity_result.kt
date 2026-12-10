@file:Suppress("unused", "UNUSED_PARAMETER")
package androidx.activity.result

import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract

abstract class ActivityResultLauncher<I> {
    abstract fun launch(input: I)
    fun launch(input: I, options: Any?) = launch(input)
    abstract fun unregister()
    abstract val contractRef: ActivityResultContract<I, *>
    val contract: ActivityResultContract<I, *> get() = contractRef
}

fun ActivityResultLauncher<Void?>.launch() = launch(null)

class ActivityResult(val resultCode: Int, val data: Intent?)

class PickVisualMediaRequest internal constructor() {
    class Builder { fun setMediaType(t: Any?): Builder = this; fun build(): PickVisualMediaRequest = PickVisualMediaRequest() }
}
fun PickVisualMediaRequest(mediaType: Any? = null): PickVisualMediaRequest = PickVisualMediaRequest.Builder().build()
