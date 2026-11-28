package com.yeison.studioapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.data.local.SitioEntity
import com.yeison.studioapp.data.repository.SitioRepository
import com.yeison.studioapp.util.Formatos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Estado completo de la pantalla Panel (mockup 01). La UI solo lee esto: no calcula nada.
 *
 * @property sitios lista ya filtrada que se pinta en la LazyColumn.
 * @property totalSitios número total sin filtrar (para el resumen "4 / 5").
 * @property sitiosOk sitios en estado OK o LENTO (responden). Chip verde "4 OK".
 * @property sitiosCaidos sitios en estado CAIDO. Chip rojo "1 caída".
 * @property avisosCaducidad sitios con SSL o dominio que caduca en 30 días o menos. Chip ámbar.
 */
data class PanelUiState(
    val sitios: List<SitioEntity> = emptyList(),
    val busqueda: String = "",
    val soloCaidos: Boolean = false,
    val totalSitios: Int = 0,
    val sitiosOk: Int = 0,
    val sitiosCaidos: Int = 0,
    val avisosCaducidad: Int = 0,
    val ultimaComprobacion: Long? = null
)

/**
 * ViewModel del Panel. Recibe el repositorio por constructor (lo inyecta AppViewModelFactory).
 *
 * Flujo de datos: Room emite la lista → se combina con los filtros → se convierte en
 * StateFlow con `stateIn` → la pantalla lo recoge con collectAsStateWithLifecycle().
 * Tras una escritura (Checkbox, favorito, borrar) NO recargamos nada a mano: Room vuelve a
 * emitir la lista y la pantalla se actualiza sola.
 */
class SitiosViewModel(private val repository: SitioRepository) : ViewModel() {

    // Filtros que escribe el usuario. Son privados: la UI los cambia con las funciones on...()
    private val busqueda = MutableStateFlow("")
    private val soloCaidos = MutableStateFlow(false)

    val uiState: StateFlow<PanelUiState> =
        combine(repository.sitios, busqueda, soloCaidos) { lista, texto, caidos ->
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
                ultimaComprobacion = lista.mapNotNull { it.ultimaComprobacion }.maxOrNull()
            )
        }.stateIn(
            scope = viewModelScope,
            // Mantiene la consulta viva 5 s después de que la pantalla deje de observar:
            // así una rotación (que dura menos) no relanza la consulta a la BD.
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PanelUiState()
        )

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
}
