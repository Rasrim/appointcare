package com.example.appointcare.repository

import com.example.appointcare.model.UserModel

interface UserRepository {

    // 🔐 Register new user
    fun register(
        user: UserModel,
        password: String,
        onResult: (Boolean, String?) -> Unit
    )

    // 🔐 Login
    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    )

    // 🚪 Logout
    fun logout()

    // 📩 Send email verification
    fun sendEmailVerification(
        onResult: (Boolean, String?) -> Unit
    )

    // 🔁 Forgot password
    fun sendPasswordReset(
        email: String,
        onResult: (Boolean, String?) -> Unit
    )

    // 👤 Get user
    fun getUser(
        uid: String,
        onResult: (UserModel?) -> Unit
    )

    // ✏️ Update profile
    fun updateUser(
        user: UserModel,
        onResult: (Boolean, String?) -> Unit
    )

    // 🔎 Current user
    fun getCurrentUser(): UserModel?

    // 📧 Email verification status
    fun isEmailVerified(): Boolean
}