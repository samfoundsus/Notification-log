package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.repository.ContrastOption
import com.example.data.repository.ThemeOption
import kotlin.math.max
import kotlin.math.min

val FallbackDarkColorScheme = darkColorScheme(
    primary = NeutralDarkPrimary,
    onPrimary = NeutralDarkOnPrimary,
    primaryContainer = NeutralDarkPrimaryContainer,
    onPrimaryContainer = NeutralDarkOnPrimaryContainer,
    secondary = NeutralDarkSecondary,
    onSecondary = NeutralDarkOnSecondary,
    secondaryContainer = NeutralDarkSecondaryContainer,
    onSecondaryContainer = NeutralDarkOnSecondaryContainer,
    tertiary = NeutralDarkTertiary,
    onTertiary = NeutralDarkOnTertiary,
    tertiaryContainer = NeutralDarkTertiaryContainer,
    onTertiaryContainer = NeutralDarkOnTertiaryContainer,
    error = NeutralDarkError,
    onError = NeutralDarkOnError,
    errorContainer = NeutralDarkErrorContainer,
    onErrorContainer = NeutralDarkOnErrorContainer,
    background = NeutralDarkBackground,
    onBackground = NeutralDarkOnBackground,
    surface = NeutralDarkSurface,
    onSurface = NeutralDarkOnSurface,
    surfaceVariant = NeutralDarkSurfaceVariant,
    onSurfaceVariant = NeutralDarkOnSurfaceVariant,
    surfaceContainerLowest = NeutralDarkSurfaceContainerLowest,
    surfaceContainerLow = NeutralDarkSurfaceContainerLow,
    surfaceContainer = NeutralDarkSurfaceContainer,
    surfaceContainerHigh = NeutralDarkSurfaceContainerHigh,
    surfaceContainerHighest = NeutralDarkSurfaceContainerHighest,
    outline = NeutralDarkOutline,
    outlineVariant = NeutralDarkOutlineVariant
)

val FallbackLightColorScheme = lightColorScheme(
    primary = NeutralLightPrimary,
    onPrimary = NeutralLightOnPrimary,
    primaryContainer = NeutralLightPrimaryContainer,
    onPrimaryContainer = NeutralLightOnPrimaryContainer,
    secondary = NeutralLightSecondary,
    onSecondary = NeutralLightOnSecondary,
    secondaryContainer = NeutralLightSecondaryContainer,
    onSecondaryContainer = NeutralLightOnSecondaryContainer,
    tertiary = NeutralLightTertiary,
    onTertiary = NeutralLightOnTertiary,
    tertiaryContainer = NeutralLightTertiaryContainer,
    onTertiaryContainer = NeutralLightOnTertiaryContainer,
    error = NeutralLightError,
    onError = NeutralLightOnError,
    errorContainer = NeutralLightErrorContainer,
    onErrorContainer = NeutralLightOnErrorContainer,
    background = NeutralLightBackground,
    onBackground = NeutralLightOnBackground,
    surface = NeutralLightSurface,
    onSurface = NeutralLightOnSurface,
    surfaceVariant = NeutralLightSurfaceVariant,
    onSurfaceVariant = NeutralLightOnSurfaceVariant,
    surfaceContainerLowest = NeutralLightSurfaceContainerLowest,
    surfaceContainerLow = NeutralLightSurfaceContainerLow,
    surfaceContainer = NeutralLightSurfaceContainer,
    surfaceContainerHigh = NeutralLightSurfaceContainerHigh,
    surfaceContainerHighest = NeutralLightSurfaceContainerHighest,
    outline = NeutralLightOutline,
    outlineVariant = NeutralLightOutlineVariant
)

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

fun contrastRatio(foreground: Color, background: Color): Float {
    val l1 = foreground.luminance()
    val l2 = background.luminance()
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05f) / (darker + 0.05f)
}

/**
 * Ensures [foreground] meets [minRatio] contrast against [background] by nudging it toward
 * pure white or pure black depending on which pole gives better readability.
 */
private fun ensureContrast(
    foreground: Color,
    background: Color,
    minRatio: Float,
    preferLight: Boolean
): Color {
    if (contrastRatio(foreground, background) >= minRatio) return foreground
    val target = if (preferLight) Color.White else Color.Black
    var fraction = 0.05f
    while (fraction <= 1f) {
        val candidate = lerp(foreground, target, fraction)
        if (contrastRatio(candidate, background) >= minRatio) return candidate
        fraction += 0.05f
    }
    val altTarget = if (preferLight) Color.Black else Color.White
    return if (contrastRatio(target, background) >= contrastRatio(altTarget, background)) {
        target
    } else {
        altTarget
    }
}

/**
 * Preserves the app's subtly deeper surface tone and applies user-selected contrast
 * (Default / Medium / High) independently of the Android system contrast setting
 * so it works identically on Android 13 and newer.
 */
