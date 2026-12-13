package com.sergio.prototipohabitos.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HabitoValidatorTest {

    private fun validar(nombre: String = "Beber agua", tipo: String = "Construir", categoria: String = "Salud") =
        HabitoValidator.validar(nombre, tipo, categoria)

    @Test
    fun `nombre vacio es invalido`() {
        assertEquals("Escribe un nombre para el hábito.", validar(nombre = ""))
    }

    @Test
    fun `nombre con solo espacios es invalido`() {
        assertEquals("Escribe un nombre para el hábito.", validar(nombre = "     "))
    }

    @Test
    fun `nombre de 41 caracteres es invalido`() {
        assertEquals("El nombre admite máximo 40 caracteres.", validar(nombre = "a".repeat(41)))
    }

    @Test
    fun `nombre de 40 caracteres es valido`() {
        assertNull(validar(nombre = "a".repeat(40)))
    }

    @Test
    fun `tipo desconocido es invalido`() {
        assertEquals("Elige un tipo de hábito válido.", validar(tipo = "Otro"))
    }

    @Test
    fun `categoria desconocida es invalida`() {
        assertEquals("Elige una categoría válida.", validar(categoria = "Viajes"))
    }

    @Test
    fun `habito correcto es valido`() {
        assertNull(validar())
    }
}
