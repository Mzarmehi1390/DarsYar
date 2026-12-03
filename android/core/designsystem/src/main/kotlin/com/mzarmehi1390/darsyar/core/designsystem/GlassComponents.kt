package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.graphics.AmbientGlassSurface
import com.mzarmehi1390.darsyar.core.graphics.GlassMaterialSpec
import com.mzarmehi1390.darsyar.core.graphics.GlassSurfaceRole

/** Reusable glass container; use for grouped content, not every text row. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    role: GlassSurfaceRole = GlassSurfaceRole.CONTROL,
    spec: GlassMaterialSpec = GlassMaterialSpec(cornerRadiusDp = 22f),
    content: @Composable BoxScope.() -> Unit,
) {
    AmbientGlassSurface(
        modifier = modifier,
        role = role,
        spec = spec,
        tintColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
        fallbackColor = MaterialTheme.colorScheme.surfaceContainerLow,
        content = content,
    )
}

/** Primary actions remain opaque; secondary actions use a glass material. */
@Composable
fun GlassActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = true,
) {
    if (primary) {
        Button(
            onClick = onClick,
            modifier = modifier.defaultMinSize(minHeight = 48.dp),
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) { Text(text) }
    } else {
        val interactionSource = remember { MutableInteractionSource() }
        val pressScale by glassPressScale(interactionSource)
        AmbientGlassSurface(
            modifier = modifier
                .graphicsLayer {
                    val enabledAlpha = if (enabled) 1f else 0.48f
                    alpha = enabledAlpha
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .defaultMinSize(minHeight = 48.dp)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                ),
            role = GlassSurfaceRole.CONTROL,
            spec = GlassMaterialSpec(
                tintAlpha = 0.12f,
                refractionStrength = 0.14f,
                specularIntensity = 0.10f,
                cornerRadiusDp = 16f,
            ),
            tintColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f),
            fallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(text, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** Icon-only controls always expose a meaningful accessibility label. */
@Composable
fun GlassIconControl(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale by glassPressScale(interactionSource)
    AmbientGlassSurface(
        modifier = modifier
            .graphicsLayer {
                alpha = if (enabled) 1f else 0.48f
                scaleX = pressScale
                scaleY = pressScale
            }
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { contentDescription = description }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        role = GlassSurfaceRole.CONTROL,
        spec = GlassMaterialSpec(
            tintAlpha = 0.13f,
            refractionStrength = 0.14f,
            specularIntensity = 0.10f,
            cornerRadiusDp = 16f,
        ),
        tintColor = MaterialTheme.colorScheme.surface,
        fallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Box(Modifier.padding(12.dp), contentAlignment = Alignment.Center, content = content)
    }
}

@Composable
private fun glassPressScale(interactionSource: MutableInteractionSource) =
    animateFloatAsState(
        targetValue = if (interactionSource.collectIsPressedAsState().value) 0.97f else 1f,
        label = "glassPressScale",
    )

/** Modal surface material; the dialog scrim remains a separate layer. */
@Composable
fun GlassModalSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    AmbientGlassSurface(
        modifier = modifier,
        role = GlassSurfaceRole.MODAL,
        spec = GlassMaterialSpec(
            tintAlpha = 0.22f,
            refractionStrength = 0.18f,
            specularIntensity = 0.14f,
            cornerRadiusDp = 28f,
        ),
        tintColor = MaterialTheme.colorScheme.surface,
        fallbackColor = MaterialTheme.colorScheme.surfaceContainer,
        content = content,
    )
}
