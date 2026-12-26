package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WarriorsColorScheme = darkColorScheme(
    primary = WarriorsCrimson,
    onPrimary = WarriorsOnCrimson,
    primaryContainer = WarriorsCrimsonContainer,
    onPrimaryContainer = WarriorsCrimsonBright,
    secondary = WarriorsAmber,
    onSecondary = SubwayObsidian,
    secondaryContainer = WarriorsAmberContainer,
    onSecondaryContainer = WarriorsAmber,
    tertiary = WarriorsCrimsonDeep,
    onTertiary = WarriorsOnCrimson,
    background = SubwayObsidian,
    onBackground = BoneTextPrimary,
    surface = AsphaltSurface,
    onSurface = BoneTextPrimary,
    surfaceVariant = SteelSurfaceElevated,
    onSurfaceVariant = AshTextSecondary,
    outline = CarbonOutline,
    outlineVariant = WarriorsCrimsonBorder,
    error = StatusError,
    onError = SubwayObsidian
)

private val WarriorsShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp)
)

@Composable
fun TheWarriorsPspTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WarriorsColorScheme,
        typography = Typography,
        shapes = WarriorsShapes,
        content = content
    )
}
