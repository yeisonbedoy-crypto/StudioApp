package com.yeison.studioapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.AnalisisEntity
import com.yeison.studioapp.data.network.Arreglo
import com.yeison.studioapp.data.network.Arreglos
import com.yeison.studioapp.data.network.BloqueSalud
import com.yeison.studioapp.data.network.Problema
import com.yeison.studioapp.data.network.SaludWeb
import com.yeison.studioapp.data.network.TipoProblema
import com.yeison.studioapp.ui.theme.StudioTema
import com.yeison.studioapp.util.Formatos

/**
 * Sprint 13 · Tarjeta "Salud web" del Detalle: nota de 0 a 100, una barra por bloque, el stack
 * detectado y la lista de problemas concretos (Sprint 16: con "Ver arreglo" en las cabeceras). La puntuación la calcula [SaludWeb] (lógica pura);
 * aquí solo se pinta.
 *
 * @param analisis null si el sitio aún no se ha analizado (nunca se ha pulsado ↻ / Reintentar).
 */
@Composable
fun SaludWebCard(analisis: AnalisisEntity?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(stringResource(R.string.salud_titulo), style = MaterialTheme.typography.titleMedium)
            if (analisis == null) {
                Text(
                    stringResource(R.string.salud_sin_analizar),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }
            val salud = SaludWeb.evaluar(analisis)
            Nota(salud.puntuacion, salud.porBloque)
            Tecnologia(analisis)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Problemas(salud.problemas, Arreglos.cabeceras(analisis))
            Text(
                stringResource(R.string.salud_analizado, Formatos.fechaHora(analisis.momento)) +
                    stringResource(R.string.separador_punto) + stringResource(R.string.salud_limite),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Color de la nota: verde desde 80, ámbar desde 50, rojo por debajo (siempre con el número al lado). */
@Composable
fun colorNota(puntuacion: Int): Color = when {
    puntuacion >= 80 -> StudioTema.estados.ok.texto
    puntuacion >= 50 -> StudioTema.estados.lento.texto
    else -> StudioTema.estados.caido.texto
}

/** Anillo con la nota total y, a la derecha, una barra por bloque ("SEO 35/45"). */
@Composable
private fun Nota(puntuacion: Int, porBloque: Map<BloqueSalud, Int>) {
    val descripcion = stringResource(R.string.cd_salud, puntuacion)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(92.dp).semantics { contentDescription = descripcion }
        ) {
            AnilloProgreso(
                fraccion = puntuacion / 100f,
                color = colorNota(puntuacion),
                colorPista = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(92.dp)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(puntuacion.toString(), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.salud_sobre_100),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BloqueSalud.entries.forEach { bloque ->
                val puntos = porBloque[bloque] ?: 0
                Column(Modifier.semantics(mergeDescendants = true) {}) {
                    Row {
                        Text(
                            stringResource(nombreBloque(bloque)),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            stringResource(R.string.valor_fraccion, puntos, bloque.maximo),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { puntos.toFloat() / bloque.maximo },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        drawStopIndicator = {},
                        modifier = Modifier.fillMaxWidth().height(6.dp)
                    )
                }
            }
        }
    }
}

/** Chips con el framework, las librerías y el hosting detectados. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Tecnologia(a: AnalisisEntity) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.salud_tecnologia),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        val chips = a.listaTecnologias + listOfNotNull(a.hosting?.let { stringResource(R.string.salud_hosting, it) })
        if (chips.isEmpty()) {
            Text(stringResource(R.string.salud_sin_tecnologia), style = MaterialTheme.typography.bodyMedium)
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chips.forEach { Chip(it) }
            }
        }
    }
}

@Composable
private fun Chip(texto: String) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
        Text(
            texto,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

/**
 * "Por mejorar (4)" con un aviso por línea, o "Sin problemas detectados".
 *
 * Sprint 16: debajo de "Faltan N cabeceras de seguridad" aparece "Ver arreglo" si hay alguna que se
 * pueda generar ([arregloCabeceras] no es null); abre [ArregloDialog] con el código para copiar.
 */
@Composable
private fun Problemas(problemas: List<Problema>, arregloCabeceras: Arreglo?) {
    // rememberSaveable: si se gira la pantalla con el diálogo abierto, sigue abierto.
    var verArreglo by rememberSaveable { mutableStateOf(false) }
    if (verArreglo && arregloCabeceras != null) {
        ArregloDialog(arregloCabeceras, onCerrar = { verArreglo = false })
    }
    if (problemas.isEmpty()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StudioTema.estados.ok.texto)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.salud_sin_problemas), style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            pluralStringResource(R.plurals.salud_por_mejorar, problemas.size, problemas.size),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        problemas.forEach { p ->
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    Icons.Default.Warning, contentDescription = null,
                    tint = StudioTema.estados.lento.texto, modifier = Modifier.size(18.dp).padding(top = 2.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(textoProblema(p), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        stringResource(nombreBloque(p.tipo.bloque)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (p.tipo == TipoProblema.FALTAN_CABECERAS && arregloCabeceras != null) {
                        OutlinedButton(
                            onClick = { verArreglo = true },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.arreglo_ver), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

private fun nombreBloque(b: BloqueSalud): Int = when (b) {
    BloqueSalud.SEO -> R.string.bloque_seo
    BloqueSalud.SEGURIDAD -> R.string.bloque_seguridad
    BloqueSalud.ACCESIBILIDAD -> R.string.bloque_accesibilidad
}

/** Texto de cada problema (en strings.xml; los que llevan número usan plurals). */
@Composable
private fun textoProblema(p: Problema): String = when (p.tipo) {
    TipoProblema.SIN_TITULO -> stringResource(R.string.problema_sin_titulo)
    TipoProblema.TITULO_LARGO -> pluralStringResource(R.plurals.problema_titulo_largo, p.cantidad, p.cantidad, SaludWeb.TITULO_MAXIMO)
    TipoProblema.SIN_DESCRIPCION -> stringResource(R.string.problema_sin_descripcion)
    TipoProblema.SIN_OG_IMAGEN -> stringResource(R.string.problema_sin_og_imagen)
    TipoProblema.SIN_SCHEMA -> stringResource(R.string.problema_sin_schema)
    TipoProblema.SIN_ROBOTS -> stringResource(R.string.problema_sin_robots)
    TipoProblema.SIN_SITEMAP -> stringResource(R.string.problema_sin_sitemap)
    TipoProblema.FALTAN_CABECERAS -> pluralStringResource(R.plurals.problema_faltan_cabeceras, p.cantidad, p.cantidad)
    TipoProblema.SIN_REDIRECCION_HTTPS -> stringResource(R.string.problema_sin_redireccion_https)
    TipoProblema.SIN_IDIOMA -> stringResource(R.string.problema_sin_idioma)
    TipoProblema.SIN_VIEWPORT -> stringResource(R.string.problema_sin_viewport)
    TipoProblema.IMAGENES_SIN_ALT -> pluralStringResource(R.plurals.problema_imagenes_sin_alt, p.cantidad, p.cantidad)
}
