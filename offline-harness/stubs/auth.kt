package com.google.firebase.auth

class FirebaseUser(val uid: String) {
    /** الـID token — بيتحط في هيدر `Authorization` بتاع `/alert`. */
    fun getIdToken(forceRefresh: Boolean): com.google.android.gms.tasks.Task<GetTokenResult> {
        val t = com.google.android.gms.tasks.Task<GetTokenResult>()
        t.succeed(GetTokenResult("id-token-stub"))
        return t
    }
}

class GetTokenResult(val token: String?)

class AuthResult(val user: FirebaseUser?)

class FirebaseAuth {
    var currentUser: FirebaseUser? = FirebaseUser("uid-doctor")
    var signInShouldFail = false
    fun signInWithEmailAndPassword(email: String, password: String): com.google.android.gms.tasks.Task<AuthResult> {
        val t = com.google.android.gms.tasks.Task<AuthResult>()
        if (signInShouldFail) t.fail(Exception("auth failed")) else t.succeed(AuthResult(currentUser))
        return t
    }
    companion object {
        private val I = FirebaseAuth()
        fun getInstance(): FirebaseAuth = I
    }
}
