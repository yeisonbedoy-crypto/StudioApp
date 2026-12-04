package com.yeison.studioapp.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.ui.theme.StudioTema
import com.yeison.studioapp.ui.theme.StudioAppTheme
import com.yeison.studioapp.util.Formatos
import java.time.LocalDate

/**
 * Tarjeta de un sitio en el Panel (mockup 01):
 * icono · nombre · subtítulo (caída / caducidad / SSL y deploy) · ms a la derecha.
 *
 * Sprint 15: el icono es el favicon de la web, con el punto del semáforo en su esquina. Si la web aún
 * no tiene favicon guardado (o no publica ninguno), se ve el círculo con el punto de siempre.
 *
 * Debajo, una fila de acciones que el mockup no tenía y que pide la rúbrica:
 * Checkbox "Monitorizado" (UPDATE), favorito (UPDATE) y borrar (DELETE).
 */
@Composable
fun SitioCard(
    sitio: SitioEntity,
    onClick: () -> Unit,
    onMonitorizadoChange: () -> Unit,
    onFavoritoClick: () -> Unit,
    onBorrarClick: () -> Unit,
    modifier: Modifier = Modifier,
    favicon: ByteArray? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        // Sprint 12: sin borde y con las esquinas del tema (20 dp); la separación la da el fondo cálido.
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconoSitio(sitio.estado, favicon)
            Spacer(Modifier.width(14.dp))
            // weight(1f): la columna ocupa el espacio libre sin ancho fijo; los ms quedan a la derecha.
            Column(Modifier.weight(1f)) {
                Text(
                    text = sitio.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitulo(sitio),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            TiempoRespuesta(sitio)
        }

        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)

        Row(
            modifier = Modifier.padding(start = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Checkbox(checked = sitio.monitorizado, onCheckedChange = { onMonitorizadoChange() })
            Text(
                text = stringResource(R.string.label_monitorizado),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onFavoritoClick) {
                Icon(
                    imageVector = if (sitio.favorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(
                        if (sitio.favorito) R.string.cd_quitar_favorito else R.string.cd_favorito
                    ),
                    tint = if (sitio.favorito) StudioTema.estados.caido.texto else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onBorrarClick) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.cd_borrar),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Favicon dentro de un círculo neutro y el punto del semáforo en la esquina inferior derecha, con un
 * borde del color de la tarjeta para que se distinga encima del icono. El estado se sigue viendo de un
 * vistazo y TalkBack lo sigue leyendo (lo anuncia [PuntoEstado]).
 *
 * `remember(favicon)`: el PNG solo se decodifica cuando cambian los bytes, no en cada recomposición.
 */
@Composable
private fun IconoSitio(estado: EstadoSitio, favicon: ByteArray?) {
    val imagen = remember(favicon) {
        favicon?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    if (imagen == null) {
        // Sin favicon: el círculo con el fondo suave del estado y el punto dentro (como los iconos de ref2).
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(44.dp).clip(CircleShape).background(fondoEstado(estado))
        ) {
            PuntoEstado(estado, tamano = 12.dp)
        }
        return
    }
    Box(Modifier.size(44.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Image(
                bitmap = imagen,
                contentDescription = null,   // decorativo: el nombre de la web ya está al lado
                modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp))
            )
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                .padding(2.dp)
        ) {
            PuntoEstado(estado, tamano = 12.dp)
        }
    }
}

/** "184 ms" en negro, en ámbar si va lento, o "—" en rojo si está caído / sin dato. */
@Composable
private fun TiempoRespuesta(sitio: SitioEntity) {
    val ms = sitio.tiempoRespuestaMs
    val (texto, color) = when {
        sitio.estado == EstadoSitio.CAIDO || ms == null ->
            stringResource(R.string.sin_dato) to (if (sitio.estado == EstadoSitio.CAIDO) StudioTema.estados.caido.texto else Color.Unspecified)
        sitio.estado == EstadoSitio.LENTO -> stringResource(R.string.formato_ms, ms) to StudioTema.estados.lento.texto
        else -> stringResource(R.string.formato_ms, ms) to Color.Unspecified
    }
    Text(texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
}

/**
 * Subtítulo según la prioridad del mockup:
 *  1. Caído → "Sin respuesta desde 14:02"
 *  2. SSL o dominio a punto de caducar → "SSL caduca en 9 días"
 *  3. Normal → "SSL 210 días · deploy v2.3.0"
 */
@Composable
private fun subtitulo(sitio: SitioEntity): String {
    val hoy = LocalDate.now()
    val ssl = sitio.sslCaducaEpochDay?.let { Formatos.diasHasta(it, hoy) }
    val dominio = sitio.dominioCaducaEpochDay?.let { Formatos.diasHasta(it, hoy) }
    val aviso = Formatos.DIAS_AVISO_CADUCIDAD
    return when {
        sitio.estado == EstadoSitio.CAIDO && sitio.ultimaComprobacion != null ->
            stringResource(R.string.tarjeta_sin_respuesta, Formatos.hora(sitio.ultimaComprobacion))
        ssl != null && ssl < 0 -> stringResource(R.string.tarjeta_ssl_caducado)
        ssl != null && ssl <= aviso -> pluralStringResource(R.plurals.tarjeta_ssl_caduca, ssl, ssl)
        dominio != null && dominio <= aviso -> pluralStringResource(R.plurals.tarjeta_dominio_caduca, dominio, dominio)
        sitio.estado == EstadoSitio.DESCONOCIDO -> stringResource(R.string.tarjeta_sin_comprobar)
        else -> listOfNotNull(
            ssl?.let { pluralStringResource(R.plurals.tarjeta_ssl_dias, it, it) },
            sitio.ultimoDeploy.takeIf { it.isNotBlank() }?.let { stringResource(R.string.tarjeta_deploy, it) }
        ).joinToString(stringResource(R.string.separador_punto))
    }
}

@Preview(showBackground = true)
@Composable
private fun SitioCardPreview() {
    val hoy = LocalDate.now()
    StudioAppTheme {
        SitioCard(
            sitio = SitioEntity(
                id = 1, nombre = "tienda-ana.es", url = "https://tienda-ana.es",
                estado = EstadoSitio.OK, tiempoRespuestaMs = 184,
                sslCaducaEpochDay = hoy.plusDays(210).toEpochDay(), ultimoDeploy = "v2.3.0"
            ),
            onClick = {}, onMonitorizadoChange = {}, onFavoritoClick = {}, onBorrarClick = {}
        )
    }
}
