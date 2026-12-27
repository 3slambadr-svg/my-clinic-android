package com.drbadr.myclinic.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.Drug
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.settings.MedicinesCard
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * «قائمة الأدوية» لازم تعرض اللي في السحابة، مش نسخة اتاخدت مرة واحدة.
 *
 * الدكتور بعت صورة الكارت فاضي («+ دوا» وبس) والقايمة في الصفحة مليانة. السبب في
 * التطبيق: القايمة مش observable، والكارت كان بياخد نسخة بعدّاد جوّاه بيتغيّر بس لما
 * هو يضيف/يمسح. أي قراية جديدة من السحابة — دوا اتضاف من الصفحة، أو التحميل خلص بعد
 * ما الكارت اترسم — مكانتش توصل له أبداً، والشاشة تفضل فاضية على طول.
 *
 * الفحص بيعمل اللي بيحصل بالظبط: الكارت بيتفتح وهو فاضي، وبعدها الدوا بيوصل المستودع
 * والشاشة مفتوحة — من غير ما حد يخرج ويدخل. قبل الإصلاح الكارت بيفضل فاضي.
 */
@RunWith(AndroidJUnit4::class)
class MedicinesRefreshTest {

    @get:Rule
    val rule = createComposeRule()

    /** دوا مش موجود في القايمة التجريبية — عشان اللي بيتقاس هو اللي وصل، مش اللي كان. */
    private val arriving = "Ibuprofen 400"

    @Test
    fun aDrugThatArrivesWhileTheCardIsOpenShowsUp() {
        val repo = DemoRepo(canBrowsePatients = true)
        val state = AppState(demo = true, initialRepo = repo)

        rule.setContent {
            MaterialTheme {
                MedicinesCard(state, state.revision) { }
            }
        }
        rule.waitForIdle()
        assertTrue(
            "«$arriving» كان في القايمة من الأول — الفحص مش بيقيس وصول حاجة",
            rule.onAllNodesWithText(arriving, substring = true).fetchSemanticsNodes().isEmpty()
        )

        // زي ما الصفحة بتكتب دوا والسحابة تنزّله: المستودع بيتغيّر والكارت مفتوح.
        repo.addDrug(Drug("dr_arriving", arriving, "", 0.0, true))
        state.bumpRevision()
        rule.waitForIdle()

        assertTrue(
            "الدوا وصل المستودع والشاشة المفتوحة لسه بتقول «القايمة فاضية» — " +
                "الكارت بيقرا القايمة مرة واحدة ومش بيتابع قراية الشاشة",
            rule.onAllNodesWithText(arriving, substring = true).fetchSemanticsNodes().isNotEmpty()
        )
    }
}
