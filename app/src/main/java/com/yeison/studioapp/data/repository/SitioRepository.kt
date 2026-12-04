package com.yeison.studioapp.data.repository

import com.yeison.studioapp.data.local.AnalisisDao
import com.yeison.studioapp.data.local.AnalisisEntity
import com.yeison.studioapp.data.local.ComprobacionDao
import com.yeison.studioapp.data.local.ComprobacionEntity
import com.yeison.studioapp.data.local.FaviconDao
import com.yeison.studioapp.data.local.FaviconEntity
import com.yeison.studioapp.data.local.SitioDao
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.data.network.ResultadoComprobacion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

/**
 * Ejecuta un bloque como una sola transacción de la base de datos: o se aplica entero o nada.
 * En la app es `database.withTransaction { … }` (ver StudioApplication); en los tests
 * unitarios simplemente ejecuta el bloque.
 */
typealias Transaccion = suspend (bloque: suspend () -> Unit) -> Unit

/**
 * Única puerta de acceso a los datos de sitios para el resto de la app.
 *
 * Los ViewModels hablan con el repositorio, nunca con los DAO. Si en el futuro los datos
 * vienen también de una API remota de monitorización, solo cambia esta clase:
 * los ViewModels y la interfaz siguen igual.
 */
class SitioRepository(
    private val sitioDao: SitioDao,
    private val comprobacionDao: ComprobacionDao,
    private val analisisDao: AnalisisDao,
    private val faviconDao: FaviconDao,
    private val transaccion: Transaccion = { bloque -> bloque() }
) {

    /** Lista reactiva de todos los sitios: emite de nuevo cada vez que cambia la tabla. */
    val sitios: Flow<List<SitioEntity>> = sitioDao.observarTodos()

    suspend fun obtenerPorId(id: Int): SitioEntity? = sitioDao.obtenerPorId(id)

    /** Último análisis de salud web de todos los sitios (Sprint 13), reactivo. */
    val analisis: Flow<List<AnalisisEntity>> = analisisDao.observarTodos()

    suspend fun obtenerAnalisis(id: Int): AnalisisEntity? = analisisDao.obtener(id)

    /** Sprint 15: icono PNG de cada sitio que ya lo tiene (clave = id del sitio), reactivo. */
    val favicons: Flow<Map<Int, ByteArray>> =
        faviconDao.observarTodos().map { lista -> lista.associate { it.sitioId to it.png } }

    suspend fun insertar(sitio: SitioEntity): Long = sitioDao.insertar(sitio)

    suspend fun actualizar(sitio: SitioEntity) = sitioDao.actualizar(sitio)

    /** Al borrar el sitio, Room/SQLite borra también su historial (ForeignKey CASCADE). */
    suspend fun borrar(sitio: SitioEntity) = sitioDao.borrar(sitio)

    /** Número de comprobaciones de los últimos 30 días ("según N comprobaciones" en el Detalle). */
    suspend fun contarComprobaciones(id: Int, ahora: Long = System.currentTimeMillis()): Int =
        comprobacionDao.contarDesde(id, ahora - VENTANA_UPTIME_MS)

    /** Comprobaciones del sitio en la ventana indicada (24 h, 7 días o 30 días), en orden. */
    suspend fun historial(
        id: Int,
        ventanaMs: Long,
        ahora: Long = System.currentTimeMillis()
    ): List<ComprobacionEntity> = comprobacionDao.historialDesde(id, ahora - ventanaMs)

    /**
     * Guarda el resultado de una comprobación.
     *
     * - Sprint 7: estado, ms y hora de la comprobación.
     * - Sprint 11: caducidad del SSL leída del certificado (si no se pudo leer, se conserva la
     *   anterior, que puede haberse escrito a mano) y uptime real: se añade la comprobación al
     *   historial y se recalcula el porcentaje de los últimos 30 días.
     *
     * Todo va en UNA transacción: si algo falla, no queda el historial actualizado y el sitio no
     * (o al revés). Se relee el sitio antes de escribir para no pisar cambios hechos mientras se
     * comprobaba (p. ej. marcar favorito durante la petición).
     *
     * @return el sitio actualizado, o null si se borró entretanto.
     */
    suspend fun registrarComprobacion(
        id: Int,
        resultado: ResultadoComprobacion,
        ahora: Long = System.currentTimeMillis()
    ): SitioEntity? {
        var actualizado: SitioEntity? = null
        transaccion bloque@{
            val actual = sitioDao.obtenerPorId(id) ?: return@bloque

            comprobacionDao.insertar(
                ComprobacionEntity(
                    sitioId = id,
                    momento = ahora,
                    estado = resultado.estado,
                    tiempoMs = resultado.tiempoMs
                )
            )
            val desde = ahora - VENTANA_UPTIME_MS
            comprobacionDao.borrarAnterioresA(desde)
            val uptime = calcularUptime(
                respondidas = comprobacionDao.contarRespondidasDesde(id, desde),
                total = comprobacionDao.contarDesde(id, desde)
            )

            val nuevo = actual.copy(
                estado = resultado.estado,
                tiempoRespuestaMs = resultado.tiempoMs,
                ultimaComprobacion = ahora,
                sslCaducaEpochDay = resultado.sslCaducaEpochDay ?: actual.sslCaducaEpochDay,
                uptime30d = uptime ?: actual.uptime30d
            )
            sitioDao.actualizar(nuevo)
            actualizado = nuevo
        }
        return actualizado
    }

    /**
     * Sprint 13: guarda el último análisis de salud web del sitio (sustituye al anterior, relación 1-1).
     * Se relee el sitio en la misma transacción: si se borró mientras se analizaba, no se guarda nada
     * (la clave foránea lo impediría igualmente).
     */
    suspend fun guardarAnalisis(id: Int, analisis: AnalisisEntity, ahora: Long = System.currentTimeMillis()) {
        transaccion {
            if (sitioDao.obtenerPorId(id) != null) {
                analisisDao.guardar(analisis.copy(sitioId = id, momento = ahora))
            }
        }
    }

    /**
     * Sprint 15: ¿hay que descargar el icono? Sí si el sitio aún no tiene, o si tiene más de 7 días
     * (por si la web lo cambia). Así no se descarga en cada ↻: un icono casi nunca cambia.
     */
    suspend fun necesitaFavicon(id: Int, ahora: Long = System.currentTimeMillis()): Boolean =
        faviconDao.momento(id)?.let { ahora - it > VIGENCIA_FAVICON_MS } ?: true

    /** Sprint 15: guarda el icono (sustituye al anterior). Si el sitio se borró entretanto, no guarda nada. */
    suspend fun guardarFavicon(id: Int, png: ByteArray, ahora: Long = System.currentTimeMillis()) {
        transaccion {
            if (sitioDao.obtenerPorId(id) != null) {
                faviconDao.guardar(FaviconEntity(sitioId = id, momento = ahora, png = png))
            }
        }
    }

    companion object {
        /** Sprint 15: el icono se vuelve a descargar cuando tiene más de 7 días. */
        val VIGENCIA_FAVICON_MS: Long = TimeUnit.DAYS.toMillis(7)

        /** El uptime se calcula sobre los últimos 30 días. */
        val VENTANA_UPTIME_MS: Long = TimeUnit.DAYS.toMillis(30)

        /** Porcentaje de comprobaciones que respondieron (OK o LENTO). Null si no hay ninguna. */
        fun calcularUptime(respondidas: Int, total: Int): Double? =
            if (total == 0) null else respondidas * 100.0 / total
    }
}
