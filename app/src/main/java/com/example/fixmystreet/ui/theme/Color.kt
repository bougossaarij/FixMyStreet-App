package com.example.fixmystreet.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Palette FixMyStreet (extraite de la maquette)
val VioletDark = Color(0xFF262362)
val VioletPrimary = Color(0xFF4729B0)
val VioletLight = Color(0xFFA0A1F3)
val Lavender = Color(0xFFCECDF6)
val LavenderPale = Color(0xFFE8E7F8)
val BackgroundOffWhite = Color(0xFFF8F7FC)
val BlueAccent = Color(0xFF6572E7)

// Statuts des signalements
val StatusResolved = Color(0xFF2EA665)
val StatusInProgress = Color(0xFFF79823)
val StatusReported = Color(0xFFF6303D)

// Gradient des headers : violet foncé vers violet/bleu clair
val HeaderGradient = Brush.verticalGradient(
    colors = listOf(VioletDark, VioletLight)
)