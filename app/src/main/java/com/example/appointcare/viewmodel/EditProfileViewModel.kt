package com.example.appointcare.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appointcare.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class EditProfileViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    private val _user = MutableStateFlow<UserModel?>(null)
    val user: StateFlow<UserModel?> = _user

    val isLoading = MutableStateFlow(true)

    fun getUser(uid: String) {

        database.child("users")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->

                if (snapshot.exists()) {
                    val userData = snapshot.getValue(UserModel::class.java)
                    _user.value = userData
                }

                isLoading.value = false
            }
            .addOnFailureListener {
                isLoading.value = false
            }
    }

    fun updateUser(updatedUser: UserModel, onResult: (Boolean) -> Unit) {

        val uid = auth.currentUser?.uid ?: return

        database.child("users")
            .child(uid)
            .setValue(updatedUser)
            .addOnSuccessListener {
                _user.value = updatedUser
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }
}