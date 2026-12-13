package com.sergio.prototipohabitos.domain

/** Validación pura en el cliente; refleja las reglas de firestore.rules. */
object HabitoValidator {
    const val LARGO_MAXIMO = 40
    val TIPOS = listOf("Construir", "Eliminar")
    val CATEGORIAS = listOf("Salud", "Fitness", "Mente", "Trabajo", "Social")

    /** Devuelve el mensaje de error, o null si los datos son válidos. */
    fun validar(nombre: String, tipo: String, categoria: String): String? {
        val limpio = nombre.trim()
        return when {
            limpio.isEmpty() -> "Escribe un nombre para el hábito."
            limpio.length > LARGO_MAXIMO -> "El nombre admite máximo $LARGO_MAXIMO caracteres."
            tipo !in TIPOS -> "Elige un tipo de hábito válido."
            categoria !in CATEGORIAS -> "Elige una categoría válida."
            else -> null
        }
    }
}
