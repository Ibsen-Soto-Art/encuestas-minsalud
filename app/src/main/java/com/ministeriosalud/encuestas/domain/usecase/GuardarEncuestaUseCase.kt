package com.ministeriosalud.encuestas.domain.usecase

import com.ministeriosalud.encuestas.data.local.dao.HistorialDao
import com.ministeriosalud.encuestas.data.local.dao.PersonaDao
import com.ministeriosalud.encuestas.data.local.entity.ColaSincronizacionEntity
import com.ministeriosalud.encuestas.data.local.entity.HistorialEncuestaEntity
import com.ministeriosalud.encuestas.data.local.entity.PersonaEntity
import com.ministeriosalud.encuestas.data.repository.EncuestaRepository
import javax.inject.Inject

/**
 * Datos capturados en campo por el encuestador para una persona. No incluye
 * campos calculados internamente (id_encuesta, es_actualizacion,
 * version_anterior_id, sync_status, timestamps de sistema).
 */
data class NuevaEncuestaInput(
    val numeroDocumento: String,
    val tipoDocumento: String = "CC",
    val idEncuestador: Int,
    val dispositivoId: String,
    val nombres: String,
    val apellidos: String,
    val fechaNacimiento: Long?,
    val sexo: String?,
    val telefono: String?,
    val email: String?,
    val direccion: String?,
    val estrato: Int?,
    val eps: String?,
    val ocupacion: String?,
    val municipioCodigo: String?,
    val p01AfiliacionSalud: Boolean?,
    val p02PersonasHogar: Int?,
    val p03AccesoAgua: Boolean?,
    val p04AccesoEnergia: Boolean?,
    val p05NivelEducativo: String?,
    val p06IngresoMensual: String?,
    val p07CondicionVivienda: String?,
    val p08Enfermedades: String?,
    val p09VacunacionAlDia: Boolean?,
    val p10EmbarazoActual: Boolean?,
    /** Momento real en que el encuestador vio a la persona en campo — regla #6. */
    val fechaEncuesta: Long
)

class GuardarEncuestaUseCase @Inject constructor(
    private val personaDao: PersonaDao,
    private val historialDao: HistorialDao,
    private val encuestaRepository: EncuestaRepository
) {
    suspend operator fun invoke(input: NuevaEncuestaInput) {
        val ahora = System.currentTimeMillis()
        val personaExistente = personaDao.getByDocumento(input.numeroDocumento)
        val ultimaEncuesta = historialDao.getUltimaPorDocumento(input.numeroDocumento)

        val persona = PersonaEntity(
            numeroDocumento = input.numeroDocumento,
            tipoDocumento = input.tipoDocumento,
            nombres = input.nombres,
            apellidos = input.apellidos,
            fechaNacimiento = input.fechaNacimiento,
            sexo = input.sexo,
            telefono = input.telefono,
            email = input.email,
            direccion = input.direccion,
            estrato = input.estrato,
            eps = input.eps,
            ocupacion = input.ocupacion,
            municipioCodigo = input.municipioCodigo,
            createdAt = personaExistente?.createdAt ?: ahora,
            updatedAt = ahora,
            // sync_version NO se incrementa localmente: el servidor es quien la
            // asigna (regla #8). El celular solo conserva la última que conoce.
            syncVersion = personaExistente?.syncVersion ?: 0,
            syncStatus = "pending"
        )

        val historial = HistorialEncuestaEntity(
            numeroDocumento = input.numeroDocumento,
            idEncuestador = input.idEncuestador,
            dispositivoId = input.dispositivoId,
            nombres = input.nombres,
            apellidos = input.apellidos,
            fechaNacimiento = input.fechaNacimiento,
            sexo = input.sexo,
            telefono = input.telefono,
            email = input.email,
            direccion = input.direccion,
            estrato = input.estrato,
            eps = input.eps,
            ocupacion = input.ocupacion,
            municipioCodigo = input.municipioCodigo,
            p01AfiliacionSalud = input.p01AfiliacionSalud,
            p02PersonasHogar = input.p02PersonasHogar,
            p03AccesoAgua = input.p03AccesoAgua,
            p04AccesoEnergia = input.p04AccesoEnergia,
            p05NivelEducativo = input.p05NivelEducativo,
            p06IngresoMensual = input.p06IngresoMensual,
            p07CondicionVivienda = input.p07CondicionVivienda,
            p08Enfermedades = input.p08Enfermedades,
            p09VacunacionAlDia = input.p09VacunacionAlDia,
            p10EmbarazoActual = input.p10EmbarazoActual,
            fechaEncuesta = input.fechaEncuesta,
            fechaSincronizacion = null,
            esActualizacion = ultimaEncuesta != null,
            versionAnteriorId = ultimaEncuesta?.idEncuesta,
            syncStatus = "pending",
            createdAt = ahora
        )

        val cola = ColaSincronizacionEntity(
            idEncuesta = historial.idEncuesta,
            numeroDocumento = input.numeroDocumento,
            accion = if (historial.esActualizacion) "UPDATE" else "INSERT",
            fechaEncuesta = input.fechaEncuesta,
            estado = "pending",
            intentos = 0,
            ultimoError = null,
            creadoEn = ahora,
            enviadoEn = null
        )

        encuestaRepository.guardarEncuestaCompleta(persona, historial, cola)
    }
}
