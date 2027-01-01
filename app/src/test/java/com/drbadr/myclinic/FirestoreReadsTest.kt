package com.drbadr.myclinic

import com.drbadr.myclinic.core.ServicePrices
import com.drbadr.myclinic.core.skipServerRead
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * قرارات توفير قراءات فايرستور (٣٠/١٢ — حصة اليوم خلصت ٠٩:٠٠).
 *
 * القاعدتين دول هما الفرق بين ~٩٥ ألف قراءة في اليوم و~٤٠ ألف. أي تعديل فيهم لازم
 * يكسر تست هنا قبل ما يوصل الدكتور.
 */
class FirestoreReadsTest {

    private val listened = setOf("patients", "bookings", "services")

    @Test
    fun a_listened_collection_with_cache_rows_skips_the_server_read() {
        assertTrue(skipServerRead("patients", listened, mapOf("patients" to 120), liveWired = true))
    }

    @Test
    fun with_no_listeners_wired_the_server_read_stays() {
        // الهارنس وسيناريوهات من غير مستمعين: القراية الكاملة هي اللي بتجيب الجديد.
        assertFalse(skipServerRead("patients", listened, mapOf("patients" to 120), liveWired = false))
    }

    @Test
    fun a_fresh_device_still_reads_the_whole_collection() {
        // كاش صفر = الجهاز ماشافش تاريخ العيادة؛ المستمع بيسحب نافذته بس، فمن غير
        // القراية دي المريض القديم ماكانش هيظهر خالص.
        assertFalse(skipServerRead("patients", listened, mapOf("patients" to 0), liveWired = true))
        assertFalse(skipServerRead("patients", listened, emptyMap(), liveWired = true))
    }

    @Test
    fun a_collection_without_a_listener_is_always_read() {
        assertFalse(skipServerRead("expenses", setOf("patients"), mapOf("expenses" to 400), liveWired = true))
    }

    @Test
    fun service_prices_are_checked_once_a_day_not_every_sweep() {
        val now = 1_000_000_000_000L
        val hour = 60L * 60L * 1000L
        assertFalse("آخر فحص قبل ٣٠ دقيقة مايتعادش", ServicePrices.dueForCheck(now - hour / 2, now))
        assertFalse("قبل ٢٣ ساعة مايتعادش", ServicePrices.dueForCheck(now - 23 * hour, now))
        assertTrue("بعد ٢٤ ساعة يتعاد", ServicePrices.dueForCheck(now - 24 * hour, now))
        assertTrue("أول مرة (مفيش وقت محفوظ)", ServicePrices.dueForCheck(0L, now))
    }
}
