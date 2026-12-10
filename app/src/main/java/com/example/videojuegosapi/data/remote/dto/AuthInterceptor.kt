package com.example.videojuegosapi.data.remote

import com.example.videojuegosapi.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

//interceptor de las peticiones salientes, exige JSON e inserta Bearer token si hay sesion guardada
class AuthInterceptor (private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenManager.token.first() }
        val request = chain.request().newBuilder().header("Accept", "application/json").apply {
            if (!token.isNullOrBlank()) {
                header("Authorization", "Bearer $token")
            }
        }
            .build()
        return chain.proceed(request)
    }
}