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

/** A static, theme-tinted ambient backdrop that gives translucent cards depth. */
@Composable
fun DarsYarBackdrop(modifier: Modifier = Modifier) {
    val background = androidx.compose.material3.MaterialTheme.colorScheme.background
    val primary = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val secondary = androidx.compose.material3.MaterialTheme.colorScheme.secondary
    val dark = background.luminance() < 0.5f
    val baseBrush = remember(background, dark) {
        Brush.verticalGradient(
            colors = if (dark) {
                listOf(background, Color(0xFF111820))
            } else {
                listOf(Color(0xFFFDFEFF), background)
            },
        )
    }
    val primaryGlow = remember(primary, dark) {
        Brush.radialGradient(
            colors = listOf(primary.copy(alpha = if (dark) 0.16f else 0.10f), Color.Transparent),
        )
    }
    val secondaryGlow = remember(secondary, dark) {
        Brush.radialGradient(
            colors = listOf(secondary.copy(alpha = if (dark) 0.12f else 0.075f), Color.Transparent),
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(baseBrush)
        val radius = size.maxDimension * 0.72f
        val upperRight = Offset(size.width * 0.96f, size.height * 0.12f)
        val lowerLeft = Offset(size.width * 0.04f, size.height * 0.78f)
        drawCircle(primaryGlow, radius = radius, center = upperRight)
        drawCircle(secondaryGlow, radius = radius, center = lowerLeft)
    }
}
