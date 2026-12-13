package com.sergio.prototipohabitos.ui.hoy

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sergio.prototipohabitos.ui.components.AnilloProgreso
import com.sergio.prototipohabitos.ui.components.BarraMacro
import com.sergio.prototipohabitos.ui.components.PantallaDemo
import com.sergio.prototipohabitos.ui.components.Tarjeta
import com.sergio.prototipohabitos.ui.components.TituloSeccion
import com.sergio.prototipohabitos.ui.components.fechaDeHoy
import com.sergio.prototipohabitos.ui.theme.Amarillo
import com.sergio.prototipohabitos.ui.theme.Azul
import com.sergio.prototipohabitos.ui.theme.Borde
import com.sergio.prototipohabitos.ui.theme.Rojo
import com.sergio.prototipohabitos.ui.theme.Verde

/** Maqueta con datos estáticos: no tiene lógica ni acceso a red. */
@Composable
fun HoyScreen() {
    PantallaDemo(titulo = "Hoy", subtitulo = fechaDeHoy()) {
        Tarjeta {
            AnilloProgreso(
                progreso = (2482 - 1867) / 2482f,
                tamano = 180.dp,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text("1,867", style = MaterialTheme.typography.headlineLarge)
                TituloSeccion("Restantes")
                Text(
                    "de 2,482 kcal",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            BarraMacro("PROT", 36, 184, Verde)
            BarraMacro("CARB", 57, 281, Amarillo)
            BarraMacro("GRAS", 27, 69, Rojo)
        }

        TituloSeccion("Comidas")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Comida("🍳", "Desayuno", "615 kcal ✓")
            Comida("🍎", "Snack 1", "0/248 kcal")
            Comida("🍲", "Comida", "0 kcal")
        }

        Tarjeta {
            Text("💧 Agua", style = MaterialTheme.typography.titleMedium, color = Azul)
            Text("1.2 L / 2.5 L (48 %)")
            LinearProgressIndicator(
                progress = { 0.48f },
                modifier = Modifier.fillMaxWidth(),
                color = Azul,
                trackColor = Borde,
                drawStopIndicator = {},
            )
        }

        Tarjeta {
            Text("Entrenamiento", style = MaterialTheme.typography.titleMedium)
            Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("EMPEZAR", fontWeight = FontWeight.ExtraBold)
                    Text(
                        "Lunes: Pecho + Tríceps · 8 ej · ~78 min",
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun Comida(emoji: String, nombre: String, detalle: String) {
    Tarjeta(Modifier.width(150.dp)) {
        Text(emoji, style = MaterialTheme.typography.headlineMedium)
        Text(nombre, style = MaterialTheme.typography.titleMedium)
        Text(detalle, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
