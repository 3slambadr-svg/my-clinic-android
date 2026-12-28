package android.net

/**
 * `android.net` بالحد اللي `NetWatch` بيستخدمه وبس.
 *
 * ليه موجود: `NetWatch` بقت جزء من الملفات اللي الهارنس بيترجمها، فأسماء النظام اللي
 * بتنادي عليها لازم تبقى معروفة على الـJVM. `connected` هو اللي بيحدد الإجابة —
 * والشبكة الوهمية بترجّع نفس الشرطين اللي أندرويد بيرجّعهم (INTERNET + VALIDATED)
 * لما تكون متصلة، ومفيش شبكة أصلاً لما تكون مقطوعة.
 */
class Network

class NetworkCapabilities(private val caps: Set<Int>) {
    fun hasCapability(c: Int): Boolean = caps.contains(c)
    companion object {
        const val NET_CAPABILITY_INTERNET = 12
        const val NET_CAPABILITY_VALIDATED = 16
    }
}

open class ConnectivityManager {
    var connected: Boolean = true

    val activeNetwork: Network? get() = if (connected) Network() else null

    fun getNetworkCapabilities(n: Network?): NetworkCapabilities? =
        if (connected && n != null) {
            NetworkCapabilities(
                setOf(
                    NetworkCapabilities.NET_CAPABILITY_INTERNET,
                    NetworkCapabilities.NET_CAPABILITY_VALIDATED
                )
            )
        } else {
            null
        }

    open fun registerDefaultNetworkCallback(cb: NetworkCallback) {}

    open fun unregisterNetworkCallback(cb: NetworkCallback) {}

    abstract class NetworkCallback {
        open fun onAvailable(network: Network) {}
        open fun onLost(network: Network) {}
        open fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {}
    }
}
