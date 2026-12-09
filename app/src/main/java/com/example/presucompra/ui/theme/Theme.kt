package com.example.presucompra.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────
// Esquema claro "Fintech Cálido y Orgánico"
// ─────────────────────────────────────────────
private val WarmFintechLightColorScheme = lightColorScheme(
    primary = ForestGreen,                // Verde bosque profundo
    onPrimary = Color.White,
    primaryContainer = ActiveNavPill,     // Fondo píldora nav
    onPrimaryContainer = ForestGreen,

    secondary = AmberGold,                // Amarillo ámbar dorado
    onSecondary = DarkGreenText,
    secondaryContainer = PeachPastel,
    onSecondaryContainer = DarkGreenText,

    tertiary = AmberGold,
    onTertiary = DarkGreenText,
    tertiaryContainer = PeachPastel,
    onTertiaryContainer = DarkGreenText,

    error = Red600,
    onError = Color.White,
    errorContainer = Red100,
    onErrorContainer = Red900,

    background = AppBackground,          // Crema cálido / blanco hueso (0xFFF7F5EE)
    onBackground = ForestGreen,
    surface = AppSurface,                // Blanco puro (0xFFFFFFFF)
    onSurface = ForestGreen,
    surfaceVariant = AppSurfaceVariant,  // Crema suave (0xFFF3EFE6)
    onSurfaceVariant = GrayishGreenText, // Gris verdoso (0xFF5C6660)
    surfaceTint = ForestGreen,

    outline = AppOutlineVariant,
    outlineVariant = AppOutlineVariant,  // Arena claro (0xFFE6E1D6)
    scrim = Color.Black,

    inverseSurface = ForestGreen,
    inverseOnSurface = Color.White,

    surfaceContainerLowest = AppSurface,
    surfaceContainerLow = AppSurfaceVariant,
    surfaceContainer = AppSurfaceVariant,
    surfaceContainerHigh = AppOutlineVariant,
    surfaceContainerHighest = AppOutlineVariant,
)

@Immutable
data class ExtendedColors(
    val budgetGradientStart: Color,
    val budgetGradientEnd: Color,
    val onBudgetCard: Color,
    val onBudgetCardMuted: Color,
    val periodChip: Color,
    val onPeriodChip: Color,
    val progressTrack: Color,
    val progressNormal: Color,
    val progressWarning: Color,
    val alertBorder: Color,
    val onAlertContainer: Color,
    val avatarEmerald: Color,
    val onAvatarEmerald: Color,
    val avatarAmber: Color,
    val onAvatarAmber: Color,
    val avatarViolet: Color,
    val onAvatarViolet: Color,
)

private val WarmExtendedColors = ExtendedColors(
    budgetGradientStart = ForestGreen,
    budgetGradientEnd = ForestGreen,
    onBudgetCard = Color.White,
    onBudgetCardMuted = ActiveNavPill,
    periodChip = AmberGold,
    onPeriodChip = DarkGreenText,
    progressTrack = Color.White.copy(alpha = 0.15f),
    progressNormal = LimeGreenProgress,
    progressWarning = AmberGold,
    alertBorder = AmberGold,
    onAlertContainer = DarkGreenText,
    avatarEmerald = SageGreenPastel,
    onAvatarEmerald = ForestGreen,
    avatarAmber = PeachPastel,
    onAvatarAmber = DarkGreenText,
    avatarViolet = PeachPastel,
    onAvatarViolet = DarkGreenText,
)

private val LocalExtendedColors = staticCompositionLocalOf { WarmExtendedColors }

val MaterialTheme.extendedColors: ExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtendedColors.current

// ─────────────────────────────────────────────
// Tema Principal (Forzando Estética Cálida)
// ─────────────────────────────────────────────
@Composable
fun PresucompraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Forzamos el esquema claro para mantener siempre la estética cálida y orgánica
    CompositionLocalProvider(LocalExtendedColors provides WarmExtendedColors) {
        MaterialTheme(
            colorScheme = WarmFintechLightColorScheme,
            typography = AppTypography,
            content = content,
        )
    }
}

@Composable
fun SmartShopTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) = PresucompraTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
