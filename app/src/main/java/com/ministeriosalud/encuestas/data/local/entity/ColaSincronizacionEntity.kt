package com.ministeriosalud.encuestas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cola_sincronizacion",
    foreignKeys = [
        ForeignKey(
            entity = HistorialEncuestaEntity::class,
            parentColumns = ["id_encuesta"],
            childColumns = ["id_encuesta"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PersonaEntity::class,
            parentColumns = ["numero_documento"],
            childColumns = ["numero_documento"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["id_encuesta"]),
        Index(value = ["numero_documento"]),
        Index(value = ["estado"])
    ]
)
data class ColaSincronizacionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_cola")
    val idCola: Long = 0,

    @ColumnInfo(name = "id_encuesta")
    val idEncuesta: String,

    @ColumnInfo(name = "numero_documento")
    val numeroDocumento: String,

    val accion: String, // "INSERT" o "UPDATE"

    @ColumnInfo(name = "fecha_encuesta")
    val fechaEncuesta: Long,

    val estado: String = "pending", // pending | sent | conflict_resolved | error

    val intentos: Int = 0,

    @ColumnInfo(name = "ultimo_error")
    val ultimoError: String?,

    @ColumnInfo(name = "creado_en")
    val creadoEn: Long,

    @ColumnInfo(name = "enviado_en")
    val enviadoEn: Long?
)
