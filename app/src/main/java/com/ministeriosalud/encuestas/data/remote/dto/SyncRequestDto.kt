package com.ministeriosalud.encuestas.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.ministeriosalud.encuestas.data.local.entity.HistorialEncuestaEntity

data class SyncRequestDto(
    @SerializedName("id_encuesta") val idEncuesta: String,
    @SerializedName("numero_documento") val numeroDocumento: String,
    @SerializedName("id_encuestador") val idEncuestador: Int,
    @SerializedName("dispositivo_id") val dispositivoId: String,

    val nombres: String?,
    val apellidos: String?,
    @SerializedName("fecha_nacimiento") val fechaNacimiento: Long?,
    val sexo: String?,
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
    @SerializedName("p10_embarazo_actual") val p10EmbarazoActual: Boolean?,

    @SerializedName("fecha_encuesta") val fechaEncuesta: Long,
    @SerializedName("es_actualizacion") val esActualizacion: Boolean,
    @SerializedName("version_anterior_id") val versionAnteriorId: String?
)

fun HistorialEncuestaEntity.toSyncRequest(): SyncRequestDto = SyncRequestDto(
    idEncuesta = idEncuesta,
    numeroDocumento = numeroDocumento,
    idEncuestador = idEncuestador,
    dispositivoId = dispositivoId,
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
    p01AfiliacionSalud = p01AfiliacionSalud,
    p02PersonasHogar = p02PersonasHogar,
    p03AccesoAgua = p03AccesoAgua,
    p04AccesoEnergia = p04AccesoEnergia,
    p05NivelEducativo = p05NivelEducativo,
    p06IngresoMensual = p06IngresoMensual,
    p07CondicionVivienda = p07CondicionVivienda,
    p08Enfermedades = p08Enfermedades,
    p09VacunacionAlDia = p09VacunacionAlDia,
    p10EmbarazoActual = p10EmbarazoActual,
    fechaEncuesta = fechaEncuesta,
    esActualizacion = esActualizacion,
    versionAnteriorId = versionAnteriorId
)
