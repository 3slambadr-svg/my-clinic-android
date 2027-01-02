package com.google.firebase

/**
 * `com.google.firebase.Timestamp` — النسخة الاحتياطية بتحوّل أي قيمة من نوعه لنص
 * ISO قبل ما تكتبها في الملف. الستب بيشيل الشكل اللي الكود بيقراه بس.
 */
class Timestamp(val seconds: Long = 0L, val nanoseconds: Int = 0) {
    fun toDate(): java.util.Date = java.util.Date(seconds * 1000L + nanoseconds / 1_000_000L)
}
