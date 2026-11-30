package com.yeison.studioapp.viewmodel

import com.yeison.studioapp.data.local.ComprobacionDao
import com.yeison.studioapp.data.local.ComprobacionEntity
import com.yeison.studioapp.data.local.EstadoSitio

/** Historial de comprobaciones en memoria (Sprint 11), con las mismas consultas que el DAO real. */
class FakeComprobacionDao : ComprobacionDao {
    val filas = mutableListOf<ComprobacionEntity>()

    override suspend fun insertar(comprobacion: ComprobacionEntity): Long {
        filas += comprobacion.copy(id = filas.size + 1)
        return filas.size.toLong()
    }

    override suspend fun contarDesde(sitioId: Int, desde: Long): Int =
        filas.count { it.sitioId == sitioId && it.momento >= desde }

    override suspend fun contarRespondidasDesde(sitioId: Int, desde: Long): Int =
        filas.count {
            it.sitioId == sitioId && it.momento >= desde &&
                (it.estado == EstadoSitio.OK || it.estado == EstadoSitio.LENTO)
        }

    override suspend fun historialDesde(sitioId: Int, desde: Long): List<ComprobacionEntity> =
        filas.filter { it.sitioId == sitioId && it.momento >= desde }.sortedBy { it.momento }

    override suspend fun borrarAnterioresA(antes: Long) {
        filas.removeAll { it.momento < antes }
    }
}
