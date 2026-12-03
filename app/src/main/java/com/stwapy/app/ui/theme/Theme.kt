package com.stwapy.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = StwapyPurple,
    onPrimary = Color.White,
    primaryContainer = StwapyPurpleLight,
    onPrimaryContainer = StwapyPurpleDark,
    secondary = StwapyOrange,
    onSecondary = Color.White,
    secondaryContainer = StwapyOrangeLight,
    onSecondaryContainer = StwapyOrangeDark,
    tertiary = SuccessGreen,
    background = LightGrayBg,
    surface = PureWhite,
    onBackground = DarkCharcoal,
    onSurface = DarkCharcoal,
    outline = BorderGray
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun StwapyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
