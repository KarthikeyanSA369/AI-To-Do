package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class AppThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

private val LightColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = PureBlack,
    primaryContainer = SoftBlueSecondary,
    onPrimaryContainer = DeepBlueAccent,
    secondary = SoftBlueSecondary,
    onSecondary = PureBlack,
    secondaryContainer = SoftBlueSecondary,
    onSecondaryContainer = PureBlack,
    tertiary = DeepBlueAccent,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = PureBlack,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = SubtleSurfaceTint,
    onSurfaceVariant = MutedSlateText,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = PureWhite,
    surfaceContainer = SubtleSurfaceTint,
    surfaceContainerHigh = SoftBlueSecondary,
    surfaceContainerHighest = LightBlueBorder,
    outline = LightBlueBorder,
    outlineVariant = LightBlueBorder.copy(alpha = 0.7f),
    error = OverdueColor,
    onError = PureWhite,
    errorContainer = OverdueContainer,
    onErrorContainer = OverdueColor
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyBluePrimary,
    onPrimary = PureBlack,
    primaryContainer = DarkSecondaryContainer,
    onPrimaryContainer = SkyBluePrimary,
    secondary = DarkSecondaryContainer,
    onSecondary = DarkTextPrimary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = SkyBluePrimary,
    onTertiary = PureBlack,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceElevated,
    surfaceContainerHigh = DarkSecondaryContainer,
    surfaceContainerHighest = DarkBorder,
    outline = DarkBorder,
    outlineVariant = DarkBorder.copy(alpha = 0.7f),
    error = PriorityHighColor,
    onError = PureWhite,
    errorContainer = PriorityHighColor.copy(alpha = 0.18f),
    onErrorContainer = PriorityHighContainer
)

@Composable
fun AIToDoTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDarkTheme
            insetsController.isAppearanceLightNavigationBars = !useDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
