package com.drbadr.myclinic.core

import com.drbadr.myclinic.BuildConfig
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.tasks.await
import java.time.Instant

/**
 * قراية وكتابة خريطة الأسنان وخطة العلاج — **الحقل `dental` بس** على مستند المريض.
 *
 * **ليه ملف لوحده مش جوه `FirestoreRepo`:** المستودع بيبني مرآة محلية لكل صف
 * (`Patient`)، والخريطة مش صف — هي حقل جوه مستند المريض بيتقرا لما الملف يتفتح.
 * حطها في المرآة معناه تعديل على الموديل وعلى `rowOf` وعلى كل تحميل، عشان رقم
 * بيتغيّر لما الدكتور يبص على ضرس. الفايل ده بيمس حقل واحد، وباقي المستودع مابيتغيّرش.
 *
 * **اللي بيتحفظ هو اللي بيتكتب:** `update(mapOf("dental" to …))` — مش `set` على
 * المستند. الطلب مش بيبعت اسم المريض ولا تليفونه ولا ملاحظاته، فمستحيل يمسحها،
 * ومستحيل يكتب مريض ممسوح من الصفحة كسجل فاضي. والقاعدة على فايربيج بتقرا الحقل ده
 * وتطلب [PERM_EDIT] معاه.
 *
 * **والطابور واحد:** أي كتابة ماقدرتش تتأكد من السحابة بتدخل [Outbox] زي كل كتابة
 * تانية (`patch = true` بيعيدها بـ`update`)، فمفيش مسار كتابة تاني بيتفرّع عنه.
 */
object DentalStore {

    /**
     * مفتاح الصلاحية اللي بيسمح بتعديل الخريطة والخطة.
     *
     * الدكتور دايمًا معاه: [canEdit] بيسأل [can] اللي بترجّع `true` للـadmin قبل ما
     * تبص على المفاتيح. المساعد بيبدأ مقفول (مش في `ASSISTANT_TRUE`) والدكتور بيفتحه
     * له من شاشة الصلاحيات. والسيرفر بيفرضه كمان — مش الزرار بس.
     */
    const val PERM_EDIT = Perms.DENTAL_EDIT

    /** قراية الخريطة: نجحت أو فشلت بسبب بيتقال للدكتور. */
    sealed class Load {
        data class Ok(val record: DentalRecord) : Load()
        data class Failed(val cause: String) : Load()
    }

    fun canEdit(identity: IdentityState): Boolean = identity.can(PERM_EDIT)

    /**
     * قراية خريطة مريض من مستنده.
     *
     * مريض لسه مالوش `dental` (أغلب المرضى) بيرجع سجل فاضي و`exists = true`: دي حالة
     * عادية، مش خطأ — الشاشة بترسم ٣٢ سنة سليمة وتقول «مفيش علاج مسجل».
     * القراية الفاشلة (مفيش نت ومفيش كاش، أو المستند مش موجود) ليها سبب مكتوب،
     * والشاشة بتقوله بدل ما ترسم خريطة فاضية كأنها الحقيقة.
     */
    suspend fun load(patientId: String, db: FirebaseFirestore? = null): Load {
        return try {
            val store = db ?: Cloud.db()
            val snap = store.document(Cloud.CLINIC_PATH)
                .collection("patients").document(patientId)
                .get().await()
            if (!snap.exists()) {
                Load.Failed("ملف المريض مش موجود في السحابة دلوقتي — الخريطة مابتتعرضش")
            } else {
                Load.Ok(DentalRecord.fromMap(snap.get(DentalRecord.FIELD)))
            }
        } catch (e: Exception) {
            Load.Failed("مقدرتش أقرا خريطة الأسنان: " + refusalCode(e))
        }
    }

