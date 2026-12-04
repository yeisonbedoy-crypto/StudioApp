package com.yeison.studioapp.data.network

import com.yeison.studioapp.data.local.AnalisisEntity

/** Dónde se pega el arreglo; depende del hosting detectado en el análisis. */
enum class FormatoArreglo {
    /** Bloque `headers` del archivo `vercel.json` (raíz del proyecto). */
    VERCEL_JSON,

    /** Archivo `_headers` de Netlify (carpeta que se publica). */
    NETLIFY_HEADERS,

    /** Lista "Nombre: valor" para configurarla en cualquier otro servidor o CDN. */
    LISTA
}

/**
 * Un arreglo listo para copiar.
 *
 * @property codigo texto exacto que se copia al portapapeles.
 * @property cabeceras nombres de las cabeceras que añade, en el orden del código.
 * @property faltaCsp true si la web tampoco tiene Content-Security-Policy, que no se incluye
 *           (ver [Arreglos]); la pantalla lo avisa.
 */
data class Arreglo(
    val formato: FormatoArreglo,
    val codigo: String,
    val cabeceras: List<String>,
    val faltaCsp: Boolean
)

/**
 * Sprint 16 · "Copiar arreglo": genera el código que añade las cabeceras de seguridad que le faltan
 * a una web. Lógica pura (sin Android), con tests, igual que [AnalizadorWeb] y [SaludWeb].
 *
 * Solo incluye las 5 cabeceras cuyo valor sirve para **cualquier** web (son los de renovaexp.org,
 * la web del autor que ya saca 35/35 en seguridad, con dos ajustes prudentes):
 *  - `Strict-Transport-Security: max-age=63072000` (2 años, el valor de Vercel). Sin `preload` ni
 *    `includeSubDomains`: esas dos opciones comprometen a todos los subdominios y no se deshacen rápido.
 *  - `X-Frame-Options: SAMEORIGIN` en lugar de `DENY`: impide igual que otra web meta la tuya en un
 *    iframe (clickjacking), pero no rompe los iframes de la propia web. Puntúa igual.
 *
 * **Content-Security-Policy no se genera:** es la lista de sitios desde los que la web puede cargar
 * scripts, fuentes o imágenes, y es distinta en cada web. Una genérica podría bloquear sus propios
 * recursos y dejarla rota. Se avisa con [Arreglo.faltaCsp] para escribirla a mano.
 */
object Arreglos {

    /** Clave (en minúscula, como en el análisis) → nombre con mayúsculas y valor seguro. */
    val VALORES_SEGUROS: Map<String, Pair<String, String>> = linkedMapOf(
        "strict-transport-security" to ("Strict-Transport-Security" to "max-age=63072000"),
        "x-content-type-options" to ("X-Content-Type-Options" to "nosniff"),
        "x-frame-options" to ("X-Frame-Options" to "SAMEORIGIN"),
        "referrer-policy" to ("Referrer-Policy" to "strict-origin-when-cross-origin"),
        "permissions-policy" to ("Permissions-Policy" to "camera=(), microphone=(), geolocation=()")
    )

    private const val CSP = "content-security-policy"

    /**
     * Arreglo de las cabeceras que faltan, o null si no falta ninguna de las 5 seguras
     * (si solo falta la CSP, no hay nada que se pueda generar automáticamente).
     */
    fun cabeceras(analisis: AnalisisEntity): Arreglo? {
        val presentes = analisis.listaCabeceras.map { it.lowercase() }.toSet()
        val faltan = VALORES_SEGUROS.filterKeys { it !in presentes }.values.toList()
        if (faltan.isEmpty()) return null
        val formato = formatoPara(analisis.hosting)
        val codigo = when (formato) {
            FormatoArreglo.VERCEL_JSON -> vercelJson(faltan)
            FormatoArreglo.NETLIFY_HEADERS -> netlifyHeaders(faltan)
            FormatoArreglo.LISTA -> faltan.joinToString("\n") { (nombre, valor) -> "$nombre: $valor" }
        }
        return Arreglo(formato, codigo, faltan.map { it.first }, faltaCsp = CSP !in presentes)
    }

    fun formatoPara(hosting: String?): FormatoArreglo = when (hosting) {
        "Vercel" -> FormatoArreglo.VERCEL_JSON
        "Netlify" -> FormatoArreglo.NETLIFY_HEADERS
        else -> FormatoArreglo.LISTA
    }

    /** `"source": "/(.*)"` aplica las cabeceras a todas las rutas de la web. */
    private fun vercelJson(cabeceras: List<Pair<String, String>>): String {
        val lineas = cabeceras.joinToString(",\n") { (nombre, valor) ->
            """        { "key": "${json(nombre)}", "value": "${json(valor)}" }"""
        }
        return """
            |{
            |  "headers": [
            |    {
            |      "source": "/(.*)",
            |      "headers": [
            |$lineas
            |      ]
            |    }
            |  ]
            |}
        """.trimMargin()
    }

    // La primera línea (barra + asterisco) significa "todas las rutas"; cada cabecera va sangrada debajo.
    // No se escribe aquí tal cual porque en Kotlin abriría un comentario anidado.
    private fun netlifyHeaders(cabeceras: List<Pair<String, String>>): String =
        "/*\n" + cabeceras.joinToString("\n") { (nombre, valor) -> "  $nombre: $valor" }

    /** Escapa comillas y barras para que el JSON sea válido aunque un valor las tuviera. */
    private fun json(texto: String): String = texto.replace("\\", "\\\\").replace("\"", "\\\"")
}
