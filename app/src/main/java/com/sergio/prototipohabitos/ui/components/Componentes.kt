package com.sergio.prototipohabitos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sergio.prototipohabitos.ui.theme.Borde

@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Borde),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = contenido,
        )
    }
}

/** Etiqueta pequeña totalmente redondeada. */
@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = color.copy(alpha = 0.14f),
    ) {
        Text(
            text = texto,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun TituloSeccion(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/** Anillo de progreso; [progreso] va de 0 a 1. */
@Composable
fun AnilloProgreso(
    progreso: Float,
    modifier: Modifier = Modifier,
    tamano: Dp = 120.dp,
    grosor: Dp = 12.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier.size(tamano), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val trazo = grosor.toPx()
            val esquina = Offset(trazo / 2, trazo / 2)
            val lado = Size(size.width - trazo, size.height - trazo)
            drawArc(Borde, 0f, 360f, false, esquina, lado, style = Stroke(trazo))
            drawArc(
                color, -90f, 360f * progreso.coerceIn(0f, 1f), false, esquina, lado,
                style = Stroke(trazo, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, content = contenido)
    }
}

@Composable
fun BarraMacro(nombre: String, actual: Int, meta: Int, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(nombre, style = MaterialTheme.typography.labelSmall, color = color)
            Text("$actual/$meta g", style = MaterialTheme.typography.labelSmall)
        }
        LinearProgressIndicator(
            progress = { actual.toFloat() / meta },
            modifier = Modifier.fillMaxWidth(),
            color = color,
            trackColor = Borde,
            drawStopIndicator = {},
        )
    }
}

/** Contenedor con desplazamiento para las maquetas, con su chip de aviso arriba a la derecha. */
@Composable
fun PantallaDemo(
    titulo: String,
    subtitulo: String? = null,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PaddingValues(horizontal = 16.dp, vertical = 12.dp)),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.fillMaxWidth()) {
            ChipDemostracion(Modifier.align(Alignment.End))
            Text(titulo, style = MaterialTheme.typography.headlineLarge)
            if (subtitulo != null) {
                Text(subtitulo, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        contenido()
    }
}

@Composable
fun ChipDemostracion(modifier: Modifier = Modifier) {
    Etiqueta("Vista de demostración", modifier = modifier, color = Color(0xFFF59E0B))
}
