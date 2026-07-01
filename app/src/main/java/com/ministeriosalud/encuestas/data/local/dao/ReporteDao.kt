package com.ministeriosalud.encuestas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ministeriosalud.encuestas.data.local.entity.ReportePlanoEntity

@Dao
interface ReporteDao {

    @Insert
    suspend fun insert(reporte: ReportePlanoEntity): Long

    @Query("SELECT * FROM reporte_plano ORDER BY fecha_generacion DESC")
    suspend fun getTodos(): List<ReportePlanoEntity>
}
