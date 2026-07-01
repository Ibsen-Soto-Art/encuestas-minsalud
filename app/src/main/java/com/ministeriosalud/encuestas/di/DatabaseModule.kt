package com.ministeriosalud.encuestas.di

import android.content.Context
import androidx.room.Room
import com.ministeriosalud.encuestas.data.local.dao.ColaDao
import com.ministeriosalud.encuestas.data.local.dao.ConflictoDao
import com.ministeriosalud.encuestas.data.local.dao.HistorialDao
import com.ministeriosalud.encuestas.data.local.dao.LogAccionAdminDao
import com.ministeriosalud.encuestas.data.local.dao.MunicipioDao
import com.ministeriosalud.encuestas.data.local.dao.PersonaDao
import com.ministeriosalud.encuestas.data.local.dao.ReporteDao
import com.ministeriosalud.encuestas.data.local.dao.UsuarioDao
import com.ministeriosalud.encuestas.data.local.database.AppDatabase
import com.ministeriosalud.encuestas.data.local.database.DatabaseMigrations
import com.ministeriosalud.encuestas.util.SecurityUtils
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.sqlcipher.database.SupportFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        val passphrase = SecurityUtils.getOrCreateDatabasePassphrase(context)
        val factory = SupportFactory(passphrase)
        return Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .openHelperFactory(factory)
            .addMigrations(*DatabaseMigrations.ALL)
            .build()
    }

    @Provides
    fun provideMunicipioDao(database: AppDatabase): MunicipioDao = database.municipioDao()

    @Provides
    fun provideUsuarioDao(database: AppDatabase): UsuarioDao = database.usuarioDao()

    @Provides
    fun providePersonaDao(database: AppDatabase): PersonaDao = database.personaDao()

    @Provides
    fun provideHistorialDao(database: AppDatabase): HistorialDao = database.historialDao()

    @Provides
    fun provideColaDao(database: AppDatabase): ColaDao = database.colaDao()

    @Provides
    fun provideConflictoDao(database: AppDatabase): ConflictoDao = database.conflictoDao()

    @Provides
    fun provideReporteDao(database: AppDatabase): ReporteDao = database.reporteDao()

    @Provides
    fun provideLogAccionAdminDao(database: AppDatabase): LogAccionAdminDao = database.logAccionAdminDao()
}
