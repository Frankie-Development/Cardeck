package com.hectorzaga.tarjeterodigital.ui.theme

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hectorzaga.tarjeterodigital.ui.model.AppThemeMode
import com.hectorzaga.tarjeterodigital.ui.model.AppearanceSettings

// Superficies Oscuras (clon Stitch / nfc-bridge-android)
private val CanvasDark = Color(0xFF121212)
private val SurfaceCardDark = Color(0xFF1E1E1E)
private val SurfaceElevatedDark = Color(0xFF262626)
private val OutlineGhostDark = Color(0xFF313030)
private val OutlineVariantDark = Color(0xFF474646)
private val TextPrimaryDark = Color(0xFFF3F0EF)
private val TextMutedDark = Color(0xFFADABAA)

// Superficies Claras
private val CanvasLight = Color(0xFFF8F9FA)
private val SurfaceCardLight = Color(0xFFFFFFFF)
private val SurfaceElevatedLight = Color(0xFFECEEF2)
private val OutlineGhostLight = Color(0xFFD8DCE3)
private val OutlineVariantLight = Color(0xFFC5CAD4)
private val TextPrimaryLight = Color(0xFF121316)
private val TextMutedLight = Color(0xFF5C606B)

private val DefaultTeal = Color(0xFF14B8A6)
private val StatusGreen = Color(0xFF22C55E)
private val StatusAmber = Color(0xFFF59E0B)
private val StatusAmberLight = Color(0xFFD97706)
private val StatusAmberSoft = Color(0xFF2A1F0A)
private val StatusAmberSoftLight = Color(0xFFFEF3C7)
private val StatusRed = Color(0xFFEF4444)
private val StatusRedLight = Color(0xFFDC2626)

@Immutable
data class TarjeteroCustomColors(
    val canvas: Color = CanvasDark,
    val surfaceCard: Color = SurfaceCardDark,
    val surfaceElevated: Color = SurfaceElevatedDark,
    val outlineGhost: Color = OutlineGhostDark,
    val textPrimary: Color = TextPrimaryDark,
    val textMuted: Color = TextMutedDark,
    val accent: Color = DefaultTeal,
    val onAccent: Color = Color(0xFF042F2E),
    val accentSoft: Color = Color(0x3814B8A6),
    val accentContent: Color = DefaultTeal,
    val accentOutline: Color = DefaultTeal,
    val hasLowSurfaceContrast: Boolean = false,
    val isDarkTheme: Boolean = true,
    val isDynamic: Boolean = false,
    val ledGreen: Color = StatusGreen,
    val amberPause: Color = StatusAmber,
    val amberPauseSoft: Color = StatusAmberSoft,
    val redError: Color = StatusRed
)

val LocalTarjeteroColors = staticCompositionLocalOf { TarjeteroCustomColors() }

