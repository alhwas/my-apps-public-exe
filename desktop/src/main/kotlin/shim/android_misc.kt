@file:Suppress("unused", "ClassName", "UNUSED_PARAMETER")
package android

/** صلاحيات أندرويد — في ويندوز كلها ممنوحة. */
object Manifest {
    object permission {
        const val POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS"
        const val CAMERA = "android.permission.CAMERA"
        const val RECORD_AUDIO = "android.permission.RECORD_AUDIO"
        const val READ_EXTERNAL_STORAGE = "android.permission.READ_EXTERNAL_STORAGE"
        const val WRITE_EXTERNAL_STORAGE = "android.permission.WRITE_EXTERNAL_STORAGE"
        const val READ_MEDIA_IMAGES = "android.permission.READ_MEDIA_IMAGES"
        const val SCHEDULE_EXACT_ALARM = "android.permission.SCHEDULE_EXACT_ALARM"
        const val VIBRATE = "android.permission.VIBRATE"
        const val INTERNET = "android.permission.INTERNET"
    }
}

/** أيقونات النظام في أندرويد — تُستخدم فقط في الإشعارات، ولا أثر لها في ويندوز. */
object R {
    object drawable {
        const val stat_sys_download = 0x01080081
        const val stat_sys_download_done = 0x01080082
        const val stat_sys_upload = 0x01080088
        const val stat_sys_upload_done = 0x01080089
        const val stat_notify_error = 0x0108008a
        const val stat_notify_sync = 0x0108008b
        const val ic_menu_delete = 0x0108003c
        const val ic_menu_save = 0x01080044
        const val ic_menu_sort_by_size = 0x01080049
        const val ic_menu_view = 0x0108004c
        const val ic_menu_send = 0x01080045
        const val ic_menu_share = 0x01080046
        const val ic_dialog_info = 0x0108009b
        const val ic_dialog_alert = 0x01080027
        const val ic_popup_reminder = 0x0108009e
    }
    object string { const val ok = 0x0104000a; const val cancel = 0x01040000 }
    object id { const val content = 0x01020002 }
    object color { const val transparent = 0x0106000d; const val white = 0x0106000b; const val black = 0x0106000c }
    object style { const val Theme_DeviceDefault = 0x01030128 }
}
