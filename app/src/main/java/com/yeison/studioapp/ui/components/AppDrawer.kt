package com.yeison.studioapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yeison.studioapp.R
import com.yeison.studioapp.navigation.Ruta

/** Un destino del menú lateral: ruta + texto + icono. */
private data class DestinoDrawer(val ruta: Ruta, val texto: Int, val icono: ImageVector)

private val destinos = listOf(
    DestinoDrawer(Ruta.Panel, R.string.menu_panel, Icons.Default.Home),
    DestinoDrawer(Ruta.NuevoSitio, R.string.menu_nuevo_sitio, Icons.Default.Add),
    DestinoDrawer(Ruta.AcercaDe, R.string.menu_acerca_de, Icons.Default.Info)
)

/**
 * Contenido del menú lateral (ModalDrawerSheet, fase 6): cabecera de usuario y lista de destinos.
 *
 * @param rutaActual ruta visible ahora mismo, para resaltar su elemento.
 * @param onDestino qué hacer al pulsar un elemento (lo decide AppNavHost: cerrar y navegar).
 */
@Composable
fun AppDrawer(rutaActual: String?, onDestino: (Ruta) -> Unit) {
    ModalDrawerSheet {
        // Cabecera: avatar circular con borde (Modifier.clip(CircleShape) + border, fase 1)
        Column(Modifier.padding(24.dp)) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.drawer_iniciales),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.drawer_rol),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))

        destinos.forEach { destino ->
            NavigationDrawerItem(
                label = { Text(stringResource(destino.texto)) },
                icon = { Icon(destino.icono, contentDescription = null) },
                selected = rutaActual == destino.ruta.path,
                onClick = { onDestino(destino.ruta) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}
