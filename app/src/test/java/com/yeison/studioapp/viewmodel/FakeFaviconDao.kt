package com.yeison.studioapp.viewmodel

import com.yeison.studioapp.data.local.FaviconDao
import com.yeison.studioapp.data.local.FaviconEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Favicons en memoria (Sprint 15), con el mismo comportamiento 1-1 que el DAO real. */
class FakeFaviconDao : FaviconDao {
    val porSitio = MutableStateFlow<Map<Int, FaviconEntity>>(emptyMap())

    override suspend fun guardar(favicon: FaviconEntity) {
        porSitio.value = porSitio.value + (favicon.sitioId to favicon)
    }

    override suspend fun momento(sitioId: Int): Long? = porSitio.value[sitioId]?.momento

    override fun observarTodos(): Flow<List<FaviconEntity>> = porSitio.map { it.values.toList() }
}
