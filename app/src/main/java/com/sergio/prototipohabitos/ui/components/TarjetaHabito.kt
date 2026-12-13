package com.sergio.prototipohabitos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sergio.prototipohabitos.data.Habito
import com.sergio.prototipohabitos.ui.theme.Ambar
import com.sergio.prototipohabitos.ui.theme.Borde
import com.sergio.prototipohabitos.ui.theme.Rojo
import com.sergio.prototipohabitos.ui.theme.Verde

/** Acciones de una tarjeta. La vista previa del formulario no pasa ninguna. */
data class AccionesHabito(
    val alEditar: () -> Unit,
    val alBorrar: () -> Unit,
    val alAlternar: () -> Unit,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TarjetaHabito(habito: Habito, modifier: Modifier = Modifier, acciones: AccionesHabito? = null) {
    val evitar = habito.tipo == "Eliminar"
    val color = if (evitar) Rojo else Verde

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .then(if (acciones != null) Modifier.clickable(onClick = acciones.alEditar) else Modifier),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Borde),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(52.dp).border(2.dp, color, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(habito.icono, style = MaterialTheme.typography.headlineSmall)
            }

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    habito.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Etiqueta(habito.categoria)
                    if (evitar) Etiqueta("EVITAR", color = Rojo)
                    Etiqueta("🔥 ${habito.racha}d", color = Ambar)
                }
            }

            BotonCompletar(habito.completadoHoy, color, acciones?.alAlternar)
            if (acciones != null) MenuHabito(acciones)
        }
    }
}

@Composable
private fun BotonCompletar(completado: Boolean, color: Color, alAlternar: (() -> Unit)?) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .then(
                if (alAlternar != null) {
                    Modifier.toggleable(completado, role = Role.Checkbox) { alAlternar() }
                } else {
                    Modifier
                },
            )
            .semantics { contentDescription = "Completado hoy" },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = if (completado) color else Color.Transparent,
            border = BorderStroke(2.dp, color),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = if (completado) Color.Black else color.copy(alpha = 0.4f),
                )
            }
        }
    }
}

@Composable
private fun MenuHabito(acciones: AccionesHabito) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { abierto = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "Más opciones")
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            DropdownMenuItem(
                text = { Text("Editar") },
                onClick = {
                    abierto = false
                    acciones.alEditar()
                },
            )
            DropdownMenuItem(
                text = { Text("Borrar", color = Rojo) },
                onClick = {
                    abierto = false
                    acciones.alBorrar()
                },
            )
        }
    }
}
