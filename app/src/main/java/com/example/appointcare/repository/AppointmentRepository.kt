package com.example.appointcare.repository

import com.example.appointcare.model.AppointmentModel
import com.google.firebase.database.FirebaseDatabase

class AppointmentRepository {

    private val database = FirebaseDatabase.getInstance().reference

    fun bookAppointment(
        appointment: AppointmentModel,
        onResult: (Boolean) -> Unit
    ) {

        val id = database.child("appointments").push().key

        if (id == null) {
            onResult(false)
            return
        }

        val updated = appointment.copy(appointmentId = id)

        database.child("appointments")
            .child(id)
            .setValue(updated)
            .addOnCompleteListener {
                onResult(it.isSuccessful)
            }
    }

    fun getUserAppointments(
        userId: String,
        onResult: (List<AppointmentModel>) -> Unit
    ) {
        database.child("appointments")
            .get()
            .addOnSuccessListener { snapshot ->

                val list = mutableListOf<AppointmentModel>()

                for (child in snapshot.children) {
                    val appointment =
                        child.getValue(AppointmentModel::class.java)

                    if (appointment?.userId == userId) {
                        list.add(appointment)
                    }
                }

                onResult(list)
            }
    }
}