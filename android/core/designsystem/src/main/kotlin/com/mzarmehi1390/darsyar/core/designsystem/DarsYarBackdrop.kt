package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Static atmospheric backdrop behind the app shell.
 *
 * Mirrors Flutter's `GlassAmbientBackground`: a diagonal gradient plus three
 * soft colour wells positioned like the Flutter `Positioned` circles. It is
 * painted once behind the content and never samples the backdrop or runs a
 * shader, so it stays cheap on every device.
 */
@Composable
fun DarsYarBackdrop(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val gradient = if (darkTheme) {
        listOf(Color(0xFF101D30), Color(0xFF0A1321), Color(0xFF1A2034))
    } else {
        listOf(Color(0xFFF5F8FD), Color(0xFFE8F0F8), Color(0xFFF0ECF8))
    }
    val accentGlow = DarsYarTokens.accent.copy(alpha = if (darkTheme) 0.22f else 0.16f)
    val blueGlow = (if (darkTheme) Color(0xFF4F8EB8) else Color(0xFF8EBBE8))
        .copy(alpha = if (darkTheme) 0.16f else 0.20f)
    val violetGlow = (if (darkTheme) Color(0xFF6673C8) else Color(0xFFB8A8EE))
        .copy(alpha = if (darkTheme) 0.13f else 0.19f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = gradient,
                        start = Offset(size.width, 0f),
                        end = Offset(0f, size.height),
                    ),
                )
                // Top-right accent well (Flutter: top -150, right -125, 330dp).
                val accentRadius = 330.dp.toPx() / 2f
                val accentCenter = Offset(size.width - 40.dp.toPx(), 15.dp.toPx())
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentGlow, Color.Transparent),
                        center = accentCenter,
                        radius = accentRadius,
                    ),
                    radius = accentRadius,
                    center = accentCenter,
                )
                // Bottom-left blue well (Flutter: bottom -175, left -135, 370dp).
                val blueRadius = 370.dp.toPx() / 2f
                val blueCenter = Offset(50.dp.toPx(), size.height - 10.dp.toPx())
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(blueGlow, Color.Transparent),
                        center = blueCenter,
                        radius = blueRadius,
                    ),
                    radius = blueRadius,
                    center = blueCenter,
                )
                // Mid-left violet well (Flutter: top 250, left -150, 300dp).
                val violetRadius = 300.dp.toPx() / 2f
                val violetCenter = Offset(0f, 400.dp.toPx())
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(violetGlow, Color.Transparent),
                        center = violetCenter,
                        radius = violetRadius,
                    ),
                    radius = violetRadius,
                    center = violetCenter,
                )
            },
    )
}
