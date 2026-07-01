package com.ministeriosalud.encuestas.data.repository

import androidx.room.withTransaction
import com.ministeriosalud.encuestas.data.local.dao.CapturaConEncuestador
import com.ministeriosalud.encuestas.data.local.dao.ColaDao
import com.ministeriosalud.encuestas.data.local.dao.HistorialDao
import com.ministeriosalud.encuestas.data.local.dao.PersonaDao
import com.ministeriosalud.encuestas.data.local.database.AppDatabase
import com.ministeriosalud.encuestas.data.local.entity.ColaSincronizacionEntity
import com.ministeriosalud.encuestas.data.local.entity.HistorialEncuestaEntity
import com.ministeriosalud.encuestas.data.local.entity.PersonaEntity
import com.ministeriosalud.encuestas.domain.model.HistorialEncuesta
import com.ministeriosalud.encuestas.domain.model.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EncuestaRepository @Inject constructor(
    private val appDatabase: AppDatabase,
    private val personaDao: PersonaDao,
    private val historialDao: HistorialDao,
    private val colaDao: ColaDao
) {
    /**
     * Regla #3: persona + historial + cola se guardan en una sola transacción
     * atómica. Si cualquier paso falla, Room hace rollback completo.
     *
     * Nota: el `@Transaction` de Room solo intercepta métodos declarados
     * dentro de una interfaz @Dao; en una clase de Repository normal ese
     * annotation no tiene ningún efecto (Room no lo procesa ahí), así que la
     * atomicidad real se logra con `AppDatabase.withTransaction { }`
     * (extensión de androidx.room:room-ktx), que sí envuelve las tres
     * escrituras multi-DAO en una única transacción SQLite.
     */
    suspend fun guardarEncuestaCompleta(
        persona: PersonaEntity,
        historial: HistorialEncuestaEntity,
        cola: ColaSincronizacionEntity
    ) {
        appDatabase.withTransaction {
            personaDao.upsert(persona)
            historialDao.insert(historial)
            colaDao.insert(cola)
        }
    }

    fun observarHistorialPorDocumento(numeroDocumento: String): Flow<List<HistorialEncuesta>> =
        historialDao.observarPorDocumento(numeroDocumento).map { lista -> lista.map { it.toDomain() } }

    suspend fun getUltimaEncuesta(numeroDocumento: String): HistorialEncuesta? =
        historialDao.getUltimaPorDocumento(numeroDocumento)?.toDomain()

    fun observarCapturasConEncuestador(numeroDocumento: String): Flow<List<CapturaConEncuestador>> =
        historialDao.observarCapturasConEncuestador(numeroDocumento)
}
