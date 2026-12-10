@file:Suppress("unused", "UNUSED_PARAMETER")
package androidx.security.crypto

import android.content.Context
import android.content.SharedPreferences
import com.athir.desktop.DesktopPrefs

/** في ويندوز: المفتاح الرئيسي هو حماية ويندوز (DPAPI) لحساب المستخدم الحالي. */
class MasterKey private constructor() {
    enum class KeyScheme { AES256_GCM }
    class Builder(context: Context, alias: String = DEFAULT_MASTER_KEY_ALIAS) {
        fun setKeyScheme(scheme: KeyScheme): Builder = this
        fun setUserAuthenticationRequired(b: Boolean): Builder = this
        fun setRequestStrongBoxBacked(b: Boolean): Builder = this
        fun build(): MasterKey = MasterKey()
    }
    companion object { const val DEFAULT_MASTER_KEY_ALIAS = "_androidx_security_master_key_" }
}

object EncryptedSharedPreferences {
    enum class PrefKeyEncryptionScheme { AES256_SIV }
    enum class PrefValueEncryptionScheme { AES256_GCM }
    @JvmStatic fun create(context: Context, fileName: String, masterKey: MasterKey, k: PrefKeyEncryptionScheme, v: PrefValueEncryptionScheme): SharedPreferences =
        DesktopPrefs.get(fileName, encrypted = true)
    @JvmStatic fun create(fileName: String, masterKeyAlias: String, context: Context, k: PrefKeyEncryptionScheme, v: PrefValueEncryptionScheme): SharedPreferences =
        DesktopPrefs.get(fileName, encrypted = true)
}
