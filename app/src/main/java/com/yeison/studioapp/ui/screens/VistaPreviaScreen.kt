package com.yeison.studioapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yeison.studioapp.R
import com.yeison.studioapp.ui.components.BotonCircular
import com.yeison.studioapp.ui.components.WebHero
import com.yeison.studioapp.viewmodel.DetalleSitioViewModel
import com.yeison.studioapp.viewmodel.DetalleUiState

/**
 * Sprint 12 · "Vista previa": la web del sitio dentro de un marco con forma de móvil, para ver
 * su hero tal como lo ve un visitante. Recibe el id por la ruta `vista_previa/{sitioId}` y reutiliza
 * el ViewModel del Detalle para leer el sitio (sin acceder a Room desde la pantalla).
 */
@Composable
fun VistaPreviaScreen(
    sitioId: Int,
    viewModel: DetalleSitioViewModel,
    onVolver: () -> Unit
) {
    LaunchedEffect(sitioId) { viewModel.cargarDetalle(sitioId) }
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val abrirEnlace = LocalUriHandler.current

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BotonCircular(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_volver), onVolver)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.titulo_vista_previa),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() }
                    )
                    (estado as? DetalleUiState.Exito)?.let {
                        Text(
                            it.sitio.nombre,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            when (val s = estado) {
                DetalleUiState.Cargando -> Box(Modifier.fillMaxWidth().weight(1f)) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                is DetalleUiState.Error -> Text(stringResource(s.mensaje), style = MaterialTheme.typography.bodyLarge)

                is DetalleUiState.Exito -> {
                    Text(
                        stringResource(R.string.vista_nota),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // Marco tipo móvil: borde grueso redondeado alrededor de la web.
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            WebHero(url = s.sitio.url, modifier = Modifier.fillMaxSize())
                        }
                    }
                    Button(
                        onClick = { abrirEnlace.openUri(s.sitio.url) },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(stringResource(R.string.btn_abrir_navegador))
                    }
                }
            }
        }
    }
}
