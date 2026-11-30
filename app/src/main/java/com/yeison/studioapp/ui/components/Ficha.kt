package com.yeison.studioapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.LocalContentColor

/**
 * Botón redondo sobre el fondo, como los de búsqueda y notificaciones de ref2.
 * 48 dp: tamaño táctil mínimo recomendado por Material.
 */
@Composable
fun BotonCircular(
    icono: ImageVector,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface, modifier = modifier.size(48.dp)) {
        IconButton(onClick = onClick, enabled = enabled) {
            Icon(icono, contentDescription = descripcion)
        }
    }
}

/**
 * Ficha del resumen del Panel (rejilla 2×2 de ref2): icono en un círculo, título,
 * un gráfico pequeño y la cifra grande. TalkBack la lee entera de una vez (mergeDescendants).
 *
 * @param destacada true → rellena de salvia (primary); false → superficie blanca.
 */
@Composable
fun FichaResumen(
    icono: ImageVector,
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier,
    unidad: String? = null,
    destacada: Boolean = false,
    grafico: @Composable ColumnScope.(Color) -> Unit = {}
) {
    val fondo = if (destacada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val texto = if (destacada) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Surface(
        shape = MaterialTheme.shapes.large,
        color = fondo,
        contentColor = texto,
        modifier = modifier.semantics(mergeDescendants = true) {}
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(32.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (destacada) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)
                        else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(32.dp)
                    ) {}
                    Icon(
                        icono, contentDescription = null, modifier = Modifier.size(18.dp),
                        tint = if (destacada) texto else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    titulo, style = MaterialTheme.typography.labelLarge,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
            }
            CompositionLocalProvider(LocalContentColor provides texto) {
                grafico(texto)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(valor, style = MaterialTheme.typography.headlineMedium, maxLines = 1)
                if (unidad != null) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        unidad, style = MaterialTheme.typography.bodySmall,
                        color = texto, modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }
        }
    }
}
