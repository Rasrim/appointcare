package com.example.appointcare.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.appointcare.model.AppointmentModel
import com.example.appointcare.repository.AppointmentRepository

class AppointmentViewModel : ViewModel() {

    private val repository = AppointmentRepository()

    private val _appointments = MutableLiveData<List<AppointmentModel>>()
    val appointments: LiveData<List<AppointmentModel>> = _appointments

    fun bookAppointment(appointment: AppointmentModel, onResult: (Boolean) -> Unit) {
        repository.bookAppointment(appointment, onResult)
    }

    fun loadUserAppointments(userId: String) {
        repository.getUserAppointments(userId) {
            _appointments.value = it
        }
    }
}