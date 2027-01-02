package com.drbadr.myclinic

import com.drbadr.myclinic.core.UpdateNoticePolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZonedDateTime

/**
 * قواعد إشعار «فيه نسخة جديدة» — القرار بس، من غير جهاز ولا شبكة.
 *
 * الأب طلب (٢/١): **إشعار واحد لكل `versionCode`، وتذكير أقصى مرة في اليوم.** القاعدة
 * دي هي اللي بتمنع الشريط إنه يتعبى بنفس الخبر كل ساعة، وهي بالظبط اللي بتتقع لو
 * اتكتبت جوّه الـWorker من غير ما تتقاس.
 */
class UpdateWatchTest {

    private val today = "2027-01-02"
    private val tomorrow = "2027-01-03"

    @Test
    fun aNewerVersionIsSaidOnceRightAway() {
        assertTrue(
            "نسخة أعلى ولسه مااتقالت عنهاش حاجة = إشعار على طول",
            UpdateNoticePolicy.shouldNotify(
                currentVersionCode = 2389,
                remoteVersionCode = 2400,
                lastNotifiedVersion = UpdateNoticePolicy.NO_VERSION,
                lastNotifiedDay = "",
                today = today
            )
        )
    }

    @Test
    fun theSameVersionIsNotRepeatedInTheSameDay() {
        // الجولة اللي بعدها بساعة، ونفس النسخة: سكوت.
        assertFalse(
            "نفس النسخة في نفس اليوم = مفيش إشعار تاني",
            UpdateNoticePolicy.shouldNotify(
                currentVersionCode = 2389,
                remoteVersionCode = 2400,
                lastNotifiedVersion = 2400,
                lastNotifiedDay = today,
                today = today
            )
        )
    }

    @Test
    fun theReminderComesBackTheNextDayButOnlyOnce() {
        assertTrue(
            "يوم جديد = تذكير واحد",
            UpdateNoticePolicy.shouldNotify(2389, 2400, 2400, today, tomorrow)
        )
        assertFalse(
            "وبعد التذكير، باقي اليوم سكوت",
            UpdateNoticePolicy.shouldNotify(2389, 2400, 2400, tomorrow, tomorrow)
        )
    }

    @Test
    fun anEvenNewerVersionBreaksTheDailySilence() {
        assertTrue(
            "نسخة أعلى من اللي اتقالت = خبر جديد يستاهل إشعار في نفس اليوم",
            UpdateNoticePolicy.shouldNotify(2389, 2401, 2400, today, today)
        )
    }

    @Test
    fun anOlderOrEqualVersionIsSilent() {
        // نسخة أقدم على السيرفر (رجوع في النشر) ما تعملش «فيه تحديث» وهمي.
        assertFalse(UpdateNoticePolicy.shouldNotify(2400, 2389, 0, "", today))
        assertFalse(
            "مساوية = سكوت، زي حوار التحديث بالحرف",
            UpdateNoticePolicy.shouldNotify(2400, 2400, 0, "", today)
        )
    }

    @Test
    fun theDayKeyIsTheLocalDate() {
        val cairo = ZonedDateTime.of(2027, 1, 2, 23, 50, 0, 0, java.time.ZoneId.of("Africa/Cairo"))
        assertEquals("2027-01-02", UpdateNoticePolicy.dayKey(cairo))
        // **مش UTC:** الساعة ٢٣:٥٠ في القاهرة = ٢١:٥٠ UTC، والتاريخ لازم يفضل يوم ٢
        // عند الدكتور. لو المفتاح اتاخد من UTC كان التذكير بيتكرر أو بيغيب على الحدود.
        val afterMidnight = ZonedDateTime.of(2027, 1, 3, 0, 10, 0, 0, java.time.ZoneId.of("Africa/Cairo"))
        assertEquals("2027-01-03", UpdateNoticePolicy.dayKey(afterMidnight))
    }

    @Test
    fun theVersionLabelMatchesTheDialog() {
        // نفس قاعدة `UpdateDialog`: الرقم مايتكررش لو الاسم جواه.
        assertEquals("1.0.0 (2400)", UpdateNoticePolicy.versionLabel(2400, "1.0.0"))
        assertEquals("1.0.0 (2400)", UpdateNoticePolicy.versionLabel(2400, "1.0.0 (2400)"))
        assertEquals("2400", UpdateNoticePolicy.versionLabel(2400, "  "))
    }
}
