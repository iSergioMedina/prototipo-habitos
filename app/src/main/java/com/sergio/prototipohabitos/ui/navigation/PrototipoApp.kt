package com.sergio.prototipohabitos.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sergio.prototipohabitos.ui.entrenamiento.EntrenamientoScreen
import com.sergio.prototipohabitos.ui.habitos.HabitosScreen
import com.sergio.prototipohabitos.ui.hoy.HoyScreen
import com.sergio.prototipohabitos.ui.nutricion.NutricionScreen
import com.sergio.prototipohabitos.ui.perfil.PerfilScreen
import com.sergio.prototipohabitos.ui.theme.Borde
import com.sergio.prototipohabitos.ui.theme.FondoNavegacion

private enum class Seccion(val ruta: String, val titulo: String, val icono: ImageVector) {
    Hoy("hoy", "Hoy", Icons.Filled.Home),
    Nutricion("nutricion", "Nutrición", Icons.Filled.Restaurant),
    Entrenamiento("entrenamiento", "Entrenamiento", Icons.Filled.FitnessCenter),
    Habitos("habitos", "Hábitos", Icons.Filled.Bolt),
    Perfil("perfil", "Perfil", Icons.Filled.Person),
}

@Composable
fun PrototipoApp() {
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route ?: Seccion.Hoy.ruta

    Scaffold(
        bottomBar = {
            BarraNavegacion(rutaActual) { seccion ->
                navController.navigate(seccion.ruta) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },
    ) { margenes ->
        NavHost(
            navController = navController,
            startDestination = Seccion.Hoy.ruta,
            modifier = Modifier.padding(margenes),
        ) {
            composable(Seccion.Hoy.ruta) { HoyScreen() }
            composable(Seccion.Nutricion.ruta) { NutricionScreen() }
            composable(Seccion.Entrenamiento.ruta) { EntrenamientoScreen() }
            composable(Seccion.Habitos.ruta) { HabitosScreen() }
            composable(Seccion.Perfil.ruta) { PerfilScreen() }
        }
    }
}

@Composable
private fun BarraNavegacion(rutaActual: String, onSeleccionar: (Seccion) -> Unit) {
    Surface(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = FondoNavegacion,
        border = BorderStroke(1.dp, Borde),
    ) {
        Row(
            modifier = Modifier.padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Seccion.entries.forEach { seccion ->
                val activa = seccion.ruta == rutaActual
                val color = if (activa) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    shape = CircleShape,
                    color = if (activa) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    contentColor = color,
                    modifier = Modifier
                        .clip(CircleShape)
                        .selectable(selected = activa, role = Role.Tab) { onSeleccionar(seccion) },
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(seccion.icono, contentDescription = if (activa) null else seccion.titulo)
                        if (activa) {
                            Text(
                                seccion.titulo,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = MaterialTheme.typography.bodySmall.letterSpacing,
                                ),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
