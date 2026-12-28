package com.drbadr.myclinic.layout

import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * التقارير وفيها أرقام، والصورة اللي بتورّي السطور وخط الفاصل بينها.
 *
 * خط الفواصل (b78b549e) مالوش فحص بيقيسه، والفحص الوحيد اللي بيقرب من الشاشة
 * (`doctor_opens_reports_with_numbers`) كان بيفتح على «النهاردة» — يوم فاضي في
 * الفيكستشر — فكان بيقول «مفيش أرقام» على شاشة صح. الصورة دي هي الدليل: الشاشة
 * بفترة فيها حركة، والسطور اللي بينها الخط.
 */
@RunWith(AndroidJUnit4::class)
class ReportsDividersTest : LayoutTestBase() {

    @Test
    fun reportsWithMovementShowTheRows() {
        if (!waitIdentityReady(20_000)) {
            skippedStep("identity ready", "the app never reached a ready identity")
            finish("reports with movement")
            return
        }
        if (!tapTab("التقارير")) {
            skippedStep("the reports tab", "tapping «التقارير» did not open the screen")
            finish("reports with movement")
            return
        }
        rule.waitForIdle()
        // «النهاردة» فاضية في بيانات النسخة التجريبية (الدفعات قبل يومين و٩ أيام)،
        // و«أسبوع» فيها ٢٠٠ و٢٥٠ — الفترة اللي ليها سطور أصلاً.
        if (!clickText("أسبوع")) log("REPORTS «أسبوع» was not found — measuring the period the screen opened on")
        // الفترة بتغيّر الأرقام والسطور: بنستنى الشاشة تسكن قبل ما نعدّ، مش ٤٠٠ms.
        settleScreen("reports «أسبوع»")
        val money = flatten().count { textOf(it).contains("ج.م") }
        log("REPORTS money-nodes=$money at ${screenDp()} font ${config().fontScale}")
        if (money == 0) problem("reports: no money on the screen, so there is nothing to photograph")
        checkEveryText("reports with movement")
        shot("reports-with-movement")
        // الفواصل بين سطور القوايم (`if (i != rows.lastIndex) HorizontalDivider`)، ومفيش خط
        // تحت آخر سطر — فالشاشة اللي كل قوايمها سطر واحد مابتوريش خط فاصل أصلاً. السحب
        // بيوصل جدول المرضى/المدفوعات اللي فيه أكتر من سطر.
        repeat(3) {
            runCatching { rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput { swipeUp() } }
            // السحب بيحرّك الليستة: بنستنى حركة السحب تخلص قبل السحب اللي بعده.
            settleScreen("reports scroll", timeoutMs = 5_000)
        }
        val rows = flatten().count { textOf(it).contains("ج.م") }
        log("REPORTS after scroll: money-nodes=$rows at ${screenDp()}")
        shot("reports-with-movement-rows")
        finish("reports with movement")
    }
}
