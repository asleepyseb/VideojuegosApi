package com.example.videojuegosapi.ui

//indicador para dibujar en la pantalla
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message :String) : UiState<Nothing>
}