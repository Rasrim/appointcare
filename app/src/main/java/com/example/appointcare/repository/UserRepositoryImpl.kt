package com.example.appointcare.repository

import com.google.firebase.auth.FirebaseAuth

class UserRepositoryImpl : UserRepository {

    private val auth = FirebaseAuth.getInstance()

    override fun login(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener {
                onResult(false, it.message)
            }
    }
}
