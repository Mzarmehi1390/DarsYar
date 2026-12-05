package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Lightweight native content surface used across feature screens. */
@Composable
fun DarsYarSurface(
    modifier: Modifier = Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = DarsYarTokens.cardCornerRadius,
    containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceContainerLow,
    content: @Composable BoxScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        content = { Box(Modifier.fillMaxWidth(), content = content) },
    )
}


/** Large, unboxed page heading following the native One UI content hierarchy. */
@Composable
fun DarsYarPageHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(
            top = DarsYarTokens.tightContentSpacing,
            bottom = DarsYarTokens.smallContentSpacing,
        ),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
