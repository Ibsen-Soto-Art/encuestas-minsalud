package com.ministeriosalud.encuestas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ministeriosalud.encuestas.presentation.busqueda.BusquedaScreen
import com.ministeriosalud.encuestas.presentation.conflictos.ConflictosScreen
import com.ministeriosalud.encuestas.presentation.encuestadores.AdminEncuestadoresScreen
import com.ministeriosalud.encuestas.presentation.encuestadores.EncuestadoresScreen
import com.ministeriosalud.encuestas.presentation.formulario.FormularioScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EncuestasApp()
        }
    }
}

@Composable
private fun EncuestasApp() {
    MaterialTheme {
        Surface(modifier = Modifier) {
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "busqueda") {
                composable("busqueda") {
                    BusquedaScreen(
                        onPersonaSeleccionada = { numeroDocumento ->
                            navController.navigate("formulario/$numeroDocumento")
                        },
                        onVerConflictos = { navController.navigate("conflictos") },
                        onGestionarEncuestadores = { navController.navigate("encuestadores") }
                    )
                }
                composable(
                    route = "formulario/{numeroDocumento}",
                    arguments = listOf(navArgument("numeroDocumento") { type = NavType.StringType })
                ) {
                    FormularioScreen(onGuardado = { navController.popBackStack() })
                }
                composable("conflictos") {
                    ConflictosScreen()
                }
                composable("encuestadores") {
                    EncuestadoresScreen(
                        onAdministrarEncuestadores = { navController.navigate("administrar_encuestadores") }
                    )
                }
                composable("administrar_encuestadores") {
                    AdminEncuestadoresScreen()
                }
            }
        }
    }
}
