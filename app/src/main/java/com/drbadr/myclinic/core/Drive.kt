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

class DriveBackup(private val tokens: TokenSource) {

    companion object {
        const val FOLDER_NAME = "Clinic App Backups"
        const val KEEP = 15
        const val SHOW_ON_RESTORE = 3
        private const val API = "https://www.googleapis.com/drive/v3"
        private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3"
    }

    sealed interface Result<out T> {
        data class Ok<T>(val value: T) : Result<T>
        data class Err(val cause: String) : Result<Nothing>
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

    /** فولدر النسخ، وبيتعمل لو مش موجود. */
    fun folderId(): Result<String> {
        if (token() == null) return Result.Err("مفيش صلاحية Drive — محتاج تدخل تاني أو تربط الحساب")
        val q = URLEncoder.encode(
            "mimeType='application/vnd.google-apps.folder' and name='$FOLDER_NAME' and trashed=false",
            "UTF-8"
        )
        val c = conn("$API/files?q=$q&fields=files(id,name)&spaces=drive", "GET")
        return try {
            val body = c.inputStream.bufferedReader().use { it.readText() }
            val files = JSONObject(body).optJSONArray("files")
            if (files != null && files.length() > 0) {
                Result.Ok(files.getJSONObject(0).getString("id"))
            } else {
                createFolder()
            }
        } catch (e: Exception) {
            Result.Err("مقدرتش أوصل لـ Drive: ${e.message ?: e.javaClass.simpleName}")
        } finally {
            c.disconnect()
        }
    }

    private fun createFolder(): Result<String> {
        val c = conn("$API/files", "POST")
        c.doOutput = true
        c.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        return try {
            c.outputStream.use { it.write("""{"name":"$FOLDER_NAME","mimeType":"application/vnd.google-apps.folder"}""".toByteArray()) }
            val body = c.inputStream.bufferedReader().use { it.readText() }
            Result.Ok(JSONObject(body).getString("id"))
        } catch (e: Exception) {
            Result.Err("مقدرتش أعمل فولدر النسخ: ${e.message ?: e.javaClass.simpleName}")
        } finally {
            c.disconnect()
        }
    }

    /** يرفع نسخة واحدة، وبعدين يشيل الأقدم فوق الـ15. */
    fun backupNow(json: String, name: String): Result<BackupFile> {
        val folder = when (val f = folderId()) {
            is Result.Ok -> f.value
            is Result.Err -> return f
        }
        val boundary = "myclinic-${System.currentTimeMillis()}"
        val meta = JSONObject().put("name", name).put("parents", JSONArray().put(folder)).toString()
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
            Result.Err("الرفع فشل: ${e.message ?: e.javaClass.simpleName}")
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
            Result.Err("مقدرتش أقرا قايمة النسخ: ${e.message ?: e.javaClass.simpleName}")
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
            Result.Err("تنزيل النسخة فشل: ${e.message ?: e.javaClass.simpleName}")
        } finally {
            c.disconnect()
        }
    }

    private fun prune() {
        val all = (list(KEEP + 20) as? Result.Ok)?.value ?: return
        all.drop(KEEP).forEach { old ->
            val c = conn("$API/files/${old.id}", "DELETE")
            runCatching { c.responseCode }.also { c.disconnect() }
        }
    }
}

/** حمولة النسخة: نفس أسماء الحقول اللي الصفحة بتقراها. */
object BackupPayload {

    fun build(repo: ClinicRepo, nowIso: String): String {
        // نسخة العيادة الكاملة بتبني من `patients()`. حساب مش مسموح له بالمرضى
        // مايبنيش نسخة خالص — نسخة فاضية بتبعت وتنجح وتمسح اللي قبلها على درايف.
        // الرفض على العلم مش على ليستة فاضية: عيادة جديدة مافيهاش مرضى ولسه ليها نسخة.
        require(repo.canBrowsePatients) {
            "الحساب ده مش مسموح له بقراية المرضى — مفيش نسخة احتياطية"
        }
        val root = JSONObject()
        root.put("version", 1)
        root.put("createdAt", nowIso)

        val patients = JSONArray()
        repo.patients().forEach { p ->
            patients.put(
                JSONObject()
                    .put("id", p.id).put("name", p.name).put("phone", p.phone)
                    .put("address", p.address).put("note", p.note)
            )
        }
        root.put("patients", patients)

        val payments = JSONArray()
        repo.patients().forEach { p ->
            repo.paymentsOf(p.id).forEach { pay ->
                payments.put(
                    JSONObject()
                        .put("id", pay.id).put("patientId", pay.patientId)
                        .put("amount", pay.amount).put("method", pay.method.label)
                        .put("date", pay.at.toString()).put("recordedBy", pay.recordedBy)
                )
            }
        }
        root.put("payments", payments)

        val visits = JSONArray()
        repo.patients().forEach { p ->
            repo.visitsOf(p.id).forEach { v ->
                visits.put(
                    JSONObject()
                        .put("id", v.id).put("patientId", v.patientId)
                        .put("price", v.total).put("discount", v.discount)
                        .put("date", v.at.toString()).put("followUp", v.isFollowUp)
                )
            }
        }
        root.put("visits", visits)

        val followups = JSONArray()
        repo.followUps().forEach { f ->
            followups.put(
                JSONObject().put("id", f.id).put("patientId", f.patientId)
                    .put("patientName", f.patientName).put("due", f.due.toString())
            )
        }
        root.put("followups", followups)

        return root.toString()
    }

    /** بيفك النسخة ويقول كام سجل فيها — التطبيق بيطبّقها بعد تأكيد. */
    fun inspect(json: String): Map<String, Int> {
        val root = JSONObject(json)
        return listOf("patients", "payments", "visits", "followups")
            .associateWith { root.optJSONArray(it)?.length() ?: 0 }
    }
}
