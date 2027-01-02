package com.drbadr.myclinic.core

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * النسخ الاحتياطي على Google Drive — نفس فولدر الصفحة: «Clinic App Backups».
 * كل 12 ساعة، آخر 15 نسخة، والاسترجاع بيعرض آخر 3.
 *
 * التوكن بييجي من `TokenSource` — يعني من جلسة الدخول على الجهاز، **مش** من الريبو.
 * ولو مفيش توكن، الدالة بترجع فشل بسببه الحقيقي مش بصمت.
 */
interface TokenSource {
    fun accessToken(): String?
}

data class BackupFile(val id: String, val name: String, val modifiedTime: String, val size: Long)

class DriveBackup(
    private val tokens: TokenSource,
    /**
     * عشان الفولدر يتثبّت مرة واحدة. من غير `ctx` الفولدر بيتحل بالاسم كل مرة،
     * والاسم ممكن يبقى له أكتر من نسخة (فولدرين بنفس الاسم) فالنسخ تتفصل على
     * اتنين. التثبيت بيخلي أول فولدر هو الفولدر للأبد.
     */
    private val ctx: android.content.Context? = null
) {

    companion object {
        const val FOLDER_NAME = "Clinic App Backups"
        /** أرضية الحفظ: أقل من كده مفيش تنضيف خالص. */
        const val KEEP = 15
        const val DAILY = 14
        const val WEEKLY = 8
        const val MONTHLY = 12
        const val MAX_LIST = 200
        const val SHOW_ON_RESTORE = 3
        private const val PREFS = "drive_backup"
        private const val K_FOLDER = "folder_id"
        private const val API = "https://www.googleapis.com/drive/v3"
        private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3"
    }

    sealed interface Result<out T> {
        data class Ok<T>(val value: T) : Result<T>
        /**
         * [authFailed] = جوجل رفضت **التوكن** (401)، مش الملف ومش الشبكة. اللي
         * بينادي عليه بيجيب توكن جديد ويعيد مرة واحدة ([DriveTokenLife]).
         */
        data class Err(val cause: String, val authFailed: Boolean = false) : Result<Nothing>
    }

    private fun token(): String? = tokens.accessToken()

    private fun conn(url: String, method: String): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.setRequestProperty("Authorization", "Bearer ${token() ?: ""}")
        c.connectTimeout = 20000
        c.readTimeout = 30000
        return c
    }

    /**
     * جوجل رفضت التوكن نفسه (401) — مش الملف ومش الشبكة.
     *
     * الفرق مهم: 401 معناه «هات توكن جديد» (ونجدد مرة واحدة)، وأي فشل تاني معناه
     * «الفولدر المثبّت مش موثوق» (فنشيل التثبيت). الخلط بينهم كان بيخلي فشل توكن
     * يشيل تثبيت الفولدر كمان.
     */
    private fun rejected(c: HttpURLConnection): Boolean =
        runCatching { c.responseCode }.getOrDefault(0) == 401

    private fun pinPrefs() = ctx?.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)

    private fun pinnedFolder(): String? = pinPrefs()?.getString(K_FOLDER, null)?.takeIf { it.isNotBlank() }

    private fun pinFolder(id: String) { pinPrefs()?.edit()?.putString(K_FOLDER, id)?.apply() }

    /** الفولدر اتشال من Drive أو الرفع فشل — المرة الجاية بيتحل من الأول ويتثبّت من جديد. */
    private fun unpinFolder() { pinPrefs()?.edit()?.remove(K_FOLDER)?.apply() }

    /** فولدر النسخ، وبيتعمل لو مش موجود. المعرّف بيتثبّت أول مرة ويتعاد استخدامه. */
    fun folderId(): Result<String> {
        if (token() == null) return Result.Err("مفيش صلاحية Drive — محتاج تدخل تاني أو تربط الحساب")
        // مثبّت قبل كده = صفر طلبات، والفولدر هو هو مهما اتغيّر الاسم.
        pinnedFolder()?.let { return Result.Ok(it) }
        val q = URLEncoder.encode(
            "mimeType='application/vnd.google-apps.folder' and name='$FOLDER_NAME' and trashed=false",
            "UTF-8"
        )
        // **الترتيب تخمين، والمحتوى حقيقة.** `createdTime` تصاعدي افتراضياً، فأول نتيجة
        // هي **أقدم** فولدر — يعني تثبيت فولدر قديم ودفن كل النسخ الجديدة فيه.
        // ومفيش ترتيب بيقول أي فولدر فيه بياناته: الفولدرين ممكن يكونوا اتعملوا في يومين
        // والبيانات في واحد منهم. فبنسأل: مين فيه أحدث ملف؟
        // `c` بره الـtry بالقصد: الـcatch محتاج `responseCode` عشان يفرّق بين
        // توكن مرفوض (401) وفشل تاني.
        val c = conn("$API/files?q=$q&fields=files(id,name)&spaces=drive", "GET")
        val folders = try {
            try {
                val body = c.inputStream.bufferedReader().use { it.readText() }
                val files = JSONObject(body).optJSONArray("files") ?: JSONArray()
                (0 until files.length()).mapNotNull { i -> files.optJSONObject(i)?.optString("id")?.takeIf { it.isNotBlank() } }
            } finally {
                c.disconnect()
            }
        } catch (e: Exception) {
            return Result.Err(
                "مقدرتش أوصل لـ Drive: ${e.message ?: e.javaClass.simpleName}",
                authFailed = rejected(c)
            )
        }
        if (folders.isEmpty()) return createFolder()
        if (folders.size == 1) {
            pinFolder(folders[0])
            return Result.Ok(folders[0])
        }
        val newestByFolder = folders.associateWith { newestFileAt(it) }
        val best = newestByFolder.entries
            .filter { it.value != null }
            .maxByOrNull { it.value ?: "" }
            ?.key
            ?: folders.first()
        pinFolder(best)
        return Result.Ok(best)
    }

    /** آخر تعديل لأحدث ملف جوه فولدر — `null` لو الفولدر فاضي أو القراية فشلت. */
    private fun newestFileAt(folderId: String): String? {
        val q = URLEncoder.encode("'$folderId' in parents and trashed=false", "UTF-8")
        return try {
            val c = conn("$API/files?q=$q&orderBy=modifiedTime desc&pageSize=1&fields=files(id,modifiedTime)&spaces=drive", "GET")
            try {
                val body = c.inputStream.bufferedReader().use { it.readText() }
                JSONObject(body).optJSONArray("files")?.optJSONObject(0)?.optString("modifiedTime")
                    ?.takeIf { it.isNotBlank() }
            } finally {
                c.disconnect()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun createFolder(): Result<String> {
        val c = conn("$API/files", "POST")
        c.doOutput = true
        c.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        return try {
            c.outputStream.use { it.write("""{"name":"$FOLDER_NAME","mimeType":"application/vnd.google-apps.folder"}""".toByteArray()) }
            val body = c.inputStream.bufferedReader().use { it.readText() }
            val id = JSONObject(body).getString("id")
            pinFolder(id)
            Result.Ok(id)
        } catch (e: Exception) {
            Result.Err("مقدرتش أعمل فولدر النسخ: ${e.message ?: e.javaClass.simpleName}")
        } finally {
            c.disconnect()
        }
    }

    /** يرفع نسخة واحدة، وبعدين يشيل الأقدم فوق الـ15. */
    fun backupNow(
        json: String,
        name: String,
        perCollection: Map<String, Int> = emptyMap(),
        serverCounts: Map<String, Int> = emptyMap()
    ): Result<BackupFile> {
        // **نسخة صفر سجلات مابترفعش.** الصفحة بترفضها (`backup.js`: `if (!total) skipped`)،
        // والتطبيق كان بيرفعها وبعدين [prune] بيقفل أقدم نسخة سليمة عشانها — يعني
        // ١٥ نسخة فاضية (قراية فشلت في صمت، عيادة اتقرت وهي فاضية) بتمسح تاريخ النسخ كله.
        // والفحص قبل أي طلب: مفيش فولدر بيتحل، ومفيش ملف بيتكتب، ومفيش حد بيتقفل.
        if (BackupPayload.recordsOf(json) <= 0) {
            return Result.Err("النسخة فاضية (٠ سجل) — مش بنرفع نسخة فاضية على درايف")
        }
        val folder = when (val f = folderId()) {
            is Result.Ok -> f.value
            is Result.Err -> return f
        }
        val boundary = "myclinic-${System.currentTimeMillis()}"
        // **الوصف هو اللي بيخلّي الصفحة تعرف النسخة دي.** صفحة الويب بتقرا الوصف
        // عشان تعرف نوع الترميز (`enc=`) وعدد السجلات (`N سجل`) — و`maybeAuto`
        // بتعدّ النسخة «صالحة» بالعدد اللي في الوصف. نسخة التطبيق كانت بتترفع بلا
        // وصف، فالصفحة كانت بترفضها كمرجع وبتعمل نسخة زيادة كل ١٢ ساعة، ولما
        // تيجي تسترجعها كانت بتخمّن الترميز بدل ما تقراه.
        val records = runCatching { BackupPayload.inspect(json).values.sum() }.getOrDefault(0)
        // **بصمة النسخة** (قرار الدكتور ١/١): عدد سجلات لوحده مابيقولش إن الملف سليم.
        // البصمة في الوصف، فأي حد يقدر يتأكد إن النسخة اللي بيسترجعها هي اللي اتكتبت.
        val digest = runCatching {
            java.security.MessageDigest.getInstance("SHA-256")
                .digest(json.toByteArray())
                .joinToString("") { "%02x".format(it) }
                .take(16)
        }.getOrDefault("")
        val meta = JSONObject()
            .put("name", name)
            .put("parents", JSONArray().put(folder))
            .put("mimeType", "application/json")
            .put(
                "description",
                "نسخة احتياطية من التطبيق — $records سجل · enc=json" +
                    (if (digest.isNotEmpty()) " · sha256=$digest" else "") +
                    // عدد كل مجموعة من المرآة، وعددها على السيرفر (تجميع). الاتنين
                    // بيخلّوا النسخة قابلة للتحقق، والثاني هو أساس حارس «مايقلّش».
                    (if (perCollection.isNotEmpty())
                        " · per=" + perCollection.entries.joinToString(",") { "${it.key}:${it.value}" }
                    else "") +
                    (if (serverCounts.isNotEmpty())
                        " · srv=" + serverCounts.entries.joinToString(",") { "${it.key}:${it.value}" }
                    else "")
            )
            .toString()
        val c = conn("$UPLOAD/files?uploadType=multipart&fields=id,name,modifiedTime,size", "POST")
        c.doOutput = true
        c.setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
        return try {
            val out: OutputStream = c.outputStream
            out.write("--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n".toByteArray())
            out.write(meta.toByteArray())
            out.write("\r\n--$boundary\r\nContent-Type: application/json\r\n\r\n".toByteArray())
            out.write(json.toByteArray())
            out.write("\r\n--$boundary--\r\n".toByteArray())
            out.flush()
            val body = c.inputStream.bufferedReader().use { it.readText() }
            val o = JSONObject(body)
            val file = BackupFile(
                o.getString("id"),
                o.optString("name", name),
                o.optString("modifiedTime", ""),
                o.optString("size", "0").toLongOrNull() ?: 0L
            )
            prune()
            Result.Ok(file)
        } catch (e: Exception) {
            // **التوكن المرفوض مش فولدر بايظ.** 401 معناه «هات توكن جديد»، ومسح
            // تثبيت الفولدر عليها كان بيخلّي كل مرة تفتح من الأول.
            val auth = rejected(c)
            if (!auth) {
                // الفولدر المثبّت ممكن يكون اتمسح من Drive. الرفع فشل = التثبيت مش موثوق،
                // فبيتشال عشان المرة الجاية يحل من الأول ويثبّت فولدر موجود فعلاً.
                unpinFolder()
            }
            Result.Err("الرفع فشل: ${e.message ?: e.javaClass.simpleName}", authFailed = auth)
        } finally {
            c.disconnect()
        }
    }

    fun list(limit: Int): Result<List<BackupFile>> {
        val folder = when (val f = folderId()) {
            is Result.Ok -> f.value
            is Result.Err -> return f
        }
        val q = URLEncoder.encode("'$folder' in parents and trashed=false", "UTF-8")
        val c = conn("$API/files?q=$q&orderBy=modifiedTime desc&pageSize=$limit&fields=files(id,name,modifiedTime,size)", "GET")
        return try {
            val body = c.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONObject(body).optJSONArray("files") ?: JSONArray()
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                BackupFile(
                    o.getString("id"),
                    o.optString("name"),
                    o.optString("modifiedTime"),
                    o.optString("size", "0").toLongOrNull() ?: 0L
                )
            }
            Result.Ok(list)
        } catch (e: Exception) {
            Result.Err(
                "مقدرتش أقرا قايمة النسخ: ${e.message ?: e.javaClass.simpleName}",
                authFailed = rejected(c)
            )
        } finally {
            c.disconnect()
        }
    }

    /** آخر 3 نسخ — اللي شاشة الاسترجاع بتعرضها. */
    fun restorable(): Result<List<BackupFile>> = list(SHOW_ON_RESTORE)

    fun download(fileId: String): Result<String> {
        val c = conn("$API/files/$fileId?alt=media", "GET")
        return try {
            Result.Ok(c.inputStream.bufferedReader().use { it.readText() })
        } catch (e: Exception) {
            Result.Err(
                "تنزيل النسخة فشل: ${e.message ?: e.javaClass.simpleName}",
                authFailed = rejected(c)
            )
        } finally {
            c.disconnect()
        }
    }

    /**
     * **ممنوع «آخر ١٥ نسخة» كسياسة وحيدة** (قرار الدكتور ١/١).
     *
     * سلسلة نسخ غلط (كلها فاضية أو كلها من نفس اللحظة الغلط) كانت بتقفل مكان كل
     * نسخة سليمة. القواعد:
     *  - الأحدث `KEEP` بيتحفظوا.
     *  - أي نسخة اسمها فيه `-keep` **مابتتمسحش أبدًا** — دي النسخة المعروفة السليمة.
     *  - **أقدم نسخة عندنا كمان مابتتمسحش**: خط أساس بيرجع له لو الجديدة كلها باظت.
     */
    /**
     * **سياسة متدرّجة، مش «آخر ١٥»** (قرار الدكتور ١/١):
     * ١٤ يومي (أحدث نسخة في كل يوم) + ٨ أسبوعي + ١٢ شهري، وبعدهم **أقدم نسخة**
     * (خط أساس) وأي نسخة اسمها فيه `-keep` — دول مابيتحذفوش أبدًا.
     *
     * ليه: سلسلة نسخ غلط (كلها فاضية أو كلها من نفس اللحظة الغلط) كانت بتقفل مكان
     * كل نسخة سليمة. التدرّج بيسيب نسخة من كل أسبوع وشهر، فالفقد الأقصى يوم مش شهر.
     */
    private fun prune() {
        val all = (list(MAX_LIST) as? Result.Ok)?.value ?: return
        if (all.size <= KEEP) return
        val sorted = all.sortedByDescending { it.modifiedTime }
        val keep = linkedSetOf<String>()

        fun byTier(key: (BackupFile) -> String, tier: Int) {
            val keys = sorted.map(key).distinct()
            if (keys.isEmpty()) return
            val allowed = keys.take(tier).toSet()
            sorted.forEach { if (key(it) in allowed) keep.add(it.id) }
        }
        byTier({ it.modifiedTime.take(10) }, DAILY)
        byTier({ isoWeekOf(it.modifiedTime) }, WEEKLY)
        byTier({ it.modifiedTime.take(7) }, MONTHLY)

        sorted.lastOrNull()?.let { keep.add(it.id) }                    // خط الأساس
        sorted.filter { it.name.contains("-keep") }.forEach { keep.add(it.id) }

        sorted.filter { it.id !in keep }.forEach { old ->
            val c = conn("$API/files/${old.id}", "DELETE")
            runCatching { c.responseCode }.also { c.disconnect() }
        }
    }

    /** أسبوع ISO كسلسلة (`2027-W01`) — مفتاح التجميع الأسبوعي. */
    private fun isoWeekOf(modifiedTime: String): String = runCatching {
        val d = java.time.LocalDate.parse(modifiedTime.take(10))
        val w = d.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear())
        val y = d.get(java.time.temporal.WeekFields.ISO.weekBasedYear())
        "%04d-W%02d".format(y, w)
    }.getOrDefault(modifiedTime.take(7))

    /**
     * وصف أحدث نسخة — الحارس بيقارن عدد السيرفر الجديد بالعدد المسجّل فيها.
     * `null` = مفيش نسخة سابقة أو الوصف مش مقروء، فالحارس بيتخطى (مش يفشل).
     */
    fun newestDescription(): String? {
        val newest = (list(1) as? Result.Ok)?.value?.firstOrNull() ?: return null
        val c = conn("$API/files/${newest.id}?fields=description", "GET")
        return try {
            val body = c.inputStream.bufferedReader().use { it.readText() }
            JSONObject(body).optString("description", "").ifBlank { null }
        } catch (e: Exception) {
            null
        } finally {
            c.disconnect()
        }
    }
}

