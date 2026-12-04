package com.yeison.studioapp.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Tabla "favicons" (Sprint 15): el icono de cada web, ya convertido a un PNG cuadrado pequeño.
 *
 * Relación **1 a 1** con "sitios", igual que "analisis": `sitioId` es clave primaria y foránea,
 * con `onDelete = CASCADE` (al borrar el sitio se borra su icono).
 *
 * Por qué en Room y no en una carpeta: así el icono se ve también sin conexión (mockup 05), se borra
 * solo con el sitio y el Panel lo recibe por el mismo `Flow` reactivo que el resto de datos.
 * Pesa poco (unos KB por sitio, 96×96 px).
 *
 * Es una `class` y no una `data class` a propósito: el `equals` de una data class compararía el
 * `ByteArray` por referencia y no por contenido, lo que da resultados engañosos (Lint lo avisa).
 */
@Entity(
    tableName = "favicons",
    foreignKeys = [
        ForeignKey(
            entity = SitioEntity::class,
            parentColumns = ["id"],
            childColumns = ["sitioId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
class FaviconEntity(
    @PrimaryKey
    val sitioId: Int,

    /** Cuándo se descargó (ms desde 1970): se renueva cuando tiene más de 7 días. */
    val momento: Long,

    /** Imagen PNG de [com.yeison.studioapp.data.network.Favicons.LADO_PX] px de lado. */
    val png: ByteArray
)
