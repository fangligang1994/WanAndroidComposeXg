package com.xiaogang.wanandroid.ui.compose.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class WanColors(
    val badge: Color,
    val ripple: Color,
    val backgroundThird: Color,
    val backgroundSecondary: Color,
    val backgroundPrimary: Color,
    val textThird: Color,
    val textSecondary: Color,
    val textPrimary: Color,
    val accent: Color,
    val primary: Color,
)

private val LightWanColors = WanColors(
    primary = Color(0xFFFFFFFF),
    accent = Color(0xFF1B1B1D),
    textPrimary = Color(0xFF1B1B1D),
    textSecondary = Color(0xFF6B7178),
    textThird = Color(0xFF9297A2),
    backgroundPrimary = Color(0xFFFFFFFF),
    backgroundSecondary = Color(0xFFF8F8F8),
    backgroundThird = Color(0xFFE8E8E8),
    ripple = Color(0xFFE2E2E2),
    badge = Color(0xFFFC1603),
)

private val DarkWanColors = WanColors(
    primary = Color(0xFF303030),
    accent = Color(0xFFA3A3A3),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFB5B5B5),
    textThird = Color(0xFF8A8A8A),
    backgroundPrimary = Color(0xFF121212),
    backgroundSecondary = Color(0xFF1A1A1A),
    backgroundThird = Color(0xFF2A2A2A),
    ripple = Color(0xFF2A2A2A),
    badge = Color(0xFFFC1603),
)

val LocalWanColors = staticCompositionLocalOf { LightWanColors }

object AppColors {
    val colors: WanColors
        @Composable get() = LocalWanColors.current
}

@Composable
fun ProvideAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val wanColors = if (darkTheme) DarkWanColors else LightWanColors
    val materialColors = if (darkTheme) {
        darkColorScheme(
            primary = wanColors.textPrimary,
            background = wanColors.backgroundPrimary,
            surface = wanColors.backgroundPrimary,
            onPrimary = wanColors.backgroundPrimary,
            onBackground = wanColors.textPrimary,
            onSurface = wanColors.textPrimary,
        )
    } else {
        lightColorScheme(
            primary = wanColors.textPrimary,
            background = wanColors.backgroundPrimary,
            surface = wanColors.backgroundPrimary,
            onPrimary = wanColors.backgroundPrimary,
            onBackground = wanColors.textPrimary,
            onSurface = wanColors.textPrimary,
        )
    }

    CompositionLocalProvider(LocalWanColors provides wanColors) {
        MaterialTheme(
            colorScheme = materialColors,
            content = content,
        )
    }
}
