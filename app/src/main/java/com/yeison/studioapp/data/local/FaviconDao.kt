package com.yeison.studioapp.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** DAO de los favicons (Sprint 15). Relación 1-1: como mucho un icono por sitio. */
@Dao
interface FaviconDao {

    /** Inserta o sustituye el icono del sitio (`@Upsert`, igual que en AnalisisDao). */
    @Upsert
    suspend fun guardar(favicon: FaviconEntity)

    /** Cuándo se descargó el icono del sitio; null si todavía no tiene. */
    @Query("SELECT momento FROM favicons WHERE sitioId = :sitioId")
    suspend fun momento(sitioId: Int): Long?

    /** Todos los iconos, reactivo: las tarjetas del Panel se actualizan solas al llegar uno nuevo. */
    @Query("SELECT * FROM favicons")
    fun observarTodos(): Flow<List<FaviconEntity>>
}
