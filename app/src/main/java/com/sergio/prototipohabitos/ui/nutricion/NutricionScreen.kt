package com.sergio.prototipohabitos.ui.nutricion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sergio.prototipohabitos.ui.components.AnilloProgreso
import com.sergio.prototipohabitos.ui.components.BarraMacro
import com.sergio.prototipohabitos.ui.components.PantallaDemo
import com.sergio.prototipohabitos.ui.components.Tarjeta
import com.sergio.prototipohabitos.ui.components.TituloSeccion
import com.sergio.prototipohabitos.ui.components.semanaActual
import com.sergio.prototipohabitos.ui.theme.Amarillo
import com.sergio.prototipohabitos.ui.theme.Rojo
import com.sergio.prototipohabitos.ui.theme.Verde

/** Maqueta con datos estáticos: no tiene lógica ni acceso a red. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutricionScreen() {
    PantallaDemo(titulo = "Nutrición") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            semanaActual().forEach { dia ->
                Surface(
                    shape = CircleShape,
                    color = if (dia.esHoy) Verde else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (dia.esHoy) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(dia.inicial, style = MaterialTheme.typography.labelSmall)
                        Text(dia.numero.toString(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("ALIMENTACIÓN", "SUPLEMENTOS").forEachIndexed { indice, texto ->
                SegmentedButton(
                    selected = indice == 0,
                    onClick = {},
                    shape = SegmentedButtonDefaults.itemShape(indice, 2),
                    label = { Text(texto) },
                )
            }
        }

        Tarjeta {
            TituloSeccion("Registro del día")
            AnilloProgreso(
                progreso = 615 / 2482f,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text("615", style = MaterialTheme.typography.titleLarge)
                Text("kcal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            BarraMacro("PROT", 36, 184, Verde)
            BarraMacro("CARB", 57, 281, Amarillo)
            BarraMacro("GRAS", 27, 69, Rojo)
        }

        TituloSeccion("Comidas del día")
        Comida("Desayuno", "6:30", "615/595 kcal", "100 %")
        Comida("Snack 1", "10:00", "0/248 kcal", null)
        Comida("Comida", null, "0/794 kcal", null)
    }
}

@Composable
private fun Comida(nombre: String, hora: String?, calorias: String, avance: String?) {
    Tarjeta {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    listOfNotNull(hora, calorias).joinToString(" · "),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (avance != null) Text(avance, color = Verde, fontWeight = FontWeight.Bold)
        }
    }
}
