package com.drbadr.myclinic

import com.drbadr.myclinic.core.MigrateCheck
import com.drbadr.myclinic.core.MigrateDigest
import com.drbadr.myclinic.core.MigrateGate
import com.drbadr.myclinic.core.MigrateProbe
import com.drbadr.myclinic.core.MigrateProbes
import com.drbadr.myclinic.core.MigrateStatus
import com.drbadr.myclinic.core.MigrateVerify
import com.drbadr.myclinic.core.QueuedDoc
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * بوابة «انقل للتطبيق الجديد» من غير جهاز ولا Firebase: الترتيب، والتوقف عند أول
 * أحمر، ومهلة الستين ثانية اللي بتبدأ من القراية الناجحة من السيرفر، وبصمة المستند.
 *
 * اللي مش مقيس هنا ومكتوب صريح: القراية الحقيقية من السيرفر والطابور — دي في
 * [com.drbadr.myclinic.core.CloudMigrateProbes] ومحتاجة جهاز وشبكة.
 */
class MigrateGateTest {

    private class Fake(
        var account: MigrateProbe = MigrateProbe(true, "نفس الحساب"),
        var server: MigrateProbe = MigrateProbe(true, "السيرفر تمام"),
        var inFlight: MigrateProbe = MigrateProbe(true, "مفيش حاجة في الهوا"),
        var readable: MigrateProbe = MigrateProbe(true, "الطابور بيفك"),
        var empty: MigrateProbe = MigrateProbe(true, "الطابور فاضي"),
        var payments: MigrateProbe = MigrateProbe(true, "مفيش تعارض"),
        var verifyResult: MigrateProbe = MigrateProbe(true, "قارنت ١٢٤٧ مستند · الفلوس زي بعض")
    ) : MigrateProbes {
        val calls = mutableListOf<MigrateCheck>()

        /** اللي كان في الطابور وقت فتح البوابة — بيتاخد قبل أي فحص. */
        var queue: List<QueuedDoc> = emptyList()

        /** اللي وصل لفحص التحقق، عشان نتأكد إنه بصمة الطابور مش قايمة فاضية. */
        var seenQueue: List<QueuedDoc>? = null

        override suspend fun account(): MigrateProbe {
            calls += MigrateCheck.ACCOUNT
            return account
        }

        override suspend fun server(): MigrateProbe {
            calls += MigrateCheck.SERVER
            return server
        }

        override suspend fun drainWrites(budgetMs: Long): MigrateProbe {
            calls += MigrateCheck.IN_FLIGHT
            return inFlight
        }

        override fun queueReadable(): MigrateProbe {
            calls += MigrateCheck.QUEUE_READABLE
            return readable
        }

        override fun queueEmpty(): MigrateProbe {
            calls += MigrateCheck.QUEUE_EMPTY
            return empty
        }

        override fun payments(): MigrateProbe {
            calls += MigrateCheck.PAYMENTS
            return payments
        }

        override fun queueSnapshot(): List<QueuedDoc> = queue

        override suspend fun verify(queued: List<QueuedDoc>): MigrateProbe {
            calls += MigrateCheck.VERIFY
            seenQueue = queued
            return verifyResult
        }
    }

    /** كل حاجة تمام: السبعة أخضر، والترتيب هو ترتيب التعريف بالحرف. */
    @Test
    fun allSevenGreenInOrder() = runBlocking {
        val f = Fake()
        val report = MigrateGate.run(f)
        assertEquals(MigrateCheck.values().toList(), f.calls)
        assertTrue(report.green)
        assertTrue(report.settled)
        assertFalse(report.timedOut)
        assertNull(report.firstRed)
        assertEquals(MigrateCheck.values().size, report.rows.size)
    }

    /** أول أحمر بيوقف اللي بعده، والباقي «متوقف» مش «أخضر». */
    @Test
    fun firstRedStopsTheRest() = runBlocking {
        val f = Fake(account = MigrateProbe(false, "آخر حساب فتح على الجهاز مش الحساب ده"))
        val report = MigrateGate.run(f)
        assertEquals(listOf(MigrateCheck.ACCOUNT), f.calls)
        assertFalse(report.green)
        assertTrue(report.settled)
        assertEquals(MigrateStatus.RED, report.rows[0].status)
        assertEquals("آخر حساب فتح على الجهاز مش الحساب ده", report.rows[0].detail)
        report.rows.drop(1).forEach { assertEquals(MigrateStatus.SKIPPED, it.status) }
        // «فاضي» مش «تمام»: صف متوقف مش أخضر.
        assertFalse(report.rows.all { it.status == MigrateStatus.GREEN })
    }

    /** السيرفر أحمر: مفيش أي فحص بعده بيتنفّذ (كلهم بيقروا منه). */
    @Test
    fun serverRedStopsBeforeTheReads() = runBlocking {
        val f = Fake(server = MigrateProbe(false, "السيرفر مش رادّ"))
        val report = MigrateGate.run(f)
        assertEquals(listOf(MigrateCheck.ACCOUNT, MigrateCheck.SERVER), f.calls)
        assertEquals(MigrateStatus.RED, report.rows[1].status)
        assertEquals(MigrateStatus.SKIPPED, report.rows[2].status)
    }

