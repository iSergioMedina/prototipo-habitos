package com.sergio.prototipohabitos.ui.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergio.prototipohabitos.BuildConfig
import com.sergio.prototipohabitos.ui.components.PantallaDemo
import com.sergio.prototipohabitos.ui.components.Tarjeta

/** Maqueta con datos estáticos: las filas no navegan a ningún lado. */
@Composable
fun PerfilScreen() {
    PantallaDemo(titulo = "Perfil") {
        Surface(
            modifier = Modifier.size(96.dp).align(Alignment.CenterHorizontally),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("SR", style = MaterialTheme.typography.headlineLarge)
            }
        }
        Text(
            "Sergio",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )

        listOf("Medidas corporales", "Estadísticas", "Ajustes", "Acerca de").forEach { opcion ->
            Tarjeta {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(opcion, style = MaterialTheme.typography.titleMedium)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }

        Text(
            "Versión ${BuildConfig.VERSION_NAME}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}
