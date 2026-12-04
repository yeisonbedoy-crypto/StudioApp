package com.yeison.studioapp.data.network

import com.yeison.studioapp.data.local.AnalisisEntity
import com.yeison.studioapp.data.local.EstadoSitio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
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
    /** Mide si el sitio responde y cuánto tarda (estado, ms y caducidad SSL). */
    suspend fun comprobar(url: String): ResultadoComprobacion

    /**
     * Sprint 13: analiza la salud web de la página (tecnología, SEO, seguridad, accesibilidad).
     * Va aparte de [comprobar] para no mezclar nuestro propio tráfico con la medición de los ms.
     * Null si no se pudo analizar. Por defecto no analiza (los dobles de prueba antiguos no lo necesitan).
     */
    suspend fun analizar(url: String): AnalisisEntity? = null

    /**
     * Sprint 15: descarga el favicon de la web y lo devuelve como PNG cuadrado, o null si no tiene
     * o no se pudo leer. Por defecto no descarga nada (los dobles de prueba no lo necesitan).
     */
    suspend fun favicon(url: String): ByteArray? = null
}

/**
 * Implementación real con HttpURLConnection (librería estándar, sin Retrofit).
 *
 * - Es "main-safe": hace la petición dentro de withContext(Dispatchers.IO). Si se hiciera en el hilo
 *   principal, Android lanzaría NetworkOnMainThreadException.
 * - [comprobar] solo mide el tiempo hasta recibir el código de respuesta; no descarga la página.
 * - Sprint 13, [analizar]: GET aparte que lee las cabeceras y el HTML (máx. 1,5 MB), más tres peticiones
 *   pequeñas: robots.txt, el sitemap y un HEAD a la versión http://. Si alguna falla, ese dato queda
 *   "sin comprobar" (null).
 * - Sprint 15, [favicon]: lee el HTML, elige el mejor icono con [Favicons] y lo convierte con
 *   [RasterizadorIcono]. Solo se llama si el sitio no tiene icono o tiene más de 7 días.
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

    /**
     * Sprint 13: descarga la página y la analiza. Cualquier fallo devuelve null: el análisis es un extra
     * y nunca debe marcar el sitio como caído.
     */
    override suspend fun analizar(url: String): AnalisisEntity? = withContext(Dispatchers.IO) {
        var conexion: HttpURLConnection? = null
        try {
            conexion = abrir(url).apply { connectTimeout = timeoutMs; readTimeout = timeoutMs }
            if (conexion.responseCode in 200..299) analizarPagina(conexion) else null
        } catch (e: Exception) {
            null
        } finally {
            conexion?.disconnect()
        }
    }

    private fun analizarPagina(conexion: HttpURLConnection): AnalisisEntity? = try {
        val html = leerTexto(conexion, MAX_HTML)
        // URL final tras las redirecciones (p. ej. yeistudio.com → www.yeistudio.com).
        val final = conexion.url
        val origen = "${final.protocol}://${final.authority}"
        // HttpURLConnection guarda la línea de estado ("HTTP/1.1 200 OK") con clave null: se descarta.
        val cabeceras = buildMap { conexion.headerFields.forEach { (k: String?, v) -> if (k != null) put(k, v) } }
        val robots = pedir("$origen/robots.txt")
        val robotsValido = robots?.let { (c, cuerpo) -> AnalizadorWeb.esRobotsValido(c, cuerpo) }
        // Si robots.txt anuncia el sitemap (p. ej. sitemap-index.xml en Astro) se usa esa URL.
        val urlSitemap = robots?.takeIf { robotsValido == true }?.second?.let(AnalizadorWeb::sitemapDeRobots)
            ?: "$origen/sitemap.xml"
        AnalizadorWeb.analizar(cabeceras, html).copy(
            tieneRobots = robotsValido,
            tieneSitemap = pedir(urlSitemap)?.let { (c, cuerpo) -> AnalizadorWeb.esSitemapValido(c, cuerpo) },
            redirigeHttps = comprobarRedireccionHttps(final.host)
        )
    } catch (e: Exception) {
        null
    }

    override suspend fun favicon(url: String): ByteArray? = withContext(Dispatchers.IO) {
        var conexion: HttpURLConnection? = null
        try {
            conexion = abrir(url)
            if (conexion.responseCode !in 200..299) return@withContext null
            val html = leerTexto(conexion, MAX_HTML)
            // Se prueban como mucho 4 iconos: si el mejor falla (404, formato raro), se pasa al siguiente.
            Favicons.candidatos(html, conexion.url.toString())
                .take(MAX_INTENTOS_ICONO)
                .firstNotNullOfOrNull(::descargarIcono)
        } catch (e: Exception) {
            null
        } finally {
            conexion?.disconnect()
        }
    }

    /** Descarga un icono (máx. 512 KB) y lo convierte a PNG; null si no es una imagen válida. */
    private fun descargarIcono(url: String): ByteArray? {
        var c: HttpURLConnection? = null
        return try {
            c = abrir(url)
            if (c.responseCode !in 200..299) return null
            val bytes = leerBytes(c, MAX_ICONO)
            if (bytes.isEmpty()) return null
            RasterizadorIcono.aPng(bytes, Favicons.esSvg(c.contentType, url, bytes))
        } catch (e: Exception) {
            null
        } finally {
            c?.disconnect()
        }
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

    /**
     * ¿http://host/ redirige a https://? Se pregunta con un `HEAD` por un Socket al puerto 80.
     *
     * Por qué un Socket: desde Android 9, HttpURLConnection bloquea el tráfico sin cifrar
     * ("cleartext") y daría siempre error. Permitirlo en toda la app (network security config)
     * rebajaría la seguridad de todas sus conexiones solo para esta comprobación. El Socket envía
     * una única línea HEAD, sin datos del usuario, y solo lee el código y la cabecera Location.
     */
    private fun comprobarRedireccionHttps(host: String): Boolean? = try {
        Socket().use { socket ->
            socket.connect(InetSocketAddress(host, 80), TIMEOUT_EXTRA_MS)
            socket.soTimeout = TIMEOUT_EXTRA_MS
            socket.getOutputStream().apply {
                write("HEAD / HTTP/1.1\r\nHost: $host\r\nUser-Agent: StudioApp-Monitor/1.0\r\nConnection: close\r\n\r\n".toByteArray())
                flush()
            }
            val cabecera = socket.getInputStream().bufferedReader().readText().take(8_192)
            AnalizadorWeb.leerRespuestaCruda(cabecera)?.let { (codigo, location) ->
                AnalizadorWeb.redirigeAHttps(codigo, location)
            }
        }
    } catch (e: Exception) {
        null
    }

    private fun abrir(url: String, seguirRedirecciones: Boolean = true): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_EXTRA_MS
            readTimeout = TIMEOUT_EXTRA_MS
            instanceFollowRedirects = seguirRedirecciones
            setRequestProperty("User-Agent", "StudioApp-Monitor/1.0")
        }

    /** Lee como mucho [maximo] bytes del cuerpo (una web enorme no debe llenar la memoria). */
    private fun leerTexto(conexion: HttpURLConnection, maximo: Int): String =
        String(leerBytes(conexion, maximo), Charsets.UTF_8)

    private fun leerBytes(conexion: HttpURLConnection, maximo: Int): ByteArray =
        conexion.inputStream.use { entrada ->
            val buffer = ByteArray(maximo)
            var leidos = 0
            while (leidos < maximo) {
                val n = entrada.read(buffer, leidos, maximo - leidos)
                if (n < 0) break
                leidos += n
            }
            buffer.copyOf(leidos)
        }

    companion object {
        /** Máximo de HTML que se descarga para analizar (las webs del autor pesan 40-220 KB). */
        private const val MAX_HTML = 1_500_000

        /** Sprint 15: tamaño máximo de un icono y cuántos se prueban antes de rendirse. */
        private const val MAX_ICONO = 512 * 1024
        private const val MAX_INTENTOS_ICONO = 4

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
