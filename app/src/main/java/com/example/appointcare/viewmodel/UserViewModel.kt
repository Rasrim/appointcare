package com.example.appointcare.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appointcare.repository.UserRepositoryImpl

class UserViewModel : ViewModel() {

    private val repo = UserRepositoryImpl()

    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        repo.login(email, password, onResult)
    }
}
