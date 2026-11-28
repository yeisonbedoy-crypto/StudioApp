package com.yeison.studioapp.data.local

/**
 * Estado de disponibilidad de un sitio, tal y como se muestra en el "semáforo" del mockup 01.
 *
 * Room guarda los enum como texto (su [name]: "OK", "CAIDO"...) sin necesidad de TypeConverter.
 * Por eso NO hay que renombrar estos valores una vez haya datos guardados: las filas antiguas
 * dejarían de poder leerse.
 */
enum class EstadoSitio {
    /** Responde correctamente y rápido (verde). */
    OK,

    /** Responde, pero tarda más de lo normal (ámbar). */
    LENTO,

    /** No responde o devuelve error (rojo). */
    CAIDO,

    /** Todavía no se ha comprobado nunca (gris). */
    DESCONOCIDO
}
