package com.ministeriosalud.encuestas.presentation.encuestadores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ministeriosalud.encuestas.data.local.dao.LogAccionAdminConNombres
import com.ministeriosalud.encuestas.data.local.dao.LogAccionAdminDao
import com.ministeriosalud.encuestas.data.local.dao.UsuarioDao
import com.ministeriosalud.encuestas.data.local.entity.LogAccionAdminEntity
import com.ministeriosalud.encuestas.data.local.entity.UsuarioEntity
import com.ministeriosalud.encuestas.data.local.entity.UsuarioEntity.Companion.ROL_ADMIN
import com.ministeriosalud.encuestas.data.local.entity.UsuarioEntity.Companion.ROL_ENCUESTADOR
import com.ministeriosalud.encuestas.util.LimitadorIntentosPin
import com.ministeriosalud.encuestas.util.PinUtils
import com.ministeriosalud.encuestas.util.SesionUsuario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NuevoEncuestadorUiState(
    val nombreCompleto: String = "",
    val numeroDocumento: String = "",
    val esAdmin: Boolean = false,
    val pin: String = "",
    val confirmarPin: String = "",
    val guardando: Boolean = false,
    val error: String? = null
)

/**
 * [esConfiguracionInicial]: el admin objetivo no tiene PIN (nunca lo tuvo, o
 * se lo resetearon desde Editar) → en vez de pedir un PIN que no existe, se
 * le deja crear uno nuevo directamente.
 */
data class SesionAdminUiState(
    val adminObjetivo: UsuarioEntity,
    val esConfiguracionInicial: Boolean,
    val pin: String = "",
    val confirmarPin: String = "",
    val error: String? = null
)

data class EdicionEncuestadorUiState(
    val usuario: UsuarioEntity,
    val nombreCompleto: String,
    val numeroDocumento: String,
    val esAdmin: Boolean,
    val guardando: Boolean = false,
    val pinReseteado: Boolean = false,
    val error: String? = null
)

/**
 * Pantalla de administración: crear, editar, activar/desactivar
 * encuestadores. Toda acción de escritura exige una sesión de admin activa
 * (salvo el bootstrap: registrar el primer administrador del sistema).
 * La sesión de admin vive solo mientras este ViewModel esté vivo — al salir
 * de la pantalla se cierra sola, no queda "abierta" entre visitas.
 */
