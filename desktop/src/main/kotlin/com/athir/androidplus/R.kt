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
        const val jad_travel = 0x7f01000a
        const val jad_work = 0x7f01000b
        const val jad_beach = 0x7f01000c
        const val jad_lantern = 0x7f01000d
        const val jad_crescent = 0x7f01000e
        const val jad_mosque = 0x7f01000f
        const val jad_gift = 0x7f010010
        const val jad_flag = 0x7f010011
        const val jad_clock = 0x7f010012
        const val jad_star = 0x7f010013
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
        DesktopRuntime.registerResource(drawable.jad_travel, "/drawable/jad_travel.webp")
        DesktopRuntime.registerResource(drawable.jad_work, "/drawable/jad_work.webp")
        DesktopRuntime.registerResource(drawable.jad_beach, "/drawable/jad_beach.webp")
        DesktopRuntime.registerResource(drawable.jad_lantern, "/drawable/jad_lantern.webp")
        DesktopRuntime.registerResource(drawable.jad_crescent, "/drawable/jad_crescent.webp")
        DesktopRuntime.registerResource(drawable.jad_mosque, "/drawable/jad_mosque.webp")
        DesktopRuntime.registerResource(drawable.jad_gift, "/drawable/jad_gift.webp")
        DesktopRuntime.registerResource(drawable.jad_flag, "/drawable/jad_flag.webp")
        DesktopRuntime.registerResource(drawable.jad_clock, "/drawable/jad_clock.webp")
        DesktopRuntime.registerResource(drawable.jad_star, "/drawable/jad_star.webp")
        DesktopRuntime.registerResource(raw.grain_vivo, "/raw/grain_vivo.wav")
        DesktopRuntime.registerResource(raw.notif_shine, "/raw/notif_shine.wav")
        DesktopRuntime.registerResource(raw.rise, "/raw/rise.wav")
    }
}
