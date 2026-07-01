package com.ministeriosalud.encuestas.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ministeriosalud.encuestas.data.local.dao.ColaDao
import com.ministeriosalud.encuestas.data.local.dao.ConflictoDao
import com.ministeriosalud.encuestas.data.local.dao.HistorialDao
import com.ministeriosalud.encuestas.data.local.dao.LogAccionAdminDao
import com.ministeriosalud.encuestas.data.local.dao.MunicipioDao
import com.ministeriosalud.encuestas.data.local.dao.PersonaDao
import com.ministeriosalud.encuestas.data.local.dao.ReporteDao
import com.ministeriosalud.encuestas.data.local.dao.UsuarioDao
import com.ministeriosalud.encuestas.data.local.entity.ColaSincronizacionEntity
import com.ministeriosalud.encuestas.data.local.entity.HistorialEncuestaEntity
import com.ministeriosalud.encuestas.data.local.entity.LogAccionAdminEntity
import com.ministeriosalud.encuestas.data.local.entity.LogConflictoEntity
import com.ministeriosalud.encuestas.data.local.entity.MunicipioEntity
import com.ministeriosalud.encuestas.data.local.entity.PersonaEntity
import com.ministeriosalud.encuestas.data.local.entity.ReportePlanoEntity
import com.ministeriosalud.encuestas.data.local.entity.UsuarioEntity

@Database(
    entities = [
        MunicipioEntity::class,
        UsuarioEntity::class,
        PersonaEntity::class,
        HistorialEncuestaEntity::class,
        ColaSincronizacionEntity::class,
        LogConflictoEntity::class,
        ReportePlanoEntity::class,
        LogAccionAdminEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun municipioDao(): MunicipioDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun personaDao(): PersonaDao
    abstract fun historialDao(): HistorialDao
    abstract fun colaDao(): ColaDao
    abstract fun conflictoDao(): ConflictoDao
    abstract fun reporteDao(): ReporteDao
    abstract fun logAccionAdminDao(): LogAccionAdminDao

    companion object {
        const val DATABASE_NAME = "encuestas.db"
    }
}
