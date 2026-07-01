package com.ministeriosalud.encuestas.di

import com.ministeriosalud.encuestas.data.remote.AuthInterceptor
import com.ministeriosalud.encuestas.data.remote.RetrofitClient
import com.ministeriosalud.encuestas.data.remote.TokenAuthenticator
import com.ministeriosalud.encuestas.data.remote.api.AuthApiService
import com.ministeriosalud.encuestas.data.remote.api.EncuestaApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** Cliente sin autenticación: solo lo usa AuthApiService (login/refresh). */
    @Provides
    @Singleton
    fun provideAuthOkHttpClient(): OkHttpClient = RetrofitClient.authOkHttpClient()

    @Provides
    @Singleton
    fun provideAuthApiService(authOkHttpClient: OkHttpClient): AuthApiService =
        RetrofitClient.authApiService(authOkHttpClient)

    @Provides
    @Singleton
    fun provideEncuestaApiService(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): EncuestaApiService {
        val client = RetrofitClient.authenticatedOkHttpClient(authInterceptor, tokenAuthenticator)
        return RetrofitClient.encuestaApiService(client)
    }
}
