package com.yeison.studioapp.viewmodel

import com.yeison.studioapp.data.local.AnalisisEntity
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.data.network.HttpComprobadorSitio
import com.yeison.studioapp.data.network.ResultadoComprobacion
import com.yeison.studioapp.data.repository.SitioRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Sprint 7: comprobación de sitios y modo sin conexión.
 * Usa un comprobador y una conectividad falsos: los tests no dependen de internet.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ComprobacionTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var repo: SitioRepository
    private val historial = FakeComprobacionDao()
    private val analisis = FakeAnalisisDao()
    private val iconos = FakeFaviconDao()
    private val red = FakeConectividad()
    private val comprobador = FakeComprobador()

    @Before
    fun preparar() = runTest {
        val dao = FakeSitioDao()
        repo = SitioRepository(dao, historial, analisis, iconos)
        dao.insertar(SitioEntity(nombre = "uno.com", url = "https://uno.com", monitorizado = true))
        dao.insertar(SitioEntity(nombre = "dos.com", url = "https://dos.com", monitorizado = true))
        dao.insertar(SitioEntity(nombre = "pausado.com", url = "https://pausado.com", monitorizado = false))
    }

    // ---------- Clasificación del resultado HTTP ----------

    @Test
    fun clasificar_segunCodigoYTiempo() {
        assertEquals(ResultadoComprobacion(EstadoSitio.OK, 180), HttpComprobadorSitio.clasificar(200, 180))
        assertEquals(EstadoSitio.OK, HttpComprobadorSitio.clasificar(404, 90).estado)      // el servidor responde
        assertEquals(EstadoSitio.LENTO, HttpComprobadorSitio.clasificar(200, 1_500).estado)
        assertEquals(EstadoSitio.CAIDO, HttpComprobadorSitio.clasificar(503, 40).estado)
    }

    // ---------- Repositorio ----------

    @Test
    fun registrarComprobacion_guardaEstadoMsYHora() = runTest {
        val actualizado = repo.registrarComprobacion(1, ResultadoComprobacion(EstadoSitio.LENTO, 1_200), ahora = 42L)
        assertNotNull(actualizado)
        val guardado = repo.obtenerPorId(1)!!
        assertEquals(EstadoSitio.LENTO, guardado.estado)
        assertEquals(1_200, guardado.tiempoRespuestaMs)
        assertEquals(42L, guardado.ultimaComprobacion)
    }

    @Test
    fun registrarComprobacion_conFechaSsl_laGuarda() = runTest {
        repo.registrarComprobacion(1, ResultadoComprobacion(EstadoSitio.OK, 90, sslCaducaEpochDay = 20_500L))
        assertEquals(20_500L, repo.obtenerPorId(1)!!.sslCaducaEpochDay)
    }

    @Test
    fun registrarComprobacion_sinFechaSsl_conservaLaAnterior() = runTest {
        repo.actualizar(repo.obtenerPorId(1)!!.copy(sslCaducaEpochDay = 19_000L))   // escrita a mano
        repo.registrarComprobacion(1, ResultadoComprobacion(EstadoSitio.OK, 90, sslCaducaEpochDay = null))
        assertEquals(19_000L, repo.obtenerPorId(1)!!.sslCaducaEpochDay)
    }

    @Test
    fun aEpochDay_convierteLaFechaDelCertificado() {
        // 2027-03-15T23:59:59Z → el día 15 de marzo de 2027 en UTC
        val fecha = java.util.Date.from(java.time.Instant.parse("2027-03-15T23:59:59Z"))
        assertEquals(java.time.LocalDate.of(2027, 3, 15).toEpochDay(), HttpComprobadorSitio.aEpochDay(fecha))
    }

    // ---------- Uptime (Sprint 11) ----------

    @Test
    fun calcularUptime_porcentajeDeRespondidas() {
        assertEquals(75.0, SitioRepository.calcularUptime(respondidas = 3, total = 4)!!, 0.001)
        assertNull(SitioRepository.calcularUptime(respondidas = 0, total = 0))
    }

    @Test
    fun registrarComprobacion_guardaHistorialYRecalculaUptime() = runTest {
        val dia = SitioRepository.VENTANA_UPTIME_MS / 30
        val ahora = 100 * dia
        repo.registrarComprobacion(1, ResultadoComprobacion(EstadoSitio.OK, 90), ahora = ahora - 2 * dia)
        repo.registrarComprobacion(1, ResultadoComprobacion(EstadoSitio.LENTO, 1_500), ahora = ahora - dia)
        repo.registrarComprobacion(1, ResultadoComprobacion(EstadoSitio.CAIDO, null), ahora = ahora)

        assertEquals(3, historial.filas.size)
        assertEquals(66.67, repo.obtenerPorId(1)!!.uptime30d!!, 0.01)   // 2 de 3 respondieron
        assertEquals(3, repo.contarComprobaciones(1, ahora))
    }

    @Test
    fun registrarComprobacion_olvidaLasDeHaceMasDe30Dias() = runTest {
        val dia = SitioRepository.VENTANA_UPTIME_MS / 30
        repo.registrarComprobacion(1, ResultadoComprobacion(EstadoSitio.CAIDO, null), ahora = 0)
        repo.registrarComprobacion(1, ResultadoComprobacion(EstadoSitio.OK, 80), ahora = 40 * dia)

        assertEquals(1, historial.filas.size)                          // la caída antigua se purgó
        assertEquals(100.0, repo.obtenerPorId(1)!!.uptime30d!!, 0.001)
    }

    @Test
    fun registrarComprobacion_deUnSitioBorrado_noGuardaHistorial() = runTest {
        repo.registrarComprobacion(999, ResultadoComprobacion(EstadoSitio.OK, 10))
        assertTrue(historial.filas.isEmpty())
    }

    @Test
    fun registrarComprobacion_deUnSitioBorrado_devuelveNull() = runTest {
        assertNull(repo.registrarComprobacion(999, ResultadoComprobacion(EstadoSitio.OK, 10)))
    }

    // ---------- Panel: botón ↻ ----------

    @Test
    fun comprobarTodos_soloCompruebaLosMonitorizados() = runTest {
        comprobador.resultados["https://dos.com"] = ResultadoComprobacion(EstadoSitio.CAIDO, null)
        val vm = SitiosViewModel(repo, comprobador, red)
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        vm.comprobarTodos()

        assertEquals(setOf("https://uno.com", "https://dos.com"), comprobador.comprobadas.toSet())
        assertEquals(EstadoSitio.OK, repo.obtenerPorId(1)!!.estado)
        assertEquals(EstadoSitio.CAIDO, repo.obtenerPorId(2)!!.estado)
        assertEquals(EstadoSitio.DESCONOCIDO, repo.obtenerPorId(3)!!.estado)   // pausado: no se toca
        assertFalse(vm.uiState.value.comprobando)
    }

    @Test
    fun sinConexion_elPanelLoIndicaYNoComprueba() = runTest {
        red.conectado.value = false
        val vm = SitiosViewModel(repo, comprobador, red)
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        assertFalse(vm.uiState.value.hayConexion)       // la pantalla mostrará el banner
        vm.comprobarTodos()
        assertTrue(comprobador.comprobadas.isEmpty())   // no marca sitios como caídos por falta de red
    }

    // ---------- Detalle: Reintentar comprobación ----------

    @Test
    fun reintentar_actualizaElDetalleYLaBaseDeDatos() = runTest {
        comprobador.resultados["https://uno.com"] = ResultadoComprobacion(EstadoSitio.OK, 184)
        val vm = DetalleSitioViewModel(repo, comprobador, red, ioDispatcher = mainRule.dispatcher)
        vm.cargarDetalle(1)
        assertEquals(0, (vm.uiState.value as DetalleUiState.Exito).comprobaciones)

        vm.reintentarComprobacion()

        val estado = vm.uiState.value as DetalleUiState.Exito
        assertEquals(184, estado.sitio.tiempoRespuestaMs)
        assertFalse(estado.comprobando)
        assertEquals(1, estado.comprobaciones)                       // Sprint 11: "según 1 comprobación"
        assertEquals(100.0, estado.sitio.uptime30d!!, 0.001)
        assertEquals(184, repo.obtenerPorId(1)!!.tiempoRespuestaMs)
    }

    @Test
    fun reintentar_sinConexion_noHaceNada() = runTest {
        red.conectado.value = false
        val vm = DetalleSitioViewModel(repo, comprobador, red, ioDispatcher = mainRule.dispatcher)
        vm.cargarDetalle(1)

        vm.reintentarComprobacion()

        assertTrue(comprobador.comprobadas.isEmpty())
        assertEquals(EstadoSitio.DESCONOCIDO, repo.obtenerPorId(1)!!.estado)
    }

    // ---------- Sprint 13: salud web ----------

    @Test
    fun guardarAnalisis_poneIdYHoraYSeSustituye() = runTest {
        val primero = AnalisisEntity(titulo = "Antes", tecnologias = "Astro")
        repo.guardarAnalisis(1, primero, ahora = 10L)
        repo.guardarAnalisis(1, primero.copy(titulo = "Después"), ahora = 20L)

        val guardado = repo.obtenerAnalisis(1)!!
        assertEquals(1, guardado.sitioId)          // el repositorio pone el id del sitio
        assertEquals(20L, guardado.momento)        // y la hora del análisis
        assertEquals("Después", guardado.titulo)
        assertEquals(1, analisis.porSitio.value.size)   // 1-1: no se acumulan
    }

    @Test
    fun guardarAnalisis_deUnSitioBorrado_noGuardaNada() = runTest {
        repo.borrar(repo.obtenerPorId(1)!!)
        repo.guardarAnalisis(1, AnalisisEntity(titulo = "Huérfano"))
        assertNull(repo.obtenerAnalisis(1))
    }

    @Test
    fun comprobarTodos_primeroMideTodosYDespuesAnaliza() = runTest {
        comprobador.analisis["https://uno.com"] = AnalisisEntity(hosting = "Vercel")
        val vm = SitiosViewModel(repo, comprobador, red)
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        vm.comprobarTodos()

        // Las dos mediciones van antes que cualquier análisis: el análisis no infla los ms.
        val ultimaMedicion = comprobador.orden.indexOfLast { it.startsWith("comprobar:") }
        val primerAnalisis = comprobador.orden.indexOfFirst { it.startsWith("analizar:") }
        assertTrue(ultimaMedicion < primerAnalisis)
        assertEquals("Vercel", repo.obtenerAnalisis(1)!!.hosting)
        assertNull(repo.obtenerAnalisis(2))            // dos.com no devolvió análisis
    }

    @Test
    fun panel_saludMediaYAvisos() = runTest {
        val perfecto = AnalisisEntity(
            titulo = "Ok", tieneDescripcion = true, tieneOgImagen = true, tiposSchema = "Store",
            tieneRobots = true, tieneSitemap = true, redirigeHttps = true, idioma = "es", tieneViewport = true,
            cabecerasSeguridad = "strict-transport-security,content-security-policy,x-frame-options," +
                "x-content-type-options,referrer-policy,permissions-policy"
        )
        analisis.guardar(perfecto.copy(sitioId = 1))                      // 100, sin problemas
        analisis.guardar(perfecto.copy(sitioId = 2, titulo = null))       // 85, 1 problema (sin título)
        val vm = SitiosViewModel(repo, comprobador, red)
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        assertEquals(93, vm.uiState.value.saludMedia)                     // (100 + 85) / 2 = 92,5 → 93
        assertEquals(1, vm.uiState.value.avisosSalud)
        assertEquals(2, vm.uiState.value.puntuacionesSalud.size)
    }

    @Test
    fun detalle_cargaElAnalisis() = runTest {
        analisis.guardar(AnalisisEntity(sitioId = 1, hosting = "Vercel"))
        val vm = DetalleSitioViewModel(repo, comprobador, red, ioDispatcher = mainRule.dispatcher)
        vm.cargarDetalle(1)
        assertEquals("Vercel", (vm.uiState.value as DetalleUiState.Exito).analisis!!.hosting)
    }

    // ---------- Sprint 15: favicons ----------

    @Test
    fun necesitaFavicon_siNoTieneOTieneMasDe7Dias() = runTest {
        val dia = 24 * 60 * 60 * 1000L
        assertTrue(repo.necesitaFavicon(1, ahora = 100 * dia))           // aún no tiene
        repo.guardarFavicon(1, byteArrayOf(1), ahora = 100 * dia)
        assertFalse(repo.necesitaFavicon(1, ahora = 106 * dia))          // 6 días: vale
        assertTrue(repo.necesitaFavicon(1, ahora = 108 * dia))           // 8 días: se renueva
    }

    @Test
    fun guardarFavicon_deUnSitioBorrado_noGuardaNada() = runTest {
        repo.borrar(repo.obtenerPorId(1)!!)
        repo.guardarFavicon(1, byteArrayOf(1, 2, 3))
        assertTrue(iconos.porSitio.value.isEmpty())
    }

    @Test
    fun comprobarTodos_descargaElFaviconUnaVezYLoPasaAlPanel() = runTest {
        val png = byteArrayOf(9, 9, 9)
        comprobador.favicons["https://uno.com"] = png
        val vm = SitiosViewModel(repo, comprobador, red)
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        vm.comprobarTodos()
        assertTrue(vm.uiState.value.favicons[1].contentEquals(png))
        assertNull(vm.uiState.value.favicons[2])                          // dos.com no tiene icono

        // Segundo ↻: uno.com ya tiene icono reciente y no se vuelve a pedir; dos.com sí (no tenía).
        comprobador.orden.clear()
        vm.comprobarTodos()
        assertFalse("favicon:https://uno.com" in comprobador.orden)
        assertTrue("favicon:https://dos.com" in comprobador.orden)
        // Y nunca antes de terminar las mediciones (no infla los ms).
        assertTrue(comprobador.orden.indexOfLast { it.startsWith("comprobar:") } <
            comprobador.orden.indexOfFirst { it.startsWith("favicon:") })
    }
}

