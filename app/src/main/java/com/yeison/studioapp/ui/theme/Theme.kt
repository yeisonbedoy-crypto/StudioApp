package com.yeison.studioapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaClaro = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = SuperficieBlanca,
    primaryContainer = AzulContenedor,
    onPrimaryContainer = AzulPrimario,
    background = FondoClaro,
    onBackground = TextoPrincipal,
    surface = SuperficieBlanca,
    onSurface = TextoPrincipal,
    onSurfaceVariant = TextoSecundario,
    outlineVariant = BordeTarjeta,
    // Material 3 usa estos tonos en el menú lateral, diálogos y elementos seleccionados.
    // Por defecto son lilas; los fijamos a la paleta de los mockups.
    secondaryContainer = AzulContenedor,
    onSecondaryContainer = AzulPrimario,
    surfaceContainerLowest = SuperficieBlanca,
    surfaceContainerLow = SuperficieBlanca,
    surfaceContainer = FondoClaro,
    surfaceContainerHigh = SuperficieBlanca,
    surfaceContainerHighest = FondoClaro,
    error = EstadoRojo
)

private val EsquemaOscuro = darkColorScheme(
    primary = AzulPrimarioOscuro,
    background = FondoOscuro,
    surface = SuperficieOscura,
    error = EstadoRojo
)

/**
 * Tema de StudioApp.
 * No usamos "dynamic color" (colores del fondo de pantalla en Android 12+) para que la app
 * se vea igual que en los mockups en todos los dispositivos (API 26 y API 33+).
 */
@Composable
fun StudioAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        content = content
    )
}
