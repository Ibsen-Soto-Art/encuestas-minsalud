package com.ministeriosalud.encuestas.presentation.busqueda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ministeriosalud.encuestas.domain.model.Persona
import com.ministeriosalud.encuestas.domain.usecase.BuscarPersonaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BusquedaUiState(
    val numeroDocumento: String = "",
    val cargando: Boolean = false,
    val busquedaRealizada: Boolean = false,
    val personaEncontrada: Persona? = null
)

@HiltViewModel
class BusquedaViewModel @Inject constructor(
    private val buscarPersonaUseCase: BuscarPersonaUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BusquedaUiState())
    val uiState: StateFlow<BusquedaUiState> = _uiState.asStateFlow()

    fun onDocumentoChange(value: String) {
        _uiState.update { it.copy(numeroDocumento = value, busquedaRealizada = false, personaEncontrada = null) }
    }

    fun buscar() {
        val numeroDocumento = _uiState.value.numeroDocumento.trim()
        if (numeroDocumento.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            val persona = buscarPersonaUseCase(numeroDocumento)
            _uiState.update {
                it.copy(cargando = false, busquedaRealizada = true, personaEncontrada = persona)
            }
        }
    }
}
