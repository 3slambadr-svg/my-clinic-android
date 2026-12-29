package com.drbadr.myclinic.states

import android.graphics.Bitmap
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performImeAction
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.stress.ClinicStressBase
import java.io.File
import java.io.FileOutputStream

/**
 * القاعدة المشتركة لاختبارات «حالات الجهاز» (`states/`): الراديو مقفول، التخزين بيفشل،
 * الحركة مقفولة، ومفتاح الرجوع من كل شاشة.
 *
 * كل حاجة هنا بتتقاس من برّه التطبيق: النص اللي على الشاشة، والملفات اللي على القرص،
 * وحالة الشبكة عند النظام. مفيش اختبار بيصدّق علم جوه الكود.
 *
 * **كل تأكيد على «الشاشة اتغيّرت» بيقول السبب في رسالته**، عشان الفشل يتقرا كحكم على
 * التطبيق مش كضجيج: لو الشاشة مافتتحتش، الرسالة فيها اللي كان على الشاشة.
 */
open class StatesBase : ClinicStressBase() {

    protected fun ui() = InstrumentationRegistry.getInstrumentation().uiAutomation

    /**
     * نص أمر شل. بيتقفل عشان مايسيبش واصف مفتوح، والناتج بيرجع مقصوص.
     * بيتستعمل للتشخيص بس (مين واخد التركيز، الكيبورد مفتوح ولا لأ).
     */
    protected fun shellText(cmd: String): String = runCatching {
        val pfd = ui().executeShellCommand(cmd)
        val text = java.io.FileInputStream(pfd.fileDescriptor).bufferedReader().use { it.readText() }
        pfd.close()
        text
    }.getOrDefault("")

    /**
     * اللي النظام شايفه دلوقتي عن التركيز والكيبورد — بيتطبع، مش بيتحكم بيه.
     *
     * سؤال «الرجوع راح فين؟» بيتقرا من هنا: لو الكيبورد مفتوح (`mInputShown=true`) أول
     * رجوع بيروح ليه، ولو النافذة اللي واخدة التركيز مش نشاط التطبيق يبقى المفتاح
     * ماراحش للتطبيق أصلًا.
     */
    protected fun inputFocus(): String {
        val ime = shellText("dumpsys input_method").lines().firstOrNull { it.contains("mInputShown") }?.trim() ?: "mInputShown=?"
        val win = shellText("dumpsys window").lines().firstOrNull { it.contains("mCurrentFocus") }?.trim() ?: "mCurrentFocus=?"
        return "$ime · $win"
    }

    /** أمر شل من جوه الاختبار (زي `adb shell`) — بيتقفل عشان مايسيبش واصف مفتوح. */
    protected fun shell(cmd: String) {
        runCatching { ui().executeShellCommand(cmd).close() }
    }

    /** الرئيسية ظاهرة؟ نفس الشرطين اللي في `ClinicStressBase.openHome`. */
    protected fun homeShown(): Boolean =
        texts().any { it.contains("حجوزات النهاردة") || it.contains("طابور النهاردة") }

    /** بصمة الشاشة: مجموعة النصوص اللي عليها دلوقتي. بتفرّق «الشاشة اتغيّرت» من «ماحصلش حاجة». */
    protected fun signature(): Set<String> = texts().toSet()

    /** نص خطأ ظاهر على الشاشة، أو null. أي واحد منهم معناه إن الشاشة مافتحتش صح. */
    protected fun screenError(): String? = ERROR_TEXTS.firstOrNull { e -> texts().any { it.contains(e) } }

    /**
     * «الشاشة دي فتحت» — بمعيارين مع بعض: الشاشة اتغيّرت عن اللي قبلها، ومفيش نص خطأ.
     * بيرمي برسالة فيها اللي على الشاشة، مش «false».
     */
    protected fun awaitScreenChanged(what: String, before: Set<String>, timeoutMs: Long = NAV_SETTLE_MS) {
        val changed = awaitCondition(timeoutMs) { signature() != before && screenError() == null }
        if (!changed) {
            throw AssertionError(
                "«$what» مافتحتش: الشاشة زي ما هي بعد ${timeoutMs / 1000} ثانية، أو فيها خطأ. " +
                    "اللي على الشاشة دلوقتي: ${texts().take(30)}"
            )
        }
    }

    /**
     * رجوع للرئيسية زي المستخدم: لحد ٣ دوسات، مع عدّاد.
     *
     * ليه مش دوسة واحدة: أي خانة بحث في التركيز بتاخد أول رجوع عشان تقفل الكيبورد —
     * ده سلوك أندرويد، والمستخدم بيدوس تاني. اللي بيتقاس هو إن الشاشة ترجع، والعدّاد
     * بيقول كام دوسة؛ لو بقى ٣ كل مرة يبقى فيه حاجة بتبلع الرجوع، وده اللي لازم يبان.
     */
    protected fun backToHome(what: String, maxPresses: Int = 3): Int {
        // الكيبورد الأول: أي خانة في التركيز بتاخد أول رجوع، وده سلوك أندرويد مش عيب
        // تطبيق. بنقفله بالإجراء بتاعه قبل ما ندوس، فالرجوع اللي بعد كده للتطبيق.
        runCatching {
            rule.onAllNodes(androidx.compose.ui.test.hasSetTextAction()).onFirst()
                .performImeAction()
        }
        rule.waitForIdle()
        // تشخيص، مش حكم: اللي النظام شايفه قبل أي دوسة وبعد كل دوسة.
        val trace = StringBuilder("قبل: " + inputFocus())
        var presses = 0
        while (presses < maxPresses && !homeShown()) {
            pressBack()
            presses++
            trace.append(" · بعد #" + presses + ": " + inputFocus())
            if (awaitCondition(PRESS_SETTLE_MS) { homeShown() }) break
        }
        if (!homeShown()) {
            throw AssertionError(
                "الرجوع من «$what» ماوصلش للرئيسية بعد $presses دوسات. " +
                    "التركيز: $trace. اللي على الشاشة دلوقتي: " + texts().take(30)
            )
        }
        return presses
    }

    /** الرجوع للرئيسية من أي شاشة، وبيرمي لو مارجعتش. */
    protected fun awaitHome(what: String, timeoutMs: Long = NAV_SETTLE_MS) {
        if (!awaitCondition(timeoutMs) { homeShown() }) {
            throw AssertionError(
                "الرجوع من «$what» ماوصلش للرئيسية خلال ${timeoutMs / 1000} ثانية. " +
                    "اللي على الشاشة دلوقتي: ${texts().take(30)}"
            )
        }
    }

    /** صورة الشاشة على القرص، عشان اللانة تسحبها كدليل. بترجع المسار أو null. */
    protected fun shot(name: String): String? = runCatching {
        val bmp: Bitmap = ui().takeScreenshot() ?: return null
        val dir = File(
            InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null),
            "stress"
        ).apply { mkdirs() }
        val f = File(dir, "$name.png")
        FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        f.absolutePath
    }.getOrNull()

    /** شاشات الدرج اللي بنمشي عليها — الأسماء من `Shell.kt` (`DrawerRow`)، من غير اختراع. */
    protected val drawerScreens = listOf("المدفوعات", "المصروفات", "مستلزمات العيادة", "التقارير", "الإعدادات")

    companion object {
        /** نصوص الخطأ اللي الشاشات بتكتبها — من `paths.json` (`expect.forbid`) حرفيًا. */
        val ERROR_TEXTS = listOf("حصل خطأ في الشاشة", "مش مسموح", "مفيش صلاحية")
    }
}
