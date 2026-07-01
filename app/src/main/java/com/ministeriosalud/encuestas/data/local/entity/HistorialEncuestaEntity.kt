package com.ministeriosalud.encuestas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Tabla inmutable: solo INSERT. Nunca UPDATE ni DELETE (regla de negocio #1).
 */
@Entity(
    tableName = "historial_encuestas",
    foreignKeys = [
        ForeignKey(
            entity = PersonaEntity::class,
            parentColumns = ["numero_documento"],
            childColumns = ["numero_documento"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id_usuario"],
            childColumns = ["id_encuestador"],
            onDelete = ForeignKey.NO_ACTION
        ),
        ForeignKey(
            entity = MunicipioEntity::class,
            parentColumns = ["codigo"],
            childColumns = ["municipio_codigo"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = HistorialEncuestaEntity::class,
            parentColumns = ["id_encuesta"],
            childColumns = ["version_anterior_id"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index(value = ["numero_documento"]),
        Index(value = ["id_encuestador"]),
        Index(value = ["municipio_codigo"]),
        Index(value = ["version_anterior_id"])
    ]
)
data class HistorialEncuestaEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_encuesta")
    val idEncuesta: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "numero_documento")
    val numeroDocumento: String,

    @ColumnInfo(name = "id_encuestador")
    val idEncuestador: Int,

    @ColumnInfo(name = "dispositivo_id")
    val dispositivoId: String,

    // Datos básicos capturados en campo
    val nombres: String?,
    val apellidos: String?,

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

    // Preguntas del formulario
    @ColumnInfo(name = "p01_afiliacion_salud")
    val p01AfiliacionSalud: Boolean?,

    @ColumnInfo(name = "p02_personas_hogar")
    val p02PersonasHogar: Int?,

    @ColumnInfo(name = "p03_acceso_agua")
    val p03AccesoAgua: Boolean?,

    @ColumnInfo(name = "p04_acceso_energia")
    val p04AccesoEnergia: Boolean?,

    @ColumnInfo(name = "p05_nivel_educativo")
    val p05NivelEducativo: String?,

    @ColumnInfo(name = "p06_ingreso_mensual")
    val p06IngresoMensual: String?,

    @ColumnInfo(name = "p07_condicion_vivienda")
    val p07CondicionVivienda: String?,

    @ColumnInfo(name = "p08_enfermedades")
    val p08Enfermedades: String?,

    @ColumnInfo(name = "p09_vacunacion_al_dia")
    val p09VacunacionAlDia: Boolean?,

    @ColumnInfo(name = "p10_embarazo_actual")
    val p10EmbarazoActual: Boolean?,

    // Control
    @ColumnInfo(name = "fecha_encuesta")
    val fechaEncuesta: Long,

    @ColumnInfo(name = "fecha_sincronizacion")
    val fechaSincronizacion: Long?,

    @ColumnInfo(name = "es_actualizacion")
    val esActualizacion: Boolean = false,

    @ColumnInfo(name = "version_anterior_id")
    val versionAnteriorId: String?,

    @ColumnInfo(name = "sync_status")
    val syncStatus: String = "pending",

    @ColumnInfo(name = "created_at")
    val createdAt: Long
)
