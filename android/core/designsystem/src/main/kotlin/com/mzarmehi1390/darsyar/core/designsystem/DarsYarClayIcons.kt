package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The original 3D clay icon family for the shell and dashboard.
 *
 * Each icon is a small sculpted object with its own volume, top-start light,
 * bottom-end shade and soft contact shadow, drawn as vector Compose shapes so
 * it scales cleanly at every density without shipping 3D renders or a rendering
 * engine. The family shares one light direction and one material ratio.
 */
enum class DarsYarClayIcon {
    Home,
    Planner,
    Exams,
    Progress,
    Book,
    Settings,
    Edit,
    Delete,
    Check,
    Sparkle,
}

@Composable
fun DarsYarClayIcon(
    icon: DarsYarClayIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    tint: Color? = null,
    accent: Color? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val dark = isDarkClayPalette()
    val base = tint ?: when (icon) {
        DarsYarClayIcon.Planner -> scheme.secondary
        DarsYarClayIcon.Exams -> scheme.tertiary
        DarsYarClayIcon.Progress -> scheme.secondary
        else -> scheme.primary
    }
    val accentColor = accent ?: when (icon) {
        DarsYarClayIcon.Home -> scheme.secondary
        DarsYarClayIcon.Planner -> scheme.primary
        DarsYarClayIcon.Exams -> scheme.secondary
        DarsYarClayIcon.Progress -> scheme.primary
        DarsYarClayIcon.Book -> scheme.secondary
        DarsYarClayIcon.Settings -> scheme.secondary
        DarsYarClayIcon.Edit -> scheme.secondary
        DarsYarClayIcon.Delete -> scheme.secondary
        DarsYarClayIcon.Check -> scheme.secondary
        DarsYarClayIcon.Sparkle -> scheme.tertiary
    }
    val highlight = if (dark) DarsYarTokens.clayHighlightDark else DarsYarTokens.clayHighlightLight
    val shade = if (dark) DarsYarTokens.clayShadeDark else DarsYarTokens.clayShadeLight
    val shadow = if (dark) DarsYarTokens.clayShadowDark else DarsYarTokens.clayShadowLight
    val paper = if (dark) Color(0xFFF2E5D5) else Color(0xFFFFF9F1)
    val describedModifier = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else {
        modifier
    }
    Box(
        modifier = describedModifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawClayIcon(icon, base, accentColor, paper, highlight, shade, shadow)
        }
    }
}

/**
 * A color-coded clay subject book for dashboard task rows. It paints the same
 * dimensional material as the icon family with a subject-specific tint, without
 * changing the stored subject string or inventing a new subject taxonomy.
 */
@Composable
fun DarsYarSubjectVisual(
    subject: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val trimmed = subject.trim()
    val colors = when {
        trimmed.contains("ریاضی") || trimmed.contains("هندسه") || trimmed.contains("حساب") || trimmed.contains("جبر", ignoreCase = true) ->
            DarsYarTokens.subjectMath to Color(0xFFFFD9BD)
        trimmed.contains("علوم") || trimmed.contains("فیزیک") || trimmed.contains("شیمی") || trimmed.contains("زیست") ->
            DarsYarTokens.subjectScience to Color(0xFFC9F0E6)
        trimmed.contains("ادبیات") || trimmed.contains("فارسی") || trimmed.contains("نگارش") || trimmed.contains("عربی") ->
            DarsYarTokens.subjectLiterature to Color(0xFFF0D3E9)
        trimmed.contains("زبان") || trimmed.contains("انگلیسی") || trimmed.contains("زبان") ->
            DarsYarTokens.subjectLanguage to Color(0xFFD3E4FF)
        else -> DarsYarTokens.subjectGeneral to DarsYarTokens.subjectHighlight
    }
    val dark = isDarkClayPalette()
    val scheme = MaterialTheme.colorScheme
    val base = if (dark) colors.second else colors.first
    Box(
        modifier = modifier
            .size(size)
            .darsYarClaySurface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(size * 0.32f),
                containerColor = if (dark) colors.first.copy(alpha = 0.30f) else colors.second,
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation,
            ),
        contentAlignment = Alignment.Center,
    ) {
        DarsYarClayIcon(
            icon = DarsYarClayIcon.Book,
            contentDescription = null,
            size = size * 0.72f,
            tint = base,
            accent = scheme.surface,
        )
    }
}

