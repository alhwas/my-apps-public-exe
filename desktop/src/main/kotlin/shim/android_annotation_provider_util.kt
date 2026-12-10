@file:Suppress("unused", "UNUSED_PARAMETER")
package android.provider

import android.net.Uri

object Settings {
    const val ACTION_APPLICATION_DETAILS_SETTINGS = "android.settings.APPLICATION_DETAILS_SETTINGS"
    const val ACTION_MANAGE_UNKNOWN_APP_SOURCES = "android.settings.MANAGE_UNKNOWN_APP_SOURCES"
    const val ACTION_APP_NOTIFICATION_SETTINGS = "android.settings.APP_NOTIFICATION_SETTINGS"
    const val ACTION_CHANNEL_NOTIFICATION_SETTINGS = "android.settings.CHANNEL_NOTIFICATION_SETTINGS"
    const val ACTION_REQUEST_SCHEDULE_EXACT_ALARM = "android.settings.REQUEST_SCHEDULE_EXACT_ALARM"
    const val ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS = "android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"
    const val ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
    const val ACTION_SETTINGS = "android.settings.SETTINGS"
    const val ACTION_WIRELESS_SETTINGS = "android.settings.WIRELESS_SETTINGS"
    const val ACTION_WIFI_SETTINGS = "android.settings.WIFI_SETTINGS"
    const val EXTRA_APP_PACKAGE = "android.provider.extra.APP_PACKAGE"
    const val EXTRA_CHANNEL_ID = "android.provider.extra.CHANNEL_ID"
    object System { fun getString(resolver: Any?, name: String?): String? = null; fun getInt(resolver: Any?, name: String?, def: Int): Int = def }
    object Global { fun getString(resolver: Any?, name: String?): String? = null; fun getInt(resolver: Any?, name: String?, def: Int): Int = def; const val ANIMATOR_DURATION_SCALE = "animator_duration_scale" }
    object Secure { fun getString(resolver: Any?, name: String?): String? = "desktop-" + (java.net.InetAddress.getLocalHost().hostName ?: "pc"); const val ANDROID_ID = "android_id" }
}

object MediaStore {
    const val ACTION_IMAGE_CAPTURE = "android.media.action.IMAGE_CAPTURE"
    const val EXTRA_OUTPUT = "output"
    object MediaColumns {
        const val DISPLAY_NAME = "_display_name"; const val MIME_TYPE = "mime_type"; const val RELATIVE_PATH = "relative_path"
        const val IS_PENDING = "is_pending"; const val SIZE = "_size"; const val DATE_ADDED = "date_added"; const val DATA = "_data"
    }
    object Images {
        object Media {
            @JvmField val EXTERNAL_CONTENT_URI: Uri = Uri.parse("content://media/external/images/media")
            const val DISPLAY_NAME = "_display_name"; const val MIME_TYPE = "mime_type"; const val RELATIVE_PATH = "relative_path"
            const val IS_PENDING = "is_pending"; const val DATE_ADDED = "date_added"; const val SIZE = "_size"; const val DATA = "_data"
        }
    }
    object Downloads {
        @JvmField val EXTERNAL_CONTENT_URI: Uri = Uri.parse("content://media/external/downloads")
        const val DISPLAY_NAME = "_display_name"; const val MIME_TYPE = "mime_type"; const val RELATIVE_PATH = "relative_path"
        const val IS_PENDING = "is_pending"; const val SIZE = "_size"
    }
    object Files { fun getContentUri(volume: String): Uri = Uri.parse("content://media/$volume/file") }
    const val VOLUME_EXTERNAL_PRIMARY = "external_primary"
}

object OpenableColumns { const val DISPLAY_NAME = "_display_name"; const val SIZE = "_size" }
