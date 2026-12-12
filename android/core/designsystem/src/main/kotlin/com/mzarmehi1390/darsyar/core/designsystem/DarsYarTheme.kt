package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarsYarShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
    medium = RoundedCornerShape(DarsYarTokens.compactCardCornerRadius),
    large = RoundedCornerShape(DarsYarTokens.cardCornerRadius),
    extraLarge = RoundedCornerShape(DarsYarTokens.dialogCornerRadius),
)

private val LightColors = lightColorScheme(
    primary = DarsYarTokens.accent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE7FF),
    onPrimaryContainer = Color(0xFF0B2E73),
    secondary = DarsYarTokens.secondaryBlue,
    onSecondary = Color(0xFF04293A),
    secondaryContainer = Color(0xFFDCF3FE),
    onSecondaryContainer = Color(0xFF08344A),
    tertiary = DarsYarTokens.tertiaryViolet,
    onTertiary = Color.White,
    background = DarsYarTokens.lightBackground,
    surface = DarsYarTokens.lightSurface,
    surfaceVariant = DarsYarTokens.lightSurfaceRaised,
    surfaceContainerLowest = DarsYarTokens.lightCanvas,
    surfaceContainerLow = DarsYarTokens.lightCanvas,
    surfaceContainer = Color(0xFFEFF3FB),
    surfaceContainerHigh = DarsYarTokens.lightSurfaceRaised,
    surfaceContainerHighest = Color(0xFFE3E9F5),    outline = DarsYarTokens.lightOutline,
    outlineVariant = Color(0xFFDFE6F3),
    onSurface = DarsYarTokens.lightText,
    onSurfaceVariant = DarsYarTokens.lightMuted,
)

private val DarkColors = darkColorScheme(
    primary = DarsYarTokens.accentLight,
    onPrimary = Color(0xFF03143F),
    primaryContainer = Color(0xFF17377A),
    onPrimaryContainer = Color(0xFFC9DBFF),
    secondary = Color(0xFF8FD4F5),
    onSecondary = Color(0xFF02222F),
    secondaryContainer = Color(0xFF0F3E57),
    onSecondaryContainer = Color(0xFFC9ECFF),
    tertiary = Color(0xFFC4A8F7),
    background = DarsYarTokens.darkBackground,
    surface = DarsYarTokens.darkSurface,
    surfaceVariant = DarsYarTokens.darkSurfaceRaised,
    surfaceContainerLowest = DarsYarTokens.darkCanvas,
    surfaceContainerLow = DarsYarTokens.darkCanvas,
    surfaceContainer = Color(0xFF192238),
    surfaceContainerHigh = DarsYarTokens.darkSurfaceRaised,
    surfaceContainerHighest = Color(0xFF25304A),
    outline = DarsYarTokens.darkOutline,
    outlineVariant = Color(0xFF222D46),
    onSurface = DarsYarTokens.darkText,
    onSurfaceVariant = DarsYarTokens.darkMuted,
)

/**
 * Type scale tuned for Persian study content: tight headings for a premium
 * editorial feel and a comfortable body size for long lists.
 */
private val DarsYarTypography = Typography().let { base ->
    base.copy(
        headlineMedium = base.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp,
            lineHeight = 36.sp,
        ),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.1).sp),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        bodyMedium = base.bodyMedium.copy(lineHeight = 24.sp),
        bodySmall = base.bodySmall.copy(lineHeight = 20.sp),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

/**
 * App-wide motion switch consumed by Compose transitions and size-changing content.
 * Enabled by default; the Android window recomposer still applies the system
 * animator-duration scale, collapsing animations when that scale is zero.
 */
val LocalDarsYarAnimationsEnabled = compositionLocalOf { true }

/**
 * The one motion system every screen shares, tuned for low resource use: a
 * single short, non-bouncy spring for sizes and offsets, and one 160ms fade for
 * navigation and state changes. All effects animate only alpha, colour or
 * offset — no blur, shadow or layout thrash — so they stay cheap on slow devices.
 */
object DarsYarMotion {
    fun <T> springSpec(): SpringSpec<T> =
        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)

    fun <T> fadeSpec(): TweenSpec<T> = tween(160, easing = FastOutSlowInEasing)
}

/**
 * Bottom padding a scrolling page reserves after its last card.
 *
 * The navigation shell measures the floating pill and the gesture-bar inset and
 * provides the live value, so no page has to guess how tall the overlay is.
 * The token keeps the value usable when a screen is composed on its own.
 */
val LocalDarsYarPageBottomClearance = compositionLocalOf { DarsYarTokens.pageBottomClearance }

/**
 * App-wide indication that paints nothing.
 *
 * This is an app, not a web page: tapping a card or a tab must not wash a
 * translucent highlight over the whole area the way a browser marks a link.
 * Controls still change their own colours for the selected and disabled states.
 */
@Suppress("DEPRECATION", "DEPRECATION_ERROR")
private object NoTapIndication : IndicationNodeFactory {
    // A node instance can only be attached to one layout node, so each component
    // that asks for an indication gets its own silent node.
    private class NoTapIndicationNode : Modifier.Node(), DrawModifierNode {
        override fun ContentDrawScope.draw() = drawContent()
    }

    override fun create(interactionSource: InteractionSource): DelegatableNode = NoTapIndicationNode()

    override fun hashCode(): Int = -2

    override fun equals(other: Any?): Boolean = other === this
}

@Composable
fun Modifier.darsYarAnimateContentSize(): Modifier {
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    return animateContentSize(animationSpec = if (animationsEnabled) spring() else snap())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DarsYarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    animationsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalDarsYarAnimationsEnabled provides animationsEnabled,
        // Foundation's default indication paints a translucent rectangle over the
        // pressed area, and Material components build their own ripple; both are
        // silenced so a tap never looks like a browser marking a link.
        LocalIndication provides NoTapIndication,
        LocalRippleConfiguration provides null,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = DarsYarTypography,
            shapes = DarsYarShapes,
            content = content,
        )
    }
}