fun darkenScheme(scheme: ColorScheme, isDark: Boolean): ColorScheme =
    applyContrast(scheme = scheme, contrast = ContrastOption.DEFAULT, isDark = isDark)

fun applyContrast(
    scheme: ColorScheme,
    contrast: ContrastOption,
    isDark: Boolean
): ColorScheme {
    val base = if (isDark) {
        val surfaceBlend = when (contrast) {
            ContrastOption.DEFAULT -> 0.06f
            ContrastOption.MEDIUM -> 0.42f
            ContrastOption.HIGH -> 1.0f
        }
        val sLowest = lerp(scheme.surfaceContainerLowest, Color.Black, surfaceBlend)
        val sBg = lerp(scheme.background, Color.Black, surfaceBlend)
        val sSurface = lerp(scheme.surface, Color.Black, surfaceBlend)
        val sLow = lerp(scheme.surfaceContainerLow, Color.Black, surfaceBlend * 0.4f)
        val sContainer = scheme.surfaceContainer
        val sHigh = scheme.surfaceContainerHigh
        val sHighest = scheme.surfaceContainerHighest
        val sVariant = scheme.surfaceVariant
        val primaryContainer = lerp(scheme.primaryContainer, Color.Black, 0.04f)
        val secondaryContainer = lerp(scheme.secondaryContainer, Color.Black, 0.04f)
        val tertiaryContainer = lerp(scheme.tertiaryContainer, Color.Black, 0.04f)
        val errorContainer = lerp(scheme.errorContainer, Color.Black, 0.04f)

        scheme.copy(
            background = sBg,
            surface = sSurface,
            surfaceVariant = sVariant,
            surfaceContainerLowest = sLowest,
            surfaceContainerLow = sLow,
            surfaceContainer = sContainer,
            surfaceContainerHigh = sHigh,
            surfaceContainerHighest = sHighest,
            primaryContainer = primaryContainer,
            secondaryContainer = secondaryContainer,
            tertiaryContainer = tertiaryContainer,
            errorContainer = errorContainer
        )
    } else {
        val surfaceBright = when (contrast) {
            ContrastOption.DEFAULT -> 0.12f
            ContrastOption.MEDIUM -> 0.6f
            ContrastOption.HIGH -> 1.0f
        }
        val containerDarken = 0.03f
        val sBg = lerp(scheme.background, Color.White, surfaceBright)
        val sSurface = lerp(scheme.surface, Color.White, surfaceBright)
        val sLow = lerp(scheme.surfaceContainerLow, Color.Black, containerDarken * 0.5f)
        val sContainer = lerp(scheme.surfaceContainer, Color.Black, containerDarken)
        val sHigh = lerp(scheme.surfaceContainerHigh, Color.Black, containerDarken + 0.03f)
        val sHighest = lerp(scheme.surfaceContainerHighest, Color.Black, containerDarken + 0.06f)
        val sVariant = lerp(scheme.surfaceVariant, Color.Black, containerDarken)
        val primaryContainer = lerp(scheme.primaryContainer, Color.Black, containerDarken * 0.45f)
        val secondaryContainer = lerp(scheme.secondaryContainer, Color.Black, containerDarken * 0.45f)
        val tertiaryContainer = lerp(scheme.tertiaryContainer, Color.Black, containerDarken * 0.45f)
        val errorContainer = lerp(scheme.errorContainer, Color.Black, containerDarken * 0.35f)

        scheme.copy(
            background = sBg,
            surface = sSurface,
            surfaceVariant = sVariant,
            surfaceContainerLow = sLow,
            surfaceContainer = sContainer,
            surfaceContainerHigh = sHigh,
            surfaceContainerHighest = sHighest,
            primaryContainer = primaryContainer,
            secondaryContainer = secondaryContainer,
            tertiaryContainer = tertiaryContainer,
            errorContainer = errorContainer
        )
    }

    val textMinRatio = when (contrast) {
        ContrastOption.DEFAULT -> 4.5f
        ContrastOption.MEDIUM -> 6.0f
        ContrastOption.HIGH -> 8.5f
    }
    val secondaryTextMinRatio = when (contrast) {
        ContrastOption.DEFAULT -> 4.5f
        ContrastOption.MEDIUM -> 5.5f
        ContrastOption.HIGH -> 7.5f
    }
    val outlineMinRatio = when (contrast) {
        ContrastOption.DEFAULT -> 3.0f
        ContrastOption.MEDIUM -> 4.5f
        ContrastOption.HIGH -> 6.5f
    }
    val outlineVariantMinRatio = when (contrast) {
        ContrastOption.DEFAULT -> 1.8f
        ContrastOption.MEDIUM -> 3.0f
        ContrastOption.HIGH -> 4.5f
    }

    val textOnSurface = ensureContrast(
        foreground = when (contrast) {
            ContrastOption.DEFAULT -> base.onSurface
            ContrastOption.MEDIUM -> lerp(base.onSurface, if (isDark) Color.White else Color.Black, 0.55f)
            ContrastOption.HIGH -> if (isDark) Color.White else Color.Black
        },
        background = base.surfaceContainerHigh,
        minRatio = textMinRatio,
        preferLight = isDark
    )
    val textOnSurfaceVariant = ensureContrast(
        foreground = if (contrast == ContrastOption.HIGH) {
            lerp(base.onSurfaceVariant, if (isDark) Color.White else Color.Black, 0.55f)
        } else if (contrast == ContrastOption.MEDIUM) {
            lerp(base.onSurfaceVariant, if (isDark) Color.White else Color.Black, 0.25f)
        } else {
            base.onSurfaceVariant
        },
        background = base.surfaceContainerHigh,
        minRatio = secondaryTextMinRatio,
        preferLight = isDark
    )
    val primaryAdjusted = ensureContrast(
        foreground = if (contrast == ContrastOption.HIGH) {
            lerp(base.primary, if (isDark) Color.White else Color.Black, 0.35f)
        } else if (contrast == ContrastOption.MEDIUM) {
            lerp(base.primary, if (isDark) Color.White else Color.Black, 0.15f)
        } else {
            base.primary
        },
        background = base.surfaceContainer,
        minRatio = textMinRatio,
        preferLight = isDark
    )
    val onPrimaryAdjusted = ensureContrast(
        foreground = base.onPrimary,
        background = primaryAdjusted,
        minRatio = textMinRatio,
        preferLight = primaryAdjusted.luminance() < 0.35f
    )
    val onPrimaryContainerAdjusted = ensureContrast(
        foreground = if (contrast == ContrastOption.HIGH) {
            lerp(base.onPrimaryContainer, if (isDark) Color.White else Color.Black, 0.65f)
        } else {
            base.onPrimaryContainer
        },
        background = base.primaryContainer,
        minRatio = textMinRatio,
        preferLight = base.primaryContainer.luminance() < 0.35f
    )
    val onSecondaryContainerAdjusted = ensureContrast(
        foreground = if (contrast == ContrastOption.HIGH) {
            lerp(base.onSecondaryContainer, if (isDark) Color.White else Color.Black, 0.65f)
        } else {
            base.onSecondaryContainer
        },
        background = base.secondaryContainer,
        minRatio = textMinRatio,
        preferLight = base.secondaryContainer.luminance() < 0.35f
    )
    val onErrorContainerAdjusted = ensureContrast(
        foreground = base.onErrorContainer,
        background = base.errorContainer,
        minRatio = textMinRatio,
        preferLight = base.errorContainer.luminance() < 0.35f
    )
    val outlineAdjusted = ensureContrast(
        foreground = if (contrast == ContrastOption.HIGH) {
            lerp(base.outline, if (isDark) Color.White else Color.Black, 0.5f)
        } else if (contrast == ContrastOption.MEDIUM) {
            lerp(base.outline, if (isDark) Color.White else Color.Black, 0.25f)
        } else {
            base.outline
        },
        background = base.surfaceContainer,
        minRatio = outlineMinRatio,
        preferLight = isDark
    )
    val outlineVariantAdjusted = ensureContrast(
        foreground = if (contrast == ContrastOption.HIGH) {
            lerp(base.outlineVariant, if (isDark) Color.White else Color.Black, 0.45f)
        } else if (contrast == ContrastOption.MEDIUM) {
            lerp(base.outlineVariant, if (isDark) Color.White else Color.Black, 0.25f)
        } else {
            base.outlineVariant
        },
        background = base.surfaceContainer,
        minRatio = outlineVariantMinRatio,
        preferLight = isDark
    )

    return base.copy(
        primary = primaryAdjusted,
        onPrimary = onPrimaryAdjusted,
        onPrimaryContainer = onPrimaryContainerAdjusted,
        onSecondaryContainer = onSecondaryContainerAdjusted,
        onErrorContainer = onErrorContainerAdjusted,
        onBackground = textOnSurface,
        onSurface = textOnSurface,
        onSurfaceVariant = textOnSurfaceVariant,
        outline = outlineAdjusted,
        outlineVariant = outlineVariantAdjusted
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NotificationLogTheme(
    themeOption: ThemeOption = ThemeOption.SYSTEM,
    dynamicColor: Boolean = true,
    contrastOption: ContrastOption = ContrastOption.DEFAULT,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeOption) {
        ThemeOption.SYSTEM -> systemDark
        ThemeOption.LIGHT -> false
        ThemeOption.DARK -> true
    }

    val baseColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> FallbackDarkColorScheme
        else -> FallbackLightColorScheme
    }

    val colorScheme = applyContrast(
        scheme = baseColorScheme,
        contrast = contrastOption,
        isDark = darkTheme
    )

    val reduceMotion = rememberReduceMotion()
    val motionScheme = if (reduceMotion) InstantMotionScheme else MotionScheme.expressive()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionScheme,
            shapes = ExpressiveShapes,
            typography = Typography,
            content = content
        )
    }
}