@HiltViewModel
class AdminEncuestadoresViewModel @Inject constructor(
    private val usuarioDao: UsuarioDao,
    private val logAccionAdminDao: LogAccionAdminDao,
    private val sesionUsuario: SesionUsuario,
    private val limitadorIntentosPin: LimitadorIntentosPin
) : ViewModel() {

    val encuestadores: StateFlow<List<UsuarioEntity>> = usuarioDao.observarTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bitacora: StateFlow<List<LogAccionAdminConNombres>> = logAccionAdminDao.observarTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _adminActivo = MutableStateFlow<UsuarioEntity?>(null)
    val adminActivo: StateFlow<UsuarioEntity?> = _adminActivo.asStateFlow()

    private val _sesionAdmin = MutableStateFlow<SesionAdminUiState?>(null)
    val sesionAdmin: StateFlow<SesionAdminUiState?> = _sesionAdmin.asStateFlow()

    private val _uiState = MutableStateFlow(NuevoEncuestadorUiState())
    val uiState: StateFlow<NuevoEncuestadorUiState> = _uiState.asStateFlow()

    private val _edicion = MutableStateFlow<EdicionEncuestadorUiState?>(null)
    val edicion: StateFlow<EdicionEncuestadorUiState?> = _edicion.asStateFlow()

    /** Aviso corto de una sola línea (ej. "no puedes desactivar al único admin"). */
    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()
    fun limpiarAviso() { _aviso.value = null }

    fun hayAdmins(): Boolean = encuestadores.value.any { it.rol == ROL_ADMIN && it.activo }

    private fun esUltimoAdminActivo(idUsuario: Int): Boolean {
        val usuario = encuestadores.value.firstOrNull { it.idUsuario == idUsuario } ?: return false
        if (usuario.rol != ROL_ADMIN || !usuario.activo) return false
        val otrosAdminsActivos = encuestadores.value.count {
            it.rol == ROL_ADMIN && it.activo && it.idUsuario != idUsuario
        }
        return otrosAdminsActivos == 0
    }

    private fun registrarAccion(idAdmin: Int, idUsuarioAfectado: Int, accion: String, detalle: String?) {
        viewModelScope.launch {
            logAccionAdminDao.insert(
                LogAccionAdminEntity(
                    idAdmin = idAdmin,
                    idUsuarioAfectado = idUsuarioAfectado,
                    accion = accion,
                    detalle = detalle,
                    fecha = System.currentTimeMillis()
                )
            )
        }
    }

    // ---------- Sesión de administrador (puerta de entrada a esta pantalla) ----------

    fun solicitarSesionAdmin(admin: UsuarioEntity) {
        _sesionAdmin.value = SesionAdminUiState(
            adminObjetivo = admin,
            esConfiguracionInicial = admin.pinHash == null || admin.pinSalt == null
        )
    }

    fun onPinSesionAdminChange(v: String) = _sesionAdmin.update { it?.copy(pin = v, error = null) }
    fun onConfirmarPinSesionAdminChange(v: String) = _sesionAdmin.update { it?.copy(confirmarPin = v, error = null) }
    fun cancelarSesionAdmin() { _sesionAdmin.value = null }

    fun confirmarSesionAdmin() {
        val estado = _sesionAdmin.value ?: return
        val admin = estado.adminObjetivo

        if (estado.esConfiguracionInicial) {
            val errorPin = validarPin(estado.pin, estado.confirmarPin)
            if (errorPin != null) {
                _sesionAdmin.update { it?.copy(error = errorPin) }
                return
            }
            viewModelScope.launch {
                val salt = PinUtils.generarSalt()
                val hash = PinUtils.hashPin(estado.pin, salt)
                usuarioDao.actualizarPin(admin.idUsuario, hash, salt)
                _adminActivo.value = admin.copy(pinHash = hash, pinSalt = salt)
                _sesionAdmin.value = null
            }
            return
        }

        val segundosRestantes = limitadorIntentosPin.segundosDeBloqueoRestantes(admin.idUsuario)
        if (segundosRestantes > 0) {
            _sesionAdmin.update { it?.copy(error = "Demasiados intentos. Espera $segundosRestantes s.") }
            return
        }

        val pinValido = PinUtils.verificarPin(estado.pin, admin.pinSalt.orEmpty(), admin.pinHash.orEmpty())
        if (!pinValido) {
            limitadorIntentosPin.registrarFallo(admin.idUsuario)
            _sesionAdmin.update { it?.copy(error = "PIN incorrecto") }
            return
        }
        limitadorIntentosPin.registrarExito(admin.idUsuario)
        _adminActivo.value = admin
        _sesionAdmin.value = null
    }

    fun cerrarSesionAdmin() {
        _adminActivo.value = null
    }

    // ---------- Alta de encuestadores ----------

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombreCompleto = v, error = null) }
    fun onDocumentoChange(v: String) = _uiState.update { it.copy(numeroDocumento = v, error = null) }
    fun onEsAdminChange(v: Boolean) = _uiState.update { it.copy(esAdmin = v) }
    fun onPinChange(v: String) = _uiState.update { it.copy(pin = v, error = null) }
    fun onConfirmarPinChange(v: String) = _uiState.update { it.copy(confirmarPin = v, error = null) }

    fun agregar() {
        val estado = _uiState.value
        if (estado.nombreCompleto.isBlank() || estado.numeroDocumento.isBlank()) {
            _uiState.update { it.copy(error = "Nombre y número de documento son obligatorios") }
            return
        }
        val errorPin = validarPin(estado.pin, estado.confirmarPin)
        if (errorPin != null) {
            _uiState.update { it.copy(error = errorPin) }
            return
        }

        val esBootstrap = !hayAdmins()
        val adminActual = _adminActivo.value
        if (!esBootstrap && adminActual == null) {
            _uiState.update { it.copy(error = "Inicia sesión como administrador para agregar encuestadores") }
            return
        }

        // El primer usuario del sistema siempre queda como admin, para no
        // quedar sin nadie que pueda gestionar el resto (bootstrap).
        val rol = if (esBootstrap || estado.esAdmin) ROL_ADMIN else ROL_ENCUESTADOR

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null) }
            runCatching {
                val salt = PinUtils.generarSalt()
                val hash = PinUtils.hashPin(estado.pin, salt)
                usuarioDao.upsert(
                    UsuarioEntity(
                        nombreCompleto = estado.nombreCompleto,
                        numeroDocumento = estado.numeroDocumento,
                        email = null,
                        rol = rol,
                        dispositivoId = sesionUsuario.dispositivoId,
                        createdAt = System.currentTimeMillis(),
                        pinHash = hash,
                        pinSalt = salt
                    )
                )
            }.onSuccess { idNuevo ->
                adminActual?.let { admin ->
                    registrarAccion(admin.idUsuario, idNuevo.toInt(), "crear", "rol: $rol")
                }
                _uiState.value = NuevoEncuestadorUiState()
            }.onFailure { e ->
                _uiState.update { it.copy(guardando = false, error = e.message ?: "Error al guardar") }
            }
        }
    }

    // ---------- Activar/desactivar (requieren sesión de admin) ----------

    fun desactivar(idUsuario: Int) {
        val admin = _adminActivo.value
        if (admin == null) {
            _aviso.value = "Inicia sesión como administrador para desactivar encuestadores"
            return
        }
        if (esUltimoAdminActivo(idUsuario)) {
            _aviso.value = "No puedes desactivar al único administrador activo. Asciende a otro encuestador primero."
            return
        }
        viewModelScope.launch {
            usuarioDao.desactivar(idUsuario)
            registrarAccion(admin.idUsuario, idUsuario, "desactivar", null)
        }
    }

    fun activar(idUsuario: Int) {
        val admin = _adminActivo.value
        if (admin == null) {
            _aviso.value = "Inicia sesión como administrador para activar encuestadores"
            return
        }
        viewModelScope.launch {
            usuarioDao.activar(idUsuario)
            registrarAccion(admin.idUsuario, idUsuario, "activar", null)
        }
    }

    // ---------- Editar encuestador (requiere sesión de admin activa) ----------

    fun solicitarEdicion(usuario: UsuarioEntity) {
        if (_adminActivo.value == null) return
        _edicion.value = EdicionEncuestadorUiState(
            usuario = usuario,
            nombreCompleto = usuario.nombreCompleto,
            numeroDocumento = usuario.numeroDocumento,
            esAdmin = usuario.rol == ROL_ADMIN
        )
    }

    fun onEdicionNombreChange(v: String) = _edicion.update { it?.copy(nombreCompleto = v, error = null) }
    fun onEdicionDocumentoChange(v: String) = _edicion.update { it?.copy(numeroDocumento = v, error = null) }
    fun onEdicionEsAdminChange(v: Boolean) = _edicion.update { it?.copy(esAdmin = v, error = null) }
    fun cancelarEdicion() { _edicion.value = null }

    fun guardarEdicion() {
        val estado = _edicion.value ?: return
        val admin = _adminActivo.value ?: return
        if (estado.nombreCompleto.isBlank() || estado.numeroDocumento.isBlank()) {
            _edicion.update { it?.copy(error = "Nombre y documento son obligatorios") }
            return
        }
        if (esUltimoAdminActivo(estado.usuario.idUsuario) && !estado.esAdmin) {
            _edicion.update { it?.copy(error = "No puedes quitarle el rol de administrador al único admin activo") }
            return
        }

        val cambios = buildList {
            if (estado.usuario.nombreCompleto != estado.nombreCompleto) add("nombre")
            if (estado.usuario.numeroDocumento != estado.numeroDocumento) add("documento")
            val rolNuevo = if (estado.esAdmin) ROL_ADMIN else ROL_ENCUESTADOR
            if (estado.usuario.rol != rolNuevo) add("rol → $rolNuevo")
        }

        viewModelScope.launch {
            _edicion.update { it?.copy(guardando = true, error = null) }
            runCatching {
                usuarioDao.actualizarDatos(
                    idUsuario = estado.usuario.idUsuario,
                    nombreCompleto = estado.nombreCompleto,
                    numeroDocumento = estado.numeroDocumento,
                    rol = if (estado.esAdmin) ROL_ADMIN else ROL_ENCUESTADOR
                )
            }.onSuccess {
                if (cambios.isNotEmpty()) {
                    registrarAccion(admin.idUsuario, estado.usuario.idUsuario, "editar", cambios.joinToString())
                }
                _edicion.value = null
            }.onFailure { e ->
                _edicion.update { it?.copy(guardando = false, error = e.message ?: "Error al guardar") }
            }
        }
    }

    fun resetearPinDesdeEdicion() {
        val estado = _edicion.value ?: return
        val admin = _adminActivo.value ?: return
        viewModelScope.launch {
            usuarioDao.limpiarPin(estado.usuario.idUsuario)
            registrarAccion(admin.idUsuario, estado.usuario.idUsuario, "resetear_pin", null)
            _edicion.update { it?.copy(pinReseteado = true) }
        }
    }

    private fun validarPin(pin: String, confirmarPin: String): String? = when {
        pin.length < 4 || pin.length > 6 || !pin.all { it.isDigit() } -> "El PIN debe tener entre 4 y 6 dígitos"
        pin != confirmarPin -> "Los PIN no coinciden"
        else -> null
    }
}
