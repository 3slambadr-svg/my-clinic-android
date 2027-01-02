package com.drbadr.myclinic

import android.content.Context
import android.util.Base64
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.SecretVault
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * **كام مرة بيتفك تشفير الطابور؟** (٢/١) — الرقم اللي بيشرح تعليق المدفوعات.
 *
 * `Outbox.readQueue` بتفك تشفير الطابور (Keystore: `Cipher.getInstance` + `init` +
 * `doFinal`). الشاشة بتسأل عن حالة كل سطر، وكل سؤال كان بيقرا الطابور — فطابور فيه
 * ١٢٠ دفعة كان بيتفك مئات المرات وانت بتفتح الشاشة.
 *
 * الاختبار بيقيس الرقمين على **نفس البناء**:
 *  - «قبل»: النص المخزّن بيتغيّر قبل كل نداء (يعني كل قراية = فك تشفير حقيقي).
 *  - «بعد»: ٢٤٠ نداء على نفس النص — الكاش في `readQueue` بيخلّيها **مرة واحدة**.
 *
 * اللي مابيقيسهوش: زمن الفك بالمللي ثانية (Robolectric ماعندهاش Keystore) — بس عدد
 * المرات هو اللي بيتحكم في الزمن، وده اللي بيتقاس هنا.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class KeystoreOpensTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    private fun prefs() = ctx().getSharedPreferences("outbox", Context.MODE_PRIVATE)

    /** نص «مشفّر» بالشكل اللي `EncryptedPrefs` بتعرفه: بادئة `v1:` + base64. */
    private fun sealed(tag: Int): String =
        "v1:" + Base64.encodeToString(ByteArray(48) { (it + tag).toByte() }, Base64.NO_WRAP)

    @Before
    fun setUp() {
        Outbox.init(ctx())
        Outbox.clear()
    }

    @Test
    fun theQueueIsDecryptedOncePerChangeNotOncePerRow() {
        // (أ) «قبل»: ٢٤٠ نداء، والنص بيتغيّر قبل كل واحد — كل قراية فك تشفير.
        SecretVault.opens.set(0)
        repeat(240) { i ->
            prefs().edit().putString("queue", sealed(i)).commit()
            Outbox.pendingIds("payments")
        }
        val uncached = SecretVault.opens.get()
        assertEquals("كل قراية على نص جديد لازم تفك مرة", 240L, uncached)

        // (ب) «بعد»: نص واحد ثابت، ٢٤٠ نداء — الكاش بيفك مرة واحدة بس.
        prefs().edit().putString("queue", sealed(999)).commit()
        SecretVault.opens.set(0)
        repeat(240) { Outbox.pendingIds("payments") }
        val cached = SecretVault.opens.get()
        assertEquals("الطابور المفكوك بيتكاش، فـ٢٤٠ نداء = فك واحد", 1L, cached)
    }

    @Test
    fun everyQueueReaderGoesThroughTheSameCache() {
        prefs().edit().putString("queue", sealed(5)).commit()
        SecretVault.opens.set(0)
        // نفس الدوال اللي الشاشات والمستودع بينادوها: pendingIds/pendingDeletes
        // (writeState)، all() (overlayPending)، وcount (refreshQueue).
        repeat(50) {
            Outbox.pendingIds("payments")
            Outbox.pendingDeletes("payments")
            Outbox.all()
            Outbox.pendingCount()
        }
        assertEquals("كل القُرّاء لازم يشاركوا نفس الكاش", 1L, SecretVault.opens.get())
    }
}
