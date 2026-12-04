package com.yeison.studioapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.ui.components.AnilloProgreso
import com.yeison.studioapp.ui.components.ArcoProgreso
import com.yeison.studioapp.ui.components.BannerAviso
import com.yeison.studioapp.ui.components.BarrasMini
import com.yeison.studioapp.ui.components.BotonCircular
import com.yeison.studioapp.ui.components.FichaResumen
import com.yeison.studioapp.ui.components.PuntoEstado
import com.yeison.studioapp.ui.components.SitioCard
import com.yeison.studioapp.ui.theme.StudioTema
import com.yeison.studioapp.util.Formatos
import com.yeison.studioapp.viewmodel.PanelUiState
import com.yeison.studioapp.viewmodel.SitiosViewModel

/** Los certificados de Let's Encrypt duran 90 días: el anillo del SSL se llena sobre esa base. */
private const val DIAS_CERTIFICADO = 90f

/**
 * Panel (mockup 01), rediseñado en el Sprint 12 con la estructura de la referencia ref2:
 * título grande con botones redondos, tarjeta de la última comprobación, resumen 2×2 con datos
 * reales y la lista de proyectos.
 *
 * La pantalla solo pinta el [PanelUiState] que expone el ViewModel y le avisa de lo que hace
 * el usuario. No accede a Room: toda escritura pasa por el ViewModel.
 */
@Composable
fun PanelScreen(
    viewModel: SitiosViewModel,
    onAbrirMenu: () -> Unit,
    onSitioClick: (Int) -> Unit,
    onNuevoSitio: () -> Unit
) {
    // Recoge el StateFlow respetando el ciclo de vida: deja de escuchar si la app no está visible.
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Estado SOLO de interfaz (qué diálogo está abierto): puede vivir en el Composable.
    var sitioABorrar by remember { mutableStateOf<SitioEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNuevoSitio,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_nuevo_sitio))
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            // Margen inferior para que el FAB no tape la última tarjeta.
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BarraBotones(
                    comprobando = estado.comprobando,
                    hayConexion = estado.hayConexion,
                    onAbrirMenu = onAbrirMenu,
                    onComprobar = viewModel::comprobarTodos
                )
            }
            item { Cabecera(estado.ultimaComprobacion) }
            // Mockup 05: aviso de que se muestran los últimos datos guardados en Room.
            if (!estado.hayConexion) {
                item { BannerSinConexion(estado.ultimaComprobacion) }
            }
            item { TituloSeccion(stringResource(R.string.panel_resumen)) }
            item { Resumen(estado) }
            item {
                TituloSeccion(
                    stringResource(R.string.panel_proyectos),
                    pluralStringResource(R.plurals.panel_n_sitios, estado.totalSitios, estado.totalSitios)
                )
            }
            item {
                Filtros(
                    busqueda = estado.busqueda,
                    soloCaidos = estado.soloCaidos,
                    onBusquedaChange = viewModel::onBusquedaChange,
                    onSoloCaidosChange = viewModel::onSoloCaidosChange
                )
            }

            if (estado.sitios.isEmpty()) {
                item {
                    Text(
                        text = stringResource(
                            if (estado.totalSitios == 0) R.string.panel_vacio else R.string.panel_sin_resultados
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }

            // key = id (fase 3): Compose identifica cada tarjeta por su id. Al borrar o reordenar
            // no recompone toda la lista ni mezcla el estado de una tarjeta con otra.
            items(estado.sitios, key = { it.id }) { sitio ->
                SitioCard(
                    sitio = sitio,
                    onClick = { onSitioClick(sitio.id) },
                    onMonitorizadoChange = { viewModel.alternarMonitorizado(sitio) },
                    onFavoritoClick = { viewModel.alternarFavorito(sitio) },
                    onBorrarClick = { sitioABorrar = sitio },
                    modifier = Modifier.animateItem(),
                    favicon = estado.favicons[sitio.id]
                )
            }
        }
    }

    // Confirmación antes de borrar (evita borrados accidentales).
    sitioABorrar?.let { sitio ->
        AlertDialog(
            onDismissRequest = { sitioABorrar = null },
            title = { Text(stringResource(R.string.dialogo_borrar_titulo)) },
            text = { Text(stringResource(R.string.dialogo_borrar_texto, sitio.nombre)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.borrar(sitio)
                    sitioABorrar = null
                }) { Text(stringResource(R.string.btn_borrar), color = StudioTema.estados.caido.texto) }
            },
            dismissButton = {
                TextButton(onClick = { sitioABorrar = null }) { Text(stringResource(R.string.btn_cancelar)) }
            }
        )
    }
}

/** ☰ a la izquierda y ↻ a la derecha, como botones redondos (sustituyen a la TopAppBar). */
@Composable
private fun BarraBotones(
    comprobando: Boolean,
    hayConexion: Boolean,
    onAbrirMenu: () -> Unit,
    onComprobar: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BotonCircular(Icons.Default.Menu, stringResource(R.string.cd_abrir_menu), onAbrirMenu)
        Spacer(Modifier.weight(1f))
        if (comprobando) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                }
            }
        } else {
            BotonCircular(
                Icons.Default.Refresh, stringResource(R.string.cd_comprobar_todos), onComprobar,
                enabled = hayConexion
            )
        }
    }
}

