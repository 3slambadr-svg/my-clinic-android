package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Patient
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * الحد الحقيقي للصلاحية: **طبقة البيانات**، مش الشاشة.
 *
 * اختبارات المصفوفة في androidTest بتحقن `IdentityState` في `AppState` وبترسم شاشات،
 * فبتشوف رفض الشاشة. لو البوابة في المستودع اتشالت (زي اللي حصل في فرع
 * lanes/red-patients-flag)، كل الحالات دي بتفضل خضرا — لأنها مابتلمسش السطر ده.
 * الاختبارات دي بتلمسه: مستودع حقيقي، بيانات محمّلة، و`patients()` نفسه.
 */
class RepoPermissionTest {

    /** المريض بيتحط في مرآة المستودع زي ما `loadAll` بيحطها، من غير شبكة. */
    private fun seed(repo: FirestoreRepo, patient: Patient) {
        val field = FirestoreRepo::class.java.getDeclaredField("patientList")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        (field.get(repo) as MutableList<Patient>).add(patient)
    }

    private val p = Patient("p1", "أحمد محمود", "01000000001")

    @Test
    fun a_repo_with_the_key_lists_patients() {
        val repo = FirestoreRepo("u-doc", canBrowsePatients = true)
        seed(repo, p)
        assertTrue("اللي عنده المفتاح لازم يشوف المرضى", repo.patients().isNotEmpty())
    }

    @Test
    fun a_repo_without_the_key_lists_none_even_with_data_loaded() {
        val repo = FirestoreRepo("u-asst", canBrowsePatients = false)
        seed(repo, p)
        assertTrue(
            "البوابة في المستودع نفسه: بيانات محمّلة + مفتاح مقفول = مفيش ليستة",
            repo.patients().isEmpty()
        )
    }

    @Test
    fun the_lookup_still_works_without_the_key() {
        val repo = FirestoreRepo("u-asst", canBrowsePatients = false)
        seed(repo, p)
        assertTrue(
            "المساعد لسه بيلاقي مريض يحجزه أو يكتب له روشتة",
            repo.patientsForLookup().isNotEmpty()
        )
    }

    @Test
    fun the_default_is_closed() {
        // لازم البذرة: على مرآة فاضية الشرط ده بيعدّي سواء الافتراضي فاتح
        // أو مقفول — يعني اختبار مايقدرش يفشل. بالبذرة، الافتراضي بقى مقفول
        // (FirestoreRepo و ClinicRepo الاتنين)، والسطر ده هو اللي هيفشل لو
        // حد رجّعه فاتح تاني.
        val repo = FirestoreRepo("u1")
        seed(repo, p)
        assertTrue(
            "الافتراضي لازم يبقى منع، مش صلاحية",
            repo.patients().isEmpty()
        )
    }

    @Test
    fun the_demo_repo_follows_the_same_rule() {
        val open = DemoRepo(LocalDate.of(2026, 12, 25), canBrowsePatients = true)
        val shut = DemoRepo(LocalDate.of(2026, 12, 25), canBrowsePatients = false)
        assertTrue(open.patients().isNotEmpty())
        assertTrue("نفس البوابة في النسخة التجريبية", shut.patients().isEmpty())
        assertTrue("والاختيار شغال فيها كمان", shut.patientsForLookup().isNotEmpty())
    }
}
