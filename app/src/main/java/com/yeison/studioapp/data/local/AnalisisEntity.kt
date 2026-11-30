package com.yeison.studioapp.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Tabla "analisis" (Sprint 13): último análisis de "salud web" de cada sitio.
 *
 * Relación **1 a 1** con "sitios": `sitioId` es a la vez la clave primaria y la clave foránea,
 * así que cada sitio tiene como mucho un análisis (el más reciente; se sobrescribe con @Upsert).
 * `onDelete = CASCADE`: al borrar un sitio se borra su análisis. La clave primaria ya está indexada,
 * por eso no hace falta un `@Index` aparte (a diferencia de "comprobaciones").
 *
 * Solo se guardan **datos medidos**; la puntuación y la lista de problemas se calculan con
 * [com.yeison.studioapp.data.network.SaludWeb], así un cambio en los criterios no exige migrar la BD.
 */
@Entity(
    tableName = "analisis",
    foreignKeys = [
        ForeignKey(
            entity = SitioEntity::class,
            parentColumns = ["id"],
            childColumns = ["sitioId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class AnalisisEntity(
    @PrimaryKey
    val sitioId: Int = 0,

    /** Cuándo se analizó (ms desde 1970). */
    val momento: Long = 0,

    // ---------- Tecnología (informativo) ----------
    /** Frameworks y librerías detectados, separados por comas ("Next.js,React,Tailwind CSS"). */
    val tecnologias: String = "",
    /** Hosting o CDN deducido de las cabeceras ("Vercel"); null si no se reconoce. */
    val hosting: String? = null,

    // ---------- SEO ----------
    val titulo: String? = null,
    val tieneDescripcion: Boolean = false,
    val tieneOgImagen: Boolean = false,
    /** Tipos de schema.org declarados en JSON-LD, separados por comas ("Store,PostalAddress"). */
    val tiposSchema: String = "",
    /** null = no se pudo comprobar (fallo de red). */
    val tieneRobots: Boolean? = null,
    val tieneSitemap: Boolean? = null,

    // ---------- Seguridad ----------
    /** Cabeceras de seguridad presentes (nombres en minúscula, separados por comas). */
    val cabecerasSeguridad: String = "",
    /** true si http:// redirige a https://; null si no se pudo comprobar. */
    val redirigeHttps: Boolean? = null,

    // ---------- Accesibilidad ----------
    /** Valor de `<html lang>`; null si no lo declara. */
    val idioma: String? = null,
    val tieneViewport: Boolean = false,
    val imagenes: Int = 0,
    val imagenesSinAlt: Int = 0
) {
    /** Listas guardadas como texto separado por comas (evita un TypeConverter para algo tan simple). */
    val listaTecnologias: List<String> get() = tecnologias.split(',').filter { it.isNotBlank() }
    val listaSchema: List<String> get() = tiposSchema.split(',').filter { it.isNotBlank() }
    val listaCabeceras: List<String> get() = cabecerasSeguridad.split(',').filter { it.isNotBlank() }
}
