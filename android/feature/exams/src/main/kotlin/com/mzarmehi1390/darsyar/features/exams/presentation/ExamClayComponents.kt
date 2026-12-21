package com.mzarmehi1390.darsyar.features.exams.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarMotion
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.LocalDarsYarAnimationsEnabled
import com.mzarmehi1390.darsyar.core.designsystem.darsYarAnimateContentSize
import com.mzarmehi1390.darsyar.core.designsystem.darsYarClaySurface
import com.mzarmehi1390.darsyar.core.designsystem.darsYarEnterMotion
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPressFeedback

/** Sculpted icon-and-title heading for every exam dialog. */
@Composable
internal fun ExamDialogTitle(
    icon: DarsYarClayIcon,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.tertiaryContainer,
    tint: Color? = null,
    accent: Color? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
    ) {
        DarsYarClayIconWell(
            icon = icon,
            size = 42.dp,
            containerColor = containerColor,
            tint = tint,
            accent = accent,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
            )
            subtitle?.takeIf { it.isNotBlank() }?.let { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Recessed clay pill for compact exam metadata and result counts. */
@Composable
internal fun ExamMetaPill(
    icon: DarsYarClayIcon,
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    maxLines: Int = 2,
) {
    Row(
        modifier = modifier
            .darsYarClaySurface(
                shape = RoundedCornerShape(999.dp),
                containerColor = containerColor,
                depth = DarsYarClayDepth.Recessed,
            )
            .padding(horizontal = 9.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DarsYarClayIcon(
            icon = icon,
            contentDescription = null,
            size = 16.dp,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = maxLines,
        )
    }
}

/** Dense clay choice chip with the same tactile selection spring as the shared chip. */
@Composable
internal fun ExamCompactChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    semanticLabel: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val selectionProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "exam-choice-selection",
    )
    val container = lerp(scheme.surfaceContainerHigh, scheme.primaryContainer, selectionProgress)
    val content = lerp(scheme.onSurfaceVariant, scheme.onPrimaryContainer, selectionProgress)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 36.dp, minHeight = 40.dp)
            .darsYarPressFeedback(interactionSource, pressedScale = 0.94f)
            .darsYarClaySurface(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = container,
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation * selectionProgress,
                interactionSource = interactionSource,
                relief = 0.45f + 0.55f * selectionProgress,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = semanticLabel
            }
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (enabled) content else content.copy(alpha = 0.45f),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Sculpted switch row used for negative marking and other exam toggles. */
@Composable
internal fun ExamSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    semanticDescription: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = DarsYarTokens.compactCardCornerRadius,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayControlElevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.compactCardContentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            DarsYarClayIconWell(
                icon = if (checked) DarsYarClayIcon.Check else DarsYarClayIcon.Flag,
                size = 38.dp,
                containerColor = if (checked) {
                    scheme.primaryContainer
                } else {
                    scheme.surfaceContainerHigh
                },
                tint = if (enabled) null else scheme.onSurfaceVariant.copy(alpha = 0.55f),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) scheme.onSurface else scheme.onSurfaceVariant,
                )
                subtitle?.takeIf { it.isNotBlank() }?.let { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                modifier = Modifier.semantics {
                    semanticDescription?.takeIf { it.isNotBlank() }?.let {
                        contentDescription = it
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = scheme.onPrimary,
                    checkedTrackColor = scheme.primary,
                    checkedBorderColor = scheme.primary,
                    uncheckedThumbColor = scheme.onSurfaceVariant,
                    uncheckedTrackColor = scheme.surfaceContainerHighest,
                    uncheckedBorderColor = scheme.outline,
                ),
            )
        }
    }
}

/** Tactile clay button with a leading 3D icon for saved-card and result actions. */
@Composable
internal fun ExamClayIconActionButton(
    text: String,
    icon: DarsYarClayIcon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = true,
    containerColor: Color? = null,
    contentColor: Color? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val resolvedContainer = containerColor ?: if (primary) scheme.primary else scheme.surfaceContainerHigh
    val resolvedContent = contentColor ?: if (primary) scheme.onPrimary else scheme.onSurface
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget)
            .darsYarPressFeedback(interactionSource)
            .darsYarClaySurface(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = resolvedContainer.copy(alpha = if (enabled) 1f else 0.55f),
                depth = DarsYarClayDepth.Raised,
                elevation = if (primary) {
                    DarsYarTokens.clayCardElevation
                } else {
                    DarsYarTokens.clayControlElevation
                },
                interactionSource = interactionSource,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            DarsYarClayIcon(
                icon = icon,
                contentDescription = null,
                size = 21.dp,
                tint = if (enabled) resolvedContent else resolvedContent.copy(alpha = 0.5f),
                accent = if (primary) scheme.secondary else scheme.primary,
            )
            Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
            Text(
                text = text,
                color = if (enabled) resolvedContent else resolvedContent.copy(alpha = 0.5f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Sculpted empty state with a large dimensional exam glyph. */
@Composable
internal fun ExamEmptyCard(
    message: String,
    modifier: Modifier = Modifier,
    icon: DarsYarClayIcon = DarsYarClayIcon.Exams,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = modifier
            .fillMaxWidth()
            .darsYarEnterMotion(fromOffsetY = 12.dp, fromScale = 0.97f)
            .darsYarAnimateContentSize(),
        cornerRadius = 28.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(32.dp),
                        containerColor = scheme.tertiaryContainer.copy(alpha = 0.72f),
                        depth = DarsYarClayDepth.Recessed,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                DarsYarClayIcon(
                    icon = icon,
                    contentDescription = null,
                    size = 72.dp,
                )
            }
            Text(
                text = message,
                modifier = Modifier.fillMaxWidth(),
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun ExamErrorCard(message: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = modifier.fillMaxWidth().darsYarAnimateContentSize(),
        cornerRadius = DarsYarTokens.compactCardCornerRadius,
        containerColor = scheme.errorContainer,
        depth = DarsYarClayDepth.Raised,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            DarsYarClayIconWell(
                icon = DarsYarClayIcon.Flag,
                size = 38.dp,
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.55f),
                tint = scheme.error,
                accent = scheme.error,
            )
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                color = scheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
