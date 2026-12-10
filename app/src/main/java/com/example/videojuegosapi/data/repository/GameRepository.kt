package com.example.videojuegosapi.data.repository

import com.example.videojuegosapi.data.ApiResult
import com.example.videojuegosapi.data.remote.ApiService
import com.example.videojuegosapi.data.remote.dto.GameDto
import com.example.videojuegosapi.data.remote.dto.GameRequest
import com.example.videojuegosapi.data.remote.dto.GenreDto
import com.example.videojuegosapi.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface DataChange {
    data object Saved : DataChange
    data object Deleted : DataChange
}

class GameRepository(private val api: ApiService) {

    private val _changes = MutableSharedFlow<DataChange>(extraBufferCapacity = 1)
    val changes: SharedFlow<DataChange> = _changes.asSharedFlow()

    suspend fun getGames(): ApiResult<List<GameDto>> {
        val result = safeApiCall { api.getGames() }
        if (result !is ApiResult.Success) return result

        val games = result.data
        val needsRelations = games.any { it.desarrollador == null || it.genero == null }
        if (!needsRelations) return result

        val developersMap = (safeApiCall { api.getDevelopers() } as? ApiResult.Success)
            ?.data?.associateBy { it.id }.orEmpty()
        val genresMap = (safeApiCall { api.getGenres() } as? ApiResult.Success)
            ?.data?.associateBy { it.id }.orEmpty()

        val enriched = games.map { game ->
            game.copy(
                desarrollador = game.desarrollador ?: developersMap[game.desarrolladorId],
                genero = game.genero ?: genresMap[game.generoId],
            )
        }
        return ApiResult.Success(enriched)
    }

    suspend fun getGame(id: Int): ApiResult<GameDto> {
        val result = safeApiCall { api.getGame(id) }
        if (result !is ApiResult.Success) return result

        val game = result.data
        val developer = game.desarrollador
            ?: (safeApiCall { api.getDeveloper(game.desarrolladorId) } as? ApiResult.Success)?.data
        val genre = game.genero
            ?: (safeApiCall { api.getGenres() } as? ApiResult.Success)?.data?.find { it.id == game.generoId }

        return ApiResult.Success(game.copy(desarrollador = developer, genero = genre))
    }

    suspend fun createGame(request: GameRequest): ApiResult<GameDto> {
        val result = safeApiCall { api.createGame(request) }
        if (result is ApiResult.Success) {
            _changes.tryEmit(DataChange.Saved)
        }
        return result
    }

    suspend fun updateGame(id: Int, request: GameRequest): ApiResult<GameDto> {
        val result = safeApiCall { api.updateGame(id, request) }
        if (result is ApiResult.Success) {
            _changes.tryEmit(DataChange.Saved)
        }
        return result
    }

    suspend fun deleteGame(id: Int): ApiResult<Unit> {
        val result = safeApiCall { api.deleteGame(id) }
        return when (result) {
            is ApiResult.Success -> {
                _changes.tryEmit(DataChange.Deleted)
                ApiResult.Success(Unit)
            }
            is ApiResult.Error -> result
        }
    }

    suspend fun getGenres(): ApiResult<List<GenreDto>> {
        return safeApiCall { api.getGenres() }
    }
}