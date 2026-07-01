package com.ministeriosalud.encuestas.domain.usecase

import com.ministeriosalud.encuestas.data.repository.PersonaRepository
import com.ministeriosalud.encuestas.domain.model.Persona
import javax.inject.Inject

/**
 * Reconoce a un ciudadano por su número de documento — caso de uso central
 * para que el encuestador sepa si ya existe y debe actualizar, o es nuevo.
 */
class BuscarPersonaUseCase @Inject constructor(
    private val personaRepository: PersonaRepository
) {
    suspend operator fun invoke(numeroDocumento: String): Persona? =
        personaRepository.buscarPorDocumento(numeroDocumento)
}
