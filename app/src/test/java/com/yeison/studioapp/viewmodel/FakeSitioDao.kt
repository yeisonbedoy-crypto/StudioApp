package com.yeison.studioapp.viewmodel

import com.yeison.studioapp.data.local.SitioDao
import com.yeison.studioapp.data.local.SitioEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * DAO falso en memoria para probar los ViewModels en el ordenador (sin emulador ni Room).
 * Imita el comportamiento del DAO real: ids autogenerados, mismo orden y un Flow que emite
 * de nuevo tras cada escritura.
 */
class FakeSitioDao : SitioDao {
    private val datos = MutableStateFlow<List<SitioEntity>>(emptyList())
    private var siguienteId = 1

    override fun observarTodos(): Flow<List<SitioEntity>> = datos.map { lista ->
        lista.sortedWith(
            compareByDescending<SitioEntity> { it.favorito }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.nombre }
        )
    }

    override suspend fun obtenerPorId(id: Int): SitioEntity? = datos.value.find { it.id == id }

    override suspend fun insertar(sitio: SitioEntity): Long {
        val nuevo = sitio.copy(id = siguienteId++)
        datos.value = datos.value + nuevo
        return nuevo.id.toLong()
    }

    override suspend fun actualizar(sitio: SitioEntity) {
        datos.value = datos.value.map { if (it.id == sitio.id) sitio else it }
    }

    override suspend fun borrar(sitio: SitioEntity) {
        datos.value = datos.value.filterNot { it.id == sitio.id }
    }
}
