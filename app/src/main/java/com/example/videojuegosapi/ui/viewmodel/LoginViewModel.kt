package com.example.videojuegosapi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.videojuegosapi.data.ApiResult
import com.example.videojuegosapi.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(val email: String = "", val password: String = "", val isLoading: Boolean = false,
    val emailError: String? = null, val passwordError: String? = null, val generalError: String? = null,
    val loginSuccess: Boolean = false)

class LoginViewModel(private val authRepository: AuthRepository): ViewModel(){
    private var _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun emailChange(newEmail: String){
        _uiState.update {
            it.copy(email = newEmail, emailError = null, generalError = null)
        }
    }

    fun passChange(newPass: String){
        _uiState.update {
            it.copy(password = newPass, passwordError = null, generalError = null)
        }
    }

    fun login(){
        val current = _uiState.value
        val trimmedEmail = current.email.trim()
        val emailErr = when {
            trimmedEmail.isBlank() -> "Ingresa tu correo electrónico"
            !trimmedEmail.contains("@") -> "Ingresa un correo válido"
            else -> null
        }
        val passErr = when {
            current.password.isBlank() -> "Ingresa tu contraseña"
            else -> null
        }
        if(emailErr != null || passErr != null){
            _uiState.update {
                it.copy(emailError = emailErr, passwordError = passErr, generalError = null)
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, emailError = null, passwordError = null, generalError = null)
            }
            when (val result = authRepository.login(_uiState.value.email, _uiState.value.password)){
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, loginSuccess = true)
                    }
                }
                is ApiResult.Error -> {
                    val apiEmailError = result.fieldErrors["email"]?.firstOrNull()
                    val apiPasswordError = result.fieldErrors["password"]?.firstOrNull()
                    val showGeneralMessage = if (result.code == 422 && (apiEmailError != null || apiPasswordError != null)) {
                        null
                    }
                    else {
                        result.message
                    }
                    _uiState.update {
                        it.copy(isLoading = false, emailError = apiEmailError, passwordError = apiPasswordError,
                            generalError = showGeneralMessage)
                    }
                }
            }
        }
    }

    fun onLoginNavigated(){
        _uiState.update {
            it.copy(loginSuccess = false)
        }
    }
}