package com.ministeriosalud.encuestas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ministeriosalud.encuestas.data.local.entity.ColaSincronizacionEntity

@Dao
interface ColaDao {

    @Insert
    suspend fun insert(cola: ColaSincronizacionEntity): Long

    @Query("SELECT * FROM cola_sincronizacion WHERE estado = 'pending' ORDER BY creado_en ASC")
    suspend fun getPendientes(): List<ColaSincronizacionEntity>

    @Query(
        "UPDATE cola_sincronizacion SET estado = 'sent', enviado_en = :enviadoEn WHERE id_cola = :idCola"
    )
    suspend fun marcarEnviado(idCola: Long, enviadoEn: Long = System.currentTimeMillis())

    @Query(
        "UPDATE cola_sincronizacion SET estado = 'error', intentos = intentos + 1, ultimo_error = :error WHERE id_cola = :idCola"
    )
    suspend fun marcarError(idCola: Long, error: String)

    @Query(
        "UPDATE cola_sincronizacion SET estado = 'conflict_resolved', enviado_en = :resueltoEn WHERE id_cola = :idCola"
    )
    suspend fun marcarConflictoResuelto(idCola: Long, resueltoEn: Long = System.currentTimeMillis())
}
