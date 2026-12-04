package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape

private val DarsYarShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
    medium = RoundedCornerShape(DarsYarTokens.compactCardCornerRadius),
    large = RoundedCornerShape(DarsYarTokens.cardCornerRadius),
    extraLarge = RoundedCornerShape(DarsYarTokens.dialogCornerRadius),
)

private val LightColors = lightColorScheme(
    primary = DarsYarTokens.lightPrimary,
    onPrimary = DarsYarTokens.lightOnPrimary,
    secondary = DarsYarTokens.lightSecondary,
    tertiary = DarsYarTokens.lightTertiary,
    background = DarsYarTokens.lightBackground,
    surface = DarsYarTokens.lightSurface,
    surfaceVariant = DarsYarTokens.lightSurfaceVariant,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F9FB),
    surfaceContainer = Color(0xFFF0F2F5),
    surfaceContainerHigh = Color(0xFFE9EDF2),
    surfaceContainerHighest = Color(0xFFE2E7ED),
    outline = DarsYarTokens.lightOutline,
    outlineVariant = Color(0xFFE4E8EE),
    onSurface = Color(0xFF191E24),
    onSurfaceVariant = Color(0xFF5E6874),
)

private val DarkColors = darkColorScheme(
    primary = DarsYarTokens.darkPrimary,
    onPrimary = DarsYarTokens.darkOnPrimary,
    secondary = DarsYarTokens.darkSecondary,
    tertiary = DarsYarTokens.darkTertiary,
    background = DarsYarTokens.darkBackground,
    surface = DarsYarTokens.darkSurface,
    surfaceVariant = DarsYarTokens.darkSurfaceVariant,
    surfaceContainerLowest = Color(0xFF14191F),
    surfaceContainerLow = Color(0xFF1B2027),
    surfaceContainer = Color(0xFF20262E),
    surfaceContainerHigh = Color(0xFF292F37),
    surfaceContainerHighest = Color(0xFF343B45),
    outline = DarsYarTokens.darkOutline,
    outlineVariant = Color(0xFF343C46),
    onSurface = Color(0xFFE5EAF0),
    onSurfaceVariant = Color(0xFFBAC3CE),
)

/** App-wide motion preference consumed by size-changing Compose components. */
val LocalDarsYarAnimationsEnabled = compositionLocalOf { true }

@Composable
fun Modifier.darsYarAnimateContentSize(): Modifier {
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    return animateContentSize(animationSpec = if (animationsEnabled) spring() else snap())
}

@Composable
fun DarsYarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    animationsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalDarsYarAnimationsEnabled provides animationsEnabled,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography(),
            shapes = DarsYarShapes,
            content = content,
        )
    }
}
