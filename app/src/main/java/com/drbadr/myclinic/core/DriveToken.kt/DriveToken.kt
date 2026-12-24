package com.drbadr.myclinic.core

import android.accounts.AccountManager
import android.content.Context
import java.util.concurrent.TimeUnit

/**
 * التوكن بييجي من حساب جوجل المسجّل على الموبايل نفسه، مش من الريبو ومن مش مخزّن
 * في التطبيق. الصلاحية المطلوبة هي drive.file بس — يعني التطبيق يشوف الملفات
 * اللي هو نفسه عملها، مش كل اللي في الدرايف.
 *
 * لو مفيش حساب جوجل على الجهاز، أو المستخدم رفض، بترجع null والباكب بيقول كده
 * في سجل الأخطاء بدل ما يبان إنه اشتغل.
 */
class AccountTokenSource(private val ctx: Context) : TokenSource {

    companion object {
        const val SCOPE = "oauth2:https://www.googleapis.com/auth/drive.file"
    }

    override fun accessToken(): String? {
        val am = AccountManager.get(ctx)
        val account = am.getAccountsByType("com.google").firstOrNull() ?: return null
        return try {
            val future = am.getAuthToken(account, SCOPE, null, true, null, null)
            val bundle = future.getResult(30, TimeUnit.SECONDS)
            bundle?.getString(AccountManager.KEY_AUTHTOKEN)
        } catch (e: Exception) {
            null
        }
    }
}
