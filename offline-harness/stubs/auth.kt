package com.google.firebase.auth

class FirebaseUser(val uid: String)

class FirebaseAuth {
    var currentUser: FirebaseUser? = FirebaseUser("uid-doctor")
    companion object {
        private val I = FirebaseAuth()
        fun getInstance(): FirebaseAuth = I
    }
}
