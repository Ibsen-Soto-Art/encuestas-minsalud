package com.ministeriosalud.encuestas.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.ministeriosalud.encuestas.data.local.entity.PersonaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonaDao {

    @Upsert
    suspend fun upsert(persona: PersonaEntity)

    @Query("SELECT * FROM personas WHERE numero_documento = :numeroDocumento")
    suspend fun getByDocumento(numeroDocumento: String): PersonaEntity?

    @Query("SELECT * FROM personas WHERE numero_documento = :numeroDocumento")
    fun observarPorDocumento(numeroDocumento: String): Flow<PersonaEntity?>

    @Query(
        """
        SELECT * FROM personas
        WHERE numero_documento LIKE '%' || :query || '%'
           OR nombres LIKE '%' || :query || '%'
           OR apellidos LIKE '%' || :query || '%'
        ORDER BY apellidos, nombres
        LIMIT 50
        """
    )
    suspend fun buscar(query: String): List<PersonaEntity>

    /**
     * Aplica el dato oficial del servidor tras resolver un conflicto 409.
     * Persiste también sync_version: decisión de diseño confirmada — la regla #8
     * exige que el celular pueda comparar sync_version local vs servidor más adelante.
     */
    @Upsert
    suspend fun actualizarDesdeServidor(personaOficial: PersonaEntity)
}
