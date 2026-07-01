package com.ministeriosalud.encuestas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "log_conflictos",
    foreignKeys = [
        ForeignKey(
            entity = PersonaEntity::class,
            parentColumns = ["numero_documento"],
            childColumns = ["numero_documento"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = HistorialEncuestaEntity::class,
            parentColumns = ["id_encuesta"],
            childColumns = ["id_encuesta_nueva"],
            onDelete = ForeignKey.NO_ACTION
        ),
        ForeignKey(
            entity = HistorialEncuestaEntity::class,
            parentColumns = ["id_encuesta"],
            childColumns = ["id_encuesta_previa"],
            onDelete = ForeignKey.NO_ACTION
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id_usuario"],
            childColumns = ["resuelto_por"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["numero_documento"]),
        Index(value = ["id_encuesta_nueva"]),
        Index(value = ["id_encuesta_previa"]),
        Index(value = ["resuelto_por"])
    ]
)
data class LogConflictoEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_conflicto")
    val idConflicto: Long = 0,

    @ColumnInfo(name = "numero_documento")
    val numeroDocumento: String,

    @ColumnInfo(name = "id_encuesta_nueva")
    val idEncuestaNueva: String,

    @ColumnInfo(name = "id_encuesta_previa")
    val idEncuestaPrevia: String,

    // Pares anterior/nuevo por campo
    @ColumnInfo(name = "nombres_anterior") val nombresAnterior: String?,
    @ColumnInfo(name = "nombres_nuevo") val nombresNuevo: String?,

    @ColumnInfo(name = "apellidos_anterior") val apellidosAnterior: String?,
    @ColumnInfo(name = "apellidos_nuevo") val apellidosNuevo: String?,

    @ColumnInfo(name = "telefono_anterior") val telefonoAnterior: String?,
    @ColumnInfo(name = "telefono_nuevo") val telefonoNuevo: String?,

    @ColumnInfo(name = "email_anterior") val emailAnterior: String?,
    @ColumnInfo(name = "email_nuevo") val emailNuevo: String?,

    @ColumnInfo(name = "direccion_anterior") val direccionAnterior: String?,
    @ColumnInfo(name = "direccion_nuevo") val direccionNuevo: String?,

    @ColumnInfo(name = "estrato_anterior") val estratoAnterior: Int?,
    @ColumnInfo(name = "estrato_nuevo") val estratoNuevo: Int?,

    @ColumnInfo(name = "eps_anterior") val epsAnterior: String?,
    @ColumnInfo(name = "eps_nuevo") val epsNuevo: String?,

    @ColumnInfo(name = "ocupacion_anterior") val ocupacionAnterior: String?,
    @ColumnInfo(name = "ocupacion_nuevo") val ocupacionNuevo: String?,

    @ColumnInfo(name = "municipio_anterior") val municipioAnterior: String?,
    @ColumnInfo(name = "municipio_nuevo") val municipioNuevo: String?,

    @ColumnInfo(name = "p01_anterior") val p01Anterior: Boolean?,
    @ColumnInfo(name = "p01_nuevo") val p01Nuevo: Boolean?,

    @ColumnInfo(name = "p02_anterior") val p02Anterior: Int?,
    @ColumnInfo(name = "p02_nuevo") val p02Nuevo: Int?,

    @ColumnInfo(name = "p03_anterior") val p03Anterior: Boolean?,
    @ColumnInfo(name = "p03_nuevo") val p03Nuevo: Boolean?,

    @ColumnInfo(name = "p04_anterior") val p04Anterior: Boolean?,
    @ColumnInfo(name = "p04_nuevo") val p04Nuevo: Boolean?,

    @ColumnInfo(name = "p05_anterior") val p05Anterior: String?,
    @ColumnInfo(name = "p05_nuevo") val p05Nuevo: String?,

    @ColumnInfo(name = "p06_anterior") val p06Anterior: String?,
    @ColumnInfo(name = "p06_nuevo") val p06Nuevo: String?,

    @ColumnInfo(name = "p07_anterior") val p07Anterior: String?,
    @ColumnInfo(name = "p07_nuevo") val p07Nuevo: String?,

    @ColumnInfo(name = "p08_anterior") val p08Anterior: String?,
    @ColumnInfo(name = "p08_nuevo") val p08Nuevo: String?,

    @ColumnInfo(name = "p09_anterior") val p09Anterior: Boolean?,
    @ColumnInfo(name = "p09_nuevo") val p09Nuevo: Boolean?,

    @ColumnInfo(name = "p10_anterior") val p10Anterior: Boolean?,
    @ColumnInfo(name = "p10_nuevo") val p10Nuevo: Boolean?,

    // Resultado del smartMerge() — NULL si no hubo conflicto en ese campo
    @ColumnInfo(name = "telefono_resultado") val telefonoResultado: String?,
    @ColumnInfo(name = "direccion_resultado") val direccionResultado: String?,
    @ColumnInfo(name = "eps_resultado") val epsResultado: String?,
    @ColumnInfo(name = "ocupacion_resultado") val ocupacionResultado: String?,
    @ColumnInfo(name = "estrato_resultado") val estratoResultado: Int?,

    // Metadatos
    val estrategia: String = "smart_merge_last_capture_wins",

    @ColumnInfo(name = "ts_encuesta_nueva")
    val tsEncuestaNueva: Long,

    @ColumnInfo(name = "ts_encuesta_previa")
    val tsEncuestaPrevia: Long,

    @ColumnInfo(name = "resuelto_en")
    val resueltoEn: Long,

    @ColumnInfo(name = "resuelto_por")
    val resueltoPor: Int?
)
