package com.drbadr.myclinic.stress

import androidx.compose.ui.test.hasClickAction
import androidx.lifecycle.Lifecycle
import androidx.test.platform.app.InstrumentationRegistry
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * التنقل السريع، والرجوع ورا بعضه، وإعادة بناء النشاط في نص الحفظ.
 *
 * اللي بيقيسه الملف ده هو الشرطين اللي اتطلبوا حرفيًا: **مفيش سجل بيتكرر**،
 * و**مفيش سجل بيضيع**. الأول قابل للقياس على نسخة العرض (البيانات في الذاكرة،
 * فالسجل اللي بيتكتب مرة بيفضل مرة). التاني — الضياع — محتاج نسخة بتكتب على
 * السحابة وتحتفظ بالطابور على الجهاز، وده مش موجود في نسخة العرض: مستودعها
 * في الذاكرة، فأي سجل بيضيع مع العملية بالتصميم مش بالغلط. عشان كده الاختبار
 * بتاع إعادة البناء بيقيس **التكرار** (لازم مايبقاش فيه اتنين) وبيسجّل الضياع
 * في رسالته بدل ما يدّعي إنه نجح.
 *
 * «قتل التطبيق» نفسه (سحب المهمة من قايمة التطبيقات) مش ممكن من جوه التطبيق:
 * الاختبار بيشتغل في نفس العملية، فقتلها بيقتل الاختبار قبل ما يقول أي حاجة.
 * أقرب حاجة ممكنة من جوه هي إعادة بناء النشاط (`recreate()`)، وهي اللي هنا.
 * القتل الحقيقي لازم يتقاس من برّه العملية (شغّال ADB) — ومكتوب في التقرير.
 */
class RapidNavigationTest : ClinicStressBase() {

    @Test
    fun rapidTabSwitchingCreatesNoRecordsAndLandsOnOneScreen() {
        openBookings()
        val bookedBefore = counter("محجوز")
        openPayments()
        val payBefore = paymentsCount()

        // تبديل سريع: تلات لفّات على أربع شاشات، من غير أي انتظار بين الضغطات
        // غير اللي الـ rule بيعمله لوحده (استنى الشاشة تهدى) — نفس اللي بيحصل
        // لما حد بيدوس بسرعة على الشريط.
        val tabs = listOf("الحجوزات", "المرضى", "التقارير", "الرئيسية")
        repeat(3) {
            for (tab in tabs) {
                rule.onAllNodes(hasText(tab) and hasClickAction()).onLast().performClick()
            }
        }
        rule.waitForIdle()

        // آخر تاب اتضرب هو «الرئيسية» — والتطبيق لازم يكون واقف عليه.
        assertTrue(
            "بعد تبديل سريع بين التابات، التطبيق مش واقف على الرئيسية. اللي على الشاشة: " +
                texts().take(15),
            texts().any { it.contains("طابور النهاردة") || it.contains("حجوزات النهاردة") }
        )
        // ومفيش أي فورم أو حوار اتفتح من التنقل.
        assertTrue(
            "التنقل السريع ساب فورم حجز مفتوح على الشاشة.",
            !exists(hasTestTag("booking_patient_search"))
        )
        assertTrue(
            "التنقل السريع ساب حوار دفعة مفتوح على الشاشة.",
            !exists(hasTestTag("payment_amount"))
        )

        openBookings()
        val bookedAfter = counter("محجوز")
        openPayments()
        val payAfter = paymentsCount()
        assertEquals(
            "التنقل السريع بين الشاشات كتب حجز: «محجوز» $bookedBefore → $bookedAfter.",
            bookedBefore,
            bookedAfter
        )
        assertEquals(
            "التنقل السريع بين الشاشات كتب دفعة: «دفعات مسجلة» $payBefore → $payAfter.",
            payBefore,
            payAfter
        )
    }

