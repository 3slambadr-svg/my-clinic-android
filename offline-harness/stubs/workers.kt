package com.drbadr.myclinic.core

import android.content.Context
import com.google.firebase.firestore.DocumentSnapshot

/**
 * بدايل الشغل اللي بيشتغل والتطبيق مقفول: الجلسة، السجل، الأحداث، ودرايف.
 * كل بديل بيسجّل إنه اتنادى، عشان التأكيد يقدر يقول «مفيش رفع خالص» مش «الرفع فشل».
 */
sealed interface CloudAuth {
    data object NotConfigured : CloudAuth
    data object SignedOut : CloudAuth
    data class SignedIn(val uid: String, val email: String) : CloudAuth
    data class Failed(val cause: String) : CloudAuth
}

object AuthGate {
    var currentState: CloudAuth = CloudAuth.SignedOut
    fun current(): CloudAuth = currentState
}

object EventLog {
    private val seen = mutableSetOf<String>()
    fun key(collection: String, doc: DocumentSnapshot): String = collection + "/" + doc.id
    fun key(collection: String, docId: String, createdAt: String): String =
        collection + "/" + docId + "/" + createdAt
    fun wasSeen(ctx: Context, key: String): Boolean = seen.contains(key)
    fun markSeen(ctx: Context, key: String) { seen.add(key) }
}

object EventPoster {
    var posts = 0
    suspend fun post(ctx: Context, collection: String, doc: DocumentSnapshot) { posts++ }
}

object Probe {
    var authConstructed = 0
    var uploads = 0
    var payloads = 0
    fun reset() { authConstructed = 0; uploads = 0; payloads = 0 }
}

/** نفس واجهة `core/Drive.kt` — النسخة الاحتياطية بتاخد توكن من أي مصدر. */
interface TokenSource {
    fun accessToken(): String?
}

class DriveAuth(val ctx: Context) : TokenSource {
    init { Probe.authConstructed++ }
    override fun accessToken(): String? = "token"
    enum class State { NOT_CONNECTED, CONNECTED, EXPIRED, BLOCKED }
    companion object {
        // مفاتيح إشعار «درايف مش متوصل» — الباكب (ملف حقيقي) بيستخدمها، فبديل
        // DriveAuth لازم يشيلها زي الأصل بالحرف.
        const val KEY_DRIVE = "drive"
        const val DRIVE_GAP_MS = 12L * 60L * 60L * 1000L
        var expiredFlag = false
        fun expired(ctx: Context): Boolean = expiredFlag
        // الباكب بيسأل قبل ما يستسلم: هل فيه موافقة قديمة تتجدد بهدوء؟
        fun granted(ctx: Context): Boolean = false
        fun state(ctx: Context): State = State.NOT_CONNECTED
        suspend fun renew(ctx: Context): Boolean = false
        // الباكب (ملف حقيقي) بيمسح التوكن المرفوض ويجيب واحد جديد — البديل لازم
        // يشيل نفس الاسمين وإلا الهارنس مايكومپايلش.
        fun invalidate(ctx: Context) {}
        // نفس سلوك `accessToken()` في البديل ("token"): الهارنس بيقيس إن الباكب
        // **وصل** للرفع لما الحساب مدير (`backupworker.admin.uploads`)، فتجديد
        // وهمي بيرجّع توكن هو اللي بيحافظ على المعنى ده.
        suspend fun ensure(ctx: Context): String? = "token"
    }
}

object BackupPayload {
    fun build(repo: ClinicRepo, at: String): String { Probe.payloads++; return "{\"at\":\"$at\"}" }
}

// نفس شكل `core/Drive.kt` بالحرف: الاسم والحجم مش كفاية — `BackupWorker` بيسجّل وقت
// الملف بـ`Fmt.stamp(r.value.modifiedTime)`، والستَب اللي كان ناقص الحقل ده وقّف
// الهارنس عن الكومبايل من ٢٩/١٢ (unresolved reference 'modifiedTime').
class BackupFile(val id: String, val name: String, val modifiedTime: String, val size: Long)

