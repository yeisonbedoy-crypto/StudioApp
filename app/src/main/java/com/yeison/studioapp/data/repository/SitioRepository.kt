package com.yeison.studioapp.data.repository

import com.yeison.studioapp.data.local.SitioDao
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.data.network.ResultadoComprobacion
import kotlinx.coroutines.flow.Flow

/**
 * Única puerta de acceso a los datos de sitios para el resto de la app.
 *
 * Los ViewModels hablan con el repositorio, nunca con el DAO. Si en el futuro los datos
 * vienen también de una API remota de monitorización, solo cambia esta clase:
 * los ViewModels y la interfaz siguen igual.
 */
class SitioRepository(private val sitioDao: SitioDao) {

    /** Lista reactiva de todos los sitios: emite de nuevo cada vez que cambia la tabla. */
    val sitios: Flow<List<SitioEntity>> = sitioDao.observarTodos()

    suspend fun obtenerPorId(id: Int): SitioEntity? = sitioDao.obtenerPorId(id)

    suspend fun insertar(sitio: SitioEntity): Long = sitioDao.insertar(sitio)

    suspend fun actualizar(sitio: SitioEntity) = sitioDao.actualizar(sitio)

    suspend fun borrar(sitio: SitioEntity) = sitioDao.borrar(sitio)

    /**
     * Guarda el resultado de una comprobación (Sprint 7): estado, ms, hora y, desde el Sprint 11,
     * la caducidad del SSL leída del certificado.
     *
     * Vuelve a leer el sitio de Room antes de escribir para no pisar cambios hechos mientras
     * se comprobaba (por ejemplo, si el usuario marcó favorito durante la petición).
     * Devuelve el sitio actualizado, o null si se borró entretanto.
     */
    suspend fun registrarComprobacion(
        id: Int,
        resultado: ResultadoComprobacion,
        ahora: Long = System.currentTimeMillis()
    ): SitioEntity? {
        val actual = sitioDao.obtenerPorId(id) ?: return null
        val actualizado = actual.copy(
            estado = resultado.estado,
            tiempoRespuestaMs = resultado.tiempoMs,
            ultimaComprobacion = ahora,
            // Sprint 11: si se pudo leer el certificado se usa esa fecha; si no (http://, error),
            // se conserva la que había, que puede haberse escrito a mano en el formulario.
            sslCaducaEpochDay = resultado.sslCaducaEpochDay ?: actual.sslCaducaEpochDay
        )
        sitioDao.actualizar(actualizado)
        return actualizado
    }
}
