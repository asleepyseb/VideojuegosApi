package com.example.videojuegosapi.ui.screens.Developers.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.videojuegosapi.data.ApiResult
import com.example.videojuegosapi.data.remote.dto.DeveloperDto
import com.example.videojuegosapi.data.repository.DeveloperRepository
import com.example.videojuegosapi.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DevelopersListViewModel(
    private val repository: DeveloperRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<DeveloperDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<DeveloperDto>>> = _uiState.asStateFlow()

    init {
        loadDevelopers()
        viewModelScope.launch {
            repository.changes.collect {
                loadDevelopers()
            }
        }
    }

    fun loadDevelopers() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getDevelopers()) {
                is ApiResult.Success -> UiState.Success(result.data)
                is ApiResult.Error -> UiState.Error(result.message)
            }
        }
    }

    class Factory(
        private val repository: DeveloperRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DevelopersListViewModel(repository) as T
        }
    }
}