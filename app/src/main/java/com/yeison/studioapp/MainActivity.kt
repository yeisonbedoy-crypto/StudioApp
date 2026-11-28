package com.yeison.studioapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yeison.studioapp.navigation.AppNavHost
import com.yeison.studioapp.ui.theme.StudioAppTheme
import com.yeison.studioapp.viewmodel.AppViewModelFactory

/**
 * Única Activity de la app. Solo hace dos cosas:
 *  1. Crea la Factory con el repositorio que guarda StudioApplication.
 *  2. Dibuja el tema y el grafo de navegación.
 *
 * Toda la interfaz son Composables; la Activity no contiene lógica ni toca la base de datos.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as StudioApplication
        val factory = AppViewModelFactory(app.sitioRepository, app.comprobador, app.conectividad)

        setContent {
            StudioAppTheme {
                AppNavHost(factory = factory)
            }
        }
    }
}
