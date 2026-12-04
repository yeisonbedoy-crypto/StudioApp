package com.yeison.studioapp.ui.components

import android.content.ClipData
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.yeison.studioapp.R
import com.yeison.studioapp.data.network.Arreglo
import com.yeison.studioapp.data.network.FormatoArreglo
import com.yeison.studioapp.ui.theme.StudioTema
import kotlinx.coroutines.launch

/**
 * Sprint 16 · Diálogo "Arreglo": enseña el código que se va a copiar, dónde pegarlo y, si la web
 * tampoco tiene Content-Security-Policy, por qué esa no se incluye.
 *
 * Se muestra el código antes de copiarlo para que el usuario sepa qué va a pegar en su web.
 * Al pulsar "Copiar", el texto va al portapapeles con `LocalClipboard` (la API actual de Compose,
 * con `suspend`; por eso se lanza en una corrutina) y el botón cambia a "Copiado".
 * Android 13+ muestra además su propio aviso del sistema al copiar.
 */
@Composable
fun ArregloDialog(arreglo: Arreglo, onCerrar: () -> Unit) {
    val portapapeles = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var copiado by remember(arreglo) { mutableStateOf(false) }
    val etiqueta = stringResource(R.string.arreglo_titulo)

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(etiqueta) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(stringResource(instrucciones(arreglo.formato)), style = MaterialTheme.typography.bodyMedium)
                // Código en monoespaciada; las líneas largas se desplazan en horizontal en vez de partirse.
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        arreglo.codigo,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                        softWrap = false,
                        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(12.dp)
                    )
                }
                if (arreglo.faltaCsp) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Default.Warning, contentDescription = null,
                            tint = StudioTema.estados.lento.texto, modifier = Modifier.size(18.dp).padding(top = 2.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(R.string.arreglo_aviso_csp), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    scope.launch {
                        portapapeles.setClipEntry(ClipEntry(ClipData.newPlainText(etiqueta, arreglo.codigo)))
                        copiado = true
                    }
                },
                // liveRegion: TalkBack anuncia el cambio a "Copiado" sin que el usuario mueva el foco.
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            ) {
                if (copiado) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(stringResource(if (copiado) R.string.arreglo_copiado else R.string.arreglo_copiar))
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) { Text(stringResource(R.string.btn_cerrar)) }
        }
    )
}

private fun instrucciones(formato: FormatoArreglo): Int = when (formato) {
    FormatoArreglo.VERCEL_JSON -> R.string.arreglo_instrucciones_vercel
    FormatoArreglo.NETLIFY_HEADERS -> R.string.arreglo_instrucciones_netlify
    FormatoArreglo.LISTA -> R.string.arreglo_instrucciones_lista
}
