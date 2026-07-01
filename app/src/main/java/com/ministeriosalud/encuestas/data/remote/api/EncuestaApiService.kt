package com.ministeriosalud.encuestas.data.remote.api

import com.ministeriosalud.encuestas.data.remote.dto.SyncRequestDto
import com.ministeriosalud.encuestas.data.remote.dto.SyncResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface EncuestaApiService {

    @POST("api/sync")
    suspend fun sincronizar(@Body request: SyncRequestDto): Response<SyncResponseDto>
}
