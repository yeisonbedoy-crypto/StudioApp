package com.yeison.studioapp.data.network

import com.yeison.studioapp.data.local.EstadoSitio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.cert.X509Certificate
import java.time.ZoneOffset
import java.util.Date
import javax.net.ssl.HttpsURLConnection

/**
 * Resultado de comprobar un sitio.
 *
 * @property estado semáforo (OK, LENTO, CAÍDO).
 * @property tiempoMs tiempo de respuesta; null si no respondió.
 * @property sslCaducaEpochDay caducidad del certificado leída en la propia petición (Sprint 11);
 *           null si el sitio es http:// o no se pudo leer.
 */
data class ResultadoComprobacion(
    val estado: EstadoSitio,
    val tiempoMs: Int?,
    val sslCaducaEpochDay: Long? = null
)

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
            clasificar(codigo, ms).copy(sslCaducaEpochDay = leerCaducidadSsl(conexion))
        } catch (e: IOException) {
            // No resuelve el dominio, no conecta o se agota el tiempo: el sitio no responde.
            ResultadoComprobacion(EstadoSitio.CAIDO, null)
        } catch (e: IllegalArgumentException) {
            ResultadoComprobacion(EstadoSitio.CAIDO, null)
        } finally {
            conexion?.disconnect()
        }
    }

    /**
     * Sprint 11: en una conexión https, el servidor ya nos ha enviado su certificado durante el
     * "handshake" TLS, así que leer su fecha de caducidad no cuesta ninguna petición extra.
     * El primer certificado de la cadena es el del propio sitio (los siguientes son de las
     * autoridades que lo firman). Si algo falla, se devuelve null y se conserva el valor anterior.
     */
    private fun leerCaducidadSsl(conexion: HttpURLConnection): Long? {
        val https = conexion as? HttpsURLConnection ?: return null
        return try {
            (https.serverCertificates.firstOrNull() as? X509Certificate)?.notAfter?.let(::aEpochDay)
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        /** Convierte la fecha `notAfter` del certificado al formato de SitioEntity (días desde 1970, UTC). */
        fun aEpochDay(fecha: Date): Long =
            fecha.toInstant().atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()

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
