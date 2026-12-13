package com.sergio.prototipohabitos.ui.entrenamiento

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sergio.prototipohabitos.ui.components.PantallaDemo
import com.sergio.prototipohabitos.ui.components.Tarjeta
import com.sergio.prototipohabitos.ui.components.TituloSeccion
import com.sergio.prototipohabitos.ui.theme.Verde

private val rutinas = listOf(
    "Lunes: Pecho + Tríceps + Hombro" to "8 ejercicios · 25 sets",
    "Martes: Espalda + Bíceps" to null,
    "Miércoles: Pierna" to null,
    "Jueves: Hombro + Brazo" to null,
    "Viernes: Full body" to null,
)

/** Maqueta con datos estáticos: no tiene lógica ni acceso a red. */
@Composable
fun EntrenamientoScreen() {
    PantallaDemo(titulo = "Entrenamiento") {
        TituloSeccion("Rutinas")
        rutinas.forEach { (nombre, detalle) ->
            Tarjeta {
                Text(nombre, style = MaterialTheme.typography.titleMedium)
                if (detalle != null) {
                    Text(detalle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Tarjeta {
            Text("Estadísticas", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Dato("13", "semanas consecutivas")
                Dato("109", "sets")
                Dato("5h 59m", "tiempo")
            }
        }

        Tarjeta {
            Text("✨ Programa de entrenamiento con IA", style = MaterialTheme.typography.titleMedium)
            Text(
                "Un plan de entrenamiento adaptado a tus objetivos.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Dato(valor: String, descripcion: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, style = MaterialTheme.typography.titleLarge, color = Verde)
        Text(
            descripcion,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
