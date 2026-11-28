package com.yeison.studioapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yeison.studioapp.R
import com.yeison.studioapp.ui.components.StudioTopBar
import com.yeison.studioapp.viewmodel.SitiosViewModel

/**
 * Panel (mockup 01). VERSIÓN PROVISIONAL del Sprint 3: lista simple para comprobar la navegación
 * con parámetros. En el Sprint 4 se sustituye por las tarjetas con semáforo.
 */
@Composable
fun PanelScreen(
    viewModel: SitiosViewModel,
    onAbrirMenu: () -> Unit,
    onSitioClick: (Int) -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { StudioTopBar(stringResource(R.string.app_name), onAbrirMenu = onAbrirMenu) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize()) {
            items(estado.sitios, key = { it.id }) { sitio ->
                ListItem(
                    headlineContent = { Text(sitio.nombre) },
                    supportingContent = { Text(sitio.url) },
                    modifier = Modifier.clickable { onSitioClick(sitio.id) }
                )
                HorizontalDivider()
            }
        }
    }
}
