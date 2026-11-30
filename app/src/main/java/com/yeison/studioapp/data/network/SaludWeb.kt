package com.yeison.studioapp.data.network

import com.yeison.studioapp.data.local.AnalisisEntity
import kotlin.math.roundToInt

/** Los tres bloques que puntúan (la tecnología es solo informativa). */
enum class BloqueSalud(val maximo: Int) {
    SEO(45),
    SEGURIDAD(35),
    ACCESIBILIDAD(20)
}

/** Tipos de problema. El texto de cada uno está en strings.xml (lo elige la pantalla). */
enum class TipoProblema(val bloque: BloqueSalud) {
    SIN_TITULO(BloqueSalud.SEO),
    TITULO_LARGO(BloqueSalud.SEO),
    SIN_DESCRIPCION(BloqueSalud.SEO),
    SIN_OG_IMAGEN(BloqueSalud.SEO),
    SIN_SCHEMA(BloqueSalud.SEO),
    SIN_ROBOTS(BloqueSalud.SEO),
    SIN_SITEMAP(BloqueSalud.SEO),
    FALTAN_CABECERAS(BloqueSalud.SEGURIDAD),
    SIN_REDIRECCION_HTTPS(BloqueSalud.SEGURIDAD),
    SIN_IDIOMA(BloqueSalud.ACCESIBILIDAD),
    SIN_VIEWPORT(BloqueSalud.ACCESIBILIDAD),
    IMAGENES_SIN_ALT(BloqueSalud.ACCESIBILIDAD)
}

/** Un problema concreto. [cantidad] se usa en los textos con número ("16 imágenes sin alt"). */
data class Problema(val tipo: TipoProblema, val cantidad: Int = 0)

/** Resultado de puntuar un análisis: nota total de 0 a 100, nota por bloque y problemas. */
data class Salud(
    val puntuacion: Int,
    val porBloque: Map<BloqueSalud, Int>,
    val problemas: List<Problema>
)

/**
 * Sprint 13 · Convierte los datos medidos de un [AnalisisEntity] en una nota y una lista de tareas.
 * Los puntos de cada comprobación (y el porqué de cada una) están en la bitácora, Sprint 13.
 *
 * Es lógica pura: no guarda nada. Si mañana cambian los criterios, basta con cambiar esta función;
 * los datos medidos que hay en la BD siguen valiendo.
 */
object SaludWeb {

    /** Google corta los títulos de más de unos 60 caracteres en los resultados. */
    const val TITULO_MAXIMO = 60

    fun evaluar(a: AnalisisEntity): Salud {
        val problemas = mutableListOf<Problema>()
        var seo = 0
        var seguridad = 0
        var accesibilidad = 0

        // ---------- SEO (45) ----------
        val titulo = a.titulo
        if (titulo == null) {
            problemas += Problema(TipoProblema.SIN_TITULO)
        } else {
            seo += 10
            if (titulo.length <= TITULO_MAXIMO) seo += 5
            else problemas += Problema(TipoProblema.TITULO_LARGO, titulo.length)
        }
        if (a.tieneDescripcion) seo += 10 else problemas += Problema(TipoProblema.SIN_DESCRIPCION)
        if (a.tieneOgImagen) seo += 5 else problemas += Problema(TipoProblema.SIN_OG_IMAGEN)
        if (a.listaSchema.isNotEmpty()) seo += 5 else problemas += Problema(TipoProblema.SIN_SCHEMA)
        // null = no se pudo comprobar: ni suma ni se marca como problema.
        when (a.tieneRobots) {
            true -> seo += 5
            false -> problemas += Problema(TipoProblema.SIN_ROBOTS)
            null -> Unit
        }
        when (a.tieneSitemap) {
            true -> seo += 5
            false -> problemas += Problema(TipoProblema.SIN_SITEMAP)
            null -> Unit
        }

        // ---------- Seguridad (35) ----------
        val presentes = a.listaCabeceras.count { it in AnalizadorWeb.CABECERAS_SEGURIDAD }
        seguridad += presentes * 5
        val faltan = AnalizadorWeb.CABECERAS_SEGURIDAD.size - presentes
        if (faltan > 0) problemas += Problema(TipoProblema.FALTAN_CABECERAS, faltan)
        when (a.redirigeHttps) {
            true -> seguridad += 5
            false -> problemas += Problema(TipoProblema.SIN_REDIRECCION_HTTPS)
            null -> Unit
        }

        // ---------- Accesibilidad (20) ----------
        if (!a.idioma.isNullOrBlank()) accesibilidad += 5 else problemas += Problema(TipoProblema.SIN_IDIOMA)
        if (a.tieneViewport) accesibilidad += 5 else problemas += Problema(TipoProblema.SIN_VIEWPORT)
        accesibilidad += puntosAlt(a.imagenes, a.imagenesSinAlt)
        if (a.imagenesSinAlt > 0) problemas += Problema(TipoProblema.IMAGENES_SIN_ALT, a.imagenesSinAlt)

        return Salud(
            puntuacion = seo + seguridad + accesibilidad,
            porBloque = mapOf(
                BloqueSalud.SEO to seo,
                BloqueSalud.SEGURIDAD to seguridad,
                BloqueSalud.ACCESIBILIDAD to accesibilidad
            ),
            problemas = problemas
        )
    }

    /** 10 puntos repartidos según la proporción de imágenes con `alt`. Sin imágenes: 10. */
    fun puntosAlt(imagenes: Int, sinAlt: Int): Int =
        if (imagenes <= 0) 10 else (10.0 * (imagenes - sinAlt).coerceAtLeast(0) / imagenes).roundToInt()
}
