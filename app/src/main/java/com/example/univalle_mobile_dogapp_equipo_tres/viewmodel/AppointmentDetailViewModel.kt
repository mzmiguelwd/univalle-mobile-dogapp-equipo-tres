package com.example.univalle_mobile_dogapp_equipo_tres.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.univalle_mobile_dogapp_equipo_tres.model.Appointment
import com.example.univalle_mobile_dogapp_equipo_tres.repository.AppointmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppointmentDetailViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository
) : ViewModel() {

    private val _appointment = MutableLiveData<Appointment?>()
    val appointment: LiveData<Appointment?> = _appointment

    private val _deleteSuccess = MutableLiveData(false)
    val deleteSuccess: LiveData<Boolean> = _deleteSuccess

    fun loadAppointment(id: Int) {
        viewModelScope.launch {
            _appointment.value = appointmentRepository.getAppointmentById(id)
        }
    }

    fun deleteAppointment() {
        val current = _appointment.value ?: return
        viewModelScope.launch {
            if (appointmentRepository.deleteAppointment(current.id)) {
                _deleteSuccess.value = true
            }
        }
    }

    fun onDeleteHandled() {
        _deleteSuccess.value = false
    }
}
