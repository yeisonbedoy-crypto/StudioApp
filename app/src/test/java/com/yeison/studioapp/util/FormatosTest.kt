package com.yeison.studioapp.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** Cálculos de fechas que se muestran en el Panel y el Detalle. */
class FormatosTest {

    private val hoy = LocalDate.of(2026, 11, 28)

    @Test
    fun diasHasta_cuentaDiasFuturosYPasados() {
        assertEquals(9, Formatos.diasHasta(hoy.plusDays(9).toEpochDay(), hoy))
        assertEquals(0, Formatos.diasHasta(hoy.toEpochDay(), hoy))
        assertEquals(-3, Formatos.diasHasta(hoy.minusDays(3).toEpochDay(), hoy))
    }

    @Test
    fun caducaPronto_usaElUmbralDe30Dias() {
        assertTrue(Formatos.caducaPronto(hoy.plusDays(30).toEpochDay(), hoy))
        assertFalse(Formatos.caducaPronto(hoy.plusDays(31).toEpochDay(), hoy))
        assertTrue(Formatos.caducaPronto(hoy.minusDays(1).toEpochDay(), hoy))   // ya caducado
        assertFalse(Formatos.caducaPronto(null, hoy))
    }

    @Test
    fun hora_formateaHHmm() {
        val zona = ZoneId.of("Atlantic/Canary")
        val millis = ZonedDateTime.of(2026, 11, 28, 14, 2, 0, 0, zona).toInstant().toEpochMilli()
        assertEquals("14:02", Formatos.hora(millis, zona))
        assertEquals("28/11/2026 14:02", Formatos.fechaHora(millis, zona))
    }

    @Test
    fun minutosDesde_nuncaEsNegativo() {
        assertEquals(47, Formatos.minutosDesde(0, 47 * 60_000L + 30_000))
        assertEquals(0, Formatos.minutosDesde(10_000, 0))
    }
}
