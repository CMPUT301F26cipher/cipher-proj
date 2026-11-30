package com.example.cipherappproject.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.cipherappproject.R

val YoungSerif = FontFamily(Font(R.font.young_serif, FontWeight.Normal))

@OptIn(ExperimentalTextApi::class)
private fun dmSans(weight: FontWeight) = Font(
    R.font.dm_sans,
    weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

val DmSans = FontFamily(
    dmSans(FontWeight.Normal),
    dmSans(FontWeight.Medium),
    dmSans(FontWeight.SemiBold),
    dmSans(FontWeight.Bold),
)

private fun serif(size: Int, line: Int) = TextStyle(
    fontFamily = YoungSerif,
    fontWeight = FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = line.sp
)

private fun sans(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = DmSans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp
)

val Typography = Typography(
    displayLarge = serif(57, 64),
    displayMedium = serif(45, 52),
    displaySmall = serif(36, 44),
    headlineLarge = serif(32, 40),
    headlineMedium = serif(24, 32),
    headlineSmall = serif(22, 30),
    titleLarge = serif(20, 28),
    titleMedium = sans(16, 24, FontWeight.Bold),
    titleSmall = sans(14, 20, FontWeight.Bold),
    bodyLarge = sans(16, 24),
    bodyMedium = sans(14, 20),
    bodySmall = sans(12, 16),
    labelLarge = sans(14, 20, FontWeight.Bold),
    labelMedium = sans(12, 16, FontWeight.Bold),
    labelSmall = sans(11, 16, FontWeight.Medium),
)
