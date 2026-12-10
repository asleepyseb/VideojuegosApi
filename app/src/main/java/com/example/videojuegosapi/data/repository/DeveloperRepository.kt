package com.example.videojuegosapi.data.repository

import com.example.videojuegosapi.data.ApiResult
import com.example.videojuegosapi.data.remote.ApiService
import com.example.videojuegosapi.data.remote.dto.DeveloperDto
import com.example.videojuegosapi.data.remote.dto.DeveloperRequest
import com.example.videojuegosapi.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class DeveloperRepository(private val api: ApiService) {

    private val _changes = MutableSharedFlow<DataChange>(extraBufferCapacity = 1)
    val changes: SharedFlow<DataChange> = _changes.asSharedFlow()

    suspend fun getDevelopers(): ApiResult<List<DeveloperDto>> {
        return safeApiCall { api.getDevelopers() }
    }

    suspend fun getDeveloper(id: Int): ApiResult<DeveloperDto> {
        return safeApiCall { api.getDeveloper(id) }
    }

    suspend fun createDeveloper(request: DeveloperRequest): ApiResult<DeveloperDto> {
        val result = safeApiCall { api.createDeveloper(request) }
        if (result is ApiResult.Success) {
            _changes.tryEmit(DataChange.Saved)
        }
        return result
    }

    suspend fun updateDeveloper(id: Int, request: DeveloperRequest): ApiResult<DeveloperDto> {
        val result = safeApiCall { api.updateDeveloper(id, request) }
        if (result is ApiResult.Success) {
            _changes.tryEmit(DataChange.Saved)
        }
        return result
    }

    suspend fun deleteDeveloper(id: Int): ApiResult<Unit> {
        val result = safeApiCall { api.deleteDeveloper(id) }
        return when (result) {
            is ApiResult.Success -> {
                _changes.tryEmit(DataChange.Deleted)
                ApiResult.Success(Unit)
            }
            is ApiResult.Error -> result
        }
    }
}