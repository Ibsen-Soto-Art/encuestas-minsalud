package com.ministeriosalud.encuestas.presentation.busqueda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusquedaScreen(
    onPersonaSeleccionada: (numeroDocumento: String) -> Unit,
    onVerConflictos: () -> Unit,
    onGestionarEncuestadores: () -> Unit,
    viewModel: BusquedaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Buscar ciudadano") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.numeroDocumento,
                onValueChange = viewModel::onDocumentoChange,
                label = { Text("Número de documento") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = viewModel::buscar,
                enabled = uiState.numeroDocumento.isNotBlank() && !uiState.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Buscar")
            }

            if (uiState.cargando) {
                CircularProgressIndicator()
            }

            if (uiState.busquedaRealizada) {
                val persona = uiState.personaEncontrada
                if (persona != null) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("${persona.nombres} ${persona.apellidos}", style = MaterialTheme.typography.titleMedium)
                            Text("Documento: ${persona.numeroDocumento}")
                            persona.telefono?.let { Text("Teléfono: $it") }
                            Button(
                                onClick = { onPersonaSeleccionada(persona.numeroDocumento) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Actualizar encuesta")
                            }
                        }
                    }
                } else {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("No se encontró ningún ciudadano con ese documento.")
                            Button(
                                onClick = { onPersonaSeleccionada(uiState.numeroDocumento.trim()) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Nueva encuesta")
                            }
                        }
                    }
                }
            }

            OutlinedButton(onClick = onVerConflictos, modifier = Modifier.fillMaxWidth()) {
                Text("Ver conflictos resueltos")
            }
            OutlinedButton(onClick = onGestionarEncuestadores, modifier = Modifier.fillMaxWidth()) {
                Text("Gestionar encuestadores")
            }
        }
    }
}
