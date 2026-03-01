package com.example.appointcare.model

data class AppointmentModel(
    val appointmentId: String = "",
    val userId: String = "",
    val doctorName: String = "",
    val date: String = "",
    val time: String = "",
    val status: String = "",
    val problem: String = ""
)