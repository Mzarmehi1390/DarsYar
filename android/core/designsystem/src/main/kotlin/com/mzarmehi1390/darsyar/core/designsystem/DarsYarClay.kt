package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** How a frosted glass panel sits against the neutral canvas. */
enum class DarsYarClayDepth {
    /** A quiet, almost flat panel that still carries a soft white edge. */
    Flat,
    /** A standard raised glass card or control. */
    Raised,
    /** A hero panel that floats higher above the canvas. */
    Floating,
    /** A pressed control: shallower specular and deeper glass shade. */
    Pressed,
    /** A carved well, such as an input, track or segmented-control base. */
    Recessed,
}

@Composable
internal fun isDarkClayPalette(): Boolean =
    MaterialTheme.colorScheme.background.luminance() < 0.5f

/**
 * The tone a surface paints with, flattened to the modal's tone inside a modal
 * so a dialog never shows a second, lighter panel around its content.
 */
@Composable
internal fun resolveSurfaceContainerColor(requested: Color?): Color {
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
 * Liquid Glass material, drawn entirely with Compose gradients and outlines.
 *
 * The light comes from the top-start of the screen (top-right in Persian RTL),
 * so frosted panels catch a crisp white specular there and fall into a subtle
 * cool graphite shade at the bottom-end. Panels stay translucent so the bright
 * neutral backdrop carries through, with a thin bright rim and a clean 3D contact
 * shadow. All drawing is vector based, cached by layout size and theme, and uses
 * no blur, shader or 3D engine.
 */
@Composable
fun Modifier.darsYarClaySurface(
    shape: Shape,
    containerColor: Color? = null,
    depth: DarsYarClayDepth = DarsYarClayDepth.Raised,
    borderColor: Color? = null,
    elevation: Dp = when (depth) {
        DarsYarClayDepth.Floating -> DarsYarTokens.clayFloatingElevation
        DarsYarClayDepth.Raised -> DarsYarTokens.clayCardElevation
        else -> 0.dp
    },
    interactionSource: InteractionSource? = null,
    relief: Float = 1f,
): Modifier {
    val scheme = MaterialTheme.colorScheme
    val dark = isDarkClayPalette()
    val resolvedContainer = resolveSurfaceContainerColor(containerColor)
    val highlight = if (dark) DarsYarTokens.clayHighlightDark else DarsYarTokens.clayHighlightLight
    val shade = if (dark) DarsYarTokens.clayShadeDark else DarsYarTokens.clayShadeLight
    val shadowColor = if (dark) DarsYarTokens.clayShadowDark else DarsYarTokens.clayShadowLight
    val rimColor = borderColor ?: scheme.outlineVariant
    val layoutDirection = LocalLayoutDirection.current
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val fallbackSource = remember { MutableInteractionSource() }
    val pressSource = interactionSource ?: fallbackSource
    val pressed by pressSource.collectIsPressedAsState()
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.pressSpec() else snap(),
        label = "glass-surface-press",
    )
    val press = pressProgress.coerceIn(0f, 1f)
    val reliefValue = relief.coerceIn(0f, 1f)
    val glassAlpha = when (depth) {
        DarsYarClayDepth.Floating -> if (dark) 0.80f else 0.86f
        DarsYarClayDepth.Raised -> if (dark) 0.84f else 0.88f
        DarsYarClayDepth.Flat -> if (dark) 0.80f else 0.84f
        DarsYarClayDepth.Pressed -> if (dark) 0.84f else 0.88f
        DarsYarClayDepth.Recessed -> if (dark) 0.70f else 0.76f
    }
    val frostedContainer = resolvedContainer.copy(
        alpha = minOf(resolvedContainer.alpha, glassAlpha),
    )

    val baseHighlightAlpha = when (depth) {
        DarsYarClayDepth.Floating -> 0.78f
        DarsYarClayDepth.Raised -> 0.62f
        DarsYarClayDepth.Flat -> 0.36f
        DarsYarClayDepth.Pressed -> 0.22f
        DarsYarClayDepth.Recessed -> 0.34f
    }
    val baseShadeAlpha = when (depth) {
        DarsYarClayDepth.Floating -> 0.16f
        DarsYarClayDepth.Raised -> 0.12f
        DarsYarClayDepth.Flat -> 0.07f
        DarsYarClayDepth.Pressed -> 0.14f
        DarsYarClayDepth.Recessed -> 0.18f
    }
    val highlightAlpha = baseHighlightAlpha * reliefValue * (1f - 0.35f * press)
    val shadeAlpha = (baseShadeAlpha * reliefValue * (1f + 0.12f * press)).coerceAtMost(0.42f)
    val shadowAlpha = when (depth) {
        DarsYarClayDepth.Floating -> 0.22f
        DarsYarClayDepth.Raised -> 0.13f
        else -> 0f
    } * reliefValue * (1f - 0.50f * press)
    val shadowElevation = when (depth) {
        DarsYarClayDepth.Recessed, DarsYarClayDepth.Pressed -> 0.dp
        else -> elevation * reliefValue * (1f - 0.65f * press)
    }

    return this
        .then(
            if (shadowElevation > 0.dp) {
                Modifier.shadow(
                    elevation = shadowElevation,
                    shape = shape,
                    clip = false,
                    ambientColor = shadowColor.copy(alpha = shadowAlpha),
                    spotColor = shadowColor.copy(alpha = shadowAlpha),
                )
            } else {
                Modifier
            },
        )
        .clip(shape)
        .then(
            Modifier.darsYarClayDraw(
                shape = shape,
                containerColor = frostedContainer,
                highlight = highlight,
                shade = shade,
                rimColor = rimColor,
                depth = depth,
                highlightAlpha = highlightAlpha,
                shadeAlpha = shadeAlpha,
                relief = reliefValue,
                layoutDirection = layoutDirection,
            ),
        )
}

