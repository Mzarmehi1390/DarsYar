package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * A static, theme-tinted ambient backdrop tuned for the neo-glass finish: a
 * near-uniform base keeps translucent cards readable, while a soft top-start
 * light wash and two quiet brand glows give the neumorphic surfaces a single
 * believable light source. Only static gradient paints are used.
 */
@Composable
fun DarsYarBackdrop(modifier: Modifier = Modifier) {
    val background = androidx.compose.material3.MaterialTheme.colorScheme.background
    val primary = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val secondary = androidx.compose.material3.MaterialTheme.colorScheme.secondary
    val dark = background.luminance() < 0.5f
    val baseBrush = remember(background, dark) {
        Brush.verticalGradient(
            colors = if (dark) {
                listOf(background, Color(0xFF12161D))
            } else {
                listOf(Color(0xFFFDFEFF), background)
            },
        )
    }
    val lightWash = remember(dark) {
        Brush.linearGradient(
            colors = if (dark) {
                listOf(Color(0xFFB7C3D2).copy(alpha = 0.10f), Color.Transparent)
            } else {
                listOf(Color(0xFFFFFFFF).copy(alpha = 0.85f), Color.Transparent)
            },
        )
    }
    val primaryGlow = remember(primary, dark) {
        Brush.radialGradient(
            colors = listOf(primary.copy(alpha = if (dark) 0.14f else 0.09f), Color.Transparent),
        )
    }
    val secondaryGlow = remember(secondary, dark) {
        Brush.radialGradient(
            colors = listOf(secondary.copy(alpha = if (dark) 0.11f else 0.07f), Color.Transparent),
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(baseBrush)
        // A single diagonal light source, matching the surface edge highlights.
        drawRect(lightWash)
        val radius = size.maxDimension * 0.72f
        val upperRight = Offset(size.width * 0.96f, size.height * 0.12f)
        val lowerLeft = Offset(size.width * 0.04f, size.height * 0.78f)
        drawCircle(primaryGlow, radius = radius, center = upperRight)
        drawCircle(secondaryGlow, radius = radius, center = lowerLeft)
    }
}
