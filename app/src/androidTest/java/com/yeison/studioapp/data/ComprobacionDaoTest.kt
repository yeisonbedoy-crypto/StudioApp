package com.yeison.studioapp.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yeison.studioapp.data.local.AppDatabase
import com.yeison.studioapp.data.local.ComprobacionDao
import com.yeison.studioapp.data.local.ComprobacionEntity
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.data.local.SitioDao
import com.yeison.studioapp.data.local.SitioEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de la tabla "comprobaciones" (Sprint 11) con Room real en memoria:
 * consultas de conteo, purga de más de 30 días y borrado en cascada.
 */
@RunWith(AndroidJUnit4::class)
class ComprobacionDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var sitioDao: SitioDao
    private lateinit var dao: ComprobacionDao
    private var sitioId = 0

    @Before
    fun crearBaseDeDatos() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        sitioDao = db.sitioDao()
        dao = db.comprobacionDao()
        sitioId = sitioDao.insertar(SitioEntity(nombre = "uno.com", url = "https://uno.com")).toInt()
    }

    @After
    fun cerrarBaseDeDatos() = db.close()

    private suspend fun registrar(momento: Long, estado: EstadoSitio, id: Int = sitioId) =
        dao.insertar(ComprobacionEntity(sitioId = id, momento = momento, estado = estado, tiempoMs = 100))

    @Test
    fun contar_distingueTotalesYRespondidas() = runBlocking {
        registrar(10, EstadoSitio.OK)
        registrar(20, EstadoSitio.LENTO)
        registrar(30, EstadoSitio.CAIDO)
        registrar(40, EstadoSitio.OK)

        assertEquals(4, dao.contarDesde(sitioId, 0))
        assertEquals(3, dao.contarRespondidasDesde(sitioId, 0))   // OK + LENTO
        assertEquals(2, dao.contarDesde(sitioId, 30))             // solo desde el momento 30
    }

    @Test
    fun contar_soloCuentaLasDeEseSitio() = runBlocking {
        val otro = sitioDao.insertar(SitioEntity(nombre = "dos.com", url = "https://dos.com")).toInt()
        registrar(10, EstadoSitio.OK)
        registrar(10, EstadoSitio.OK, id = otro)

        assertEquals(1, dao.contarDesde(sitioId, 0))
    }

    @Test
    fun borrarAnterioresA_eliminaElHistorialAntiguo() = runBlocking {
        registrar(10, EstadoSitio.OK)
        registrar(500, EstadoSitio.OK)

        dao.borrarAnterioresA(100)

        assertEquals(1, dao.contarDesde(sitioId, 0))
    }

    @Test
    fun borrarSitio_borraSuHistorialEnCascada() = runBlocking {
        registrar(10, EstadoSitio.OK)
        registrar(20, EstadoSitio.CAIDO)

        sitioDao.borrar(sitioDao.obtenerPorId(sitioId)!!)

        assertEquals(0, dao.contarDesde(sitioId, 0))
    }

    @Test
    fun historialDesde_filtraYOrdenaPorMomento() = runBlocking {
        registrar(30, EstadoSitio.OK)
        registrar(10, EstadoSitio.OK)
        registrar(20, EstadoSitio.CAIDO)

        assertEquals(listOf(20L, 30L), dao.historialDesde(sitioId, 15).map { it.momento })
        assertEquals(3, dao.historialDesde(sitioId, 0).size)
    }
}
