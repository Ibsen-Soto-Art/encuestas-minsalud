package com.ministeriosalud.encuestas.util

import android.content.Context
import android.provider.Settings
import com.ministeriosalud.encuestas.data.local.dao.UsuarioDao
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * El "encuestador activo" se elige manualmente en la pantalla de Gestor de
 * encuestadores (presentation/encuestadores) y se recuerda en SharedPreferences
 * simples (no hay dato sensible aquí, solo un id de referencia). No es
 * autenticación real — no hay contraseña ni JWT de por medio — es un stand-in
 * para poder operar offline mientras no exista el backend de login
 * (AuthApiService.login, Fase 2, sigue siendo un TODO).
 */
@Singleton
class SesionUsuario @Inject constructor(
    private val usuarioDao: UsuarioDao,
    @ApplicationContext context: Context
) {
    val dispositivoId: String =
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "desconocido"

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    suspend fun idEncuestadorActual(): Int? {
        val idGuardado = prefs.getInt(KEY_ID_ENCUESTADOR, -1).takeIf { it != -1 }
        if (idGuardado != null && usuarioDao.getById(idGuardado)?.activo == true) {
            return idGuardado
        }
        // Sin selección guardada todavía (o el usuario elegido fue desactivado):
        // cae al primer usuario activo, para no bloquear si solo hay uno.
        return usuarioDao.getActivos().firstOrNull()?.idUsuario
    }

    fun setEncuestadorActivo(idUsuario: Int) {
        prefs.edit().putInt(KEY_ID_ENCUESTADOR, idUsuario).apply()
    }

    companion object {
        private const val PREFS_NAME = "encuestas_sesion_prefs"
        private const val KEY_ID_ENCUESTADOR = "id_encuestador_activo"
    }
}
