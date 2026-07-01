package com.ministeriosalud.encuestas.domain.model

import com.ministeriosalud.encuestas.data.local.entity.PersonaEntity

data class Persona(
    val numeroDocumento: String,
    val tipoDocumento: String,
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
    val createdAt: Long,
    val updatedAt: Long,
    val syncVersion: Int,
    val syncStatus: String
)

fun PersonaEntity.toDomain(): Persona = Persona(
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
    syncStatus = syncStatus
)
