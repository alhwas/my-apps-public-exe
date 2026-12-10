@file:Suppress("unused", "UNUSED_PARAMETER")
package android.net

import java.io.File
import java.net.URLDecoder
import java.net.URLEncoder

open class Uri private constructor(private val raw: String) : Comparable<Uri> {
    private val parsed: java.net.URI? = runCatching { java.net.URI(raw) }.getOrNull()
        ?: runCatching { java.net.URI(raw.replace(" ", "%20")) }.getOrNull()

    val scheme: String? get() = parsed?.scheme ?: raw.substringBefore(':', "").takeIf { it.isNotEmpty() && !it.contains('/') }
    val host: String? get() = parsed?.host
    val port: Int get() = parsed?.port ?: -1
    val authority: String? get() = parsed?.rawAuthority
    val path: String? get() = if (scheme == "file") (parsed?.path ?: raw.removePrefix("file://")) else (parsed?.path ?: raw.substringAfter("://", raw).substringAfter('/', "").let { "/$it" })
    val encodedPath: String? get() = parsed?.rawPath
    val query: String? get() = parsed?.query
    val encodedQuery: String? get() = parsed?.rawQuery
    val fragment: String? get() = parsed?.fragment
    val schemeSpecificPart: String? get() = parsed?.schemeSpecificPart ?: raw.substringAfter(':')
    val pathSegments: List<String> get() = path.orEmpty().split('/').filter { it.isNotEmpty() }
    val lastPathSegment: String? get() = pathSegments.lastOrNull()
    val isAbsolute: Boolean get() = scheme != null
    val isRelative: Boolean get() = scheme == null
    val queryParameterNames: Set<String> get() = parseQuery().keys
    private fun parseQuery(): Map<String, String> = parsed?.rawQuery.orEmpty().split('&').filter { it.isNotEmpty() }.associate {
        URLDecoder.decode(it.substringBefore('='), "UTF-8") to URLDecoder.decode(it.substringAfter('=', ""), "UTF-8")
    }
    fun getQueryParameter(key: String): String? = parseQuery()[key]
    fun getBooleanQueryParameter(key: String, defaultValue: Boolean): Boolean = getQueryParameter(key)?.let { it != "false" && it != "0" } ?: defaultValue
    fun buildUpon(): Builder = Builder(raw)
    fun normalizeScheme(): Uri = this
    override fun toString(): String = raw
    override fun equals(other: Any?): Boolean = other is Uri && other.raw == raw
    override fun hashCode(): Int = raw.hashCode()
    override fun compareTo(other: Uri): Int = raw.compareTo(other.raw)

    class Builder(private var base: String = "") {
        private val params = ArrayList<Pair<String, String>>()
        fun scheme(s: String?): Builder { base = "${s.orEmpty()}://" + base.substringAfter("://", base); return this }
        fun authority(a: String?): Builder { base = base.substringBefore("://") + "://" + a.orEmpty(); return this }
        fun path(p: String?): Builder { base = base.trimEnd('/') + "/" + p.orEmpty().trimStart('/'); return this }
        fun appendPath(p: String?): Builder = path(Uri.encode(p))
        fun appendEncodedPath(p: String?): Builder = path(p)
        fun appendQueryParameter(k: String, v: String?): Builder { params += k to v.orEmpty(); return this }
        fun clearQuery(): Builder { base = base.substringBefore('?'); params.clear(); return this }
        fun build(): Uri {
            if (params.isEmpty()) return Uri(base)
            val q = params.joinToString("&") { encode(it.first) + "=" + encode(it.second) }
            return Uri(if (base.contains('?')) "$base&$q" else "$base?$q")
        }
    }

    companion object {
        @JvmField val EMPTY = Uri("")
        fun parse(uriString: String?): Uri = Uri(uriString.orEmpty())
        fun fromFile(file: File): Uri = Uri(file.toURI().toString().replace("file:/", "file:///").replace("file:////", "file:///"))
        fun encode(s: String?): String? = s?.let { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
        fun encode(s: String?, allow: String?): String? = encode(s)?.let { var r = it; allow?.forEach { c -> r = r.replace(URLEncoder.encode(c.toString(), "UTF-8"), c.toString()) }; r }
        fun decode(s: String?): String? = s?.let { URLDecoder.decode(it, "UTF-8") }
        fun withAppendedPath(baseUri: Uri, pathSegment: String): Uri = Uri(baseUri.raw.trimEnd('/') + "/" + pathSegment)
    }
}

class Network
class NetworkRequest { class Builder { fun addCapability(c: Int) = this; fun addTransportType(t: Int) = this; fun build() = NetworkRequest() } }

class NetworkCapabilities internal constructor() {
    fun hasCapability(capability: Int): Boolean = capability != NET_CAPABILITY_CAPTIVE_PORTAL
    fun hasTransport(transportType: Int): Boolean = transportType == TRANSPORT_ETHERNET || transportType == TRANSPORT_WIFI
    companion object {
        const val NET_CAPABILITY_INTERNET = 12
        const val NET_CAPABILITY_VALIDATED = 16
        const val NET_CAPABILITY_CAPTIVE_PORTAL = 17
        const val NET_CAPABILITY_NOT_METERED = 11
        const val TRANSPORT_CELLULAR = 0
        const val TRANSPORT_WIFI = 1
        const val TRANSPORT_ETHERNET = 3
    }
}

/** الاتصال: يُعتبر الجهاز متصلًا إذا كان فيه منفذ شبكة فعّال غير المحلي. */
open class ConnectivityManager {
    open class NetworkCallback {
        open fun onAvailable(network: Network) {}
        open fun onLost(network: Network) {}
        open fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {}
        open fun onUnavailable() {}
    }
    private fun hasInterface(): Boolean = runCatching {
        java.net.NetworkInterface.getNetworkInterfaces()?.toList().orEmpty().any { it.isUp && !it.isLoopback && !it.isVirtual && it.inetAddresses.toList().isNotEmpty() }
    }.getOrDefault(true)
    val activeNetwork: Network? get() = if (hasInterface()) Network() else null
    @Suppress("DEPRECATION") val activeNetworkInfo: Any? get() = activeNetwork
    fun getNetworkCapabilities(network: Network?): NetworkCapabilities? = network?.let { NetworkCapabilities() }
    val isActiveNetworkMetered: Boolean get() = false

    private val callbacks = java.util.concurrent.CopyOnWriteArrayList<NetworkCallback>()
    @Volatile private var lastOnline = true
    private val watcher by lazy {
        java.util.concurrent.Executors.newSingleThreadScheduledExecutor { r -> Thread(r, "net-watch").apply { isDaemon = true } }.also { ex ->
            ex.scheduleWithFixedDelay({
                val online = hasInterface()
                if (online != lastOnline) {
                    lastOnline = online
                    com.athir.desktop.DesktopRuntime.onMain { callbacks.forEach { cb -> if (online) cb.onAvailable(Network()) else cb.onLost(Network()) } }
                }
            }, 5, 5, java.util.concurrent.TimeUnit.SECONDS)
        }
    }
    fun registerDefaultNetworkCallback(callback: NetworkCallback) { callbacks += callback; watcher }
    fun registerDefaultNetworkCallback(callback: NetworkCallback, handler: android.os.Handler?) = registerDefaultNetworkCallback(callback)
    fun registerNetworkCallback(request: NetworkRequest?, callback: NetworkCallback) = registerDefaultNetworkCallback(callback)
    fun unregisterNetworkCallback(callback: NetworkCallback) { callbacks -= callback }
}
