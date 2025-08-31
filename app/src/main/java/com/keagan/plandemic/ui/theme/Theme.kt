package com.keagan.plandemic.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Pink,
    onPrimary = SoftWhite,
    secondary = PastelBlue,
    background = SoftWhite,
    surface = SoftWhite,
    onBackground = TextDark,
    onSurface = TextDark
)

private val DarkColors = darkColorScheme(
    primary = Pink,
    onPrimary = TextDark,
    secondary = PastelBlue,
    background = androidx.compose.ui.graphics.Color(0xFF121212),
    surface = androidx.compose.ui.graphics.Color(0xFF1E1E1E),
    onBackground = TextLight,
    onSurface = TextLight
)

@Composable
fun PlanDemicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // default so callers don't have to pass it
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography,
        content = content
    )
}
