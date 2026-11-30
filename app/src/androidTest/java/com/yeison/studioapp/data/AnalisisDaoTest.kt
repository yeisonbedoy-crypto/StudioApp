package com.yeison.studioapp.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yeison.studioapp.data.local.AnalisisDao
import com.yeison.studioapp.data.local.AnalisisEntity
import com.yeison.studioapp.data.local.AppDatabase
import com.yeison.studioapp.data.local.SitioDao
import com.yeison.studioapp.data.local.SitioEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Tabla "analisis" (Sprint 13) con Room real en memoria: relación 1-1, @Upsert y CASCADE. */
@RunWith(AndroidJUnit4::class)
class AnalisisDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var sitioDao: SitioDao
    private lateinit var dao: AnalisisDao
    private var sitioId = 0

    @Before
    fun crearBaseDeDatos() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        sitioDao = db.sitioDao()
        dao = db.analisisDao()
        sitioId = sitioDao.insertar(SitioEntity(nombre = "uno.es", url = "https://uno.es")).toInt()
    }

    @After
    fun cerrarBaseDeDatos() = db.close()

    @Test
    fun guardar_dosVeces_quedaSoloElUltimo() = runBlocking {
        dao.guardar(AnalisisEntity(sitioId = sitioId, momento = 1, titulo = "Antes"))
        dao.guardar(AnalisisEntity(sitioId = sitioId, momento = 2, titulo = "Después", tecnologias = "Astro"))

        val todos = dao.observarTodos().first()
        assertEquals(1, todos.size)                                   // 1-1: no se acumulan
        assertEquals("Después", dao.obtener(sitioId)!!.titulo)
        assertEquals(listOf("Astro"), dao.obtener(sitioId)!!.listaTecnologias)
    }

    @Test
    fun borrarSitio_borraSuAnalisisEnCascada() = runBlocking {
        dao.guardar(AnalisisEntity(sitioId = sitioId, momento = 1))
        sitioDao.borrar(sitioDao.obtenerPorId(sitioId)!!)
        assertNull(dao.obtener(sitioId))
    }
}
