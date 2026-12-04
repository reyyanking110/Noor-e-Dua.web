package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

private val NoorLightColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = PureWhite,
    primaryContainer = SoftMint,
    onPrimaryContainer = DeepEmerald,
    secondary = DeepGold,
    onSecondary = PureWhite,
    secondaryContainer = SoftGold,
    onSecondaryContainer = DarkCharcoal,
    tertiary = ForestGreen,
    onTertiary = PureWhite,
    tertiaryContainer = SoftParchment,
    onTertiaryContainer = ForestGreen,
    background = WarmIvory,
    onBackground = DarkCharcoal,
    surface = WarmIvory,
    onSurface = DarkCharcoal,
    surfaceVariant = SoftParchment,
    onSurfaceVariant = MutedCharcoal,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = ColorTokens.IvoryElevated,
    surfaceContainer = SoftParchment,
    surfaceContainerHigh = ColorTokens.IvoryCardHigh,
    outline = SubtleOutlineLight,
    outlineVariant = SubtleOutlineLight,
    error = RulingProhibited,
    onError = PureWhite
)

private val NoorDarkColorScheme = darkColorScheme(
    primary = NightEmeraldAccent,
    onPrimary = NightEmerald,
    primaryContainer = ForestGreen,
    onPrimaryContainer = SoftMint,
    secondary = NightGold,
    onSecondary = NightEmerald,
    secondaryContainer = ColorTokens.DarkGoldContainer,
    onSecondaryContainer = SoftGold,
    tertiary = MetallicGold,
    onTertiary = NightEmerald,
    background = NightEmerald,
    onBackground = NightTextPrimary,
    surface = NightSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = NightElevated,
    onSurfaceVariant = NightTextSecondary,
    surfaceContainerLowest = NightEmerald,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightElevated,
    surfaceContainerHigh = ColorTokens.NightCardHigh,
    outline = SubtleOutlineDark,
    outlineVariant = SubtleOutlineDark,
    error = ColorTokens.ErrorDark,
    onError = NightEmerald
)

private object ColorTokens {
    val IvoryElevated = androidx.compose.ui.graphics.Color(0xFFFDFBF7)
    val IvoryCardHigh = androidx.compose.ui.graphics.Color(0xFFEBE4D4)
    val DarkGoldContainer = androidx.compose.ui.graphics.Color(0xFF3A3114)
    val NightCardHigh = androidx.compose.ui.graphics.Color(0xFF283832)
    val ErrorDark = androidx.compose.ui.graphics.Color(0xFFF2B8B5)
}

val NoorShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NoorEDuaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (useDarkTheme) NoorDarkColorScheme else NoorLightColorScheme,
        typography = NoorTypography,
        shapes = NoorShapes,
        content = content
    )
}
