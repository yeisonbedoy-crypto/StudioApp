package com.yeison.studioapp.data

import com.yeison.studioapp.data.local.AnalisisEntity
import com.yeison.studioapp.data.network.Arreglos
import com.yeison.studioapp.data.network.FormatoArreglo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Sprint 16: generación del arreglo de cabeceras. Los casos son los de las webs del autor
 * (04/12/2026): cinco solo enviaban HSTS y renovaexp.org las seis.
 */
class ArreglosTest {

    /** Como keyroncerrajeros.es, yeistudio.com, emekicafes.com, dragocafe.es y cerrajeroeficaz24h.com. */
    private val soloHsts = AnalisisEntity(hosting = "Vercel", cabecerasSeguridad = "strict-transport-security")

    @Test
    fun vercel_soloHsts_generaVercelJsonConLas4QueFaltan() {
        val arreglo = Arreglos.cabeceras(soloHsts)!!
        assertEquals(FormatoArreglo.VERCEL_JSON, arreglo.formato)
        assertEquals(
            listOf("X-Content-Type-Options", "X-Frame-Options", "Referrer-Policy", "Permissions-Policy"),
            arreglo.cabeceras
        )
        assertTrue(arreglo.faltaCsp)
        assertEquals(
            """
            {
              "headers": [
                {
                  "source": "/(.*)",
                  "headers": [
                    { "key": "X-Content-Type-Options", "value": "nosniff" },
                    { "key": "X-Frame-Options", "value": "SAMEORIGIN" },
                    { "key": "Referrer-Policy", "value": "strict-origin-when-cross-origin" },
                    { "key": "Permissions-Policy", "value": "camera=(), microphone=(), geolocation=()" }
                  ]
                }
              ]
            }
            """.trimIndent(),
            arreglo.codigo
        )
    }

    @Test
    fun renovaexp_conLasSeis_noHayArreglo() {
        val todas = AnalisisEntity(
            hosting = "Vercel",
            cabecerasSeguridad = "strict-transport-security,content-security-policy,x-frame-options," +
                "x-content-type-options,referrer-policy,permissions-policy"
        )
        assertNull(Arreglos.cabeceras(todas))
    }

    @Test
    fun soloFaltaLaCsp_noSeGeneraNada() {
        // La CSP depende de cada web: no hay nada seguro que copiar.
        val sinCsp = AnalisisEntity(
            hosting = "Vercel",
            cabecerasSeguridad = "strict-transport-security,x-frame-options,x-content-type-options," +
                "referrer-policy,permissions-policy"
        )
        assertNull(Arreglos.cabeceras(sinCsp))
    }

    @Test
    fun conCspPeroSinLasDemas_noAvisaDeLaCsp() {
        val conCsp = AnalisisEntity(hosting = "Vercel", cabecerasSeguridad = "content-security-policy")
        val arreglo = Arreglos.cabeceras(conCsp)!!
        assertFalse(arreglo.faltaCsp)
        assertEquals(5, arreglo.cabeceras.size)                    // incluida HSTS, que tampoco tenía
        assertTrue(arreglo.codigo.contains("\"Strict-Transport-Security\", \"value\": \"max-age=63072000\""))
    }

    @Test
    fun netlify_generaArchivoHeaders() {
        val arreglo = Arreglos.cabeceras(soloHsts.copy(hosting = "Netlify"))!!
        assertEquals(FormatoArreglo.NETLIFY_HEADERS, arreglo.formato)
        assertEquals(
            "/*\n" +
                "  X-Content-Type-Options: nosniff\n" +
                "  X-Frame-Options: SAMEORIGIN\n" +
                "  Referrer-Policy: strict-origin-when-cross-origin\n" +
                "  Permissions-Policy: camera=(), microphone=(), geolocation=()",
            arreglo.codigo
        )
    }

    @Test
    fun otroHostingODesconocido_generaLista() {
        val apache = Arreglos.cabeceras(soloHsts.copy(hosting = "Apache"))!!
        assertEquals(FormatoArreglo.LISTA, apache.formato)
        assertEquals("X-Content-Type-Options: nosniff", apache.codigo.lines().first())
        assertEquals(FormatoArreglo.LISTA, Arreglos.formatoPara(null))
    }

    @Test
    fun noRepiteLasQueYaTiene_aunqueVenganEnMayusculas() {
        val arreglo = Arreglos.cabeceras(
            AnalisisEntity(hosting = "Vercel", cabecerasSeguridad = "Strict-Transport-Security,X-Frame-Options")
        )!!
        assertFalse("X-Frame-Options" in arreglo.cabeceras)
        assertFalse("Strict-Transport-Security" in arreglo.cabeceras)
        assertEquals(3, arreglo.cabeceras.size)
    }
}
