package com.bitebuddy.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BiteBuddyColors = lightColorScheme(
    primary = Leaf,
    onPrimary = Paper,
    primaryContainer = Lime,
    onPrimaryContainer = LeafDeep,
    secondary = LilacDeep,
    onSecondary = Paper,
    secondaryContainer = Lilac,
    onSecondaryContainer = Ink,
    tertiary = GreenMid,
    onTertiary = Paper,
    tertiaryContainer = LimeSoft,
    onTertiaryContainer = LeafDeep,
    background = Cream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = LimeSoft,
    onSurfaceVariant = Muted,
    surfaceContainer = Paper,
    surfaceContainerHigh = Paper,
    surfaceContainerLow = Cream,
    outline = Line,
    outlineVariant = LineSoft,
    error = Coral,
    onError = Paper,
    errorContainer = CoralSoft,
    onErrorContainer = Coral
)

private val BiteBuddyShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun BiteBuddyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BiteBuddyColors,
        typography = BiteBuddyTypography,
        shapes = BiteBuddyShapes,
        content = content
    )
}
