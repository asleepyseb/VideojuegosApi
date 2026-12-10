package com.example.videojuegosapi.data

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

//atrapa fallos de coonexionny deserializa los codigos de error
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(
        val message: String,
        val code: Int? = null,
        val fieldErrors: Map<String, List<String>> = emptyMap(),
    ) : ApiResult<Nothing>
}

private data class ErrorBody(
    val message: String? = null,
    val errors: Map<String, List<String>>? = null,
)

suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (e: HttpException) {
        val rawBody = e.response()?.errorBody()?.string()
        val parsed = runCatching {
            Gson().fromJson(rawBody, ErrorBody::class.java)
        }.getOrNull()

        ApiResult.Error(
            message = parsed?.message ?: "Error del servidor (${e.code()})",
            code = e.code(),
            fieldErrors = parsed?.errors ?: emptyMap(),
        )
    } catch (_: IOException) {
        ApiResult.Error(message = "Sin conexión a internet")
    } catch (e: Exception) {
        ApiResult.Error(message = e.localizedMessage ?: "Error inesperado")
    }
}