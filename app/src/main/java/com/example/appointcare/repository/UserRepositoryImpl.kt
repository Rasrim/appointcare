package com.example.appointcare.repository

import com.example.appointcare.model.UserModel
import com.google.firebase.auth.*
import com.google.firebase.database.FirebaseDatabase

class UserRepositoryImpl : UserRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().reference

    // 🔐 REGISTER
    override fun register(
        user: UserModel,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {

        auth.createUserWithEmailAndPassword(user.email, password)
            .addOnSuccessListener { result ->

                val firebaseUser = result.user
                val uid = firebaseUser?.uid

                if (firebaseUser == null || uid == null) {
                    onResult(false, "User creation failed.")
                    return@addOnSuccessListener
                }

                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(user.fullName)
                    .build()

                firebaseUser.updateProfile(profileUpdates)
                    .addOnCompleteListener {

                        val newUser = user.copy(
                            uid = uid,
                            role = "patient"
                        )

                        db.child("users")
                            .child(uid)
                            .setValue(newUser)
                            .addOnSuccessListener {
                                firebaseUser.sendEmailVerification()
                                onResult(true, null)
                            }
                            .addOnFailureListener {
                                onResult(false, it.message)
                            }
                    }
            }
            .addOnFailureListener {
                onResult(false, it.message)
            }
    }

    // 🔐 LOGIN
    override fun login(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user == null) {
                    onResult(false, "Login failed.")
                    return@addOnSuccessListener
                }

                if (user.isEmailVerified) {
                    onResult(true, null)
                } else {
                    onResult(false, "Please verify your email first.")
                }
            }
            .addOnFailureListener { exception ->
                when (exception) {
                    is FirebaseAuthInvalidUserException -> onResult(false, "Email is not registered.")
                    is FirebaseAuthInvalidCredentialsException -> onResult(false, "Incorrect password. Please try again.")
                    else -> onResult(false, exception.message ?: "Login failed.")
                }
            }
    }

    // 🚪 LOGOUT
    override fun logout() {
        auth.signOut()
    }

    // 📩 EMAIL VERIFICATION
    override fun sendEmailVerification(onResult: (Boolean, String?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onResult(false, "No logged in user")
            return
        }
        user.sendEmailVerification()
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { onResult(false, it.message) }
    }

    // 🔁 PASSWORD RESET
    override fun sendPasswordReset(email: String, onResult: (Boolean, String?) -> Unit) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { onResult(false, it.message) }
    }

    // 👤 GET USER
    override fun getUser(uid: String, onResult: (UserModel?) -> Unit) {
        db.child("users")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val user = snapshot.getValue(UserModel::class.java)
                if (user != null) {
                    onResult(user)
                } else {
                    fallbackUser(onResult)
                }
            }
            .addOnFailureListener {
                fallbackUser(onResult)
            }
    }

    // ✏ UPDATE USER
    override fun updateUser(user: UserModel, onResult: (Boolean, String?) -> Unit) {
        db.child("users")
            .child(user.uid)
            .setValue(user)
            .addOnSuccessListener {
                // Also update FirebaseAuth display name and profile pic
                val firebaseUser = auth.currentUser
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(user.fullName)
                    .setPhotoUri(user.profileImageUrl?.let { android.net.Uri.parse(it) })
                    .build()
                firebaseUser?.updateProfile(profileUpdates)
                onResult(true, null)
            }
            .addOnFailureListener {
                onResult(false, it.message)
            }
    }

    // 🔎 CURRENT USER
    override fun getCurrentUser(): UserModel? {
        val firebaseUser = auth.currentUser
        return firebaseUser?.let {
            UserModel(
                uid = it.uid,
                email = it.email ?: "",
                fullName = it.displayName ?: "User",
                profileImageUrl = it.photoUrl?.toString()
            )
        }
    }

    // 📧 EMAIL VERIFIED?
    override fun isEmailVerified(): Boolean {
        return auth.currentUser?.isEmailVerified == true
    }

    // 🔥 Fallback helper
    private fun fallbackUser(onResult: (UserModel?) -> Unit) {
        val firebaseUser = auth.currentUser
        if (firebaseUser != null) {
            onResult(
                UserModel(
                    uid = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    fullName = firebaseUser.displayName ?: "User",
                    profileImageUrl = firebaseUser.photoUrl?.toString()
                )
            )
        } else {
            onResult(null)
        }
    }
}