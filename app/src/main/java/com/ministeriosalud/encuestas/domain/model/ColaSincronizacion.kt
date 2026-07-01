package com.ministeriosalud.encuestas.domain.model

import com.ministeriosalud.encuestas.data.local.entity.ColaSincronizacionEntity

data class ColaSincronizacion(
    val idCola: Long,
    val idEncuesta: String,
    val numeroDocumento: String,
    val accion: String,
    val fechaEncuesta: Long,
    val estado: String,
    val intentos: Int,
    val ultimoError: String?,
    val creadoEn: Long,
    val enviadoEn: Long?
)

fun ColaSincronizacionEntity.toDomain(): ColaSincronizacion = ColaSincronizacion(
    idCola = idCola,
    idEncuesta = idEncuesta,
    numeroDocumento = numeroDocumento,
    accion = accion,
    fechaEncuesta = fechaEncuesta,
    estado = estado,
    intentos = intentos,
    ultimoError = ultimoError,
    creadoEn = creadoEn,
    enviadoEn = enviadoEn
)
