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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.ministeriosalud.encuestas.data.local.entity.UsuarioEntity.Companion.ROL_ADMIN

/**
 * Pantalla de administración: crear, editar, activar/desactivar
 * encuestadores. Es una "puerta": si ya hay administradores en el sistema y
 * ninguno inició sesión en esta visita, solo se ve el login — el resto de
 * la pantalla (alta, lista, edición) aparece recién después.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEncuestadoresScreen(
    viewModel: AdminEncuestadoresViewModel = hiltViewModel()
) {
    val encuestadores by viewModel.encuestadores.collectAsState()
    val adminActivo by viewModel.adminActivo.collectAsState()
    val sesionAdmin by viewModel.sesionAdmin.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val edicion by viewModel.edicion.collectAsState()
    val aviso by viewModel.aviso.collectAsState()
    val bitacora by viewModel.bitacora.collectAsState()

    val admins = encuestadores.filter { it.rol == ROL_ADMIN }
    val hayAdmins = admins.isNotEmpty()
    val puertaCerrada = hayAdmins && adminActivo == null

    Scaffold(
        topBar = { TopAppBar(title = { Text("Administrar encuestadores") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            aviso?.let { mensaje ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            mensaje,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = viewModel::limpiarAviso) { Text("Cerrar") }
                    }
                }
            }

            if (puertaCerrada) {
                Text(
                    "Inicia sesión como administrador para continuar.",
                    style = MaterialTheme.typography.titleSmall
                )
                admins.forEach { admin ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(admin.nombreCompleto, style = MaterialTheme.typography.bodyLarge)
                            TextButton(onClick = { viewModel.solicitarSesionAdmin(admin) }) {
                                Text("Iniciar sesión")
                            }
                        }
                    }
                }
            } else {
                if (adminActivo != null) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Sesión activa", style = MaterialTheme.typography.bodySmall)
                                Text(adminActivo!!.nombreCompleto, style = MaterialTheme.typography.bodyLarge)
                            }
                            TextButton(onClick = viewModel::cerrarSesionAdmin) { Text("Cerrar sesión") }
                        }
                    }
                    HorizontalDivider()
                }

                Text("Agregar encuestador", style = MaterialTheme.typography.titleSmall)
                if (!hayAdmins) {
                    Text(
                        "Este quedará registrado como el primer administrador del sistema.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                OutlinedTextField(
                    value = uiState.nombreCompleto,
                    onValueChange = viewModel::onNombreChange,
                    label = { Text("Nombre completo") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = uiState.numeroDocumento,
                    onValueChange = viewModel::onDocumentoChange,
                    label = { Text("Número de documento") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (hayAdmins) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = uiState.esAdmin, onCheckedChange = viewModel::onEsAdminChange)
                        Text("Registrar como administrador")
                    }
                }
                OutlinedTextField(
                    value = uiState.pin,
                    onValueChange = viewModel::onPinChange,
                    label = { Text("PIN (4-6 dígitos)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = uiState.confirmarPin,
                    onValueChange = viewModel::onConfirmarPinChange,
                    label = { Text("Confirmar PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(
                    onClick = viewModel::agregar,
                    enabled = !uiState.guardando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (uiState.guardando) "Guardando..." else "Agregar encuestador")
                }

                HorizontalDivider()
                Text("Todos los encuestadores", style = MaterialTheme.typography.titleSmall)

                encuestadores.forEach { usuario ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Column {
                                Text(usuario.nombreCompleto, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Doc: ${usuario.numeroDocumento}" +
                                        if (usuario.rol == ROL_ADMIN) " · Administrador" else "",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (!usuario.activo) {
                                    Text(
                                        "Inactivo",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { viewModel.solicitarEdicion(usuario) }) {
                                    Text("Editar")
                                }
                                if (usuario.activo) {
                                    TextButton(onClick = { viewModel.desactivar(usuario.idUsuario) }) {
                                        Text("Desactivar")
                                    }
                                } else {
                                    TextButton(onClick = { viewModel.activar(usuario.idUsuario) }) {
                                        Text("Activar")
                                    }
                                }
                            }
                        }
                    }
                }

                if (adminActivo != null) {
                    HorizontalDivider()
                    Text("Bitácora de administración", style = MaterialTheme.typography.titleSmall)
                    if (bitacora.isEmpty()) {
                        Text("Todavía no hay acciones registradas.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        bitacora.forEach { entrada ->
                            Text(
                                "${entrada.nombreAdmin} → ${entrada.accion} a ${entrada.nombreAfectado}" +
                                    (entrada.detalle?.let { " ($it)" } ?: ""),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }

    sesionAdmin?.let { estado ->
        AlertDialog(
            onDismissRequest = viewModel::cancelarSesionAdmin,
            title = {
                Text(
                    if (estado.esConfiguracionInicial) "Crear PIN para ${estado.adminObjetivo.nombreCompleto}"
                    else "PIN de administrador: ${estado.adminObjetivo.nombreCompleto}"
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (estado.esConfiguracionInicial) {
                        Text(
                            "Este administrador no tiene PIN configurado (nunca lo tuvo, o se lo resetearon). " +
                                "Créalo ahora para poder iniciar sesión.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedTextField(
                        value = estado.pin,
                        onValueChange = viewModel::onPinSesionAdminChange,
                        label = { Text(if (estado.esConfiguracionInicial) "PIN nuevo" else "PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (estado.esConfiguracionInicial) {
                        OutlinedTextField(
                            value = estado.confirmarPin,
                            onValueChange = viewModel::onConfirmarPinSesionAdminChange,
                            label = { Text("Confirmar PIN nuevo") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmarSesionAdmin) {
                    Text(if (estado.esConfiguracionInicial) "Crear e iniciar sesión" else "Iniciar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelarSesionAdmin) { Text("Cancelar") }
            }
        )
    }

    edicion?.let { estado ->
        AlertDialog(
            onDismissRequest = viewModel::cancelarEdicion,
            title = { Text("Editar encuestador") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = estado.nombreCompleto,
                        onValueChange = viewModel::onEdicionNombreChange,
                        label = { Text("Nombre completo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = estado.numeroDocumento,
                        onValueChange = viewModel::onEdicionDocumentoChange,
                        label = { Text("Número de documento") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = estado.esAdmin, onCheckedChange = viewModel::onEdicionEsAdminChange)
                        Text("Es administrador")
                    }
                    HorizontalDivider()
                    if (estado.pinReseteado) {
                        Text(
                            "PIN reseteado. La próxima vez que se seleccione a esta persona, deberá crear uno nuevo.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        TextButton(onClick = viewModel::resetearPinDesdeEdicion) {
                            Text("Resetear PIN de este encuestador")
                        }
                    }
                    estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::guardarEdicion, enabled = !estado.guardando) {
                    Text(if (estado.guardando) "Guardando..." else "Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelarEdicion) { Text("Cerrar") }
            }
        )
    }
}
