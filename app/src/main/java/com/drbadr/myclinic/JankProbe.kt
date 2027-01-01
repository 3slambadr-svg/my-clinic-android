package com.drbadr.myclinic

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.FrameMetrics
import android.view.Window
import java.util.Locale

/**
 * **قياس الفريمات جوه التطبيق** (٢/١).
 *
 * `dumpsys gfxinfo framestats` بيرجّع آخر ٤ فريمات بس على المحاكي، وقارئه في
 * `.github/measure/run.sh` كان بيعدّ سطور `50th percentile:` كأنها فريمات فالنتيجة
 * كانت «صفر فريم». فالتنقل بين التابات ماكانش مقاس خالص.
 *
 * الحل: `Window.OnFrameMetricsAvailableListener` — API المنصة من ٢٤، **من غير أي
 * مكتبة زيادة**. كل فريم بيوصل بمدة `TOTAL_DURATION`، والمراقب بيتسطّب **في البناء
 * التجريبي بس** (النداء في `MainActivity` محصور في `BuildConfig.DEMO_MODE`).
 *
 * كل سطر خارج شكله: `JANK|phase=<route>|frames=N|janky=K|p50=..|p95=..|p99=..`،
 * والأرقام بالميلي ثانية بـ`Locale.US` عشان الفاصلة العشرية تفضل `.` مهما كانت
 * لغة الجهاز — السكربت بيقراها بأرقام إنجليزية.
 */
object JankProbe {

    const val TAG = "JANK"

    /** ٦٠ هرتز = ١٦٫٦٧ms للفريم. */
    private const val JANKY_NS = 16_666_667L

    private val lock = Any()
    private val durations = ArrayList<Long>(1024)
    private var phase = ""
    private var attached = false

    fun attach(window: Window) {
        if (!BuildConfig.DEMO_MODE || attached) return
        attached = true
        val handler = Handler(Looper.getMainLooper())
        window.addOnFrameMetricsAvailableListener({ _, metrics, _ ->
            val d = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
            synchronized(lock) { if (phase.isNotEmpty()) durations.add(d) }
        }, handler)
        Log.i(TAG, "PROBE|attached")
    }

    private var vaultAtBegin = 0L

    fun begin(name: String) {
        synchronized(lock) {
            durations.clear()
            phase = name
            vaultAtBegin = com.drbadr.myclinic.core.SecretVault.opens.get()
        }
    }

    /** يطبع سطر واحد للنقلة اللي لسه خلصت. مفيش فريمات = `not measured`، مش صفر. */
    fun end() {
        val copy: List<Long>
        val name: String
        synchronized(lock) {
            copy = durations.toList()
            name = phase
            phase = ""
            durations.clear()
        }
        if (copy.isEmpty()) {
            Log.i(TAG, "JANK|phase=$name|not measured")
            return
        }
        val sorted = copy.sorted()
        val janky = copy.count { it > JANKY_NS }
        fun pct(p: Double): String =
            String.format(Locale.US, "%.1f", sorted[((sorted.size - 1) * p).toInt()] / 1_000_000.0)
        Log.i(
            TAG,
            "JANK|phase=$name|frames=${copy.size}|janky=$janky|p50=${pct(0.50)}|p95=${pct(0.95)}|p99=${pct(0.99)}" +
                "|vault=" + (com.drbadr.myclinic.core.SecretVault.opens.get() - vaultAtBegin)
        )
    }
}
