package com.ministeriosalud.encuestas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ministeriosalud.encuestas.data.local.entity.HistorialEncuestaEntity
import kotlinx.coroutines.flow.Flow

/** Proyección para mostrar quién capturó cada encuesta (historial_encuestas.id_encuestador). */
data class CapturaConEncuestador(
    val idEncuesta: String,
    val telefono: String?,
    val direccion: String?,
    val fechaEncuesta: Long,
    val nombreEncuestador: String
)

/**
 * Tabla inmutable: solo expone @Insert. No existen @Update ni @Delete (regla #1).
 */
@Dao
interface HistorialDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(historial: HistorialEncuestaEntity)

    @Query("SELECT * FROM historial_encuestas WHERE id_encuesta = :idEncuesta")
    suspend fun getById(idEncuesta: String): HistorialEncuestaEntity?

    @Query(
        "SELECT * FROM historial_encuestas WHERE numero_documento = :numeroDocumento " +
            "ORDER BY fecha_encuesta DESC"
    )
    fun observarPorDocumento(numeroDocumento: String): Flow<List<HistorialEncuestaEntity>>

    @Query(
        "SELECT * FROM historial_encuestas WHERE numero_documento = :numeroDocumento " +
            "ORDER BY fecha_encuesta DESC LIMIT 1"
    )
    suspend fun getUltimaPorDocumento(numeroDocumento: String): HistorialEncuestaEntity?

    @Query(
        """
        SELECT h.id_encuesta AS idEncuesta, h.telefono AS telefono, h.direccion AS direccion,
               h.fecha_encuesta AS fechaEncuesta, u.nombre_completo AS nombreEncuestador
        FROM historial_encuestas h
        INNER JOIN usuarios u ON u.id_usuario = h.id_encuestador
        WHERE h.numero_documento = :numeroDocumento
        ORDER BY h.fecha_encuesta DESC
        """
    )
    fun observarCapturasConEncuestador(numeroDocumento: String): Flow<List<CapturaConEncuestador>>
}
