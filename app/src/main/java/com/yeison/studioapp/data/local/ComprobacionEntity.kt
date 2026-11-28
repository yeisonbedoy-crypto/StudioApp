package com.yeison.studioapp.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabla "comprobaciones" (Sprint 11): historial de cada comprobación de un sitio.
 * Con ella se calcula el uptime real de los últimos 30 días.
 *
 * Relación 1 a N con "sitios": un sitio tiene muchas comprobaciones.
 * - `@ForeignKey`: `sitioId` debe ser el id de un sitio que exista.
 * - `onDelete = CASCADE`: al borrar un sitio, SQLite borra solo su historial.
 * - `@Index`: las consultas filtran por `sitioId`; el índice evita recorrer toda la tabla
 *   (Room avisa en compilación si una clave foránea no tiene índice).
 */
@Entity(
    tableName = "comprobaciones",
    foreignKeys = [
        ForeignKey(
            entity = SitioEntity::class,
            parentColumns = ["id"],
            childColumns = ["sitioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sitioId")]
)
data class ComprobacionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    /** Sitio comprobado. */
    val sitioId: Int,

    /** Momento de la comprobación, en ms desde 1970. */
    val momento: Long,

    /** Resultado: OK y LENTO cuentan como "respondió"; CAÍDO no. */
    val estado: EstadoSitio,

    /** Tiempo de respuesta; null si no respondió. */
    val tiempoMs: Int?
)
