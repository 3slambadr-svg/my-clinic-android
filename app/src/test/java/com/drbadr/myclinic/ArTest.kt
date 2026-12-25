package com.drbadr.myclinic

import com.drbadr.myclinic.core.Ar
import org.junit.Assert.assertEquals
import org.junit.Test

/** الحالات الخمسة في العدّ العربي: 0، 1، 2، 3-10، 11+. */
class ArTest {

    @Test
    fun payments() {
        assertEquals("مفيش دفعات", Ar.payments(0))
        assertEquals("دفعة واحدة", Ar.payments(1))
        assertEquals("دفعتين", Ar.payments(2))
        assertEquals("3 دفعات", Ar.payments(3))
        assertEquals("10 دفعات", Ar.payments(10))
        assertEquals("11 دفعة", Ar.payments(11))
        assertEquals("200 دفعة", Ar.payments(200))
    }

    @Test
    fun paymentsRecorded() {
        assertEquals("دفعتين مسجلتين", Ar.paymentsRecorded(2))
        assertEquals("3 دفعات مسجلة", Ar.paymentsRecorded(3))
        assertEquals("12 دفعة مسجلة", Ar.paymentsRecorded(12))
    }

    @Test
    fun debtors() {
        assertEquals("مريض واحد عليه فلوس", Ar.debtors(1))
        assertEquals("مريضين عليهم فلوس", Ar.debtors(2))
        assertEquals("6 مرضى عليهم فلوس", Ar.debtors(6))
        assertEquals("15 مريض عليهم فلوس", Ar.debtors(15))
    }

    @Test
    fun prescriptions() {
        assertEquals("روشتة واحدة", Ar.prescriptions(1))
        assertEquals("روشتين", Ar.prescriptions(2))
        assertEquals("4 روشتات", Ar.prescriptions(4))
        assertEquals("11 روشتة", Ar.prescriptions(11))
    }

    @Test
    fun items() {
        assertEquals("صنف واحد", Ar.items(1))
        assertEquals("صنفين", Ar.items(2))
        assertEquals("3 أصناف", Ar.items(3))
        assertEquals("30 صنف", Ar.items(30))
    }

    @Test
    fun daysAndMinutes() {
        assertEquals("3 أيام", Ar.days(3))
        assertEquals("11 يوم", Ar.days(11))
        assertEquals("بعد يوم", Ar.afterDays(1))
        assertEquals("بعد يومين", Ar.afterDays(2))
        assertEquals("بعد 3 أيام", Ar.afterDays(3))
        assertEquals("بعد 11 يوم", Ar.afterDays(11))
        assertEquals("متأخرة يومين", Ar.lateByDays(2))
        assertEquals("متأخرة 3 أيام", Ar.lateByDays(3))
        assertEquals("متأخر 11 يوم", Ar.overdueByDays(11))
        assertEquals("دقيقتين", Ar.minutes(2))
        assertEquals("5 دقايق", Ar.minutes(5))
        assertEquals("30 دقيقة", Ar.minutes(30))
    }

    @Test
    fun every() {
        assertEquals("كل يوم", Ar.every(1))
        assertEquals("كل يومين", Ar.every(2))
        assertEquals("كل أسبوع", Ar.every(7))
        assertEquals("كل 15 يوم", Ar.every(15))
        assertEquals("كل شهر", Ar.every(30))
        assertEquals("كل 3 أيام", Ar.every(3))
        assertEquals("كل 11 يوم", Ar.every(11))
    }

    @Test
    fun times() {
        assertEquals("مرة", Ar.times(1))
        assertEquals("مرتين", Ar.times(2))
        assertEquals("3 مرات", Ar.times(3))
        assertEquals("11 مرة", Ar.times(11))
    }

    @Test
    fun finished() {
        assertEquals("مفيش حد خلص", Ar.finished(0))
        assertEquals("واحد خلص", Ar.finished(1))
        assertEquals("اتنين خلصوا", Ar.finished(2))
        assertEquals("5 خلصوا", Ar.finished(5))
    }
}
