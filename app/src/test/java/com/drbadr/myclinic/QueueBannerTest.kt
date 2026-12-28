package com.drbadr.myclinic

import com.drbadr.myclinic.core.queueBanner
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * الشريط اللي بيقول للدكتور إن في شغل لسه في الطابور.
 *
 * الصيغة العربية بتتغيّر مع العدد، والغلط فيها بيقرا كأنه كلام آلة — فالأربع صيغ
 * مثبّتة هنا بالحرف. وصفر مش «٠ سجل»: سطر بيقول صفر بيسأل سؤال مالوش لازمة.
 */
class QueueBannerTest {

    @Test
    fun nothingQueuedMeansNoBanner() {
        assertEquals("صفر بيعني مفيش شريط خالص", null, queueBanner(0))
        assertEquals("عدد سالب مش عدد سجلات", null, queueBanner(-3))
    }

    @Test
    fun oneRecord() {
        assertEquals(
            "سجل واحد",
            "سجل واحد لسه في الطابور — محفوظ على الجهاز ومستني يطلع للسحابة",
            queueBanner(1)
        )
    }

    @Test
    fun twoRecords() {
        assertEquals(
            "المثنى مش «٢ سجل»",
            "سجلين لسه في الطابور — محفوظين على الجهاز ومستنيين يطلعوا للسحابة",
            queueBanner(2)
        )
    }

    @Test
    fun threeToTenTakeThePlural() {
        assertEquals(
            "٣–١٠ جمع",
            "7 سجلات لسه في الطابور — محفوظة على الجهاز ومستنية تطلع للسحابة",
            queueBanner(7)
        )
    }

    @Test
    fun elevenAndUpTakeTheSingularForm() {
        assertEquals(
            "١١+ مفرد",
            "11 سجل لسه في الطابور — محفوظ على الجهاز ومستني يطلع للسحابة",
            queueBanner(11)
        )
    }
}
