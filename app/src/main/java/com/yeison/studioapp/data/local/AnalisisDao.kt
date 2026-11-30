package com.yeison.studioapp.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** DAO del análisis de salud web (Sprint 13). Relación 1-1: como mucho una fila por sitio. */
@Dao
interface AnalisisDao {

    /**
     * Inserta o, si el sitio ya tenía análisis, lo sustituye (`@Upsert` = INSERT o UPDATE según
     * exista la clave primaria). Así siempre queda solo el último.
     */
    @Upsert
    suspend fun guardar(analisis: AnalisisEntity)

    @Query("SELECT * FROM analisis WHERE sitioId = :sitioId")
    suspend fun obtener(sitioId: Int): AnalisisEntity?

    /** Todos los análisis, reactivo: el Panel calcula la salud media y los avisos. */
    @Query("SELECT * FROM analisis")
    fun observarTodos(): Flow<List<AnalisisEntity>>
}
