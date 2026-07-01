package com.ministeriosalud.encuestas.presentation.conflictos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ministeriosalud.encuestas.data.local.entity.LogConflictoEntity

private data class CampoConflicto(val nombre: String, val anterior: String?, val nuevo: String?, val resultado: String?)

private fun LogConflictoEntity.camposEnConflicto(): List<CampoConflicto> = listOfNotNull(
    campoSiDifiere("Nombres", nombresAnterior, nombresNuevo, null),
    campoSiDifiere("Apellidos", apellidosAnterior, apellidosNuevo, null),
    campoSiDifiere("Teléfono", telefonoAnterior, telefonoNuevo, telefonoResultado),
    campoSiDifiere("Email", emailAnterior, emailNuevo, null),
    campoSiDifiere("Dirección", direccionAnterior, direccionNuevo, direccionResultado),
    campoSiDifiere("Estrato", estratoAnterior?.toString(), estratoNuevo?.toString(), estratoResultado?.toString()),
    campoSiDifiere("EPS", epsAnterior, epsNuevo, epsResultado),
    campoSiDifiere("Ocupación", ocupacionAnterior, ocupacionNuevo, ocupacionResultado),
    campoSiDifiere("Municipio", municipioAnterior, municipioNuevo, null)
)

private fun campoSiDifiere(nombre: String, anterior: String?, nuevo: String?, resultado: String?): CampoConflicto? =
    if (anterior != nuevo) CampoConflicto(nombre, anterior, nuevo, resultado) else null

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConflictosScreen(
    viewModel: ConflictosViewModel = hiltViewModel()
) {
    val conflictos by viewModel.conflictos.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Conflictos resueltos") }) }
    ) { padding ->
        if (conflictos.isEmpty()) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                Text("No hay conflictos registrados todavía.")
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(conflictos, key = { it.idConflicto }) { conflicto ->
                Card(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Documento: ${conflicto.numeroDocumento}", style = MaterialTheme.typography.titleMedium)
                        Text("Estrategia: ${conflicto.estrategia}", style = MaterialTheme.typography.bodySmall)

                        conflicto.camposEnConflicto().forEach { campo ->
                            Text(
                                "${campo.nombre}: \"${campo.anterior ?: "—"}\" → \"${campo.nuevo ?: "—"}\"" +
                                    (campo.resultado?.let { " (quedó: \"$it\")" } ?: "")
                            )
                        }
                    }
                }
            }
        }
    }
}