@Composable
fun TarjeteroTheme(
    appearance: AppearanceSettings = AppearanceSettings(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (appearance.themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }

    val context = LocalContext.current
    val isDynamicAvailable = appearance.dynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val dynamicScheme = if (isDynamicAvailable) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else null

    val contrastReferenceSurface = when {
        darkTheme && appearance.pureBlackBackground -> Color(0xFF0E0E0E)
        darkTheme -> SurfaceCardDark
        else -> SurfaceCardLight
    }

    val (activeAccent, activeOnAccent) = if (dynamicScheme != null) {
        dynamicScheme.primary to dynamicScheme.onPrimary
    } else {
        val rawAccent = appearance.accentColor
        val effectiveAccent = if (appearance.adaptiveAccentContrast) {
            AccentContrastUtils.resolveAccessibleAccent(
                rawAccent = rawAccent,
                darkTheme = darkTheme,
                surfaceColor = contrastReferenceSurface
            )
        } else {
            rawAccent
        }
        val onAccent = AccentContrastUtils.pickContrastingOnColor(effectiveAccent)
        effectiveAccent to onAccent
    }

    val activeAccentContent = AccentContrastUtils.resolveReadableAccentContent(
        accent = activeAccent,
        darkTheme = darkTheme,
        surfaceColor = contrastReferenceSurface
    )
    val activeAccentOutline = AccentContrastUtils.resolveAccentOutline(
        accent = activeAccent,
        darkTheme = darkTheme,
        surfaceColor = contrastReferenceSurface
    )
    val lowSurfaceContrast = AccentContrastUtils.isLowSurfaceContrast(
        accent = activeAccent,
        surfaceColor = contrastReferenceSurface
    )
    val softTintBase = if (lowSurfaceContrast) activeAccentOutline else activeAccent
    val activeAccentSoft = softTintBase.copy(alpha = if (darkTheme) 0.22f else 0.15f)

    val customColors = when {
        dynamicScheme != null -> {
            if (darkTheme) {
                TarjeteroCustomColors(
                    canvas = if (appearance.pureBlackBackground) Color.Black else dynamicScheme.background,
                    surfaceCard = if (appearance.pureBlackBackground) Color(0xFF0D0F0E) else dynamicScheme.surfaceContainer,
                    surfaceElevated = dynamicScheme.surfaceContainerHigh,
                    outlineGhost = dynamicScheme.outlineVariant,
                    textPrimary = dynamicScheme.onBackground,
                    textMuted = dynamicScheme.onSurfaceVariant,
                    accent = activeAccent,
                    onAccent = activeOnAccent,
                    accentSoft = activeAccentSoft,
                    accentContent = activeAccentContent,
                    accentOutline = activeAccentOutline,
                    hasLowSurfaceContrast = lowSurfaceContrast,
                    isDarkTheme = true,
                    isDynamic = true,
                    amberPause = StatusAmber,
                    amberPauseSoft = StatusAmberSoft,
                    redError = StatusRed
                )
            } else {
                TarjeteroCustomColors(
                    canvas = dynamicScheme.background,
                    surfaceCard = dynamicScheme.surfaceContainerLow,
                    surfaceElevated = dynamicScheme.surfaceContainerHigh,
                    outlineGhost = dynamicScheme.outlineVariant,
                    textPrimary = dynamicScheme.onBackground,
                    textMuted = dynamicScheme.onSurfaceVariant,
                    accent = activeAccent,
                    onAccent = activeOnAccent,
                    accentSoft = activeAccentSoft,
                    accentContent = activeAccentContent,
                    accentOutline = activeAccentOutline,
                    hasLowSurfaceContrast = lowSurfaceContrast,
                    isDarkTheme = false,
                    isDynamic = true,
                    amberPause = StatusAmberLight,
                    amberPauseSoft = StatusAmberSoftLight,
                    redError = StatusRedLight
                )
            }
        }
        darkTheme -> {
            TarjeteroCustomColors(
                canvas = if (appearance.pureBlackBackground) Color.Black else CanvasDark,
                surfaceCard = if (appearance.pureBlackBackground) Color(0xFF0E0E0E) else SurfaceCardDark,
                surfaceElevated = if (appearance.pureBlackBackground) Color(0xFF191919) else SurfaceElevatedDark,
                outlineGhost = OutlineGhostDark,
                textPrimary = TextPrimaryDark,
                textMuted = TextMutedDark,
                accent = activeAccent,
                onAccent = activeOnAccent,
                accentSoft = activeAccentSoft,
                accentContent = activeAccentContent,
                accentOutline = activeAccentOutline,
                hasLowSurfaceContrast = lowSurfaceContrast,
                isDarkTheme = true,
                isDynamic = false,
                amberPause = StatusAmber,
                amberPauseSoft = StatusAmberSoft,
                redError = StatusRed
            )
        }
        else -> {
            TarjeteroCustomColors(
                canvas = CanvasLight,
                surfaceCard = SurfaceCardLight,
                surfaceElevated = SurfaceElevatedLight,
                outlineGhost = OutlineGhostLight,
                textPrimary = TextPrimaryLight,
                textMuted = TextMutedLight,
                accent = activeAccent,
                onAccent = activeOnAccent,
                accentSoft = activeAccentSoft,
                accentContent = activeAccentContent,
                accentOutline = activeAccentOutline,
                hasLowSurfaceContrast = lowSurfaceContrast,
                isDarkTheme = false,
                isDynamic = false,
                amberPause = StatusAmberLight,
                amberPauseSoft = StatusAmberSoftLight,
                redError = StatusRedLight
            )
        }
    }

    val colorScheme = when {
        dynamicScheme != null -> {
            if (darkTheme && appearance.pureBlackBackground) {
                dynamicScheme.copy(
                    background = Color.Black,
                    surface = Color(0xFF0D0F0E),
                    surfaceContainer = Color(0xFF0E0E0E),
                    surfaceContainerLow = Color(0xFF090909),
                    surfaceContainerHigh = Color(0xFF171717)
                )
            } else {
                dynamicScheme
            }
        }
        darkTheme -> darkColorScheme(
            primary = activeAccent,
            onPrimary = activeOnAccent,
            primaryContainer = activeAccentSoft,
            onPrimaryContainer = customColors.textPrimary,
            secondary = activeAccentContent,
            onSecondary = activeOnAccent,
            background = customColors.canvas,
            onBackground = customColors.textPrimary,
            surface = customColors.surfaceCard,
            onSurface = customColors.textPrimary,
            surfaceVariant = customColors.surfaceElevated,
            onSurfaceVariant = customColors.textMuted,
            surfaceContainerLowest = customColors.canvas,
            surfaceContainerLow = customColors.surfaceCard,
            surfaceContainer = customColors.surfaceCard,
            surfaceContainerHigh = customColors.surfaceElevated,
            surfaceContainerHighest = Color(0xFF303030),
            outline = customColors.outlineGhost,
            outlineVariant = OutlineVariantDark,
            error = StatusRed,
            onError = Color.Black
        )
        else -> lightColorScheme(
            primary = activeAccent,
            onPrimary = activeOnAccent,
            primaryContainer = activeAccentSoft,
            onPrimaryContainer = customColors.textPrimary,
            secondary = activeAccentContent,
            onSecondary = activeOnAccent,
            background = customColors.canvas,
            onBackground = customColors.textPrimary,
            surface = customColors.surfaceCard,
            onSurface = customColors.textPrimary,
            surfaceVariant = customColors.surfaceElevated,
            onSurfaceVariant = customColors.textMuted,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = CanvasLight,
            surfaceContainer = SurfaceCardLight,
            surfaceContainerHigh = SurfaceElevatedLight,
            surfaceContainerHighest = Color(0xFFE0E4EC),
            outline = customColors.outlineGhost,
            outlineVariant = OutlineVariantLight,
            error = StatusRedLight,
            onError = Color.White
        )
    }

    CompositionLocalProvider(
        LocalTarjeteroColors provides customColors,
        LocalContentColor provides customColors.textPrimary
    ) {
        MaterialTheme(colorScheme = colorScheme) {
            CompositionLocalProvider(
                LocalContentColor provides customColors.textPrimary,
                content = content
            )
        }
    }
}

object TarjeteroColors {
    val current: TarjeteroCustomColors
        @Composable
        get() = LocalTarjeteroColors.current

    val inputShape: RoundedCornerShape = RoundedCornerShape(14.dp)

    @Composable
    fun filledButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = current.accent,
        contentColor = current.onAccent,
        disabledContainerColor = current.surfaceElevated,
        disabledContentColor = current.textMuted.copy(alpha = 0.55f)
    )

    @Composable
    fun filledButtonBorder(): BorderStroke? =
        if (current.hasLowSurfaceContrast) BorderStroke(1.dp, current.accentOutline) else null

    @Composable
    fun switchColors(): SwitchColors {
        val isLight = !current.isDarkTheme
        return if (current.isDynamic) {
            SwitchDefaults.colors()
        } else {
            SwitchDefaults.colors(
                checkedThumbColor = current.onAccent,
                checkedTrackColor = current.accent,
                checkedBorderColor = if (current.hasLowSurfaceContrast) current.accentOutline else Color.Transparent,
                uncheckedThumbColor = if (isLight) Color(0xFF747775) else Color(0xFFC4C7C5),
                uncheckedTrackColor = if (isLight) Color(0xFFE1E3DE) else Color(0xFF353535),
                uncheckedBorderColor = if (isLight) Color(0xFF747775) else Color(0xFF8E918F)
            )
        }
    }

    @Composable
    fun outlinedTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedTextColor = current.textPrimary,
        unfocusedTextColor = current.textPrimary,
        focusedBorderColor = current.accentContent,
        unfocusedBorderColor = current.outlineGhost,
        focusedLabelColor = current.accentContent,
        unfocusedLabelColor = current.textMuted,
        cursorColor = current.accentContent
    )
}
