package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.HomeScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * دوسة واحدة على زرار الطابور في الشاشة الرئيسية.
 *
 * اللي كان بيحصل على `8618050`: الكتابة بتحصل، والمستودع بيتقدّم، **والشاشة مابتترسمش**
 * — فالصف بيفضل على حالته والدكتور يقول «مش شغالين». الشاشة مابترسمش لأن `HomeScreen`
 * مابتقراش `state.revision`، والمرآة قايمة عادية مش observable.
 *
 * فالاختبار ده بيقيس حاجتين مع بعض: المستودع اتحرك (ده كان بيحصل من الأول)، والشاشة
 * ورت الحركة (ده اللي كان ناقص). التاني هو اللي بيفشل قبل التصليح.
 */
@RunWith(AndroidJUnit4::class)
class HomeQueueTapTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap())
    }

    private fun render(content: @Composable () -> Unit) {
        rule.setContent { MaterialTheme { content() } }
        rule.waitForIdle()
    }

    @Test
    fun theQueueRowShowsTheMoveAfterOneTap() {
        val s = doctor()
        val today = LocalDate.now()
        assertEquals(
            "النسخة التجريبية فيها حجزين محجوزين النهاردة — الاختبار مبني عليهم",
            2,
            s.repo.bookingsOn(today).count { it.status == BookingStatus.BOOKED }
        )
        render { HomeScreen(s) }

        // الزرار في السطر المحجوز مكتوب عليه الحالة اللي بعدها: «وصل».
        rule.onAllNodesWithText("وصل")[0].performScrollTo().performClick()
        rule.waitForIdle()

        assertEquals(
            "الدوسة لازم تكون كتبت الحالة الجديدة في المستودع — واحدة بس",
            1,
            s.repo.bookingsOn(today).count { it.status == BookingStatus.ARRIVED }
        )
        assertTrue(
            "والصف لازم يوري الحالة الجديدة: الزرار اللي بعده «دخل». " +
                "من غير قراءة state.revision الصف بيفضل على «وصل» والدوسة تبان ميتة",
            rule.onAllNodesWithText("دخل").fetchSemanticsNodes().isNotEmpty()
        )
    }

    /** الكلمات الأربعة في المتابعات لازم تبقى أزرار بإيد: 48dp على الأقل. */
    @Test
    fun theFollowUpActionsAreFullSizeTargets() {
        render { HomeScreen(doctor()) }
        for (label in listOf("حضر", "لم يحضر", "إلغاء المتابعة", "فتح")) {
            rule.onAllNodesWithText(label)[0].performScrollTo().assertHeightIsAtLeast(48.dp)
        }
    }
}
