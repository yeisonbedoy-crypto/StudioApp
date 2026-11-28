package com.yeison.studioapp.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.size
import com.yeison.studioapp.ui.components.BannerAviso
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.ui.components.ChipResumen
import com.yeison.studioapp.ui.components.SitioCard
import com.yeison.studioapp.ui.components.StudioTopBar
import com.yeison.studioapp.ui.theme.AmbarSuave
import com.yeison.studioapp.ui.theme.EstadoAmbar
import com.yeison.studioapp.ui.theme.EstadoRojo
import com.yeison.studioapp.ui.theme.EstadoVerde
import com.yeison.studioapp.ui.theme.RojoSuave
import com.yeison.studioapp.ui.theme.VerdeSuave
import com.yeison.studioapp.util.Formatos
import com.yeison.studioapp.viewmodel.PanelUiState
import com.yeison.studioapp.viewmodel.SitiosViewModel

/**
 * Panel: "lista con semáforo" (mockup 01).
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
        topBar = {
            StudioTopBar(stringResource(R.string.app_name), onAbrirMenu = onAbrirMenu) {
                // Botón ↻ del mockup 01. Mientras comprueba muestra un indicador de progreso.
                if (estado.comprobando) {
                    CircularProgressIndicator(Modifier.padding(12.dp).size(24.dp), strokeWidth = 2.dp)
                } else {
                    IconButton(onClick = viewModel::comprobarTodos, enabled = estado.hayConexion) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.cd_comprobar_todos))
                    }
                }
            }
        },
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Cabecera(estado) }
            // Mockup 05: aviso de que se muestran los últimos datos guardados en Room.
            if (!estado.hayConexion) {
                item { BannerSinConexion(estado.ultimaComprobacion) }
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
                    modifier = Modifier.animateItem()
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
                }) { Text(stringResource(R.string.btn_borrar), color = EstadoRojo) }
            },
            dismissButton = {
                TextButton(onClick = { sitioABorrar = null }) { Text(stringResource(R.string.btn_cancelar)) }
            }
        )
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

/** "Actualizado hace 3 min" + chips "4 OK · 1 caída · 1 aviso SSL" (mockup 01). */
@Composable
private fun Cabecera(estado: PanelUiState) {
    val ultima = estado.ultimaComprobacion
    val textoActualizado = when {
        ultima == null -> stringResource(R.string.panel_sin_comprobar)
        else -> {
            val min = Formatos.minutosDesde(ultima)
            if (min < 1) stringResource(R.string.panel_actualizado_ahora)
            else pluralStringResource(R.plurals.panel_actualizado_hace, min, min)
        }
    }
    Text(
        text = textoActualizado,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    // horizontalScroll: en pantallas estrechas los chips se desplazan en vez de cortarse.
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ChipResumen(stringResource(R.string.chip_ok, estado.sitiosOk), EstadoVerde, VerdeSuave)
        if (estado.sitiosCaidos > 0) {
            ChipResumen(
                pluralStringResource(R.plurals.chip_caidas, estado.sitiosCaidos, estado.sitiosCaidos),
                EstadoRojo, RojoSuave
            )
        }
        if (estado.avisosCaducidad > 0) {
            ChipResumen(
                pluralStringResource(R.plurals.chip_avisos, estado.avisosCaducidad, estado.avisosCaducidad),
                EstadoAmbar, AmbarSuave
            )
        }
    }
}

/** Buscador (OutlinedTextField) + Checkbox "Solo caídos": filtrado de registros (UT2 §1.4). */
@Composable
private fun Filtros(
    busqueda: String,
    soloCaidos: Boolean,
    onBusquedaChange: (String) -> Unit,
    onSoloCaidosChange: (Boolean) -> Unit
) {
    OutlinedTextField(
        value = busqueda,
        onValueChange = onBusquedaChange,
        label = { Text(stringResource(R.string.label_buscar)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    )
    // toggleable: toda la fila (casilla + texto) es pulsable, no solo el cuadrado.
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .toggleable(
                value = soloCaidos,
                role = Role.Checkbox,
                onValueChange = onSoloCaidosChange
            )
            .padding(vertical = 12.dp, horizontal = 12.dp)
    ) {
        Checkbox(checked = soloCaidos, onCheckedChange = null)
        Spacer(Modifier.width(12.dp))
        Text(stringResource(R.string.label_solo_caidos), style = MaterialTheme.typography.bodyMedium)
    }
}
