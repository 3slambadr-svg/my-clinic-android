package com.drbadr.myclinic

import com.drbadr.myclinic.core.IdentityCache
import com.drbadr.myclinic.core.IdentityReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/**
 * سحب الصلاحية لازم يتنفّذ.
 *
 * الدكتور بيحدد صلاحيات كل مساعد واحدة واحدة. لو سحب صلاحية من الكونسول
 * والجهاز فضل فاتح العيادة بآخر هوية محفوظة، يبقى السحب مالوش معنى — وهو
 * هيفتكر إنه شغال. الفرق اللي التست ده بيحرسه: «مش قادر أوصل للسحابة»
 * حاجة، و«السحابة قالت لأ» حاجة تانية خالص.
 *
 * ملاحظة على الحد: بناء `FirebaseFirestoreException` على JVM عادي بيفشل
 * (`ExceptionInInitializerError`)، فالتست هنا بيقيس **القاعدة** — أنهي كود
 * معناه رفض، وأن الرفض مابيوصلش للكاش. التحويل من الاستثناء للكود سطر واحد
 * في `IdentityReader.causePrefix` وبيتجمّع مع التطبيق.
 */
class IdentityRevocationTest {

    @Test
    fun permissionDeniedIsAnAnswerNotAnOutage() {
        assertTrue(
            "PERMISSION_DENIED معناه السحابة قالت لأ، مش انقطاع",
            IdentityReader.isDeniedCode("PERMISSION_DENIED")
        )
    }

    @Test
    fun unauthenticatedIsAlsoAnAnswer() {
        assertTrue(IdentityReader.isDeniedCode("UNAUTHENTICATED"))
    }

    @Test
    fun anOutageCodeIsNotARefusal() {
        assertFalse(IdentityReader.isDeniedCode("UNAVAILABLE"))
        assertFalse(IdentityReader.isDeniedCode("DEADLINE_EXCEEDED"))
        assertFalse(IdentityReader.isDeniedCode(null))
    }

    @Test
    fun permissionDeniedDoesNotUseTheCachedIdentity() {
        val cause = IdentityReader.DENIED_PREFIX + " صلاحيات الحساب: رفض"
        assertFalse(
            "الرفض ممنوع يقرا على إنه انقطاع، وإلا الكاش بيفتح عيادة اتسحبت",
            IdentityCache.looksLikeNetwork(cause)
        )
    }

    @Test
    fun aNetworkFailureStillUsesTheCachedIdentity() {
        val cause = IdentityReader.NET_PREFIX + " بيانات العيادة: DNS"
        assertTrue(
            "الانقطاع لازم يفتح بآخر هوية محفوظة — ده اللي بيخلي الدكتور يحجز من غير نت",
            IdentityCache.looksLikeNetwork(cause)
        )
    }

    @Test
    fun aPlainExceptionIsClassifiedAsAnOutage() {
        assertEquals(
            "استثناء مش من فايرستور مالوش كود، فمفيش دليل على رفض — يتقال انقطاع",
            IdentityReader.NET_PREFIX,
            IdentityReader.causePrefix(IOException("Unable to resolve host"))
        )
    }

    @Test
    fun thePrefixesAreDifferent() {
        assertFalse(
            "لو البادئتين اتساووا، الكاش هيفتح عيادة اتسحبت",
            IdentityReader.NET_PREFIX == IdentityReader.DENIED_PREFIX
        )
    }
}
