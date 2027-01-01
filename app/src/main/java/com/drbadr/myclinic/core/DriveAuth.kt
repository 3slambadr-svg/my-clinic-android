package com.drbadr.myclinic.core

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * ربط درايف: خطوة واحدة صريحة، بضغطة منه، بصلاحية drive.file بس.
 *
 * مش بنلمّس حساب جوجل من ورا ظهره: التطبيق بيدخل بالإيميل والباسورد بتاعه،
 * ومفيش أي ضمان إن فيه حساب جوجل على الموبايل. عشان كده فيه زرار
 * «اربط درايف» في الإعدادات ← النسخ الاحتياطي، وده اللي بيطلب الصلاحية.
 *
 * drive.file يعني التطبيق يشوف الملفات اللي هو نفسه عملها — مش باقي الدرايف.
 * لو حصل خلل في التطبيق، مايقدرش يقرا حاجة تانية.
 *
 * **التوكن بيعيش ساعة، والموافقة بتعيش.** جوجل بتقول في التوثيق بتاعها إن
 * `authorize()` بعد أول موافقة بترجّع توكن جديد **من غير أي شاشة**. فالربط
 * مش «توكن متخزن» — الربط هو الموافقة، والتوكن بيتجدد لوحده (`renew`) كل ما
 * التطبيق يتفتح. قبل كده كان التوكن بيخلص بعد 50 دقيقة والشاشة تفضل تقول
 * «الصلاحية انتهت، اضغط لإعادة الربط» — يعني كان لازم يضغط كل ساعة.
 *
 * وكل فشل بيتسجل بسببه الحقيقي (`DriveFailure`)، مش برسالة جوجل الخام
 * اللي بتبقى «10: » — يعني زرار مابيعملش حاجة.
 */
class DriveAuth(private val ctx: Context) : TokenSource {

    enum class State {
        /** مفيش موافقة ولا محاولة ناجحة. */
        NOT_CONNECTED,

        /** فيه توكن صالح دلوقتي. */
        CONNECTED,

        /** الموافقة موجودة بس التوكن انتهى — بيتجدد لوحده من غير أي ضغطة. */
        EXPIRED,

        /** جوجل رفضت لأن التطبيق نفسه مش متسجّل عندها — مفيش ضغطة من الدكتور تحلّها. */
        BLOCKED
    }

