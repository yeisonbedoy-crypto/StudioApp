package com.yeison.studioapp.data.repository

import com.yeison.studioapp.data.local.SitioDao
import com.yeison.studioapp.data.local.SitioEntity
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
}
