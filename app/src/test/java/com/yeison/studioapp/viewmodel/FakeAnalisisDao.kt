package com.yeison.studioapp.viewmodel

import com.yeison.studioapp.data.local.AnalisisDao
import com.yeison.studioapp.data.local.AnalisisEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Análisis de salud web en memoria (Sprint 13), con el mismo comportamiento 1-1 que el DAO real. */
class FakeAnalisisDao : AnalisisDao {
    val porSitio = MutableStateFlow<Map<Int, AnalisisEntity>>(emptyMap())

    override suspend fun guardar(analisis: AnalisisEntity) {
        porSitio.value = porSitio.value + (analisis.sitioId to analisis)
    }

    override suspend fun obtener(sitioId: Int): AnalisisEntity? = porSitio.value[sitioId]

    override fun observarTodos(): Flow<List<AnalisisEntity>> = porSitio.map { it.values.toList() }
}
