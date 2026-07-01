package com.ministeriosalud.encuestas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ministeriosalud.encuestas.data.local.entity.MunicipioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MunicipioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(municipios: List<MunicipioEntity>)

    @Query("SELECT * FROM municipios ORDER BY nombre ASC")
    fun observarTodos(): Flow<List<MunicipioEntity>>

    @Query("SELECT * FROM municipios WHERE codigo = :codigo")
    suspend fun getByCodigo(codigo: String): MunicipioEntity?
}
