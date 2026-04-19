package com.ahmadbilad.fleetvision.core.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.ahmadbilad.core.ui.theme.AccentBlue
import com.ahmadbilad.core.ui.theme.BackgroundLight
import com.ahmadbilad.core.ui.theme.DangerRed
import com.ahmadbilad.core.ui.theme.PrimaryBlue
import com.ahmadbilad.core.ui.theme.TextPrimary

// We are starting with a strictly Light theme as per the design document
private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    secondary = AccentBlue,
    background = BackgroundLight,
    surface = Color.White,
    error = DangerRed,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
)

@Composable
fun FleetVisionTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Sets the status bar color to match our app background
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}