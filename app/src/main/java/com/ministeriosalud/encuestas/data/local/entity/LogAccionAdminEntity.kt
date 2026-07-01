package com.ministeriosalud.encuestas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Bitácora de acciones administrativas sobre encuestadores (regla de
 * auditoría, análoga a por qué sabemos quién hizo cada encuesta): quién creó,
 * editó, activó, desactivó o reseteó el PIN de quién, y cuándo.
 */
@Entity(
    tableName = "log_acciones_admin",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id_usuario"],
            childColumns = ["id_admin"],
            onDelete = ForeignKey.NO_ACTION
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id_usuario"],
            childColumns = ["id_usuario_afectado"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index("id_admin"), Index("id_usuario_afectado")]
)
data class LogAccionAdminEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_log")
    val idLog: Long = 0,

    @ColumnInfo(name = "id_admin")
    val idAdmin: Int,

    @ColumnInfo(name = "id_usuario_afectado")
    val idUsuarioAfectado: Int,

    /** "crear" | "editar" | "activar" | "desactivar" | "resetear_pin" */
    val accion: String,

    val detalle: String?,

    val fecha: Long
)
