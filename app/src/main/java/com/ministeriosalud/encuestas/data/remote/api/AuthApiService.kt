package com.ministeriosalud.encuestas.data.remote.api

import com.ministeriosalud.encuestas.data.remote.dto.LoginRequestDto
import com.ministeriosalud.encuestas.data.remote.dto.RefreshTokenRequestDto
import com.ministeriosalud.encuestas.data.remote.dto.TokenResponseDto
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * TODO: endpoints asumidos, pendientes de confirmar con el backend real
 * (ver TODO en AuthDto.kt y memoria "proyecto_decisiones_arquitectura").
 */
interface AuthApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<TokenResponseDto>

    /**
     * Bloqueante (no suspend): OkHttp invoca el Authenticator de forma síncrona
     * desde su propio hilo, fuera de cualquier contexto de corrutina.
     */
    @POST("api/auth/refresh")
    fun refrescarToken(@Body request: RefreshTokenRequestDto): Call<TokenResponseDto>
}
