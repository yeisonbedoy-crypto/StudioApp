package com.yeison.studioapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Celda de la rejilla de métricas del detalle (mockup 02):
 * etiqueta pequeña en gris y valor grande, con color opcional
 * (rojo "Sin respuesta", ámbar "9 días"...).
 * `nota` (Sprint 11): línea pequeña opcional bajo el valor, p. ej. "según 12 comprobaciones".
 */
@Composable
fun MetricaCard(
    etiqueta: String,
    valor: String,
    modifier: Modifier = Modifier,
    colorValor: Color = Color.Unspecified,
    nota: String? = null
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        // Sprint 12: sin borde; el valor usa la fuente de cifras del tema (Outfit) en vez de monoespaciada.
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineSmall,
                color = if (colorValor == Color.Unspecified) MaterialTheme.colorScheme.onSurface else colorValor
            )
            if (nota != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = nota,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
