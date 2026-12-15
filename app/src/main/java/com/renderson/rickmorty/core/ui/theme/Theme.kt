package com.renderson.rickmorty.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = PortalGreen,
    primaryContainer = PortalGreenContainer,
    onPrimaryContainer = OnPortalGreenContainer,
    secondary = SkyBlue,
    secondaryContainer = SkyBlueContainer,
    tertiary = MortyYellow,
    tertiaryContainer = MortyYellowContainer,
)

private val DarkColors = darkColorScheme(
    primary = PortalGreenLight,
    primaryContainer = PortalGreenContainerDark,
    secondary = SkyBlueLight,
    secondaryContainer = SkyBlueContainerDark,
    tertiary = MortyYellowLight,
    tertiaryContainer = MortyYellowContainerDark,
)

/**
 * Tema Material 3 do app. Cores dinâmicas (Android 12+) ficam desligadas por padrão
 * para preservar a identidade visual; podem ser ativadas via [dynamicColor].
 */
@Composable
fun RickMortyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RickMortyTypography,
        content = content,
    )
}
