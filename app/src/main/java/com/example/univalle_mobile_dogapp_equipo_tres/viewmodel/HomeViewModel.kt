package com.example.univalle_mobile_dogapp_equipo_tres.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.univalle_mobile_dogapp_equipo_tres.model.Appointment
import com.example.univalle_mobile_dogapp_equipo_tres.repository.AppointmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    appointmentRepository: AppointmentRepository
) : ViewModel() {

    // Lista de citas desde Firestore; se actualiza sola cuando se crea, edita o elimina una cita
    val appointments: LiveData<List<Appointment>> =
        appointmentRepository.getAppointments().asLiveData()
}
