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
class NewAppointmentViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository,
    private val dogRepository: DogRepository
) : ViewModel() {

    private val _breeds = MutableLiveData<List<String>>()
    val breeds: LiveData<List<String>> = _breeds

    private val _isFormValid = MutableLiveData(false)
    val isFormValid: LiveData<Boolean> = _isFormValid

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _showSymptomError = MutableLiveData(false)
    val showSymptomError: LiveData<Boolean> = _showSymptomError

    private val _saveSuccess = MutableLiveData(false)
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    fun loadBreeds() {
        if (!_breeds.value.isNullOrEmpty()) return
        viewModelScope.launch {
            _breeds.value = dogRepository.getAllBreeds()
        }
    }

    fun onFieldsChanged(petName: String, breed: String, ownerName: String, phone: String) {
        _isFormValid.value = AppointmentForm.isComplete(petName, breed, ownerName, phone)
    }

    fun saveAppointment(
        petName: String,
        breed: String,
        ownerName: String,
        phone: String,
        symptom: String
    ) {
        if (_isLoading.value == true) return
        if (!AppointmentForm.isSymptomSelected(symptom)) {
            _showSymptomError.value = true
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val appointment = Appointment(
                petName = petName.trim(),
                breed = breed.trim(),
                ownerName = ownerName.trim(),
                phone = phone.trim(),
                symptom = symptom,
                imageUrl = dogRepository.getDogImageByBreed(breed)
            )
            val turn = appointmentRepository.createAppointment(appointment)
            _isLoading.value = false
            _saveSuccess.value = turn != null
        }
    }

    fun onSymptomErrorShown() {
        _showSymptomError.value = false
    }

    fun onSaveHandled() {
        _saveSuccess.value = false
    }
}