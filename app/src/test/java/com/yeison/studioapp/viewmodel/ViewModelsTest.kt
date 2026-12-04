package com.yeison.studioapp.viewmodel

import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.data.repository.SitioRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de los tres ViewModels y de la Factory usando el DAO falso.
 * Demuestran que la lógica funciona sin interfaz y sin base de datos real (ventaja de MVVM).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var dao: FakeSitioDao
    private lateinit var repo: SitioRepository
    private val red = FakeConectividad()
    private val comprobador = FakeComprobador()

    @Before
    fun preparar() = runTest {
        dao = FakeSitioDao()
        repo = SitioRepository(dao, FakeComprobacionDao(), FakeAnalisisDao(), FakeFaviconDao())
        dao.insertar(SitioEntity(nombre = "tienda-ana.es", url = "https://tienda-ana.es", estado = EstadoSitio.OK))
        dao.insertar(
            SitioEntity(
                nombre = "app-reservas.io", url = "https://app-reservas.io", estado = EstadoSitio.CAIDO,
                sslCaducaEpochDay = java.time.LocalDate.now().plusDays(9).toEpochDay()   // aviso SSL
            )
        )
        dao.insertar(SitioEntity(nombre = "blog-agencia.com", url = "https://blog-agencia.com", estado = EstadoSitio.LENTO))
    }

    // ---------- SitiosViewModel (Panel) ----------

    @Test
    fun panel_muestraTodosYCalculaElResumen() = runTest {
        val vm = SitiosViewModel(repo, comprobador, red)
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }  // la "pantalla" observa

        val estado = vm.uiState.value
        assertEquals(3, estado.sitios.size)
        assertEquals(3, estado.totalSitios)
        assertEquals(2, estado.sitiosOk)          // OK + LENTO responden; CAIDO no
        assertEquals(1, estado.sitiosCaidos)      // chip "1 caída"
        assertEquals(1, estado.avisosCaducidad)   // chip "1 aviso SSL" (caduca en 9 días)
    }

    @Test
    fun panel_filtraPorBusquedaYPorSoloCaidos() = runTest {
        val vm = SitiosViewModel(repo, comprobador, red)
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        vm.onBusquedaChange("BLOG")
        assertEquals(listOf("blog-agencia.com"), vm.uiState.value.sitios.map { it.nombre })

        vm.onBusquedaChange("")
        vm.onSoloCaidosChange(true)
        assertEquals(listOf("app-reservas.io"), vm.uiState.value.sitios.map { it.nombre })
    }

    @Test
    fun panel_checkboxFavoritoYBorrar_actualizanLaListaSinRecargar() = runTest {
        val vm = SitiosViewModel(repo, comprobador, red)
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }
        val blog = vm.uiState.value.sitios.first { it.nombre == "blog-agencia.com" }

        vm.alternarMonitorizado(blog)
        val blogActualizado = vm.uiState.value.sitios.first { it.id == blog.id }
        assertFalse(blogActualizado.monitorizado)

        vm.alternarFavorito(blogActualizado)
        assertEquals("blog-agencia.com", vm.uiState.value.sitios.first().nombre)  // favoritos primero

        vm.borrar(vm.uiState.value.sitios.first())
        assertEquals(2, vm.uiState.value.totalSitios)
    }

    // ---------- DetalleSitioViewModel ----------

    @Test
    fun detalle_idExistente_terminaEnExito() = runTest {
        val vm = DetalleSitioViewModel(repo, comprobador, red, ioDispatcher = mainRule.dispatcher)
        vm.cargarDetalle(2)
        val estado = vm.uiState.value
        assertTrue(estado is DetalleUiState.Exito)
        assertEquals("app-reservas.io", (estado as DetalleUiState.Exito).sitio.nombre)
    }

    @Test
    fun detalle_idInexistente_terminaEnErrorConTextoDeStrings() = runTest {
        val vm = DetalleSitioViewModel(repo, comprobador, red, ioDispatcher = mainRule.dispatcher)
        vm.cargarDetalle(999)
        assertEquals(DetalleUiState.Error(R.string.error_sitio_no_encontrado), vm.uiState.value)
    }

    // ---------- SitioFormViewModel ----------

    @Test
    fun formulario_invalido_noGuarda() = runTest {
        val vm = SitioFormViewModel(repo)
        vm.onNombreChange("nuevo.com")
        vm.onUrlChange("http://nuevo.com")          // sin https
        vm.guardar()
        assertFalse(vm.guardado)
        assertEquals(3, repo.sitios.first().size)
    }

    @Test
    fun formulario_nuevo_inserta() = runTest {
        val vm = SitioFormViewModel(repo)
        vm.onNombreChange("nuevo.com")
        vm.onUrlChange("https://nuevo.com")
        vm.onMonitorizadoChange(false)
        vm.guardar()
        assertTrue(vm.guardado)
        val nuevo = repo.sitios.first().first { it.nombre == "nuevo.com" }
        assertFalse(nuevo.monitorizado)
    }

    @Test
    fun formulario_edicion_actualizaYConservaElEstado() = runTest {
        val vm = SitioFormViewModel(repo)
        vm.cargarParaEditar(2)                       // app-reservas.io, CAIDO
        assertEquals("app-reservas.io", vm.formState.nombre)
        vm.onDeployChange("v1.5.0")
        vm.guardar()
        val editado = repo.obtenerPorId(2)!!
        assertEquals("v1.5.0", editado.ultimoDeploy)
        assertEquals(EstadoSitio.CAIDO, editado.estado)   // el formulario no lo pisa
    }

    // ---------- AppViewModelFactory ----------

    @Test
    fun factory_creaCadaViewModelConElRepositorio() {
        val factory = AppViewModelFactory(repo, comprobador, red)
        assertEquals(SitiosViewModel::class.java, factory.create(SitiosViewModel::class.java).javaClass)
        assertEquals(DetalleSitioViewModel::class.java, factory.create(DetalleSitioViewModel::class.java).javaClass)
        assertEquals(SitioFormViewModel::class.java, factory.create(SitioFormViewModel::class.java).javaClass)
    }

    @Test(expected = IllegalArgumentException::class)
    fun factory_conViewModelDesconocido_lanzaExcepcion() {
        AppViewModelFactory(repo, comprobador, red).create(OtroViewModel::class.java)
    }

    /** ViewModel que la Factory no conoce. */
    class OtroViewModel : androidx.lifecycle.ViewModel()
}
