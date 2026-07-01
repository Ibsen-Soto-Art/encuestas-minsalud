package com.ministeriosalud.encuestas.presentation.formulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ministeriosalud.encuestas.data.local.dao.CapturaConEncuestador
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioScreen(
    onGuardado: () -> Unit,
    viewModel: FormularioViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val historialContacto by viewModel.historialContacto.collectAsState()

    LaunchedEffect(uiState.guardadoExitoso) {
        if (uiState.guardadoExitoso) onGuardado()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (uiState.esActualizacion) "Actualizar encuesta" else "Nueva encuesta") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.cargando) {
                CircularProgressIndicator()
            }

            Text("Cédula: ${uiState.numeroDocumento}", style = MaterialTheme.typography.titleMedium)

            if (uiState.esAutoEncuesta) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Text(
                        "⚠ Estás registrando tu propia encuesta: la cédula del encuestado coincide con la del encuestador activo.",
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            OutlinedTextField(
                value = uiState.nombres,
                onValueChange = viewModel::onNombresChange,
                label = { Text("Nombres") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.apellidos,
                onValueChange = viewModel::onApellidosChange,
                label = { Text("Apellidos") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.direccion,
                onValueChange = viewModel::onDireccionChange,
                label = { Text("Dirección") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.profesion,
                onValueChange = viewModel::onProfesionChange,
                label = { Text("Profesión") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.numeroContactoPrincipal,
                onValueChange = viewModel::onNumeroContactoPrincipalChange,
                label = { Text("Número de contacto principal") },
                modifier = Modifier.fillMaxWidth()
            )

            CampoFecha(
                fechaMillis = uiState.fechaEncuestaMillis,
                onFechaChange = viewModel::onFechaEncuestaChange
            )

            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = viewModel::guardar,
                enabled = !uiState.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (uiState.guardando) "Guardando..." else "Guardar encuesta")
            }

            if (uiState.esActualizacion) {
                HorizontalDivider()
                HistorialContacto(historialContacto)
            }
        }
    }
}

@Composable
private fun HistorialContacto(capturas: List<CapturaConEncuestador>) {
    val formato = remember { SimpleDateFormat("dd/MM/yyyy", Locale("es", "CO")) }

    Text("Historial de contacto", style = MaterialTheme.typography.titleSmall)
    Text(
        "Nada se sobrescribe: cada encuesta guardada queda registrada aquí, aunque cambies el teléfono o la dirección arriba.",
        style = MaterialTheme.typography.bodySmall
    )

    if (capturas.isEmpty()) {
        Text("No hay capturas anteriores con teléfono o dirección.", style = MaterialTheme.typography.bodySmall)
        return
    }

    capturas.forEach { captura ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    "${formato.format(Date(captura.fechaEncuesta))} — ${captura.nombreEncuestador}",
                    style = MaterialTheme.typography.labelMedium
                )
                captura.telefono?.let { Text("Teléfono: $it") }
                captura.direccion?.let { Text("Dirección: $it") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoFecha(fechaMillis: Long, onFechaChange: (Long) -> Unit) {
    var mostrarPicker by remember { mutableStateOf(false) }
    val formato = remember { SimpleDateFormat("dd/MM/yyyy", Locale("es", "CO")) }

    OutlinedTextField(
        value = formato.format(Date(fechaMillis)),
        onValueChange = {},
        readOnly = true,
        label = { Text("Fecha de la encuesta") },
        trailingIcon = {
            TextButton(onClick = { mostrarPicker = true }) { Text("Cambiar") }
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (mostrarPicker) {
        val estadoPicker = rememberDatePickerState(initialSelectedDateMillis = fechaMillis)
        DatePickerDialog(
            onDismissRequest = { mostrarPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoPicker.selectedDateMillis?.let(onFechaChange)
                    mostrarPicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarPicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estadoPicker)
        }
    }
}
