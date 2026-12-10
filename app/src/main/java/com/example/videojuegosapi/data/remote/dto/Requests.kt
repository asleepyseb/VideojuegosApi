
package com.example.videojuegosapi.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class GameRequest(
    val nombre: String,
    val descripcion: String,

    @SerializedName("anio_lanzamiento")
    val anioLanzamiento: Int,

    val precio: Double,
    val activo: Boolean = true,

    @SerializedName("desarrollador_id")
    val desarrolladorId: Int,

    @SerializedName("genero_id")
    val generoId: Int
)

data class DeveloperRequest(
    val nombre: String,
    val pais: String,

    @SerializedName("anio_fundacion")
    val anioFundacion: Int,

    val activo: Boolean = true
)
