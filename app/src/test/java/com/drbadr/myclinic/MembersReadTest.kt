package com.drbadr.myclinic

import com.drbadr.myclinic.core.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * قايمة المستخدمين للمدير بس.
 *
 * قاعدة `users` بقت (١/١) «أدمن أو صاحب المستند»، وقواعد Firestore مش فلاتر: قراءة
 * المجموعة كلها من حساب مساعد مش بترجع له مستنداته — بترجع PERMISSION_DENIED
 * للاستعلام كله. الشاشة كانت هتقول «القراءة فشلت»، وده بيوهم إن فيه عطل في الشبكة
 * بدل ما يقول الحقيقة.
 *
 * الكارت نفسه مابيترسمش لغير المدير (`SettingsPage.kt`: `if (isAdmin) UsersCard(...)`)،
 * والحاجز ده بيمنع أي باب جديد يفتح الاستعلام من غير ما يسأل.
 */
class MembersReadTest {

    @Test
    fun theAdminMayReadTheList() {
        assertNull(SettingsStore.membersRefusal(isAdmin = true))
    }

    @Test
    fun anAssistantGetsAReasonNotAPermissionError() {
        assertEquals("قايمة المستخدمين والصلاحيات للمدير بس", SettingsStore.membersRefusal(isAdmin = false))
    }
}
