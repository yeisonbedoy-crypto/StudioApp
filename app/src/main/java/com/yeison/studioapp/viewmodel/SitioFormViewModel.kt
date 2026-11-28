package com.yeison.studioapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeison.studioapp.data.repository.SitioRepository
import kotlinx.coroutines.launch

/**
 * ViewModel del formulario de alta y edición de sitios.
 *
 * Usa `mutableStateOf` (estado de Compose) en lugar de StateFlow: la UT2 admite ambos y así
 * el proyecto muestra las dos formas. Compose recompone automáticamente quien lea `formState`.
 *
 * En la fase 2 el estado vivía en el Composable con `remember`. Al moverlo al ViewModel,
 * lo escrito sobrevive a la rotación de pantalla.
 */
class SitioFormViewModel(private val repository: SitioRepository) : ViewModel() {

    /** Estado del formulario. `private set`: solo este ViewModel puede cambiarlo. */
    var formState by mutableStateOf(SitioFormState())
        private set

    /** Pasa a true cuando se ha guardado; la pantalla entonces vuelve atrás. */
    var guardado by mutableStateOf(false)
        private set

    private var cargadoParaEditar = false

    /** Modo edición: rellena el formulario con el sitio guardado (solo la primera vez). */
    fun cargarParaEditar(sitioId: Int) {
        if (cargadoParaEditar) return     // al rotar no machacamos lo que el usuario ya cambió
        cargadoParaEditar = true
        viewModelScope.launch {
            repository.obtenerPorId(sitioId)?.let { formState = SitioFormState.desdeEntidad(it) }
        }
    }

    // Un evento por campo: la pantalla no modifica el estado, solo avisa del cambio.
    fun onNombreChange(valor: String) { formState = formState.copy(nombre = valor) }
    fun onUrlChange(valor: String) { formState = formState.copy(url = valor.trim()) }
    fun onClienteChange(valor: String) { formState = formState.copy(cliente = valor) }
    fun onSslChange(valor: String) { formState = formState.copy(sslCaduca = valor) }
    fun onDominioChange(valor: String) { formState = formState.copy(dominioCaduca = valor) }
    fun onDeployChange(valor: String) { formState = formState.copy(ultimoDeploy = valor) }
    fun onMonitorizadoChange(valor: Boolean) { formState = formState.copy(monitorizado = valor) }

    /** INSERT si es nuevo, UPDATE si es edición. No hace nada si el formulario no es válido. */
    fun guardar() {
        val f = formState
        if (!f.esValido) return
        viewModelScope.launch {
            if (!f.esEdicion) {
                repository.insertar(f.aEntidad())
            } else {
                // Conservamos lo que el formulario no edita (estado, ms, uptime, última comprobación)
                val previo = repository.obtenerPorId(f.id) ?: return@launch
                repository.actualizar(
                    f.aEntidad().copy(
                        estado = previo.estado,
                        tiempoRespuestaMs = previo.tiempoRespuestaMs,
                        uptime30d = previo.uptime30d,
                        ultimaComprobacion = previo.ultimaComprobacion
                    )
                )
            }
            guardado = true
        }
    }
}