/** حمولة النسخة: نفس أسماء الحقول اللي الصفحة بتقراها. */
object BackupPayload {

    /**
     * **النسخة لازم تبقى كاملة، مش نص عيادة.**
     *
     * الصفحة بتسترجع بـ`planRestore` (backup.js): بتحط كل سجل في النسخة، و**بتمسح**
     * كل مستند في العيادة مش موجود فيها. فنسخة التطبيق لما كانت بتشيل ست مجموعات بس
     * (مرضى، أدوية، خدمات، دفعات، زيارات، متابعات) كان استرجاعها من الصفحة بيمسح
     * الحجوزات والمصروفات والروشتات والخصومات والاستورات ودفعاتها والمستلزمات —
     * يعني النسخة اللي المفروض تحمي العيادة هي اللي تضيّع نصها.
     *
     * و`BACKUP_COLLS` عند الصفحة (backup.js:12) هو العقد: تلتاشر مجموعة. اللي بيتكتب
     * هنا لازم يغطيها كلها، بأسماء حقول الصفحة بالحرف (`notes`، `by`، `items`، `date`)
     * — لأن نفس الملف بيتقرا من الاتنين: التطبيق بيقرا الاسمين، والصفحة بتقرا اسمها بس.
     *
     * **وحد الكتابة:** القوايم دي هي مرآة الجهاز، و`loadAll` بيقرا كل مجموعة بـ`limit(2000)`.
     * يعني مجموعة عدت ٢٠٠٠ سجل بتتنسخ منها آخر ٢٠٠٠ — نفس الحد اللي الشاشات شغالة عليه،
     * ومش حد جديد بيتحط هنا. اللي محتاج أكتر من كده لازم يتقاس الأول (حصة فايربيز اليومية).
     */
    fun build(repo: ClinicRepo, nowIso: String): String {
        // نسخة العيادة الكاملة بتبني من `patients()`. حساب مش مسموح له بالمرضى
        // مايبنيش نسخة خالص — نسخة فاضية بتبعت وتنجح وتمسح اللي قبلها على درايف.
        // الرفض على العلم مش على ليستة فاضية: عيادة جديدة مافيهاش مرضى ولسه ليها نسخة.
        require(repo.canBrowsePatients) {
            "الحساب ده مش مسموح له بقراية المرضى — مفيش نسخة احتياطية"
        }
        val root = JSONObject()
        // 2 = الزيارات بقت بتحمل بنودها والمتابعات بتحمل حالتها. النسخ القديمة (1) لسه بتتقري.
        // **مش بنرفع الرقم** مع المجموعات السبعة الجديدة: القارئ بياخد الغايب كصفر،
        // والتطبيق القديم اللي على تليفون مساعد بيقرا الإصدار 2 عادي بدل ما يرفض الملف كله.
        root.put("version", 2)
        root.put("createdAt", nowIso)

        root.put("patients", patientsJson(repo))
        // قايمة الأدوية في نفس النسخة: من غيرها الاسترجاع بيرجّع المرضى والفلوس ويسيب
        // «قائمة الأدوية» فاضية. المفتاح الجديد مابيكسرش نسخة أقدم من التطبيق: اللي
        // مابيعرفوش بيتخطاه، فالملف بيتقري على تليفون لسه ماحدّثش.
        root.put("drugs", BackupRestore.drugsJson(repo.drugs()))
        // قايمة الخدمات والأسعار: النسخة كانت بتحمل المرضى والفلوس وحدهم، فالاسترجاع
        // بيرجّع العيادة من غير أسعارها. نفس الشكل اللي الصفحة بتكتبه في `services`.
        root.put("services", BackupRestore.servicesJson(repo.services()))

        root.put("payments", paymentsJson(repo))
        root.put("visits", visitsJson(repo))
        root.put("followups", followupsJson(repo))
        root.put("discounts", discountsJson(repo))
        root.put("expenses", expensesJson(repo))
        root.put("stores", storesJson(repo))
        root.put("storePays", storePaysJson(repo))
        root.put("supplies", suppliesJson(repo))
        root.put("bookings", bookingsJson(repo))
        root.put("prescriptions", prescriptionsJson(repo))
        return root.toString()
    }

