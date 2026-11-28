package com.yeison.studioapp.viewmodel

import com.yeison.studioapp.data.local.SitioEntity
import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Lo que el usuario está escribiendo en el formulario de alta/edición.
 *
 * Las fechas se escriben como texto "AAAA-MM-DD" y se validan aquí. Las reglas de validación
 * viven en el estado (no en la pantalla) para que se puedan probar sin interfaz.
 *
 * @property id 0 = sitio nuevo; otro valor = edición de ese sitio.
 */
data class SitioFormState(
    val id: Int = 0,
    val nombre: String = "",
    val url: String = "",
    val cliente: String = "",
    val sslCaduca: String = "",
    val dominioCaduca: String = "",
    val ultimoDeploy: String = "",
    val monitorizado: Boolean = true,
    val favorito: Boolean = false
) {
    val esEdicion: Boolean get() = id != 0

    /** La URL debe ser https (Android bloquea http sin cifrar) y tener un dominio con punto. */
    val urlValida: Boolean
        get() = url.startsWith("https://") && url.removePrefix("https://").contains('.')

    /** Las fechas son opcionales, pero si se escriben deben tener formato AAAA-MM-DD válido. */
    val sslValida: Boolean get() = sslCaduca.isBlank() || sslCaduca.aFechaONull() != null
    val dominioValido: Boolean get() = dominioCaduca.isBlank() || dominioCaduca.aFechaONull() != null

    /** Validación dinámica (fase 2): el botón Guardar solo se habilita si esto es true. */
    val esValido: Boolean
        get() = nombre.isNotBlank() && urlValida && sslValida && dominioValido

    /** Convierte el formulario en la entidad que se guarda en Room. */
    fun aEntidad(): SitioEntity = SitioEntity(
        id = id,
        nombre = nombre.trim(),
        url = url.trim(),
        cliente = cliente.trim(),
        sslCaducaEpochDay = sslCaduca.aFechaONull()?.toEpochDay(),
        dominioCaducaEpochDay = dominioCaduca.aFechaONull()?.toEpochDay(),
        ultimoDeploy = ultimoDeploy.trim(),
        monitorizado = monitorizado,
        favorito = favorito
    )

    companion object {
        /** Rellena el formulario con un sitio existente (modo edición). */
        fun desdeEntidad(s: SitioEntity) = SitioFormState(
            id = s.id,
            nombre = s.nombre,
            url = s.url,
            cliente = s.cliente,
            sslCaduca = s.sslCaducaEpochDay?.let { LocalDate.ofEpochDay(it).toString() } ?: "",
            dominioCaduca = s.dominioCaducaEpochDay?.let { LocalDate.ofEpochDay(it).toString() } ?: "",
            ultimoDeploy = s.ultimoDeploy,
            monitorizado = s.monitorizado,
            favorito = s.favorito
        )
    }
}

/** "2027-03-15" → LocalDate; cualquier otra cosa → null. java.time existe desde API 26 (nuestro minSdk). */
fun String.aFechaONull(): LocalDate? =
    try {
        LocalDate.parse(trim())
    } catch (e: DateTimeParseException) {
        null
    }
