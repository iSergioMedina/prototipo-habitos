package com.sergio.prototipohabitos.ui.habitos

import com.sergio.prototipohabitos.data.Habito

data class HabitosUiState(
    val cargando: Boolean = true,
    /** true cuando ya se recibió la lista al menos una vez. */
    val datosCargados: Boolean = false,
    val habitos: List<Habito> = emptyList(),
    val error: String? = null,
    /** null = formulario cerrado; con id vacío = hábito nuevo. */
    val habitoEnEdicion: Habito? = null,
    val habitoPorBorrar: Habito? = null,
    val errorNombre: String? = null,
    val errorGuardado: String? = null,
    val guardando: Boolean = false,
) {
    val completados: Int get() = habitos.count { it.completadoHoy }
}