/** "Tus proyectos" en grande + tarjeta "Última comprobación" (la "Upcoming appointment" de ref2). */
@Composable
private fun Cabecera(ultimaComprobacion: Long?) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = stringResource(R.string.panel_titulo),
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.widthIn(max = 150.dp), horizontalAlignment = Alignment.Start) {
            Text(
                stringResource(R.string.panel_ultima),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface) {
                if (ultimaComprobacion == null) {
                    Text(
                        stringResource(R.string.panel_ultima_nunca),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    // Hora arriba y "hace…" debajo: tarjeta estrecha para que el título no se parta.
                    Column(Modifier.padding(6.dp)) {
                        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                Formatos.hora(ultimaComprobacion),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            haceCuanto(ultimaComprobacion),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

/** "hace un momento" / "hace 5 minutos" / "hace 2 horas" / "hace 3 días". */
@Composable
private fun haceCuanto(millis: Long): String {
    val min = Formatos.minutosDesde(millis)
    return when {
        min < 1 -> stringResource(R.string.hace_ahora)
        min < 60 -> pluralStringResource(R.plurals.hace_minutos, min, min)
        min < 60 * 24 -> (min / 60).let { pluralStringResource(R.plurals.hace_horas, it, it) }
        else -> (min / (60 * 24)).let { pluralStringResource(R.plurals.hace_dias, it, it) }
    }
}

@Composable
private fun TituloSeccion(titulo: String, extra: String? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            titulo, style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        if (extra != null) {
            Text(extra, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Rejilla 2×2 de ref2 con datos reales del ViewModel: uptime medio (arco), respuesta media
 * (una barra por sitio), cuántos responden (un punto por sitio) y el SSL que caduca antes (anillo).
 */
@Composable
private fun Resumen(estado: PanelUiState) {
    val sinDato = stringResource(R.string.sin_dato)
    val alto = Modifier.height(IntrinsicSize.Min)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(alto, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FichaResumen(
                icono = Icons.Default.CheckCircle,
                titulo = stringResource(R.string.ficha_uptime),
                valor = estado.uptimeMedio?.let { stringResource(R.string.valor_decimal, it) } ?: sinDato,
                unidad = estado.uptimeMedio?.let { stringResource(R.string.unidad_porcentaje) },
                destacada = true,
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) { color ->
                ArcoProgreso(
                    fraccion = ((estado.uptimeMedio ?: 0.0) / 100).toFloat(),
                    color = color,
                    colorPista = color.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                )
            }
            FichaResumen(
                icono = ImageVector.vectorResource(R.drawable.ic_rayo),
                titulo = stringResource(R.string.ficha_respuesta),
                valor = estado.respuestaMediaMs?.toString() ?: sinDato,
                unidad = estado.respuestaMediaMs?.let { stringResource(R.string.unidad_ms) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                BarrasMini(
                    valores = estado.tiemposMs,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                )
            }
        }
        Row(alto, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FichaResumen(
                icono = Icons.AutoMirrored.Filled.List,
                titulo = stringResource(R.string.ficha_responden),
                valor = stringResource(R.string.valor_fraccion, estado.sitiosOk, estado.totalSitios),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                // Un punto por sitio con su color de estado; el número de abajo da el mismo dato en texto.
                Row(
                    Modifier.fillMaxWidth().height(44.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    estado.sitios.take(8).forEach { PuntoEstado(it.estado, tamano = 14.dp) }
                }
            }
            val dias = estado.sslMasProximoDias
            val colorSsl = when {
                dias == null -> MaterialTheme.colorScheme.primary
                dias < 0 -> StudioTema.estados.caido.texto
                dias <= Formatos.DIAS_AVISO_CADUCIDAD -> StudioTema.estados.lento.texto
                else -> MaterialTheme.colorScheme.primary
            }
            FichaResumen(
                icono = Icons.Default.Lock,
                titulo = stringResource(R.string.ficha_ssl),
                valor = dias?.toString() ?: sinDato,
                unidad = dias?.let { pluralStringResource(R.plurals.unidad_dias, it, it) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                AnilloProgreso(
                    fraccion = (dias ?: 0) / DIAS_CERTIFICADO,
                    color = colorSsl,
                    colorPista = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        // Sprint 13: ficha ancha con la salud web media y una barra por sitio analizado.
        FichaResumen(
            icono = Icons.Default.Build,
            titulo = stringResource(R.string.ficha_salud),
            valor = estado.saludMedia?.toString() ?: sinDato,
            unidad = estado.saludMedia?.let {
                pluralStringResource(R.plurals.ficha_salud_avisos, estado.avisosSalud, estado.avisosSalud)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            BarrasMini(
                valores = estado.puntuacionesSalud,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth().height(36.dp)
            )
        }
    }
}

/** "Sin conexión. Mostramos la última copia guardada, de hace 47 min." (mockup 05). */
@Composable
private fun BannerSinConexion(ultimaComprobacion: Long?) {
    val texto = if (ultimaComprobacion == null) {
        stringResource(R.string.sin_conexion_sin_datos)
    } else {
        val min = Formatos.minutosDesde(ultimaComprobacion)
        pluralStringResource(R.plurals.sin_conexion_hace, min, min)
    }
    BannerAviso(texto)
}

/** Buscador (OutlinedTextField) + filtro "Solo caídos" (FilterChip): filtrado de registros (UT2 §1.4). */
@Composable
private fun Filtros(
    busqueda: String,
    soloCaidos: Boolean,
    onBusquedaChange: (String) -> Unit,
    onSoloCaidosChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = busqueda,
            onValueChange = onBusquedaChange,
            placeholder = { Text(stringResource(R.string.label_buscar)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
        FilterChip(
            selected = soloCaidos,
            onClick = { onSoloCaidosChange(!soloCaidos) },
            label = { Text(stringResource(R.string.label_solo_caidos)) },
            leadingIcon = if (soloCaidos) {
                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
            } else null,
            shape = CircleShape,
            colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surface,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            border = null,
            modifier = Modifier.clip(CircleShape)
        )
    }
}
