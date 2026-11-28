package com.yeison.studioapp.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.data.network.ComprobadorSitio
import com.yeison.studioapp.data.network.Conectividad
import com.yeison.studioapp.data.repository.SitioRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Los tres estados posibles de la pantalla de detalle (patrón de la fase 7).
 *
 * Es una interfaz SELLADA: no puede haber más estados que estos tres, así que el `when`
 * de la pantalla está obligado a tratarlos todos (el compilador avisa si falta uno).
 */
sealed interface DetalleUiState {
    /** Consultando la base de datos: la pantalla muestra un CircularProgressIndicator. */
    data object Cargando : DetalleUiState

    /**
     * Sitio encontrado: la pantalla muestra sus métricas.
     * @property comprobando true mientras se ejecuta "Reintentar comprobación" (Sprint 7).
     * @property comprobaciones cuántas comprobaciones de los últimos 30 días hay en el historial;
     *           el uptime se calcula con ellas (Sprint 11). 0 = el uptime es un dato de ejemplo o manual.
     */
    data class Exito(
        val sitio: SitioEntity,
        val comprobando: Boolean = false,
        val comprobaciones: Int = 0
    ) : DetalleUiState

    /**
     * Algo ha ido mal. Guardamos el ID de un texto de strings.xml (no el texto en sí),
     * para respetar la prohibición de cadenas escritas en el código.
     */
    data class Error(@param:StringRes val mensaje: Int) : DetalleUiState
}

/**
 * ViewModel de la pantalla de detalle de un sitio (mockup 02).
 *
 * @param ioDispatcher hilo donde se hace la lectura. Por defecto Dispatchers.IO (fase 7);
 *        en los tests se sustituye por uno de prueba.
 */
class DetalleSitioViewModel(
    private val repository: SitioRepository,
    private val comprobador: ComprobadorSitio,
    conectividad: Conectividad,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    // Patrón "backing property": dentro se modifica (_uiState), fuera solo se lee (uiState).
    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Cargando)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    /** Estado de la red: sin conexión, el botón "Reintentar" se desactiva (mockup 05). */
    val hayConexion: StateFlow<Boolean> =
        conectividad.hayConexion.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    /**
     * Carga el sitio con ese id. La pantalla la llama desde LaunchedEffect(sitioId), es decir,
     * una vez al entrar y otra solo si cambia el id.
     */
    fun cargarDetalle(sitioId: Int) {
        viewModelScope.launch {
            _uiState.value = DetalleUiState.Cargando
            // Lectura en un hilo secundario (fase 7). Room ya es main-safe con suspend,
            // pero así queda explícito y es imprescindible para operaciones de red.
            val sitio = withContext(ioDispatcher) { repository.obtenerPorId(sitioId) }
            _uiState.value =
                if (sitio != null) {
                    val n = withContext(ioDispatcher) { repository.contarComprobaciones(sitioId) }
                    DetalleUiState.Exito(sitio, comprobaciones = n)
                } else {
                    DetalleUiState.Error(R.string.error_sitio_no_encontrado)
                }
        }
    }

    /**
     * Botón "Reintentar comprobación" (mockup 02): hace la petición HTTP en segundo plano,
     * guarda el resultado en Room y muestra los datos nuevos. Mientras tanto, la pantalla
     * sigue mostrando los datos anteriores con el botón en modo "Comprobando…".
     */
    fun reintentarComprobacion() {
        val actual = (_uiState.value as? DetalleUiState.Exito) ?: return
        if (actual.comprobando || !hayConexion.value) return
        viewModelScope.launch {
            _uiState.value = actual.copy(comprobando = true)
            val resultado = withContext(ioDispatcher) { comprobador.comprobar(actual.sitio.url) }
            val actualizado = repository.registrarComprobacion(actual.sitio.id, resultado)
            _uiState.value =
                if (actualizado != null) {
                    DetalleUiState.Exito(
                        actualizado,
                        comprobaciones = repository.contarComprobaciones(actualizado.id)
                    )
                } else {
                    DetalleUiState.Error(R.string.error_sitio_no_encontrado)
                }
        }
    }
}
