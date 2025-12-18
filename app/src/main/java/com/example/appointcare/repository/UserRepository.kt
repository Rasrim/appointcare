package com.example.appointcare.repository

interface UserRepository {
    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    )
}