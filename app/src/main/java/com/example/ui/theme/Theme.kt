package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SikkaColorScheme = lightColorScheme(
    primary = AmberBright,
    onPrimary = SlateInk,
    primaryContainer = AmberSoft,
    onPrimaryContainer = AmberDark,
    secondary = AmberGold,
    onSecondary = CardWhite,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = SlateInk,
    tertiary = SlateInk,
    onTertiary = CardWhite,
    background = BgLight,
    onBackground = SlateInk,
    surface = CardWhite,
    onSurface = SlateInk,
    surfaceVariant = BgSubtle,
    onSurfaceVariant = SlateMuted,
    outline = BorderSoft,
    error = EmergencyRed,
    onError = CardWhite,
    errorContainer = EmergencyRedBg,
    onErrorContainer = EmergencyRed
)

val SikkaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SikkaTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = SikkaColorScheme,
            typography = SikkaTypography,
            shapes = SikkaShapes,
            content = content
        )
    }
}
