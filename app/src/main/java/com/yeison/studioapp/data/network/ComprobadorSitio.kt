package com.yeison.studioapp.data.network

import com.yeison.studioapp.data.local.AnalisisEntity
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
 * @property analisis salud web de la página (Sprint 13); null si no respondió o no se pudo analizar.
 */
data class ResultadoComprobacion(
    val estado: EstadoSitio,
    val tiempoMs: Int?,
    val sslCaducaEpochDay: Long? = null,
    val analisis: AnalisisEntity? = null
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
 * - Mide el tiempo hasta recibir el código de respuesta (igual que antes del Sprint 13).
 * - Sprint 13: después lee las cabeceras y el HTML (máx. 1,5 MB) para el análisis de salud web,
 *   y hace tres peticiones pequeñas: robots.txt, sitemap.xml y la versión http://. Si alguna falla,
 *   ese dato queda "sin comprobar" (null) y el estado del sitio no cambia.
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
            clasificar(codigo, ms).copy(
                sslCaducaEpochDay = leerCaducidadSsl(conexion),
                analisis = if (codigo in 200..299) analizar(conexion) else null
            )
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

    /**
     * Sprint 13: analiza la página ya abierta y completa los datos que necesitan otra petición.
     * Cualquier fallo aquí devuelve null: el análisis es un extra y nunca debe marcar el sitio como caído.
     */
    private fun analizar(conexion: HttpURLConnection): AnalisisEntity? = try {
        val html = leerTexto(conexion, MAX_HTML)
        // URL final tras las redirecciones (p. ej. yeistudio.com → www.yeistudio.com).
        val final = conexion.url
        val origen = "${final.protocol}://${final.authority}"
        // HttpURLConnection guarda la línea de estado ("HTTP/1.1 200 OK") con clave null: se descarta.
        val cabeceras = buildMap { conexion.headerFields.forEach { (k: String?, v) -> if (k != null) put(k, v) } }
        AnalizadorWeb.analizar(cabeceras, html).copy(
            tieneRobots = pedir("$origen/robots.txt")?.let { (c, cuerpo) -> AnalizadorWeb.esRobotsValido(c, cuerpo) },
            tieneSitemap = pedir("$origen/sitemap.xml")?.let { (c, cuerpo) -> AnalizadorWeb.esSitemapValido(c, cuerpo) },
            redirigeHttps = comprobarRedireccionHttps(final.host)
        )
    } catch (e: Exception) {
        null
    }

    /** GET corto: devuelve (código, primeros 64 KB del cuerpo) o null si falla la red. */
    private fun pedir(url: String): Pair<Int, String>? {
        var c: HttpURLConnection? = null
        return try {
            c = abrir(url, seguirRedirecciones = true)
            val codigo = c.responseCode
            codigo to (if (codigo in 200..299) leerTexto(c, 64 * 1024) else "")
        } catch (e: Exception) {
            null
        } finally {
            c?.disconnect()
        }
    }

    /** Pide http://host/ SIN seguir redirecciones para ver si el servidor manda a https. */
    private fun comprobarRedireccionHttps(host: String): Boolean? {
        var c: HttpURLConnection? = null
        return try {
            c = abrir("http://$host/", seguirRedirecciones = false)
            AnalizadorWeb.redirigeAHttps(c.responseCode, c.getHeaderField("Location"))
        } catch (e: Exception) {
            null
        } finally {
            c?.disconnect()
        }
    }

    private fun abrir(url: String, seguirRedirecciones: Boolean): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_EXTRA_MS
            readTimeout = TIMEOUT_EXTRA_MS
            instanceFollowRedirects = seguirRedirecciones
            setRequestProperty("User-Agent", "StudioApp-Monitor/1.0")
        }

    /** Lee como mucho [maximo] bytes del cuerpo (una web enorme no debe llenar la memoria). */
    private fun leerTexto(conexion: HttpURLConnection, maximo: Int): String =
        conexion.inputStream.use { entrada ->
            val buffer = ByteArray(maximo)
            var leidos = 0
            while (leidos < maximo) {
                val n = entrada.read(buffer, leidos, maximo - leidos)
                if (n < 0) break
                leidos += n
            }
            String(buffer, 0, leidos, Charsets.UTF_8)
        }

    companion object {
        /** Máximo de HTML que se descarga para analizar (las webs del autor pesan 40-220 KB). */
        private const val MAX_HTML = 1_500_000

        /** Las peticiones extra del análisis esperan menos que la comprobación principal. */
        private const val TIMEOUT_EXTRA_MS = 5_000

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
