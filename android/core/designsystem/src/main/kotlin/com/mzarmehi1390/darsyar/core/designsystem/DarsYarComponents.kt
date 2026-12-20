package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** True when the active palette is the dark one. */
@Composable
private fun isDarkPalette(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/**
 * Branded glass loading state for a page's first data read: a softly breathing
 * 3D book panel over two quiet skeleton cards. One infinite alpha pulse drives
 * everything, so the wait screen stays cheaper than a bare spinner while
 * reading as the app's own frosted material. The pulse settles when
 * animations are switched off.
 */
@Composable
fun DarsYarLoadingPanel(modifier: Modifier = Modifier) {
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val pulse = if (animationsEnabled) {
        rememberInfiniteTransition(label = "darsyar-loading")
            .animateFloat(
                initialValue = 0.58f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(700, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "darsyar-loading-pulse",
            )
    } else {
        remember { mutableFloatStateOf(1f) }
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .graphicsLayer {
                    alpha = pulse.value
                    val scale = 0.95f + pulse.value * 0.05f
                    scaleX = scale
                    scaleY = scale
                }
                .darsYarClaySurface(
                    shape = RoundedCornerShape(30.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    depth = DarsYarClayDepth.Floating,
                    elevation = DarsYarTokens.clayFloatingElevation,
                ),
            contentAlignment = Alignment.Center,
        ) {
            DarsYarClayIcon(
                icon = DarsYarClayIcon.Book,
                contentDescription = null,
                size = 58.dp,
                tint = MaterialTheme.colorScheme.primary,
                accent = MaterialTheme.colorScheme.secondary,
            )
        }
        DarsYarSkeletonCard(height = 84.dp)
        DarsYarSkeletonCard(height = 56.dp)
    }
}

/** Quiet frosted skeleton placeholder card for inline loading rows. */
@Composable
fun DarsYarSkeletonCard(height: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer { alpha = 0.86f }
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(DarsYarTokens.compactCardCornerRadius),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                depth = DarsYarClayDepth.Flat,
                elevation = 0.dp,
            ),
    )
}

/**
 * Shared glass surface background. The supplied colour is painted as a frosted
 * glass panel, including intentional tint alpha; depth, specular light and cool
 * shade come from [darsYarClaySurface] using cached vector gradients only.
 */
@Composable
fun Modifier.darsYarSurfaceBackground(
    shape: Shape,
    containerColor: Color? = null,
    borderColor: Color? = null,
    depth: DarsYarClayDepth = DarsYarClayDepth.Raised,
    elevation: Dp = DarsYarTokens.clayControlElevation,
    interactionSource: InteractionSource? = null,
    relief: Float = 1f,
): Modifier = darsYarClaySurface(
    shape = shape,
    containerColor = containerColor,
    depth = depth,
    borderColor = borderColor,
    elevation = elevation,
    interactionSource = interactionSource,
    relief = relief,
)

