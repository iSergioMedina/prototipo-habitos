package com.sergio.prototipohabitos.ui.habitos

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.sergio.prototipohabitos.data.Habito
import com.sergio.prototipohabitos.domain.HabitoValidator
import com.sergio.prototipohabitos.ui.components.TarjetaHabito
import com.sergio.prototipohabitos.ui.components.TituloSeccion
import com.sergio.prototipohabitos.ui.theme.Borde
import com.sergio.prototipohabitos.ui.theme.Verde

private val iconos = listOf("💪", "🏋️", "🏃", "🚴", "🏊", "⚽", "🥊", "💧", "😴", "📚", "🧘", "🍔")

private val sugerencias = listOf(
    Habito(nombre = "Beber agua", icono = "💧", tipo = "Construir", categoria = "Salud"),
    Habito(nombre = "Dormir 8 horas", icono = "😴", tipo = "Construir", categoria = "Salud"),
    Habito(nombre = "Leer 20 min", icono = "📚", tipo = "Construir", categoria = "Mente"),
    Habito(nombre = "No comida chatarra", icono = "🍔", tipo = "Eliminar", categoria = "Salud"),
    Habito(nombre = "Detox de redes", icono = "📵", tipo = "Eliminar", categoria = "Mente"),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitoFormSheet(
    habito: Habito,
    errorNombre: String?,
    errorGuardado: String?,
    guardando: Boolean,
    alCambiar: (Habito) -> Unit,
    alGuardar: () -> Unit,
    alCerrar: () -> Unit,
) {
    val esNuevo = habito.id.isEmpty()

    ModalBottomSheet(
        onDismissRequest = alCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                if (esNuevo) "Nuevo hábito" else "Editar hábito",
                style = MaterialTheme.typography.titleLarge,
            )
            TarjetaHabito(habito.copy(nombre = habito.nombre.ifBlank { "Nombre del hábito" }))

            TituloSeccion("Sugerencias")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sugerencias.forEach { sugerencia ->
                    SuggestionChip(
                        shape = CircleShape,
                        onClick = {
                            alCambiar(
                                habito.copy(
                                    nombre = sugerencia.nombre,
                                    icono = sugerencia.icono,
                                    tipo = sugerencia.tipo,
                                    categoria = sugerencia.categoria,
                                ),
                            )
                        },
                        label = { Text("${sugerencia.icono} ${sugerencia.nombre}") },
                    )
                }
            }

            TituloSeccion("Nombre")
            val excedido = habito.nombre.trim().length > HabitoValidator.LARGO_MAXIMO
            OutlinedTextField(
                value = habito.nombre,
                // Se permite pasar de 40 para mostrar el error, con un tope para pegados enormes.
                onValueChange = { alCambiar(habito.copy(nombre = it.take(80))) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ej. Beber agua") },
                singleLine = true,
                isError = errorNombre != null || excedido,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                supportingText = {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(errorNombre.orEmpty(), Modifier.weight(1f))
                        Text("${habito.nombre.length}/${HabitoValidator.LARGO_MAXIMO}")
                    }
                },
            )

            TituloSeccion("Tipo de hábito")
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                HabitoValidator.TIPOS.forEachIndexed { indice, tipo ->
                    SegmentedButton(
                        selected = habito.tipo == tipo,
                        onClick = { alCambiar(habito.copy(tipo = tipo)) },
                        shape = SegmentedButtonDefaults.itemShape(indice, HabitoValidator.TIPOS.size),
                        label = { Text(tipo) },
                    )
                }
            }

            TituloSeccion("Ícono")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                iconos.chunked(6).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        fila.forEach { icono ->
                            val elegido = habito.icono == icono
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .border(2.dp, if (elegido) Verde else Borde, CircleShape)
                                    .selectable(elegido, role = Role.RadioButton) {
                                        alCambiar(habito.copy(icono = icono))
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(icono, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
            }

            TituloSeccion("Categoría")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitoValidator.CATEGORIAS.forEach { categoria ->
                    FilterChip(
                        selected = habito.categoria == categoria,
                        onClick = { alCambiar(habito.copy(categoria = categoria)) },
                        label = { Text(categoria) },
                        shape = CircleShape,
                    )
                }
            }

            if (errorGuardado != null) {
                Text(errorGuardado, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = alGuardar,
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text(
                    if (esNuevo) "CREAR HÁBITO" else "GUARDAR CAMBIOS",
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
