package com.yeison.studioapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/*
 * Sprint 12 · Gráficos pequeños dibujados con Canvas (sin librerías de gráficas).
 * Todos son decorativos para TalkBack: el mismo dato siempre aparece también como texto
 * al lado (criterio "no transmitir información solo con color o forma").
 */

/**
 * Arco semicircular de progreso (el "80 %" de ref1). [fraccion] entre 0 y 1.
 */
@Composable
fun ArcoProgreso(
    fraccion: Float,
    color: Color,
    colorPista: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val grosor = size.minDimension * 0.16f
        val lado = minOf(size.width, size.height * 2) - grosor
        val esquina = Offset((size.width - lado) / 2, grosor / 2)
        val caja = Size(lado, lado)
        drawArc(colorPista, 180f, 180f, false, esquina, caja, style = Stroke(grosor, cap = StrokeCap.Round))
        drawArc(
            color, 180f, 180f * fraccion.coerceIn(0f, 1f), false, esquina, caja,
            style = Stroke(grosor, cap = StrokeCap.Round)
        )
    }
}

/** Anillo de progreso completo (el de "Calories" de ref2). */
@Composable
fun AnilloProgreso(
    fraccion: Float,
    color: Color,
    colorPista: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val grosor = size.minDimension * 0.14f
        val lado = size.minDimension - grosor
        val esquina = Offset((size.width - lado) / 2, (size.height - lado) / 2)
        drawArc(colorPista, 0f, 360f, false, esquina, Size(lado, lado), style = Stroke(grosor))
        drawArc(
            color, -90f, 360f * fraccion.coerceIn(0f, 1f), false, esquina, Size(lado, lado),
            style = Stroke(grosor, cap = StrokeCap.Round)
        )
    }
}

/** Barras verticales, una por valor (las de "Sleep" de ref2): aquí, los ms de cada sitio. */
@Composable
fun BarrasMini(
    valores: List<Int>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        if (valores.isEmpty()) return@Canvas
        val maximo = valores.max().coerceAtLeast(1)
        val hueco = size.width / valores.size
        val ancho = (hueco * 0.45f).coerceAtMost(10.dp.toPx())
        valores.forEachIndexed { i, v ->
            val alto = (size.height * v / maximo).coerceAtLeast(ancho)
            drawRoundRect(
                color = color,
                topLeft = Offset(hueco * i + (hueco - ancho) / 2, size.height - alto),
                size = Size(ancho, alto),
                cornerRadius = CornerRadius(ancho / 2)
            )
        }
    }
}

/**
 * Gráfica de área de una serie (la de "Heart rate" de ref2): línea suave, relleno degradado
 * y la última medición marcada con un punto y una barra vertical.
 *
 * @param valores serie en orden temporal; null = sin respuesta (se dibuja como hueco en la base).
 */
@Composable
fun GraficaArea(
    valores: List<Int?>,
    colorLinea: Color,
    colorMarca: Color,
    colorFondoPunto: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.fillMaxWidth().height(160.dp)) {
        val puntos = valores.map { it ?: 0 }
        if (puntos.isEmpty()) return@Canvas
        val maximo = (puntos.max() * 1.15f).coerceAtLeast(1f)
        val margen = 8.dp.toPx()
        val alto = size.height - margen * 2
        // Margen lateral para que el punto de la última comprobación no se corte en el borde.
        val lateral = 10.dp.toPx()
        val ancho = size.width - lateral * 2
        fun x(i: Int) = if (puntos.size == 1) size.width / 2 else lateral + ancho * i / (puntos.size - 1)
        fun y(v: Int) = margen + alto - alto * v / maximo

        // Curva suave: segmentos cúbicos con los puntos de control a mitad de camino.
        val linea = Path().apply {
            moveTo(x(0), y(puntos[0]))
            for (i in 1 until puntos.size) {
                val xm = (x(i - 1) + x(i)) / 2
                cubicTo(xm, y(puntos[i - 1]), xm, y(puntos[i]), x(i), y(puntos[i]))
            }
        }
        val area = Path().apply {
            addPath(linea)
            lineTo(x(puntos.lastIndex), size.height)
            lineTo(x(0), size.height)
            close()
        }
        drawPath(area, Brush.verticalGradient(listOf(colorLinea.copy(alpha = 0.22f), Color.Transparent)))
        drawPath(linea, colorLinea, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))

        // Marca de la última comprobación.
        val ux = x(puntos.lastIndex)
        val uy = y(puntos.last())
        val anchoBarra = 10.dp.toPx()
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(colorMarca, colorMarca.copy(alpha = 0f)), startY = uy, endY = size.height),
            topLeft = Offset(ux - anchoBarra / 2, uy),
            size = Size(anchoBarra, size.height - uy),
            cornerRadius = CornerRadius(anchoBarra / 2)
        )
        drawCircle(colorFondoPunto, 7.dp.toPx(), Offset(ux, uy))
        drawCircle(colorLinea, 7.dp.toPx(), Offset(ux, uy), style = Stroke(2.5.dp.toPx()))
    }
}
