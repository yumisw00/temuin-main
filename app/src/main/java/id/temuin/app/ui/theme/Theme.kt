package id.temuin.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Material 3 ColorScheme - Hanya Mode Terang (Light Mode Only)
private val TemuColorScheme = lightColorScheme(
    primary = TemuBlue,
    onPrimary = TemuWhite,
    primaryContainer = TemuBlueLight,
    onPrimaryContainer = TemuBlueDark,
    secondary = TemuBlueDark,
    onSecondary = TemuWhite,
    secondaryContainer = TemuBlueLight,
    onSecondaryContainer = TemuBlueDark,
    tertiary = TemuOrange,
    onTertiary = TemuWhite,
    tertiaryContainer = TemuOrangeLight,
    onTertiaryContainer = TemuOrange,
    background = TemuBgLight,
    onBackground = TemuTextPrimary,
    surface = TemuWhite,
    onSurface = TemuTextPrimary,
    surfaceVariant = TemuInputBg,
    onSurfaceVariant = TemuTextMuted,
    outline = TemuBorder,
    outlineVariant = TemuDivider,
    error = TemuBadgeLostText,
    onError = TemuWhite,
    errorContainer = TemuBadgeLostBg,
    onErrorContainer = TemuBadgeLostText
)

@Composable
fun TemuinTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TemuColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
