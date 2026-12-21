package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Carved glass segmented selector for top-level sections and preferences.
 *
 * The track is a recessed glass well, and the active segment is a raised glass
 * pill that springs under the selection from a white top-start specular to a
 * cool bottom-end shade. Each segment exposes its selected state and
 * accessibility label.
 */
@Composable
fun DarsYarSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    /** Accessibility label per segment; defaults to the visible label. */
    semanticLabels: List<String> = labels,
    /** Test tag per segment, for flows that switch sections directly. */
    tags: List<String> = emptyList(),
    height: Dp = DarsYarTokens.segmentedControlHeight,
    enabled: Boolean = true,
) {
    require(labels.isNotEmpty()) { "A segmented control needs at least one label." }
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(DarsYarTokens.segmentedControlCornerRadius)
    val indicatorShape = RoundedCornerShape(DarsYarTokens.segmentedControlIndicatorRadius)
    val inset = DarsYarTokens.segmentedControlInset
    val activeIndex = selectedIndex.coerceIn(0, labels.lastIndex)
    val interactionSources = remember(labels.size) {
        List(labels.size) { MutableInteractionSource() }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f),
    ) {
        val segmentWidth = (maxWidth - inset * 2) / labels.size
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * activeIndex,
            animationSpec = if (animationsEnabled) {
                DarsYarMotion.selectionSpec()
            } else {
                snap()
            },
            label = "segmented-control-indicator",
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .darsYarClaySurface(
                    shape = shape,
                    containerColor = scheme.surfaceContainerHigh,
                    depth = DarsYarClayDepth.Recessed,
                ),
        ) {
            Box(Modifier.fillMaxSize().padding(inset)) {
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(segmentWidth)
                        .fillMaxHeight()
                        .darsYarClaySurface(
                            shape = indicatorShape,
                            containerColor = scheme.primaryContainer,
                            depth = DarsYarClayDepth.Raised,
                            elevation = 2.dp,
                        ),
                )
                Row(Modifier.fillMaxSize()) {
                    labels.forEachIndexed { index, label ->
                        val selected = index == activeIndex
                        val interactionSource = interactionSources[index]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(
                                    if (index < tags.size) {
                                        Modifier.testTag(tags[index])
                                    } else {
                                        Modifier
                                    },
                                )
                                .semantics {
                                    contentDescription = semanticLabels.getOrElse(index) { label }
                                }
                                .darsYarPressFeedback(interactionSource, pressedScale = 0.96f)
                                .selectable(
                                    selected = selected,
                                    enabled = enabled,
                                    interactionSource = interactionSource,
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { onSelect(index) },
                                )
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) {
                                        FontWeight.ExtraBold
                                    } else {
                                        FontWeight.SemiBold
                                    },
                                ),
                                color = if (selected) {
                                    scheme.onPrimaryContainer
                                } else {
                                    scheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
