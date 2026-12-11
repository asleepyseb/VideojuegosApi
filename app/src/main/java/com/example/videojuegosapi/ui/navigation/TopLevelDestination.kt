package com.example.videojuegosapi.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

//definicion de las pestañas en la barra
enum class TopLevelDestination(
    val key: AppKey,
    val label : String,
    val icon : ImageVector
) {
    GAMES(
        key= AppKey.GameListKey,
        label = "Juegos",
        icon = Icons.Default.ShoppingCart
    ),
    DEVELOPERS(
        key= AppKey.DevelopersListKey,
        label = "Desarrolladoras",
        icon = Icons.Default.Build
    ),
    PROFILE(
        key = AppKey.ProfileKey,
        label = "Perfil",
        icon = Icons.Default.Person
    )

}