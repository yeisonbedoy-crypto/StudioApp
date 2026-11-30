package com.yeison.studioapp.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.ComprobacionEntity
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.ui.components.BotonCircular
import com.yeison.studioapp.ui.components.GraficaArea
import com.yeison.studioapp.ui.components.MetricaCard
import com.yeison.studioapp.ui.components.PuntoEstado
import com.yeison.studioapp.ui.components.SaludWebCard
import com.yeison.studioapp.ui.components.colorEstado
import com.yeison.studioapp.ui.components.fondoEstado
import com.yeison.studioapp.ui.components.textoEstado
import com.yeison.studioapp.ui.theme.StudioTema
import com.yeison.studioapp.util.Formatos
import com.yeison.studioapp.viewmodel.DetalleSitioViewModel
import com.yeison.studioapp.viewmodel.DetalleUiState
import com.yeison.studioapp.viewmodel.Periodo
import com.yeison.studioapp.viewmodel.ResumenTiempos

/** Por debajo de este ancho, las métricas se apilan en una sola columna (UT1). */
private val ANCHO_DOS_COLUMNAS = 360.dp

/**
 * Detalle de un sitio (mockup 02), con el patrón de la fase 7:
 * - recibe el id por la ruta `detalle/{sitioId}`;
 * - LaunchedEffect(sitioId) lanza la carga en el ViewModel (corrutina + Dispatchers.IO);
 * - pinta Cargando (CircularProgressIndicator) / Error / Éxito según [DetalleUiState].
 *
 * Sprint 12: estructura de la referencia ref2 ("Heart rate"): cifra grande con pastilla de estado,
 * gráfica del historial real, media/mínimo/máximo y selector de periodo.
 */
@Composable
fun DetalleSitioScreen(
    sitioId: Int,
    viewModel: DetalleSitioViewModel,
    onVolver: () -> Unit,
    onEditar: () -> Unit,
    onVistaPrevia: () -> Unit
) {
    // Se ejecuta al entrar en la pantalla (también al volver de Editar) y si cambia sitioId.
    LaunchedEffect(sitioId) { viewModel.cargarDetalle(sitioId) }
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val hayConexion by viewModel.hayConexion.collectAsStateWithLifecycle()

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = estado) {
                DetalleUiState.Cargando ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                is DetalleUiState.Error -> Column(Modifier.padding(20.dp)) {
                    BotonCircular(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_volver), onVolver)
                    Text(
                        text = stringResource(s.mensaje),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }

                is DetalleUiState.Exito -> ContenidoDetalle(
                    estado = s,
                    hayConexion = hayConexion,
                    onVolver = onVolver,
                    onEditar = onEditar,
                    onVistaPrevia = onVistaPrevia,
                    onReintentar = viewModel::reintentarComprobacion,
                    onPeriodo = viewModel::cambiarPeriodo
                )
            }
        }
    }
}

@Composable
private fun ContenidoDetalle(
    estado: DetalleUiState.Exito,
    hayConexion: Boolean,
    onVolver: () -> Unit,
    onEditar: () -> Unit,
    onVistaPrevia: () -> Unit,
    onReintentar: () -> Unit,
    onPeriodo: (Periodo) -> Unit
) {
    val sitio = estado.sitio
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ← y ✎ como botones redondos (ref2), en lugar de la TopAppBar.
        Row(Modifier.fillMaxWidth()) {
            BotonCircular(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_volver), onVolver)
            Spacer(Modifier.weight(1f))
            BotonCircular(Icons.Default.Edit, stringResource(R.string.cd_editar), onEditar)
        }
        Cabecera(sitio)
        Grafica(estado.historial)
        FilaResumen(estado.resumen)
        SelectorPeriodo(estado.periodo, onPeriodo)
        // Botón principal del mockup 02. Desactivado sin red o mientras comprueba.
        Button(
            onClick = onReintentar,
            enabled = hayConexion && !estado.comprobando,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (estado.comprobando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.btn_comprobando))
            } else {
                Text(stringResource(R.string.btn_reintentar), fontWeight = FontWeight.SemiBold)
            }
        }
        TarjetaVistaPrevia(onVistaPrevia)
        SaludWebCard(estado.analisis)   // Sprint 13
        RejillaMetricas(sitio, estado.comprobaciones)
        AvisoDatos(sitio, hayConexion)
        Informacion(sitio)
    }
}

/** Nombre del sitio, cliente y, como en ref2, la cifra grande (ms) con la pastilla del estado. */
@Composable
private fun Cabecera(sitio: SitioEntity) {
    Column {
        Text(
            text = sitio.nombre,
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() }
        )
        if (sitio.cliente.isNotBlank()) {
            Text(
                sitio.cliente,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                Text(
                    text = sitio.tiempoRespuestaMs?.toString() ?: stringResource(R.string.sin_dato),
                    style = MaterialTheme.typography.displayMedium
                )
                if (sitio.tiempoRespuestaMs != null) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.unidad_ms),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
            PastillaEstado(sitio)
        }
    }
}

/** La pastilla "Normal" de ref2: círculo con el punto de estado + texto, con el fondo suave del estado. */
@Composable
private fun PastillaEstado(sitio: SitioEntity) {
    Surface(shape = CircleShape, color = fondoEstado(sitio.estado)) {
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)
            ) {
                PuntoEstado(sitio.estado, tamano = 10.dp)
            }
            Text(
                stringResource(textoEstado(sitio.estado)),
                style = MaterialTheme.typography.labelLarge,
                color = colorEstado(sitio.estado),
                modifier = Modifier.padding(start = 8.dp, end = 12.dp)
            )
        }
    }
}

