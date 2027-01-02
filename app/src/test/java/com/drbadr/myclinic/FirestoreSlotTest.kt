package com.drbadr.myclinic

import com.drbadr.myclinic.core.CloudNotReady
import com.drbadr.myclinic.core.FirestoreSlot
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * قواعد المسح (٢/١ ٢٠٢٧) — من غير Firebase: المرشح والمسح بيتقاسوا كدوال.
 *
 * اللي بيتقاس هنا هو اللي العيب الحقيقي كان فيه: مين يقدر يبني مثيل أثناء المسح،
 * وإمتى بينشر، وإيه اللي بيحصل لو المسح فشل.
 */
class FirestoreSlotTest {

    private class Fake(val name: String)

    private class Counter {
        var n = 0
        fun next(): Fake = Fake("i" + (++n))
    }

    @Test
    fun one_instance_only() {
        val c = Counter()
        val slot = FirestoreSlot({ c.next() })
        assertSame(slot.get(), slot.get())
        assertEquals(1, c.n)
    }

    @Test
    fun the_wipe_terminates_the_old_one_and_publishes_a_cleared_one(): Unit = runBlocking {
        val c = Counter()
        val killed = mutableListOf<String>()
        val cleared = mutableListOf<String>()
        val slot = FirestoreSlot({ c.next() })
        val before = slot.get()

        val attempts = slot.wipe(
            terminate = { killed += it.name },
            clear = { cleared += it.name },
        )

        assertEquals(1, attempts)
        assertEquals(listOf(before.name), killed)
        val after = slot.get()
        assertNotSame(before, after)
        // اللي اتنضف هو نفسه اللي اتنشر — مفيش مثيل بيتنشر من غير تنضيف.
        assertEquals(listOf(after.name), cleared)
    }

    @Test
    fun nobody_builds_an_instance_while_the_wipe_is_running(): Unit = runBlocking {
        val c = Counter()
        val slot = FirestoreSlot({ c.next() })
        slot.get()
        val insideClear = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()

        val job = launch(Dispatchers.Default) {
            slot.wipe(
                terminate = { },
                clear = { insideClear.complete(Unit); release.await() },
            )
        }
        withTimeout(5_000) { insideClear.await() }

        // ده الوركر اللي بيصحى في نص المسح: لازم يوقف، مش يبني مثيل يكسر التنضيف.
        try {
            slot.get()
            fail("المثيل اتبنى والمسح شغال")
        } catch (e: CloudNotReady) {
            assertTrue(e.message!!.contains("بيتمسح"))
        }

        release.complete(Unit)
        withTimeout(5_000) { job.join() }
        slot.get()
    }

    @Test
    fun a_touched_candidate_is_killed_and_the_wipe_tries_again(): Unit = runBlocking {
        val c = Counter()
        val killed = mutableListOf<String>()
        val slot = FirestoreSlot({ c.next() })
        slot.get()
        var first = true

        val attempts = slot.wipe(
            terminate = { killed += it.name },
            clear = {
                if (first) {
                    first = false
                    // حد لمس المرشح قبل التنضيف: SDK بيرمي هنا في الحقيقة.
                    throw IllegalStateException("Persistence cannot be cleared while the firestore instance is running.")
                }
            },
        )

        assertEquals(2, attempts)
        // المرشح الأول اتقتل، والتاني هو اللي اتنشر.
        assertEquals(2, killed.size)
        assertTrue(killed[1] != slot.get().name)
    }

    @Test
    fun a_failed_wipe_publishes_nothing_and_keeps_refusing(): Unit = runBlocking {
        val c = Counter()
        val slot = FirestoreSlot({ c.next() })
        slot.get()

        try {
            slot.wipe(
                terminate = { },
                clear = { throw IllegalStateException("boom") },
            )
            fail("المسح رجع نجاح وهو فاشل")
        } catch (e: CloudNotReady) {
            assertTrue(e.message!!.contains("لسه على الجهاز"))
        }

        // ومفيش مثيل جديد بيتبني بعدها: الكاش القديم لسه على الجهاز.
        val built = c.n
        try {
            slot.get()
            fail("بنى مثيل بعد مسح فاشل")
        } catch (e: CloudNotReady) {
            assertTrue(e.message!!.contains("لسه على الجهاز"))
        }
        assertEquals(built, c.n)
    }

    @Test
    fun the_wipe_is_bounded(): Unit = runBlocking {
        val c = Counter()
        val slot = FirestoreSlot({ c.next() }, attempts = 3)
        slot.get()
        try {
            slot.wipe(terminate = { }, clear = { throw IllegalStateException("boom") })
            fail("مفيش فشل")
        } catch (e: CloudNotReady) {
            // ٣ محاولات = ٣ مرشحين جداد بعد القديم.
            assertEquals(4, c.n)
        }
    }
}
