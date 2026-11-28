package com.yeison.studioapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.res.stringResource

/**
 * Barra superior común a todas las pantallas.
 *
 * - Pantallas principales (Panel, Añadir sitio, Acerca de): icono hamburguesa que abre el Drawer.
 * - Pantallas secundarias (Detalle, Editar): flecha de volver.
 *
 * @param onAbrirMenu si no es null, se muestra el botón de menú (fase 6).
 * @param onVolver si no es null, se muestra la flecha de volver (fase 7, popBackStack).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioTopBar(
    titulo: String,
    onAbrirMenu: (() -> Unit)? = null,
    onVolver: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(titulo) },
        navigationIcon = {
            when {
                onVolver != null -> IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(com.yeison.studioapp.R.string.cd_volver))
                }
                onAbrirMenu != null -> IconButton(onClick = onAbrirMenu) {
                    Icon(Icons.Default.Menu, contentDescription = stringResource(com.yeison.studioapp.R.string.cd_abrir_menu))
                }
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}
