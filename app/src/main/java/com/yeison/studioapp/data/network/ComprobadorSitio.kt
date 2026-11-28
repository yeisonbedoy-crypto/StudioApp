package com.yeison.studioapp.data.network

import com.yeison.studioapp.data.local.EstadoSitio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Resultado de comprobar un sitio: estado del semáforo y tiempo de respuesta (null si no respondió). */
data class ResultadoComprobacion(val estado: EstadoSitio, val tiempoMs: Int?)

/**
 * Comprueba si un sitio responde. Es una interfaz para poder sustituirla por una falsa en los tests
 * (los tests no deben depender de internet).
 */
fun interface ComprobadorSitio {
    suspend fun comprobar(url: String): ResultadoComprobacion
}

/**
 * Implementación real con HttpURLConnection (librería estándar, sin Retrofit).
 *
 * - Es "main-safe": hace la petición dentro de withContext(Dispatchers.IO). Si se hiciera en el hilo
 *   principal, Android lanzaría NetworkOnMainThreadException.
 * - Solo mide el tiempo hasta recibir el código de respuesta; no descarga la página.
 * - Necesita el permiso INTERNET (declarado en el Manifest desde el Sprint 0).
 */
class HttpComprobadorSitio(
    private val timeoutMs: Int = 8_000
) : ComprobadorSitio {

    override suspend fun comprobar(url: String): ResultadoComprobacion = withContext(Dispatchers.IO) {
        var conexion: HttpURLConnection? = null
        try {
            val inicio = System.nanoTime()
            conexion = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "StudioApp-Monitor/1.0")
            }
            val codigo = conexion.responseCode
            val ms = ((System.nanoTime() - inicio) / 1_000_000).toInt()
            clasificar(codigo, ms)
        } catch (e: IOException) {
            // No resuelve el dominio, no conecta o se agota el tiempo: el sitio no responde.
            ResultadoComprobacion(EstadoSitio.CAIDO, null)
        } catch (e: IllegalArgumentException) {
            ResultadoComprobacion(EstadoSitio.CAIDO, null)
        } finally {
            conexion?.disconnect()
        }
    }

    companion object {
        /** A partir de este tiempo se considera que el sitio va lento (ámbar). */
        const val UMBRAL_LENTO_MS = 1_000

        /**
         * Traduce el código HTTP y el tiempo a un estado del semáforo:
         * - 5xx → CAÍDO (el servidor falla).
         * - Cualquier otra respuesta (2xx, 3xx, 4xx) → el servidor está vivo: OK, o LENTO si tardó mucho.
         */
        fun clasificar(codigoHttp: Int, tiempoMs: Int): ResultadoComprobacion = when {
            codigoHttp >= 500 -> ResultadoComprobacion(EstadoSitio.CAIDO, tiempoMs)
            tiempoMs > UMBRAL_LENTO_MS -> ResultadoComprobacion(EstadoSitio.LENTO, tiempoMs)
            else -> ResultadoComprobacion(EstadoSitio.OK, tiempoMs)
        }
    }
}
