package com.example.appointcare.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appointcare.model.UserModel
import com.example.appointcare.repository.UserRepository
import com.example.appointcare.repository.UserRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserViewModel : ViewModel() {

    private val repo: UserRepository = UserRepositoryImpl()
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // ⏳ Loading
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // ❌ Error message
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    // ✅ Success
    private val _isSuccess = MutableStateFlow(false)
    val isSuccess = _isSuccess.asStateFlow()

    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String) -> Unit
    ) {

        _isLoading.value = true

        FirebaseAuth.getInstance()
            .signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->

                _isLoading.value = false

                if (task.isSuccessful) {

                    val user = FirebaseAuth.getInstance().currentUser

                    if (user != null && user.isEmailVerified) {
                        onResult(true, "Login Successful")
                    } else {
                        FirebaseAuth.getInstance().signOut()
                        onResult(false, "Please verify your email before login.")
                    }

                } else {

                    val errorMessage = when (task.exception) {

                        is com.google.firebase.auth.FirebaseAuthInvalidUserException ->
                            "This email is not registered."

                        is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException ->
                            "Incorrect password. Please try again."

                        else ->
                            "Login failed. Please try again."
                    }

                    onResult(false, errorMessage)
                }
            }
    }

    // 🔐 REGISTER
    fun register(user: UserModel, password: String) {

        if (user.email.isEmpty() || password.isEmpty()) {
            _errorMessage.value = "Email and password required"
            return
        }

        _isLoading.value = true

        repo.register(user, password) { success, message ->
            _isLoading.value = false

            if (success) {
                _isSuccess.value = true
            } else {
                _errorMessage.value = message ?: "Registration failed"
            }
        }
    }

    // 🔁 PASSWORD RESET
    fun sendPasswordReset(email: String) {

        if (email.isEmpty()) {
            _errorMessage.value = "Enter your email"
            return
        }

        _isLoading.value = true

        repo.sendPasswordReset(email) { success, message ->
            _isLoading.value = false

            if (success) {
                _isSuccess.value = true
            } else {
                _errorMessage.value = message ?: "Failed to send reset email"
            }
        }
    }

    // 🚪 LOGOUT
    fun logout() {
        repo.logout()
    }

    // 🔄 Reset success state
    fun resetSuccess() {
        _isSuccess.value = false
    }

    // 🔄 Clear error
    fun clearError() {
        _errorMessage.value = null
    }
}