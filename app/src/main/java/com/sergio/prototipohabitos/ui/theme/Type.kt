package com.sergio.prototipohabitos.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Base = Typography()

val Tipografia = Typography(
    headlineLarge = Base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.Bold),
    // Etiquetas de sección: se escriben en mayúsculas y con espaciado amplio.
    labelMedium = Base.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
)
