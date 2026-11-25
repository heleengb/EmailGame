package com.ulpgc.EmailGame.view.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Paleta de EmailG@me (tema oscuro con morados, a juego con el logo)

// Fondos
val Night = Color(0xFF131118)          // fondo de la app
val NightSurface = Color(0xFF1C1A23)   // campos de texto, tarjetas
val NightBorder = Color(0xFF2C2936)    // bordes finos
val SelectedTab = Color(0xFF24202F)    // fondo de la pestaña activa del pie

// Morados de la marca
val LavenderLight = Color(0xFFB794FF)
val Lavender = Color(0xFFA78BFA)       // enlaces y acentos
val Violet = Color(0xFF8B5CF6)
val VioletDeep = Color(0xFF1C1033)     // texto sobre botones morados

// Textos
val TextPrimary = Color(0xFFF4F2F8)
val TextSecondary = Color(0xFF9C98A8)
val TextHint = Color(0xFF6E6A7A)

val ErrorRed = Color(0xFFFF6B81)
val SuccessGreen = Color(0xFF4ADE80) // respuesta correcta

/** Degradado del botón principal (de lavanda a violeta). */
val PrimaryGradient = Brush.horizontalGradient(listOf(LavenderLight, Violet))