/** Split into a small composable factory so the draw cache keys on real inputs. */
@Composable
private fun Modifier.darsYarClayDraw(
    shape: Shape,
    containerColor: Color,
    highlight: Color,
    shade: Color,
    rimColor: Color,
    depth: DarsYarClayDepth,
    highlightAlpha: Float,
    shadeAlpha: Float,
    relief: Float,
    layoutDirection: LayoutDirection,
): Modifier {
    val recessed = depth == DarsYarClayDepth.Recessed || depth == DarsYarClayDepth.Pressed
    return this.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val path = when (outline) {
            is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
            is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
            is Outline.Generic -> outline.path
        }
        val rtl = layoutDirection == LayoutDirection.Rtl
        val lightStart = if (rtl) Offset(size.width, 0f) else Offset(0f, 0f)
        val lightEnd = if (rtl) Offset(0f, size.height) else Offset(size.width, size.height)
        val lightBrush = Brush.linearGradient(
            colorStops = arrayOf(
                0f to highlight.copy(alpha = highlightAlpha),
                0.30f to highlight.copy(alpha = highlightAlpha * 0.22f),
                0.58f to Color.Transparent,
                1f to shade.copy(alpha = shadeAlpha),
            ),
            start = if (recessed) lightEnd else lightStart,
            end = if (recessed) lightStart else lightEnd,
        )
        val rimHighlightAlpha = (if (recessed) 0.30f else 0.95f) * relief
        val rimColorAlpha = (if (recessed) 0.56f else 0.62f) * relief
        val rimShadeAlpha = (if (recessed) 0.56f else 0.36f) * relief
        val rimBrush = Brush.linearGradient(
            colorStops = arrayOf(
                0f to highlight.copy(alpha = rimHighlightAlpha),
                0.35f to Color.Transparent,
                0.68f to rimColor.copy(alpha = rimColorAlpha),
                1f to shade.copy(alpha = rimShadeAlpha),
            ),
            start = if (recessed) lightEnd else lightStart,
            end = if (recessed) lightStart else lightEnd,
        )
        val rimWidth = if (recessed) 1.4.dp.toPx() else 1.1.dp.toPx()
        onDrawBehind {
            drawPath(path = path, color = containerColor)
            drawPath(path = path, brush = lightBrush)
            drawPath(path = path, brush = rimBrush, style = Stroke(width = rimWidth))
        }
    }
}

/**
 * Dimensional entrance for dialogs, sheets and floating feedback: the glass
 * slab rises a few dp, settles from a slightly smaller scale and fades in on
 * one short spring. Reduced motion starts settled so the frame appears in its
 * final place.
 */
@Composable
fun Modifier.darsYarEnterMotion(
    fromOffsetY: Dp = 18.dp,
    fromScale: Float = 0.94f,
): Modifier {
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    var entered by remember { mutableStateOf(!animationsEnabled) }
    LaunchedEffect(animationsEnabled) { entered = true }
    val progress by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.enterSpec() else snap(),
        label = "clay-enter-motion",
    )
    return graphicsLayer {
        alpha = progress
        val scale = fromScale + (1f - fromScale) * progress
        scaleX = scale
        scaleY = scale
        translationY = fromOffsetY.toPx() * (1f - progress)
    }
}

