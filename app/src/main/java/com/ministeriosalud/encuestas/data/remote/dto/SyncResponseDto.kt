package com.ministeriosalud.encuestas.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.ministeriosalud.encuestas.data.local.entity.PersonaEntity

data class PersonaDto(
    @SerializedName("numero_documento") val numeroDocumento: String,
    @SerializedName("tipo_documento") val tipoDocumento: String,
    val nombres: String,
    val apellidos: String,
    @SerializedName("fecha_nacimiento") val fechaNacimiento: Long?,
    val sexo: String?,
    val telefono: String?,
    val email: String?,
    val direccion: String?,
    val estrato: Int?,
    val eps: String?,
    val ocupacion: String?,
    @SerializedName("municipio_codigo") val municipioCodigo: String?,
    @SerializedName("created_at") val createdAt: Long,
    @SerializedName("updated_at") val updatedAt: Long,
    @SerializedName("sync_version") val syncVersion: Int
)

fun PersonaDto.toEntity(): PersonaEntity = PersonaEntity(
    numeroDocumento = numeroDocumento,
    tipoDocumento = tipoDocumento,
    nombres = nombres,
    apellidos = apellidos,
    fechaNacimiento = fechaNacimiento,
    sexo = sexo,
    telefono = telefono,
    email = email,
    direccion = direccion,
    estrato = estrato,
    eps = eps,
    ocupacion = ocupacion,
    municipioCodigo = municipioCodigo,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncVersion = syncVersion,
    syncStatus = "synced"
)

/**
 * Subconjunto de historial_encuestas de la encuesta previa en conflicto.
 *
 * Necesario porque [idEncuestaPrevia] puede referenciar una fila de
 * historial_encuestas que NUNCA existió en el Room local de este
 * dispositivo (la capturó otro encuestador, en otro celular) — por eso el
 * servidor debe mandar los valores anteriores explícitamente, incluyendo
 * las respuestas p01-p10, en vez de asumir que el celular puede buscarlos
 * localmente por id_encuesta.
 */
data class EncuestaAnteriorDto(
    val nombres: String?,
    val apellidos: String?,
    val telefono: String?,
    val email: String?,
    val direccion: String?,
    val estrato: Int?,
    val eps: String?,
    val ocupacion: String?,
    @SerializedName("municipio_codigo") val municipioCodigo: String?,
    @SerializedName("p01_afiliacion_salud") val p01AfiliacionSalud: Boolean?,
    @SerializedName("p02_personas_hogar") val p02PersonasHogar: Int?,
    @SerializedName("p03_acceso_agua") val p03AccesoAgua: Boolean?,
    @SerializedName("p04_acceso_energia") val p04AccesoEnergia: Boolean?,
    @SerializedName("p05_nivel_educativo") val p05NivelEducativo: String?,
    @SerializedName("p06_ingreso_mensual") val p06IngresoMensual: String?,
    @SerializedName("p07_condicion_vivienda") val p07CondicionVivienda: String?,
    @SerializedName("p08_enfermedades") val p08Enfermedades: String?,
    @SerializedName("p09_vacunacion_al_dia") val p09VacunacionAlDia: Boolean?,
    @SerializedName("p10_embarazo_actual") val p10EmbarazoActual: Boolean?
)

/**
 * Respuesta del servidor a POST /api/sync.
 *
 * - HTTP 200: solo se usa [personaOficial] (sync_version actualizada).
 * - HTTP 409 (conflicto): vienen todos los campos para reconstruir el log_conflictos
 *   localmente y aplicar el dato oficial — ver SmartMergeUseCase / SyncWorker (Fase 4).
 */
data class SyncResponseDto(
    @SerializedName("persona_oficial") val personaOficial: PersonaDto?,
    @SerializedName("id_encuesta_previa") val idEncuestaPrevia: String?,
    @SerializedName("datos_anteriores") val datosAnteriores: EncuestaAnteriorDto?,
    @SerializedName("ts_encuesta_previa") val tsEncuestaPrevia: Long?
)
