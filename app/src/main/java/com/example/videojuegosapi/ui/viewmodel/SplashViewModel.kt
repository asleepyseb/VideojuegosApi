package com.example.videojuegosapi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SplashDestination{
    HOME, LOGIN
}

data class SplashUiState(val isLoading: Boolean = false, val destination: SplashDestination? = null)

class SplashViewModel(private val hasSavedToken: suspend () -> Boolean): ViewModel(){
    private var _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession(){
        viewModelScope.launch {
            delay(500)
            val loggedIn = try {
                hasSavedToken()
            }
            catch (_: Exception){
                false
            }
            _uiState.update {
                it.copy(isLoading = false, destination = if (loggedIn){
                    SplashDestination.HOME
                }
                else{
                    SplashDestination.LOGIN
                })
            }
        }
    }
}