package com.ministeriosalud.encuestas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "personas",
    foreignKeys = [
        ForeignKey(
            entity = MunicipioEntity::class,
            parentColumns = ["codigo"],
            childColumns = ["municipio_codigo"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["municipio_codigo"])]
)
data class PersonaEntity(
    @PrimaryKey
    @ColumnInfo(name = "numero_documento")
    val numeroDocumento: String,

    @ColumnInfo(name = "tipo_documento")
    val tipoDocumento: String = "CC",

    val nombres: String,
    val apellidos: String,

    @ColumnInfo(name = "fecha_nacimiento")
    val fechaNacimiento: Long?,

    val sexo: String?,
    val telefono: String?,
    val email: String?,
    val direccion: String?,
    val estrato: Int?,
    val eps: String?,
    val ocupacion: String?,

    @ColumnInfo(name = "municipio_codigo")
    val municipioCodigo: String?,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,

    @ColumnInfo(name = "sync_version")
    val syncVersion: Int = 0,

    @ColumnInfo(name = "sync_status")
    val syncStatus: String = "pending"
)
