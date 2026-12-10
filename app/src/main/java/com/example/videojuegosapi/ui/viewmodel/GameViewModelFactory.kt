
package com.example.videojuegosapi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.videojuegosapi.data.repository.DeveloperRepository
import com.example.videojuegosapi.data.repository.GameRepository

class GameViewModelFactory(
    private val gameRepository: GameRepository,
    private val developerRepository: DeveloperRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(
                gameRepository,
                developerRepository
            ) as T
        }

        throw IllegalArgumentException("ViewModel desconocido")
    }
}