    @Test
    fun doubleTapOnATabLandsOnceAndLeavesOneScreen() {
        // التطبيق ماعندهوش BackHandler خالص: الرجوع على تاب بيقفل النشاط، مش بيرجع
        // للرئيسية. فاللي بيتقاس هنا حاجة تانية وموجودة فعلاً: دوسة مزدوجة على تاب
        // لازم تسيب شاشة واحدة، مش شاشتين ولا شاشة نصها من التانية.
        openHome()
        val bookings = rule.onAllNodes(hasText("الحجوزات") and hasClickAction())
        rule.waitUntil(timeoutMillis = 15_000) {
            runCatching { bookings.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
        bookings.onLast().performTouchInput { doubleClick(); click() }
        rule.waitUntil(timeoutMillis = 15_000) { exists(hasTestTag("bookings_new")) }
        assertEquals(
            "تلات دوسات على تاب «الحجوزات» سابوا أكتر من شاشة حجوزات واحدة.",
            1,
            count(hasTestTag("bookings_new"))
        )

        // و«المزيد» — الشاشة اللي بترسم ليستة كاملة — نفس الحكاية.
        tapTab("المزيد")
        val more = rule.onAllNodes(hasText("اقفل الآن") and hasClickAction())
        rule.waitUntil(timeoutMillis = 15_000) {
            runCatching { more.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
        more.onFirst().performTouchInput { doubleClick(); click() }
        rule.waitForIdle()
        assertEquals(
            "دوسة مزدوجة على «اقفل الآن» في شاشة «المزيد» كتبت أكتر من حالة واحدة.",
            1,
            count(hasText("اقفل الآن") and hasClickAction())
        )
        openHome()
    }

    @Test
    fun backAndForthOnTheFormNeverStacksAndNeverWrites() {
        openBookings()
        val before = counter("محجوز")

        // فتح وقفل الفورم ورا بعضه تلات مرات: كل مرة المفروض يبقى فيه فورم واحد،
        // ومايتكتبش حجز، ومايفضلش فورم شبح ورا.
        repeat(3) {
            openBookingForm()
            assertEquals(
                "فتح الفورم ورا بعضه كدّس أكتر من فورم واحد.",
                1,
                count(hasTestTag("booking_patient_search"))
            )
            pressBack()
            waitFormClosed(10_000)
        }

        assertTrue(
            "بعد فتح وقفل الفورم تلات مرات، لسه فيه فورم على الشاشة.",
            !exists(hasTestTag("booking_patient_search"))
        )
        val after = counter("محجوز")
        assertEquals(
            "فتح الفورم وقفله من غير حفظ كتب حجز: «محجوز» $before → $after.",
            before,
            after
        )
    }

    @Test
    fun recreateDuringSaveNeverWritesTwice() {
        openPayments()
        val before = paymentsCount()
        openPaymentDialog()
        fillPayment("91")
        // الضغط والحفظ بيبدأوا مع بعض: إعادة بناء النشاط في نفس اللحظة اللي السجل
        // بيتكتب فيها — أقرب حاجة لقتل التطبيق وهو بيكتب من جوه العملية.
        rule.onAllNodes(hasText("احفظ") and hasClickAction()).onFirst().performClick()
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()

        openPayments()
        val after = paymentsCount()
        assertTrue(
            "إعادة بناء النشاط في نص الحفظ كتبت الدفعة مرتين: «دفعات مسجلة» $before → $after. " +
                "التكرار ممنوع مهما حصل في نص الكتابة (SPEC 5.9 و6.6).",
            after <= before + 1
        )
        // الضياع مسموح هنا ومش بيعدّي كنجاح: نسخة العرض مستودعها في الذاكرة، فأي
        // سجل بيتشال مع النشاط. اللي بيثبت إن السجل مش بيضيع هو نسخة بتكتب على
        // السحابة وتحتفظ بطابورها على الجهاز — مش متاحة في اللاين ده.
        if (after == before) {
            println(
                "RECREATE-LOST: الدفعة اتكتبت وضاعت مع إعادة البناء ($before → $after). " +
                    "ده متوقع على نسخة العرض (مستودع في الذاكرة)؛ الضياع الحقيقي محتاج " +
                    "نسخة كتابة سحابية عشان يتقاس."
            )
        }
    }
    @Test
    fun backFromATabGoesHomeAndBackFromHomeLeavesTheApp() {
        // التطبيق ماعندهوش BackHandler خالص، فالرجوع على «الحجوزات» كان بيقفل النشاط:
        // دوسة رجوع واحدة على شاشة عادية والمستخدم برّه التطبيق. القاعدة اللي اتقررت:
        // رجوع من تاب ← الرئيسية، ورجوع من الرئيسية ← خروج (زي أي تطبيق أندرويد).
        openHome()
        tapTab("الحجوزات")
        rule.waitUntil(timeoutMillis = 15_000) { exists(hasTestTag("bookings_new")) }

        pressBack()
        rule.waitForIdle()
        assertTrue(
            "الرجوع من تاب «الحجوزات» مارجعش للرئيسية. اللي على الشاشة: " + texts().take(15),
            texts().any { it.contains("طابور النهاردة") || it.contains("حجوزات النهاردة") }
        )
        assertTrue(
            "الرجوع من تاب «الحجوزات» قفل النشاط بدل ما يرجّع للرئيسية.",
            runCatching { rule.activityRule.scenario.state }.getOrNull() != Lifecycle.State.DESTROYED
        )

        // ومن الرئيسية: الرجوع بيخرج من التطبيق.
        InstrumentationRegistry.getInstrumentation()
            .sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        Thread.sleep(1_500)
        val stateAfter = runCatching { rule.activityRule.scenario.state }.getOrNull()
        assertTrue(
            "الرجوع من الرئيسية ماخرجش من التطبيق (حالة النشاط: $stateAfter) — يعني المستخدم " +
                "محتاج يدوس رجوع أكتر من مرة عشان يطلع، أو الزر مابيعملش حاجة.",
            stateAfter == Lifecycle.State.DESTROYED
        )
    }

}
