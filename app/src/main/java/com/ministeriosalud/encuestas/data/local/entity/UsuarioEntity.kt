package com.ministeriosalud.encuestas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["numero_documento"], unique = true)]
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_usuario")
    val idUsuario: Int = 0,

    @ColumnInfo(name = "nombre_completo")
    val nombreCompleto: String,

    @ColumnInfo(name = "numero_documento")
    val numeroDocumento: String,

    val email: String?,

    val rol: String = "encuestador",

    @ColumnInfo(name = "dispositivo_id")
    val dispositivoId: String?,

    val activo: Boolean = true,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    /**
     * Candado local (no es autenticación de servidor) para elegir "quién soy"
     * en Gestor de encuestadores. Nunca se guarda el PIN en texto plano, solo
     * su hash PBKDF2 + sal — ver util/PinUtils.kt. Nullable: los usuarios
     * creados antes de esta migración no tienen PIN todavía y se les pide
     * configurarlo la primera vez que alguien intenta seleccionarlos.
     */
    @ColumnInfo(name = "pin_hash")
    val pinHash: String? = null,

    @ColumnInfo(name = "pin_salt")
    val pinSalt: String? = null
) {
    companion object {
        const val ROL_ADMIN = "admin"
        const val ROL_ENCUESTADOR = "encuestador"
    }
}
