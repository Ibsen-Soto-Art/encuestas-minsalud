package com.ministeriosalud.encuestas.util

import javax.inject.Inject
import javax.inject.Singleton

private const val MAX_INTENTOS = 5
private const val BLOQUEO_MS = 30_000L

/**
 * Limita intentos fallidos de PIN por usuario, en memoria (se reinicia si
 * se cierra la app por completo). Es suficiente para la amenaza real de este
 * sistema: un compañero que agarra el celular ya abierto e intenta adivinar
 * — no es defensa contra un atacante que reinicia la app entre intentos,
 * pero eso excede lo que un PIN local de 4-6 dígitos puede/debe garantizar.
 */
@Singleton
class LimitadorIntentosPin @Inject constructor() {
    private data class Estado(val intentosFallidos: Int, val bloqueadoHasta: Long)

    private val estados = mutableMapOf<Int, Estado>()

    fun segundosDeBloqueoRestantes(idUsuario: Int): Long {
        val estado = estados[idUsuario] ?: return 0
        val restanteMs = estado.bloqueadoHasta - System.currentTimeMillis()
        return if (restanteMs <= 0) 0 else (restanteMs / 1000) + 1
    }

    fun registrarFallo(idUsuario: Int) {
        val actual = estados[idUsuario] ?: Estado(0, 0)
        val intentos = actual.intentosFallidos + 1
        val bloqueadoHasta = if (intentos >= MAX_INTENTOS) {
            System.currentTimeMillis() + BLOQUEO_MS
        } else {
            actual.bloqueadoHasta
        }
        estados[idUsuario] = Estado(intentos, bloqueadoHasta)
    }

    fun registrarExito(idUsuario: Int) {
        estados.remove(idUsuario)
    }
}
