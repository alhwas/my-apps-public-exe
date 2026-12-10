package com.athir.desktop

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.athir.androidplus.MainActivity
import com.athir.androidplus.R
import java.awt.GraphicsEnvironment
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.util.Calendar
import java.util.TimeZone
import javax.swing.SwingUtilities

/** يسجّل خطوط التطبيق لرسم Java2D (تقارير PDF والطباعة) بنفس خطوط الواجهة. */
private fun registerAwtFonts() {
    val ge = GraphicsEnvironment.getLocalGraphicsEnvironment()
    val assets = android.content.res.AssetManager.instance
    val families = HashSet<String>()
    assets.list("fonts")?.filter { it.endsWith(".ttf", true) || it.endsWith(".otf", true) }?.forEach { name ->
        runCatching {
            val font = assets.open("fonts/$name").use { java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, it) }
            ge.registerFont(font); families += font.family
        }
    }
    android.graphics.Typeface.defaultFamily = families.firstOrNull { it.equals("IBM Plex Sans Arabic", true) } ?: "Segoe UI"
}

private lateinit var mainActivity: MainActivity

fun main() {
    System.setProperty("file.encoding", "UTF-8")
    Thread.setDefaultUncaughtExceptionHandler { _, e -> e.printStackTrace() }
    R.register()
    registerAwtFonts()
    SwingUtilities.invokeAndWait {
        mainActivity = MainActivity()
        DesktopRuntime.activity = mainActivity
        mainActivity.performCreate(null)
        mainActivity.moveLifecycle(Lifecycle.State.STARTED)
        ProcessLifecycleOwner.get().moveTo(Lifecycle.State.STARTED)
    }
    application {
        val state = rememberWindowState(placement = WindowPlacement.Maximized, size = DpSize(1280.dp, 860.dp), position = WindowPosition(Alignment.Center))
        // ملء شاشة كامل بدون شريط ويندوز بمفتاح F11 (وضع عرض)
        var fullscreen by remember { mutableStateOf(false) }
        Window(
            onCloseRequest = { DesktopRuntime.exitApp() },
            state = state,
            title = "النظام المتكامل – مخزن وصيانة",
            icon = androidx.compose.ui.res.painterResource(R.drawable.app_logo),
            onKeyEvent = { e ->
                when {
                    e.type == KeyEventType.KeyDown && e.key == Key.F11 -> { fullscreen = !fullscreen; true }
                    e.type == KeyEventType.KeyDown && e.key == Key.Escape -> { if (fullscreen) { fullscreen = false; true } else DesktopRuntime.dispatchBack() }
                    else -> false
                }
            }
        ) {
            LaunchedEffect(fullscreen) {
                val dev = GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice
                SwingUtilities.invokeLater { dev.fullScreenWindow = if (fullscreen) window else null }
            }
            remember {
                DesktopRuntime.frame = window
                window.minimumSize = java.awt.Dimension(420, 560)
                var paused = true
                fun resume() {
                    if (!paused) return
                    paused = false
                    mainActivity.moveLifecycle(Lifecycle.State.RESUMED)
                    ProcessLifecycleOwner.get().moveTo(Lifecycle.State.RESUMED)
                    runCatching { mainActivity.performResume() }.onFailure { it.printStackTrace() }
                }
                fun pause(stop: Boolean) {
                    if (!paused) { paused = true; runCatching { mainActivity.performPause() } }
                    val s = if (stop) Lifecycle.State.CREATED else Lifecycle.State.STARTED
                    mainActivity.moveLifecycle(s); ProcessLifecycleOwner.get().moveTo(s)
                }
                window.addWindowListener(object : WindowAdapter() {
                    override fun windowActivated(e: WindowEvent) = resume()
                    override fun windowDeactivated(e: WindowEvent) { if (e.oppositeWindow == null) pause(stop = false) }
                    override fun windowIconified(e: WindowEvent) = pause(stop = true)
                    override fun windowDeiconified(e: WindowEvent) = resume()
                })
                SwingUtilities.invokeLater { resume() }
                true
            }
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val w = maxWidth.value.toInt(); val h = maxHeight.value.toInt()
                val config = remember(w, h) {
                    Configuration().apply {
                        screenWidthDp = w; screenHeightDp = h; smallestScreenWidthDp = minOf(w, h)
                        orientation = if (w >= h) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT
                    }
                }
                CompositionLocalProvider(
                    LocalContext provides mainActivity,
                    LocalView provides mainActivity.window.decorView,
                    LocalConfiguration provides config,
                ) {
                    Box(Modifier.fillMaxSize()) {
                        mainActivity.desktopContent?.invoke()
                        DesktopOverlays()
                    }
                }
            }
        }
    }
}

/** Toast + منتقي التاريخ والوقت — فوق محتوى البرنامج. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopOverlays() {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val scheme = if (dark) androidx.compose.material3.darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF8AB4F8))
        else androidx.compose.material3.lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF1E40AF))
    MaterialTheme(colorScheme = scheme) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(Modifier.fillMaxSize().padding(bottom = 56.dp), contentAlignment = Alignment.BottomCenter) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DesktopRuntime.toasts.forEach { t ->
                    AnimatedVisibility(true) {
                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.inverseSurface, tonalElevation = 6.dp, shadowElevation = 6.dp) {
                            Text(t.text, Modifier.widthIn(max = 520.dp).padding(horizontal = 18.dp, vertical = 11.dp),
                                color = MaterialTheme.colorScheme.inverseOnSurface, fontSize = 14.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
        when (val req = DesktopRuntime.picker.value) {
            is DesktopRuntime.PickerRequest.Date -> {
                val utc = remember(req) {
                    Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { clear(); set(req.year, req.month0, req.day) }.timeInMillis
                }
                val state = rememberDatePickerState(initialSelectedDateMillis = utc, selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        val dayStart = utcTimeMillis
                        if (req.minMillis != null && dayStart + 86_400_000L <= req.minMillis) return false
                        if (req.maxMillis != null && dayStart > req.maxMillis) return false
                        return true
                    }
                })
                fun close() { DesktopRuntime.picker.value = null }
                DatePickerDialog(
                    onDismissRequest = { close(); req.onDismiss() },
                    confirmButton = {
                        TextButton(onClick = {
                            val sel = state.selectedDateMillis
                            close()
                            if (sel != null) {
                                val c = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = sel }
                                req.onPick(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
                            } else req.onDismiss()
                        }) { Text("موافق", fontWeight = FontWeight.Bold) }
                    },
                    dismissButton = { TextButton(onClick = { close(); req.onDismiss() }) { Text("إلغاء") } }
                ) { DatePicker(state = state) }
            }
            is DesktopRuntime.PickerRequest.Time -> {
                val state = rememberTimePickerState(initialHour = req.hour, initialMinute = req.minute, is24Hour = req.is24)
                fun close() { DesktopRuntime.picker.value = null }
                AlertDialog(
                    onDismissRequest = { close(); req.onDismiss() },
                    confirmButton = { TextButton(onClick = { close(); req.onPick(state.hour, state.minute) }) { Text("موافق", fontWeight = FontWeight.Bold) } },
                    dismissButton = { TextButton(onClick = { close(); req.onDismiss() }) { Text("إلغاء") } },
                    text = { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { TimePicker(state = state) } }
                )
            }
            null -> {}
        }
    }
}
}
