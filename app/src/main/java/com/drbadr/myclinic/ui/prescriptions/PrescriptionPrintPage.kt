package com.drbadr.myclinic.ui

/**
 * إعدادات العيادة اللي الريبو بيوفرها (الاسم، العنوان، التليفون، المواعيد).
 *
 * **زرار «طباعة» مابيستخدمهاش خلاص.** الطباعة بقت على ورقته نفسها — الصورة اللي فيها
 * هيدر العيادة واللوجو والشريط الذهبي (نفس اللي بتتبعت على واتساب)، على مقاس A4 حقيقي:
 * [RxPaper.a4Pages]. قبل كده كان فيه ورقة تانية بترسم هيدر نصّي من الإعدادات دي، وفي
 * نسخة الديمو كانت بتطبع «عيادة تجريبية» ورقم تليفون وهمي — وده اللي اتشال.
 *
 * الواجهة فضلت هنا لأن الريبو ([com.drbadr.myclinic.core.FirestoreRepo] و
 * [com.drbadr.myclinic.core.DemoRepo]) بينفّذها.
 */

interface ClinicInfo {
    fun clinicName(): String?
    fun clinicSubtitle(): String?
    fun clinicAddress(): String?
    fun clinicPhone(): String?
    fun clinicHours(): String?
}
