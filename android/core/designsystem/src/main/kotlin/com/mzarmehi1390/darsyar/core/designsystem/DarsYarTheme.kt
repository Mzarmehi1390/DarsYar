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
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarsYarShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
    medium = RoundedCornerShape(DarsYarTokens.compactCardCornerRadius),
    large = RoundedCornerShape(DarsYarTokens.cardCornerRadius),
    extraLarge = RoundedCornerShape(DarsYarTokens.dialogCornerRadius),
)

/** Vazirmatn gives Persian study content a clear, contemporary voice. */
private val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
)

/** Bright glass color scheme, shared with the icon contrast presentation tests. */
internal val LightColors = lightColorScheme(
    primary = DarsYarTokens.accent,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE9FF),
    onPrimaryContainer = Color(0xFF0B2B66),
    secondary = DarsYarTokens.secondaryBlue,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5F1F6),
    onSecondaryContainer = Color(0xFF073B46),
    tertiary = DarsYarTokens.tertiaryViolet,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE8E6FF),
    onTertiaryContainer = Color(0xFF1E1B63),
    background = DarsYarTokens.lightBackground,
    onBackground = DarsYarTokens.lightText,
    surface = DarsYarTokens.lightSurface,
    onSurface = DarsYarTokens.lightText,
    surfaceVariant = DarsYarTokens.lightSurfaceRaised,
    onSurfaceVariant = DarsYarTokens.lightMuted,
    surfaceTint = DarsYarTokens.accent,
    inverseSurface = Color(0xFF1F2937),
    inverseOnSurface = Color(0xFFF8FAFC),
    inversePrimary = DarsYarTokens.accentLight,
    error = Color(0xFFB42318),
    onError = Color.White,
    errorContainer = Color(0xFFFDE4E1),
    onErrorContainer = Color(0xFF4A0D08),
    outline = DarsYarTokens.lightOutline,
    outlineVariant = Color(0xFFDCE4EF),
    surfaceContainerLowest = DarsYarTokens.lightCanvas,
    surfaceContainerLow = Color(0xFFF6F8FC),
    surfaceContainer = Color(0xFFEEF2F8),
    surfaceContainerHigh = Color(0xFFE7ECF4),
    surfaceContainerHighest = Color(0xFFDFE6F0),
)

/** Cool graphite glass color scheme, shared with the icon contrast presentation tests. */
internal val DarkColors = darkColorScheme(
    primary = DarsYarTokens.accentLight,
    onPrimary = Color(0xFF0A1E42),
    primaryContainer = Color(0xFF1C3A70),
    onPrimaryContainer = Color(0xFFDCE9FF),
    secondary = Color(0xFF7DD3E0),
    onSecondary = Color(0xFF06333D),
    secondaryContainer = Color(0xFF164956),
    onSecondaryContainer = Color(0xFFD6F4FA),
    tertiary = Color(0xFFC2BFFF),
    onTertiary = Color(0xFF25216B),
    tertiaryContainer = Color(0xFF3A3794),
    onTertiaryContainer = Color(0xFFE8E6FF),
    background = DarsYarTokens.darkBackground,
    onBackground = DarsYarTokens.darkText,
    surface = DarsYarTokens.darkSurface,
    onSurface = DarsYarTokens.darkText,
    surfaceVariant = DarsYarTokens.darkSurfaceRaised,
    onSurfaceVariant = DarsYarTokens.darkMuted,
    surfaceTint = DarsYarTokens.accentLight,
    inverseSurface = Color(0xFFEDF3FB),
    inverseOnSurface = Color(0xFF1B2533),
    inversePrimary = DarsYarTokens.accent,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = DarsYarTokens.darkOutline,
    outlineVariant = Color(0xFF263143),
    surfaceContainerLowest = DarsYarTokens.darkCanvas,
    surfaceContainerLow = Color(0xFF121A27),
    surfaceContainer = Color(0xFF182131),
    surfaceContainerHigh = Color(0xFF1F2A3C),
    surfaceContainerHighest = Color(0xFF283548),
)

/**
 * Type scale tuned for Persian study content: larger, open line heights for
 * long reading, tight extra-bold headings, and Vazirmatn across every role.
 */
private val DarsYarTypography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 44.sp,
            lineHeight = 54.sp,
        ),
        displayMedium = base.displayMedium.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 36.sp,
            lineHeight = 46.sp,
        ),
        displaySmall = base.displaySmall.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 40.sp,
        ),
        headlineLarge = base.headlineLarge.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            lineHeight = 38.sp,
        ),
        headlineMedium = base.headlineMedium.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            lineHeight = 34.sp,
        ),
        headlineSmall = base.headlineSmall.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 31.sp,
        ),
        titleLarge = base.titleLarge.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 29.sp,
        ),
        titleMedium = base.titleMedium.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 25.sp,
        ),
        titleSmall = base.titleSmall.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 22.sp,
        ),
        bodyLarge = base.bodyLarge.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 27.sp,
        ),
        bodyMedium = base.bodyMedium.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 24.sp,
        ),
        bodySmall = base.bodySmall.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 20.sp,
        ),
        labelLarge = base.labelLarge.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 21.sp,
        ),
        labelMedium = base.labelMedium.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        ),
        labelSmall = base.labelSmall.copy(
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp,
        ),
    )
}

/**
 * App-wide motion switch consumed by Compose transitions and size-changing content.
 * Enabled by default; the Android window recomposer still applies the system
 * animator-duration scale, collapsing animations when that scale is zero.
 */
val LocalDarsYarAnimationsEnabled = compositionLocalOf { true }

/**
 * The one motion system every screen shares: soft, weighty springs that feel
 * like pressing flexible glass, a slightly livelier press spring, a settled
 * selection spring, a dimensional enter spring and one short fade for content
 * changes.
 * All effects animate only alpha, scale or offset — no blur, shader or
 * continuously moving decoration — so they stay cheap on slow devices and settle
 * immediately with Android's zero animator-duration scale.
 */
object DarsYarMotion {
    fun <T> springSpec(): SpringSpec<T> =
        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)

    fun <T> pressSpec(): SpringSpec<T> =
        spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)

    fun <T> selectionSpec(): SpringSpec<T> =
        spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow)

    fun <T> enterSpec(): SpringSpec<T> =
        spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow)

    fun <T> fadeSpec(): TweenSpec<T> = tween(160, easing = FastOutSlowInEasing)
}

/**
 * Bottom padding a scrolling page reserves after its last card.
 *
 * The navigation shell measures the floating glass dock and the gesture-bar inset
 * and provides the live value, so no page has to guess how tall the overlay is.
 * The token keeps the value usable when a screen is composed on its own.
 */
val LocalDarsYarPageBottomClearance = compositionLocalOf { DarsYarTokens.pageBottomClearance }

/**
 * App-wide indication that paints nothing.
 *
 * Press feedback is drawn by the glass components themselves, so a tap never
 * washes a translucent browser-like rectangle over the frosted surface.
 */
@Suppress("DEPRECATION", "DEPRECATION_ERROR")
private object NoTapIndication : IndicationNodeFactory {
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
