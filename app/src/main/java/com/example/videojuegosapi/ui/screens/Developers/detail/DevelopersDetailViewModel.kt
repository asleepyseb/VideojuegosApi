package com.example.videojuegosapi.ui.screens.Developers.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.videojuegosapi.data.ApiResult
import com.example.videojuegosapi.data.remote.dto.DeveloperDto
import com.example.videojuegosapi.data.repository.DataChange
import com.example.videojuegosapi.data.repository.DeveloperRepository
import com.example.videojuegosapi.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DevelopersDetailViewModel(
    private val developerId : Int,
    private val repository: DeveloperRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DeveloperDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<DeveloperDto>> = _uiState.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _deleteError = MutableStateFlow<String?>(null)
    val deleteError: StateFlow<String?> = _deleteError.asStateFlow()

    private val _isDeleted = MutableStateFlow(false)
    val isDeleted : StateFlow<Boolean> = _isDeleted.asStateFlow()

    init {
        loadDeveloper()
        viewModelScope.launch {
            repository.changes.collect { change ->
                if(change is DataChange.Saved) {
                    loadDeveloper()
                }
            }
        }
    }

    fun loadDeveloper() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getDeveloper(developerId)){
                is ApiResult.Success -> UiState.Success(result.data)
                is ApiResult.Error -> UiState.Error(result.message)
            }
        }
    }

    fun deleteDeveloper() {
        viewModelScope.launch {
            _isDeleting.value = true
            _deleteError.value = null
            when (val result = repository.deleteDeveloper(developerId)) {
                is ApiResult.Success -> {
                    _isDeleting.value = false
                    _isDeleted.value = true
                }
                is ApiResult.Error -> {
                    _isDeleting.value = false
                    _deleteError.value = result.message
                }
            }
        }
    }

    fun clearDeleteError() {
        _deleteError.value = null
    }

    fun onDeletedNavigated() {
        _isDeleted.value = false
    }

    class Factory(
        private val developerId: Int,
        private val repository: DeveloperRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DevelopersDetailViewModel(developerId, repository) as T
        }
    }
}