package com.drbadr.myclinic

import com.drbadr.myclinic.core.DriveTokenLife
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * عطل «درايف بيفصل كل شوية» (١/١ ٢٣:٠٦).
 *
 * توكن جوجل بيعيش ساعة ويفضل **متخزن** بعدها. التجديد الصامت كان بيسأل «فيه توكن
 * متخزن؟» بدل «فيه توكن صالح؟»، فكان بيرجّع «تم» من غير ما يطلب حاجة من جوجل:
 * بعد أول ساعة مفيش توكن، الباكب يقول «درايف مش متوصل»، والدكتور يدوس «إعادة ربط»
 * كل ساعة. الاختبار ده بيفشل لو رجعنا نسأل عن **وجود** التوكن بدل صلاحيته.
 */
class DriveTokenLifeTest {

    /** توكن منتهي لسه متخزن: لازم نروح لجوجل، مش نقول «تم». */
    @Test
    fun anExpiredStoredTokenIsNotAToken() {
        assertTrue(
            "a stored-but-expired token must still send us to Google",
            DriveTokenLife.needsFreshToken(hasValidToken = false)
        )
    }

    /** توكن صالح: مفيش طلب، ومفيش شاشة. */
    @Test
    fun aValidTokenMeansNoRequest() {
        assertFalse(DriveTokenLife.needsFreshToken(hasValidToken = true))
    }

    /** 401: محاولة واحدة، وبتوكن جديد — مش لفة على نفس التوكن المرفوض. */
    @Test
    fun aRejectedTokenIsRetriedOnce() {
        assertTrue(DriveTokenLife.retryAfterAuthFailure(authFailed = true, triesSoFar = 0))
        assertFalse(
            "retrying the same rejected token cannot succeed",
            DriveTokenLife.retryAfterAuthFailure(authFailed = true, triesSoFar = 1)
        )
        assertFalse(
            "a network or folder failure is not an auth failure",
            DriveTokenLife.retryAfterAuthFailure(authFailed = false, triesSoFar = 0)
        )
    }
}
