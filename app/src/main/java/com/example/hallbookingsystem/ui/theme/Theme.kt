package com.example.hallbookingsystem.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HallReservationColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    onPrimary = HallWhite,
    primaryContainer = DarkTeal,
    onPrimaryContainer = HallWhite,
    secondary = DarkTeal,
    onSecondary = HallWhite,
    background = HallWhite,
    onBackground = PrimaryTextLight,
    surface = HallWhite,
    onSurface = PrimaryTextLight,
    surfaceVariant = CardBackground,
    onSurfaceVariant = SecondaryTextDark,
    error = ErrorRed,
    onError = HallWhite
)

@Composable
fun HallReservationTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HallReservationColorScheme,
        typography = HallReservationTypography,
        content = content
    )
}
