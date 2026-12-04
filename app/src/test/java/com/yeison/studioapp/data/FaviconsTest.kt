package com.yeison.studioapp.data

import com.yeison.studioapp.data.network.Favicons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI

/**
 * Sprint 15: elección del favicon. Las etiquetas `<link>` son las que publicaban las 6 webs del autor
 * el 04/12/2026, copiadas tal cual.
 */
class FaviconsTest {

    @Test
    fun yeistudio_prefiereElAppleTouchIconDe180AlPngDe128() {
        val html = """
            <link rel="icon" href="/icon.png?icon.1qf0ruvkrxqv1.png" sizes="128x128" type="image/png"/>
            <link rel="apple-touch-icon" href="/apple-icon.png?apple-icon.3sa27xhs8hv1x.png" sizes="180x180" type="image/png"/>
        """
        val lista = Favicons.candidatos(html, "https://www.yeistudio.com/")
        assertEquals("https://www.yeistudio.com/apple-icon.png?apple-icon.3sa27xhs8hv1x.png", lista[0])
        assertEquals("https://www.yeistudio.com/icon.png?icon.1qf0ruvkrxqv1.png", lista[1])
        assertEquals("https://www.yeistudio.com/favicon.ico", lista.last())
    }

    @Test
    fun emekicafes_appleSinSizesCuentaComo180YVaAntesQueElSvgYElIco() {
        val html = """
            <link rel="icon" href="/favicon.ico" sizes="32x32">
            <link rel="icon" href="/favicon.svg" type="image/svg+xml">
            <link rel="apple-touch-icon" href="/apple-touch-icon.png">
        """
        assertEquals(
            listOf(
                "https://emekicafes.com/apple-touch-icon.png",
                "https://emekicafes.com/favicon.svg",
                "https://emekicafes.com/favicon.ico"     // declarado y por defecto: aparece una sola vez
            ),
            Favicons.candidatos(html, "https://emekicafes.com/")
        )
    }

    @Test
    fun dragocafe_eligeElPngDe192() {
        val html = """
            <link rel="icon" href="/favicon.ico" sizes="any">
            <link rel="icon" type="image/png" sizes="32x32" href="/favicon-32.png">
            <link rel="icon" type="image/png" sizes="192x192" href="/icon-192.png">
            <link rel="apple-touch-icon" href="/apple-touch-icon.png">
        """
        assertEquals("https://dragocafe.es/icon-192.png", Favicons.candidatos(html, "https://dragocafe.es/")[0])
    }

    @Test
    fun keyron_soloSvgConRutaRelativa() {
        val html = """<link rel="icon" href="favicon.svg" type="image/svg+xml">"""
        val lista = Favicons.candidatos(html, "https://keyroncerrajeros.es/")
        assertEquals(listOf("https://keyroncerrajeros.es/favicon.svg", "https://keyroncerrajeros.es/favicon.ico"), lista)
    }

    @Test
    fun keyron_urlDeLaPaginaSinBarraFinal() {
        // HttpURLConnection devuelve la URL tal cual se pidió, sin "/" si la web no redirige.
        val html = """<link rel="icon" href="favicon.svg" type="image/svg+xml">"""
        assertEquals("https://keyroncerrajeros.es/favicon.svg", Favicons.candidatos(html, "https://keyroncerrajeros.es")[0])
    }

    @Test
    fun cerrajeroEficaz_pngDe192AntesQueElSvg() {
        val html = """
            <link rel="icon" type="image/svg+xml" href="img/logo/favicon.svg"/>
            <link rel="icon" href="/favicon.ico" sizes="48x48"/>
            <link rel="icon" type="image/png" sizes="48x48" href="/img/logo/favicon-48.png"/>
            <link rel="icon" type="image/png" sizes="192x192" href="/img/logo/favicon-192.png"/>
        """
        val lista = Favicons.candidatos(html, "https://www.cerrajeroeficaz24h.com/")
        assertEquals("https://www.cerrajeroeficaz24h.com/img/logo/favicon-192.png", lista[0])
        assertEquals("https://www.cerrajeroeficaz24h.com/img/logo/favicon.svg", lista[1])
    }

    @Test
    fun sinIconosDeclarados_quedaSoloFaviconIco() {
        assertEquals(
            listOf("https://ejemplo.es/favicon.ico"),
            Favicons.candidatos("<html><head><title>Hola</title></head></html>", "https://ejemplo.es/blog/post")
        )
    }

    @Test
    fun leerEtiqueta_descartaLoQueNoEsUnIconoUtil() {
        val base = URI("https://ejemplo.es/")
        assertNull(Favicons.leerEtiqueta("""<link rel="stylesheet" href="/a.css">""", base))
        assertNull(Favicons.leerEtiqueta("""<link rel="mask-icon" href="/silueta.svg" color="#000">""", base))
        assertNull(Favicons.leerEtiqueta("""<link rel="icon" href="data:image/png;base64,AAAA">""", base))
        // "shortcut icon", comillas simples y &amp; en la URL
        val c = Favicons.leerEtiqueta("""<link rel='shortcut icon' href='/i.png?v=1&amp;x=2'>""", base)!!
        assertEquals("https://ejemplo.es/i.png?v=1&x=2", c.url)
        assertFalse(c.svg)
    }

    @Test
    fun mayorTamanoYPuntos() {
        assertEquals(32, Favicons.mayorTamano("16x16 32x32"))
        assertNull(Favicons.mayorTamano("any"))
        assertTrue(Favicons.puntuar(svg = false, tamano = 192) > Favicons.puntuar(svg = true, tamano = null))
        assertTrue(Favicons.puntuar(svg = true, tamano = null) > Favicons.puntuar(svg = false, tamano = 48))
        assertTrue(Favicons.puntuar(svg = false, tamano = 48) > Favicons.puntuar(svg = false, tamano = 32))
    }

    @Test
    fun esSvg_porTipoPorRutaOPorContenido() {
        assertTrue(Favicons.esSvg("image/svg+xml", "https://a.es/x", ByteArray(0)))
        assertTrue(Favicons.esSvg(null, "https://a.es/favicon.svg?v=2", ByteArray(0)))
        assertTrue(Favicons.esSvg("text/plain", "https://a.es/x", "  <svg xmlns=\"…\">".toByteArray()))
        assertFalse(Favicons.esSvg("image/png", "https://a.es/x.png", byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47)))
    }
}
