
package com.example.videojuegosapi.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UserDto(
    val id: Int,
    val name: String,
    val email: String
)

data class AuthResponse(
    val user: UserDto? = null,

    @SerializedName("access_token")
    val accessToken: String? = null,

    val token: String? = null,
    val tokenType: String? = null
) {
    val resolvedToken: String
        get() = accessToken ?: token.orEmpty()
}

data class MessageResponse(
    val message: String? = null
)

data class DeveloperDto(
    val id: Int,
    val nombre: String,
    val pais: String,

    @SerializedName("anio_fundacion")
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

    @SerializedName("anio_lanzamiento")
    val anioLanzamiento: Int,

    val precio: Double,
    val activo: Boolean = true,

    @SerializedName("desarrollador_id")
    val desarrolladorId: Int,

    @SerializedName("genero_id")
    val generoId: Int,

    val desarrollador: DeveloperDto? = null,
    val genero: GenreDto? = null
)
