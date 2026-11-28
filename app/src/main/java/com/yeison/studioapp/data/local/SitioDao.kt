package com.yeison.studioapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) de la tabla "sitios": define QUÉ operaciones se pueden hacer.
 *
 * Es una interfaz: no escribimos la implementación. Al compilar, KSP lee estas anotaciones
 * y genera la clase `SitioDao_Impl` con el código SQL real. Además Room comprueba
 * en compilación que las consultas @Query son SQL válido para la tabla.
 *
 * - Las funciones `suspend` se llaman desde una corrutina y Room las ejecuta fuera del hilo principal.
 * - La función que devuelve `Flow` NO es suspend: devolver el Flow es inmediato y la consulta
 *   se ejecuta cuando alguien lo recoge. Cada vez que la tabla cambie, emitirá la lista nueva.
 */
@Dao
interface SitioDao {

    /** READ reactivo (mockup 01): favoritos primero y luego por nombre, sin distinguir mayúsculas. */
    @Query("SELECT * FROM sitios ORDER BY favorito DESC, nombre COLLATE NOCASE ASC")
    fun observarTodos(): Flow<List<SitioEntity>>

    /** READ puntual (fase 7): un sitio por su id, para el detalle y la edición. Null si no existe. */
    @Query("SELECT * FROM sitios WHERE id = :id")
    suspend fun obtenerPorId(id: Int): SitioEntity?

    /** CREATE: inserta y devuelve el id generado. */
    @Insert
    suspend fun insertar(sitio: SitioEntity): Long

    /** UPDATE: busca la fila con la misma clave primaria y reemplaza sus columnas. */
    @Update
    suspend fun actualizar(sitio: SitioEntity)

    /** DELETE: borra la fila con la misma clave primaria. */
    @Delete
    suspend fun borrar(sitio: SitioEntity)
}
