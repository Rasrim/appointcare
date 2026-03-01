package com.example.appointcare.model

data class UserModel(
    val uid: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: String = "patient",
    val nickname: String? = null,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val profileImageUrl: String? = null
)