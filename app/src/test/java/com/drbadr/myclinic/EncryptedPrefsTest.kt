package com.drbadr.myclinic

import com.drbadr.myclinic.core.EncryptedPrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * عقد التخزين المشفّر — من غير جهاز ومن غير Keystore.
 *
 * اللي بيتقاس هنا هو [EncryptedPrefs.plan] بس، لأنها القرار كله: إيه اللي القارئ
 * بيشوفه، وإيه اللي بيتكتب تاني، وإيه اللي يتحفظ جانبًا. الـI/O حواليها تلات سطور.
 *
 * **القاعدة اللي التستات دي موجودة عشانها:** مفيش حالة واحدة بتضيّع بيانات.
 * الطابور فيه دفعات اتاخدت من مرضى ومش وصلت السحابة، والكاش فيه بيانات الحساب.
 * لو الفك فشل، أسوأ حاجة مقبولة إن القارئ يشوف «مفيش» والبيانات تفضل على الجهاز.
 */
class EncryptedPrefsTest {

    /** تشفير بسيط للتست: عكس الحروف + بادئة. بيفك اللي هو شفّره بس. */
    private class FakeSealer(private val key: Char = 'k') : EncryptedPrefs.Sealer {
        override fun seal(plain: String): String? =
            plain.map { (it.code xor key.code).toChar() }.joinToString("")

        override fun open(blob: String): String? = try {
            blob.map { (it.code xor key.code).toChar() }.joinToString("")
        } catch (e: Exception) {
            null
        }
    }

    /** تشفير مش متاح على الجهاز (مفيش Keystore). */
    private object DeadSealer : EncryptedPrefs.Sealer {
        override fun seal(plain: String): String? = null
        override fun open(blob: String): String? = null
    }

    /**
     * بيشفّر، وبعدين بيفك غلط — يعني «المفتاح مش بيفكها».
     *
     * ده مش سيناريو نظري: مفتاح Keystore بيتمسح لو المستخدم شال قفل الشاشة أو
     * التطبيق اتنسخ لجهاز تاني.
     */
    private object WrongKeySealer : EncryptedPrefs.Sealer {
        override fun seal(plain: String): String? = FakeSealer('k').seal(plain)
        override fun open(blob: String): String? = null
    }

    @Test
    fun nothingStoredMeansNothingToDo() {
        val p = EncryptedPrefs.plan(null, FakeSealer())
        assertNull(p.text)
        assertNull(p.rewrite)
        assertNull(p.sideCopy)
        assertFalse(p.unreadable)
    }

    @Test
    fun oldPlainTextIsReadableAndMigrates() {
        val raw = """[{"collection":"payments","id":"p1","amount":50}]"""
        val p = EncryptedPrefs.plan(raw, FakeSealer())
        // القارئ بيشوف نصه بالحرف.
        assertEquals(raw, p.text)
        // والترحيل مكتوب، ومتحقَّق: اللي اتحفظ بيفك لنفس النص.
        assertNotNull(p.rewrite)
        assertTrue(p.rewrite!!.startsWith(EncryptedPrefs.PREFIX))
        assertEquals(raw, FakeSealer().open(p.rewrite!!.removePrefix(EncryptedPrefs.PREFIX)))
        // ومفيش نسخة جانبية: مفيش حاجة ضاعت.
        assertNull(p.sideCopy)
    }

    @Test
    fun migratedValueReadsBackAsTheSameText() {
        val raw = "دفعة ٥٠ ج.م لأحمد محمود"
        val first = EncryptedPrefs.plan(raw, FakeSealer())
        val again = EncryptedPrefs.plan(first.rewrite, FakeSealer())
        assertEquals(raw, again.text)
        assertNull(again.rewrite)   // اترحّل خلاص، مايتكتبش تاني كل قراءة
    }

    @Test
    fun withoutEncryptionThePlainTextStaysAndIsStillReadable() {
        val raw = """{"uid":"u1","role":"admin"}"""
        val p = EncryptedPrefs.plan(raw, DeadSealer)
        assertEquals(raw, p.text)
        // **مفيش ترحيل**: لو شفّرناه بمفتاح مش متاح، القراءة الجاية تبقى فاضية.
        assertNull(p.rewrite)
        assertNull(p.sideCopy)
    }

