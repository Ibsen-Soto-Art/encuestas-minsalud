package com.ministeriosalud.encuestas.presentation.encuestadores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ministeriosalud.encuestas.data.local.dao.UsuarioDao
import com.ministeriosalud.encuestas.data.local.entity.UsuarioEntity
import com.ministeriosalud.encuestas.util.LimitadorIntentosPin
import com.ministeriosalud.encuestas.util.PinUtils
import com.ministeriosalud.encuestas.util.SesionUsuario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Estado del diálogo al intentar cambiar de encuestador activo o recuperar
 * un PIN olvidado.
 *  - [esConfiguracionInicial]: el usuario objetivo no tiene PIN todavía
 *    (encuestadores creados antes de esta migración, o al que se lo
 *    resetearon) → hay que crear uno.
 *  - [modoRecuperacion]: "olvidé mi PIN" — se reemplaza sin admin,
 *    reconfirmando el número de documento del propio encuestador.
 */
data class VerificacionPinUiState(
    val usuarioObjetivo: UsuarioEntity,
    val esConfiguracionInicial: Boolean,
    val modoRecuperacion: Boolean = false,
    val documentoConfirmacion: String = "",
    val pin: String = "",
    val confirmarPin: String = "",
    val error: String? = null
)

/**
 * Pantalla de uso diario: "¿quién eres?" — solo selecciona el encuestador
 * activo entre los que ya están registrados y activos. Crear, editar,
 * activar/desactivar encuestadores vive aparte en
 * presentation/encuestadores/AdminEncuestadoresScreen.kt, detrás de login
 * de administrador.
 */
@HiltViewModel
class EncuestadoresViewModel @Inject constructor(
    private val usuarioDao: UsuarioDao,
    private val sesionUsuario: SesionUsuario,
    private val limitadorIntentosPin: LimitadorIntentosPin
) : ViewModel() {

    val encuestadoresActivos: StateFlow<List<UsuarioEntity>> = usuarioDao.observarTodos()
        .map { lista -> lista.filter { it.activo } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _idEncuestadorActivo = MutableStateFlow<Int?>(null)
    val idEncuestadorActivo: StateFlow<Int?> = _idEncuestadorActivo.asStateFlow()

    private val _verificacion = MutableStateFlow<VerificacionPinUiState?>(null)
    val verificacion: StateFlow<VerificacionPinUiState?> = _verificacion.asStateFlow()

    init {
        viewModelScope.launch {
            _idEncuestadorActivo.value = sesionUsuario.idEncuestadorActual()
        }
    }

    /** Se llama al tocar el radio button de un encuestador — nunca cambia la sesión directo. */
    fun solicitarCambio(usuario: UsuarioEntity) {
        if (usuario.idUsuario == _idEncuestadorActivo.value) return
        _verificacion.value = VerificacionPinUiState(
            usuarioObjetivo = usuario,
            esConfiguracionInicial = usuario.pinHash == null || usuario.pinSalt == null
        )
    }

    fun onPinVerificacionChange(v: String) = _verificacion.update { it?.copy(pin = v, error = null) }
    fun onConfirmarPinVerificacionChange(v: String) = _verificacion.update { it?.copy(confirmarPin = v, error = null) }
    fun onDocumentoConfirmacionChange(v: String) = _verificacion.update { it?.copy(documentoConfirmacion = v, error = null) }
    fun cancelarVerificacion() { _verificacion.value = null }

    /** "¿Olvidaste tu PIN?": no requiere admin, se recupera reconfirmando el propio documento. */
    fun activarRecuperacionPin() = _verificacion.update {
        it?.copy(modoRecuperacion = true, pin = "", confirmarPin = "", error = null)
    }

    fun confirmarVerificacion() {
        val estado = _verificacion.value ?: return
        val usuario = estado.usuarioObjetivo

        when {
            estado.esConfiguracionInicial -> {
                val errorPin = validarPin(estado.pin, estado.confirmarPin)
                if (errorPin != null) {
                    _verificacion.update { it?.copy(error = errorPin) }
                    return
                }
                crearPinYAplicar(usuario.idUsuario, estado.pin)
            }

            estado.modoRecuperacion -> {
                if (estado.documentoConfirmacion.trim() != usuario.numeroDocumento) {
                    _verificacion.update { it?.copy(error = "El número de documento no coincide") }
                    return
                }
                val errorPin = validarPin(estado.pin, estado.confirmarPin)
                if (errorPin != null) {
                    _verificacion.update { it?.copy(error = errorPin) }
                    return
                }
                crearPinYAplicar(usuario.idUsuario, estado.pin)
            }

            else -> {
                val segundosRestantes = limitadorIntentosPin.segundosDeBloqueoRestantes(usuario.idUsuario)
                if (segundosRestantes > 0) {
                    _verificacion.update { it?.copy(error = "Demasiados intentos. Espera $segundosRestantes s.") }
                    return
                }
                val pinValido = PinUtils.verificarPin(estado.pin, usuario.pinSalt.orEmpty(), usuario.pinHash.orEmpty())
                if (!pinValido) {
                    limitadorIntentosPin.registrarFallo(usuario.idUsuario)
                    _verificacion.update { it?.copy(error = "PIN incorrecto") }
                    return
                }
                limitadorIntentosPin.registrarExito(usuario.idUsuario)
                aplicarCambio(usuario.idUsuario)
            }
        }
    }

    private fun crearPinYAplicar(idUsuario: Int, pin: String) {
        viewModelScope.launch {
            val salt = PinUtils.generarSalt()
            val hash = PinUtils.hashPin(pin, salt)
            usuarioDao.actualizarPin(idUsuario, hash, salt)
            aplicarCambio(idUsuario)
        }
    }

    private fun aplicarCambio(idUsuario: Int) {
        sesionUsuario.setEncuestadorActivo(idUsuario)
        _idEncuestadorActivo.value = idUsuario
        _verificacion.value = null
    }

    private fun validarPin(pin: String, confirmarPin: String): String? = when {
        pin.length < 4 || pin.length > 6 || !pin.all { it.isDigit() } -> "El PIN debe tener entre 4 y 6 dígitos"
        pin != confirmarPin -> "Los PIN no coinciden"
        else -> null
    }
}
