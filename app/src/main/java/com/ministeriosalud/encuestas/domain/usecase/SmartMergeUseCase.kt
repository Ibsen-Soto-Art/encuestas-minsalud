package com.ministeriosalud.encuestas.domain.usecase

import javax.inject.Inject

/**
 * Resuelve conflictos campo por campo cuando dos encuestadores capturan datos
 * distintos de la misma persona estando ambos sin conexión.
 *
 *   REGLA 1: si uno tiene valor y el otro es null  → gana el que tiene valor
 *   REGLA 2: si los dos tienen el mismo valor      → se guarda ese valor (sin conflicto)
 *   REGLA 3: si los dos tienen valores diferentes  → gana el de fecha_encuesta más reciente
 *
 * El timestamp que decide es fecha_encuesta (cuándo ocurrió en campo) — NUNCA
 * updated_at ni fecha_sincronizacion, que son del sistema, no del evento real.
 *
 * El servidor es quien aplica esta lógica de forma autoritativa sobre la
 * tabla `personas`; el Worker la reutiliza para poder explicar (log_conflictos)
 * por qué cada campo quedó con el valor que quedó.
 */
class SmartMergeUseCase @Inject constructor() {
    operator fun <T> invoke(
        valorLocal: T?,
        fechaEncuestaLocal: Long,
        valorRemoto: T?,
        fechaEncuestaRemota: Long
    ): T? = when {
        valorLocal == null -> valorRemoto
        valorRemoto == null -> valorLocal
        valorLocal == valorRemoto -> valorLocal
        fechaEncuestaLocal >= fechaEncuestaRemota -> valorLocal
        else -> valorRemoto
    }
}
