package com.oleshchuk.teamties.core.theme.material

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val BrandIndigo = Color(0xFF4F46E5)
val BrandIndigoDark = Color(0xFF3730A3)
val BrandTeal = Color(0xFF0D9488)
val BrandIndigoLight = Color(0xFFC7C5FF)
val BrandTealLight = Color(0xFF5FD9CB)

val OnBrand = Color.White

val BrandGradient: Brush
    get() = Brush.linearGradient(listOf(BrandIndigoDark, BrandIndigo, BrandTeal))

val BrandVerticalGradient: Brush
    get() = Brush.verticalGradient(listOf(BrandIndigo, BrandIndigoDark, BrandTeal))