    // ---- الكتابة: أسماء حقول الصفحة بالحرف ----

    private val CAIRO = java.time.ZoneId.of("Africa/Cairo")

    /**
     * `time` في مستند الحجز: ساعة ٢٤ بصيغة HH:mm، لأن الصفحة بتقراها بـregex أرقام.
     * مش بتتعرض للدكتور في أي شاشة (الشاشة بتعرض ١٢ ساعة بـ ص/م من `Fmt.time`)،
     * و`Fmt.two` بتضمن صفر قبل الرقم بدل أي formatter بيتلخبط مع اللغة.
     */
    private fun clockOf(i: java.time.Instant): String {
        val t = i.atZone(CAIRO).toLocalTime()
        return Fmt.two(t.hour) + ":" + Fmt.two(t.minute)
    }

    private fun patientsJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        repo.patients().forEach { p ->
            val o = JSONObject()
                .put("id", p.id).put("name", p.name).put("phone", p.phone)
                .put("address", p.address)
                // `notes` هو اسم الصفحة (app.js:6124)؛ التطبيق بيقرا `notes` الأول.
                .put("notes", p.note)
                .put("createdAt", p.createdAt.toString())
            // **خطة العلاج جوه ملف المريض** (`dental.plan`): من غيرها الاسترجاع
            // بيرجّع المرضى والحسابات ويسيب خطط العلاج فاضية — بيانات طبية تضيع
            // وهي متسجلة. المفتاح بيتكتب بس لما يكون فيه خطة، فالملف مايكبرش بلا داعي.
            if (p.plan.isNotEmpty()) {
                val plan = JSONArray()
                p.plan.forEach { st ->
                    val e = JSONObject()
                        .put("id", st.id).put("serviceId", st.serviceId)
                        .put("serviceName", st.serviceName)
                        .put("done", st.done)
                        .put("date", st.addedAt.toString())
                        .put("doneAt", st.doneAt?.toString() ?: "")
                        .put("note", st.note)
                    st.tooth?.let { e.put("tooth", it) }
                    plan.put(e)
                }
                o.put("dental", JSONObject().put("plan", plan))
            }
            arr.put(o)
        }
        return arr
    }

    private fun paymentsJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        // `payments()` مش `patients().flatMap { paymentsOf }`: دفعة مريضها مش في القايمة
        // (نت واقع، كاش فاضي) مالهاش صف في الطريق التاني، وكانت بتغيب عن النسخة
        // وهي موجودة في السحابة.
        repo.payments().forEach { pay ->
            val o = JSONObject()
                .put("id", pay.id).put("patientId", pay.patientId)
                .put("amount", pay.amount).put("method", pay.method.label)
                .put("date", pay.at.toString())
                // `by` هو اسم الصفحة (app.js:5815)؛ التطبيق كان بيكتب `recordedBy` لوحده.
                .put("by", pay.recordedBy)
            if (pay.note.isNotBlank()) o.put("note", pay.note)
            if (pay.visitId.isNotBlank()) o.put("visitId", pay.visitId)
            pay.editedAt?.let { o.put("editedAt", it.toString()) }
            // الدفعة الملغاة بتفضل في النسخة بمبلغها ومين سجّلها — نفس قاعدة السجل.
            pay.voidedAt?.let { o.put("voidedAt", it.toString()) }
            if (pay.voidedBy.isNotBlank()) o.put("voidedBy", pay.voidedBy)
            arr.put(o)
        }
        return arr
    }

    private fun visitsJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        repo.patients().forEach { p ->
            repo.visitsOf(p.id).forEach { v ->
                val items = JSONArray()
                v.services.forEach { l ->
                    items.put(
                        JSONObject().put("serviceId", l.serviceId).put("name", l.name)
                            .put("price", l.price).put("qty", l.qty)
                    )
                }
                val o = JSONObject()
                    .put("id", v.id).put("patientId", v.patientId)
                    .put("date", v.at.toString())
                    // `items` هو اسم الصفحة (app.js:6310)، والتطبيق بيقرا `services` أو `items`.
                    .put("items", items)
                    .put("discount", v.discount)
                    // الصافي بعد الخصم — نفس اللي الصفحة بتحسبه من `price`.
                    .put("price", v.total)
                    .put("followUp", v.isFollowUp)
                if (v.bookingId.isNotBlank()) o.put("bookingId", v.bookingId)
                // «تعديل الفلوس» بيسيب مبلغ مش مساوي للبنود؛ الحقل ده بيرجّعه بالحرف.
                v.priceOverride?.let { o.put("priceOverride", it) }
                arr.put(o)
            }
        }
        return arr
    }

    private fun followupsJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        repo.followUps().forEach { f ->
            val o = JSONObject()
                .put("id", f.id).put("patientId", f.patientId)
                .put("patientName", f.patientName)
                // `date` هو اسم الصفحة؛ `due` كان اسم التطبيق لوحده.
                .put("date", f.due.toString())
                .put("note", f.note).put("done", f.done).put("cancelled", f.cancelled)
                .put("everyDays", f.everyDays).put("missedCount", f.missedCount)
                .put("rollCount", f.rollCount)
            if (f.bookingId.isNotBlank()) o.put("bookingId", f.bookingId)
            if (f.closedAt.isNotBlank()) o.put("closedAt", f.closedAt)
            if (f.lastAction.isNotBlank()) o.put("lastAction", f.lastAction)
            f.lastActionAt?.let { o.put("lastActionAt", it.toString()) }
            f.origDate?.let { o.put("origDate", it.toString()) }
            f.rollFrom?.let { o.put("rollFrom", it.toString()) }
            f.rolledAt?.let { o.put("rolledAt", it.toString()) }
            f.missedOn?.let { o.put("missedOn", it.toString()) }
            f.prevDate?.let { o.put("prevDate", it.toString()) }
            arr.put(o)
        }
        return arr
    }

    private fun discountsJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        repo.patients().forEach { p ->
            repo.discountsOf(p.id).forEach { d ->
                arr.put(
                    JSONObject().put("id", d.id).put("patientId", d.patientId)
                        .put("amount", d.amount).put("date", d.date)
                        .put("note", d.note).put("createdAt", d.createdAt)
                )
            }
        }
        return arr
    }

    private fun expensesJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        repo.expenses().forEach { e ->
            arr.put(
                JSONObject().put("id", e.id)
                    // الصفحة بتسمّي التصنيف `category` (app.js:6391)، والتطبيق `type`.
                    .put("category", e.type).put("amount", e.amount)
                    .put("date", e.at.toString()).put("note", e.note)
            )
        }
        return arr
    }

    private fun storesJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        repo.stores().forEach { s ->
            arr.put(
                JSONObject().put("id", s.id).put("name", s.name)
                    .put("phone", s.phone).put("opening", s.opening)
            )
        }
        return arr
    }

    private fun storePaysJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        // `allStorePays()` مش `stores().flatMap { storePaysOf }`: دفعة استور اتمسح
        // استوره لسه في المصروفات ولسه محسوبة، فبتغيب عن النسخة في الطريق التاني.
        repo.allStorePays().forEach { sp ->
            val o = JSONObject()
                .put("id", sp.id).put("storeId", sp.storeId)
                .put("amount", sp.amount).put("date", sp.at.toString())
                .put("note", sp.note)
            // المصروف المربوط: الاسترجاع بيعمل مصروف الدفعة بنفسه، والربط هو اللي
            // بيمنع الفلوس تتحسب مرتين.
            sp.expenseId?.let { o.put("expenseId", it) }
            arr.put(o)
        }
        return arr
    }

    private fun suppliesJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        repo.supplies().forEach { s ->
            arr.put(
                JSONObject().put("id", s.id).put("name", s.name)
                    .put("qty", s.qty).put("minQty", s.minQty)
                    .put("storeId", s.storeId).put("status", s.status)
                    .put("orderedAt", s.orderedAt).put("note", s.note)
            )
        }
        return arr
    }

    private fun bookingsJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        repo.bookings().forEach { b ->
            val o = JSONObject()
                .put("id", b.id).put("patientId", b.patientId)
                .put("patientName", b.patientName)
                .put("date", b.date.toString())
                // `date` + `time` هو العقد اللي الصفحة بتكتبه (app.js:6139).
                .put("time", clockOf(b.at))
                .put("followUp", b.isFollowUp)
                .put("notes", b.note)
                .put("serviceName", b.serviceName).put("serviceId", b.serviceId)
                .put("price", b.price).put("discount", b.discount)
                .put("serviceGross", b.serviceGross)
                .put("status", b.status)
                .put("rollCount", b.rollCount)
            if (b.followUpId.isNotBlank()) o.put("fromFollowup", b.followUpId)
            if (b.cancelKind.isNotBlank()) o.put("cancelKind", b.cancelKind)
            b.origDate?.let { o.put("origDate", it.toString()) }
            b.rollFrom?.let { o.put("rollFrom", it.toString()) }
            b.rolledAt?.let { o.put("rolledAt", it.toString()) }
            arr.put(o)
        }
        return arr
    }

    private fun prescriptionsJson(repo: ClinicRepo): JSONArray {
        val arr = JSONArray()
        repo.prescriptions().forEach { rx ->
            val items = JSONArray()
            rx.lines.forEach { l ->
                items.put(JSONObject().put("name", l.drugEn).put("dose", l.doseAr).put("qty", l.qty))
            }
            arr.put(
                JSONObject().put("id", rx.id).put("patientId", rx.patientId)
                    .put("patientName", rx.patientName)
                    .put("date", rx.at.toString())
                    // `items` و`notes` زي الصفحة (app.js:6425) — روشتة من غير بنودها ورقة بيضة.
                    .put("items", items).put("notes", rx.notes)
            )
        }
        return arr
    }

    /** بيفك النسخة ويقول كام سجل فيها — التطبيق بيطبّقها بعد تأكيد. */
    fun inspect(json: String): Map<String, Int> {
        // القايمة دي بتقرا نفس ملف درايف اللي الاسترجاع بيقراه. من غير الفك هنا،
        // ملف الصفحة (base64 لجواه gzip) بيرمي في JSONObject، و`runCatching` في
        // BackupPage بترجع null — فالليستة تطلع من غير عدد ولا زرار استرجاع،
        // وده بالظبط العرض اللي كان بيقول «مفيش نسخة».
        val root = JSONObject(BackupEnvelope.unwrap(json))
        // كل مجموعة الاسترجاع بيعرفها — اللي في الليستة بيبان عددها في الحوار قبل
        // التأكيد، واللي مش فيها بيرجع صفر ويسيب الدكتور يتفاجئ بعد ما يدوس.
        return listOf(
            "patients", "payments", "visits", "followups", "drugs", "services",
            "discounts", "expenses", "stores", "storePays", "bookings", "prescriptions", "supplies"
        )
            .associateWith { root.optJSONArray(it)?.length() ?: 0 }
    }

    /**
     * عدد سجلات النسخة — **الرقم اللي بيقرر إذا كانت تترفع أصلًا**.
     *
     * ملف مش مفهوم بيرجع صفر بدل ما يرمي: اللي بينادي ([DriveBackup.backupNow])
     * بيستخدمه كحارس، والحارس اللي بيرمي هو حارس مابيشتغلش.
     */
    fun recordsOf(json: String): Int = runCatching { inspect(json).values.sum() }.getOrDefault(0)
}
