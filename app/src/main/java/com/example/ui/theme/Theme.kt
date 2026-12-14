package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.domain.PulsoThemeMode

private fun PulsoColors.toMaterialColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = accent,
        onPrimary = accentInk,
        primaryContainer = panelActive,
        onPrimaryContainer = accent,
        secondary = accentPurple,
        onSecondary = accentInk,
        secondaryContainer = kpiPurpleBg,
        onSecondaryContainer = text,
        tertiary = accentCyan,
        onTertiary = accentInk,
        tertiaryContainer = kpiCyanBg,
        onTertiaryContainer = text,
        background = bg,
        onBackground = text,
        surface = panel,
        onSurface = text,
        surfaceVariant = panel2,
        onSurfaceVariant = muted,
        surfaceContainerLowest = bg,
        surfaceContainerLow = sidebarBg,
        surfaceContainer = panel,
        surfaceContainerHigh = panel2,
        surfaceContainerHighest = panelHover,
        outline = borderStrong,
        outlineVariant = border,
        error = danger,
        onError = accentInk,
        errorContainer = dangerBg,
        onErrorContainer = danger,
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = accentInk,
        primaryContainer = panelActive,
        onPrimaryContainer = accent,
        secondary = accentPurple,
        onSecondary = accentInk,
        secondaryContainer = kpiPurpleBg,
        onSecondaryContainer = text,
        tertiary = accentCyan,
        onTertiary = accentInk,
        tertiaryContainer = kpiCyanBg,
        onTertiaryContainer = text,
        background = bg,
        onBackground = text,
        surface = panel,
        onSurface = text,
        surfaceVariant = panel2,
        onSurfaceVariant = muted,
        surfaceContainerLowest = panel,
        surfaceContainerLow = bg,
        surfaceContainer = sidebarBg,
        surfaceContainerHigh = panel2,
        surfaceContainerHighest = panelHover,
        outline = borderStrong,
        outlineVariant = border,
        error = danger,
        onError = accentInk,
        errorContainer = dangerBg,
        onErrorContainer = danger,
    )
}

object PulsoThemeTokens {
    val colors: PulsoColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPulsoColors.current
}

@Composable
fun PulsoTheme(
    themeMode: PulsoThemeMode = PulsoThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val pulsoColors = pulsoColorsFor(themeMode)
    val colorScheme = pulsoColors.toMaterialColorScheme()
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !pulsoColors.isDark
                controller.isAppearanceLightNavigationBars = !pulsoColors.isDark
            }
        }
    }

    CompositionLocalProvider(LocalPulsoColors provides pulsoColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PulsoTypography,
            content = content,
        )
    }
}
