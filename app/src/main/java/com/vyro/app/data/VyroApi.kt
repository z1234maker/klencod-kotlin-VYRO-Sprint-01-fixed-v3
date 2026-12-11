package com.vyro.app.data

import com.google.gson.JsonParser
import com.vyro.app.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import java.io.IOException
import java.util.concurrent.TimeUnit

data class HealthResponse(val status: String, val service: String, val timestamp: String)
data class RegisterRequest(val email: String, val username: String, val password: String, val displayName: String)
data class LoginRequest(val email: String, val password: String)
data class AuthUser(val id: String, val email: String, val username: String)
data class AuthResponse(val user: AuthUser, val accessToken: String, val tokenType: String, val expiresIn: String)
data class ProfileDto(val displayName: String?, val bio: String?, val avatarUrl: String?, val isPrivate: Boolean?)
data class MeResponse(
    val id: String,
    val email: String,
    val username: String,
    val status: String,
    val createdAt: String,
    val profile: ProfileDto?
)

interface VyroService {
    @GET("health") suspend fun health(): HealthResponse
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): AuthResponse
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): AuthResponse
    @GET("users/me") suspend fun me(@Header("Authorization") bearer: String): MeResponse
}

object VyroApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val service: VyroService = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(VyroService::class.java)
}

/** Turns network / NestJS validation errors into a readable message. */
fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> {
        val raw = runCatching { response()?.errorBody()?.string() }.getOrNull()
        val message = raw?.let {
            runCatching { JsonParser.parseString(it).asJsonObject.get("message") }.getOrNull()
        }
        when {
            message == null || message.isJsonNull -> "Request failed (${code()})"
            message.isJsonArray -> message.asJsonArray.joinToString("\n") { it.asString }
            else -> message.asString
        }
    }
    is IOException -> "Cannot reach the server. Make sure the backend is running."
    else -> message ?: "Unknown error"
}
