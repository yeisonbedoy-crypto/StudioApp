package com.yeison.studioapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yeison.studioapp.R
import com.yeison.studioapp.ui.components.StudioTopBar
import com.yeison.studioapp.viewmodel.DetalleSitioViewModel
import com.yeison.studioapp.viewmodel.DetalleUiState

/**
 * Detalle de un sitio (mockup 02). VERSIÓN PROVISIONAL del Sprint 3: muestra el id recibido por
 * la ruta y el nombre cargado de Room, para comprobar el paso de parámetros. En el Sprint 6 se
 * completa con las métricas.
 */
@Composable
fun DetalleSitioScreen(
    sitioId: Int,
    viewModel: DetalleSitioViewModel,
    onVolver: () -> Unit,
    onEditar: () -> Unit
) {
    // Se ejecuta al entrar en la pantalla y solo se repite si cambia sitioId (fase 7).
    LaunchedEffect(sitioId) { viewModel.cargarDetalle(sitioId) }
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            StudioTopBar(stringResource(R.string.titulo_detalle), onVolver = onVolver) {
                IconButton(onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_editar))
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            when (val s = estado) {
                DetalleUiState.Cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is DetalleUiState.Error -> Text(stringResource(s.mensaje), Modifier.align(Alignment.Center))
                is DetalleUiState.Exito -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.provisional_detalle_id, sitioId))
                    Text(s.sitio.nombre, style = MaterialTheme.typography.headlineSmall)
                    Text(s.sitio.url, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
