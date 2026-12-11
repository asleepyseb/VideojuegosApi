package com.example.videojuegosapi.data.remote

import com.example.videojuegosapi.data.remote.dto.AuthResponse
import com.example.videojuegosapi.data.remote.dto.DeveloperDto
import com.example.videojuegosapi.data.remote.dto.DeveloperRequest
import com.example.videojuegosapi.data.remote.dto.GameDto
import com.example.videojuegosapi.data.remote.dto.GameRequest
import com.example.videojuegosapi.data.remote.dto.GenreDto
import com.example.videojuegosapi.data.remote.dto.LoginRequest
import com.example.videojuegosapi.data.remote.dto.MessageResponse
import com.example.videojuegosapi.data.remote.dto.RegisterRequest
import com.example.videojuegosapi.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

//para las peticiones (osea los endpoints)
interface ApiService {
    @POST("register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("logout")
    suspend fun logout(): MessageResponse

    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: Int): UserDto

    @GET("user")
    suspend fun getUser(): UserDto

    @GET("videojuegos")
    suspend fun getGames(): List<GameDto>

    @GET("videojuegos/{id}")
    suspend fun getGame(@Path("id") id: Int): GameDto

    @POST("videojuegos")
    suspend fun createGame(@Body request: GameRequest): GameDto

    @PUT("videojuegos/{id}")
    suspend fun updateGame(@Path("id") id:Int, @Body request: GameRequest): GameDto

    @DELETE("videojuegos/{id}")
    suspend fun deleteGame(@Path("id") id: Int): MessageResponse

    @GET("desarrolladores")
    suspend fun getDevelopers(): List<DeveloperDto>

    @GET("desarrolladores/{id}")
    suspend fun getDeveloper(@Path("id") id: Int): DeveloperDto

    @POST("desarrolladores")
    suspend fun createDeveloper(@Body request: DeveloperRequest): DeveloperDto

    @PUT("desarrolladores/{id}")
    suspend fun updateDeveloper(@Path("id") id: Int, @Body request: DeveloperRequest): DeveloperDto

    @DELETE("desarrolladores/{id}")
    suspend fun deleteDeveloper(@Path("id") id: Int): MessageResponse

    @GET("generos")
    suspend fun getGenres(): List<GenreDto>

    @GET("user")
    suspend fun getAuthenticatedUser(): UserDto

}