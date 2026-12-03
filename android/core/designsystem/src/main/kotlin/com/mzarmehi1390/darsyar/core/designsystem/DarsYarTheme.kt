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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography

private val LightColors = lightColorScheme(
    primary = Color(0xFF1769AA),
    onPrimary = Color.White,
    secondary = Color(0xFF526B83),
    background = Color(0xFFF3F4F6),
    surface = Color(0xFFFAFAFC),
    surfaceVariant = Color(0xFFE9ECF0),
    onSurface = Color(0xFF191C20),
    onSurfaceVariant = Color(0xFF5C626B),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CCBFA),
    onPrimary = Color(0xFF003258),
    secondary = Color(0xFFB6C9DC),
    background = Color(0xFF111418),
    surface = Color(0xFF191D22),
    surfaceVariant = Color(0xFF292F36),
    onSurface = Color(0xFFE2E2E6),
    onSurfaceVariant = Color(0xFFC1C7D0),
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
            content = content,
        )
    }
}
