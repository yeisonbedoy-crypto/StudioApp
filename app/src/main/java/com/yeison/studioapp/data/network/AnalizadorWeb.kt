package com.yeison.studioapp.data.network

import com.yeison.studioapp.data.local.AnalisisEntity

/**
 * Sprint 13 · Extrae los datos de "salud web" de una página a partir de sus cabeceras HTTP y su HTML.
 *
 * Es lógica **pura** (sin red ni Android): recibe textos y devuelve un [AnalisisEntity], así se prueba
 * con tests unitarios y HTML de ejemplo. Usa expresiones regulares en lugar de un parser HTML completo
 * (jsoup) para no añadir dependencias; basta para leer etiquetas `<head>` y atributos sencillos.
 *
 * Límite: analiza el HTML que envía el servidor. Una web que lo pinta todo con JavaScript puede
 * declarar menos cosas aquí que en el navegador.
 */
object AnalizadorWeb {

    /** Las 6 cabeceras de seguridad recomendadas (OWASP Secure Headers). */
    val CABECERAS_SEGURIDAD = listOf(
        "strict-transport-security",   // obliga a usar https en futuras visitas
        "content-security-policy",     // limita de dónde se cargan scripts (frena inyecciones XSS)
        "x-frame-options",             // impide meter la web en un iframe ajeno (clickjacking)
        "x-content-type-options",      // el navegador no "adivina" el tipo de archivo
        "referrer-policy",             // controla qué URL se envía a otras webs al pulsar un enlace
        "permissions-policy"           // restringe cámara, micrófono, geolocalización…
    )

    /** Huella → nombre de la tecnología. Se comprueban sobre el HTML. */
    private val HUELLAS_HTML: List<Pair<Regex, String>> = listOf(
        Regex("""/_next/|__NEXT_DATA__""") to "Next.js",
        Regex("""/_nuxt/|__NUXT__""") to "Nuxt",
        Regex("""/_astro/|<astro-island""") to "Astro",
        Regex("""___gatsby""") to "Gatsby",
        Regex("""__sveltekit|/_app/immutable/""") to "SvelteKit",
        Regex("""ng-version=""") to "Angular",
        Regex("""wp-content|wp-includes""") to "WordPress",
        Regex("""cdn\.shopify\.com""") to "Shopify",
        Regex("""static\.wixstatic\.com""") to "Wix",
        Regex("""<script[^>]+type="module"[^>]+src="[^"]*/assets/index-[\w-]+\.js""") to "Vite",
        Regex("""data-reactroot|react-dom|/_next/|__NEXT_DATA__|unpkg\.com/react@""") to "React",
        Regex("""data-v-[0-9a-f]{6,}|vue(\.runtime)?(\.global)?(\.prod)?\.js""") to "Vue",
        // Tailwind deja variables "--tw-" en el CSS en línea o se enlaza como "…/tailwind.css".
        Regex("""--tw-|tailwindcss|/?tailwind[\w.-]*\.css""") to "Tailwind CSS",
        Regex("""bootstrap(\.min)?\.(css|js)""") to "Bootstrap",
        Regex("""jquery(-[\d.]+)?(\.min)?\.js""") to "jQuery",
        Regex("""fonts\.googleapis\.com""") to "Google Fonts"
    )

    /**
     * Analiza la página.
     * @param cabeceras cabeceras de la respuesta (nombre en cualquier mayúscula → valores).
     * @param html cuerpo de la respuesta (puede venir recortado).
     */
    fun analizar(cabeceras: Map<String, List<String>>, html: String): AnalisisEntity {
        val h = cabeceras.mapKeys { it.key.lowercase() }
        val head = html.substringBefore("</head>", html)
        return AnalisisEntity(
            tecnologias = detectarTecnologias(html, generador(head)).joinToString(","),
            hosting = detectarHosting(h),
            titulo = Regex("""<title[^>]*>(.*?)</title>""", OPCIONES).find(head)
                ?.groupValues?.get(1)?.let(::limpiar)?.takeIf { it.isNotBlank() },
            tieneDescripcion = metaConContenido(head, "name", "description"),
            tieneOgImagen = metaConContenido(head, "property", "og:image"),
            tiposSchema = tiposSchema(html).joinToString(","),
            cabecerasSeguridad = CABECERAS_SEGURIDAD.filter { it in h }.joinToString(","),
            idioma = Regex("""<html[^>]*\slang=["']?([\w-]+)""", OPCIONES).find(html)?.groupValues?.get(1),
            tieneViewport = metaConContenido(head, "name", "viewport"),
            imagenes = Regex("""<img\b""", OPCIONES).findAll(html).count(),
            imagenesSinAlt = Regex("""<img\b(?![^>]*\balt=)[^>]*>""", OPCIONES).findAll(html).count()
        )
    }

