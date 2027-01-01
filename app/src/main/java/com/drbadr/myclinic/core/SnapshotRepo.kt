package com.drbadr.myclinic.core

/**
 * **نسخة مقروءة من المستودع، آمنة على ثريد تاني** (٢/١).
 *
 * `Money` بيلف على كل تاريخ العيادة، وده لازم يشتغل على `Dispatchers.Default` عشان
 * الشاشة ماتعلّقش. بس قوايم المستودع (`FirestoreRepo`) `mutableListOf` عادية: قراءتها
 * من ثريد تاني وسَط تحديث من السحابة بترمي `ConcurrentModificationException` أو بتقرا
 * نص تعديل. فالنسخة بتتاخد **على الـmain thread** (نسخ مراجع، رخيص)، وكل الحساب بعدها
 * بيقرا من قوايم خاصة ماحدش بيعدّلها.
 *
 * كل النداءات التانية (الكتابة، الهوية، الإعدادات) بتعدي للمستودع الأصلي عن طريق
 * الـdelegation — النسخة دي **للقراية والحساب بس**، ومابتتكتبش على السحابة.
 */
class SnapshotRepo(base: ClinicRepo) : ClinicRepo by base {

    private val snapshotPatients: List<Patient> = base.patients().toList()
    private val snapshotLookup: List<Patient> = base.patientsForLookup().toList()
    private val patientsById: Map<String, Patient> = snapshotLookup.associateBy { it.id }

    private val snapshotVisits: List<Visit> = base.visits().toList()
    private val visitsByPatient: Map<String, List<Visit>> = snapshotVisits.groupBy { it.patientId }

    private val snapshotPayments: List<Payment> = base.payments().toList()
    private val paymentsByPatient: Map<String, List<Payment>> = snapshotPayments.groupBy { it.patientId }

    private val snapshotExpenses: List<Expense> = base.expenses().toList()
    private val snapshotFollowUps: List<FollowUp> = base.followUps().toList()

    private val snapshotDiscounts: List<Discount> = base.discounts().toList()
    private val discountsByPatient: Map<String, List<Discount>> = snapshotDiscounts.groupBy { it.patientId }

    private val snapshotServices: List<Service> = base.services().toList()

    override fun patients(): List<Patient> = snapshotPatients
    override fun patientsForLookup(): List<Patient> = snapshotLookup
    override fun patient(id: String): Patient? = patientsById[id]

    override fun visits(): List<Visit> = snapshotVisits
    override fun visitsOf(patientId: String): List<Visit> = visitsByPatient[patientId] ?: emptyList()

    override fun payments(): List<Payment> = snapshotPayments
    override fun paymentsOf(patientId: String): List<Payment> = paymentsByPatient[patientId] ?: emptyList()

    override fun expenses(): List<Expense> = snapshotExpenses
    override fun followUps(): List<FollowUp> = snapshotFollowUps

    override fun discounts(): List<Discount> = snapshotDiscounts
    override fun discountsOf(patientId: String): List<Discount> = discountsByPatient[patientId] ?: emptyList()

    override fun services(): List<Service> = snapshotServices
}