/** Frosted glass content card. */
@Composable
fun DarsYarSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = DarsYarTokens.cardCornerRadius,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    depth: DarsYarClayDepth = DarsYarClayDepth.Raised,
    elevation: Dp = DarsYarTokens.clayCardElevation,
    interactionSource: InteractionSource? = null,
    relief: Float = 1f,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier.darsYarSurfaceBackground(
            shape = shape,
            containerColor = containerColor,
            depth = depth,
            elevation = elevation,
            interactionSource = interactionSource,
            relief = relief,
        ),
    ) {
        Box(Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * A frosted glass header slab with a raised glass icon well, a bold Persian
 * title and an optional one-line description. A 3D icon can be supplied with
 * [clayIcon]; screens that still use a flat vector icon keep passing [icon].
 */
@Composable
fun DarsYarPageHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    clayIcon: DarsYarClayIcon? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(DarsYarTokens.headerCornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .darsYarClaySurface(
                shape = shape,
                containerColor = scheme.surfaceContainerLow,
                depth = DarsYarClayDepth.Floating,
                borderColor = scheme.primary.copy(alpha = 0.20f),
                elevation = DarsYarTokens.clayFloatingElevation,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading?.let {
                it()
                Spacer(Modifier.width(8.dp))
            }
            if (clayIcon != null || icon != null) {
                Box(
                    modifier = Modifier
                        .size(DarsYarTokens.headerIconWellSize)
                        .darsYarClaySurface(
                            shape = RoundedCornerShape(17.dp),
                            containerColor = scheme.primaryContainer,
                            depth = DarsYarClayDepth.Raised,
                            elevation = DarsYarTokens.clayControlElevation,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (clayIcon != null) {
                        DarsYarClayIcon(
                            icon = clayIcon,
                            contentDescription = null,
                            size = 34.dp,
                            tint = scheme.primary,
                            accent = scheme.secondary,
                        )
                    } else if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(DarsYarTokens.headerIconSize),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontSize = 21.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.2).sp,
                    ),
                    color = scheme.onSurface,
                )
                subtitle?.takeIf { it.isNotBlank() }?.let { description ->
                    Text(
                        text = description,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            trailing?.let {
                Spacer(Modifier.width(8.dp))
                it()
            }
        }
    }
}

/**
 * Live bottom clearance so the last card of a scrolling page rests above the
 * floating clay dock instead of sliding under it.
 */
@Composable
fun darsYarPageBottomClearance(): Dp = LocalDarsYarPageBottomClearance.current

/** Primary or secondary glass action button with press compression. */
@Composable
fun DarsYarActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor = if (primary) scheme.primary else scheme.surfaceContainerHigh
    val contentColor = if (primary) scheme.onPrimary else scheme.onSurface
    val shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget)
            .darsYarPressFeedback(interactionSource)
            .darsYarClaySurface(
                shape = shape,
                containerColor = containerColor.copy(alpha = if (enabled) 1f else 0.55f),
                depth = DarsYarClayDepth.Raised,
                elevation = if (primary) DarsYarTokens.clayCardElevation else DarsYarTokens.clayControlElevation,
                interactionSource = interactionSource,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) contentColor else contentColor.copy(alpha = 0.5f),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

/** Icon-only glass control retaining a 48dp target and a meaningful label. */
@Composable
fun DarsYarIconButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val pressed by interactionSource.collectIsPressedAsState()
    val iconScale by animateFloatAsState(
        targetValue = if (pressed) 1.08f else 1f,
        animationSpec = if (animationsEnabled) DarsYarMotion.pressSpec() else snap(),
        label = "clay-icon-response-scale",
    )
    val iconTilt by animateFloatAsState(
        targetValue = if (pressed) -4f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.pressSpec() else snap(),
        label = "clay-icon-response-tilt",
    )
    Box(
        modifier = modifier
            .defaultMinSize(
                minWidth = DarsYarTokens.minimumTouchTarget,
                minHeight = DarsYarTokens.minimumTouchTarget,
            )
            .darsYarPressFeedback(interactionSource, pressedScale = 0.94f)
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation,
                interactionSource = interactionSource,
            )
            .semantics { contentDescription = description }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(DarsYarTokens.compactCardContentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                scaleX = iconScale
                scaleY = iconScale
                rotationZ = iconTilt
            },
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

@Composable
fun DarsYarSearchAction(onClick: () -> Unit) {
    DarsYarIconButton(description = "جست‌وجو", onClick = onClick) {
        DarsYarClayIcon(
            icon = DarsYarClayIcon.Search,
            contentDescription = null,
            size = 27.dp,
            tint = MaterialTheme.colorScheme.primary,
            accent = MaterialTheme.colorScheme.secondary,
        )
    }
}

/** Header trailing slot with the optional search and settings actions. */
@Composable
fun DarsYarHeaderActions(
    onSearch: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
) {
    if (onSearch == null && onSettings == null) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
    ) {
        onSearch?.let { DarsYarSearchAction(it) }
        onSettings?.let { DarsYarSettingsAction(it) }
    }
}

@Composable
fun DarsYarSettingsAction(onClick: () -> Unit) {
    DarsYarIconButton(description = "تنظیمات", onClick = onClick) {
        DarsYarClayIcon(
            icon = DarsYarClayIcon.Settings,
            contentDescription = null,
            size = 28.dp,
            tint = MaterialTheme.colorScheme.primary,
            accent = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
fun DarsYarBackAction(onClick: () -> Unit) {
    DarsYarIconButton(description = "بازگشت", onClick = onClick) {
        Icon(
            imageVector = Icons.Rounded.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Shared section heading with a small glass accent and a trailing summary. */
@Composable
fun DarsYarSectionHeader(
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SectionAccent()
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Consistent typography for section headings inside feature pages. */
@Composable
fun DarsYarSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SectionAccent()
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SectionAccent() {
    Box(
        modifier = Modifier
            .width(5.dp)
            .height(22.dp)
            .darsYarClaySurface(
                shape = RoundedCornerShape(5.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                depth = DarsYarClayDepth.Raised,
                elevation = 1.dp,
            ),
    )
}
