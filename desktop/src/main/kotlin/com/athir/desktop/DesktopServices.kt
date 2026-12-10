package com.athir.desktop

import android.content.Context

/** خدمات النظام (getSystemService) — نسخة واحدة لكل خدمة. */
object DesktopServices {
    private val services: Map<String, Any> by lazy {
        mapOf(
            Context.NOTIFICATION_SERVICE to android.app.NotificationManager(),
            Context.DOWNLOAD_SERVICE to android.app.DownloadManager(),
            Context.CLIPBOARD_SERVICE to android.content.ClipboardManager(),
            Context.CONNECTIVITY_SERVICE to android.net.ConnectivityManager(),
            Context.PRINT_SERVICE to android.print.PrintManager(),
            Context.ALARM_SERVICE to android.app.AlarmManager(),
            Context.VIBRATOR_SERVICE to android.os.Vibrator(),
            Context.VIBRATOR_MANAGER_SERVICE to android.os.VibratorManager(),
            Context.AUDIO_SERVICE to android.media.AudioManager(),
            Context.POWER_SERVICE to android.os.PowerManager(),
        )
    }
    fun get(name: String): Any? = services[name]
    @Suppress("UNCHECKED_CAST")
    fun <T> byClass(cls: Class<T>): T? = services.values.firstOrNull { cls.isInstance(it) } as T?
}
