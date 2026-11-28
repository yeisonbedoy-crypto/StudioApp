package com.yeison.studioapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.ui.components.EtiquetaEstado
import com.yeison.studioapp.ui.components.MetricaCard
import com.yeison.studioapp.ui.components.StudioTopBar
import com.yeison.studioapp.ui.theme.AmbarSuave
import com.yeison.studioapp.ui.theme.TextoAviso
import com.yeison.studioapp.ui.theme.EstadoAmbar
import com.yeison.studioapp.ui.theme.EstadoRojo
import com.yeison.studioapp.util.Formatos
import com.yeison.studioapp.viewmodel.DetalleSitioViewModel
import com.yeison.studioapp.viewmodel.DetalleUiState

/** Por debajo de este ancho, las métricas se apilan en una sola columna (UT1). */
private val ANCHO_DOS_COLUMNAS = 360.dp

/**
 * Detalle de un sitio (mockup 02), con el patrón de la fase 7:
 * - recibe el id por la ruta `detalle/{sitioId}`;
 * - LaunchedEffect(sitioId) lanza la carga en el ViewModel (corrutina + Dispatchers.IO);
 * - pinta Cargando (CircularProgressIndicator) / Error / Éxito según [DetalleUiState].
 */
@Composable
fun DetalleSitioScreen(
    sitioId: Int,
    viewModel: DetalleSitioViewModel,
    onVolver: () -> Unit,
    onEditar: () -> Unit
) {
    // Se ejecuta al entrar en la pantalla (también al volver de Editar) y si cambia sitioId.
    LaunchedEffect(sitioId) { viewModel.cargarDetalle(sitioId) }
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val hayConexion by viewModel.hayConexion.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            StudioTopBar(stringResource(R.string.titulo_detalle), onVolver = onVolver) {
                // Solo se puede editar si el sitio se ha cargado.
                if (estado is DetalleUiState.Exito) {
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_editar))
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = estado) {
                DetalleUiState.Cargando ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                is DetalleUiState.Error ->
                    Text(
                        text = stringResource(s.mensaje),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp)
                    )

                is DetalleUiState.Exito -> ContenidoDetalle(
                    sitio = s.sitio,
                    comprobando = s.comprobando,
                    comprobaciones = s.comprobaciones,
                    hayConexion = hayConexion,
                    onReintentar = viewModel::reintentarComprobacion
                )
            }
        }
    }
}

@Composable
private fun ContenidoDetalle(
    sitio: SitioEntity,
    comprobando: Boolean,
    comprobaciones: Int,
    hayConexion: Boolean,
    onReintentar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Cabecera(sitio)
        RejillaMetricas(sitio, comprobaciones)
        AvisoDatos(sitio, hayConexion)
        // Botón principal del mockup 02. Desactivado sin red o mientras comprueba.
        Button(
            onClick = onReintentar,
            enabled = hayConexion && !comprobando,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (comprobando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.btn_comprobando))
            } else {
                Text(stringResource(R.string.btn_reintentar), fontWeight = FontWeight.Bold)
            }
        }
        Informacion(sitio)
    }
}

/** Nombre grande + subtítulo "Detalle · caída activa" + etiqueta de estado a la derecha. */
@Composable
private fun Cabecera(sitio: SitioEntity) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                text = sitio.nombre,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(
                    when (sitio.estado) {
                        EstadoSitio.OK -> R.string.detalle_sub_ok
                        EstadoSitio.LENTO -> R.string.detalle_sub_lento
                        EstadoSitio.CAIDO -> R.string.detalle_sub_caido
                        EstadoSitio.DESCONOCIDO -> R.string.detalle_sub_desconocido
                    }
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        EtiquetaEstado(sitio.estado)
    }
}

