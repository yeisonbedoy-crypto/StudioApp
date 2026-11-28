package com.yeison.studioapp.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta tomada de la maqueta de la UT1 (yeiStuido_maqueta.html, variables CSS --accent, --ok...)
val AzulPrimario = Color(0xFF3B5BDB)       // --accent: botones y acentos ("Reintentar comprobación")
val AzulContenedor = Color(0xFFDBE4FF)     // fondo del avatar y del elemento seleccionado del menú
val FondoClaro = Color(0xFFF4F5F7)         // fondo gris muy claro de las pantallas
val SuperficieBlanca = Color(0xFFFFFFFF)   // tarjetas
val BordeTarjeta = Color(0xFFE3E6EC)       // borde fino de las tarjetas
val TextoPrincipal = Color(0xFF17202E)     // --ink
val TextoSecundario = Color(0xFF5F6878)    // --muted

// Semáforo de estados (siempre acompañado de texto, por accesibilidad)
val EstadoVerde = Color(0xFF15803D)        // --ok
val EstadoAmbar = Color(0xFFB45309)        // --warn
val EstadoRojo = Color(0xFFB91C1C)         // --bad
val EstadoGris = Color(0xFF868E96)         // sin comprobar

// Fondos suaves de los chips de resumen y avisos ("4 OK", "1 caída", "1 aviso SSL")
val VerdeSuave = Color(0xFFDCFCE7)
val RojoSuave = Color(0xFFFEE2E2)
val AmbarSuave = Color(0xFFFEF3C7)
val GrisSuave = Color(0xFFF1F3F5)          // etiqueta "Sin comprobar"
val TextoAviso = Color(0xFF7C2D12)         // texto oscuro sobre el fondo ámbar (buen contraste)

// Variante oscura (mismas variables de la maqueta en modo oscuro)
val AzulPrimarioOscuro = Color(0xFF8FA6FF)
val FondoOscuro = Color(0xFF111722)
val SuperficieOscura = Color(0xFF1A2230)
