package com.example.videojuegosapi.data.repository

import com.example.videojuegosapi.data.ApiResult
import com.example.videojuegosapi.data.local.TokenManager
import com.example.videojuegosapi.data.remote.ApiService
import com.example.videojuegosapi.data.remote.dto.LoginRequest
import com.example.videojuegosapi.data.remote.dto.RegisterRequest
import com.example.videojuegosapi.data.remote.dto.UserDto
import com.example.videojuegosapi.data.safeApiCall

class AuthRepository (
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): ApiResult<UserDto> {
        val result = safeApiCall { api.login(LoginRequest(email = email, password = password)) }
        return when (result) {
            is ApiResult.Success -> {
                val user = result.data.user ?: UserDto(id= 0, name= email.substringBefore("@"), email= email)
                tokenManager.save(
                    token = result.data.resolvedToken,
                    userId = user.id,
                    name = user.name,
                    email = user.email
                )
                ApiResult.Success(user)
            }
            is ApiResult.Error -> result
        }
    }

    suspend fun register(name: String, email: String, password: String): ApiResult<UserDto> {
        val result = safeApiCall {
            api.register(RegisterRequest(name = name, email = email, password = password))
        }
        return when ( result) {
            is ApiResult.Success-> {
                val token = result.data .resolvedToken
                if(token.isNotBlank()) {
                    val user = result.data.user ?: UserDto(id= 0, name = name, email = email)
                    tokenManager.save(
                        token = token,
                        userId = user.id,
                        name = user.name,
                        email = user.email
                    )
                    ApiResult.Success(user)
                } else {
                    login(email = email, password = password)
                }
            }
            is ApiResult.Error -> result
        }
    }

    suspend fun logout(): ApiResult<Unit> {
        val result = safeApiCall { api.logout() }
        tokenManager.clear()
        return when(result) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> result
        }
    }

    suspend fun getUser(id: Int): ApiResult<UserDto>{
        return safeApiCall { api.getUser(id) }
    }
}