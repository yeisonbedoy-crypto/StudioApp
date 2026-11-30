package com.yeison.studioapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp

private val EsquemaClaro = lightColorScheme(
    primary = Salvia,
    onPrimary = Superficie,
    primaryContainer = SalviaContenedor,
    onPrimaryContainer = SalviaProfunda,
    secondary = Salvia,
    onSecondary = Superficie,
    // Material 3 usa estos tonos en el menú lateral, diálogos y elementos seleccionados.
    // Por defecto son lilas; los fijamos a la paleta salvia.
    secondaryContainer = SalviaContenedor,
    onSecondaryContainer = SalviaProfunda,
    background = FondoCalido,
    onBackground = Tinta,
    surface = Superficie,
    onSurface = Tinta,
    surfaceVariant = SuperficieTenue,
    onSurfaceVariant = TintaSuave,
    outline = TintaSuave,
    outlineVariant = Linea,
    surfaceContainerLowest = Superficie,
    surfaceContainerLow = Superficie,
    surfaceContainer = FondoCalido,
    surfaceContainerHigh = Superficie,
    surfaceContainerHighest = SuperficieTenue,
    error = EstadosClaro.caido.texto,
    errorContainer = EstadosClaro.caido.fondo
)

private val EsquemaOscuro = darkColorScheme(
    primary = SalviaClara,
    onPrimary = SalviaNoche,
    primaryContainer = SalviaContenedorOscuro,
    onPrimaryContainer = SalviaNiebla,
    secondary = SalviaClara,
    onSecondary = SalviaNoche,
    secondaryContainer = SalviaContenedorOscuro,
    onSecondaryContainer = SalviaNiebla,
    background = FondoNoche,
    onBackground = TintaClara,
    surface = SuperficieNoche,
    onSurface = TintaClara,
    surfaceVariant = SuperficieNocheTenue,
    onSurfaceVariant = TintaClaraSuave,
    outline = TintaClaraSuave,
    outlineVariant = LineaNoche,
    surfaceContainerLowest = SuperficieNoche,
    surfaceContainerLow = SuperficieNoche,
    surfaceContainer = FondoNoche,
    surfaceContainerHigh = SuperficieNoche,
    surfaceContainerHighest = SuperficieNocheTenue,
    error = EstadosOscuro.caido.texto,
    errorContainer = EstadosOscuro.caido.fondo
)

/** Formas: tarjetas muy redondeadas como en la referencia (large = 20 dp). */
private val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * Tema de StudioApp.
 * No usamos "dynamic color" (colores del fondo de pantalla en Android 12+) para que la app
 * mantenga su identidad visual en todos los dispositivos (API 26 y API 33+).
 */
@Composable
fun StudioAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalColoresEstado provides if (darkTheme) EstadosOscuro else EstadosClaro) {
        MaterialTheme(
            colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
            typography = Typography,
            shapes = Formas,
            content = content
        )
    }
}

/** Acceso a los colores de estado igual que a MaterialTheme: `StudioTema.estados.ok.texto`. */
object StudioTema {
    val estados: ColoresEstado
        @Composable @ReadOnlyComposable
        get() = LocalColoresEstado.current
}
