package com.yeison.studioapp.navigation

/**
 * Todas las rutas (destinos) de la app, centralizadas en una clase sellada.
 *
 * Ventajas frente a escribir cadenas sueltas por el código:
 * - Solo existen estos destinos; el compilador conoce la lista completa.
 * - Si cambia una ruta, se cambia en un único sitio.
 * - Las rutas con argumentos se construyen con [Detalle.crearRuta] / [Editar.crearRuta],
 *   así nunca se escribe a mano "detalle/" + id.
 *
 * Cómo viaja el parámetro (p. ej. pulsar la tarjeta del sitio 7):
 *  1. navController.navigate(Ruta.Detalle.crearRuta(7))  → navega a la cadena "detalle/7".
 *  2. El NavHost tiene registrado el patrón "detalle/{sitioId}" y ve que encaja.
 *  3. Extrae "7", lo convierte a Int (NavType.IntType) y lo guarda en los argumentos
 *     del NavBackStackEntry.
 *  4. La pantalla destino lo lee con backStackEntry.arguments?.getInt(ARG_SITIO_ID).
 */
sealed class Ruta(val path: String) {

    /** Lista con semáforo (mockup 01). Destino inicial. */
    data object Panel : Ruta("panel")

    /** Formulario de alta de un sitio nuevo. */
    data object NuevoSitio : Ruta("nuevo_sitio")

    /** Información de la app y del autor (como la "página de información" de la fase 4). */
    data object AcercaDe : Ruta("acerca_de")

    /** Detalle de un sitio (mockup 02). Ruta CON argumento. */
    data object Detalle : Ruta("detalle/{$ARG_SITIO_ID}") {
        fun crearRuta(sitioId: Int) = "detalle/$sitioId"
    }

    /** Edición de un sitio existente. Ruta CON argumento. */
    data object Editar : Ruta("editar/{$ARG_SITIO_ID}") {
        fun crearRuta(sitioId: Int) = "editar/$sitioId"
    }

    /** Vista previa del hero de la web (Sprint 12). Ruta CON argumento. */
    data object VistaPrevia : Ruta("vista_previa/{$ARG_SITIO_ID}") {
        fun crearRuta(sitioId: Int) = "vista_previa/$sitioId"
    }

    companion object {
        /** Nombre del argumento compartido por Detalle y Editar. */
        const val ARG_SITIO_ID = "sitioId"
    }
}
