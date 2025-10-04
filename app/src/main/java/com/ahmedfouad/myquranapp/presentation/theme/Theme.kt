package com.ahmedfouad.myquranapp.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = WarmSand,
    secondary = TurquoiseGreen,
    tertiary = DeepTealGreen,
    background = DarkText,
    surface = Color(0xFF1F1F1A),
    onPrimary = SoftOffWhite,
    onSecondary = SoftOffWhite,
    onTertiary = SoftOffWhite,
    onBackground = SoftOffWhite,
    onSurface = SoftOffWhite,
)

private val LightColorScheme = lightColorScheme(
    primary = WarmSand,
    secondary = DeepTealGreen,
    tertiary = TurquoiseGreen,
    background = PrimaryBackground,
    surface = CardBackground,
    onPrimary = SoftOffWhite,
    onSecondary = SoftOffWhite,
    onTertiary = SoftOffWhite,
    onBackground = DarkText,
    onSurface = DarkText,
    surfaceVariant = SecondaryBackground,
    onSurfaceVariant = MediumText
)

@Composable
fun MyQuranAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Disabled to maintain Islamic color scheme
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
