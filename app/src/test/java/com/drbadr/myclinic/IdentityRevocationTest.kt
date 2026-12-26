package com.drbadr.myclinic

import com.drbadr.myclinic.core.IdentityCache
import com.drbadr.myclinic.core.IdentityReader
import com.google.firebase.firestore.FirebaseFirestoreException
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
 */
class IdentityRevocationTest {

    private fun denied(): FirebaseFirestoreException =
        FirebaseFirestoreException(
            "Missing or insufficient permissions.",
            FirebaseFirestoreException.Code.PERMISSION_DENIED
        )

    @Test
    fun permissionDeniedIsAnAnswerNotAnOutage() {
        assertEquals(IdentityReader.DENIED_PREFIX, IdentityReader.causePrefix(denied()))
    }

    @Test
    fun permissionDeniedDoesNotUseTheCachedIdentity() {
        val cause = IdentityReader.causePrefix(denied()) + " صلاحيات الحساب: رفض"
        assertFalse(
            "الرفض ممنوع يقرا على إنه انقطاع، وإلا الكاش بيفتح عيادة اتسحبت",
            IdentityCache.looksLikeNetwork(cause)
        )
    }

    @Test
    fun unauthenticatedIsAlsoAnAnswer() {
        val e = FirebaseFirestoreException("unauthenticated", FirebaseFirestoreException.Code.UNAUTHENTICATED)
        assertEquals(IdentityReader.DENIED_PREFIX, IdentityReader.causePrefix(e))
    }

    @Test
    fun aNetworkFailureStillUsesTheCachedIdentity() {
        val cause = IdentityReader.causePrefix(IOException("Unable to resolve host")) + " بيانات العيادة: DNS"
        assertTrue(
            "الانقطاع لازم يفتح بآخر هوية محفوظة — ده اللي بيخلي الدكتور يحجز من غير نت",
            IdentityCache.looksLikeNetwork(cause)
        )
    }

    @Test
    fun unavailableIsAnOutageNotARefusal() {
        val e = FirebaseFirestoreException("unavailable", FirebaseFirestoreException.Code.UNAVAILABLE)
        assertEquals(IdentityReader.NET_PREFIX, IdentityReader.causePrefix(e))
    }

    @Test
    fun theRefusalTravelsThroughAWrappedException() {
        val wrapped = RuntimeException("task failed", denied())
        assertEquals(IdentityReader.DENIED_PREFIX, IdentityReader.causePrefix(wrapped))
    }
}
