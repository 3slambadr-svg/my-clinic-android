package com.drbadr.myclinic.core

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities

/**
 * حالة الشبكة الحقيقية دلوقتي — من النظام، مش من آخر مزامنة ناجحة ولا من الإعدادات.
 *
 * الفرق هو الموضوع كله: التطبيق كان بيستنتج «متزامن» من `Cloud.isReady()` (يعني
 * الإعدادات موجودة)، و`state.offline` بتتحط في `restoreSession` لما الهوية تتقري من
 * الكاش — الاتنين مش قياس للشبكة. فالسؤال «فيه نت دلوقتي؟» ماكانش بيتسأل خالص.
 *
 * الشرطين مع بعض: `NET_CAPABILITY_INTERNET` (فيه شبكة) و`NET_CAPABILITY_VALIDATED`
 * (الشبكة دي وصلت فعلًا بالنت). واحد بدون التاني مش كفاية: واي فاي متصل بمقوي مقطوع
 * عنه الإنترنت بيدي `INTERNET` ومش بيدي `VALIDATED`، والشارة لو سألت على الأول بس
 * كانت هتقول «متزامن» والجهاز مش قادر يوصل حاجة.
 */
object NetWatch {

    /** هل فيه شبكة شغالة **وبتوصل بالنت** دلوقتي؟ */
    fun online(ctx: Context): Boolean {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * متابعة الشبكة الافتراضية: بينادي [onChange] بكل تغيير في الاتصال (وصل، قطع،
     * أو تغيّرت قدرات الشبكة). بيرجّع دالة بتشيل المستمع — الشاشة بتناديها لما تقفل،
     * عشان مستمع مايفضلش شغال بعد ما الشاشة تخرج.
     *
     * أول نداء بييجي على طول عند التسجيل (`onAvailable` للشبكة الحالية)، فالشارة
     * بتتصحح في أول لحظة بدل ما تستنى تغيير.
     */
    fun watch(ctx: Context, onChange: (Boolean) -> Unit): () -> Unit {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return {}
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = onChange(online(ctx))
            override fun onLost(network: Network) = onChange(online(ctx))
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = onChange(online(ctx))
        }
        // إذن ACCESS_NETWORK_STATE إذن عادي بياخده التطبيق عند التنصيب، والتسجيل ده
        // مايفشلش إلا لو النظام رفضه. لو رفضه، السطر بيتكتب في سجل الأخطاء والشارة
        // بتفضل على آخر قيمة معروفة بدل ما الشاشة تقع.
        val registered = runCatching { cm.registerDefaultNetworkCallback(cb) }.isSuccess
        if (!registered) {
            Diag.record(Guards.NETWORK, "متابعة الشبكة ماشتغلتش", "الشارة على آخر قيمة معروفة")
            return {}
        }
        return { runCatching { cm.unregisterNetworkCallback(cb) } }
    }
}
