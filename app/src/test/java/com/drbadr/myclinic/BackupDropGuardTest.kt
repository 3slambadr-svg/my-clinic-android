package com.drbadr.myclinic

import com.drbadr.myclinic.core.droppedCounts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * قرار «النسخة دي ناقصة، ماترفعهاش».
 *
 * الحارس بيقارن عدد السيرفر في النسخة الجديدة بعدد النسخة اللي قبلها (من وصفها،
 * `srv=...`). القرار ده هو آخر خط دفاع: لو غلط، نسخة ناقصة ترفع وتتحسب كاملة،
 * والاسترجاع منها بيمسح سجلات حقيقية.
 */
class BackupDropGuardTest {

    @Test
    fun `مجموعة قلّت بتوقف النسخة`() {
        val prev = mapOf("bookings" to 92, "payments" to 121)
        val now = mapOf("bookings" to 92, "payments" to 118)
        assertEquals(mapOf("payments" to (118 to 121)), droppedCounts(prev, now))
    }

    @Test
    fun `الزيادة أو الثبات مش نقص`() {
        val prev = mapOf("patients" to 101, "visits" to 183)
        val now = mapOf("patients" to 101, "visits" to 184)
        assertTrue(droppedCounts(prev, now).isEmpty())
    }

    @Test
    fun `مجموعة جديدة مالهاش وصف قديم مابتتحسبش نقص`() {
        // أول نسخة بعد إضافة مجموعة: مفيش مقارنة، ومش معنى إنها مش في الوصف إنها ضاعت.
        val prev = mapOf("bookings" to 92)
        val now = mapOf("bookings" to 92, "stores" to 2)
        assertTrue(droppedCounts(prev, now).isEmpty())
    }

    @Test
    fun `الوصف الفاضي (أول نسخة) مايمنعش`() {
        assertTrue(droppedCounts(emptyMap(), mapOf("bookings" to 0)).isEmpty())
    }

    @Test
    fun `الصفر بعد رقم حقيقي هو النقص اللي بيمسك`() {
        // ده بالظبط اللي حصل في نسخة ١:٢٦ النهاردة: expenses 11 → 0.
        val prev = mapOf("expenses" to 11, "stores" to 2, "storePays" to 3)
        val now = mapOf("expenses" to 0, "stores" to 2, "storePays" to 3)
        assertEquals(mapOf("expenses" to (0 to 11)), droppedCounts(prev, now))
    }
}
