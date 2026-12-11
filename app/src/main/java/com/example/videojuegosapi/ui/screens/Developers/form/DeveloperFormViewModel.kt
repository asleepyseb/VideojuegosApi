package com.example.videojuegosapi.ui.screens.Developers.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.videojuegosapi.data.ApiResult
import com.example.videojuegosapi.data.remote.dto.DeveloperRequest
import com.example.videojuegosapi.data.repository.DeveloperRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeveloperFormUiState(
    val isEditMode: Boolean = false,
    val isInitialLoading: Boolean = false,
    val initialLoadError: String? = null,
    val nombre: String = "",
    val pais: String = "",
    val anioFundacion: String = "",
    val nombreError: String? = null,
    val paisError: String? = null,
    val anioFundacionError: String? = null,
    val generalError: String? = null,
    val isSaving: Boolean = false,
    val isSaveSuccess: Boolean = false,
)

class DeveloperFormViewModel(
    private val developerId: Int?,
    private val repository: DeveloperRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DeveloperFormUiState(
            isEditMode = developerId != null,
            isInitialLoading = developerId != null,
        )
    )
    val uiState: StateFlow<DeveloperFormUiState> = _uiState.asStateFlow()

    init {
        if (developerId != null) {
            loadDeveloper(developerId)
        }
    }

    fun retryLoad() {
        if (developerId != null) {
            loadDeveloper(developerId)
        }
    }

    private fun loadDeveloper(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isInitialLoading = true, initialLoadError = null) }
            when (val result = repository.getDeveloper(id)) {
                is ApiResult.Success -> {
                    val dev = result.data
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            nombre = dev.nombre,
                            pais = dev.pais,
                            anioFundacion = dev.anioFundacion.toString(),
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            initialLoadError = result.message,
                        )
                    }
                }
            }
        }
    }

    fun onNombreChange(value: String) {
        _uiState.update { it.copy(nombre = value, nombreError = null, generalError = null) }
    }

    fun onPaisChange(value: String) {
        _uiState.update { it.copy(pais = value, paisError = null, generalError = null) }
    }

    fun onAnioFundacionChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(4)
        _uiState.update {
            it.copy(anioFundacion = filtered, anioFundacionError = null, generalError = null)
        }
    }

    fun onSaveClick() {
        val current = _uiState.value
        val nombreTrim = current.nombre.trim()
        val paisTrim = current.pais.trim()
        val yearInt = current.anioFundacion.toIntOrNull()

        val nombreErr = if (nombreTrim.isEmpty()) "El nombre es obligatorio" else null
        val paisErr = if (paisTrim.isEmpty()) "El país es obligatorio" else null
        val yearErr = when {
            current.anioFundacion.isBlank() -> "El año de fundación es obligatorio"
            yearInt == null || yearInt < 1800 || yearInt > 2100 -> "Ingresa un año válido"
            else -> null
        }

        if (nombreErr != null || paisErr != null || yearErr != null) {
            _uiState.update {
                it.copy(
                    nombreError = nombreErr,
                    paisError = paisErr,
                    anioFundacionError = yearErr,
                )
            }
            return
        }

        val request = DeveloperRequest(
            nombre = nombreTrim,
            pais = paisTrim,
            anioFundacion = yearInt!!,
            activo = true,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, generalError = null) }
            val result = if (developerId == null) {
                repository.createDeveloper(request)
            } else {
                repository.updateDeveloper(developerId, request)
            }

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, isSaveSuccess = true) }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            nombreError = result.fieldErrors["nombre"]?.firstOrNull(),
                            paisError = result.fieldErrors["pais"]?.firstOrNull(),
                            anioFundacionError = result.fieldErrors["anio_fundacion"]?.firstOrNull(),
                            generalError = if (result.fieldErrors.isEmpty()) result.message else null,
                        )
                    }
                }
            }
        }
    }

    fun onSaveNavigated() {
        _uiState.update { it.copy(isSaveSuccess = false) }
    }

    class Factory(
        private val developerId: Int?,
        private val repository: DeveloperRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DeveloperFormViewModel(developerId, repository) as T
        }
    }
}