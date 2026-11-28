package com.yeison.studioapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "sitios": cada fila es un sitio web o app desplegada que el usuario quiere vigilar.
 *
 * Los campos salen de los mockups 01 y 02 de la UT1 (estado, ms de respuesta, uptime,
 * caducidad de SSL y dominio, último deploy).
 *
 * Decisiones:
 * - Las caducidades se guardan como FECHA (días desde 1970, `LocalDate.toEpochDay()`) y no como
 *   "días que faltan", porque eso cambia solo cada día. Los días restantes se calculan al pintar.
 * - Los campos que pueden no conocerse todavía son nulables (`Int?`, `Long?`...).
 * - Es una `data class` para poder usar `copy()` al actualizar sin modificar el objeto original.
 */
@Entity(tableName = "sitios")
data class SitioEntity(
    /** Clave primaria. Con `id = 0` y autoGenerate, Room asigna el siguiente id al insertar. */
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    /** Nombre visible, p. ej. "tienda-ana.es". */
    val nombre: String,

    /** URL completa que se comprueba, p. ej. "https://tienda-ana.es". */
    val url: String,

    /** Cliente al que pertenece el sitio (opcional). */
    val cliente: String = "",

    /** Resultado de la última comprobación (semáforo). */
    val estado: EstadoSitio = EstadoSitio.DESCONOCIDO,

    /** Tiempo de respuesta de la última comprobación, en milisegundos. */
    val tiempoRespuestaMs: Int? = null,

    /** Porcentaje de disponibilidad en los últimos 30 días (0.0 - 100.0). */
    val uptime30d: Double? = null,

    /** Fecha de caducidad del certificado SSL, en epochDay. */
    val sslCaducaEpochDay: Long? = null,

    /** Fecha de caducidad del dominio, en epochDay. */
    val dominioCaducaEpochDay: Long? = null,

    /** Versión o referencia del último despliegue, p. ej. "v1.4.2". */
    val ultimoDeploy: String = "",

    /** Momento de la última comprobación, en milisegundos desde 1970 (System.currentTimeMillis()). */
    val ultimaComprobacion: Long? = null,

    /** Checkbox "Monitorizar este sitio": si es false, no se incluye en las comprobaciones. */
    val monitorizado: Boolean = true,

    /** Marcado como favorito (aparece primero en la lista). */
    val favorito: Boolean = false
)
