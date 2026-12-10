
package com.example.videojuegosapi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.videojuegosapi.data.ApiResult
import com.example.videojuegosapi.data.remote.dto.DeveloperDto
import com.example.videojuegosapi.data.remote.dto.GameDto
import com.example.videojuegosapi.data.remote.dto.GameRequest
import com.example.videojuegosapi.data.remote.dto.GenreDto
import com.example.videojuegosapi.data.repository.DeveloperRepository
import com.example.videojuegosapi.data.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GameUiState(
    val games: List<GameDto> = emptyList(),
    val developers: List<DeveloperDto> = emptyList(),
    val genres: List<GenreDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

class GameViewModel(
    private val gameRepository: GameRepository,
    private val developerRepository: DeveloperRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            val gamesResult = gameRepository.getGames()
            val developersResult = developerRepository.getDevelopers()
            val genresResult = gameRepository.getGenres()

            _uiState.value = _uiState.value.copy(
                games = (gamesResult as? ApiResult.Success)?.data
                    ?: _uiState.value.games,
                developers = (developersResult as? ApiResult.Success)?.data
                    ?: _uiState.value.developers,
                genres = (genresResult as? ApiResult.Success)?.data
                    ?: _uiState.value.genres,
                isLoading = false,
                error = listOf(gamesResult, developersResult, genresResult)
                    .filterIsInstance<ApiResult.Error>()
                    .firstOrNull()?.message
            )
        }
    }

    fun createGame(request: GameRequest) {
        viewModelScope.launch {
            saveResult(gameRepository.createGame(request), "Videojuego registrado")
        }
    }

    fun updateGame(id: Int, request: GameRequest) {
        viewModelScope.launch {
            saveResult(gameRepository.updateGame(id, request), "Videojuego actualizado")
        }
    }

    fun deleteGame(id: Int) {
        viewModelScope.launch {
            when (val result = gameRepository.deleteGame(id)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        message = "Videojuego eliminado",
                        error = null
                    )
                    loadData()
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.message
                    )
                }
            }
        }
    }

    private fun saveResult(
        result: ApiResult<*>,
        successMessage: String
    ) {
        when (result) {
            is ApiResult.Success -> {
                _uiState.value = _uiState.value.copy(
                    message = successMessage,
                    error = null
                )
                loadData()
            }

            is ApiResult.Error -> {
                _uiState.value = _uiState.value.copy(
                    error = result.message
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            error = null,
            message = null
        )
    }
}
