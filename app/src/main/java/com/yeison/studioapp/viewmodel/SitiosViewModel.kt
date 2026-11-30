package com.yeison.studioapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.data.network.ComprobadorSitio
import com.yeison.studioapp.data.network.Conectividad
import com.yeison.studioapp.data.repository.SitioRepository
import com.yeison.studioapp.util.Formatos
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Estado completo de la pantalla Panel (mockup 01). La UI solo lee esto: no calcula nada.
 *
 * @property sitios lista ya filtrada que se pinta en la LazyColumn.
 * @property totalSitios número total sin filtrar.
 * @property sitiosOk sitios en estado OK o LENTO (responden). Chip verde "4 OK".
 * @property sitiosCaidos sitios en estado CAIDO. Chip rojo "1 caída".
 * @property avisosCaducidad sitios con SSL o dominio que caduca en 30 días o menos. Chip ámbar.
 * @property hayConexion false → banner "Sin conexión" (mockup 05) y comprobaciones desactivadas.
 * @property comprobando true mientras se comprueban los sitios (botón ↻ girando).
 * @property uptimeMedio media del uptime de 30 días de los sitios que lo tienen (Sprint 12, ficha salvia).
 * @property respuestaMediaMs media de los ms de los sitios que respondieron en su última comprobación.
 * @property tiemposMs ms de cada sitio con dato, en el orden de la lista: las barras de la ficha.
 * @property sslMasProximoDias días hasta la caducidad SSL más cercana; null si ningún sitio la tiene.
 */
data class PanelUiState(
    val sitios: List<SitioEntity> = emptyList(),
    val busqueda: String = "",
    val soloCaidos: Boolean = false,
    val totalSitios: Int = 0,
    val sitiosOk: Int = 0,
    val sitiosCaidos: Int = 0,
    val avisosCaducidad: Int = 0,
    val ultimaComprobacion: Long? = null,
    val hayConexion: Boolean = true,
    val comprobando: Boolean = false,
    val uptimeMedio: Double? = null,
    val respuestaMediaMs: Int? = null,
    val tiemposMs: List<Int> = emptyList(),
    val sslMasProximoDias: Int? = null
)

/**
 * ViewModel del Panel. Recibe sus dependencias por constructor (las inyecta AppViewModelFactory).
 *
 * Flujo de datos: Room emite la lista → se combina con los filtros, la conectividad y el estado de
 * comprobación → se convierte en StateFlow con `stateIn` → la pantalla lo recoge con
 * collectAsStateWithLifecycle(). Tras una escritura NO recargamos nada a mano: Room vuelve a
 * emitir la lista y la pantalla se actualiza sola.
 */
class SitiosViewModel(
    private val repository: SitioRepository,
    private val comprobador: ComprobadorSitio,
    conectividad: Conectividad
) : ViewModel() {

    // Filtros que escribe el usuario. Son privados: la UI los cambia con las funciones on...()
    private val busqueda = MutableStateFlow("")
    private val soloCaidos = MutableStateFlow(false)
    private val comprobando = MutableStateFlow(false)

    // Se comparte para poder consultarlo también en comprobarTodos().
    private val hayConexion: StateFlow<Boolean> =
        conectividad.hayConexion.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val uiState: StateFlow<PanelUiState> =
        combine(repository.sitios, busqueda, soloCaidos, hayConexion, comprobando) { lista, texto, caidos, red, comp ->
            PanelUiState(
                sitios = lista
                    .filter { it.nombre.contains(texto.trim(), ignoreCase = true) }
                    .filter { !caidos || it.estado == EstadoSitio.CAIDO },
                busqueda = texto,
                soloCaidos = caidos,
                totalSitios = lista.size,
                sitiosOk = lista.count { it.estado == EstadoSitio.OK || it.estado == EstadoSitio.LENTO },
                sitiosCaidos = lista.count { it.estado == EstadoSitio.CAIDO },
                avisosCaducidad = lista.count {
                    Formatos.caducaPronto(it.sslCaducaEpochDay) || Formatos.caducaPronto(it.dominioCaducaEpochDay)
                },
                ultimaComprobacion = lista.mapNotNull { it.ultimaComprobacion }.maxOrNull(),
                hayConexion = red,
                comprobando = comp,
                uptimeMedio = lista.mapNotNull { it.uptime30d }.takeIf { it.isNotEmpty() }?.average(),
                respuestaMediaMs = respondidos(lista).takeIf { it.isNotEmpty() }?.let { Math.round(it.average()).toInt() },
                tiemposMs = respondidos(lista),
                sslMasProximoDias = lista.mapNotNull { it.sslCaducaEpochDay }.minOrNull()?.let { Formatos.diasHasta(it) }
            )
        }.stateIn(
            scope = viewModelScope,
            // Mantiene la consulta viva 5 s después de que la pantalla deje de observar:
            // así una rotación (que dura menos) no relanza la consulta a la BD.
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PanelUiState()
        )

    /** ms de los sitios que respondieron (los caídos no tienen tiempo). */
    private fun respondidos(lista: List<SitioEntity>): List<Int> =
        lista.filter { it.estado != EstadoSitio.CAIDO }.mapNotNull { it.tiempoRespuestaMs }

    fun onBusquedaChange(texto: String) {
        busqueda.value = texto
    }

    fun onSoloCaidosChange(valor: Boolean) {
        soloCaidos.value = valor
    }

    /** UPDATE: Checkbox "Monitorizado" de la tarjeta. */
    fun alternarMonitorizado(sitio: SitioEntity) {
        viewModelScope.launch {
            repository.actualizar(sitio.copy(monitorizado = !sitio.monitorizado))
        }
    }

    /** UPDATE: icono de favorito. */
    fun alternarFavorito(sitio: SitioEntity) {
        viewModelScope.launch {
            repository.actualizar(sitio.copy(favorito = !sitio.favorito))
        }
    }

    /** DELETE. */
    fun borrar(sitio: SitioEntity) {
        viewModelScope.launch {
            repository.borrar(sitio)
        }
    }

    /**
     * Botón ↻ del mockup 01: comprueba A LA VEZ todos los sitios con "Monitorizado" marcado.
     *
     * - Sin conexión no hace nada: si comprobáramos, todos saldrían "caídos" por culpa del móvil.
     * - `async` lanza una corrutina por sitio y `awaitAll` espera a que terminen todas.
     * - `coroutineScope` hace que, si el ViewModel se destruye, se cancelen todas las peticiones.
     */
    fun comprobarTodos() {
        if (comprobando.value || !hayConexion.value) return
        viewModelScope.launch {
            comprobando.value = true
            try {
                val aComprobar = repository.sitios.first().filter { it.monitorizado }
                coroutineScope {
                    aComprobar.map { sitio ->
                        async { repository.registrarComprobacion(sitio.id, comprobador.comprobar(sitio.url)) }
                    }.awaitAll()
                }
            } finally {
                comprobando.value = false
            }
        }
    }
}
