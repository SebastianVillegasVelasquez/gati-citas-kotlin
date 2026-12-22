package com.sebastian.gaticitas.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sebastian.gaticitas.R

// El weight inicial del archivo es 200: cada weight debe fijarse con FontVariation (API 26+).
@OptIn(ExperimentalTextApi::class)
private fun nunitoFont(weight: Int) =
    Font(
        resId = R.font.nunito_variable,
        weight = FontWeight(weight),
        variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
    )

val Nunito = FontFamily(nunitoFont(500), nunitoFont(700), nunitoFont(800))

private fun textStyle(
    size: Int,
    line: Int,
    weight: Int,
) = TextStyle(
    fontFamily = Nunito,
    fontWeight = FontWeight(weight),
    fontSize = size.sp,
    lineHeight = line.sp,
)

val GatiTypography =
    Typography(
        displayLarge = textStyle(48, 56, 800),
        displayMedium = textStyle(40, 48, 800),
        displaySmall = textStyle(34, 42, 800),
        headlineLarge = textStyle(32, 40, 800),
        headlineMedium = textStyle(28, 36, 800),
        headlineSmall = textStyle(24, 32, 800),
        titleLarge = textStyle(24, 32, 700),
        titleMedium = textStyle(20, 28, 800),
        titleSmall = textStyle(18, 26, 800),
        bodyLarge = textStyle(20, 30, 500),
        bodyMedium = textStyle(18, 26, 500),
        bodySmall = textStyle(16, 24, 500),
        labelLarge = textStyle(18, 24, 800),
        labelMedium = textStyle(16, 22, 800),
        labelSmall = textStyle(16, 20, 700),
    )
