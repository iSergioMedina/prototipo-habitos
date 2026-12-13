package com.sergio.prototipohabitos.ui.habitos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sergio.prototipohabitos.ui.components.AccionesHabito
import com.sergio.prototipohabitos.ui.components.AnilloProgreso
import com.sergio.prototipohabitos.ui.components.Tarjeta
import com.sergio.prototipohabitos.ui.components.TarjetaHabito
import com.sergio.prototipohabitos.ui.components.TituloSeccion
import com.sergio.prototipohabitos.ui.components.fechaDeHoy

@Composable
fun HabitosScreen(viewModel: HabitosViewModel = viewModel()) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }

    LaunchedEffect(estado.error) {
        val mensaje = estado.error ?: return@LaunchedEffect
        val resultado = avisos.showSnackbar(
            message = mensaje,
            actionLabel = "Reintentar",
            withDismissAction = true,
            duration = SnackbarDuration.Indefinite,
        )
        if (resultado == SnackbarResult.ActionPerformed) {
            viewModel.onReintentar()
        } else {
            viewModel.onDescartarError()
        }
    }

    Scaffold(
        // Los márgenes del sistema ya los aplica el Scaffold de PrototipoApp.
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(avisos) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::onNuevo,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Nuevo hábito")
            }
        },
    ) { margenes ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(margenes),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Text("Hábitos", style = MaterialTheme.typography.headlineLarge)
                    Text(fechaDeHoy(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (estado.cargando) {
                item {
                    Box(Modifier.fillParentMaxHeight(0.7f).fillMaxWidth(), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (!estado.datosCargados) {
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No se pudieron cargar tus hábitos.")
                        TextButton(onClick = viewModel::onReintentar) { Text("Reintentar") }
                    }
                }
            } else if (estado.habitos.isEmpty()) {
                item {
                    Box(Modifier.fillParentMaxHeight(0.7f).fillMaxWidth(), Alignment.Center) {
                        Text(
                            "Aún no tienes hábitos. Toca + para crear el primero.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                item { Resumen(estado.completados, estado.habitos.size) }
                item {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        TituloSeccion("Misiones de hoy")
                        TituloSeccion(estado.habitos.size.toString())
                    }
                }
                items(estado.habitos, key = { it.id }) { habito ->
                    TarjetaHabito(
                        habito = habito,
                        modifier = Modifier.animateItem(),
                        acciones = AccionesHabito(
                            alEditar = { viewModel.onEditar(habito) },
                            alBorrar = { viewModel.onBorrar(habito) },
                            alAlternar = { viewModel.onAlternarCompletado(habito) },
                        ),
                    )
                }
            }
        }
    }

    estado.habitoEnEdicion?.let { habito ->
        HabitoFormSheet(
            habito = habito,
            errorNombre = estado.errorNombre,
            errorGuardado = estado.errorGuardado,
            guardando = estado.guardando,
            alCambiar = viewModel::onCambiarFormulario,
            alGuardar = viewModel::onGuardar,
            alCerrar = viewModel::onCerrarFormulario,
        )
    }

    if (estado.habitoPorBorrar != null) {
        AlertDialog(
            onDismissRequest = viewModel::onCancelarBorrado,
            title = { Text("¿Borrar este hábito?") },
            text = { Text("Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = viewModel::onConfirmarBorrado) {
                    Text("Borrar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onCancelarBorrado) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun Resumen(completados: Int, total: Int) {
    val progreso = completados.toFloat() / total
    Tarjeta {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            AnilloProgreso(progreso, tamano = 104.dp) {
                Text("${completados * 100 / total}%", style = MaterialTheme.typography.titleLarge)
            }
            Column {
                Text("$completados de $total", style = MaterialTheme.typography.headlineMedium)
                if (completados == total) {
                    Text(
                        "VICTORIA DEL DÍA",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    val faltan = total - completados
                    Text(
                        if (faltan == 1) "Te falta 1" else "Te faltan $faltan",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
