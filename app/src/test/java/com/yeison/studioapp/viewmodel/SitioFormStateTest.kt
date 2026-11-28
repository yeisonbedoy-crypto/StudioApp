package com.yeison.studioapp.viewmodel

import com.yeison.studioapp.data.local.SitioEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Reglas de validación del formulario (fase 2: botón Guardar deshabilitado si no es válido). */
class SitioFormStateTest {

    private val valido = SitioFormState(nombre = "tienda-ana.es", url = "https://tienda-ana.es")

    @Test
    fun formularioMinimoConNombreYUrlHttps_esValido() {
        assertTrue(valido.esValido)
    }

    @Test
    fun nombreVacio_noEsValido() {
        assertFalse(valido.copy(nombre = "   ").esValido)
    }

    @Test
    fun urlSinHttps_oSinDominio_noEsValida() {
        assertFalse(valido.copy(url = "http://tienda-ana.es").urlValida)
        assertFalse(valido.copy(url = "tienda-ana.es").urlValida)
        assertFalse(valido.copy(url = "https://localhost").urlValida)
    }

    @Test
    fun fechaMalEscrita_noEsValida_peroVaciaSi() {
        assertFalse(valido.copy(sslCaduca = "15/03/2027").esValido)
        assertFalse(valido.copy(dominioCaduca = "2027-13-01").esValido)
        assertTrue(valido.copy(sslCaduca = "", dominioCaduca = "").esValido)
        assertTrue(valido.copy(sslCaduca = "2027-03-15").esValido)
    }

    @Test
    fun aEntidad_convierteFechasYQuitaEspacios() {
        val entidad = valido.copy(nombre = "  tienda-ana.es ", sslCaduca = "2027-03-15").aEntidad()
        assertEquals("tienda-ana.es", entidad.nombre)
        assertEquals(LocalDate.of(2027, 3, 15).toEpochDay(), entidad.sslCaducaEpochDay)
        assertNull(entidad.dominioCaducaEpochDay)
    }

    @Test
    fun desdeEntidad_yVuelta_conservaLosDatos() {
        val original = SitioEntity(
            id = 7, nombre = "app-reservas.io", url = "https://app-reservas.io",
            sslCaducaEpochDay = LocalDate.of(2026, 12, 7).toEpochDay(), ultimoDeploy = "v1.4.2"
        )
        val form = SitioFormState.desdeEntidad(original)
        assertTrue(form.esEdicion)
        assertEquals("2026-12-07", form.sslCaduca)
        assertEquals(original, form.aEntidad())
    }
}
