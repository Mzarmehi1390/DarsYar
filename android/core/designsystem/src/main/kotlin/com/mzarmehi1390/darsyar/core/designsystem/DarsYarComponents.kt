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
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.material3.Surface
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
 * Branded loading state for the pages' first data read: a pulsing glass icon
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
                .darsYarGlassBackground(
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
            .darsYarGlassBackground(
                shape = RoundedCornerShape(DarsYarTokens.compactCardCornerRadius),
                showSheen = false,
            ),
    )
}

/**
 * The single app-wide surface finish: solid neumorphism.
 *
 * Every surface is opaque — no translucency, no backdrop show-through — and
 * reads as softly extruded thanks to two gradient edges: a light edge from the
 * top-start and a shaded edge towards the end-bottom, carved from the same
 * material as the backdrop. The optional sheen adds the soft top highlight that
 * gives controls their gel feel. All paints are static gradients computed once
 * per palette; no blur, capture or shader work is involved.
 */
@Composable
fun Modifier.darsYarGlassBackground(
    shape: Shape,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color? = null,
    showSheen: Boolean = true,
    fillAlpha: Float? = null,
): Modifier {
    val dark = isDarkPalette()
    val scheme = MaterialTheme.colorScheme
    val primary = scheme.primary
    val resolvedBorder = borderColor ?: scheme.outlineVariant
    val fill = remember(containerColor, fillAlpha, dark) {
        val base = if (dark) 1f else 1f
        containerColor.copy(alpha = fillAlpha ?: base)
    }
    val sheen = remember(containerColor, primary, dark, showSheen) {
        if (showSheen) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to Color.White.copy(alpha = if (dark) 0.07f else 0.55f),
                    0.18f to primary.copy(alpha = if (dark) 0.02f else 0.03f),
                    1f to Color.Transparent,
                ),
            )
        } else {
            null
        }
    }
    // Neumorphic dual edge: light from the top-start, shade towards the end-bottom.
    val edgeBrush = remember(dark, scheme.background) {
        Brush.linearGradient(
            colorStops = if (dark) {
                arrayOf(
                    0f to DarsYarTokens.darkEdgeLight.copy(alpha = 0.09f),
                    0.6f to Color.Transparent,
                    1f to DarsYarTokens.darkEdgeShadow.copy(alpha = 0.30f),
                )
            } else {
                arrayOf(
                    0f to DarsYarTokens.lightEdgeLight.copy(alpha = 0.95f),
                    0.6f to Color.Transparent,
                    1f to DarsYarTokens.lightEdgeShadow.copy(alpha = 0.20f),
                )
            },
        )
    }
    return this
        .clip(shape)
        .background(fill)
        .then(sheen?.let { Modifier.background(it, shape) } ?: Modifier)
        .background(edgeBrush, shape)
        .border(
            width = 0.8.dp,
            color = resolvedBorder.copy(alpha = resolvedBorder.alpha * 0.9f),
            shape = shape,
        )
}

/**
 * Content card with a translucent, theme-tinted glass surface.
 */
@Composable
fun DarsYarSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = DarsYarTokens.cardCornerRadius,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier.darsYarGlassBackground(
            shape = shape,
            containerColor = containerColor,
            showSheen = false,
        ),
    ) {
        Box(Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * A translucent glass panel with a theme-tinted icon well, a bold title and a
 * muted subtitle. The card stays compact so page content starts high on screen.
 */
@Composable
fun DarsYarPageHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val dark = isDarkPalette()
    val shape = RoundedCornerShape(DarsYarTokens.headerCornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .darsYarGlassBackground(
                shape = shape,
                containerColor = MaterialTheme.colorScheme.surface,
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
                        .darsYarGlassBackground(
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
                Text(
                    text = subtitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
            .darsYarGlassBackground(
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

@Composable
fun DarsYarDialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(DarsYarTokens.dialogCornerRadius)
    Surface(
        modifier = modifier.darsYarGlassBackground(
            shape = shape,
            // The brightest surface tone in the palette: a modal must pop off
            // the dimmed backdrop and keep its text at full contrast.
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        shape = shape,
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 3.dp,
    ) {
        Box(Modifier.fillMaxWidth(), content = content)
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
