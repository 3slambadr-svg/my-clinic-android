package com.drbadr.myclinic.core

import com.google.firebase.firestore.FirebaseFirestore

object Cloud {
    const val CLINIC_PATH = "clinics/main2"
    val configured: Boolean get() = true
    fun db(): FirebaseFirestore = FirebaseFirestore.getInstance()
    fun init(ctx: android.content.Context) {}
    fun isReady(): Boolean = configured
}
