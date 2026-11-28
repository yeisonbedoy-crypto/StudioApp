package com.yeison.studioapp.data

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yeison.studioapp.data.local.AppDatabase
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.data.local.SitioDao
import com.yeison.studioapp.data.local.SitioEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de la capa de datos (Sprint 1). Se ejecutan en un emulador o dispositivo.
 *
 * Usan una base de datos EN MEMORIA: se crea vacía para cada test y desaparece al acabar,
 * así no tocan los datos reales de la app ni dependen unos de otros.
 * La última prueba usa un archivo real para comprobar la persistencia.
 *
 * Ejecutar: botón ▶ junto a la clase en Android Studio, o `gradlew connectedDebugAndroidTest`.
 */
@RunWith(AndroidJUnit4::class)
class SitioDaoTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var dao: SitioDao

    @Before
    fun crearBaseDeDatos() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = db.sitioDao()
    }

    @After
    fun cerrarBaseDeDatos() {
        db.close()
    }

    private fun sitio(nombre: String, favorito: Boolean = false) =
        SitioEntity(nombre = nombre, url = "https://$nombre", favorito = favorito)

    @Test
    fun insertar_asignaIdYSePuedeLeerPorId() = runBlocking {
        val id = dao.insertar(sitio("tienda-ana.es")).toInt()

        val leido = dao.obtenerPorId(id)

        assertNotNull(leido)
        assertEquals("tienda-ana.es", leido!!.nombre)
        assertEquals(EstadoSitio.DESCONOCIDO, leido.estado)   // valor por defecto
        assertTrue(leido.monitorizado)                        // valor por defecto
    }

    @Test
    fun obtenerPorId_inexistente_devuelveNull() = runBlocking {
        assertNull(dao.obtenerPorId(999))
    }

    @Test
    fun observarTodos_ordenaFavoritosPrimeroYLuegoPorNombre() = runBlocking {
        dao.insertar(sitio("zeta.com"))
        dao.insertar(sitio("Alfa.com"))
        dao.insertar(sitio("medio.com", favorito = true))

        val nombres = dao.observarTodos().first().map { it.nombre }

        assertEquals(listOf("medio.com", "Alfa.com", "zeta.com"), nombres)
    }

    @Test
    fun actualizar_cambiaElCheckboxMonitorizado() = runBlocking {
        val id = dao.insertar(sitio("blog-agencia.com")).toInt()
        val original = dao.obtenerPorId(id)!!

        dao.actualizar(original.copy(monitorizado = false, estado = EstadoSitio.LENTO, tiempoRespuestaMs = 412))

        val actualizado = dao.obtenerPorId(id)!!
        assertFalse(actualizado.monitorizado)
        assertEquals(EstadoSitio.LENTO, actualizado.estado)   // el enum se guarda y se recupera bien
        assertEquals(412, actualizado.tiempoRespuestaMs)
    }

    @Test
    fun borrar_eliminaElSitio() = runBlocking {
        val id = dao.insertar(sitio("app-reservas.io")).toInt()

        dao.borrar(dao.obtenerPorId(id)!!)

        assertNull(dao.obtenerPorId(id))
        assertTrue(dao.observarTodos().first().isEmpty())
    }

    @Test
    fun flow_emiteListaNuevaTrasCadaEscritura() = runBlocking {
        assertEquals(0, dao.observarTodos().first().size)

        dao.insertar(sitio("uno.com"))
        assertEquals(1, dao.observarTodos().first().size)

        dao.insertar(sitio("dos.com"))
        assertEquals(2, dao.observarTodos().first().size)
    }

    @Test
    fun persistencia_losDatosSiguenTrasCerrarYReabrirLaBaseDeDatos() = runBlocking {
        val nombreBd = "test_persistencia.db"
        context.deleteDatabase(nombreBd)

        // 1. Abrir una BD en archivo, guardar un sitio y cerrarla (como al cerrar la app)
        val bd1 = Room.databaseBuilder(context, AppDatabase::class.java, nombreBd).build()
        val id = bd1.sitioDao().insertar(sitio("persistente.com")).toInt()
        bd1.close()

        // 2. Abrir de nuevo el mismo archivo: el sitio debe seguir ahí
        val bd2 = Room.databaseBuilder(context, AppDatabase::class.java, nombreBd).build()
        val leido = bd2.sitioDao().obtenerPorId(id)
        bd2.close()
        context.deleteDatabase(nombreBd)

        assertNotNull(leido)
        assertEquals("persistente.com", leido!!.nombre)
    }
}
