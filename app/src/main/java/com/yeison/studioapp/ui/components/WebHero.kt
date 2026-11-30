package com.yeison.studioapp.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.yeison.studioapp.R

/**
 * Sprint 12 · Muestra la web real en un WebView del sistema para ver su "hero"
 * (la primera pantalla que ve un visitante). No usa librerías ni servicios externos de capturas.
 *
 * @param interactivo false → miniatura: ignora los toques (el contenedor decide qué hacer al pulsar).
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun WebHero(
    url: String,
    modifier: Modifier = Modifier,
    interactivo: Boolean = true
) {
    var cargando by remember(url) { mutableStateOf(true) }
    var error by remember(url) { mutableStateOf(false) }
    // El primer WebView inicializa Chromium en el hilo principal (puede tardar segundos).
    // Se crea después de pintar la pantalla, para que la navegación no se quede congelada.
    var crearWebView by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(150)
        crearWebView = true
    }

    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (crearWebView) AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { contexto ->
                WebView(contexto).apply {
                    // MATCH_PARENT, no el WRAP_CONTENT que pone AndroidView por defecto: con alto
                    // WRAP_CONTENT, Chromium calcula las unidades de pantalla (vh, dvh) como 0 y las
                    // secciones con height: 100dvh desaparecen (hero de yeistudio.com, dragocafe.es en blanco).
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    // Las webs del autor (React/Next) necesitan JavaScript para pintar el hero.
                    // Solo se cargan URLs que el propio usuario ha dado de alta.
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    isVerticalScrollBarEnabled = false
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            cargando = true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            cargando = false
                        }

                        override fun onReceivedError(
                            view: WebView?, request: WebResourceRequest?, err: WebResourceError?
                        ) {
                            // Solo cuenta el error de la página principal, no el de una imagen suelta.
                            if (request?.isForMainFrame == true) {
                                error = true
                                cargando = false
                            }
                        }
                    }
                    if (!interactivo) setOnTouchListener { _, _: MotionEvent -> true }
                    loadUrl(url)
                }
            },
            // Libera el WebView al salir de la pantalla (consume bastante memoria).
            onRelease = { it.destroy() }
        )
        if (cargando && !error) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
        if (error) {
            Text(
                stringResource(R.string.vista_error),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(24.dp)
            )
        }
    }
}
