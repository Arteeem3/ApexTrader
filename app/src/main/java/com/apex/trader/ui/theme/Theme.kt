package com.apex.trader.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ApexDarkColorScheme = darkColorScheme(
    primary = ApexGreen,
    onPrimary = OnApexGreen,
    primaryContainer = ApexGreenContainer,
    onPrimaryContainer = OnApexGreenContainer,
    secondary = ApexRed,
    onSecondary = OnApexRed,
    secondaryContainer = ApexRedContainer,
    onSecondaryContainer = Color(0xFFFFAEA8),
    tertiary = ApexTertiary,
    onTertiary = Color(0xFF60130D),
    tertiaryContainer = ApexTertiaryContainer,
    onTertiaryContainer = Color(0xFF76231B),
    error = ApexError,
    onError = OnApexError,
    errorContainer = ApexErrorContainer,
    onErrorContainer = OnApexErrorContainer,
    background = ApexBackground,
    onBackground = ApexOnBackground,
    surface = ApexSurface,
    onSurface = ApexOnSurface,
    surfaceVariant = ApexSurfaceVariant,
    onSurfaceVariant = ApexOnSurfaceVariant,
    outline = ApexOutline,
    outlineVariant = ApexOutlineVariant,
    inverseSurface = ApexInverseSurface,
    inverseOnSurface = ApexInverseOnSurface,
    inversePrimary = Color(0xFF006E2F),
    surfaceTint = ApexSurfaceTint,
    surfaceBright = ApexSurfaceBright,
    surfaceDim = ApexSurfaceDim,
    surfaceContainer = ApexSurfaceContainer,
    surfaceContainerHigh = ApexSurfaceContainerHigh,
    surfaceContainerHighest = ApexSurfaceContainerHighest,
    surfaceContainerLow = ApexSurfaceContainerLow,
    surfaceContainerLowest = ApexSurfaceContainerLowest,
)

private val ApexShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(12.dp),
)

@Composable
fun ApexTraderTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = ApexDarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Let the system handle bar colors in edge-to-edge mode.
            // Components use WindowInsets.statusBars / navigationBars for proper padding.
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ApexTypography,
        shapes = ApexShapes,
        content = content
    )
}
