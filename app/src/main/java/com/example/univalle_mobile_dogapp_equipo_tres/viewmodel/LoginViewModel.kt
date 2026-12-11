package com.example.univalle_mobile_dogapp_equipo_tres.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.univalle_mobile_dogapp_equipo_tres.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    enum class AuthResult { SUCCESS, LOGIN_ERROR, REGISTER_ERROR }

    private val _isFormValid = MutableLiveData(false)
    val isFormValid: LiveData<Boolean> = _isFormValid

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _authResult = MutableLiveData<AuthResult?>()
    val authResult: LiveData<AuthResult?> = _authResult

    // Login y Regístrate solo se habilitan cuando ambos campos tienen contenido (criterios 8, 12 y 13)
    fun onFieldsChanged(email: String, password: String) {
        _isFormValid.value = email.isNotBlank() && password.isNotBlank()
    }

    fun login(email: String, password: String) {
        authenticate(AuthResult.LOGIN_ERROR) {
            authRepository.login(email.trim(), password)
        }
    }

    fun register(email: String, password: String) {
        authenticate(AuthResult.REGISTER_ERROR) {
            authRepository.register(email.trim(), password)
        }
    }

    fun onAuthResultHandled() {
        _authResult.value = null
    }

    private fun authenticate(errorResult: AuthResult, request: suspend () -> Boolean) {
        if (_isLoading.value == true) return
        viewModelScope.launch {
            _isLoading.value = true
            val success = request()
            _isLoading.value = false
            _authResult.value = if (success) AuthResult.SUCCESS else errorResult
        }
    }
}