    companion object {
        const val SCOPE = "https://www.googleapis.com/auth/drive.file"
        private const val PREFS = "drive-connection"
        private const val K_TOKEN = "access_token"
        private const val K_EXPIRES = "expires_at"
        private const val K_LAST_OK = "last_ok"
        private const val K_GRANTED = "consent_granted"
        private const val K_ERR = "last_error"
        private const val K_ERR_CODE = "last_error_code"
        private const val K_ERR_AT = "last_error_at"

        /**
         * رسالة جوجل الخام، **بره `Diag`**. السجل بيشيل كل رقم قبل ما يكتب، فلو
         * الخام عدّى من هناك بيوصل بلا أرقام — وده بالظبط اللي كان بيحصل.
         */
        private const val K_ERR_RAW = "last_error_raw"

        /** جوجل بتدي ساعة؛ بنسيب هامش 5 دقايق قبل الانتهاء. */
        private const val TOKEN_LIFE_MS = 55 * 60 * 1000L

        /** مفتاح إشعار «درايف مش متوصل» — الباكب بيستخدمه هو كمان، فالفاصل واحد. */
        internal const val KEY_DRIVE = "drive"

        /** مرة كل ١٢ ساعة: الربط بيتحاول مع كل فتحة تطبيق، والإشعار مش سجل. */
        internal const val DRIVE_GAP_MS = 12L * 60L * 60L * 1000L

        private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        /**
         * التوكن، ومعاه ترقية لمرة واحدة: لو فيه قيمة نصية قديمة في `drive-connection`
         * بتتشفر وتتشال من هناك في أول قراية.
         */
        fun rawToken(c: Context): String? {
            SecretVault.get(c, K_TOKEN)?.let { return it }
            val legacy = prefs(c).getString(K_TOKEN, null) ?: return null
            if (SecretVault.put(c, K_TOKEN, legacy)) {
                prefs(c).edit().remove(K_TOKEN).apply()
            }
            return legacy
        }

        fun connected(c: Context): Boolean = rawToken(c) != null

        fun lastRefresh(c: Context): Long = prefs(c).getLong(K_LAST_OK, 0L)

        /** الموافقة اتاخدت قبل كده — يعني `renew` مسموح يطلب توكن جديد بهدوء. */
        fun granted(c: Context): Boolean = prefs(c).getBoolean(K_GRANTED, false)

        fun lastError(c: Context): String? = prefs(c).getString(K_ERR, null)

        fun lastErrorAt(c: Context): Long = prefs(c).getLong(K_ERR_AT, 0L)

        /** رسالة جوجل الخام زي ما وصلت — بأرقامها. */
        fun lastErrorRaw(c: Context): String? = prefs(c).getString(K_ERR_RAW, null)

        fun lastErrorCode(c: Context): Int? {
            val v = prefs(c).getInt(K_ERR_CODE, Int.MIN_VALUE)
            return if (v == Int.MIN_VALUE) null else v
        }

        /** الصلاحية انتهت ومحتاجة توكن جديد (بياخده `renew` من غير شاشة). */
        fun expired(c: Context): Boolean {
            val p = prefs(c)
            rawToken(c) ?: return false
            return p.getLong(K_EXPIRES, 0L) in 1..System.currentTimeMillis()
        }

        fun state(c: Context): State {
            val p = prefs(c)
            val tok = rawToken(c)
            val exp = p.getLong(K_EXPIRES, 0L)
            if (tok != null) {
                return if (exp > System.currentTimeMillis()) State.CONNECTED else State.EXPIRED
            }
            // مفيش توكن: لو الموافقة موجودة فدي حالة «محتاج تجديد»، مش «مش متوصل».
            if (granted(c)) return State.EXPIRED
            if (DriveFailure.isConfigProblem(lastErrorCode(c))) return State.BLOCKED
            return State.NOT_CONNECTED
        }

        /**
         * فصل درايف: **التوكن نفسه كمان**.
         *
         * كان بيمسح `drive-connection` بس، والتوكن بقى متخزن مشفّر في [SecretVault]
         * (جرد ١/١) — يعني بعد «فصل درايف» `rawToken` كانت لسه بترجّعه، و`connected()`
         * تفضل true، والزرار مايفصلش حاجة. وده كمان اللي كان بيخلّي مفتاح درايف يفضل
         * على الجهاز بعد الخروج (مراجعة ١/١).
         */
        fun disconnect(c: Context) {
            SecretVault.remove(c, K_TOKEN)
            prefs(c).edit().clear().apply()
        }

        fun save(c: Context, token: String, expiresAtMs: Long) {
            // **التوكن مش بيتخزن نص عادي** (جرد ١/١ ٥:٠٥ ص): كان في `drive-connection`
            // زي ما هو، وأي نسخة احتياطية للتطبيق ترجّعه. دلوقتي مشفّر بمفتاح Keystore
            // في [SecretVault]، والمفتاح القديم النصي بيتشال أول ما يتقري.
            SecretVault.put(c, K_TOKEN, token)
            prefs(c).edit()
                .remove(K_TOKEN)
                .putLong(K_EXPIRES, expiresAtMs)
                .putLong(K_LAST_OK, System.currentTimeMillis())
                .putBoolean(K_GRANTED, true)
                .remove(K_ERR)
                .remove(K_ERR_CODE)
                .remove(K_ERR_AT)
                .remove(K_ERR_RAW)
                .apply()
        }

        /**
         * التوكن اترفض من جوجل (401) وهو لسه في وقته: بنشيل التوكن ونسيب الموافقة.
         *
         * **مش بنمسح `granted`** — ده مش خروج ولا فصل درايف، ده توكن بايظ. التجديد
         * الجاي بيجيب واحد جديد بهدوء، والدكتور مايشوفش «اربط درايف» تاني.
         */
        fun invalidate(c: Context) {
            SecretVault.remove(c, K_TOKEN)
            prefs(c).edit().remove(K_TOKEN).remove(K_EXPIRES).apply()
        }

        /**
         * توكن صالح دلوقتي، أو واحد جديد بعد تجديد هادي — أو `null` لو محتاج ضغطته.
         *
         * ده اللي بيتنادى قبل أي رفع: الفرق بينه وبين [rawToken] إنه مابيرضاش
         * بتوكن منتهي، والفرق بينه وبين [renew] إنه بيرجّع التوكن نفسه مش «نجح/فشل».
         */
        suspend fun ensure(c: Context): String? {
            tokenOf(c)?.let { return it }
            return if (renew(c)) tokenOf(c) else null
        }

        private fun tokenOf(c: Context): String? {
            val p = prefs(c)
            val tok = rawToken(c) ?: return null
            val exp = p.getLong(K_EXPIRES, 0L)
            if (exp in 1..System.currentTimeMillis()) return null   // انتهت — محتاجة تجديد
            return tok
        }

        private fun recordError(c: Context, code: Int?, why: String, raw: String? = null) {
            prefs(c).edit()
                .putString(K_ERR, why)
                .putInt(K_ERR_CODE, code ?: Int.MIN_VALUE)
                .putLong(K_ERR_AT, System.currentTimeMillis())
                // **الخام بيتخزن هنا، مش في السجل.** السجل بيشيل كل رقم (عشان مبالغ
                // المرضى)، فكود جوجل كان بيوصل للدكتور بلا رقم. الـpref ده بيتقرا زي ما هو.
                .putString(K_ERR_RAW, raw?.trim()?.takeIf { it.isNotEmpty() && it != "null" })
                .apply()
            // السجل بيشيل الأرقام قبل ما يكتب، فبنسجّل سبب من غير كود.
            Diag.record("DRIVE", DriveFailure.diary(code), "درايف لسه مش متوصل")
            // وإشعار: قبل كده كان الفشل في السجل وبس، والحساب يفضل من غير نسخة
            // احتياطية أسبوع ومحدش قاله. المدير بس، ومرة كل ١٢ ساعة.
            // وإلغاء شاشة الموافقة مابيتبلّغش — ده اختيار الدكتور، مش عطل.
            if (code != DriveFailure.CANCELED && code != DriveFailure.CANCELLED_BY_USER) {
                NotifyGate.once(c, KEY_DRIVE, DRIVE_GAP_MS, "درايف مش متوصل", why, "settings")
            }
        }

        private fun failed(c: Context, code: Int?, raw: String?): Step.Failed {
            val why = DriveFailure.explain(code, raw)
            // **الخام لازم يتخزن هنا كمان، مش يتعرض في الجملة وبس.** قبل كده السطر ده
            // كان بينادي `recordError(c, code, why)` من غير `raw`، فـ`K_ERR_RAW`
            // مكانش بيتكتب أبداً من مسار الزرار — يعني الفشل الوحيد اللي الدكتور
            // بيشوفه بنفسه (ضغطة «اربط درايف») هو الوحيد اللي تفاصيله كانت بتضيع.
            recordError(c, code, why, raw)
            return Step.Failed(why, code)
        }

        private fun request0(): AuthorizationRequest =
            AuthorizationRequest.Builder()
                .setRequestedScopes(listOf(Scope(SCOPE)))
                .build()

        /**
         * تجديد هادي: الموافقة موجودة، فجوجل بتدّي توكن جديد من غير شاشة.
         * بيرجّع false لو محتاجة شاشة (ساعتها بس الدكتور يضغط بنفسه) — إحنا
         * مابنفتحش شاشة من ورا ظهره.
         */
        suspend fun renew(c: Context): Boolean = withContext(Dispatchers.IO) {
            if (!granted(c)) return@withContext false
            // **«فيه توكن متخزن» مش معناها «فيه توكن»** (١/١، عطل «درايف بيفصل كل شوية»).
            // التوكن بيعيش ٥٥ دقيقة ويفضل متخزن بعدها، والشرط القديم كان
            // `rawToken(c) != null` — يعني التجديد الصامت كان بيرجّع true من غير ما
            // يطلب حاجة من جوجل. النتيجة: بعد أول ساعة `accessToken()` بترجع null
            // للأبد، والباكب يقول «درايف مش متوصل»، والدكتور يدوس «إعادة ربط» كل شوية.
            // القرار في [DriveTokenLife] عشان الاختبار يقيسه من غير جهاز.
            if (!DriveTokenLife.needsFreshToken(tokenOf(c) != null)) return@withContext true
            // خدمات جوجل بلاي متقفلة أو محتاجة تحديث: التجديد الصامت هيفشل بكود 8
            // ويقول «خطأ مؤقت» — والسبب الحقيقي مش مؤقت. بنقوله صح من الأول.
            val ps = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(c)
            if (ps != ConnectionResult.SUCCESS) {
                recordError(c, DriveFailure.PLAY_SERVICES, DriveFailure.playServicesText(ps), "Play Services status $ps")
                return@withContext false
            }
            try {
                val r = Identity.getAuthorizationClient(c).authorize(request0()).await()
                if (r.hasResolution()) {
                    // الموافقة موجودة، بس جوجل عايزة شاشة (أكتر من حساب على الموبايل مثلاً).
                    // مابنفتحهاش من ورا ظهره — بس **بنقول السبب** بدل ما يفضل صامت
                    // والباكب يقول «درايف مش متوصل» من غير ما حد يعرف ليه.
                    recordError(
                        c,
                        null,
                        "جوجل عايزة تتأكد من الحساب — افتح الإعدادات ← النسخ الاحتياطي واضغط «إعادة ربط درايف»"
                    )
                    return@withContext false
                }
                val tok = r.accessToken ?: return@withContext false
                save(c, tok, System.currentTimeMillis() + TOKEN_LIFE_MS)
                true
            } catch (e: Exception) {
                // تجديد صامت فاشل مش خطأ يعرض للدكتور — السبب بيتسجل بس.
                // **وبنفس التفصيل:** الكود والرسالة الخام بيتسجلوا هنا كمان، وإلا
                // الفشل اللي بيحصل لوحده (كل مرة شاشة النسخ بتتفتح) كان بيضيع بلا أثر.
                val code = (e as? ApiException)?.statusCode
                val raw = e.message ?: e.javaClass.simpleName
                recordError(c, code, DriveFailure.explain(code, raw), raw)
                false
            }
        }

        /**
         * يطلب الصلاحية. لو جوجل رجّعت resolution (شاشة موافقة)، بيرجّعها
         * للواجهة تفتحها، وبعدين finish() بتكمّل. مفيش تخمين ومفيش توكن وهمي.
         */
        // authorize() بيرجّع Task؛ بنستنى نتيجته على IO.
        suspend fun request(activity: Activity): Step = withContext(Dispatchers.IO) {
            // **قبل أي محاولة: هل خدمات جوجل بلاي جاهزة أصلاً؟** قبل كده «كود 8» كانت
            // بتتقال في الحالتين — خدمات متقفلة أو محتاجة تحديث، وجوجل اتعثرت لحظة —
            // والدكتور يفضل يدوس على باب مقفول ويقرا «جرّب تاني بعد شوية».
            val ps = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(activity)
            if (ps != ConnectionResult.SUCCESS) {
                // **مش كود جوجل.** بنقول السبب الحقيقي بدل «كود 17 — جرّب تاني».
                val why = DriveFailure.playServicesText(ps)
                recordError(activity, DriveFailure.PLAY_SERVICES, why, "Play Services status $ps")
                return@withContext Step.Failed(why, DriveFailure.PLAY_SERVICES)
            }
            var out = attempt(activity)
            // جوجل بتقول إن كود 8 (خطأ داخلي مؤقت) بيتحل بمحاولة تانية. محاولة **واحدة**
            // بس — مش حلقة: لو التانية فشلت، الرسالة بتظهر ومش بنلف.
            if (out is Step.Failed && out.code == DriveFailure.INTERNAL_ERROR) {
                out = attempt(activity)
            }
            out
        }

        private suspend fun attempt(activity: Activity): Step = try {
            step(activity, Identity.getAuthorizationClient(activity).authorize(request0()).await())
        } catch (e: ApiException) {
            // الكود هو الحقيقة: 10 معناها إن التطبيق نفسه مش متسجّل عند جوجل،
            // ورسالة جوجل لوحدها بتبقى «10: » — يعني مفيش رسالة.
            failed(activity, e.statusCode, e.message)
        } catch (e: Exception) {
            failed(activity, null, e.message ?: e.javaClass.simpleName)
        }

        suspend fun finish(activity: Activity, data: Intent?): Step = withContext(Dispatchers.IO) {
            if (data == null) {
                // رجع من شاشة الموافقة من غير نتيجة = قفلها.
                return@withContext failed(activity, DriveFailure.CANCELED, null)
            }
            try {
                step(
                    activity,
                    Identity.getAuthorizationClient(activity).getAuthorizationResultFromIntent(data)
                )
            } catch (e: ApiException) {
                failed(activity, e.statusCode, e.message)
            } catch (e: Exception) {
                failed(activity, null, e.message ?: e.javaClass.simpleName)
            }
        }

        private fun step(activity: Activity, r: AuthorizationResult): Step {
            if (r.hasResolution()) {
                val pi = r.pendingIntent ?: return failed(activity, null, "مفيش شاشة موافقة")
                return Step.NeedsConsent(pi)
            }
            val tok = r.accessToken
                ?: return failed(activity, null, "جوجل مارجّعتش توكن")
            save(activity, tok, System.currentTimeMillis() + TOKEN_LIFE_MS)
            return Step.Ok
        }
    }

    sealed interface Step {
        data object Ok : Step
        data class NeedsConsent(val intent: android.app.PendingIntent) : Step

        /** [why] جملة عربية تقول السبب واللي يعمله؛ [code] كود جوجل لو موجود. */
        data class Failed(val why: String, val code: Int? = null) : Step
    }

    override fun accessToken(): String? = tokenOf(ctx)
}
