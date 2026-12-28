package com.drbadr.myclinic.core

import com.google.firebase.firestore.FirebaseFirestore

object Cloud {
    const val CLINIC_PATH = "clinics/main2"
    val configured: Boolean get() = true
    fun db(): FirebaseFirestore = FirebaseFirestore.getInstance()
    // نفس توقيع الحقيقي: `Boolean`. الـstub القديم كان بيرجّع Unit فخلّى كود
    // الإنتاج يتضعّف عشانه — الأداة تتصلح، مش التطبيق.
    fun init(ctx: android.content.Context): Boolean = configured
    fun isReady(): Boolean = configured
}
