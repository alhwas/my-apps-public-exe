@file:Suppress("unused")
package androidx.compose.ui.platform

import android.content.Context
import android.content.res.Configuration
import android.view.View
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import com.athir.desktop.DesktopRuntime

/** نفس أسماء أندرويد؛ القيم يزوّدها Main.kt. */
val LocalContext = staticCompositionLocalOf<Context> { DesktopRuntime.activity ?: DesktopRuntime.appContext }
val LocalView = staticCompositionLocalOf<View> { View(DesktopRuntime.activity ?: DesktopRuntime.appContext) }
val LocalConfiguration = compositionLocalOf { Configuration() }
