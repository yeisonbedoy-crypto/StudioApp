package com.yeison.studioapp.navigation

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yeison.studioapp.ui.components.AppDrawer
import com.yeison.studioapp.ui.screens.AcercaDeScreen
import com.yeison.studioapp.ui.screens.DetalleSitioScreen
import com.yeison.studioapp.ui.screens.FormularioSitioScreen
import com.yeison.studioapp.ui.screens.PanelScreen
import com.yeison.studioapp.ui.screens.VistaPreviaScreen
import com.yeison.studioapp.viewmodel.AppViewModelFactory
import com.yeison.studioapp.viewmodel.DetalleSitioViewModel
import com.yeison.studioapp.viewmodel.SitioFormViewModel
import com.yeison.studioapp.viewmodel.SitiosViewModel
import kotlinx.coroutines.launch

/** Rutas en las que se puede abrir el menú lateral (pantallas principales). */
private val rutasConDrawer = setOf(Ruta.Panel.path, Ruta.NuevoSitio.path, Ruta.AcercaDe.path)

/**
 * Grafo de navegación de la app, envuelto en el menú lateral (ModalNavigationDrawer, fase 6).
 *
 * Cada `composable(...)` es un destino. Los ViewModels se piden con `viewModel(factory = factory)`:
 * cada destino tiene su propio ViewModelStore, así que el ViewModel vive mientras el destino esté
 * en la pila y se destruye al salir de él.
 *
 * Las pantallas no conocen el NavController: reciben lambdas (onSitioClick, onVolver...).
 * Así se pueden reutilizar y previsualizar sin navegación.
 */
@Composable
fun AppNavHost(
    factory: AppViewModelFactory,
    navController: NavHostController = rememberNavController()
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    // open()/close() son funciones suspend (animación): se lanzan en una corrutina (fase 6).
    val abrirMenu: () -> Unit = { scope.launch { drawerState.open() } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        // En Detalle y Editar se desactiva el gesto para no abrir el menú por accidente.
        gesturesEnabled = rutaActual in rutasConDrawer,
        drawerContent = {
            AppDrawer(
                rutaActual = rutaActual,
                onDestino = { ruta ->
                    scope.launch { drawerState.close() }
                    if (ruta.path != rutaActual) {
                        navController.navigate(ruta.path) {
                            // Deja el Panel como base de la pila: "atrás" siempre vuelve al Panel.
                            popUpTo(Ruta.Panel.path)
                            // No apila dos veces la misma pantalla.
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
    ) {
        NavHost(navController = navController, startDestination = Ruta.Panel.path) {

            composable(Ruta.Panel.path) {
                val vm: SitiosViewModel = viewModel(factory = factory)
                PanelScreen(
                    viewModel = vm,
                    onAbrirMenu = abrirMenu,
                    onSitioClick = { id -> navController.navigate(Ruta.Detalle.crearRuta(id)) },
                    onNuevoSitio = { navController.navigate(Ruta.NuevoSitio.path) }
                )
            }

            composable(
                route = Ruta.Detalle.path,
                arguments = listOf(navArgument(Ruta.ARG_SITIO_ID) { type = NavType.IntType })
            ) { backStackEntry ->
                val sitioId = backStackEntry.arguments?.getInt(Ruta.ARG_SITIO_ID) ?: return@composable
                val vm: DetalleSitioViewModel = viewModel(factory = factory)
                DetalleSitioScreen(
                    sitioId = sitioId,
                    viewModel = vm,
                    onVolver = { navController.popBackStack() },
                    onEditar = { navController.navigate(Ruta.Editar.crearRuta(sitioId)) },
                    onVistaPrevia = { navController.navigate(Ruta.VistaPrevia.crearRuta(sitioId)) }
                )
            }

            composable(
                route = Ruta.VistaPrevia.path,
                arguments = listOf(navArgument(Ruta.ARG_SITIO_ID) { type = NavType.IntType })
            ) { backStackEntry ->
                val sitioId = backStackEntry.arguments?.getInt(Ruta.ARG_SITIO_ID) ?: return@composable
                val vm: DetalleSitioViewModel = viewModel(factory = factory)
                VistaPreviaScreen(sitioId = sitioId, viewModel = vm, onVolver = { navController.popBackStack() })
            }

            composable(Ruta.NuevoSitio.path) {
                val vm: SitioFormViewModel = viewModel(factory = factory)
                FormularioSitioScreen(
                    sitioId = null,
                    viewModel = vm,
                    onAbrirMenu = abrirMenu,
                    onVolver = null,
                    onTerminado = { navController.popBackStack() }
                )
            }

            composable(
                route = Ruta.Editar.path,
                arguments = listOf(navArgument(Ruta.ARG_SITIO_ID) { type = NavType.IntType })
            ) { backStackEntry ->
                val sitioId = backStackEntry.arguments?.getInt(Ruta.ARG_SITIO_ID) ?: return@composable
                val vm: SitioFormViewModel = viewModel(factory = factory)
                FormularioSitioScreen(
                    sitioId = sitioId,
                    viewModel = vm,
                    onAbrirMenu = null,
                    onVolver = { navController.popBackStack() },
                    onTerminado = { navController.popBackStack() }
                )
            }

            composable(Ruta.AcercaDe.path) {
                AcercaDeScreen(onAbrirMenu = abrirMenu)
            }
        }
    }
}
