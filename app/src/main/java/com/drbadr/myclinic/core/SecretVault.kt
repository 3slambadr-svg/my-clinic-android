package com.drbadr.myclinic.core

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * خزنة صغيرة للأسرار على الجهاز — مفتاح AES-GCM في Android Keystore، والقيمة
 * مشفّرة في `SharedPreferences` باسم [PREFS].
 *
 * **ليه:** توكن درايف كان بيتخزن نص عادي في `drive-connection` (جرد الخصوصية
 * ١/١ ٥:٠٥ ص)، والتطبيق القديم كان بيشفّره بـAES-GCM بمفتاح Keystore (TokenVault).
 * الـSPEC بيطلب ده، والفرق بين الاتنين إن أي نسخة احتياطية للتطبيق أو جهاز مقروء
 * بترجّع توكن حساب جوجل بالبريد.
 *
 * الفشل مابيرميش: لو الـKeystore مش متاح (جهاز قديم أو مفتاح اتشال)، `get` بترجع
 * `null` و`put` بترجع false — والكود اللي فوق بيتعامل مع «مفيش توكن» زي ما هو.
 */
object SecretVault {

    private const val PREFS = "clinic_secrets"
    private const val KEY_ALIAS = "clinic_secret_v1"
    private const val TRANSFORM = "AES/GCM/NoPadding"
    private const val TAG_BITS = 128
    private const val IV_BYTES = 12

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun key(): SecretKey? = runCatching {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey
    }.getOrNull()

    private fun ensureKey(): SecretKey? = key() ?: runCatching {
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
        gen.generateKey()
    }.onFailure { Log.w("ClinicVault", "مفتاح Keystore مش اتعمل: " + (it.message ?: "")) }.getOrNull()

    fun put(ctx: Context, name: String, value: String): Boolean {
        val k = ensureKey() ?: return false
        return runCatching {
            val cipher = Cipher.getInstance(TRANSFORM)
            cipher.init(Cipher.ENCRYPT_MODE, k)
            val iv = cipher.iv
            val body = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
            val blob = ByteArray(iv.size + body.size)
            System.arraycopy(iv, 0, blob, 0, iv.size)
            System.arraycopy(body, 0, blob, iv.size, body.size)
            prefs(ctx).edit().putString(name, Base64.encodeToString(blob, Base64.NO_WRAP)).apply()
            true
        }.getOrElse {
            Log.w("ClinicVault", "تشفير «$name» فشل: " + (it.message ?: ""))
            false
        }
    }

    fun get(ctx: Context, name: String): String? {
        val raw = prefs(ctx).getString(name, null) ?: return null
        val k = key() ?: return null
        return runCatching {
            val blob = Base64.decode(raw, Base64.NO_WRAP)
            if (blob.size <= IV_BYTES) return null
            val cipher = Cipher.getInstance(TRANSFORM)
            cipher.init(Cipher.DECRYPT_MODE, k, GCMParameterSpec(TAG_BITS, blob, 0, IV_BYTES))
            String(cipher.doFinal(blob, IV_BYTES, blob.size - IV_BYTES), Charsets.UTF_8)
        }.getOrElse {
            // مفتاح اتغير أو البيانات اتلخبطت: القيمة دي مالهاش معنى، تتشال.
            prefs(ctx).edit().remove(name).apply()
            null
        }
    }

    fun remove(ctx: Context, name: String) {
        prefs(ctx).edit().remove(name).apply()
    }

    /**
     * يشفر نص ويرجعه base64 (IV قدّامه) **من غير ما يخزنه**.
     *
     * موجود عشان اللي بيخزن (الطابور، الكاش) يقدر يشفر بنفس المفتاح ويحتفط بمكانه.
     * بترجع null لو المفتاح مش موجود — واللي بينادي مش مضطر يضيّع البيانات.
     */
    fun sealText(ctx: Context, plain: String): String? {
        val k = ensureKey() ?: return null
        return runCatching {
            val cipher = Cipher.getInstance(TRANSFORM)
            cipher.init(Cipher.ENCRYPT_MODE, k)
            val iv = cipher.iv
            val body = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            val blob = ByteArray(iv.size + body.size)
            System.arraycopy(iv, 0, blob, 0, iv.size)
            System.arraycopy(body, 0, blob, iv.size, body.size)
            Base64.encodeToString(blob, Base64.NO_WRAP)
        }.getOrNull()
    }

    /**
     * يفك نص اتشفر بـ[sealText]، و**مايمسحش حاجة** لو فشل.
     *
     * ده الفرق المهم عن [get]: `get` بتمسح القيمة لما الفك يفشل، وده مقبول لتوكن درايف (أفضل من توكن بايظ)، و**مش مقبول** لطابور فيه دفعات لسه ماوصلتش السحابة.
     */
    /**
     * **عدّاد القياس** (٢/١): كل نداء لفك تشفير = عملية Keystore كاملة
     * (`Cipher.getInstance` + `init` بمفتاح الـKeystore + `doFinal`). الشاشات كانت
     * بتنادي `writeStateOf` مرة لكل صف، وكل نداء بيفك تشفير الطابور مرتين — فالعدّاد
     * ده هو الرقم اللي بيقول التكلفة الحقيقية لفتح الشاشة.
     */
    val opens = java.util.concurrent.atomic.AtomicLong(0)

    fun openText(ctx: Context, blob: String): String? {
        opens.incrementAndGet()
        val k = key() ?: return null
        return runCatching {
            val bytes = Base64.decode(blob, Base64.NO_WRAP)
            if (bytes.size <= IV_BYTES) return null
            val cipher = Cipher.getInstance(TRANSFORM)
            cipher.init(Cipher.DECRYPT_MODE, k, GCMParameterSpec(TAG_BITS, bytes, 0, IV_BYTES))
            String(cipher.doFinal(bytes, IV_BYTES, bytes.size - IV_BYTES), Charsets.UTF_8)
        }.getOrNull()
    }
}