/** Las 6 métricas del mockup. En pantallas estrechas se apilan en una columna. */
@Composable
private fun RejillaMetricas(sitio: SitioEntity, comprobaciones: Int) {
    val metricas = metricasDe(sitio, comprobaciones)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columnas = if (maxWidth < ANCHO_DOS_COLUMNAS) 1 else 2
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            metricas.chunked(columnas).forEach { fila ->
                // IntrinsicSize.Min + fillMaxHeight: las dos tarjetas de una fila miden lo mismo
                // aunque una tenga el valor en dos líneas ("Sin respuesta").
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    fila.forEach { m ->
                        MetricaCard(
                            etiqueta = m.etiqueta,
                            valor = m.valor,
                            colorValor = m.color,
                            nota = m.nota,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

private data class Metrica(
    val etiqueta: String,
    val valor: String,
    val color: Color = Color.Unspecified,
    val nota: String? = null
)

@Composable
private fun metricasDe(sitio: SitioEntity, comprobaciones: Int): List<Metrica> {
    val sinDato = stringResource(R.string.sin_dato)

    val estado = when (sitio.estado) {
        EstadoSitio.OK -> Metrica(stringResource(R.string.metrica_estado), stringResource(R.string.valor_ok))
        EstadoSitio.LENTO -> Metrica(stringResource(R.string.metrica_estado), stringResource(R.string.valor_lento), EstadoAmbar)
        EstadoSitio.CAIDO -> Metrica(stringResource(R.string.metrica_estado), stringResource(R.string.valor_caido), EstadoRojo)
        EstadoSitio.DESCONOCIDO -> Metrica(stringResource(R.string.metrica_estado), stringResource(R.string.valor_desconocido))
    }
    val uptime = Metrica(
        stringResource(R.string.metrica_uptime),
        sitio.uptime30d?.let { stringResource(R.string.valor_uptime, it) } ?: sinDato,
        // Sprint 11: deja claro de dónde sale el porcentaje (historial real o dato sin medir).
        nota = when {
            comprobaciones > 0 ->
                pluralStringResource(R.plurals.nota_uptime_comprobaciones, comprobaciones, comprobaciones)
            sitio.uptime30d != null -> stringResource(R.string.nota_uptime_sin_historial)
            else -> null
        }
    )
    val ultima = Metrica(
        stringResource(R.string.metrica_ultima_respuesta),
        sitio.ultimaComprobacion?.let { Formatos.hora(it) } ?: sinDato
    )
    return listOf(
        estado,
        uptime,
        ultima,
        metricaCaducidad(stringResource(R.string.metrica_ssl), sitio.sslCaducaEpochDay),
        metricaCaducidad(stringResource(R.string.metrica_dominio), sitio.dominioCaducaEpochDay),
        Metrica(stringResource(R.string.metrica_deploy), sitio.ultimoDeploy.ifBlank { sinDato })
    )
}

/** "9 días" en ámbar si faltan 30 o menos; "Caducado" en rojo si ya pasó. */
@Composable
private fun metricaCaducidad(etiqueta: String, epochDay: Long?): Metrica {
    if (epochDay == null) return Metrica(etiqueta, stringResource(R.string.sin_dato))
    val dias = Formatos.diasHasta(epochDay)
    return when {
        dias < 0 -> Metrica(etiqueta, stringResource(R.string.valor_caducado), EstadoRojo)
        dias <= Formatos.DIAS_AVISO_CADUCIDAD ->
            Metrica(etiqueta, pluralStringResource(R.plurals.valor_dias, dias, dias), EstadoAmbar)
        else -> Metrica(etiqueta, pluralStringResource(R.plurals.valor_dias, dias, dias))
    }
}

/**
 * Aviso ámbar del mockup + fecha y hora exactas de la última comprobación.
 * Sin conexión, el texto explica que no se puede comprobar y que son los últimos datos guardados.
 */
@Composable
private fun AvisoDatos(sitio: SitioEntity, hayConexion: Boolean) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AmbarSuave)
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(if (hayConexion) R.string.detalle_aviso_datos else R.string.detalle_sin_conexion),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (hayConexion) FontWeight.Normal else FontWeight.SemiBold,
            color = TextoAviso
        )
        sitio.ultimaComprobacion?.let {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.detalle_ultima_comprobacion, Formatos.fechaHora(it)),
                style = MaterialTheme.typography.bodySmall,
                color = TextoAviso
            )
        }
    }
}

/** URL, cliente y estado de la monitorización (datos que no salen en la rejilla). */
@Composable
private fun Informacion(sitio: SitioEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.detalle_seccion_info),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            FilaInfo(stringResource(R.string.detalle_url), sitio.url)
            HorizontalDivider()
            FilaInfo(stringResource(R.string.detalle_cliente), sitio.cliente.ifBlank { stringResource(R.string.sin_dato) })
            HorizontalDivider()
            FilaInfo(
                stringResource(R.string.detalle_monitorizacion),
                stringResource(if (sitio.monitorizado) R.string.detalle_monitorizado_si else R.string.detalle_monitorizado_no)
            )
        }
    }
}

@Composable
private fun FilaInfo(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}
