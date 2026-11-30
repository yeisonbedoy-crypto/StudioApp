package com.yeison.studioapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/** DAO del historial de comprobaciones (Sprint 11). */
@Dao
interface ComprobacionDao {

    @Insert
    suspend fun insertar(comprobacion: ComprobacionEntity): Long

    /** Cuántas comprobaciones tiene el sitio desde ese momento. */
    @Query("SELECT COUNT(*) FROM comprobaciones WHERE sitioId = :sitioId AND momento >= :desde")
    suspend fun contarDesde(sitioId: Int, desde: Long): Int

    /** Cuántas de ellas respondieron (OK o LENTO): el numerador del uptime. */
    @Query(
        "SELECT COUNT(*) FROM comprobaciones " +
            "WHERE sitioId = :sitioId AND momento >= :desde AND estado IN ('OK', 'LENTO')"
    )
    suspend fun contarRespondidasDesde(sitioId: Int, desde: Long): Int

    /**
     * Historial del sitio desde ese momento, de la más antigua a la más reciente (Sprint 12):
     * alimenta la gráfica del Detalle y la media, el mínimo y el máximo.
     */
    @Query("SELECT * FROM comprobaciones WHERE sitioId = :sitioId AND momento >= :desde ORDER BY momento ASC")
    suspend fun historialDesde(sitioId: Int, desde: Long): List<ComprobacionEntity>

    /** Borra el historial anterior a esa fecha: solo interesan los últimos 30 días. */
    @Query("DELETE FROM comprobaciones WHERE momento < :antes")
    suspend fun borrarAnterioresA(antes: Long)
}
