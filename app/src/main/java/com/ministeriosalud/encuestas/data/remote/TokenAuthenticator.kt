package com.ministeriosalud.encuestas.data.remote

import com.ministeriosalud.encuestas.data.remote.api.AuthApiService
import com.ministeriosalud.encuestas.data.remote.dto.RefreshTokenRequestDto
import com.ministeriosalud.encuestas.util.TokenProvider
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

private const val MAX_REINTENTOS = 1

/**
 * Refresca el JWT automáticamente ante un 401 (decisión de diseño confirmada,
 * ver memoria "proyecto_decisiones_arquitectura"): evita que la cola de
 * SyncWorker quede atascada en reintentos infinitos por un token vencido
 * mientras el encuestador está en campo sin señal.
 *
 * Si el refresh token también expiró, se limpian las credenciales y se deja
 * que el 401 se propague — forzar relogin manual es responsabilidad de la
 * capa de UI (Fase 5), fuera del alcance de esta capa de red.
 */
class TokenAuthenticator @Inject constructor(
    private val tokenProvider: TokenProvider,
    private val authApiService: AuthApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (contarRespuestasPrevias(response) > MAX_REINTENTOS) return null

        val tokenDelIntentoFallido = response.request.header("Authorization")?.removePrefix("Bearer ")

        synchronized(this) {
            val tokenActual = tokenProvider.getAccessToken()

            // Otro hilo ya refrescó mientras esta request esperaba: reintenta con el token nuevo.
            if (tokenActual != null && tokenActual != tokenDelIntentoFallido) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $tokenActual")
                    .build()
            }

            val refreshToken = tokenProvider.getRefreshToken() ?: return null

            val refreshResponse = runCatching { authApiService.refrescarToken(RefreshTokenRequestDto(refreshToken)).execute() }
                .getOrNull()

            val nuevosTokens = refreshResponse?.takeIf { it.isSuccessful }?.body()
            if (nuevosTokens == null) {
                tokenProvider.clearTokens()
                return null
            }

            tokenProvider.saveTokens(nuevosTokens.accessToken, nuevosTokens.refreshToken)

            return response.request.newBuilder()
                .header("Authorization", "Bearer ${nuevosTokens.accessToken}")
                .build()
        }
    }

    private fun contarRespuestasPrevias(response: Response): Int {
        var contador = 1
        var anterior = response.priorResponse
        while (anterior != null) {
            contador++
            anterior = anterior.priorResponse
        }
        return contador
    }
}
