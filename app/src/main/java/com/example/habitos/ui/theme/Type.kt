package com.example.habitos.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.habitos.R

// Família de fontes do aplicativo
private val Manrope = FontFamily(

    Font(
        R.font.manrope_regular,
        FontWeight.Normal
    ),

    Font(
        R.font.manrope_medium,
        FontWeight.Medium
    ),

    Font(
        R.font.manrope_semibold,
        FontWeight.SemiBold
    ),

    Font(
        R.font.manrope_bold,
        FontWeight.Bold
    )
)

private val BaseTypography = Typography()

// Identidade tipográfica do aplicativo
val HabitosTypography = Typography(

    displayLarge = BaseTypography.displayLarge.copy(
        fontFamily = Manrope
    ),

    displayMedium = BaseTypography.displayMedium.copy(
        fontFamily = Manrope
    ),

    displaySmall = BaseTypography.displaySmall.copy(
        fontFamily = Manrope
    ),

    // Títulos principais
    headlineLarge = BaseTypography.headlineLarge.copy(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.8).sp
    ),

    headlineMedium = BaseTypography.headlineMedium.copy(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold
    ),

    headlineSmall = BaseTypography.headlineSmall.copy(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),

    // Títulos de seções
    titleLarge = BaseTypography.titleLarge.copy(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.4).sp
    ),

    // Nomes dos hábitos
    titleMedium = BaseTypography.titleMedium.copy(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),

    titleSmall = BaseTypography.titleSmall.copy(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold
    ),

    // Textos comuns
    bodyLarge = BaseTypography.bodyLarge.copy(
        fontFamily = Manrope,
        fontSize = 16.sp
    ),

    bodyMedium = BaseTypography.bodyMedium.copy(
        fontFamily = Manrope,
        fontSize = 14.sp
    ),

    bodySmall = BaseTypography.bodySmall.copy(
        fontFamily = Manrope,
        fontSize = 12.sp
    ),

    // Botões e menu
    labelLarge = BaseTypography.labelLarge.copy(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold
    ),

    labelMedium = BaseTypography.labelMedium.copy(
        fontFamily = Manrope,
        fontWeight = FontWeight.Medium
    ),

    labelSmall = BaseTypography.labelSmall.copy(
        fontFamily = Manrope,
        fontWeight = FontWeight.Medium
    )
)