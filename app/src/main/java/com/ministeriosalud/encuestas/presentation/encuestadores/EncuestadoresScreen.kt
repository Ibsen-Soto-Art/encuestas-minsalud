package com.ministeriosalud.encuestas.presentation.encuestadores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/** Pantalla de uso diario: elegir quién eres. Administrar el equipo vive aparte. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncuestadoresScreen(
    onAdministrarEncuestadores: () -> Unit,
    viewModel: EncuestadoresViewModel = hiltViewModel()
) {
    val encuestadores by viewModel.encuestadoresActivos.collectAsState()
    val idActivo by viewModel.idEncuestadorActivo.collectAsState()
    val verificacion by viewModel.verificacion.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("¿Quién eres?") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Elige quién está usando este celular ahora. Cambiar de encuestador pide su PIN.",
                style = MaterialTheme.typography.bodySmall
            )

            if (encuestadores.isEmpty()) {
                Text("No hay encuestadores registrados todavía. Ve a \"Administrar encuestadores\" para crear el primero.")
            }

            encuestadores.forEach { usuario ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(usuario.nombreCompleto, style = MaterialTheme.typography.bodyLarge)
                            Text("Doc: ${usuario.numeroDocumento}", style = MaterialTheme.typography.bodySmall)
                        }
                        RadioButton(
                            selected = usuario.idUsuario == idActivo,
                            onClick = { viewModel.solicitarCambio(usuario) }
                        )
                    }
                }
            }

            HorizontalDivider()

            OutlinedButton(onClick = onAdministrarEncuestadores, modifier = Modifier.fillMaxWidth()) {
                Text("Administrar encuestadores")
            }
        }
    }

    verificacion?.let { estado ->
        DialogoVerificacionPin(
            estado = estado,
            onPinChange = viewModel::onPinVerificacionChange,
            onConfirmarPinChange = viewModel::onConfirmarPinVerificacionChange,
            onDocumentoChange = viewModel::onDocumentoConfirmacionChange,
            onOlvidePin = viewModel::activarRecuperacionPin,
            onConfirmar = viewModel::confirmarVerificacion,
            onCancelar = viewModel::cancelarVerificacion
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DialogoVerificacionPin(
    estado: VerificacionPinUiState,
    onPinChange: (String) -> Unit,
    onConfirmarPinChange: (String) -> Unit,
    onDocumentoChange: (String) -> Unit,
    onOlvidePin: () -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    val pideConfirmacionPin = estado.esConfiguracionInicial || estado.modoRecuperacion

    AlertDialog(
        onDismissRequest = onCancelar,
        title = {
            Text(
                when {
                    estado.esConfiguracionInicial -> "Crear PIN para ${estado.usuarioObjetivo.nombreCompleto}"
                    estado.modoRecuperacion -> "Recuperar PIN de ${estado.usuarioObjetivo.nombreCompleto}"
                    else -> "PIN de ${estado.usuarioObjetivo.nombreCompleto}"
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (estado.esConfiguracionInicial) {
                    Text(
                        "Este encuestador todavía no tiene PIN configurado. Créalo ahora para poder seleccionarlo.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (estado.modoRecuperacion) {
                    Text(
                        "Confirma tu número de documento para poder fijar un PIN nuevo.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = estado.documentoConfirmacion,
                        onValueChange = onDocumentoChange,
                        label = { Text("Número de documento") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = estado.pin,
                    onValueChange = onPinChange,
                    label = { Text(if (pideConfirmacionPin) "PIN nuevo" else "PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                if (pideConfirmacionPin) {
                    OutlinedTextField(
                        value = estado.confirmarPin,
                        onValueChange = onConfirmarPinChange,
                        label = { Text("Confirmar PIN nuevo") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!estado.esConfiguracionInicial && !estado.modoRecuperacion) {
                    TextButton(onClick = onOlvidePin) { Text("¿Olvidaste tu PIN?") }
                }
                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirmar) {
                Text(if (pideConfirmacionPin) "Crear y seleccionar" else "Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