/** Gráfica de área de los ms del periodo, con la hora de la primera y la última comprobación. */
@Composable
private fun Grafica(historial: List<ComprobacionEntity>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.detalle_historial), style = MaterialTheme.typography.titleMedium)
        if (historial.isEmpty()) {
            Text(
                stringResource(R.string.detalle_sin_historial),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 24.dp)
            )
            return
        }
        val tiempos = historial.mapNotNull { it.tiempoMs }
        val descripcion = pluralStringResource(
            R.plurals.cd_grafica, historial.size, historial.size,
            tiempos.minOrNull() ?: 0, tiempos.maxOrNull() ?: 0
        )
        GraficaArea(
            valores = historial.map { it.tiempoMs },
            colorLinea = MaterialTheme.colorScheme.onSurface,
            colorMarca = MaterialTheme.colorScheme.primary,
            colorFondoPunto = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxWidth().height(170.dp).semantics { contentDescription = descripcion }
        )
        Row(Modifier.fillMaxWidth()) {
            Text(
                Formatos.hora(historial.first().momento),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                Formatos.hora(historial.last().momento),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

/** Media · Mínimo · Máximo separados por líneas verticales (Average · Minimum · Maximum de ref2). */
@Composable
private fun FilaResumen(resumen: ResumenTiempos?) {
    val sinDato = stringResource(R.string.sin_dato)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        CeldaResumen(stringResource(R.string.detalle_media), resumen?.mediaMs?.toString() ?: sinDato, Modifier.weight(1f))
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        CeldaResumen(stringResource(R.string.detalle_minimo), resumen?.minimoMs?.toString() ?: sinDato, Modifier.weight(1f))
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        CeldaResumen(stringResource(R.string.detalle_maximo), resumen?.maximoMs?.toString() ?: sinDato, Modifier.weight(1f))
    }
}

@Composable
private fun CeldaResumen(etiqueta: String, valor: String, modifier: Modifier) {
    Column(
        modifier.padding(vertical = 4.dp).semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.unidad_ms), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** 24 h · 7 días · 30 días (el selector Hourly · Daily · Monthly de ref2). */
@Composable
private fun SelectorPeriodo(actual: Periodo, onPeriodo: (Periodo) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        Periodo.entries.forEachIndexed { i, periodo ->
            SegmentedButton(
                selected = periodo == actual,
                onClick = { onPeriodo(periodo) },
                shape = SegmentedButtonDefaults.itemShape(i, Periodo.entries.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.onSurface,
                    activeContentColor = MaterialTheme.colorScheme.surface,
                    inactiveContainerColor = MaterialTheme.colorScheme.surface
                ),
                icon = {}
            ) {
                Text(stringResource(periodo.etiqueta))
            }
        }
    }
}

/**
 * Acceso a la "Vista previa" del hero (Sprint 12). No carga la web aquí: el primer WebView de la app
 * inicializa Chromium en el hilo principal y, dentro del Detalle, llegó a bloquear la pantalla
 * más de 5 s en el emulador (ANR). La web se carga solo en su propia pantalla.
 */
@Composable
private fun TarjetaVistaPrevia(onVistaPrevia: () -> Unit) {
    Card(
        onClick = onVistaPrevia,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(stringResource(R.string.titulo_vista_previa), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.vista_tarjeta),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/** Uptime, SSL, dominio y último deploy (el estado y los ms ya están arriba, en grande). */
@Composable
private fun RejillaMetricas(sitio: SitioEntity, comprobaciones: Int) {
    val metricas = metricasDe(sitio, comprobaciones)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columnas = if (maxWidth < ANCHO_DOS_COLUMNAS) 1 else 2
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            metricas.chunked(columnas).forEach { fila ->
                // IntrinsicSize.Min + fillMaxHeight: las dos tarjetas de una fila miden lo mismo
                // aunque una tenga una nota debajo del valor.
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
    return listOf(
        uptime,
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
        dias < 0 -> Metrica(etiqueta, stringResource(R.string.valor_caducado), StudioTema.estados.caido.texto)
        dias <= Formatos.DIAS_AVISO_CADUCIDAD ->
            Metrica(etiqueta, pluralStringResource(R.plurals.valor_dias, dias, dias), StudioTema.estados.lento.texto)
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
            .clip(MaterialTheme.shapes.large)
            .background(StudioTema.estados.lento.fondo)
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(if (hayConexion) R.string.detalle_aviso_datos else R.string.detalle_sin_conexion),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (hayConexion) FontWeight.Normal else FontWeight.SemiBold,
            color = StudioTema.estados.lento.texto
        )
        sitio.ultimaComprobacion?.let {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.detalle_ultima_comprobacion, Formatos.fechaHora(it)),
                style = MaterialTheme.typography.bodySmall,
                color = StudioTema.estados.lento.texto
            )
        }
    }
}

/** URL, cliente y estado de la monitorización (datos que no salen en la rejilla). */
@Composable
private fun Informacion(sitio: SitioEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.detalle_seccion_info),
                style = MaterialTheme.typography.titleMedium
            )
            FilaInfo(stringResource(R.string.detalle_url), sitio.url)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FilaInfo(stringResource(R.string.detalle_cliente), sitio.cliente.ifBlank { stringResource(R.string.sin_dato) })
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
