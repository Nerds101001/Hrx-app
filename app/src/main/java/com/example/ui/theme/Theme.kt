package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HrxColorScheme = lightColorScheme(
    primary = HrxPrimaryTeal,
    onPrimary = HrxCardWhite,
    primaryContainer = HrxSoftMintBg,
    onPrimaryContainer = HrxDarkTeal,
    secondary = HrxAccentMint,
    onSecondary = HrxCardWhite,
    secondaryContainer = HrxSoftMintCard,
    onSecondaryContainer = HrxDarkTeal,
    tertiary = HrxInfoDot,
    background = HrxPageSurface,
    onBackground = HrxTextPrimary,
    surface = HrxCardWhite,
    onSurface = HrxTextPrimary,
    surfaceVariant = HrxSoftMintBg,
    onSurfaceVariant = HrxTextSecondary,
    outline = HrxBorderLight
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HrxColorScheme,
        typography = Typography,
        content = content
    )
}
