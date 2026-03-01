package com.example.appointcare.model

data class DoctorModel(
    val doctorId: String = "",   // Used only inside app
    val name: String = "",
    val specialization: String = "",
    val experience: String = ""
)