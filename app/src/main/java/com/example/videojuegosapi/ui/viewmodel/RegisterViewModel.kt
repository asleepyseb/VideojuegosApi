package com.example.videojuegosapi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.videojuegosapi.data.ApiResult
import com.example.videojuegosapi.data.remote.dto.RegisterRequest
import com.example.videojuegosapi.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(val name: String = "", val email: String = "", val password: String = "",
    val passwordConfirmation: String = "", val nameError: String? = null, val emailError: String? = null,
    val passwordError: String? = null, val passwordConfirmationError: String? = null, val generalError: String? = null,
    val isLoading: Boolean = false, val registerSuccess: Boolean = false)

class RegisterViewModel(private val authRepository: AuthRepository): ViewModel(){
    private var _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun nameChange(newName: String){
        _uiState.update {
            it.copy(name = newName, nameError = null, generalError = null)
        }
    }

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

    fun confPassChange(confirmPass: String){
        _uiState.update {
            it.copy(passwordConfirmation = confirmPass, passwordConfirmationError = null, generalError = null)
        }
    }

    fun onRegisterClick(){
        val current = _uiState.value
        val trimmedName = current.name.trim()
        val trimmedEmail = current.email.trim()
        val nameErr = when {
            trimmedName.isBlank() -> "Ingresa tu nombre"
            else -> null
        }
        val emailErr = when {
            trimmedEmail.isBlank() -> "Ingresa tu correo electrónico"
            !trimmedEmail.contains("@") -> "Ingresa un correo válido"
            else -> null
        }
        val passErr = when {
            current.password.isBlank() -> "Ingresa una contraseña"
            current.password.length < 8 -> "Debe tener al menos 8 caracteres"
            else -> null
        }
        val confirmErr = when {
            current.passwordConfirmation.isBlank() -> "Confirma tu contraseña"
            current.passwordConfirmation != current.password -> "Las contraseñas no coinciden"
            else -> null
        }

        if (nameErr != null || emailErr != null || passErr != null || confirmErr != null) {
            _uiState.update {
                it.copy(
                    nameError = nameErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    passwordConfirmationError = confirmErr,
                    generalError = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, nameError = null, emailError = null, passwordError = null,
                    passwordConfirmationError = null, generalError = null)
            }
            val request = RegisterRequest(current.name, current.email, current.password)
            when (val result = authRepository.register(current.name, current.email, current.password)){
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, registerSuccess = true)
                    }
                }
                is ApiResult.Error -> {
                    val apiNameError = result.fieldErrors["name"]?.firstOrNull()
                    val apiEmailError = result.fieldErrors["email"]?.firstOrNull()
                    val apiPasswordError = result.fieldErrors["password"]?.firstOrNull()
                    val hasFieldErrors = listOf(apiNameError, apiEmailError, apiPasswordError).any {
                        it != null
                    }
                    val showGeneralMessage = if (result.code == 422 && hasFieldErrors) {
                        null
                    }
                    else {
                        result.message
                    }
                    _uiState.update {
                        it.copy(isLoading = false, nameError = apiNameError, emailError = apiEmailError,
                            passwordError = apiPasswordError, generalError = showGeneralMessage)
                    }
                }
            }
        }
    }

    fun onRegisterNavigated() {
        _uiState.update { it.copy(registerSuccess = false) }
    }
}