private fun DrawScope.drawClayIcon(
    icon: DarsYarClayIcon,
    base: Color,
    accent: Color,
    paper: Color,
    highlight: Color,
    shade: Color,
    shadow: Color,
) {
    val u = size.minDimension
    val ox = (size.width - u) / 2f
    val oy = (size.height - u) / 2f
    fun fx(v: Float) = ox + v * u
    fun fy(v: Float) = oy + v * u
    fun fr(v: Float) = v * u
    fun fp(x: Float, y: Float) = Offset(fx(x), fy(y))
    val stroke = fr(0.028f)
    fun ground() {
        drawOval(
            color = shadow.copy(alpha = 0.20f),
            topLeft = Offset(fx(0.18f), fy(0.82f)),
            size = Size(fr(0.64f), fr(0.12f)),
        )
    }
    fun rr(l: Float, t: Float, r: Float, b: Float, radius: Float, color: Color) {
        drawClayRoundRect(fx(l), fy(t), fx(r), fy(b), fr(radius), color, highlight, shade)
    }
    fun circle(cx: Float, cy: Float, radius: Float, color: Color) {
        drawClayCircle(fp(cx, cy), fr(radius), color, highlight, shade)
    }
    fun clay(path: Path, top: Float, bottom: Float, color: Color, width: Float = stroke) {
        drawClayPath(path, fy(top), fy(bottom), color, highlight, shade, width)
    }

    when (icon) {
        DarsYarClayIcon.Home -> {
            ground()
            rr(0.22f, 0.42f, 0.78f, 0.84f, 0.09f, paper)
            rr(0.66f, 0.16f, 0.75f, 0.38f, 0.025f, base)
            val roof = Path().apply {
                moveTo(fx(0.5f), fy(0.10f))
                quadraticBezierTo(fx(0.66f), fy(0.16f), fx(0.88f), fy(0.43f))
                quadraticBezierTo(fx(0.91f), fy(0.48f), fx(0.84f), fy(0.52f))
                lineTo(fx(0.16f), fy(0.52f))
                quadraticBezierTo(fx(0.09f), fy(0.48f), fx(0.12f), fy(0.43f))
                quadraticBezierTo(fx(0.34f), fy(0.16f), fx(0.5f), fy(0.10f))
                close()
            }
            clay(roof, 0.10f, 0.52f, base, stroke)
            circle(0.31f, 0.64f, 0.045f, accent)
            rr(0.42f, 0.59f, 0.58f, 0.84f, 0.07f, accent)
            rr(0.53f, 0.70f, 0.56f, 0.74f, 0.015f, highlight)
        }

        DarsYarClayIcon.Planner -> {
            ground()
            rr(0.14f, 0.24f, 0.86f, 0.86f, 0.13f, paper)
            rr(0.14f, 0.20f, 0.86f, 0.42f, 0.10f, base)
            rr(0.30f, 0.10f, 0.39f, 0.28f, 0.035f, accent)
            rr(0.61f, 0.10f, 0.70f, 0.28f, 0.035f, accent)
            listOf(
                0.30f to 0.55f,
                0.50f to 0.55f,
                0.70f to 0.55f,
                0.30f to 0.72f,
                0.70f to 0.72f,
            ).forEach { (x, y) -> circle(x, y, 0.035f, base.copy(alpha = 0.68f)) }
            rr(0.44f, 0.65f, 0.60f, 0.82f, 0.055f, accent)
        }

        DarsYarClayIcon.Exams -> {
            ground()
            rr(0.22f, 0.08f, 0.78f, 0.78f, 0.11f, accent)
            rr(0.14f, 0.18f, 0.70f, 0.88f, 0.11f, paper)
            rr(0.25f, 0.34f, 0.59f, 0.385f, 0.028f, base)
            rr(0.25f, 0.46f, 0.55f, 0.505f, 0.028f, base)
            rr(0.25f, 0.58f, 0.47f, 0.625f, 0.028f, base)
            circle(0.72f, 0.72f, 0.17f, base)
            val check = Path().apply {
                moveTo(fx(0.635f), fy(0.72f))
                lineTo(fx(0.69f), fy(0.78f))
                lineTo(fx(0.81f), fy(0.64f))
            }
            drawPath(
                check,
                color = paper,
                style = Stroke(width = fr(0.055f), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        DarsYarClayIcon.Progress -> {
            ground()
            rr(0.18f, 0.55f, 0.34f, 0.84f, 0.06f, accent)
            rr(0.42f, 0.40f, 0.58f, 0.84f, 0.06f, accent)
            rr(0.66f, 0.24f, 0.82f, 0.84f, 0.06f, base)
            circle(0.74f, 0.13f, 0.075f, accent)
        }

        DarsYarClayIcon.Book -> {
            ground()
            rr(0.10f, 0.17f, 0.90f, 0.86f, 0.13f, base)
            val left = Path().apply {
                moveTo(fx(0.18f), fy(0.27f))
                quadraticBezierTo(fx(0.33f), fy(0.22f), fx(0.48f), fy(0.25f))
                lineTo(fx(0.48f), fy(0.79f))
                quadraticBezierTo(fx(0.33f), fy(0.76f), fx(0.18f), fy(0.83f))
                close()
            }
            clay(left, 0.22f, 0.83f, paper, fr(0.022f))
            val right = Path().apply {
                moveTo(fx(0.82f), fy(0.27f))
                quadraticBezierTo(fx(0.67f), fy(0.22f), fx(0.52f), fy(0.25f))
                lineTo(fx(0.52f), fy(0.79f))
                quadraticBezierTo(fx(0.67f), fy(0.76f), fx(0.82f), fy(0.83f))
                close()
            }
            clay(right, 0.22f, 0.83f, paper, fr(0.022f))
            rr(0.48f, 0.24f, 0.52f, 0.80f, 0.02f, shade.copy(alpha = 0.48f))
            val ribbon = Path().apply {
                moveTo(fx(0.60f), fy(0.21f))
                lineTo(fx(0.68f), fy(0.21f))
                lineTo(fx(0.68f), fy(0.46f))
                lineTo(fx(0.64f), fy(0.40f))
                lineTo(fx(0.60f), fy(0.46f))
                close()
            }
            clay(ribbon, 0.21f, 0.46f, accent, fr(0.022f))
        }

        DarsYarClayIcon.Settings -> {
            ground()
            for (index in 0 until 8) {
                rotate(degrees = index * 45f, pivot = fp(0.5f, 0.5f)) {
                    drawClayRoundRect(
                        fx(0.435f),
                        fy(0.10f),
                        fx(0.565f),
                        fy(0.31f),
                        fr(0.045f),
                        base,
                        highlight,
                        shade,
                    )
                }
            }
            circle(0.5f, 0.5f, 0.30f, base)
            drawCircle(
                color = shade.copy(alpha = 0.62f),
                radius = fr(0.13f),
                center = fp(0.5f, 0.5f),
            )
            drawCircle(
                color = highlight.copy(alpha = 0.42f),
                radius = fr(0.085f),
                center = fp(0.5f, 0.52f),
                style = Stroke(width = fr(0.03f)),
            )
        }

        DarsYarClayIcon.Edit -> {
            rotate(degrees = -38f, pivot = fp(0.5f, 0.5f)) {
                rr(0.22f, 0.40f, 0.78f, 0.60f, 0.06f, base)
                rr(0.76f, 0.39f, 0.89f, 0.61f, 0.055f, accent)
                val tip = Path().apply {
                    moveTo(fx(0.24f), fy(0.40f))
                    lineTo(fx(0.08f), fy(0.50f))
                    lineTo(fx(0.24f), fy(0.60f))
                    close()
                }
                clay(tip, 0.40f, 0.60f, paper, fr(0.022f))
                val nib = Path().apply {
                    moveTo(fx(0.145f), fy(0.47f))
                    lineTo(fx(0.08f), fy(0.50f))
                    lineTo(fx(0.145f), fy(0.53f))
                    close()
                }
                drawPath(nib, color = shade)
            }
        }

        DarsYarClayIcon.Delete -> {
            rr(0.38f, 0.13f, 0.62f, 0.26f, 0.04f, base)
            rr(0.18f, 0.23f, 0.82f, 0.35f, 0.055f, base)
            val body = Path().apply {
                moveTo(fx(0.27f), fy(0.37f))
                lineTo(fx(0.73f), fy(0.37f))
                lineTo(fx(0.67f), fy(0.82f))
                quadraticBezierTo(fx(0.5f), fy(0.89f), fx(0.33f), fy(0.82f))
                close()
            }
            clay(body, 0.37f, 0.88f, accent, fr(0.028f))
            rr(0.42f, 0.48f, 0.46f, 0.74f, 0.02f, paper.copy(alpha = 0.62f))
            rr(0.54f, 0.48f, 0.58f, 0.74f, 0.02f, paper.copy(alpha = 0.62f))
        }

        DarsYarClayIcon.Check -> {
            circle(0.5f, 0.5f, 0.36f, base)
            val check = Path().apply {
                moveTo(fx(0.32f), fy(0.52f))
                lineTo(fx(0.44f), fy(0.64f))
                lineTo(fx(0.69f), fy(0.37f))
            }
            drawPath(
                check,
                color = paper,
                style = Stroke(width = fr(0.075f), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawPath(
                check,
                color = highlight.copy(alpha = 0.55f),
                style = Stroke(width = fr(0.025f), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        DarsYarClayIcon.Sparkle -> {
            ground()
            val star = Path().apply {
                moveTo(fx(0.46f), fy(0.08f))
                quadraticBezierTo(fx(0.5f), fy(0.38f), fx(0.8f), fy(0.46f))
                quadraticBezierTo(fx(0.5f), fy(0.54f), fx(0.46f), fy(0.86f))
                quadraticBezierTo(fx(0.42f), fy(0.54f), fx(0.12f), fy(0.46f))
                quadraticBezierTo(fx(0.42f), fy(0.38f), fx(0.46f), fy(0.08f))
                close()
            }
            clay(star, 0.08f, 0.86f, base, fr(0.03f))
            circle(0.78f, 0.22f, 0.075f, accent)
            circle(0.20f, 0.70f, 0.045f, accent)
        }
    }
}

private fun DrawScope.drawClayRoundRect(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    radius: Float,
    color: Color,
    highlight: Color,
    shade: Color,
) {
    val width = right - left
    val height = bottom - top
    if (width <= 0f || height <= 0f) return
    val clampedRadius = minOf(radius, width / 2f, height / 2f)
    val corner = CornerRadius(clampedRadius, clampedRadius)
    val topLeft = Offset(left, top)
    val rectSize = Size(width, height)
    drawRoundRect(color = color, topLeft = topLeft, size = rectSize, cornerRadius = corner)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(highlight.copy(alpha = 0.58f), Color.Transparent, shade.copy(alpha = 0.30f)),
            startY = top,
            endY = bottom,
        ),
        topLeft = topLeft,
        size = rectSize,
        cornerRadius = corner,
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(highlight.copy(alpha = 0.72f), Color.Transparent, shade.copy(alpha = 0.36f)),
            startY = top,
            endY = bottom,
        ),
        topLeft = topLeft,
        size = rectSize,
        cornerRadius = corner,
        style = Stroke(width = maxOf(1.1f, minOf(width, height) * 0.05f)),
    )
}

private fun DrawScope.drawClayCircle(
    center: Offset,
    radius: Float,
    color: Color,
    highlight: Color,
    shade: Color,
) {
    if (radius <= 0f) return
    drawCircle(color = color, radius = radius, center = center)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlight.copy(alpha = 0.58f), Color.Transparent, shade.copy(alpha = 0.34f)),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.30f),
            radius = radius * 1.5f,
        ),
        radius = radius,
        center = center,
    )
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(highlight.copy(alpha = 0.72f), Color.Transparent, shade.copy(alpha = 0.38f)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius),
        ),
        radius = radius,
        center = center,
        style = Stroke(width = maxOf(1.1f, radius * 0.10f)),
    )
}

private fun DrawScope.drawClayPath(
    path: Path,
    top: Float,
    bottom: Float,
    color: Color,
    highlight: Color,
    shade: Color,
    strokeWidth: Float,
) {
    drawPath(path, color = color)
    drawPath(
        path,
        brush = Brush.verticalGradient(
            colors = listOf(highlight.copy(alpha = 0.50f), Color.Transparent, shade.copy(alpha = 0.28f)),
            startY = top,
            endY = bottom,
        ),
    )
    drawPath(
        path,
        brush = Brush.verticalGradient(
            colors = listOf(highlight.copy(alpha = 0.72f), Color.Transparent, shade.copy(alpha = 0.36f)),
            startY = top,
            endY = bottom,
        ),
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
