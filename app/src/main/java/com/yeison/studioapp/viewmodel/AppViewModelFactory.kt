package com.yeison.studioapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.yeison.studioapp.data.network.ComprobadorSitio
import com.yeison.studioapp.data.network.Conectividad
import com.yeison.studioapp.data.repository.SitioRepository

/**
 * Fábrica de ViewModels de la app (sustituye a Hilt/Koin, prohibidos en la actividad).
 *
 * ¿Por qué hace falta? Nuestros ViewModels reciben el repositorio en el constructor. Por defecto
 * Android solo sabe crear ViewModels SIN parámetros, así que le damos esta fábrica que sabe cómo
 * construirlos.
 *
 * ¿Cómo se usa? En la pantalla: `viewModel<SitiosViewModel>(factory = factory)`.
 *  1. Android busca en el ViewModelStore del destino si ya existe un SitiosViewModel.
 *  2. Si existe, lo devuelve (por eso el estado sobrevive a la rotación) y NO llama a create().
 *  3. Si no existe, llama a create(SitiosViewModel::class.java) y lo guarda para la próxima vez.
 *
 * Así la interfaz nunca toca el repositorio ni el DAO: solo pide ViewModels.
 */
class AppViewModelFactory(
    private val repository: SitioRepository,
    private val comprobador: ComprobadorSitio,
    private val conectividad: Conectividad
) : ViewModelProvider.Factory {

    // El cast "as T" no se puede comprobar al compilar (genéricos borrados en tiempo de ejecución),
    // por eso se silencia el aviso. Es seguro: antes comprobamos la clase con isAssignableFrom.
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(SitiosViewModel::class.java) ->
            SitiosViewModel(repository, comprobador, conectividad)

        modelClass.isAssignableFrom(DetalleSitioViewModel::class.java) ->
            DetalleSitioViewModel(repository, comprobador, conectividad)

        modelClass.isAssignableFrom(SitioFormViewModel::class.java) ->
            SitioFormViewModel(repository)

        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    } as T
}
