package com.drbadr.myclinic.states

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * مفتاح الرجوع من **كل** شاشة. التطبيق كله فيه `BackHandler` واحد (`App.kt:1232`)،
 * وشرطه `canGoBack` (`App.kt:558`). الاختبار بيمشي على الشاشات اللي بتفتح من التابات
 * ومن الدرج ويدوس رجوع، والحكم: الرئيسية ظهرت — مش «الشاشة اختفت» ومش «التطبيق قفل».
 *
 * ليه ده مهم في عيادة: الدكتور بيدوس رجوع بإيد واحدة وهو واقف. لو الشاشة مارجعتش،
 * أو التطبيق قفل، الشغل اللي على الشاشة بيروح.
 */
class BackFromEveryScreenTest : StatesBase() {

    @Test
    fun backFromEveryTabReturnsHome() {
        for (label in listOf("الحجوزات", "المرضى", "التقارير", "المزيد")) {
            openHome()
            val before = signature()
            tapTab(label)
            awaitScreenChanged("تاب «$label»", before)
            shot("back-tab-" + label.hashCode())
            pressBack()
            awaitHome("تاب «$label»")
        }
        assertTrue("الرئيسية ظاهرة بعد الرجوع من كل تاب", homeShown())
    }

    @Test
    fun backFromEveryDrawerScreenReturnsHome() {
        for (label in drawerScreens) {
            openHome()
            val before = signature()
            openMoreRow(label)
            awaitScreenChanged("«$label» من «المزيد»", before)
            shot("back-screen-" + label.hashCode())
            pressBack()
            awaitHome("«$label»")
        }
        assertTrue("الرئيسية ظاهرة بعد الرجوع من كل شاشة في الدرج", homeShown())
    }
}
