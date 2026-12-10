@file:Suppress("unused", "UNUSED_PARAMETER")
package android.content.pm

import android.content.Context
import android.content.Intent
import com.athir.desktop.DesktopRuntime

class Signature(private val bytes: ByteArray) { fun toByteArray(): ByteArray = bytes; fun toCharsString(): String = bytes.joinToString("") { "%02x".format(it) } }
class SigningInfo { fun hasMultipleSigners() = false; val apkContentsSigners: Array<Signature> = emptyArray(); val signingCertificateHistory: Array<Signature> = emptyArray() }

open class PackageInfo {
    @JvmField var packageName: String = DesktopRuntime.APP_ID
    @JvmField var versionName: String? = DesktopRuntime.versionName
    @Deprecated("") @JvmField var versionCode: Int = DesktopRuntime.versionCode.toInt()
    val longVersionCode: Long get() = DesktopRuntime.versionCode
    @JvmField var firstInstallTime: Long = 0L
    @JvmField var lastUpdateTime: Long = 0L
    @JvmField var signingInfo: SigningInfo? = null
    @Deprecated("") @JvmField var signatures: Array<Signature>? = null
}

open class PackageManager {
    class NameNotFoundException(msg: String? = null) : Exception(msg)
    companion object {
        val instance = PackageManager()
        const val PERMISSION_GRANTED = 0
        const val PERMISSION_DENIED = -1
        const val GET_SIGNATURES = 0x40
        const val GET_SIGNING_CERTIFICATES = 0x08000000
        const val GET_ACTIVITIES = 1
        const val MATCH_DEFAULT_ONLY = 0x10000
        const val FEATURE_CAMERA = "android.hardware.camera"
        const val FEATURE_CAMERA_ANY = "android.hardware.camera.any"
    }
    open fun getPackageInfo(packageName: String, flags: Int): PackageInfo = PackageInfo()
    open fun getPackageArchiveInfo(path: String, flags: Int): PackageInfo? = null
    open fun getLaunchIntentForPackage(packageName: String): Intent? = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(packageName)
    open fun canRequestPackageInstalls(): Boolean = true
    open fun hasSystemFeature(name: String): Boolean = false
    open fun checkPermission(permName: String, pkgName: String): Int = PERMISSION_GRANTED
    open fun queryIntentActivities(intent: Intent, flags: Int): List<Any> = emptyList()
    open fun resolveActivity(intent: Intent, flags: Int): Any? = Any()
    open fun getApplicationLabel(info: Any?): CharSequence = "النظام المتكامل"
    open fun getInstallerPackageName(packageName: String): String? = null
}