/**
 * Press compression for glass controls: a short, weighty spring that pushes the
 * surface slightly down and in while pressed, and respects the reduced-motion
 * switch and Android's animator-duration scale.
 */
@Composable
fun Modifier.darsYarPressFeedback(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.965f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = if (animationsEnabled) DarsYarMotion.pressSpec() else snap(),
        label = "clay-press-scale",
    )
    val sink by animateDpAsState(
        targetValue = if (pressed) 1.2.dp else 0.dp,
        animationSpec = if (animationsEnabled) DarsYarMotion.pressSpec() else snap(),
        label = "clay-press-sink",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
        translationY = sink.toPx()
    }
}

/** Recessed glass progress track with a raised glass fill that springs to value. */
@Composable
fun DarsYarClayProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (animationsEnabled) DarsYarMotion.springSpec() else snap(),
        label = "clay-progress",
    )
    val shape = RoundedCornerShape(height / 2f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .darsYarClaySurface(shape = shape, containerColor = containerColor, depth = DarsYarClayDepth.Recessed),
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .darsYarClaySurface(shape = shape, containerColor = contentColor, depth = DarsYarClayDepth.Raised, elevation = 1.dp),
            )
        }
    }
}

/** Glass text action: compact touch target with a pressed glass pill, no ripple. */
@Composable
fun DarsYarClayTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .darsYarPressFeedback(interactionSource, pressedScale = 0.97f)
            .darsYarClaySurface(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (enabled) 1f else 0.6f),
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation,
                interactionSource = interactionSource,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) contentColor else contentColor.copy(alpha = 0.45f),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

/** Recessed glass input used by task and form dialogs. */
@Composable
fun DarsYarClayTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    placeholder: String? = null,
    suffix: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val placeholderText = placeholder
    val placeholderContent: (@Composable () -> Unit)? = if (placeholderText != null) {
        { Text(placeholderText) }
    } else {
        null
    }
    val suffixText = suffix
    val suffixContent: (@Composable () -> Unit)? = if (suffixText != null) {
        { Text(suffixText) }
    } else {
        null
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        singleLine = singleLine,
        shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
        label = { Text(label) },
        placeholder = placeholderContent,
        suffix = suffixContent,
        leadingIcon = leadingIcon,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.86f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.78f),
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.50f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            disabledBorderColor = MaterialTheme.colorScheme.outlineVariant,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

/** Glass choice chip, ready for exam options and future filters. */
@Composable
fun DarsYarClayChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    semanticLabel: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val selectionProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "clay-chip-selection",
    )
    val container = lerp(scheme.surfaceContainerHigh, scheme.primaryContainer, selectionProgress)
    val content = lerp(scheme.onSurfaceVariant, scheme.onPrimaryContainer, selectionProgress)
    val shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius)
    Box(
        modifier = modifier
            .darsYarPressFeedback(interactionSource, pressedScale = 0.96f)
            .darsYarClaySurface(
                shape = shape,
                containerColor = container,
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation * selectionProgress,
                interactionSource = interactionSource,
                relief = 0.45f + 0.55f * selectionProgress,
            )
            .semantics(mergeDescendants = true) {
                semanticLabel?.takeIf { it.isNotBlank() }?.let { contentDescription = it }
            }
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (enabled) content else content.copy(alpha = 0.45f),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Glass snackbar host: feedback floats as a frosted pill above the dock. */
@Composable
fun DarsYarSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DarsYarTokens.pageHorizontalPadding, vertical = 8.dp)
                .darsYarEnterMotion(fromOffsetY = 12.dp, fromScale = 0.96f)
                .darsYarClaySurface(
                    shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    depth = DarsYarClayDepth.Floating,
                    elevation = DarsYarTokens.clayFloatingElevation,
                )
                .padding(horizontal = 18.dp, vertical = 13.dp),
        ) {
            Text(
                text = data.visuals.message,
                color = MaterialTheme.colorScheme.inverseOnSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

/** Glass bottom sheet shell, used for future form sheets and dialogs. */
@Composable
fun DarsYarBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .darsYarEnterMotion(fromOffsetY = 36.dp, fromScale = 0.98f)
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        depth = DarsYarClayDepth.Floating,
                        elevation = DarsYarTokens.clayFloatingElevation,
                    )
                    .padding(DarsYarTokens.dialogContentPadding),
                content = content,
            )
        }
    }
}