    /** Tecnologías por huellas en el HTML + `<meta name="generator">` si la web lo declara. */
    fun detectarTecnologias(html: String, generador: String? = null): List<String> {
        val encontradas = HUELLAS_HTML.filter { (re, _) -> re.containsMatchIn(html) }.map { it.second }
        val delGenerador = generador?.substringBefore(' ')?.takeIf { g ->
            g.isNotBlank() && encontradas.none { it.equals(g, ignoreCase = true) }
        }
        return (encontradas + listOfNotNull(delGenerador)).distinct()
    }

    /** Hosting o CDN a partir de las cabeceras (nombres ya en minúscula). */
    fun detectarHosting(h: Map<String, List<String>>): String? {
        val server = h["server"]?.joinToString()?.lowercase().orEmpty()
        return when {
            "x-vercel-id" in h || "vercel" in server -> "Vercel"
            "x-nf-request-id" in h || "netlify" in server -> "Netlify"
            "cf-ray" in h || "cloudflare" in server -> "Cloudflare"
            "github.com" in server -> "GitHub Pages"
            "x-amz-cf-id" in h -> "Amazon CloudFront"
            "x-firebase-hosting" in h || "firebase" in server -> "Firebase Hosting"
            server.startsWith("nginx") -> "nginx"
            server.startsWith("apache") -> "Apache"
            server.startsWith("litespeed") -> "LiteSpeed"
            else -> null
        }
    }

    /** `robots.txt` válido: no es una página HTML de "no encontrado" y declara al menos un User-agent. */
    fun esRobotsValido(codigo: Int, cuerpo: String): Boolean =
        codigo == 200 && Regex("""(?im)^\s*user-agent\s*:""").containsMatchIn(cuerpo)

    /** `sitemap.xml` válido: XML con `<urlset>` o `<sitemapindex>` (las SPA devuelven su HTML para todo). */
    fun esSitemapValido(codigo: Int, cuerpo: String): Boolean =
        codigo == 200 && Regex("""<(urlset|sitemapindex)\b""", OPCIONES).containsMatchIn(cuerpo)

    /**
     * URL del sitemap declarada en robots.txt ("Sitemap: https://…"). Astro, por ejemplo, publica
     * sitemap-index.xml y no sitemap.xml; si robots.txt lo anuncia, se comprueba ese.
     */
    fun sitemapDeRobots(robots: String): String? =
        Regex("""(?im)^\s*sitemap\s*:\s*(\S+)""").find(robots)?.groupValues?.get(1)

    /**
     * Lee el código y la cabecera Location de una respuesta HTTP en texto plano
     * ("HTTP/1.1 308 Permanent Redirect\r\nLocation: https://…"). Null si no es una respuesta HTTP.
     */
    fun leerRespuestaCruda(texto: String): Pair<Int, String?>? {
        val codigo = Regex("""^HTTP/[\d.]+\s+(\d{3})""").find(texto)?.groupValues?.get(1)?.toInt() ?: return null
        val location = Regex("""(?im)^location\s*:\s*(\S+)""").find(texto)?.groupValues?.get(1)
        return codigo to location
    }

    /** http:// redirige a https:// si responde 301/302/307/308 con un Location https. */
    fun redirigeAHttps(codigo: Int, location: String?): Boolean =
        codigo in setOf(301, 302, 303, 307, 308) && location?.startsWith("https://", ignoreCase = true) == true

    // ---------- Ayudantes ----------

    private val OPCIONES = setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)

    private fun generador(head: String): String? =
        atributoDeMeta(head, "name", "generator")

    /** Valor de `content` de un `<meta {atributo}="{valor}">`, en cualquier orden de atributos. */
    private fun atributoDeMeta(head: String, atributo: String, valor: String): String? =
        Regex("""<meta\b[^>]*>""", OPCIONES).findAll(head).map { it.value }
            .firstOrNull { Regex("""\b$atributo=["']?${Regex.escape(valor)}["'\s>/]""", OPCIONES).containsMatchIn(it) }
            ?.let { Regex("""\bcontent=["']([^"']*)["']""", OPCIONES).find(it)?.groupValues?.get(1) }

    private fun metaConContenido(head: String, atributo: String, valor: String): Boolean =
        !atributoDeMeta(head, atributo, valor).isNullOrBlank()

    /** Tipos "@type" dentro de los bloques `<script type="application/ld+json">`. */
    private fun tiposSchema(html: String): List<String> =
        Regex("""<script[^>]+application/ld\+json[^>]*>(.*?)</script>""", OPCIONES).findAll(html)
            .flatMap { bloque -> Regex(""""@type"\s*:\s*"([A-Za-z]+)"""").findAll(bloque.groupValues[1]) }
            .map { it.groupValues[1] }
            .distinct()
            .toList()

    /** Quita espacios repetidos y las entidades HTML más comunes del título. */
    private fun limpiar(texto: String): String =
        texto.replace(Regex("""\s+"""), " ").trim()
            .replace("&amp;", "&").replace("&#x27;", "'").replace("&#39;", "'")
            .replace("&quot;", "\"").replace("&lt;", "<").replace("&gt;", ">")
}
