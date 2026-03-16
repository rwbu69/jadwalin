package com.example.jadwalin.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary              = CoffeeMediumRoast,
    onPrimary            = Color.White,
    primaryContainer     = CoffeeCapuccino,
    onPrimaryContainer   = CoffeeDarkRoast,
    secondary            = CoffeeMocha,
    onSecondary          = Color.White,
    secondaryContainer   = Color(0xFFFFDDC8),
    onSecondaryContainer = Color(0xFF2E1300),
    background           = CoffeeCream,
    onBackground         = CoffeeDarkRoast,
    surface              = CoffeeCream,
    onSurface            = CoffeeDarkRoast,
    surfaceVariant       = CoffeeOat,
    onSurfaceVariant     = CoffeeGray,
    outline              = CoffeeOutline,
    error                = Color(0xFFBA1A1A),
    onError              = Color.White,
    errorContainer       = Color(0xFFFFDAD6),
    onErrorContainer     = Color(0xFF410002),
)

private val DarkColorScheme = darkColorScheme(
    primary              = CoffeeAmber,
    onPrimary            = Color(0xFF3D1E00),
    primaryContainer     = Color(0xFF58270A),
    onPrimaryContainer   = CoffeeCapuccino,
    secondary            = Color(0xFFE8C0A0),
    onSecondary          = Color(0xFF4A2512),
    background           = CoffeeDarkBg,
    onBackground         = CoffeeOnDark,
    surface              = CoffeeDarkSurface,
    onSurface            = CoffeeOnDark,
    surfaceVariant       = CoffeeDarkVariant,
    onSurfaceVariant     = Color(0xFFD8C2B5),
    outline              = Color(0xFF8A7060),
    error                = Color(0xFFFFB4AB),
    onError              = Color(0xFF690005),
)

@Composable
fun JadwalinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // dynamicColor dimatikan agar palette kopi konsisten di semua perangkat
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}