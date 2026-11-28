package com.yeison.studioapp.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.data.repository.SitioRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    /** Sitio encontrado: la pantalla muestra sus métricas. */
    data class Exito(val sitio: SitioEntity) : DetalleUiState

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
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    // Patrón "backing property": dentro se modifica (_uiState), fuera solo se lee (uiState).
    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Cargando)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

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
                if (sitio != null) DetalleUiState.Exito(sitio)
                else DetalleUiState.Error(R.string.error_sitio_no_encontrado)
        }
    }
}
