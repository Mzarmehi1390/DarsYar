package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * The app's bottom navigation bar.
 *
 * One opaque, full-width bar that owns the gesture area below it: its colour
 * runs edge to edge and down behind the system bar, so page content never shows
 * around or beneath it. Pages get its measured height from
 * [LocalDarsYarPageBottomClearance] and end above it.
 */
@Composable
fun DarsYarBottomBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(
                    horizontal = DarsYarTokens.bottomBarHorizontalPadding,
                    vertical = DarsYarTokens.bottomBarVerticalPadding,
                ),
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.bottomBarItemSpacing),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** One bottom-bar destination: an icon, a label and its selected state. */
@Composable
fun RowScope.DarsYarBottomBarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = DarsYarMotion.springSpec(),
        label = "bottom-bar-item-content",
    )
    val itemBackground by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        } else {
            Color.Transparent
        },
        animationSpec = DarsYarMotion.springSpec(),
        label = "bottom-bar-item-background",
    )
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(DarsYarTokens.bottomBarItemCornerRadius))
            .background(itemBackground)
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(vertical = DarsYarTokens.bottomBarItemVerticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(DarsYarTokens.bottomBarIconSize),
        )
        Text(
            text = label,
            color = contentColor,
            fontSize = DarsYarTokens.bottomBarLabelSize,
            lineHeight = DarsYarTokens.bottomBarLabelLineHeight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
