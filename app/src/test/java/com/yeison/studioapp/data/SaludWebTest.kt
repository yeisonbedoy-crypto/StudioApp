package com.yeison.studioapp.data

import com.yeison.studioapp.data.local.AnalisisEntity
import com.yeison.studioapp.data.network.AnalizadorWeb
import com.yeison.studioapp.data.network.BloqueSalud
import com.yeison.studioapp.data.network.Problema
import com.yeison.studioapp.data.network.SaludWeb
import com.yeison.studioapp.data.network.TipoProblema
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Sprint 13: análisis de "salud web" (lógica pura, sin red).
 * Los HTML de ejemplo imitan lo que se encontró en las webs reales del autor el 30/11.
 */
class SaludWebTest {

    /** Página "de libro": todo lo que se comprueba está presente. */
    private val htmlCompleto = """
        <!doctype html><html lang="es"><head>
        <meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Cerrajero en Reus 24 h | Cerrajero Eficaz</title>
        <meta name="description" content="Atención en Reus y comarca">
        <meta property="og:image" content="https://ejemplo.es/og.jpg">
        <link rel="stylesheet" href="/_next/static/css/app.css">
        <script type="application/ld+json">{"@context":"https://schema.org","@type":"Locksmith","address":{"@type":"PostalAddress"}}</script>
        </head><body style="--tw-ring-color:red">
        <img src="a.webp" alt="Llave"><img alt="" src="b.webp">
        <script id="__NEXT_DATA__" type="application/json">{}</script>
        </body></html>
    """.trimIndent()

    private val cabecerasCompletas = mapOf(
        "Server" to listOf("Vercel"),
        "Strict-Transport-Security" to listOf("max-age=63072000"),
        "Content-Security-Policy" to listOf("default-src 'self'"),
        "X-Frame-Options" to listOf("DENY"),
        "X-Content-Type-Options" to listOf("nosniff"),
        "Referrer-Policy" to listOf("strict-origin"),
        "Permissions-Policy" to listOf("camera=()")
    )

    // ---------- AnalizadorWeb ----------

    @Test
    fun analizar_paginaCompleta_leeTodo() {
        val a = AnalizadorWeb.analizar(cabecerasCompletas, htmlCompleto)
        assertEquals(listOf("Next.js", "React", "Tailwind CSS"), a.listaTecnologias)
        assertEquals("Vercel", a.hosting)
        assertEquals("Cerrajero en Reus 24 h | Cerrajero Eficaz", a.titulo)
        assertTrue(a.tieneDescripcion)
        assertTrue(a.tieneOgImagen)
        assertEquals(listOf("Locksmith", "PostalAddress"), a.listaSchema)
        assertEquals(6, a.listaCabeceras.size)
        assertEquals("es", a.idioma)
        assertTrue(a.tieneViewport)
        assertEquals(2, a.imagenes)
        assertEquals(0, a.imagenesSinAlt)   // alt="" cuenta: es la forma correcta de marcar una imagen decorativa
    }

    @Test
    fun analizar_paginaSinSeo_comoDragocafe() {
        val html = """<html><head><script src="https://unpkg.com/react@18.3.1/umd/react.production.min.js"></script></head>
            <body><img src="a.jpg"><img src="b.jpg" alt="Café"></body></html>"""
        val a = AnalizadorWeb.analizar(mapOf("x-vercel-id" to listOf("cdg1")), html)
        assertNull(a.titulo)
        assertFalse(a.tieneDescripcion)
        assertFalse(a.tieneOgImagen)
        assertNull(a.idioma)
        assertEquals(listOf("React"), a.listaTecnologias)
        assertEquals("Vercel", a.hosting)
        assertEquals(1, a.imagenesSinAlt)
    }

    @Test
    fun detectarTecnologias_porHuellasYGenerador() {
        assertEquals(listOf("Astro"), AnalizadorWeb.detectarTecnologias("""<script src="/_astro/index.js">"""))
        assertEquals(listOf("WordPress", "jQuery"),
            AnalizadorWeb.detectarTecnologias("""<link href="/wp-content/x.css"><script src="/wp-includes/js/jquery.min.js">"""))
        // El generador se añade si no se había detectado ya.
        assertEquals(listOf("Hugo"), AnalizadorWeb.detectarTecnologias("<html>", generador = "Hugo 0.120"))
        assertEquals(listOf("Astro"), AnalizadorWeb.detectarTecnologias("""<script src="/_astro/a.js">""", "Astro v4"))
    }

    @Test
    fun detectarHosting_porCabeceras() {
        assertEquals("Netlify", AnalizadorWeb.detectarHosting(mapOf("server" to listOf("Netlify"))))
        assertEquals("Cloudflare", AnalizadorWeb.detectarHosting(mapOf("cf-ray" to listOf("8a"))))
        assertEquals("nginx", AnalizadorWeb.detectarHosting(mapOf("server" to listOf("nginx/1.25"))))
        assertNull(AnalizadorWeb.detectarHosting(emptyMap()))
    }

