package com.example.videojuegosapi.data.remote.dto

data class UserDto (
    val id: Int,
    val name: String,
    val email: String
)

data class AuthResponse(
    val user: UserDto? = null,
    val accessToken: String? =null,
    val token: String? = null,
    val tokenType: String? = null,
) {
    val resolvedToken: String
        get() = accessToken ?: token.orEmpty()
}

data class MessageResponse(
    val message: String? = null,
)

data class DeveloperDto(
    val id: Int,
    val nombre: String,
    val pais: String,
    val anioFundacion: Int,
    val activo: Boolean = true
)

data class GenreDto(
    val id: Int,
    val nombre: String,
    val descripcion: String? = null,
    val activo: Boolean = true
)

data class GameDto(
    val id: Int,
    val nombre: String,
    val descripcion: String? = null,
    val anioLanzamiento: Int,
    val precio: Double,
    val activo: Boolean = true,
    val desarrolladorId: Int,
    val generoId: Int,
    val desarrollador: DeveloperDto? = null,
    val genero: GenreDto? = null,
)