package com.sergio.prototipohabitos.ui.components

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val espanol = Locale.forLanguageTag("es-MX")

/** Fecha del día, por ejemplo "Domingo 13 de diciembre". */
fun fechaDeHoy(fecha: Date = Date()): String =
    SimpleDateFormat("EEEE d 'de' MMMM", espanol).format(fecha)
        .replace(",", "")
        .replaceFirstChar { it.titlecase(espanol) }

data class DiaSemana(val inicial: String, val numero: Int, val esHoy: Boolean)

/** Los siete días (lunes a domingo) de la semana actual. */
fun semanaActual(): List<DiaSemana> {
    val hoy = Calendar.getInstance()
    val dia = (hoy.clone() as Calendar).apply {
        add(Calendar.DAY_OF_MONTH, -((get(Calendar.DAY_OF_WEEK) + 5) % 7))
    }
    return listOf("L", "M", "M", "J", "V", "S", "D").map { inicial ->
        DiaSemana(
            inicial = inicial,
            numero = dia.get(Calendar.DAY_OF_MONTH),
            esHoy = dia.get(Calendar.DAY_OF_YEAR) == hoy.get(Calendar.DAY_OF_YEAR),
        ).also { dia.add(Calendar.DAY_OF_MONTH, 1) }
    }
}
