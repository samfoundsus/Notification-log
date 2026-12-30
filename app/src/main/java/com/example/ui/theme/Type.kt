package com.example.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Standard Material 3 type scale with M3 Expressive emphasized styles tuned for bold hierarchy
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val DefaultTypography = Typography()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val Typography = DefaultTypography.copy(
    headlineMediumEmphasized = DefaultTypography.headlineMediumEmphasized.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp
    ),
    titleMediumEmphasized = DefaultTypography.titleMediumEmphasized.copy(
        fontWeight = FontWeight.Bold
    ),
    titleSmallEmphasized = DefaultTypography.titleSmallEmphasized.copy(
        fontWeight = FontWeight.Bold
    ),
    labelLargeEmphasized = DefaultTypography.labelLargeEmphasized.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp
    )
)