    /**
     * المهلة بتبدأ من القراية الناجحة: الساعة بتقفز ٦٠ ثانية بعد ما وقت القراية
     * يتسجّل، فالفحص اللي بعده بيلاقي صفر فاضل → أحمر بمهلة، ومفيش فحص بعده.
     */
    @Test
    fun timeoutAfterTheServerReadIsRedAndLeavesTheRest() = runBlocking {
        // النداء الأول هو اللي بيسجّل وقت القراية، والتاني هو اللي بيحسب الفاضل.
        var ticks = 0
        val clock = { if (ticks++ == 0) 10_000L else 70_000L }
        val f = Fake()
        val report = MigrateGate.run(f, clock = clock)
        assertEquals(listOf(MigrateCheck.ACCOUNT, MigrateCheck.SERVER), f.calls)
        assertTrue(report.timedOut)
        assertEquals(MigrateStatus.RED, report.rows[2].status)
        assertEquals(MigrateGate.TIMEOUT_TEXT, report.rows[2].detail)
        assertEquals(MigrateStatus.SKIPPED, report.rows[3].status)
        assertFalse(report.green)
    }

    /** المهلة مش من فتح الشاشة: ٥٩ ثانية عدّت والسيرفر لسه جديد = الفحص بيكمّل. */
    @Test
    fun timeoutDoesNotFireBeforeSixtySeconds() = runBlocking {
        var ticks = 0
        val clock = { if (ticks++ == 0) 10_000L else 69_000L }   // +٥٩ ثانية
        val f = Fake()
        val report = MigrateGate.run(f, clock = clock)
        assertEquals(MigrateCheck.values().size, f.calls.size)
        assertFalse(report.timedOut)
        assertTrue(report.green)
    }

    /** الطابور اللي فيه سجل بيوقف البوابة قبل ما توصل للدفعات. */
    @Test
    fun queueNotEmptyStopsBeforePayments() = runBlocking {
        val f = Fake(empty = MigrateProbe(false, "٣ سجل لسه ماطلعش للسحابة · ١ للحساب اللي فاتح"))
        val report = MigrateGate.run(f)
        assertFalse(f.calls.contains(MigrateCheck.PAYMENTS))
        assertEquals(MigrateStatus.RED, report.rows[4].status)
        assertEquals(MigrateStatus.SKIPPED, report.rows[5].status)
    }

    /**
     * التحقق الكامل بياخد بصمة الطابور **قبل** ما يفضى: بعد ما الطابور يبقى فاضي
     * مفيش حاجة نقارنها بالسيرفر، فالبصمة لازم تتاخد في أول الفحص.
     */
    @Test
    fun verifyGetsTheQueueSnapshotTakenBeforeDraining() = runBlocking {
        val f = Fake()
        f.queue = listOf(QueuedDoc("payments", "p1", mapOf("amount" to 300.0)))
        MigrateGate.run(f)
        assertEquals(MigrateCheck.VERIFY, f.calls.last())
        assertEquals(f.queue, f.seenQueue)
    }

    /** التحقق الكامل أحمر = البوابة حمرا، ومفيش حاجة بعده تتخطاه. */
    @Test
    fun verifyRedClosesTheGate() = runBlocking {
        val f = Fake(
            verifyResult = MigrateProbe(false, "١ فرق · ناقص على السيرفر: payments/p7")
        )
        val report = MigrateGate.run(f)
        assertFalse(report.green)
        assertEquals(MigrateStatus.RED, report.rows.last().status)
        assertEquals("١ فرق · ناقص على السيرفر: payments/p7", report.rows.last().detail)
    }

    /** حساب المهلة نفسه: صفر قبل القراية، والعدد بالظبط بعدها. */
    @Test
    fun remainingCountsDownFromTheServerRead() {
        assertEquals(0L, MigrateGate.remainingMs(0L, 999_999L))
        assertEquals(MigrateGate.TIMEOUT_MS, MigrateGate.remainingMs(1_000L, 1_000L))
        assertEquals(1L, MigrateGate.remainingMs(1_000L, 60_999L))
        assertEquals(0L, MigrateGate.remainingMs(1_000L, 61_000L))
    }

    /** الشاشة بترسم الصفوف وهي بتتحرك: كل فحص بيتبلّغ عنه مش بعد ما الكل يخلص. */
    @Test
    fun stepsAreReportedWhileRunning() = runBlocking {
        val f = Fake()
        val seen = mutableListOf<Int>()
        MigrateGate.run(f, onStep = { seen += it.rows.count { r -> r.status == MigrateStatus.GREEN } })
        assertTrue(seen.isNotEmpty())
        // آخر تبليغ لازم يكون السبعة كلهم أخضر.
        assertEquals(MigrateCheck.values().size, seen.last())
    }

    // ---------------------------------------------------------------- البصمة

