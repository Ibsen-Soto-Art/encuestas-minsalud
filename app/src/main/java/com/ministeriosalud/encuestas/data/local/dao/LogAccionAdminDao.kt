package com.ministeriosalud.encuestas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ministeriosalud.encuestas.data.local.entity.LogAccionAdminEntity
import kotlinx.coroutines.flow.Flow

data class LogAccionAdminConNombres(
    val idLog: Long,
    val nombreAdmin: String,
    val nombreAfectado: String,
    val accion: String,
    val detalle: String?,
    val fecha: Long
)

@Dao
interface LogAccionAdminDao {

    @Insert
    suspend fun insert(log: LogAccionAdminEntity): Long

    @Query(
        """
        SELECT l.id_log AS idLog, a.nombre_completo AS nombreAdmin, u.nombre_completo AS nombreAfectado,
               l.accion AS accion, l.detalle AS detalle, l.fecha AS fecha
        FROM log_acciones_admin l
        INNER JOIN usuarios a ON a.id_usuario = l.id_admin
        INNER JOIN usuarios u ON u.id_usuario = l.id_usuario_afectado
        ORDER BY l.fecha DESC
        """
    )
    fun observarTodos(): Flow<List<LogAccionAdminConNombres>>
}
