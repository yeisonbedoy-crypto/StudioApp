package com.yeison.studioapp.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Sprint 12 · Paleta "salvia" (referencia ref1 + skill UI/UX Pro Max, perfil "Sage neutral").
// Contrastes WCAG calculados y documentados en BITACORA.md (todos >= 4.5:1).

// --- Modo claro ---
val Salvia = Color(0xFF4E7360)              // primary: botones, tarjeta destacada, FAB (5.32 con blanco)
val SalviaContenedor = Color(0xFFDCE7DF)    // chips y elemento seleccionado del menú
val SalviaProfunda = Color(0xFF23402F)      // texto sobre SalviaContenedor (8.96)
val FondoCalido = Color(0xFFEEEDE8)         // fondo gris cálido de las pantallas
val Superficie = Color(0xFFFFFFFF)          // tarjetas
val SuperficieTenue = Color(0xFFF5F4F0)     // campos y zonas secundarias dentro de una tarjeta
val Tinta = Color(0xFF1C1F1D)               // texto principal (14.18 sobre el fondo)
val TintaSuave = Color(0xFF626763)          // texto secundario (4.92 sobre el fondo)
val Linea = Color(0xFFE2E1DB)               // separadores finos

// --- Modo oscuro ---
val SalviaClara = Color(0xFF9CC3AA)         // primary oscuro (8.74 sobre el fondo)
val SalviaNoche = Color(0xFF13281C)         // texto sobre SalviaClara
val SalviaContenedorOscuro = Color(0xFF2F4A3B)
val SalviaNiebla = Color(0xFFCFE5D6)        // texto sobre SalviaContenedorOscuro (7.32)
val FondoNoche = Color(0xFF1A1D1B)
val SuperficieNoche = Color(0xFF232724)
val SuperficieNocheTenue = Color(0xFF2B302C)
val TintaClara = Color(0xFFE6E8E5)          // 12.28 sobre la superficie
val TintaClaraSuave = Color(0xFFA7ACA8)     // 7.37 sobre el fondo
val LineaNoche = Color(0xFF343935)

/** Texto y fondo de un estado. El estado siempre va acompañado de texto, no solo de color. */
@Immutable
data class ParColor(val texto: Color, val fondo: Color)

/**
 * Colores semánticos de los estados de un sitio. Material 3 no tiene "ok/lento/caído",
 * así que van en un CompositionLocal con versión clara y oscura (antes eran constantes
 * globales y no cambiaban en modo oscuro).
 */
@Immutable
data class ColoresEstado(
    val ok: ParColor,
    val lento: ParColor,
    val caido: ParColor,
    val desconocido: ParColor
)

val EstadosClaro = ColoresEstado(
    ok = ParColor(Color(0xFF2F6B47), Color(0xFFE3EEE6)),          // 5.32
    lento = ParColor(Color(0xFF8A4B06), Color(0xFFF8EBD3)),       // 5.77
    caido = ParColor(Color(0xFFA3261B), Color(0xFFFBE4E1)),       // 6.06
    desconocido = ParColor(TintaSuave, Color(0xFFECEBE6))         // 4.83
)

val EstadosOscuro = ColoresEstado(
    ok = ParColor(Color(0xFF8FD0A6), Color(0xFF1F3A2A)),          // 6.92
    lento = ParColor(Color(0xFFF0B866), Color(0xFF3D2D12)),       // 7.43
    caido = ParColor(Color(0xFFF2998F), Color(0xFF45201C)),       // 6.59
    desconocido = ParColor(TintaClaraSuave, Color(0xFF2E322F))    // 5.65
)

val LocalColoresEstado = staticCompositionLocalOf { EstadosClaro }