    @Test
    fun robotsSitemapYRedireccion_noSeEnganan() {
        assertTrue(AnalizadorWeb.esRobotsValido(200, "User-agent: *\nAllow: /"))
        // Una SPA devuelve su index.html con 200 para cualquier ruta: no es un robots.txt.
        assertFalse(AnalizadorWeb.esRobotsValido(200, "<!doctype html><html>"))
        assertFalse(AnalizadorWeb.esRobotsValido(404, "User-agent: *"))
        assertTrue(AnalizadorWeb.esSitemapValido(200, """<?xml version="1.0"?><urlset xmlns="...">"""))
        assertFalse(AnalizadorWeb.esSitemapValido(200, "<html></html>"))
        assertTrue(AnalizadorWeb.redirigeAHttps(308, "https://ejemplo.es/"))
        assertFalse(AnalizadorWeb.redirigeAHttps(200, null))
        assertFalse(AnalizadorWeb.redirigeAHttps(301, "http://www.ejemplo.es/"))
    }

    // ---------- SaludWeb ----------

    @Test
    fun evaluar_paginaPerfecta_100SinProblemas() {
        val a = AnalizadorWeb.analizar(cabecerasCompletas, htmlCompleto)
            .copy(tieneRobots = true, tieneSitemap = true, redirigeHttps = true)
        val salud = SaludWeb.evaluar(a)
        assertEquals(100, salud.puntuacion)
        assertEquals(45, salud.porBloque[BloqueSalud.SEO])
        assertEquals(35, salud.porBloque[BloqueSalud.SEGURIDAD])
        assertEquals(20, salud.porBloque[BloqueSalud.ACCESIBILIDAD])
        assertTrue(salud.problemas.isEmpty())
    }

    @Test
    fun evaluar_listaLosProblemasConSuCantidad() {
        val a = AnalisisEntity(
            titulo = "x".repeat(70), tieneDescripcion = true, tieneOgImagen = true, tiposSchema = "Store",
            tieneRobots = true, tieneSitemap = false,
            cabecerasSeguridad = "strict-transport-security", redirigeHttps = true,
            idioma = "es", tieneViewport = true, imagenes = 70, imagenesSinAlt = 16
        )
        val salud = SaludWeb.evaluar(a)
        assertEquals(
            listOf(
                Problema(TipoProblema.TITULO_LARGO, 70),
                Problema(TipoProblema.SIN_SITEMAP),
                Problema(TipoProblema.FALTAN_CABECERAS, 5),
                Problema(TipoProblema.IMAGENES_SIN_ALT, 16)
            ),
            salud.problemas
        )
        // SEO 10+0+10+5+5+5+0 = 35 · Seguridad 5+5 = 10 · Accesibilidad 5+5+8 = 18
        assertEquals(35 + 10 + 18, salud.puntuacion)
    }

    @Test
    fun evaluar_loQueNoSePudoComprobar_niSumaNiEsProblema() {
        val salud = SaludWeb.evaluar(AnalisisEntity(tieneRobots = null, tieneSitemap = null, redirigeHttps = null))
        val tipos = salud.problemas.map { it.tipo }
        assertFalse(TipoProblema.SIN_ROBOTS in tipos)
        assertFalse(TipoProblema.SIN_SITEMAP in tipos)
        assertFalse(TipoProblema.SIN_REDIRECCION_HTTPS in tipos)
    }

    @Test
    fun puntosAlt_proporcional() {
        assertEquals(10, SaludWeb.puntosAlt(0, 0))
        assertEquals(10, SaludWeb.puntosAlt(12, 0))
        assertEquals(5, SaludWeb.puntosAlt(10, 5))
        assertEquals(0, SaludWeb.puntosAlt(3, 3))
    }

    @Test
    fun tailwindEnlazadoComoArchivo_seDetecta() {
        // keyroncerrajeros.es y cerrajeroeficaz24h.com lo enlazan así (encontrado en la verificación real).
        assertEquals(listOf("Tailwind CSS"), AnalizadorWeb.detectarTecnologias("""<link rel="stylesheet" href="./dist/tailwind.css"/>"""))
    }

    @Test
    fun sitemapDeRobots_yRespuestaCruda() {
        assertEquals(
            "https://emekicafes.com/sitemap-index.xml",
            AnalizadorWeb.sitemapDeRobots("User-agent: *\nAllow: /\n\nSitemap: https://emekicafes.com/sitemap-index.xml")
        )
        assertNull(AnalizadorWeb.sitemapDeRobots("User-agent: *"))
        assertEquals(
            308 to "https://www.yeistudio.com/",
            AnalizadorWeb.leerRespuestaCruda("HTTP/1.1 308 Permanent Redirect\r\nLocation: https://www.yeistudio.com/\r\n\r\n")
        )
        assertNull(AnalizadorWeb.leerRespuestaCruda("SSH-2.0-OpenSSH"))
    }
}

