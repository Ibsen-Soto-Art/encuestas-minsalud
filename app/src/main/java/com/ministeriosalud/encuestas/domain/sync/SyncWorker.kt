package com.ministeriosalud.encuestas.domain.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ministeriosalud.encuestas.data.local.dao.ColaDao
import com.ministeriosalud.encuestas.data.local.dao.ConflictoDao
import com.ministeriosalud.encuestas.data.local.dao.HistorialDao
import com.ministeriosalud.encuestas.data.local.dao.PersonaDao
import com.ministeriosalud.encuestas.data.local.database.AppDatabase
import com.ministeriosalud.encuestas.data.local.entity.ColaSincronizacionEntity
import com.ministeriosalud.encuestas.data.local.entity.HistorialEncuestaEntity
import com.ministeriosalud.encuestas.data.local.entity.LogConflictoEntity
import com.ministeriosalud.encuestas.data.remote.api.EncuestaApiService
import com.ministeriosalud.encuestas.data.remote.dto.SyncResponseDto
import com.ministeriosalud.encuestas.data.remote.dto.toEntity
import com.ministeriosalud.encuestas.data.remote.dto.toSyncRequest
import com.ministeriosalud.encuestas.domain.usecase.SmartMergeUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Procesa la cola de sincronización (regla #4 y #9):
 *  - 200  → cola.estado = "sent"
 *  - 409  → resuelve el conflicto y aplica el dato oficial del servidor;
 *           NUNCA llama a marcarError (eso activaría reintento, y un 409
 *           ya está resuelto, no es un fallo transitorio).
 *  - otro → marcarError(); WorkManager reintenta solo, con backoff
 *           exponencial — no se implementan reintentos manuales aquí.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val appDatabase: AppDatabase,
    private val colaDao: ColaDao,
    private val historialDao: HistorialDao,
    private val personaDao: PersonaDao,
    private val conflictoDao: ConflictoDao,
    private val apiService: EncuestaApiService,
    private val smartMerge: SmartMergeUseCase
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val pendientes = colaDao.getPendientes()

        for (item in pendientes) {
            val historial = historialDao.getById(item.idEncuesta) ?: continue
            try {
                val respuesta = apiService.sincronizar(historial.toSyncRequest())
                when (respuesta.code()) {
                    200 -> colaDao.marcarEnviado(item.idCola)
                    409 -> resolverConflicto(item, historial, respuesta.body())
                    else -> colaDao.marcarError(item.idCola, "HTTP ${respuesta.code()}")
                }
            } catch (e: Exception) {
                colaDao.marcarError(item.idCola, e.message ?: "Error de red")
                // Sin red o falla de conexión: WorkManager reencola con backoff
                // exponencial (regla #9). No se hace nada más aquí.
            }
        }
        return Result.success()
    }

    private suspend fun resolverConflicto(
        cola: ColaSincronizacionEntity,
        historialLocal: HistorialEncuestaEntity,
        respuesta: SyncResponseDto?
    ) {
        val personaOficial = respuesta?.personaOficial ?: return
        val datosAnteriores = respuesta.datosAnteriores
        val idEncuestaPrevia = respuesta.idEncuestaPrevia ?: return
        val tsEncuestaPrevia = respuesta.tsEncuestaPrevia ?: return
        val tsEncuestaNueva = cola.fechaEncuesta

        val conflicto = LogConflictoEntity(
            numeroDocumento = cola.numeroDocumento,
            idEncuestaNueva = cola.idEncuesta,
            idEncuestaPrevia = idEncuestaPrevia,

            nombresAnterior = datosAnteriores?.nombres,
            nombresNuevo = historialLocal.nombres,
            apellidosAnterior = datosAnteriores?.apellidos,
            apellidosNuevo = historialLocal.apellidos,
            telefonoAnterior = datosAnteriores?.telefono,
            telefonoNuevo = historialLocal.telefono,
            emailAnterior = datosAnteriores?.email,
            emailNuevo = historialLocal.email,
            direccionAnterior = datosAnteriores?.direccion,
            direccionNuevo = historialLocal.direccion,
            estratoAnterior = datosAnteriores?.estrato,
            estratoNuevo = historialLocal.estrato,
            epsAnterior = datosAnteriores?.eps,
            epsNuevo = historialLocal.eps,
            ocupacionAnterior = datosAnteriores?.ocupacion,
            ocupacionNuevo = historialLocal.ocupacion,
            municipioAnterior = datosAnteriores?.municipioCodigo,
            municipioNuevo = historialLocal.municipioCodigo,

            p01Anterior = datosAnteriores?.p01AfiliacionSalud,
            p01Nuevo = historialLocal.p01AfiliacionSalud,
            p02Anterior = datosAnteriores?.p02PersonasHogar,
            p02Nuevo = historialLocal.p02PersonasHogar,
            p03Anterior = datosAnteriores?.p03AccesoAgua,
            p03Nuevo = historialLocal.p03AccesoAgua,
            p04Anterior = datosAnteriores?.p04AccesoEnergia,
            p04Nuevo = historialLocal.p04AccesoEnergia,
            p05Anterior = datosAnteriores?.p05NivelEducativo,
            p05Nuevo = historialLocal.p05NivelEducativo,
            p06Anterior = datosAnteriores?.p06IngresoMensual,
            p06Nuevo = historialLocal.p06IngresoMensual,
            p07Anterior = datosAnteriores?.p07CondicionVivienda,
            p07Nuevo = historialLocal.p07CondicionVivienda,
            p08Anterior = datosAnteriores?.p08Enfermedades,
            p08Nuevo = historialLocal.p08Enfermedades,
            p09Anterior = datosAnteriores?.p09VacunacionAlDia,
            p09Nuevo = historialLocal.p09VacunacionAlDia,
            p10Anterior = datosAnteriores?.p10EmbarazoActual,
            p10Nuevo = historialLocal.p10EmbarazoActual,

            telefonoResultado = smartMerge(historialLocal.telefono, tsEncuestaNueva, datosAnteriores?.telefono, tsEncuestaPrevia),
            direccionResultado = smartMerge(historialLocal.direccion, tsEncuestaNueva, datosAnteriores?.direccion, tsEncuestaPrevia),
            epsResultado = smartMerge(historialLocal.eps, tsEncuestaNueva, datosAnteriores?.eps, tsEncuestaPrevia),
            ocupacionResultado = smartMerge(historialLocal.ocupacion, tsEncuestaNueva, datosAnteriores?.ocupacion, tsEncuestaPrevia),
            estratoResultado = smartMerge(historialLocal.estrato, tsEncuestaNueva, datosAnteriores?.estrato, tsEncuestaPrevia),

            estrategia = "smart_merge_last_capture_wins",
            tsEncuestaNueva = tsEncuestaNueva,
            tsEncuestaPrevia = tsEncuestaPrevia,
            resueltoEn = System.currentTimeMillis(),
            resueltoPor = historialLocal.idEncuestador
        )

        // El servidor es la fuente de verdad para lo que se persiste en `personas`;
        // SmartMergeUseCase arriba solo documenta/audita por qué quedó así en el log.
        // Atómico (decisión confirmada): si la app muere a mitad de sincronización,
        // no puede quedar la persona actualizada sin su log de conflicto, ni la
        // cola marcada como resuelta sin que el merge se haya aplicado de verdad.
        appDatabase.withTransaction {
            personaDao.actualizarDesdeServidor(personaOficial.toEntity())
            conflictoDao.insert(conflicto)
            colaDao.marcarConflictoResuelto(cola.idCola)
        }
    }
}
