package com.drbadr.myclinic.core

import android.content.Context

/**
 * ستب لـ `SecretVault` في الهارنس.
 *
 * `EncryptedPrefs.KeystoreSealer` هو اللي بينادي عليه، والهارنس مابيشغّلش Keystore
 * (JVM عادي، من غير أندرويد). بيرجّع `null` — يعني «التشفير مش متاح» — وده بالظبط
 * المسار اللي `EncryptedPrefs` متصمّم عشانه: النص بيفضل زي ما هو ومفيش حاجة بتضيع.
 *
 * السيناريوهات بتتست التشفير نفسه عن طريق `Sealer` بسيط بتحطه بنفسها
 * (`EncryptedPrefsTest`)، مش عن طريق الستب ده.
 */
object SecretVault {
    fun sealText(ctx: Context, plain: String): String? = null
    fun openText(ctx: Context, blob: String): String? = null
}
