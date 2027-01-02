package com.google.firebase

/**
 * ستب لـ`com.google.firebase.Timestamp` — الهارنس مابيحمّلش firebase-firestore
 * الحقيقي، والكود بيلاقي `FieldValue.serverTimestamp()` بيرجّع `Timestamp`،
 * فالمقارنة النصية لوحدها كانت هتسيب الحالة دي unresolved.
 *
 * الحقيقي بياخد ثواني + نانوثانية، وده بياخد ملي ثانية — الفرق مش مؤثر في أي
 * حاجة في الهارنس (اللي بيتقاس سلوك، مش دقة وقت فايرستور).
 */
class Timestamp(private val millis: Long) {
    fun toDate(): java.util.Date = java.util.Date(millis)
    fun toMillis(): Long = millis
    fun getSeconds(): Long = millis / 1000L
    fun getNanoseconds(): Int = ((millis % 1000L) * 1_000_000L).toInt()
}
