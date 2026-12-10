@file:Suppress("unused", "UNUSED_PARAMETER")
package androidx.core.content

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.concurrent.Executor

object FileProvider {
    @JvmStatic fun getUriForFile(context: Context, authority: String, file: File): Uri = Uri.fromFile(file)
}

object ContextCompat {
    @JvmStatic fun getMainExecutor(context: Context): Executor = Executor { r -> com.athir.desktop.DesktopRuntime.onMain { r.run() } }
    @JvmStatic fun checkSelfPermission(context: Context, permission: String): Int = 0
    @JvmStatic fun getColor(context: Context, id: Int): Int = 0
    @JvmStatic fun startForegroundService(context: Context, intent: android.content.Intent) {}
    const val RECEIVER_EXPORTED = 2
    const val RECEIVER_NOT_EXPORTED = 4
    @JvmStatic fun registerReceiver(context: Context, receiver: android.content.BroadcastReceiver?, filter: android.content.IntentFilter?, flags: Int): android.content.Intent? = null
}
