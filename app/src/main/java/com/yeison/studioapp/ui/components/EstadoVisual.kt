package com.yeison.studioapp.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.ui.theme.AmbarSuave
import com.yeison.studioapp.ui.theme.EstadoAmbar
import com.yeison.studioapp.ui.theme.EstadoGris
import com.yeison.studioapp.ui.theme.EstadoRojo
import com.yeison.studioapp.ui.theme.EstadoVerde
import com.yeison.studioapp.ui.theme.GrisSuave
import com.yeison.studioapp.ui.theme.RojoSuave
import com.yeison.studioapp.ui.theme.VerdeSuave

/** Color del semáforo para cada estado. */
fun colorEstado(estado: EstadoSitio): Color = when (estado) {
    EstadoSitio.OK -> EstadoVerde
    EstadoSitio.LENTO -> EstadoAmbar
    EstadoSitio.CAIDO -> EstadoRojo
    EstadoSitio.DESCONOCIDO -> EstadoGris
}

/** Fondo suave a juego con el color del estado (etiquetas tipo "Caída"). */
fun fondoEstado(estado: EstadoSitio): Color = when (estado) {
    EstadoSitio.OK -> VerdeSuave
    EstadoSitio.LENTO -> AmbarSuave
    EstadoSitio.CAIDO -> RojoSuave
    EstadoSitio.DESCONOCIDO -> GrisSuave
}

/** Texto del estado (en strings.xml). */
@StringRes
fun textoEstado(estado: EstadoSitio): Int = when (estado) {
    EstadoSitio.OK -> R.string.estado_ok
    EstadoSitio.LENTO -> R.string.estado_lento
    EstadoSitio.CAIDO -> R.string.estado_caido
    EstadoSitio.DESCONOCIDO -> R.string.estado_desconocido
}

/**
 * Punto de color del semáforo. No muestra texto, pero lo anuncia a TalkBack
 * ("Estado: Caída"), para que la información no dependa solo del color (UT1).
 */
@Composable
fun PuntoEstado(estado: EstadoSitio, tamano: Dp = 10.dp) {
    val descripcion = stringResource(R.string.cd_estado, stringResource(textoEstado(estado)))
    Box(
        Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(colorEstado(estado))
            .semantics { contentDescription = descripcion }
    )
}

/** Etiqueta con fondo suave y texto del estado, como la "Caída" del mockup 02. */
@Composable
fun EtiquetaEstado(estado: EstadoSitio) {
    Text(
        text = stringResource(textoEstado(estado)),
        color = colorEstado(estado),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(fondoEstado(estado))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/** Chip de resumen con fondo suave ("4 OK", "1 caída", "1 aviso SSL"). */
@Composable
fun ChipResumen(texto: String, colorTexto: Color, colorFondo: Color) {
    Text(
        text = texto,
        color = colorTexto,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colorFondo)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}
