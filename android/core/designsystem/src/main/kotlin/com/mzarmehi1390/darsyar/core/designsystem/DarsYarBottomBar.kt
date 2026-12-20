package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * The app's floating frosted-glass navigation dock.
 *
 * The outer wrapper still fills the full width and reaches the bottom edge so
 * the shell can measure the complete space the navigation area owns above the
 * gesture bar; inside it a translucent glass pill floats with breathing room and
 * three dimensional icon tabs. Pages receive the measured height through
 * [LocalDarsYarPageBottomClearance] and end above the dock.
 */
@Composable
fun DarsYarBottomBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(
                    horizontal = DarsYarTokens.bottomBarHorizontalPadding,
                    vertical = DarsYarTokens.bottomBarVerticalPadding,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .darsYarEnterMotion(fromOffsetY = 24.dp, fromScale = 0.98f)
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(30.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f),
                        depth = DarsYarClayDepth.Floating,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        elevation = DarsYarTokens.clayFloatingElevation,
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.bottomBarItemSpacing),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

/** One dock destination: a dimensional glass icon, its label and selected state. */
@Composable
fun RowScope.DarsYarBottomBarItem(
    label: String,
    icon: DarsYarClayIcon,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val contentColor by animateColorAsState(
        targetValue = if (selected) scheme.primary else scheme.onSurfaceVariant,
        animationSpec = DarsYarMotion.selectionSpec(),
        label = "bottom-bar-item-content",
    )
    val selectionProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "bottom-bar-selection",
    )
    val pressed by interactionSource.collectIsPressedAsState()
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 0.94f,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "bottom-bar-icon-scale",
    )
    val iconTilt by animateFloatAsState(
        targetValue = if (pressed) -5f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.pressSpec() else snap(),
        label = "bottom-bar-icon-tilt",
    )
    val shape = RoundedCornerShape(DarsYarTokens.bottomBarItemCornerRadius)
    Column(
        modifier = Modifier
            .weight(1f)
            .darsYarPressFeedback(interactionSource, pressedScale = 0.96f)
            .darsYarClaySurface(
                shape = shape,
                containerColor = scheme.primaryContainer.copy(alpha = 0.72f * selectionProgress),
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation,
                interactionSource = interactionSource,
                relief = selectionProgress,
            )
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(vertical = DarsYarTokens.bottomBarItemVerticalPadding, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
    ) {
        Box(
            modifier = Modifier
                .size(DarsYarTokens.bottomBarIconSize)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                    rotationZ = iconTilt
                },
            contentAlignment = Alignment.Center,
        ) {
            DarsYarClayIcon(
                icon = icon,
                contentDescription = null,
                size = DarsYarTokens.bottomBarIconSize,
                tint = if (selected) scheme.primary else scheme.onSurfaceVariant,
                accent = if (selected) scheme.secondary else scheme.tertiary,
            )
        }
        Text(
            text = label,
            color = contentColor,
            fontSize = DarsYarTokens.bottomBarLabelSize,
            lineHeight = DarsYarTokens.bottomBarLabelLineHeight,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
