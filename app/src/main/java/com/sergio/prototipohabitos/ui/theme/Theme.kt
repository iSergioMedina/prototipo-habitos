package com.sergio.prototipohabitos.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val Colores = darkColorScheme(
    primary = Verde,
    onPrimary = Fondo,
    primaryContainer = VerdeOscuro,
    onPrimaryContainer = Verde,
    secondaryContainer = VerdeOscuro,
    onSecondaryContainer = Verde,
    background = Fondo,
    onBackground = TextoPrincipal,
    surface = Superficie,
    onSurface = TextoPrincipal,
    surfaceVariant = SuperficieAlta,
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLowest = Fondo,
    surfaceContainerLow = Superficie,
    surfaceContainer = Superficie,
    surfaceContainerHigh = SuperficieAlta,
    surfaceContainerHighest = SuperficieAlta,
    outline = Borde,
    outlineVariant = Borde,
    error = Rojo,
    onError = TextoPrincipal,
)

private val Formas = Shapes(
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Tema único (oscuro) de la aplicación. */
@Composable
fun PrototipoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colores,
        typography = Tipografia,
        shapes = Formas,
        content = content,
    )
}
