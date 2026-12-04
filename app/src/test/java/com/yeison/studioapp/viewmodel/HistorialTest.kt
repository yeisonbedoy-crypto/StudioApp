package com.yeison.studioapp.viewmodel

import com.yeison.studioapp.data.local.ComprobacionEntity
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.data.repository.SitioRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/** Sprint 12: datos del rediseño (historial por periodo, media/mín./máx. y resumen del Panel). */
@OptIn(ExperimentalCoroutinesApi::class)
class HistorialTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val sitios = FakeSitioDao()
    private val historial = FakeComprobacionDao()
    private val repo = SitioRepository(sitios, historial, FakeAnalisisDao(), FakeFaviconDao())
    private val ahora = System.currentTimeMillis()

    private fun comprobacion(haceMs: Long, ms: Int?, estado: EstadoSitio = EstadoSitio.OK) =
        ComprobacionEntity(sitioId = 1, momento = ahora - haceMs, estado = estado, tiempoMs = ms)

    @Before
    fun preparar() = runTest {
        sitios.insertar(SitioEntity(nombre = "uno.com", url = "https://uno.com"))
    }

    @Test
    fun resumen_mediaMinimoYMaximo_ignorandoLasCaidas() {
        val r = ResumenTiempos.de(
            listOf(comprobacion(0, 100), comprobacion(0, 301), comprobacion(0, null, EstadoSitio.CAIDO))
        )!!
        assertEquals(201, r.mediaMs)   // (100 + 301) / 2 = 200,5 → 201
        assertEquals(100, r.minimoMs)
        assertEquals(301, r.maximoMs)
    }

    @Test
    fun resumen_sinTiempos_esNull() {
        assertNull(ResumenTiempos.de(emptyList()))
        assertNull(ResumenTiempos.de(listOf(comprobacion(0, null, EstadoSitio.CAIDO))))
    }

    @Test
    fun historial_soloLaVentanaYDeLaMasAntiguaALaMasReciente() = runTest {
        historial.insertar(comprobacion(TimeUnit.HOURS.toMillis(1), 200))
        historial.insertar(comprobacion(TimeUnit.DAYS.toMillis(3), 300))
        historial.insertar(comprobacion(TimeUnit.HOURS.toMillis(5), 100))

        val dia = repo.historial(1, Periodo.DIA.ventanaMs, ahora)
        assertEquals(listOf(100, 200), dia.map { it.tiempoMs })          // hace 5 h, luego hace 1 h
        assertEquals(3, repo.historial(1, Periodo.SEMANA.ventanaMs, ahora).size)
    }

    @Test
    fun detalle_cambiarPeriodo_recargaHistorialYResumen() = runTest {
        historial.insertar(comprobacion(TimeUnit.HOURS.toMillis(2), 100))
        historial.insertar(comprobacion(TimeUnit.DAYS.toMillis(3), 300))
        val vm = DetalleSitioViewModel(repo, FakeComprobador(), FakeConectividad(), ioDispatcher = mainRule.dispatcher)

        vm.cargarDetalle(1)
        var estado = vm.uiState.value as DetalleUiState.Exito
        assertEquals(Periodo.DIA, estado.periodo)
        assertEquals(1, estado.historial.size)
        assertEquals(100, estado.resumen!!.mediaMs)

        vm.cambiarPeriodo(Periodo.SEMANA)
        estado = vm.uiState.value as DetalleUiState.Exito
        assertEquals(2, estado.historial.size)
        assertEquals(200, estado.resumen!!.mediaMs)

        vm.cargarDetalle(1)                                                // p. ej. al volver de Editar
        assertEquals(Periodo.SEMANA, (vm.uiState.value as DetalleUiState.Exito).periodo)
    }

    @Test
    fun panel_resumenConDatosReales() = runTest {
        val hoy = LocalDate.now()
        sitios.actualizar(
            sitios.obtenerPorId(1)!!.copy(
                estado = EstadoSitio.OK, tiempoRespuestaMs = 200, uptime30d = 100.0,
                sslCaducaEpochDay = hoy.plusDays(60).toEpochDay()
            )
        )
        sitios.insertar(
            SitioEntity(
                nombre = "dos.es", url = "https://dos.es", estado = EstadoSitio.LENTO,
                tiempoRespuestaMs = 1_401, uptime30d = 90.0, sslCaducaEpochDay = hoy.plusDays(12).toEpochDay()
            )
        )
        sitios.insertar(
            SitioEntity(nombre = "tres.org", url = "https://tres.org", estado = EstadoSitio.CAIDO, tiempoRespuestaMs = 50)
        )
        val vm = SitiosViewModel(repo, FakeComprobador(), FakeConectividad())
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        val e = vm.uiState.value
        assertEquals(95.0, e.uptimeMedio!!, 0.001)       // solo los que tienen uptime
        assertEquals(801, e.respuestaMediaMs)             // (200 + 1401) / 2; el caído no cuenta
        assertEquals(2, e.tiemposMs.size)
        assertEquals(12, e.sslMasProximoDias)
    }

    @Test
    fun panel_sinDatos_resumenVacio() = runTest {
        val vm = SitiosViewModel(repo, FakeComprobador(), FakeConectividad())
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        assertNull(vm.uiState.value.uptimeMedio)
        assertNull(vm.uiState.value.respuestaMediaMs)
        assertNull(vm.uiState.value.sslMasProximoDias)
    }
}
