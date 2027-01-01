package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.drbadr.myclinic.R

/**
 * الخط العربي لكل ثيم: `fontKey` في [Skin] → `FontFamily`.
 *
 * الخطوط السبعة مقصوصة على الحروف العربية (كل أشكال الحروف والحركات والأرقام العربية
 * والهندية) + اللاتيني والرموز، بوزن Regular واحد: **٣٤٨ كيلو** للسبعة. المقصوص الكامل
 * كان ٢.٣ ميجا، والـAPK الحالي ١٣.٥ ميجا.
 *
 * **مفتاح مجهول أو `null` = خط التطبيق الحالي** — مش كراش ومش خط عشوائي. ده اللي بيخلّي
 * «أساسي» مايتغيّرش لما الثيمات تدخل.
 *
 * كلها OFL، فمفيش شروط ترخيص بتتطلب أكتر من ذكر المصدر (مذكور في `res/font/`).
 */
object SkinFonts {

    private val cache = HashMap<String, FontFamily>()

    /** `null` = مفيش خط مخصوص؛ الشاشة تفضل على خط التطبيق. */
    fun family(key: String?): FontFamily? {
        val k = key?.trim()?.lowercase()?.replace(" ", "") ?: return null
        if (k.isEmpty() || k == "default") return null
        return cache.getOrPut(k) {
            when (k) {
                "almarai" -> FontFamily(Font(R.font.almarai))
                "tajawal" -> FontFamily(Font(R.font.tajawal))
                "readexpro" -> FontFamily(Font(R.font.readexpro))
                "changa" -> FontFamily(Font(R.font.changa))
                "baloobhaijaan2" -> FontFamily(Font(R.font.baloobhaijaan2))
                "ibmplexsansarabic" -> FontFamily(Font(R.font.ibmplexsansarabic))
                "alexandria" -> FontFamily(Font(R.font.alexandria))
                else -> FontFamily.Default
            }
        }
    }

    /** خط النص، وخط العناوين لو الثيم بيفرّق (وإلا هو هو). */
    fun text(skin: Skin): FontFamily? = family(skin.fontKey)
    fun display(skin: Skin): FontFamily? = family(skin.fontDisplayKey ?: skin.fontKey)
}
