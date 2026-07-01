package com.ministeriosalud.encuestas.data.remote

import com.ministeriosalud.encuestas.BuildConfig
import com.ministeriosalud.encuestas.data.remote.api.AuthApiService
import com.ministeriosalud.encuestas.data.remote.api.EncuestaApiService
import okhttp3.Authenticator
import okhttp3.CertificatePinner
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Construcción pura de OkHttpClient/Retrofit. Las instancias inyectables
 * (singletons de Hilt) se exponen desde di/NetworkModule.kt.
 *
 * TODO: BuildConfig.API_BASE_URL es un placeholder — reemplazar por la URL
 * real del servidor REST del Ministerio de Salud antes de distribuir el APK.
 */
object RetrofitClient {

    fun loggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

    /** Cliente sin autenticación, usado solo para login/refresh de token. */
    fun authOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

    /** Cliente para el resto de la API: agrega el JWT y refresca ante un 401. */
    fun authenticatedOkHttpClient(
        authInterceptor: Interceptor,
        tokenAuthenticator: Authenticator
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(loggingInterceptor())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .apply { certificatePinnerOrNull()?.let { certificatePinner(it) } }
            .build()

    /**
     * Certificate pinning (regla de seguridad de red). Vacío por defecto
     * y por diseño: un pin equivocado es peor que no tener pinning — deja
     * la app sin poder conectarse a NADA, con un SSLPeerUnverifiedException
     * críptico para quien lo depure. Como BuildConfig.API_BASE_URL todavía
     * es un placeholder (no existe el servidor real todavía), no hay ningún
     * certificado real que fijar.
     *
     * Antes de distribuir el APK a producción:
     *   1. Obtener el pin SHA-256 del certificado real:
     *        openssl s_client -connect <host>:443 -servername <host> </dev/null 2>/dev/null \
     *          | openssl x509 -pubkey -noout \
     *          | openssl pkey -pubin -outform der \
     *          | openssl dgst -sha256 -binary | openssl enc -base64
     *   2. Agregar ese pin y al menos un pin de respaldo (para poder rotar
     *      el certificado sin dejar la app sin poder sincronizar) a
     *      [PINES_CERTIFICADO].
     */
    private val PINES_CERTIFICADO: List<String> = emptyList()

    private fun certificatePinnerOrNull(): CertificatePinner? {
        if (PINES_CERTIFICADO.isEmpty()) return null
        val host = BuildConfig.API_BASE_URL.toHttpUrl().host
        val builder = CertificatePinner.Builder()
        PINES_CERTIFICADO.forEach { pin -> builder.add(host, pin) }
        return builder.build()
    }

    private fun retrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    fun authApiService(client: OkHttpClient): AuthApiService =
        retrofit(client).create(AuthApiService::class.java)

    fun encuestaApiService(client: OkHttpClient): EncuestaApiService =
        retrofit(client).create(EncuestaApiService::class.java)
}
