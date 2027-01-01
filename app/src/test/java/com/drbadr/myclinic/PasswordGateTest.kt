package com.drbadr.myclinic

import com.drbadr.myclinic.core.NewPasswordGate
import com.drbadr.myclinic.core.PasswordChange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * القفل اللي وقف العيادة ١/١: الدكتور على شاشة الباسورد الإجبارية، التغيير فشل،
 * ومكانش فيه مخرج. اللي بيتقاس هنا القرارات نفسها، مش Firebase.
 */
class PasswordGateTest {

    // ---- السبب الجذري: الإيميل ----

    @Test
    fun empty_identity_email_takes_the_account_email() {
        // صاحب العيادة من غير مستند عضوية بياخد `Ready(uid, "", …)`، فالـreauthenticate
        // كان بيتخطى خالص و`updatePassword` ترجع requires-recent-login.
        assertEquals("doc@clinic.com", PasswordChange.mailFor("", "doc@clinic.com"))
    }

    @Test
    fun a_known_identity_email_wins() {
        assertEquals("me@clinic.com", PasswordChange.mailFor("me@clinic.com", "other@clinic.com"))
    }

    @Test
    fun no_email_anywhere_stays_empty_not_null() {
        assertEquals("", PasswordChange.mailFor("", null))
    }

    // ---- المخرج ----

    @Test
    fun a_wrong_old_password_does_not_open_the_door() {
        assertFalse(PasswordChange.skipAllowed("ERROR_WRONG_PASSWORD"))
        assertFalse(PasswordChange.skipAllowed("ERROR_INVALID_CREDENTIAL"))
    }

    @Test
    fun every_other_failure_leaves_a_way_out() {
        assertTrue(PasswordChange.skipAllowed("ERROR_REQUIRES_RECENT_LOGIN"))
        assertTrue(PasswordChange.skipAllowed("ERROR_TOO_MANY_REQUESTS"))
        assertTrue(PasswordChange.skipAllowed("ERROR_NETWORK_REQUEST_FAILED"))
        assertTrue(PasswordChange.skipAllowed(""))
    }

    // ---- الشاشة بتعدّي ----

    @Test
    fun after_skipping_the_screen_is_gone_for_this_run() {
        // cloud = false (مفيش pwdv2) و local = false (ماعملهوش على الجهاز) — وبرضه مابيقفلش.
        assertTrue(NewPasswordGate.shouldShow(false, false, deferred = true) == false)
    }

    @Test
    fun without_skipping_the_screen_still_shows() {
        assertTrue(NewPasswordGate.shouldShow(false, false, deferred = false))
    }

    @Test
    fun a_known_password_or_a_dead_read_never_blocks() {
        assertFalse(NewPasswordGate.shouldShow(true, false, false))
        assertFalse(NewPasswordGate.shouldShow(null, false, false))
    }
}
