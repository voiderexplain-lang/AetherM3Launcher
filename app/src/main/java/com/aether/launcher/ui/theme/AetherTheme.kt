package com.aether.launcher.ui.theme

import android.os.Build
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.aether.launcher.data.SurfaceMode
import com.aether.launcher.data.ThemePalette

@Composable
fun AetherTheme(
    palette: ThemePalette,
    surfaceMode: SurfaceMode,
    useDynamicColors: Boolean,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isDark = surfaceMode != SurfaceMode.LIGHT

    val baseScheme = when {
        useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            val primary = when (palette) {
                ThemePalette.LAVENDER -> Color(0xFF6750A4)
                ThemePalette.OCEAN -> Color(0xFF0061A4)
                ThemePalette.SAGE -> Color(0xFF386A20)
                ThemePalette.ROSE -> Color(0xFF984061)
            }
            val container = when (palette) {
                ThemePalette.LAVENDER -> Color(0xFFEADDFF)
                ThemePalette.OCEAN -> Color(0xFFD1E4FF)
                ThemePalette.SAGE -> Color(0xFFB8F397)
                ThemePalette.ROSE -> Color(0xFFFFD9E2)
            }
            if (isDark) {
                darkColorScheme(primary = primary, primaryContainer = container.copy(alpha = 0.25f))
            } else {
                lightColorScheme(primary = primary, primaryContainer = container)
            }
        }
    }

    val finalScheme = if (surfaceMode == SurfaceMode.AMOLED) {
        baseScheme.copy(background = Color.Black, surface = Color.Black, surfaceContainer = Color(0xFF0E0E10))
    } else baseScheme

    MaterialTheme(
        colorScheme = finalScheme,
        typography = Typography(),
        content = content
    )
}
