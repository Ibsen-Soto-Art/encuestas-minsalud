package com.ministeriosalud.encuestas.data.repository

import com.ministeriosalud.encuestas.data.local.dao.PersonaDao
import com.ministeriosalud.encuestas.domain.model.Persona
import com.ministeriosalud.encuestas.domain.model.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PersonaRepository @Inject constructor(
    private val personaDao: PersonaDao
) {
    suspend fun buscarPorDocumento(numeroDocumento: String): Persona? =
        personaDao.getByDocumento(numeroDocumento)?.toDomain()

    fun observarPorDocumento(numeroDocumento: String): Flow<Persona?> =
        personaDao.observarPorDocumento(numeroDocumento).map { it?.toDomain() }

    suspend fun buscarPorTexto(query: String): List<Persona> =
        personaDao.buscar(query).map { it.toDomain() }
}
