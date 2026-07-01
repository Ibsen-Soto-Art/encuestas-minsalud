package com.ministeriosalud.encuestas.presentation.formulario

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ministeriosalud.encuestas.data.local.dao.CapturaConEncuestador
import com.ministeriosalud.encuestas.data.local.dao.UsuarioDao
import com.ministeriosalud.encuestas.data.repository.EncuestaRepository
import com.ministeriosalud.encuestas.domain.usecase.BuscarPersonaUseCase
import com.ministeriosalud.encuestas.domain.usecase.GuardarEncuestaUseCase
import com.ministeriosalud.encuestas.domain.usecase.NuevaEncuestaInput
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
 * Formulario reducido a pedido: cédula, nombres, apellidos, dirección, fecha
 * de encuesta, profesión (ocupacion) y número de contacto principal
 * (telefono). El resto de columnas del esquema (sexo, email, estrato, eps,
 * municipio, p01-p10) siguen existiendo en la base de datos — este
 * formulario simplemente no las captura, se guardan como null.
 */
data class FormularioUiState(
    val numeroDocumento: String = "",
    val tipoDocumento: String = "CC",
    val esActualizacion: Boolean = false,
    val nombres: String = "",
    val apellidos: String = "",
    val direccion: String = "",
    val profesion: String = "",
    val numeroContactoPrincipal: String = "",
    val fechaEncuestaMillis: Long = System.currentTimeMillis(),
    val esAutoEncuesta: Boolean = false,
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val guardadoExitoso: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class FormularioViewModel @Inject constructor(
    private val guardarEncuestaUseCase: GuardarEncuestaUseCase,
    private val buscarPersonaUseCase: BuscarPersonaUseCase,
    private val sesionUsuario: SesionUsuario,
    private val usuarioDao: UsuarioDao,
    private val encuestaRepository: EncuestaRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FormularioUiState(numeroDocumento = savedStateHandle.get<String>("numeroDocumento").orEmpty())
    )
    val uiState: StateFlow<FormularioUiState> = _uiState.asStateFlow()

    /**
     * historial_encuestas es de solo-inserción (regla #1): cada encuesta
     * guardada preserva el teléfono/dirección de esa captura para siempre,
     * junto con quién la hizo (id_encuestador). No se pierde nada al
     * "actualizar" — esto solo expone ese historial ya existente, filtrado a
     * capturas que sí trajeron teléfono o dirección.
     */
    val historialContacto: StateFlow<List<CapturaConEncuestador>> =
        encuestaRepository.observarCapturasConEncuestador(_uiState.value.numeroDocumento)
            .map { lista -> lista.filter { it.telefono != null || it.direccion != null } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        val numeroDocumento = _uiState.value.numeroDocumento
        if (numeroDocumento.isNotBlank()) {
            viewModelScope.launch {
                _uiState.update { it.copy(cargando = true) }
                val persona = buscarPersonaUseCase(numeroDocumento)
                if (persona != null) {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            esActualizacion = true,
                            tipoDocumento = persona.tipoDocumento,
                            nombres = persona.nombres,
                            apellidos = persona.apellidos,
                            direccion = persona.direccion.orEmpty(),
                            profesion = persona.ocupacion.orEmpty(),
                            numeroContactoPrincipal = persona.telefono.orEmpty()
                        )
                    }
                } else {
                    _uiState.update { it.copy(cargando = false) }
                }

                // Advertencia no bloqueante: el encuestado coincide con el
                // documento del encuestador activo (auto-encuesta).
                val idEncuestador = sesionUsuario.idEncuestadorActual()
                val documentoEncuestador = idEncuestador?.let { usuarioDao.getById(it)?.numeroDocumento }
                if (documentoEncuestador != null && documentoEncuestador == numeroDocumento) {
                    _uiState.update { it.copy(esAutoEncuesta = true) }
                }
            }
        }
    }

    fun onNombresChange(v: String) = _uiState.update { it.copy(nombres = v) }
    fun onApellidosChange(v: String) = _uiState.update { it.copy(apellidos = v) }
    fun onDireccionChange(v: String) = _uiState.update { it.copy(direccion = v) }
    fun onProfesionChange(v: String) = _uiState.update { it.copy(profesion = v) }
    fun onNumeroContactoPrincipalChange(v: String) = _uiState.update { it.copy(numeroContactoPrincipal = v) }
    fun onFechaEncuestaChange(millis: Long) = _uiState.update { it.copy(fechaEncuestaMillis = millis) }

    fun guardar() {
        val estado = _uiState.value
        if (estado.numeroDocumento.isBlank() || estado.nombres.isBlank() || estado.apellidos.isBlank()) {
            _uiState.update { it.copy(error = "Documento, nombres y apellidos son obligatorios") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null) }

            val idEncuestador = sesionUsuario.idEncuestadorActual()
            if (idEncuestador == null) {
                _uiState.update { it.copy(guardando = false, error = "No hay un encuestador activo registrado") }
                return@launch
            }

            runCatching {
                guardarEncuestaUseCase(
                    NuevaEncuestaInput(
                        numeroDocumento = estado.numeroDocumento,
                        tipoDocumento = estado.tipoDocumento,
                        idEncuestador = idEncuestador,
                        dispositivoId = sesionUsuario.dispositivoId,
                        nombres = estado.nombres,
                        apellidos = estado.apellidos,
                        fechaNacimiento = null,
                        sexo = null,
                        telefono = estado.numeroContactoPrincipal.ifBlank { null },
                        email = null,
                        direccion = estado.direccion.ifBlank { null },
                        estrato = null,
                        eps = null,
                        ocupacion = estado.profesion.ifBlank { null },
                        municipioCodigo = null,
                        p01AfiliacionSalud = null,
                        p02PersonasHogar = null,
                        p03AccesoAgua = null,
                        p04AccesoEnergia = null,
                        p05NivelEducativo = null,
                        p06IngresoMensual = null,
                        p07CondicionVivienda = null,
                        p08Enfermedades = null,
                        p09VacunacionAlDia = null,
                        p10EmbarazoActual = null,
                        // Regla #6: el momento real en que el encuestador vio a la
                        // persona en campo. Editable en el formulario (CampoFecha),
                        // por defecto es "ahora" pero no tiene que coincidir con el
                        // instante exacto de guardar si se diligencia después.
                        fechaEncuesta = estado.fechaEncuestaMillis
                    )
                )
            }.onSuccess {
                _uiState.update { it.copy(guardando = false, guardadoExitoso = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(guardando = false, error = e.message ?: "Error al guardar la encuesta") }
            }
        }
    }
}
