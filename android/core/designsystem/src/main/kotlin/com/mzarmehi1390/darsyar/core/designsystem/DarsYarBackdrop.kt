package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Static liquid-glass backdrop: a neutral white studio wall with soft, low-alpha
 * cool glass light washed in from the top-start and quiet graphite depth at the
 * bottom-end. It paints two gradients and three radial washes once, with no
 * blur, shader or animation, so every page feels like it sits behind the same
 * frosted glass at almost no GPU cost.
 */
@Composable
fun DarsYarBackdrop(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val background = scheme.background
    val dark = background.luminance() < 0.5f
    val canvas = scheme.surfaceContainerLowest
    val topWash = if (dark) {
        scheme.primary.copy(alpha = 0.20f)
    } else {
        Color.White.copy(alpha = 0.90f)
    }
    val startWash = if (dark) scheme.secondary.copy(alpha = 0.12f) else scheme.primary.copy(alpha = 0.07f)
    val endWash = if (dark) {
        scheme.tertiary.copy(alpha = 0.10f)
    } else {
        scheme.onSurface.copy(alpha = 0.04f)
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(background, canvas, background),
                startY = 0f,
                endY = size.height,
            ),
        )
        val span = maxOf(size.width, size.height)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(topWash, Color.Transparent),
                center = Offset(size.width * 0.78f, size.height * 0.08f),
                radius = span * 0.68f,
            ),
            radius = span * 0.68f,
            center = Offset(size.width * 0.78f, size.height * 0.08f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(startWash, Color.Transparent),
                center = Offset(size.width * 0.12f, size.height * 0.48f),
                radius = span * 0.58f,
            ),
            radius = span * 0.58f,
            center = Offset(size.width * 0.12f, size.height * 0.48f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(endWash, Color.Transparent),
                center = Offset(size.width * 0.72f, size.height * 0.94f),
                radius = span * 0.62f,
            ),
            radius = span * 0.62f,
            center = Offset(size.width * 0.72f, size.height * 0.94f),
        )
    }
}
