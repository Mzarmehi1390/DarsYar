package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarsYarShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
    medium = RoundedCornerShape(DarsYarTokens.compactCardCornerRadius),
    large = RoundedCornerShape(DarsYarTokens.cardCornerRadius),
    extraLarge = RoundedCornerShape(DarsYarTokens.dialogCornerRadius),
)

private val LightColors = lightColorScheme(
    primary = DarsYarTokens.accent,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = DarsYarTokens.secondaryBlue,
    tertiary = DarsYarTokens.tertiaryViolet,
    background = DarsYarTokens.lightBackground,
    surface = DarsYarTokens.lightSurface,
    surfaceVariant = DarsYarTokens.lightSurfaceRaised,
    surfaceContainerLowest = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFFF5F8FD),
    surfaceContainer = DarsYarTokens.lightCanvas,
    surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFFE4EEF7),
    surfaceContainerHighest = DarsYarTokens.lightSurfaceRaised,
    outline = DarsYarTokens.lightOutline,
    outlineVariant = androidx.compose.ui.graphics.Color(0xFFC9D8E4),
    onSurface = DarsYarTokens.lightText,
    onSurfaceVariant = DarsYarTokens.lightMuted,
)

private val DarkColors = darkColorScheme(
    primary = DarsYarTokens.accentLight,
    onPrimary = androidx.compose.ui.graphics.Color(0xFF092016),
    secondary = androidx.compose.ui.graphics.Color(0xFF9BC4E8),
    tertiary = androidx.compose.ui.graphics.Color(0xFFB8A8EE),
    background = DarsYarTokens.darkBackground,
    surface = DarsYarTokens.darkSurface,
    surfaceVariant = DarsYarTokens.darkSurfaceRaised,
    surfaceContainerLowest = androidx.compose.ui.graphics.Color(0xFF0A1321),
    surfaceContainerLow = DarsYarTokens.darkCanvas,
    surfaceContainer = androidx.compose.ui.graphics.Color(0xFF16273A),
    surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF1D3047),
    surfaceContainerHighest = DarsYarTokens.darkSurfaceRaised,
    outline = DarsYarTokens.darkOutline,
    outlineVariant = androidx.compose.ui.graphics.Color(0xFF33475C),
    onSurface = DarsYarTokens.darkText,
    onSurfaceVariant = DarsYarTokens.darkMuted,
)

private val DarsYarTypography = Typography().let { base ->
    base.copy(
        headlineMedium = base.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
        ),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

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
            typography = DarsYarTypography,
            shapes = DarsYarShapes,
            content = content,
        )
    }
}
