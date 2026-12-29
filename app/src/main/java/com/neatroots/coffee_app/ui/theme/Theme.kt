package com.neatroots.coffee_app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Dark Mode = current warm espresso theme
private val DarkColorScheme = darkColorScheme(
    primary = CoffeeBrown,
    onPrimary = Color.White,
    primaryContainer = CaramelMuted,
    onPrimaryContainer = CreamBeige,
    secondary = CreamBeige,
    onSecondary = EspressoDark,
    secondaryContainer = EspressoSurfaceHigh,
    onSecondaryContainer = CreamBeige,
    tertiary = CoffeeRatingGold,
    onTertiary = EspressoDark,
    background = EspressoDark,
    onBackground = LightInk,
    surface = EspressoSurface,
    onSurface = LightInk,
    surfaceVariant = EspressoSurfaceContainer,
    onSurfaceVariant = MutedLightInk,
    surfaceContainerLowest = Color(0xFF0E0C0A),
    surfaceContainerLow = EspressoSurface,
    surfaceContainer = EspressoSurfaceContainer,
    surfaceContainerHigh = EspressoSurfaceHigh,
    surfaceContainerHighest = Color(0xFF3E342D),
    outline = EspressoOutline,
    outlineVariant = Color(0xFF352D27),
    error = CoffeeErrorDark,
    onError = Color(0xFF690005),
)

// Light Mode = clean white & caramel palette matching the user's initial theme mockup
private val LightColorScheme = lightColorScheme(
    primary = CoffeeBrown,
    onPrimary = Color.White,
    primaryContainer = CreamBeige,
    onPrimaryContainer = EspressoDark,
    secondary = CharcoalGray,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3F3F3),
    onSecondaryContainer = CharcoalGray,
    tertiary = CoffeeRatingGold,
    onTertiary = EspressoDark,
    background = Color(0xFFF9F9F9),
    onBackground = CharcoalGray,
    surface = Color(0xFFFFFFFF),
    onSurface = CharcoalGray,
    surfaceVariant = Color(0xFFF3F3F3),
    onSurfaceVariant = Color(0xFF70655E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCFCFC),
    surfaceContainer = Color(0xFFF5F5F5),
    surfaceContainerHigh = Color(0xFFEDEDED),
    surfaceContainerHighest = Color(0xFFE5E5E5),
    outline = Color(0xFFE1E1E1),
    outlineVariant = Color(0xFFEDEDED),
    error = CoffeeError,
    onError = Color.White,
)

@Composable
fun Coffee_appTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep coffee-shop branding consistent instead of inheriting wallpaper colors.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NeatRootShapes,
        content = content,
    )
}
