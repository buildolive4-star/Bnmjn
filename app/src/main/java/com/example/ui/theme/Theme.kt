package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.core.view.WindowCompat

@Immutable
data class SmartCampusExtendedColors(
    val deepBackground: Color = DeepSpaceBlack,
    val navySurface: Color = MidnightNavy,
    val glassCard: Color = GlassCardBase,
    val glassHighlight: Color = GlassCardHighlight,
    val electricBlue: Color = ElectricBlue,
    val neonCyan: Color = NeonCyan,
    val neonViolet: Color = NeonViolet,
    val emerald: Color = EmeraldGlow,
    val crimson: Color = CrimsonGlow,
    val amber: Color = AmberGlow,
    val holidaySlate: Color = SlateHoliday,
    val borderSubtle: Color = GlassBorderSubtle,
    val borderViolet: Color = GlassBorderViolet,
    val textMuted: Color = TextMutedSteel
)

val LocalCampusColors = staticCompositionLocalOf { SmartCampusExtendedColors() }

private val SmartCampusDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextPureWhite,
    primaryContainer = Color(0xFF15346B),
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = NeonCyan,
    onSecondary = DeepSpaceBlack,
    secondaryContainer = Color(0xFF0A394A),
    onSecondaryContainer = Color(0xFFCCF9FF),
    tertiary = NeonViolet,
    onTertiary = TextPureWhite,
    tertiaryContainer = Color(0xFF3A1A66),
    onTertiaryContainer = Color(0xFFEBD8FF),
    background = DeepSpaceBlack,
    onBackground = TextPureWhite,
    surface = MidnightNavy,
    onSurface = TextPureWhite,
    surfaceVariant = ElevatedNavy,
    onSurfaceVariant = TextSecondaryIce,
    outline = GlassBorderSubtle,
    outlineVariant = GlassDivider,
    error = CrimsonGlow,
    onError = TextPureWhite
)

private val SmartCampusShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SmartCampusTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    CompositionLocalProvider(LocalCampusColors provides SmartCampusExtendedColors()) {
        MaterialTheme(
            colorScheme = SmartCampusDarkColorScheme,
            typography = Typography,
            shapes = SmartCampusShapes,
            content = content
        )
    }
}
