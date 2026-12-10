package com.example.videojuegosapi.data.remote.dto

data class LoginRequest (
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
    val anioLanzamiento: Int,
    val precio: Int,
    val activo: Boolean = true,
    val desarrolladorId: Int,
    val generoId: Int
)

data class DeveloperRequest (
    val nombre: String,
    val pais: String,
    val anioFundacion: Int,
    val activo: Boolean = true
)