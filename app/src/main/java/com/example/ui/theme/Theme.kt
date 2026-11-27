package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NoirColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = BoneWhite,
    primaryContainer = CrimsonDark,
    onPrimaryContainer = BoneWhite,
    secondary = SirenBlue,
    onSecondary = BoneWhite,
    secondaryContainer = NoirSlate,
    onSecondaryContainer = BoneWhite,
    tertiary = AmberAlert,
    onTertiary = NoirObsidian,
    background = NoirObsidian,
    onBackground = BoneWhite,
    surface = NoirCarbon,
    onSurface = BoneWhite,
    surfaceVariant = NoirSlate,
    onSurfaceVariant = MutedSteel,
    outline = NoirBorder,
    error = CrimsonGlow,
    onError = NoirObsidian
)

@Composable
fun DarkReckoningTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NoirColorScheme,
        typography = Typography,
        content = content
    )
}
