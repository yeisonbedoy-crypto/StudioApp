package com.yeison.studioapp.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Cálculos de fechas y horas que se muestran en pantalla.
 * Son funciones puras (sin Android) para poder probarlas con tests unitarios.
 * Usan java.time, disponible sin librerías extra porque minSdk = 26.
 */
object Formatos {

    /** Por debajo de este número de días, la caducidad de SSL/dominio se marca como aviso (ámbar). */
    const val DIAS_AVISO_CADUCIDAD = 30

    private val formatoHora = DateTimeFormatter.ofPattern("HH:mm")
    private val formatoFechaHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    /** Fecha y hora local "28/11/2026 14:02" de un instante en milisegundos. */
    fun fechaHora(millis: Long, zona: ZoneId = ZoneId.systemDefault()): String =
        Instant.ofEpochMilli(millis).atZone(zona).format(formatoFechaHora)

    /** Días que faltan desde [hoy] hasta la fecha guardada como epochDay (negativo si ya caducó). */
    fun diasHasta(epochDay: Long, hoy: LocalDate = LocalDate.now()): Int =
        ChronoUnit.DAYS.between(hoy, LocalDate.ofEpochDay(epochDay)).toInt()

    /** true si la fecha existe y faltan [DIAS_AVISO_CADUCIDAD] días o menos. */
    fun caducaPronto(epochDay: Long?, hoy: LocalDate = LocalDate.now()): Boolean =
        epochDay != null && diasHasta(epochDay, hoy) <= DIAS_AVISO_CADUCIDAD

    /** Hora local "HH:mm" de un instante en milisegundos (p. ej. "14:02"). */
    fun hora(millis: Long, zona: ZoneId = ZoneId.systemDefault()): String =
        Instant.ofEpochMilli(millis).atZone(zona).toLocalTime().format(formatoHora)

    /** Minutos enteros transcurridos desde [millis] hasta [ahora] (nunca negativo). */
    fun minutosDesde(millis: Long, ahora: Long = System.currentTimeMillis()): Int =
        ((ahora - millis).coerceAtLeast(0) / 60_000).toInt()
}
