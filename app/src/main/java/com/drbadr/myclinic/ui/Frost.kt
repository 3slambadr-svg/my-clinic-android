package com.drbadr.myclinic.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.max

/**
 * الضباب الحقيقي — لقطة من اللي **ورا** اللوح، مش ضباب على اللوح نفسه.
 *
 * `Modifier.blur` بيضبّب العنصر اللي عليه، فلوح عليه `blur` بيفضل لوح شفاف: أسماء
 * المرضى والخدمات والأسعار اللي وراه بتتقرا من جوه بنود القائمة. الحل الصح إن
 * اللي ورا يتصوّر ويتضبّب ويتحط جوه اللوح، وده اللي الملف ده بيعمله:
 *
 *   1. شجرة الـView بتتـرسم في `Bitmap` بمقاس الربع (`CAPTURE_SCALE`).
 *   2. صندوق ضباب واحد (`GlassFrost.blur`) على الأربع قنوات.
 *   3. اللوح بيرسم اللقطة في مكانها تحت التلوين.
 *
 * **التكلفة:** الرسم + الضباب بيتعملوا مرة واحدة وقت الفتح (`remember` في
 * [FrostedPanel])، مش مع كل فريم. الربع مقاس معناه ربع الشغل تقريبًا، والجهاز
 * القديم (فيفو V19) مابيتحركش.
 *
 * **ليه `view.draw` مش `PixelCopy`:** `PixelCopy` بياخد اللي على الشاشة فعلًا، وأي
 * نافذة من تطبيق تاني فوقنا بتدخل في اللقطة. الرسم اليدوي لشجرة الـView بتاعتنا
 * بيسحب بتاعتنا بس، فاللقطة مالهاش طريق تطلع بره التطبيق. ومفيش لقطة بتتحفظ:
 * مفيش ملف، مفيش رفع، والـBitmap القديم بيتمسح مع كل لقطة جديدة.
 */
class FrostCapture(val view: View) {

    /**
     * لقطة جديدة. بتتنادى مرة واحدة لكل فتحة.
     *
     * **مفيش `last` ومفيش `recycle()`** (٢ يناير ٢٠٢٧): كان فيه بانل واحد مشترك
     * (`App.kt` بيعمل `FrostCapture` مرة واحدة)، وكل `capture()` بيفك صورة اللي قبله.
     * فلما بانل B يتفتح (نافذة خصم فوق شاشة فيها زجاج)، صورة A بتتفك وهو لسه بيرسمها
     * → `Canvas: trying to use a recycled bitmap` في `Glass.kt` عند `drawImage`.
     * دلوقتي كل بانل بيملك صورته ويسيبها للـGC: مفيش صورة بتتفك وإيد حد ماسكاها.
     * التكلفة: صورة ربع المقاس (CAPTURE_SCALE) لكل بانل ظاهر — ميجابايتات قليلة
     * والـGC بيشيلها لوحدها.
     */
    fun capture(): ImageBitmap? = take()?.asImageBitmap()

    /** خلّيت الاسم للتوافق: مفيش صور بنفكها، فمفيش حاجة تتعمل. */
    fun release() = Unit

    private fun take(): Bitmap? {
        // الشروط دي كلها بتخلي الفشل «لوح مصمت» بدل لوح مكسور.
        if (!view.isAttachedToWindow) return null
        if (view.windowVisibility != View.VISIBLE) return null
        if (view.width < 8 || view.height < 8) return null
        // نافذة صاحبها منع تصويرها (FLAG_SECURE): مابناخدش منها لقطة أبدًا.
        if (secured()) return null
        val w = view.width
        val h = view.height
        val bw = max(1, (w * GlassSpec.CAPTURE_SCALE).toInt())
        val bh = max(1, (h * GlassSpec.CAPTURE_SCALE).toInt())
        val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.scale(bw.toFloat() / w, bh.toFloat() / h)
        view.draw(canvas)
        GlassFrost.blur(bmp, GlassSpec.BLUR_RADIUS)
        return bmp
    }

    private fun secured(): Boolean {
        val flags = view.context.activity()?.window?.attributes?.flags ?: return false
        return flags and WindowManager.LayoutParams.FLAG_SECURE != 0
    }
}

private fun Context.activity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

/**
 * صندوق ضباب واحد، فصلي: أفقي وبعدين رأسي، بنافذة منزلقة — O(بكسل) مش O(بكسل × نصف
 * القطر). على صورة الربع مقاس ده كام مللي ثانية، وبيتحسب مرة واحدة لكل فتحة.
 */
object GlassFrost {

    fun blur(bmp: Bitmap, radius: Int) {
        if (radius <= 0) return
        val w = bmp.width
        val h = bmp.height
        if (w < 2 || h < 2) return
        val px = IntArray(w * h)
        bmp.getPixels(px, 0, w, 0, 0, w, h)
        pass(px, w, h, radius, horizontal = true)
        pass(px, w, h, radius, horizontal = false)
        bmp.setPixels(px, 0, w, 0, 0, w, h)
    }

    private fun pass(src: IntArray, w: Int, h: Int, r: Int, horizontal: Boolean) {
        val dst = IntArray(src.size)
        val len = if (horizontal) w else h
        val lines = if (horizontal) h else w
        val win = 2 * r + 1
        fun at(line: Int, i: Int): Int {
            val j = if (i < 0) 0 else if (i > len - 1) len - 1 else i
            return src[if (horizontal) line * w + j else j * w + line]
        }
        for (line in 0 until lines) {
            var a = 0
            var rr = 0
            var gg = 0
            var bb = 0
            for (i in -r..r) {
                val p = at(line, i)
                a += (p ushr 24) and 0xFF
                rr += (p ushr 16) and 0xFF
                gg += (p ushr 8) and 0xFF
                bb += p and 0xFF
            }
            for (i in 0 until len) {
                val out = ((a / win) shl 24) or ((rr / win) shl 16) or ((gg / win) shl 8) or (bb / win)
                dst[if (horizontal) line * w + i else i * w + line] = out
                val add = at(line, i + r + 1)
                val sub = at(line, i - r)
                a += ((add ushr 24) and 0xFF) - ((sub ushr 24) and 0xFF)
                rr += ((add ushr 16) and 0xFF) - ((sub ushr 16) and 0xFF)
                gg += ((add ushr 8) and 0xFF) - ((sub ushr 8) and 0xFF)
                bb += (add and 0xFF) - (sub and 0xFF)
            }
        }
        System.arraycopy(dst, 0, src, 0, src.size)
    }
}
