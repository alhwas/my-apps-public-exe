package com.athir.androidplus

import com.athir.desktop.DesktopRuntime

/** معرّفات الموارد بنفس أسماء أندرويد؛ تشير إلى ملفات داخل البرنامج. */
object R {
    object drawable {
        const val app_logo = 0x7f010001
        const val ic_notif_appointment = 0x7f010002
        const val ic_notif_leave = 0x7f010003
        const val ic_notif_work = 0x7f010004
        const val ic_launcher_foreground = 0x7f010005
    }
    object raw {
        const val grain_vivo = 0x7f020001
        const val notif_shine = 0x7f020002
        const val rise = 0x7f020003
    }
    init { register() }
    fun register() {
        DesktopRuntime.registerResource(drawable.app_logo, "/drawable/app_logo.jpg")
        DesktopRuntime.registerResource(drawable.ic_notif_appointment, "/drawable/app_logo.jpg")
        DesktopRuntime.registerResource(drawable.ic_notif_leave, "/drawable/app_logo.jpg")
        DesktopRuntime.registerResource(drawable.ic_notif_work, "/drawable/app_logo.jpg")
        DesktopRuntime.registerResource(drawable.ic_launcher_foreground, "/drawable/ic_launcher_foreground.png")
        DesktopRuntime.registerResource(raw.grain_vivo, "/raw/grain_vivo.wav")
        DesktopRuntime.registerResource(raw.notif_shine, "/raw/notif_shine.wav")
        DesktopRuntime.registerResource(raw.rise, "/raw/rise.wav")
    }
}
