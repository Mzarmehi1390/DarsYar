package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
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
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** True when the active palette is the dark one. */
@Composable
private fun isDarkPalette(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/**
 * Branded loading state for the pages' first data read: a pulsing accent icon
 * well with a small progress ring, over two quiet skeleton cards. One animated
 * alpha drives everything, so the wait screen costs no more than a spinner
 * while still reading as the app's own material instead of a bare spinner.
 */
@Composable
fun DarsYarLoadingPanel(modifier: Modifier = Modifier) {
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val pulse = if (animationsEnabled) {
        rememberInfiniteTransition(label = "darsyar-loading")
            .animateFloat(
                initialValue = 0.55f,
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
                .size(56.dp)
                .darsYarSurfaceBackground(
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.26f),
                )
                .graphicsLayer { alpha = pulse.value },
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        DarsYarSkeletonCard(height = 84.dp)
        DarsYarSkeletonCard(height = 56.dp)
    }
}

/** Quiet skeleton placeholder card for inline loading rows. */
@Composable
fun DarsYarSkeletonCard(height: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer { alpha = 0.55f }
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(DarsYarTokens.compactCardCornerRadius),
            ),
    )
}

/**
 * Solid shared surface background. The supplied color is painted as-is,
 * including intentional tint alpha; there are no gradients, blur or sheen.
 *
 * Inside a modal every surface tone is flattened to the modal's own tone, so a
 * nested card can never paint a second, lighter panel in the dialog.
 */
@Composable
fun Modifier.darsYarSurfaceBackground(
    shape: Shape,
    containerColor: Color? = null,
    borderColor: Color? = null,
): Modifier {
    val resolvedBorder = borderColor ?: MaterialTheme.colorScheme.outlineVariant
    val resolvedContainer = resolveSurfaceContainerColor(containerColor)
    return this
        .clip(shape)
        .background(resolvedContainer)
        .border(
            width = 0.8.dp,
            color = resolvedBorder.copy(alpha = resolvedBorder.alpha * 0.9f),
            shape = shape,
        )
}

/** The tone a surface paints with, flattened to the modal's tone inside a modal. */
@Composable
private fun resolveSurfaceContainerColor(requested: Color?): Color {
    val scheme = MaterialTheme.colorScheme
    val color = requested ?: scheme.surfaceContainerLow
    val modalColor = LocalDarsYarModalSurfaceColor.current ?: return color
    val surfaceTones = listOf(
        scheme.surface,
        scheme.surfaceVariant,
        scheme.surfaceContainerLowest,
        scheme.surfaceContainerLow,
        scheme.surfaceContainer,
        scheme.surfaceContainerHigh,
        scheme.surfaceContainerHighest,
    )
    return if (surfaceTones.any { it == color }) modalColor else color
}

/**
 * Content card with a solid, theme-tinted surface.
 */
@Composable
fun DarsYarSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = DarsYarTokens.cardCornerRadius,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier.darsYarSurfaceBackground(
            shape = shape,
            containerColor = containerColor,
        ),
    ) {
        Box(Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * A solid panel with a theme-tinted icon well, a bold title and an optional
 * one-line description of what the page holds.
 *
 * The description is optional on purpose: a page whose title already says
 * everything, such as settings, does not carry a line of filler. The card stays
 * compact so page content starts high on screen.
 */
@Composable
fun DarsYarPageHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val dark = isDarkPalette()
    val shape = RoundedCornerShape(DarsYarTokens.headerCornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .darsYarSurfaceBackground(
                shape = shape,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading?.let {
                it()
                Spacer(Modifier.width(8.dp))
            }
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(DarsYarTokens.headerIconWellSize)
                        .darsYarSurfaceBackground(
                            shape = RoundedCornerShape(12.dp),
                            containerColor = MaterialTheme.colorScheme.primary
                                .copy(alpha = if (dark) 0.24f else 0.14f),
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(DarsYarTokens.headerIconSize),
                    )
                }
                Spacer(Modifier.width(10.dp))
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
                        fontSize = 20.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.2).sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                subtitle?.takeIf { it.isNotBlank() }?.let { description ->
                    Text(
                        text = description,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
 * floating navigation pill instead of sliding under it.
 */
@Composable
fun darsYarPageBottomClearance(): Dp = LocalDarsYarPageBottomClearance.current

@Composable
fun DarsYarActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = true,
) {
    if (primary) {
        Button(
            onClick = onClick,
            modifier = modifier.defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget),
            enabled = enabled,
            shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
            colors = ButtonDefaults.buttonColors(),
        ) { Text(text) }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget),
            enabled = enabled,
            shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
        ) { Text(text) }
    }
}

/** Icon-only controls retain a 48dp target and a meaningful accessibility label. */
@Composable
fun DarsYarIconButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = DarsYarTokens.minimumTouchTarget, minHeight = DarsYarTokens.minimumTouchTarget)
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            )
            .semantics { contentDescription = description }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(DarsYarTokens.compactCardContentPadding),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun DarsYarSettingsAction(onClick: () -> Unit) {
    DarsYarIconButton(description = "تنظیمات", onClick = onClick) {
        Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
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

/** Shared section heading with an optional compact trailing summary. */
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
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            // Flutter renders section headings at 18 with a bold weight.
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
            fontWeight = FontWeight.Bold,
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
    Text(
        text = title,
        modifier = modifier,
        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}
