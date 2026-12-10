package com.example.videojuegosapi.di

import android.content.Context
import com.example.videojuegosapi.data.local.TokenManager
import com.example.videojuegosapi.data.remote.NetworkModule
import com.example.videojuegosapi.data.repository.AuthRepository
import com.example.videojuegosapi.data.repository.DeveloperRepository
import com.example.videojuegosapi.data.repository.GameRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context.applicationContext)
    private val api = NetworkModule.createApi(tokenManager)

    val authRepository = AuthRepository(api, tokenManager)
    val gameRepository = GameRepository(api)
    val developerRepository = DeveloperRepository(api)
}