package com.example.univalle_mobile_dogapp_equipo_tres.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.univalle_mobile_dogapp_equipo_tres.model.Appointment
import com.example.univalle_mobile_dogapp_equipo_tres.repository.AppointmentRepository
import com.example.univalle_mobile_dogapp_equipo_tres.repository.DogRepository
import com.example.univalle_mobile_dogapp_equipo_tres.utils.AppointmentForm
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditAppointmentViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository,
    private val dogRepository: DogRepository
) : ViewModel() {

    private val _appointment = MutableLiveData<Appointment?>()
    val appointment: LiveData<Appointment?> = _appointment

    private val _breeds = MutableLiveData<List<String>>()
    val breeds: LiveData<List<String>> = _breeds

    private val _isFormValid = MutableLiveData(false)
    val isFormValid: LiveData<Boolean> = _isFormValid

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _updateSuccess = MutableLiveData(false)
    val updateSuccess: LiveData<Boolean> = _updateSuccess

    fun loadAppointment(id: Int) {
        if (_appointment.value?.id == id) return
        viewModelScope.launch {
            _appointment.value = appointmentRepository.getAppointmentById(id)
        }
    }

    fun loadBreeds() {
        if (!_breeds.value.isNullOrEmpty()) return
        viewModelScope.launch {
            _breeds.value = dogRepository.getAllBreeds()
        }
    }

    fun onFieldsChanged(petName: String, breed: String, ownerName: String, phone: String) {
        _isFormValid.value = AppointmentForm.isComplete(petName, breed, ownerName, phone)
    }

    fun updateAppointment(petName: String, breed: String, ownerName: String, phone: String) {
        val original = _appointment.value ?: return
        if (_isLoading.value == true) return
        viewModelScope.launch {
            _isLoading.value = true
            val newBreed = breed.trim()
            val breedChanged = !newBreed.equals(original.breed.trim(), ignoreCase = true)
            val imageUrl = if (breedChanged || original.imageUrl.isBlank()) {
                dogRepository.getDogImageByBreed(newBreed)
            } else {
                original.imageUrl
            }
            val updated = original.copy(
                petName = petName.trim(),
                breed = newBreed,
                ownerName = ownerName.trim(),
                phone = phone.trim(),
                imageUrl = imageUrl
            )
            val success = appointmentRepository.updateAppointment(updated)
            if (success) _appointment.value = updated
            _isLoading.value = false
            _updateSuccess.value = success
        }
    }

    fun onUpdateHandled() {
        _updateSuccess.value = false
    }
}
