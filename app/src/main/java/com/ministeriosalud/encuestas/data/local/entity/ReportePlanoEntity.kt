package com.ministeriosalud.encuestas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reporte_plano",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id_usuario"],
            childColumns = ["generado_por"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["generado_por"])]
)
data class ReportePlanoEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_reporte")
    val idReporte: Long = 0,

    @ColumnInfo(name = "tipo_reporte")
    val tipoReporte: String,

    @ColumnInfo(name = "fecha_generacion")
    val fechaGeneracion: Long,

    @ColumnInfo(name = "fecha_desde")
    val fechaDesde: Long?,

    @ColumnInfo(name = "fecha_hasta")
    val fechaHasta: Long?,

    @ColumnInfo(name = "ruta_archivo")
    val rutaArchivo: String,

    @ColumnInfo(name = "registros_incluidos")
    val registrosIncluidos: Int = 0,

    @ColumnInfo(name = "generado_por")
    val generadoPor: Int?
)
