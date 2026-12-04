package com.yeison.studioapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yeison.studioapp.BuildConfig
import com.yeison.studioapp.R
import com.yeison.studioapp.ui.components.StudioTopBar
import com.yeison.studioapp.ui.theme.StudioAppTheme

/**
 * Pantalla "Acerca de": maquetación estática (fase 1) con el logo de la app (Sprint 15; antes, un
 * avatar circular con borde, que sigue en la cabecera del menú lateral), descripción de la app, autor, tecnologías y versión. Todos los textos vienen de strings.xml.
 */
@Composable
fun AcercaDeScreen(onAbrirMenu: () -> Unit) {
    Scaffold(
        topBar = { StudioTopBar(stringResource(R.string.titulo_acerca_de), onAbrirMenu = onAbrirMenu) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())   // en horizontal no cabe: se desplaza
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sprint 15: logo de la app. Hay dos versiones con el mismo nombre: drawable-nodpi (tinta negra)
            // y drawable-night-nodpi (tinta clara); Android elige sola según el modo oscuro del sistema.
            Image(
                painter = painterResource(R.drawable.logo_studioapp),
                contentDescription = stringResource(R.string.cd_logo),
                modifier = Modifier.padding(vertical = 8.dp).width(180.dp)
            )
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = stringResource(R.string.acerca_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.acerca_descripcion),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            SeccionInfo(R.string.acerca_seccion_autor, R.string.drawer_nombre)
            SeccionInfo(R.string.acerca_seccion_tecnologias, R.string.acerca_tecnologias)
            SeccionInfo(R.string.acerca_seccion_proyecto, R.string.acerca_proyecto)
        }
    }
}

/** Tarjeta con un título pequeño y un texto. */
@Composable
private fun SeccionInfo(titulo: Int, texto: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = stringResource(titulo),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(stringResource(texto), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AcercaDePreview() {
    StudioAppTheme { AcercaDeScreen(onAbrirMenu = {}) }
}
