package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared rounded shape used by the translucent content surfaces. */
@Composable
private fun surfaceShape(cornerRadius: Dp) = RoundedCornerShape(cornerRadius)

/** True when the active palette is the dark one. */
@Composable
private fun isDarkPalette(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/**
 * Content surface mirroring Flutter's glass cards.
 *
 * A translucent fill, a faint top sheen and a hairline bright border stand in
 * for the Flutter shader surface. Nothing here samples the backdrop or blurs,
 * which keeps lists scrolling at full frame rate.
 */
@Composable
fun DarsYarSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = DarsYarTokens.cardCornerRadius,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = surfaceShape(cornerRadius)
    val dark = isDarkPalette()
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor.copy(alpha = if (dark) 0.92f else 0.86f))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (dark) 0.05f else 0.22f),
                        Color.Transparent,
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (dark) 0.16f else 0.88f),
                        MaterialTheme.colorScheme.outlineVariant
                            .copy(alpha = if (dark) 0.32f else 0.58f),
                    ),
                ),
                shape = shape,
            ),
    ) {
        Box(Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * Page heading card used by every primary destination.
 *
 * Matches Flutter's `DarsYarPageHeader`: a rounded translucent card with a
 * tinted icon well, a bold title, a muted subtitle and a specular top edge.
 */
@Composable
fun DarsYarPageHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val dark = isDarkPalette()
    val shape = surfaceShape(DarsYarTokens.headerCornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (dark) 0.09f else 0.62f),
                        MaterialTheme.colorScheme.surfaceContainerLow
                            .copy(alpha = if (dark) 0.90f else 0.72f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (dark) 0.26f else 0.95f),
                        MaterialTheme.colorScheme.outlineVariant
                            .copy(alpha = if (dark) 0.34f else 0.60f),
                    ),
                ),
                shape = shape,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary
                                        .copy(alpha = if (dark) 0.22f else 0.16f),
                                    MaterialTheme.colorScheme.secondary
                                        .copy(alpha = if (dark) 0.16f else 0.10f),
                                ),
                            ),
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
                            shape = RoundedCornerShape(16.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(25.dp),
                    )
                }
                Spacer(Modifier.width(13.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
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
            .clip(RoundedCornerShape(DarsYarTokens.controlCornerRadius))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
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
fun DarsYarDialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(DarsYarTokens.dialogCornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
        ),
        tonalElevation = 2.dp,
        shadowElevation = 0.dp,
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
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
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
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}