    /**
     * البصمة مش بتتأثر بترتيب الحقول (الخريطة في كوتلن مش مرتبة)، وبتتأثر بالنوع:
     * `3` رقم مش نفس `"3"` نص. ده الفرق بين «نفس المستند» و«نفس الشكل».
     */
    @Test
    fun hashIgnoresFieldOrderAndKeepsTypes() {
        val a = linkedMapOf<String, Any?>("amount" to 300L, "note" to "دفعة", "paid" to true)
        val b = linkedMapOf<String, Any?>("paid" to true, "note" to "دفعة", "amount" to 300L)
        assertEquals(MigrateDigest.hash(a), MigrateDigest.hash(b))
        assertNotEquals(MigrateDigest.hash(a), MigrateDigest.hash(mapOf("amount" to "300", "note" to "دفعة", "paid" to true)))
        assertNotEquals(MigrateDigest.hash(a), MigrateDigest.hash(mapOf("amount" to 301L, "note" to "دفعة", "paid" to true)))
    }

    /** مستند جواه خريطة: تغيير جوه الخريطة الداخلية بيغيّر البصمة. */
    @Test
    fun hashSeesInsideNestedMaps() {
        val one = mapOf("items" to listOf(mapOf("price" to 100L, "qty" to 1L)))
        val two = mapOf("items" to listOf(mapOf("price" to 100L, "qty" to 2L)))
        assertNotEquals(MigrateDigest.hash(one), MigrateDigest.hash(two))
    }

    /** الفلوس بالقرش: `Money.piastersOf` نفسه، فـ٣٠٠٫٥٠ = ٣٠٠٥٠ قرش. */
    @Test
    fun moneyIsSummedInPiasters() {
        val payment = mapOf("amount" to 300.5)
        assertEquals(30050L, MigrateDigest.moneyOf("payments", payment))
        // مجموعة مش فلوس = صفر، مش رقم عشوائي.
        assertEquals(0L, MigrateDigest.moneyOf("patients", payment))
    }

    /**
     * **أكتر من ٢٠٠٠ سجل:** الكل بيتقرا. السقف الصامت القديم (٢٠٠٠) هو العيب اللي
     * بنصلحه — مجموعة ٢٥٠٠ مستند كانت بتتقصّ والنسخة تتحسب كاملة.
     */
    @Test
    fun everyPageIsReadPastTwoThousandRecords() = runBlocking {
        var served = 0
        val (docs, pages) = MigrateVerify.readPages(pageSize = 100) {
            if (served >= 2500) return@readPages emptyList()
            val page = (0 until 100).map { i ->
                val n = served + i
                "clinics/main2/payments/p" + n to mapOf<String, Any?>("amount" to 1.0)
            }
            served += 100
            page
        }
        assertEquals(2500, docs.size)
        assertEquals(26, pages)   // ٢٥ صفحة كاملة + صفحة فاضية بتقول «خلصنا»
    }

    /** صفحة أقل من الحجم = آخر صفحة. مفيش قراية زيادة على الفاضي. */
    @Test
    fun shortPageEndsTheRead() = runBlocking {
        val sizes = listOf(2, 2, 1)
        var i = 0
        val (docs, pages) = MigrateVerify.readPages(pageSize = 2) {
            val n = sizes[i++]
            (0 until n).map { k -> "clinics/main2/x/d" + i + "_" + k to mapOf<String, Any?>() }
        }
        assertEquals(5, docs.size)
        assertEquals(3, pages)
    }

    /**
     * عدّى سقف الصفحات = **فشل**، مش «خلص». قراية ناقصة بتتحسب كاملة هي الخطر
     * نفسه، فالسقف هنا بيرمي استثناء.
     */
    @Test
    fun tooManyPagesFailsInsteadOfTruncating() = runBlocking {
        var n = 0
        var thrown = false
        try {
            MigrateVerify.readPages(pageSize = 1) {
                listOf("clinics/main2/x/d" + (n++) to mapOf<String, Any?>())
            }
        } catch (e: IllegalStateException) {
            thrown = true
        }
        assertTrue(thrown)
    }

    /** الفرق بيتسمّى بالحقل: «amount» مش «بصمة مختلفة» وبس. */
    @Test
    fun changedFieldsNamesTheDifference() {
        assertEquals(
            "amount",
            MigrateVerify.changedFields(
                mapOf("amount" to 300L, "note" to "دفعة"),
                mapOf("amount" to 301L, "note" to "دفعة")
            )
        )
    }

    /**
     * مقارنة قيم الطابور (JSON) بقيم السيرفر: الرقم ٣ و٣٫٠ نفس الحاجة، والنص «3»
     * مش رقم.
     */
    @Test
    fun queuedValuesCompareByMeaning() {
        assertTrue(MigrateVerify.sameValue(3, 3.0))
        assertTrue(MigrateVerify.sameValue("دفعة", "دفعة"))
        assertFalse(MigrateVerify.sameValue("3", 3))
        assertFalse(MigrateVerify.sameValue(300, 301))
        assertTrue(MigrateVerify.sameValue(mapOf("a" to 1), mapOf("a" to 1.0)))
    }
}
