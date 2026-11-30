package com.yeison.studioapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.yeison.studioapp.ui.theme.StudioTema

/**
 * Caja ámbar de aviso, como la de los mockups 02 y 05
 * ("Sin conexión. Mostramos la última copia guardada…").
 */
@Composable
fun BannerAviso(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyMedium,
        color = StudioTema.estados.lento.texto,
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(StudioTema.estados.lento.fondo)
            .padding(16.dp)
    )
}
