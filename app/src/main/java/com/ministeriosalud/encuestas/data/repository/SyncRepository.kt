package com.ministeriosalud.encuestas.data.repository

import com.ministeriosalud.encuestas.data.local.dao.ConflictoDao
import com.ministeriosalud.encuestas.data.local.entity.LogConflictoEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepository @Inject constructor(
    private val conflictoDao: ConflictoDao
) {
    fun observarConflictos(): Flow<List<LogConflictoEntity>> = conflictoDao.observarTodos()
}
