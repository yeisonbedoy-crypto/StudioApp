package com.yeison.studioapp.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yeison.studioapp.R
import com.yeison.studioapp.ui.components.StudioTopBar
import com.yeison.studioapp.viewmodel.SitioFormViewModel

/**
 * Formulario de alta / edición. VERSIÓN PROVISIONAL del Sprint 3 (solo para navegar a ella).
 * Se implementa en el Sprint 5.
 *
 * @param sitioId null = alta de un sitio nuevo; un id = edición.
 * @param onAbrirMenu presente en "Añadir sitio" (destino del Drawer); null en "Editar".
 */
@Composable
fun FormularioSitioScreen(
    sitioId: Int?,
    viewModel: SitioFormViewModel,
    onAbrirMenu: (() -> Unit)?,
    onVolver: (() -> Unit)?,
    onTerminado: () -> Unit
) {
    val titulo = if (sitioId == null) R.string.titulo_nuevo_sitio else R.string.titulo_editar_sitio
    Scaffold(
        topBar = { StudioTopBar(stringResource(titulo), onAbrirMenu = onAbrirMenu, onVolver = onVolver) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Text(
            text = stringResource(R.string.provisional_formulario),
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)
        )
    }
}