    /**
     * حفظ الخريطة والخطة.
     *
     * بيرجع إيصال الكتابة زي أي كتابة في التطبيق، وبيبلّغ [onDone] بالحالة النهائية
     * لما السحابة ترد: `ACKED` اتكتبت، `QUEUED` محفوظة على الجهاز وهتتبعت، و`FAILED`
     * مع سبب مقروء — والحالة التالتة دي اللي الشاشة لازم تقولها، مش تسيب الزرار
     * يقول «اتحفظ» وهو مرفوض.
     */
    fun save(
        patientId: String,
        record: DentalRecord,
        uid: String,
        db: FirebaseFirestore? = null,
        onDone: (WriteState, String?) -> Unit = { _, _ -> }
    ): WriteReceipt {
        if (BuildConfig.READ_ONLY) throw ReadOnlyWriteRefused("تعديل خريطة الأسنان")
        val now = Instant.now()
        val clean = record.sanitized().copy(updatedAt = now, updatedBy = uid)
        val fields: Map<String, Any> = mapOf(DentalRecord.FIELD to clean.toMap())
        val key = "patients/$patientId.dental"
        try {
            val store = db ?: Cloud.db()
            val doc = store.document(Cloud.CLINIC_PATH).collection("patients").document(patientId)
            doc.update(fields)
                .addOnSuccessListener {
                    // النبضة: سكريبت تلجرام يعدّي دلوقتي بدل ما يستنى مؤقته. ملف المريض
                    // اتغيّر، وده اللي الدكتور طلبه في إشعارات الملف (٢٨/١٢).
                    InstantPoll.ping("patient-edit")
                    onDone(WriteState.ACKED, null)
                }
                .addOnFailureListener { e ->
                    val missing = e is FirebaseFirestoreException &&
                        e.code == FirebaseFirestoreException.Code.NOT_FOUND
                    if (missing) {
                        // مفيش مستند في السحابة: مفيش مريض نكتب عليه. اختراع مستند
                        // جديد بحقل أسنان بس أسوأ من الفشل — بيدّي ملف بلا اسم.
                        onDone(WriteState.FAILED, "المريض ده مش موجود في السحابة — اتعمل تحديث للبيانات وجرّب تاني")
                        return@addOnFailureListener
                    }
                    if (terminalRefusal(e)) {
                        // القاعدة رفضت الطلب نفسه: الصلاحية مش مفعّلة على الحساب (أو
                        // اتقفلت وهو شغال). إعادة المحاولة مش هتغيّر الكلمة.
                        val cause = if (refusalCode(e) == FirebaseFirestoreException.Code.PERMISSION_DENIED.name) {
                            "السيرفر رفض حفظ خريطة الأسنان: صلاحية «تعديل خريطة الأسنان» مش مفعّلة على الحساب. " +
                                "الدكتور يفعّلها من الإعدادات ← المستخدمين والصلاحيات"
                        } else {
                            "السيرفر رفض حفظ خريطة الأسنان (" + refusalCode(e) + ") — مش هتتبعت تاني"
                        }
                        onDone(WriteState.FAILED, cause)
                        return@addOnFailureListener
                    }
                    // نت واقع أو سحابة مش جاوبة: الكتابة بتتحفظ على الجهاز وبتتبعت لوحدها.
                    Outbox.enqueue("patients", patientId, fields, uid, patch = true)
                    Outbox.schedule()
                    onDone(WriteState.QUEUED, null)
                }
        } catch (e: Exception) {
            // السحابة مش متظبطة أصلاً (نسخة تجريبية) أو البيانات نفسها غلط. البيانات
            // الغلط مالهاش إعادة محاولة — بتفشل وتقول ليه؛ الباقي بيروح للطابور.
            if (terminalRefusal(e)) {
                onDone(WriteState.FAILED, "مقدرتش أحفظ خريطة الأسنان (" + refusalCode(e) + ")")
            } else {
                Outbox.enqueue("patients", patientId, fields, uid, patch = true)
                Outbox.schedule()
                onDone(WriteState.QUEUED, null)
            }
        }
        // الإيصال لقطة وقت النداء زي `patchExisting`: الرد الحقيقي بيوصل في `onDone`.
        return WriteReceipt("patients", patientId, WriteState.QUEUED)
    }
}
