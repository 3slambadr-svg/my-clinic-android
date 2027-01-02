package com.google.firebase

/**
 * ستب لـ`com.google.firebase.Timestamp` — الهارنس مابيحمّلش firebase-firestore
 * الحقيقي. الشكل هنا مطابق للـAPI الحقيقي: ثواني + نانوثانية كـproperties
 * (بتولّد `getSeconds()`/`getNanoseconds()` للنداءات الجاوية)، ومعاهم `toDate`
 * و`toMillis`.
 */
class Timestamp(val seconds: Long = 0L, val nanoseconds: Int = 0) {
    fun toDate(): java.util.Date = java.util.Date(toMillis())
    fun toMillis(): Long = seconds * 1000L + nanoseconds / 1_000_000L
}
