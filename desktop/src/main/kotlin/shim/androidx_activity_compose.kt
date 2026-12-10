@file:Suppress("unused", "UNUSED_PARAMETER", "UNCHECKED_CAST")
package androidx.activity.compose

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionContext
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.athir.desktop.DesktopFiles
import com.athir.desktop.DesktopRuntime

fun ComponentActivity.setContent(parent: CompositionContext? = null, content: @Composable () -> Unit) { desktopContent = content }

/** زر الرجوع في أندرويد = زر Esc (أو زر الفأرة الخلفي) في ويندوز. */
@Composable
fun BackHandler(enabled: Boolean = true, onBack: () -> Unit) {
    val current by rememberUpdatedState(onBack)
    val entry = remember { DesktopRuntime.BackEntry(enabled) { current() } }
    SideEffect { entry.enabled = enabled }
    DisposableEffect(entry) {
        synchronized(DesktopRuntime.backStack) { DesktopRuntime.backStack.add(entry) }
        onDispose { synchronized(DesktopRuntime.backStack) { DesktopRuntime.backStack.remove(entry) } }
    }
}

class ManagedActivityResultLauncher<I, O> internal constructor(
    private val resultContract: ActivityResultContract<I, O>,
    private val onResult: () -> ((O) -> Unit)
) : ActivityResultLauncher<I>() {
    override val contractRef: ActivityResultContract<I, *> get() = resultContract
    override fun launch(input: I) {
        DesktopRuntime.onMain {
            val result: Any? = when (resultContract) {
                is ActivityResultContracts.RequestPermission -> true
                is ActivityResultContracts.RequestMultiplePermissions -> (input as? Array<*>)?.associate { it.toString() to true } ?: emptyMap<String, Boolean>()
                is ActivityResultContracts.GetContent -> DesktopFiles.pickOne(input as? String)
                is ActivityResultContracts.OpenDocument -> DesktopFiles.pickOne((input as? Array<*>)?.firstOrNull()?.toString())
                is ActivityResultContracts.GetMultipleContents -> DesktopFiles.pickMany(input as? String)
                is ActivityResultContracts.OpenMultipleDocuments -> DesktopFiles.pickMany((input as? Array<*>)?.firstOrNull()?.toString())
                is ActivityResultContracts.PickVisualMedia -> DesktopFiles.pickOne("image/*")
                is ActivityResultContracts.TakePicture -> DesktopFiles.takePictureInto(input as Uri)
                is ActivityResultContracts.TakePicturePreview -> null
                is ActivityResultContracts.CreateDocument -> DesktopFiles.saveAs(input as? String)
                is ActivityResultContracts.StartActivityForResult -> androidx.activity.result.ActivityResult(0, null)
                else -> null
            }
            onResult()(result as O)
        }
    }
    override fun unregister() {}
}

@Composable
fun <I, O> rememberLauncherForActivityResult(contract: ActivityResultContract<I, O>, onResult: (O) -> Unit): ManagedActivityResultLauncher<I, O> {
    val current by rememberUpdatedState(onResult)
    return remember(contract) { ManagedActivityResultLauncher(contract) { current } }
}

@Composable fun ReportDrawn() {}
@Composable fun ReportDrawnWhen(predicate: () -> Boolean) {}
