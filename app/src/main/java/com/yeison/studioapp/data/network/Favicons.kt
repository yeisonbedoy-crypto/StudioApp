package com.yeison.studioapp.data.network

import java.net.URI
import kotlin.math.max

/**
 * Sprint 15: elige el favicon de una web a partir de su HTML. Lógica pura (sin Android), con tests.
 *
 * Una web declara sus iconos con etiquetas `<link rel="icon" …>` o `<link rel="apple-touch-icon" …>`,
 * a menudo varios (un .ico de 32 px, un PNG de 192 px, un SVG…). Para una tarjeta de 44 dp hace falta
 * uno nítido, así que se ordenan de mejor a peor:
 *
 *  1. PNG (u otro formato de mapa de bits) de 96 px o más: cuanto más grande, mejor (hasta 512).
 *     `apple-touch-icon` sin `sizes` cuenta como 180 px, que es su tamaño estándar.
 *  2. SVG: se ve nítido a cualquier tamaño, pero algunos usan funciones que no todos los dibujantes
 *     entienden, por eso va detrás de un PNG grande.
 *  3. Mapas de bits pequeños (48-95 px) y, al final, los de tamaño desconocido o diminuto (.ico de 16-32 px).
 *  4. Si la web no declara nada: `/favicon.ico`, la ubicación clásica que buscan los navegadores.
 *
 * Así quedan las 6 webs del autor (revisadas el 04/12): yeistudio y emekicafes → apple-touch-icon
 * de 180 px; dragocafe y cerrajeroeficaz24h → PNG de 192 px; keyroncerrajeros y renovaexp → SVG
 * (no publican otro).
 */
object Favicons {

    /** Lado en píxeles del PNG que se guarda (44 dp en un móvil de densidad 2-3x ≈ 88-132 px). */
    const val LADO_PX = 96

    /** Un icono declarado en el HTML. [tamano] en px; null si no lo indica o es "any". */
    data class Candidato(val url: String, val svg: Boolean, val tamano: Int?, val puntos: Int)

    /** URLs de los iconos, de mejor a peor, sin repetidas y terminando en /favicon.ico. */
    fun candidatos(html: String, urlPagina: String): List<String> {
        val base = try { conBarra(URI(urlPagina)) } catch (e: Exception) { return emptyList() }
        val declarados = ETIQUETA_LINK.findAll(html)
            .mapNotNull { leerEtiqueta(it.value, base) }
            .sortedByDescending { it.puntos }
            .map { it.url }
        val porDefecto = resolver(base, "/favicon.ico")
        return (declarados + listOfNotNull(porDefecto)).distinct().toList()
    }

    /** Convierte una etiqueta `<link>` en candidato, o null si no es un icono o su URL no sirve. */
    fun leerEtiqueta(etiqueta: String, base: URI): Candidato? {
        val atributos = ATRIBUTO.findAll(etiqueta).associate { m ->
            m.groupValues[1].lowercase() to (m.groups[3] ?: m.groups[4] ?: m.groups[5])!!.value
        }
        val rel = atributos["rel"]?.lowercase()?.split(Regex("\\s+")) ?: return null
        val apple = rel.any { it.startsWith("apple-touch-icon") }
        // "mask-icon" (Safari) es una silueta de un solo color: no sirve como icono a color.
        if (!apple && "icon" !in rel) return null
        val href = atributos["href"]?.trim()?.replace("&amp;", "&")?.takeIf { it.isNotEmpty() } ?: return null
        val url = resolver(base, href) ?: return null

        val tipo = atributos["type"]?.lowercase().orEmpty()
        val svg = "svg" in tipo || url.substringBefore('?').lowercase().endsWith(".svg")
        val tamano = mayorTamano(atributos["sizes"]) ?: if (apple) TAMANO_APPLE else null
        return Candidato(url, svg, tamano, puntuar(svg, tamano))
    }

    /** "16x16 32x32" → 32; "any" o vacío → null. */
    fun mayorTamano(sizes: String?): Int? =
        sizes?.let { Regex("(\\d+)\\s*[xX]\\s*(\\d+)").findAll(it).map { m -> max(m.groupValues[1].toInt(), m.groupValues[2].toInt()) }.maxOrNull() }

    /** Orden de preferencia explicado en la cabecera del objeto. */
    fun puntuar(svg: Boolean, tamano: Int?): Int = when {
        svg -> 250
        tamano != null && tamano >= 96 -> 300 + minOf(tamano, 512) / 10
        tamano != null && tamano >= 48 -> 200 + tamano
        else -> 100 + (tamano ?: 0)
    }

    /** ¿El contenido descargado es un SVG? (por el tipo que envía el servidor o por cómo empieza). */
    fun esSvg(tipoContenido: String?, url: String, inicio: ByteArray): Boolean {
        if (tipoContenido?.contains("svg", ignoreCase = true) == true) return true
        if (url.substringBefore('?').lowercase().endsWith(".svg")) return true
        val texto = String(inicio, 0, minOf(inicio.size, 256), Charsets.UTF_8).trimStart().lowercase()
        return texto.startsWith("<svg") || (texto.startsWith("<?xml") && "<svg" in texto)
    }

    /**
     * "https://keyroncerrajeros.es" (sin "/" final) → "https://keyroncerrajeros.es/". Sin esto, la clase
     * URI de Java une mal las rutas relativas: resolve("favicon.svg") daba "https://keyroncerrajeros.esfavicon.svg"
     * (fallo encontrado al probar con las webs reales).
     */
    private fun conBarra(uri: URI): URI = if (uri.rawPath.isNullOrEmpty()) uri.resolve("/") else uri

    /** URL absoluta http(s), o null (data:, javascript:, URL mal escrita…). */
    private fun resolver(base: URI, href: String): String? = try {
        val absoluta = base.resolve(href.replace(" ", "%20"))
        if (absoluta.scheme?.lowercase() in setOf("http", "https")) absoluta.toString() else null
    } catch (e: Exception) {
        null
    }

    /** Tamaño estándar de un apple-touch-icon cuando la web no indica `sizes`. */
    private const val TAMANO_APPLE = 180

    private val ETIQUETA_LINK = Regex("<link\\b[^>]*>", RegexOption.IGNORE_CASE)

    /** nombre="valor", nombre='valor' o nombre=valor (sin comillas). */
    private val ATRIBUTO = Regex("([a-zA-Z-]+)\\s*=\\s*(\"([^\"]*)\"|'([^']*)'|([^\\s\"'>]+))")
}
