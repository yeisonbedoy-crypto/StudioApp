package com.yeison.studioapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontWeight
import com.yeison.studioapp.R

// Sprint 12 · Pareja "Geometric Modern" de la skill UI/UX Pro Max:
// Outfit para títulos y cifras, Work Sans para el texto. Son fuentes variables (un solo .ttf
// por familia, licencia OFL en docs/licencias) empaquetadas en res/font: no se descarga nada.

// FontVariation sigue marcada como experimental en Compose; funciona desde API 26 (minSdk).
@OptIn(ExperimentalTextApi::class)
private fun variable(recurso: Int, peso: FontWeight) = Font(
    resId = recurso,
    weight = peso,
    variationSettings = FontVariation.Settings(FontVariation.weight(peso.weight))
)

private val pesos = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)

val Outfit = FontFamily(pesos.map { variable(R.font.outfit, it) })
val WorkSans = FontFamily(pesos.map { variable(R.font.work_sans, it) })

private val base = Typography()

// Se mantienen los tamaños de Material 3 (legibles y escalables con la fuente del sistema);
// solo cambian la familia y el peso.
val Typography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    displayMedium = base.displayMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    displaySmall = base.displaySmall.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    headlineLarge = base.headlineLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    headlineMedium = base.headlineMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    headlineSmall = base.headlineSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
    titleSmall = base.titleSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.Medium),
    bodyLarge = base.bodyLarge.copy(fontFamily = WorkSans),
    bodyMedium = base.bodyMedium.copy(fontFamily = WorkSans),
    bodySmall = base.bodySmall.copy(fontFamily = WorkSans),
    labelLarge = base.labelLarge.copy(fontFamily = WorkSans, fontWeight = FontWeight.Medium),
    labelMedium = base.labelMedium.copy(fontFamily = WorkSans, fontWeight = FontWeight.Medium),
    labelSmall = base.labelSmall.copy(fontFamily = WorkSans, fontWeight = FontWeight.Medium)
)
