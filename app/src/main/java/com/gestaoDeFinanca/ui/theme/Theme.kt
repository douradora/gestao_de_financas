package com.gestaoDeFinanca.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF173F35),
    secondary = Color(0xFF397B58),
    tertiary = Color(0xFFDDF7A9),
    secondaryContainer = Color(0xFFDDF7A9),
    onSecondaryContainer = Color(0xFF17352F),
    background = Color.White,
    surface = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerLow = Color(0xFFF5F8F6),
    onPrimary = Color.White,
    onBackground = Color(0xFF17352F),
    onSurface = Color(0xFF17352F)
)

@Composable
fun GestaoDeFinancasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}