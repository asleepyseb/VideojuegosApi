package com.example.videojuegosapi.ui.navigation

import androidx.navigation3.runtime.NavKey

//define las rutas para la app

sealed interface AppKey : NavKey {

    data object SplashKey : AppKey
    data object LoginKey : AppKey
    data object RegisterKey : AppKey

    //rutas de los juegos
    data object GameListKey : AppKey
    data class GameDetailKey(val gameId: Int) : AppKey
    data class GameFormKey(val gameId: Int? = null) : AppKey

    //rutas desarrolladores
    data object DevelopersListKey : AppKey
    data class DeveloperDetailKey(val developerId : Int) : AppKey
    data class DeveloperFormKey(val developerId : Int? = null) : AppKey

    data object ProfileKey : AppKey
}