package com.example.univalle_mobile_dogapp_equipo_tres.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.univalle_mobile_dogapp_equipo_tres.model.Appointment
import com.example.univalle_mobile_dogapp_equipo_tres.repository.AppointmentRepository
import com.example.univalle_mobile_dogapp_equipo_tres.repository.DogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

// ViewModel compartido por Nueva Cita, Detalle y Editar mientras cada HU crea el suyo.
// Ya usa Firestore y Hilt; el Home tiene su propio HomeViewModel (HU 2.0).
@HiltViewModel
class AppointmentViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository,
    private val dogRepository: DogRepository
) : ViewModel() {

    private val _selectedAppointment = MutableLiveData<Appointment?>()
    val selectedAppointment: LiveData<Appointment?> = _selectedAppointment

    private val _breeds = MutableLiveData<List<String>>()
    val breeds: LiveData<List<String>> = _breeds

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _saveSuccess = MutableLiveData(false)
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _deleteSuccess = MutableLiveData(false)
    val deleteSuccess: LiveData<Boolean> = _deleteSuccess

    private val _updateSuccess = MutableLiveData(false)
    val updateSuccess: LiveData<Boolean> = _updateSuccess

    fun loadBreeds() {
        if (!_breeds.value.isNullOrEmpty()) return
        viewModelScope.launch {
            _breeds.value = dogRepository.getAllBreeds()
        }
    }

    fun createAppointment(
        petName: String,
        breed: String,
        ownerName: String,
        phone: String,
        symptom: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val imageUrl = dogRepository.getDogImageByBreed(breed)
            val appointment = Appointment(
                petName = petName.trim(),
                breed = breed.trim(),
                ownerName = ownerName.trim(),
                phone = phone.trim(),
                symptom = symptom,
                imageUrl = imageUrl
            )
            val turn = appointmentRepository.createAppointment(appointment)
            _isLoading.value = false
            _saveSuccess.value = turn != null
        }
    }

    fun resetSaveSuccess() {
        _saveSuccess.value = false
    }

    fun loadAppointmentById(id: Int) {
        viewModelScope.launch {
            _selectedAppointment.value = appointmentRepository.getAppointmentById(id)
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            if (appointmentRepository.deleteAppointment(appointment.id)) {
                _selectedAppointment.value = null
                _deleteSuccess.value = true
            }
        }
    }

    fun resetDeleteSuccess() {
        _deleteSuccess.value = false
    }

    fun editAppointment(
        original: Appointment,
        petName: String,
        breed: String,
        ownerName: String,
        phone: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val trimmedBreed = breed.trim()
            val breedChanged = !trimmedBreed.equals(original.breed.trim(), ignoreCase = true)
            val updatedImageUrl = if (breedChanged || original.imageUrl.isBlank()) {
                dogRepository.getDogImageByBreed(trimmedBreed)
            } else {
                original.imageUrl
            }

            val updatedAppointment = original.copy(
                petName = petName.trim(),
                breed = trimmedBreed,
                ownerName = ownerName.trim(),
                phone = phone.trim(),
                imageUrl = updatedImageUrl
            )
            val updated = appointmentRepository.updateAppointment(updatedAppointment)
            if (updated) _selectedAppointment.value = updatedAppointment
            _isLoading.value = false
            _updateSuccess.value = updated
        }
    }

    fun resetUpdateSuccess() {
        _updateSuccess.value = false
    }
}