    @Test
    fun aSealThatDoesNotOpenBackIsNotWritten() {
        // بيشفّر، بس الفك بيرجّع نص تاني (أو مفيش). القاعدة: مانكتبش اللي مش متحقَّق منه.
        val liar = object : EncryptedPrefs.Sealer {
            override fun seal(plain: String): String? = "not-really"
            override fun open(blob: String): String? = "something else"
        }
        val raw = "زيارة ٢٠٠"
        val p = EncryptedPrefs.plan(raw, liar)
        assertEquals(raw, p.text)
        assertNull(p.rewrite)
    }

    @Test
    fun encryptedTextReadsBack() {
        val sealed = EncryptedPrefs.PREFIX + FakeSealer().seal("بيانات")!!
        val p = EncryptedPrefs.plan(sealed, FakeSealer())
        assertEquals("بيانات", p.text)
        assertNull(p.rewrite)
        assertNull(p.sideCopy)
        assertFalse(p.unreadable)
    }

    @Test
    fun aCipherTheKeyCannotOpenIsKeptAsideAndNeverDeleted() {
        val sealed = EncryptedPrefs.PREFIX + FakeSealer('k').seal("دفعة ٣٠٠")!!
        val p = EncryptedPrefs.plan(sealed, WrongKeySealer)
        // القارئ بيشوف «مفيش» — بس البيانات لسه على الجهاز.
        assertNull(p.text)
        assertTrue(p.unreadable)
        // المشفّر بيتحفظ جانبًا بالحرف، عشان مايتوهش لو المفتاح رجع.
        assertEquals(sealed, p.sideCopy)
        // **ومفيش أي حقل بيقول «امسح»** — ده اللي الطابور بيتحمّل عليه.
        assertNull(p.rewrite)
    }

    @Test
    fun noInputEverLosesTheOnlyCopy() {
        // الخاصية اللي الملف كله موجود عشانها: لو القارئ مالقاش حاجة، يبقى فيه نسخة
        // محفوظة (أو مكنش فيه حاجة من الأصل).
        val cases = listOf(
            null,
            "",
            "نص قديم",
            EncryptedPrefs.PREFIX + FakeSealer().seal("مشفّر")!!,
            EncryptedPrefs.PREFIX + "مشفّر-بمفتاح-تاني"
        )
        val sealers = listOf(FakeSealer(), DeadSealer, WrongKeySealer)
        for (raw in cases) for (s in sealers) {
            val p = EncryptedPrefs.plan(raw, s)
            if (p.text == null) {
                assertTrue(
                    "ضاعت قيمة: raw=$raw sealer=${s::class.simpleName}",
                    p.sideCopy != null || raw == null
                )
            }
        }
    }

    // ---- الكتابة فوق قيمة موجودة ----

    @Test
    fun a_write_over_a_cipher_the_key_cannot_open_keeps_it_aside() {
        val old = EncryptedPrefs.PREFIX + FakeSealer('k').seal("دفعة ٣٠٠")!!
        val w = EncryptedPrefs.planWrite(old, "دفعة ٤٠٠", WrongKeySealer)
        // الأصل بيتحفظ جانبًا، والجديد هو اللي بيتكتب.
        assertEquals(old, w.sideCopy)
        assertTrue(w.value.startsWith(EncryptedPrefs.PREFIX))
    }

    @Test
    fun a_write_over_a_readable_cipher_keeps_nothing_aside() {
        val sealer = FakeSealer()
        val old = EncryptedPrefs.PREFIX + sealer.seal("قديم")!!
        val w = EncryptedPrefs.planWrite(old, "جديد", sealer)
        assertNull(w.sideCopy)
        assertEquals("جديد", sealer.open(w.value.removePrefix(EncryptedPrefs.PREFIX)))
    }

    @Test
    fun a_write_over_plain_text_keeps_nothing_aside() {
        assertNull(EncryptedPrefs.planWrite("نص قديم", "جديد", FakeSealer()).sideCopy)
        assertNull(EncryptedPrefs.planWrite(null, "جديد", FakeSealer()).sideCopy)
    }

    @Test
    fun when_encryption_is_unavailable_a_cipher_on_disk_is_still_kept() {
        // مفيش Keystore: الجديد بيتكتب نص عادي، **والقديم المشفّر مايتلغي‌ش**.
        val old = EncryptedPrefs.PREFIX + FakeSealer().seal("مشفّر")!!
        val w = EncryptedPrefs.planWrite(old, "نص جديد", DeadSealer)
        assertEquals(old, w.sideCopy)
        assertEquals("نص جديد", w.value)
    }
}
