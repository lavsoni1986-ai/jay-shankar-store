package com.bharatos.jayshankarstore.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val JayShankarColorScheme = lightColorScheme(
    primary = MidnightCharcoal,
    onPrimary = Color.White,
    secondary = MutedCopper,
    onSecondary = Color.White,
    tertiary = Graphite,
    onTertiary = WarmIvory,
    background = WarmIvory,
    onBackground = MidnightCharcoal,
    surface = WarmSurfaceCard,
    onSurface = MidnightCharcoal,
    surfaceVariant = WarmSurfaceMuted,
    onSurfaceVariant = MutedText,
    outline = WarmBorder,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun JayShankarTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = MidnightCharcoal.toArgb()
            window.navigationBarColor = MidnightCharcoal.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = JayShankarColorScheme,
        typography = JayShankarTypography,
        content = content
    )
}