class DriveBackup(private val tokens: TokenSource, private val ctx: Context? = null) {
    sealed interface Result<out T> {
        data class Ok<T>(val value: T) : Result<T>
        // نفس شكل `core/Drive.kt` بالحرف: `authFailed` معناه «التوكن مرفوض» وبيقود
        // محاولة واحدة بتوكن جديد في الباكب.
        data class Err(val cause: String, val authFailed: Boolean = false) : Result<Nothing>
    }
    /**
     * نفس توقيع `Drive.kt` بعد «النسخة الآمنة»: عدّاد لكل مجموعة وعدّاد السيرفر
     * (`serverCounts`) بيدخلوا في قرار «النسخة ناقصة؟». الستب بيرجّع Ok دايمًا، والفحص
     * بيقيس الحارس اللي في `BackupWorker` نفسه مش الرفع.
     */
    fun backupNow(
        json: String,
        name: String,
        perCollection: Map<String, Int> = emptyMap(),
        serverCounts: Map<String, Int> = emptyMap()
    ): Result<BackupFile> {
        Probe.uploads++
        lastPerCollection = perCollection
        lastServerCounts = serverCounts
        return Result.Ok(BackupFile("file-" + name, name, "", json.length.toLong()))
    }

    /** آخر نسخة موجودة على الدرايف — `BackupWorker` بيقارن عدّاداتها قبل ما يرفع. */
    fun newestDescription(): String? = newest

    /**
     * الفولدر ظاهر للحزمة دي؟ (`drive.file` مابيشوفش ملفات حزمة تانية).
     * الستب بيقول «ظاهر» — الفحص بيقيس إن الكود بيسأل قبل الرفع.
     */
    fun folderVisible(): Result<String> = Result.Ok("folder")

    /**
     * الرفع على مرحلتين: الملف بيتكتب `.partial`، وبعدين بيتنزّل ويتحقق وبعدها
     * بيتسمّى. الستب بيعمل نفس الترتيب ويسجّل إنه اتنادى.
     */
    fun uploadVerified(backup: VerifiedBackup, description: String): Result<BackupFile> {
        Probe.uploads++
        lastDescription = description
        return Result.Ok(
            BackupFile(
                "file-" + BackupNaming.fileName(backup.manifest.createdAtEpochMs),
                BackupNaming.fileName(backup.manifest.createdAtEpochMs),
                "",
                backup.bytes.size.toLong()
            )
        )
    }

    var lastDescription: String? = null

    var newest: String? = null
    var lastPerCollection: Map<String, Int> = emptyMap()
    var lastServerCounts: Map<String, Int> = emptyMap()
}

/**
 * بديل [HealthState] في الهارنس: علامات في الذاكرة بدل SharedPreferences.
 *
 * [HealthWorker] نفسه (WorkManager) مش بيتكمبايل هنا؛ اللي بيتكمبايل هو النداءات من
 * الباكب (`backupOk`) والدياج (`noteError`) — من غيرهم الهارنس مايتكمبايلش أصلاً.
 */
object HealthState {
    var backupOkAt: Long = 0L
    var errorAt: Long = 0L
    var errorLabel: String = ""
    var seenAt: Long = 0L

    fun lastBackupOkAt(ctx: Context): Long = backupOkAt
    fun backupOk(ctx: Context) { backupOkAt = System.currentTimeMillis() }
    fun lastErrorAt(ctx: Context): Long = errorAt
    fun lastErrorLabel(ctx: Context): String = errorLabel
    fun noteError(ctx: Context, label: String) {
        errorAt = System.currentTimeMillis()
        errorLabel = label
    }
    fun errorSeenAt(ctx: Context): Long = seenAt
    fun markErrorSeen(ctx: Context, at: Long) { seenAt = at }
    fun clear(ctx: Context) { backupOkAt = 0L; errorAt = 0L; errorLabel = ""; seenAt = 0L }
    fun ensure(ctx: Context) {}
    fun cancel(ctx: Context) {}
}
