package com.ministeriosalud.encuestas.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * TODO: contrato asumido, pendiente de confirmar con el backend real.
 * El prompt maestro solo documenta POST /api/sync; el refresh de JWT
 * (decisión de diseño: ver memoria "proyecto_decisiones_arquitectura")
 * requiere que el servidor exponga un endpoint equivalente a este.
 */
data class RefreshTokenRequestDto(
    @SerializedName("refresh_token") val refreshToken: String
)

data class TokenResponseDto(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("expires_in") val expiresIn: Long
)

data class LoginRequestDto(
    @SerializedName("numero_documento") val numeroDocumento: String,
    val password: String,
    @SerializedName("dispositivo_id") val dispositivoId: String
)
