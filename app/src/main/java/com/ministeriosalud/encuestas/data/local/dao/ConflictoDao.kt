package com.ministeriosalud.encuestas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ministeriosalud.encuestas.data.local.entity.LogConflictoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConflictoDao {

    @Insert
    suspend fun insert(conflicto: LogConflictoEntity): Long

    @Query("SELECT * FROM log_conflictos ORDER BY resuelto_en DESC")
    fun observarTodos(): Flow<List<LogConflictoEntity>>

    @Query("SELECT * FROM log_conflictos WHERE numero_documento = :numeroDocumento ORDER BY resuelto_en DESC")
    suspend fun getByDocumento(numeroDocumento: String): List<LogConflictoEntity>
}
