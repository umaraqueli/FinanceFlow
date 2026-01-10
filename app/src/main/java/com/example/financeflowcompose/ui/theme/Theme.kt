package com.example.financeflowcompose.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val EspressoDarkColorScheme = darkColorScheme(
    primary = EspressoPrimaryDark,
    onPrimary = EspressoOnPrimaryDark,
    primaryContainer = EspressoPrimaryContainerDark,
    onPrimaryContainer = EspressoOnPrimaryContainerDark,
    secondary = EspressoSecondaryDark,
    onSecondary = EspressoOnSecondaryDark,
    secondaryContainer = EspressoSecondaryContainerDark,
    onSecondaryContainer = EspressoOnSecondaryContainerDark,
    tertiary = EspressoTertiaryDark,
    onTertiary = EspressoOnTertiaryDark,
    background = EspressoBackgroundDark,
    onBackground = EspressoOnBackgroundDark,
    surface = EspressoSurfaceDark,
    onSurface = EspressoOnSurfaceDark,
    surfaceVariant = EspressoSurfaceVariantDark,
    onSurfaceVariant = EspressoOnSurfaceVariantDark,
    outline = EspressoOutlineDark
)

private val EspressoLightColorScheme = lightColorScheme(
    primary = EspressoPrimaryLight,
    onPrimary = EspressoOnPrimaryLight,
    primaryContainer = EspressoPrimaryContainerLight,
    onPrimaryContainer = EspressoOnPrimaryContainerLight,
    secondary = EspressoSecondaryLight,
    onSecondary = EspressoOnSecondaryLight,
    secondaryContainer = EspressoSecondaryContainerLight,
    onSecondaryContainer = EspressoOnSecondaryContainerLight,
    tertiary = EspressoTertiaryLight,
    onTertiary = EspressoOnTertiaryLight,
    background = EspressoBackgroundLight,
    onBackground = EspressoOnBackgroundLight,
    surface = EspressoSurfaceLight,
    onSurface = EspressoOnSurfaceLight,
    surfaceVariant = EspressoSurfaceVariantLight,
    onSurfaceVariant = EspressoOnSurfaceVariantLight,
    outline = EspressoOutlineLight
)

@Composable
fun FinanceFlowComposeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep false to ensure the espresso palette is applied consistently
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> EspressoDarkColorScheme
        else -> EspressoLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}