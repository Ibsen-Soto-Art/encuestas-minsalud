package com.ministeriosalud.encuestas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ministeriosalud.encuestas.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    /** Devuelve el id_usuario generado — se usa para registrar la bitácora de alta. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(usuario: UsuarioEntity): Long

    @Query("SELECT * FROM usuarios WHERE id_usuario = :idUsuario")
    suspend fun getById(idUsuario: Int): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE numero_documento = :numeroDocumento")
    suspend fun getByDocumento(numeroDocumento: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE activo = 1")
    suspend fun getActivos(): List<UsuarioEntity>

    @Query("SELECT * FROM usuarios ORDER BY activo DESC, nombre_completo ASC")
    fun observarTodos(): Flow<List<UsuarioEntity>>

    // Regla #7: los usuarios no se borran, solo se desactivan (rompería FKs en historial).
    @Query("UPDATE usuarios SET activo = 0 WHERE id_usuario = :idUsuario")
    suspend fun desactivar(idUsuario: Int)

    @Query("UPDATE usuarios SET activo = 1 WHERE id_usuario = :idUsuario")
    suspend fun activar(idUsuario: Int)

    @Query("UPDATE usuarios SET pin_hash = :pinHash, pin_salt = :pinSalt WHERE id_usuario = :idUsuario")
    suspend fun actualizarPin(idUsuario: Int, pinHash: String, pinSalt: String)

    @Query(
        "UPDATE usuarios SET nombre_completo = :nombreCompleto, numero_documento = :numeroDocumento, rol = :rol " +
            "WHERE id_usuario = :idUsuario"
    )
    suspend fun actualizarDatos(idUsuario: Int, nombreCompleto: String, numeroDocumento: String, rol: String)

    // Permite al admin forzar que el encuestador configure un PIN nuevo la próxima vez.
    @Query("UPDATE usuarios SET pin_hash = NULL, pin_salt = NULL WHERE id_usuario = :idUsuario")
    suspend fun limpiarPin(idUsuario: Int)
}
