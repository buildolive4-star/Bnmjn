package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class SmartCampusExtendedColors(
    val deepBackground: Color = CanvasBackground,
    val navySurface: Color = SurfacePureWhite,
    val glassCard: Color = SurfacePureWhite,
    val glassHighlight: Color = SurfaceMuted,
    val electricBlue: Color = PwIndigo,
    val neonCyan: Color = AcademicTeal,
    val neonViolet: Color = AcademicViolet,
    val emerald: Color = EmeraldSuccess,
    val crimson: Color = CrimsonLive,
    val amber: Color = AmberWarning,
    val holidaySlate: Color = SlateHoliday,
    val borderSubtle: Color = SurfaceBorder,
    val borderViolet: Color = PwIndigoSoft,
    val textMuted: Color = InkMuted,
    val heroDarkStart: Color = ExecutiveDarkStart,
    val heroDarkEnd: Color = ExecutiveDarkEnd,
    val indigoSoft: Color = PwIndigoSoft,
    val divider: Color = SurfaceDivider
)

val LocalCampusColors = staticCompositionLocalOf { SmartCampusExtendedColors() }

private val SmartCampusLightColorScheme = lightColorScheme(
    primary = PwIndigo,
    onPrimary = SurfacePureWhite,
    primaryContainer = PwIndigoSoft,
    onPrimaryContainer = PwIndigo,
    secondary = AcademicBlue,
    onSecondary = SurfacePureWhite,
    secondaryContainer = Color(0xFFEFF6FF),
    onSecondaryContainer = Color(0xFF1E40AF),
    tertiary = AcademicViolet,
    onTertiary = SurfacePureWhite,
    tertiaryContainer = Color(0xFFF5F3FF),
    onTertiaryContainer = Color(0xFF5B21B6),
    background = CanvasBackground,
    onBackground = InkCharcoal,
    surface = SurfacePureWhite,
    onSurface = InkCharcoal,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSlate,
    outline = SurfaceBorder,
    outlineVariant = SurfaceDivider,
    error = CrimsonLive,
    onError = SurfacePureWhite
)

private val SmartCampusShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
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
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true
            }
        }
    }

    CompositionLocalProvider(LocalCampusColors provides SmartCampusExtendedColors()) {
        MaterialTheme(
            colorScheme = SmartCampusLightColorScheme,
            typography = Typography,
            shapes = SmartCampusShapes,
            content = content
        )
    }
}
