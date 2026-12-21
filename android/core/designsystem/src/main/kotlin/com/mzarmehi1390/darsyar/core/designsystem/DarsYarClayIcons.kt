package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The app's 3D Liquid Glass icon family for subjects and feature areas.
 *
 * Each icon is a small dimensional glass object built from translucent
 * facets, a white prism highlight from the top-start light, a bright rim and
 * a neutral cool contact shadow. Everything is drawn as vector Compose shapes
 * so it scales cleanly at every density without shipping 3D renders or a
 * rendering engine, and every glyph shares one glass material and one light
 * direction.
 */
enum class DarsYarClayIcon {
    Home,
    Planner,
    Exams,
    Progress,
    Insights,
    Book,
    Settings,
    Search,
    Export,
    Edit,
    Delete,
    Check,
    Sparkle,
    SubjectMath,
    SubjectScience,
    SubjectPhysics,
    SubjectChemistry,
    SubjectBiology,
    SubjectLiterature,
    SubjectLanguage,
    SubjectGeneral,
    Tasks,
    StudySession,
    FocusTimer,
    Break,
    Flashcards,
    Reminder,
    Calculator,
    Backup,
    Restore,
    Storage,
    Key,
    Flag,
    Review,
    Retake,
    Cross,
    Minus,
}

/**
 * Shared 3D Liquid Glass material for every icon in the family.
 *
 * Every glyph is built from the same translucent glass body, white prism
 * highlight and neutral cool contact shadow, so the whole family reads as one
 * lens material at any size. Alphas tune how much of the canvas shows through
 * the glass in each theme, and the ratios scale shadows and rims from each
 * shape's short edge so a 16dp inline glyph and a 92dp welcome glyph share
 * the same top-start light (top-right in Persian RTL).
 */
object DarsYarGlassIconMaterial {
    /** Glass body opacity in the light theme: translucent yet readable. */
    const val LIGHT_BODY_ALPHA = 0.86f
    /** Glass body opacity in the dark theme: keeps colour visible on graphite. */
    const val DARK_BODY_ALPHA = 0.84f
    /** White prism highlight along the top-start facet of every shape. */
    const val PRISM_HIGHLIGHT_ALPHA = 0.82f
    /** Soft white prism band that crosses the glass face diagonally. */
    const val FACET_HIGHLIGHT_ALPHA = 0.42f
    /** Neutral cool shade inside the bottom-end facet. */
    const val FACET_SHADE_ALPHA = 0.34f
    /** White rim light along the top-start edge. */
    const val RIM_HIGHLIGHT_ALPHA = 0.96f
    /** Neutral cool rim shade along the bottom-end edge. */
    const val RIM_SHADE_ALPHA = 0.52f
    /** Neutral cool contact shadow under every glass shape in the light theme. */
    const val LIGHT_SHADOW_ALPHA = 0.22f
    /** Neutral cool contact shadow under every glass shape in the dark theme. */
    const val DARK_SHADOW_ALPHA = 0.36f
    /** How far the contact shadow drops, as a ratio of the shape's short edge. */
    const val SHADOW_DROP_RATIO = 0.055f
    /** Rim thickness as a ratio of the shape's short edge. */
    const val RIM_WIDTH_RATIO = 0.06f
    /** Smallest rim in pixels so 16dp glyphs keep a bright glass edge. */
    const val MIN_RIM_WIDTH_PX = 1.1f
    /** Every icon is drawn from at least this many translucent facets. */
    const val MIN_FACET_COUNT = 2

    fun bodyAlpha(dark: Boolean): Float = if (dark) DARK_BODY_ALPHA else LIGHT_BODY_ALPHA

    fun shadowAlpha(dark: Boolean): Float = if (dark) DARK_SHADOW_ALPHA else LIGHT_SHADOW_ALPHA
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
    val base = tint ?: glassIconTint(icon, scheme)
    val accentColor = accent ?: glassIconAccent(icon, scheme)
    val highlight = if (dark) DarsYarTokens.clayHighlightDark else DarsYarTokens.clayHighlightLight
    val shade = if (dark) DarsYarTokens.clayShadeDark else DarsYarTokens.clayShadeLight
    val shadow = if (dark) DarsYarTokens.clayShadowDark else DarsYarTokens.clayShadowLight
    val paper = if (dark) Color(0xFFE8F1FF) else Color(0xFFF7FAFF)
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
            drawGlassIcon(
                icon = icon,
                base = base,
                accent = accentColor,
                paper = paper,
                ink = DarsYarGlassInk(
                    dark = dark,
                    highlight = highlight,
                    shade = shade,
                    shadow = shadow,
                ),
            )
        }
    }
}

/**
 * Default glass tint for an icon in the active theme.
 *
 * Feature glyphs draw their main glass body from the theme scheme so actions
 * stay readable in light and dark themes. Subject glyphs use the cool subject
 * colors on light and their soft glass tint on dark, matching the subject
 * visual tile.
 */
internal fun glassIconTint(icon: DarsYarClayIcon, scheme: ColorScheme): Color {
    val dark = scheme.background.luminance() < 0.5f
    return when (icon) {
        DarsYarClayIcon.Planner -> scheme.secondary
        DarsYarClayIcon.Exams -> scheme.tertiary
        DarsYarClayIcon.Progress -> scheme.secondary
        DarsYarClayIcon.SubjectMath -> if (dark) DarsYarTokens.subjectMathSoft else DarsYarTokens.subjectMath
        DarsYarClayIcon.SubjectScience -> if (dark) DarsYarTokens.subjectScienceSoft else DarsYarTokens.subjectScience
        DarsYarClayIcon.SubjectPhysics -> if (dark) DarsYarTokens.subjectPhysicsSoft else DarsYarTokens.subjectPhysics
        DarsYarClayIcon.SubjectChemistry -> if (dark) DarsYarTokens.subjectChemistrySoft else DarsYarTokens.subjectChemistry
        DarsYarClayIcon.SubjectBiology -> if (dark) DarsYarTokens.subjectBiologySoft else DarsYarTokens.subjectBiology
        DarsYarClayIcon.SubjectLiterature -> if (dark) DarsYarTokens.subjectLiteratureSoft else DarsYarTokens.subjectLiterature
        DarsYarClayIcon.SubjectLanguage -> if (dark) DarsYarTokens.subjectLanguageSoft else DarsYarTokens.subjectLanguage
        DarsYarClayIcon.SubjectGeneral -> if (dark) DarsYarTokens.subjectGeneralSoft else DarsYarTokens.subjectGeneral
        DarsYarClayIcon.StudySession -> scheme.secondary
        DarsYarClayIcon.FocusTimer -> scheme.secondary
        DarsYarClayIcon.Break -> scheme.tertiary
        DarsYarClayIcon.Flashcards -> scheme.tertiary
        DarsYarClayIcon.Calculator -> scheme.tertiary
        DarsYarClayIcon.Backup -> scheme.secondary
        DarsYarClayIcon.Restore -> scheme.primary
        DarsYarClayIcon.Storage -> scheme.secondary
        DarsYarClayIcon.Key -> scheme.tertiary
        DarsYarClayIcon.Flag -> scheme.primary
        DarsYarClayIcon.Review -> scheme.primary
        DarsYarClayIcon.Retake -> scheme.secondary
        DarsYarClayIcon.Cross -> scheme.error
        DarsYarClayIcon.Minus -> scheme.onSurfaceVariant
        else -> scheme.primary
    }
}

/**
 * Default glass accent for an icon's inner facets and glints.
 *
 * Accents use the theme scheme's companion color so the inner prism stays in
 * contrast with the main glass body in both themes. Subject glyphs fall back
 * to the calm cyan companion on dark, like the subject visual tile.
 */
internal fun glassIconAccent(icon: DarsYarClayIcon, scheme: ColorScheme): Color {
    val dark = scheme.background.luminance() < 0.5f
    return when (icon) {
        DarsYarClayIcon.Home -> scheme.secondary
        DarsYarClayIcon.Planner -> scheme.primary
        DarsYarClayIcon.Exams -> scheme.secondary
        DarsYarClayIcon.Progress -> scheme.primary
        DarsYarClayIcon.Insights -> scheme.secondary
        DarsYarClayIcon.Book -> scheme.secondary
        DarsYarClayIcon.Settings -> scheme.secondary
        DarsYarClayIcon.Search -> scheme.secondary
        DarsYarClayIcon.Export -> scheme.secondary
        DarsYarClayIcon.Edit -> scheme.secondary
        DarsYarClayIcon.Delete -> scheme.secondary
        DarsYarClayIcon.Check -> scheme.secondary
        DarsYarClayIcon.Sparkle -> scheme.tertiary
        DarsYarClayIcon.SubjectMath -> if (dark) scheme.secondary else DarsYarTokens.subjectMathAccent
        DarsYarClayIcon.SubjectScience -> if (dark) scheme.secondary else DarsYarTokens.subjectScienceAccent
        DarsYarClayIcon.SubjectPhysics -> if (dark) scheme.secondary else DarsYarTokens.subjectPhysicsAccent
        DarsYarClayIcon.SubjectChemistry -> if (dark) scheme.secondary else DarsYarTokens.subjectChemistryAccent
        DarsYarClayIcon.SubjectBiology -> if (dark) scheme.secondary else DarsYarTokens.subjectBiologyAccent
        DarsYarClayIcon.SubjectLiterature -> if (dark) scheme.secondary else DarsYarTokens.subjectLiteratureAccent
        DarsYarClayIcon.SubjectLanguage -> if (dark) scheme.secondary else DarsYarTokens.subjectLanguageAccent
        DarsYarClayIcon.SubjectGeneral -> if (dark) scheme.secondary else DarsYarTokens.subjectGeneralAccent
        DarsYarClayIcon.Tasks -> scheme.secondary
        DarsYarClayIcon.StudySession -> scheme.primary
        DarsYarClayIcon.FocusTimer -> scheme.primary
        DarsYarClayIcon.Break -> scheme.primary
        DarsYarClayIcon.Flashcards -> scheme.primary
        DarsYarClayIcon.Reminder -> scheme.secondary
        DarsYarClayIcon.Calculator -> scheme.secondary
        DarsYarClayIcon.Backup -> scheme.primary
        DarsYarClayIcon.Restore -> scheme.secondary
        DarsYarClayIcon.Storage -> scheme.primary
        DarsYarClayIcon.Key -> scheme.secondary
        DarsYarClayIcon.Flag -> scheme.secondary
        DarsYarClayIcon.Review -> scheme.secondary
        DarsYarClayIcon.Retake -> scheme.primary
        DarsYarClayIcon.Cross -> scheme.error
        DarsYarClayIcon.Minus -> scheme.onSurfaceVariant
    }
}

/**
 * Translucent tile that frames one 3D glass icon consistently in headers,
 * cards and icon wells across the app.
 */
@Composable
fun DarsYarClayIconWell(
    icon: DarsYarClayIcon,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
    tint: Color? = null,
    accent: Color? = null,
    contentDescription: String? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .darsYarClaySurface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(size * 0.32f),
                containerColor = containerColor,
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation,
            ),
        contentAlignment = Alignment.Center,
    ) {
        DarsYarClayIcon(
            icon = icon,
            contentDescription = contentDescription,
            size = size * 0.72f,
            tint = tint,
            accent = accent,
        )
    }
}

/**
 * A color-coded glass subject visual for task rows, session cards and exam
 * context. It resolves the existing subject string through
 * [DarsYarSubjectResolver] without changing the stored value, and uses the
 * general-study glyph as the clear fallback for arbitrary subjects.
 */
@Composable
fun DarsYarSubjectVisual(
    subject: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    art: DarsYarSubjectArt = DarsYarSubjectResolver.resolve(subject),
) {
    val dark = isDarkClayPalette()
    val scheme = MaterialTheme.colorScheme
    val base = if (dark) art.soft else art.strong
    val accent = if (dark) scheme.secondary else art.accent
    Box(
        modifier = modifier
            .size(size)
            .darsYarClaySurface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(size * 0.32f),
                containerColor = if (dark) art.strong.copy(alpha = 0.30f) else art.soft,
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation,
            ),
        contentAlignment = Alignment.Center,
    ) {
        DarsYarClayIcon(
            icon = art.icon,
            contentDescription = null,
            size = size * 0.76f,
            tint = base,
            accent = accent,
        )
    }
}

/** Resolved light, shade and shadow colors for one icon pass. */
private data class DarsYarGlassInk(
    val dark: Boolean,
    val highlight: Color,
    val shade: Color,
    val shadow: Color,
)

private fun DrawScope.drawGlassIcon(
    icon: DarsYarClayIcon,
    base: Color,
    accent: Color,
    paper: Color,
    ink: DarsYarGlassInk,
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
            color = ink.shadow.copy(alpha = DarsYarGlassIconMaterial.shadowAlpha(ink.dark) * 0.9f),
            topLeft = Offset(fx(0.16f), fy(0.82f)),
            size = Size(fr(0.68f), fr(0.12f)),
        )
    }
    fun rr(l: Float, t: Float, r: Float, b: Float, radius: Float, color: Color) {
        paintGlassRoundRect(fx(l), fy(t), fx(r), fy(b), fr(radius), color, ink)
    }
    fun circle(cx: Float, cy: Float, radius: Float, color: Color) {
        paintGlassCircle(fp(cx, cy), fr(radius), color, ink)
    }
    fun clay(path: Path, color: Color, width: Float = stroke) {
        val bounds = path.getBounds()
        paintGlassOutline(
            outline = path,
            bounds = bounds,
            color = color,
            ink = ink,
            rimWidth = maxOf(width, DarsYarGlassIconMaterial.MIN_RIM_WIDTH_PX),
            drop = minOf(bounds.width, bounds.height) * DarsYarGlassIconMaterial.SHADOW_DROP_RATIO,
        )
    }
    fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, width: Float) {
        paintGlassLine(fp(x1, y1), fp(x2, y2), color, width, ink)
    }
    fun ovalStroke(l: Float, t: Float, r: Float, b: Float, color: Color, width: Float) {
        paintGlassOvalStroke(fx(l), fy(t), fx(r), fy(b), color, width, ink)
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
            clay(roof, base, stroke)
            circle(0.31f, 0.64f, 0.045f, accent)
            rr(0.42f, 0.59f, 0.58f, 0.84f, 0.07f, accent)
            rr(0.53f, 0.70f, 0.56f, 0.74f, 0.015f, ink.highlight)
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
            line(0.635f, 0.72f, 0.69f, 0.78f, paper, fr(0.055f))
            line(0.69f, 0.78f, 0.81f, 0.64f, paper, fr(0.055f))
        }

        DarsYarClayIcon.Progress -> {
            ground()
            rr(0.18f, 0.55f, 0.34f, 0.84f, 0.06f, accent)
            rr(0.42f, 0.40f, 0.58f, 0.84f, 0.06f, accent)
            rr(0.66f, 0.24f, 0.82f, 0.84f, 0.06f, base)
            circle(0.74f, 0.13f, 0.075f, accent)
        }

        DarsYarClayIcon.Insights -> {
            ground()
            rr(0.18f, 0.58f, 0.32f, 0.86f, 0.055f, base)
            rr(0.40f, 0.46f, 0.54f, 0.86f, 0.055f, accent)
            rr(0.62f, 0.34f, 0.76f, 0.86f, 0.055f, base)
            line(0.24f, 0.44f, 0.65f, 0.20f, accent, fr(0.055f))
            val arrowHead = Path().apply {
                moveTo(fx(0.80f), fy(0.10f))
                lineTo(fx(0.63f), fy(0.09f))
                lineTo(fx(0.70f), fy(0.25f))
                close()
            }
            clay(arrowHead, accent, fr(0.025f))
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
            clay(left, paper, fr(0.022f))
            val right = Path().apply {
                moveTo(fx(0.82f), fy(0.27f))
                quadraticBezierTo(fx(0.67f), fy(0.22f), fx(0.52f), fy(0.25f))
                lineTo(fx(0.52f), fy(0.79f))
                quadraticBezierTo(fx(0.67f), fy(0.76f), fx(0.82f), fy(0.83f))
                close()
            }
            clay(right, paper, fr(0.022f))
            rr(0.48f, 0.24f, 0.52f, 0.80f, 0.02f, ink.shade.copy(alpha = 0.48f))
            val ribbon = Path().apply {
                moveTo(fx(0.60f), fy(0.21f))
                lineTo(fx(0.68f), fy(0.21f))
                lineTo(fx(0.68f), fy(0.46f))
                lineTo(fx(0.64f), fy(0.40f))
                lineTo(fx(0.60f), fy(0.46f))
                close()
            }
            clay(ribbon, accent, fr(0.022f))
        }

        DarsYarClayIcon.Settings -> {
            ground()
            for (index in 0 until 8) {
                rotate(degrees = index * 45f, pivot = fp(0.5f, 0.5f)) {
                    paintGlassRoundRect(
                        fx(0.435f),
                        fy(0.10f),
                        fx(0.565f),
                        fy(0.31f),
                        fr(0.045f),
                        base,
                        ink,
                    )
                }
            }
            circle(0.5f, 0.5f, 0.30f, base)
            drawCircle(
                color = ink.shade.copy(alpha = 0.50f),
                radius = fr(0.13f),
                center = fp(0.5f, 0.5f),
            )
            drawCircle(
                color = ink.highlight.copy(alpha = 0.55f),
                radius = fr(0.085f),
                center = fp(0.5f, 0.52f),
                style = Stroke(width = fr(0.03f)),
            )
        }

        DarsYarClayIcon.Search -> {
            ground()
            line(0.56f, 0.56f, 0.86f, 0.86f, ink.shade.copy(alpha = 0.55f), fr(0.15f))
            line(0.56f, 0.56f, 0.86f, 0.86f, base, fr(0.105f))
            line(0.59f, 0.59f, 0.83f, 0.83f, ink.highlight.copy(alpha = 0.42f), fr(0.035f))
            circle(0.42f, 0.42f, 0.32f, base)
            circle(0.42f, 0.42f, 0.215f, paper)
            drawArc(
                color = ink.highlight.copy(alpha = 0.88f),
                startAngle = 195f,
                sweepAngle = 65f,
                useCenter = false,
                topLeft = fp(0.28f, 0.28f),
                size = Size(fr(0.28f), fr(0.28f)),
                style = Stroke(width = fr(0.045f), cap = StrokeCap.Round),
            )
            circle(0.51f, 0.33f, 0.025f, accent.copy(alpha = 0.78f))
        }

        DarsYarClayIcon.Export -> {
            ground()
            rr(0.14f, 0.22f, 0.86f, 0.88f, 0.12f, paper)
            rr(0.14f, 0.18f, 0.86f, 0.42f, 0.10f, base)
            rr(0.30f, 0.08f, 0.39f, 0.26f, 0.035f, accent)
            rr(0.61f, 0.08f, 0.70f, 0.26f, 0.035f, accent)
            rr(0.26f, 0.52f, 0.44f, 0.56f, 0.018f, base.copy(alpha = 0.58f))
            rr(0.26f, 0.64f, 0.38f, 0.68f, 0.018f, base.copy(alpha = 0.58f))
            line(0.64f, 0.50f, 0.64f, 0.75f, accent, fr(0.055f))
            val arrowHead = Path().apply {
                moveTo(fx(0.51f), fy(0.68f))
                lineTo(fx(0.64f), fy(0.80f))
                lineTo(fx(0.77f), fy(0.68f))
                close()
            }
            clay(arrowHead, accent, fr(0.025f))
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
                clay(tip, paper, fr(0.022f))
                val nib = Path().apply {
                    moveTo(fx(0.145f), fy(0.47f))
                    lineTo(fx(0.08f), fy(0.50f))
                    lineTo(fx(0.145f), fy(0.53f))
                    close()
                }
                drawPath(nib, color = ink.shade)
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
            clay(body, accent, fr(0.028f))
            rr(0.42f, 0.48f, 0.46f, 0.74f, 0.02f, paper.copy(alpha = 0.62f))
            rr(0.54f, 0.48f, 0.58f, 0.74f, 0.02f, paper.copy(alpha = 0.62f))
        }

        DarsYarClayIcon.Check -> {
            circle(0.5f, 0.5f, 0.36f, base)
            line(0.32f, 0.52f, 0.44f, 0.64f, paper, fr(0.075f))
            line(0.44f, 0.64f, 0.69f, 0.37f, paper, fr(0.075f))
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
            clay(star, base, fr(0.03f))
            circle(0.78f, 0.22f, 0.075f, accent)
            circle(0.20f, 0.70f, 0.045f, accent)
        }

        DarsYarClayIcon.SubjectMath -> {
            ground()
            rr(0.12f, 0.16f, 0.88f, 0.84f, 0.11f, base)
            rr(0.20f, 0.24f, 0.80f, 0.76f, 0.07f, paper)
            listOf(0.36f, 0.50f, 0.64f).forEach { x ->
                line(x, 0.28f, x, 0.72f, ink.shade.copy(alpha = 0.52f), fr(0.024f))
            }
            listOf(
                0.36f to 0.38f,
                0.50f to 0.38f,
                0.64f to 0.53f,
                0.36f to 0.53f,
                0.50f to 0.67f,
                0.64f to 0.67f,
            ).forEach { (x, y) -> circle(x, y, 0.055f, accent) }
        }

        DarsYarClayIcon.SubjectScience -> {
            ground()
            ovalStroke(0.10f, 0.34f, 0.90f, 0.66f, accent, fr(0.045f))
            rotate(degrees = 60f, pivot = fp(0.5f, 0.5f)) {
                ovalStroke(0.10f, 0.34f, 0.90f, 0.66f, accent, fr(0.045f))
            }
            rotate(degrees = -60f, pivot = fp(0.5f, 0.5f)) {
                ovalStroke(0.10f, 0.34f, 0.90f, 0.66f, accent, fr(0.045f))
            }
            circle(0.5f, 0.5f, 0.115f, base)
            circle(0.82f, 0.5f, 0.04f, accent)
            circle(0.30f, 0.27f, 0.035f, base)
        }

        DarsYarClayIcon.SubjectPhysics -> {
            ground()
            val magnet = Path().apply {
                moveTo(fx(0.25f), fy(0.20f))
                lineTo(fx(0.25f), fy(0.54f))
                quadraticBezierTo(fx(0.25f), fy(0.86f), fx(0.5f), fy(0.86f))
                quadraticBezierTo(fx(0.75f), fy(0.86f), fx(0.75f), fy(0.54f))
                lineTo(fx(0.75f), fy(0.20f))
                lineTo(fx(0.60f), fy(0.20f))
                lineTo(fx(0.60f), fy(0.54f))
                quadraticBezierTo(fx(0.60f), fy(0.70f), fx(0.5f), fy(0.70f))
                quadraticBezierTo(fx(0.40f), fy(0.70f), fx(0.40f), fy(0.54f))
                lineTo(fx(0.40f), fy(0.20f))
                close()
            }
            clay(magnet, base, fr(0.03f))
            rr(0.25f, 0.13f, 0.40f, 0.28f, 0.035f, accent)
            rr(0.60f, 0.13f, 0.75f, 0.28f, 0.035f, accent)
        }

        DarsYarClayIcon.SubjectChemistry -> {
            ground()
            rr(0.42f, 0.10f, 0.58f, 0.40f, 0.03f, paper)
            rr(0.38f, 0.07f, 0.62f, 0.16f, 0.03f, base)
            val flask = Path().apply {
                moveTo(fx(0.42f), fy(0.36f))
                lineTo(fx(0.20f), fy(0.76f))
                quadraticBezierTo(fx(0.15f), fy(0.86f), fx(0.28f), fy(0.88f))
                lineTo(fx(0.72f), fy(0.88f))
                quadraticBezierTo(fx(0.85f), fy(0.86f), fx(0.80f), fy(0.76f))
                lineTo(fx(0.58f), fy(0.36f))
                close()
            }
            clay(flask, paper, fr(0.028f))
            val liquid = Path().apply {
                moveTo(fx(0.31f), fy(0.64f))
                lineTo(fx(0.69f), fy(0.64f))
                lineTo(fx(0.77f), fy(0.79f))
                quadraticBezierTo(fx(0.79f), fy(0.84f), fx(0.72f), fy(0.84f))
                lineTo(fx(0.28f), fy(0.84f))
                quadraticBezierTo(fx(0.21f), fy(0.84f), fx(0.23f), fy(0.79f))
                close()
            }
            clay(liquid, accent, fr(0.022f))
            circle(0.42f, 0.73f, 0.028f, paper.copy(alpha = 0.85f))
            circle(0.56f, 0.78f, 0.022f, paper.copy(alpha = 0.85f))
        }

        DarsYarClayIcon.SubjectBiology -> {
            ground()
            val leaf = Path().apply {
                moveTo(fx(0.5f), fy(0.86f))
                quadraticBezierTo(fx(0.12f), fy(0.68f), fx(0.22f), fy(0.32f))
                quadraticBezierTo(fx(0.32f), fy(0.12f), fx(0.5f), fy(0.10f))
                quadraticBezierTo(fx(0.68f), fy(0.12f), fx(0.78f), fy(0.32f))
                quadraticBezierTo(fx(0.88f), fy(0.68f), fx(0.5f), fy(0.86f))
                close()
            }
            clay(leaf, base, fr(0.03f))
            line(0.5f, 0.82f, 0.5f, 0.23f, accent, fr(0.03f))
            line(0.5f, 0.60f, 0.30f, 0.48f, accent, fr(0.022f))
            line(0.5f, 0.48f, 0.70f, 0.36f, accent, fr(0.022f))
            line(0.5f, 0.86f, 0.5f, 0.94f, base, fr(0.035f))
        }

        DarsYarClayIcon.SubjectLiterature -> {
            ground()
            val feather = Path().apply {
                moveTo(fx(0.26f), fy(0.84f))
                quadraticBezierTo(fx(0.30f), fy(0.54f), fx(0.46f), fy(0.34f))
                quadraticBezierTo(fx(0.62f), fy(0.14f), fx(0.82f), fy(0.12f))
                quadraticBezierTo(fx(0.88f), fy(0.24f), fx(0.80f), fy(0.42f))
                quadraticBezierTo(fx(0.72f), fy(0.62f), fx(0.52f), fy(0.72f))
                quadraticBezierTo(fx(0.38f), fy(0.80f), fx(0.26f), fy(0.84f))
                close()
            }
            clay(feather, base, fr(0.03f))
            line(0.30f, 0.80f, 0.76f, 0.20f, paper, fr(0.025f))
            val drop = Path().apply {
                moveTo(fx(0.76f), fy(0.60f))
                quadraticBezierTo(fx(0.88f), fy(0.74f), fx(0.76f), fy(0.84f))
                quadraticBezierTo(fx(0.64f), fy(0.74f), fx(0.76f), fy(0.60f))
                close()
            }
            clay(drop, accent, fr(0.02f))
        }

        DarsYarClayIcon.SubjectLanguage -> {
            ground()
            val tail = Path().apply {
                moveTo(fx(0.28f), fy(0.68f))
                lineTo(fx(0.22f), fy(0.90f))
                lineTo(fx(0.46f), fy(0.72f))
                close()
            }
            clay(tail, base, fr(0.03f))
            rr(0.14f, 0.16f, 0.86f, 0.70f, 0.16f, base)
            circle(0.34f, 0.43f, 0.055f, accent)
            circle(0.50f, 0.43f, 0.055f, accent)
            circle(0.66f, 0.43f, 0.055f, accent)
        }

        DarsYarClayIcon.SubjectGeneral -> {
            ground()
            rr(0.30f, 0.46f, 0.70f, 0.68f, 0.07f, accent)
            val top = Path().apply {
                moveTo(fx(0.5f), fy(0.16f))
                lineTo(fx(0.90f), fy(0.36f))
                lineTo(fx(0.5f), fy(0.56f))
                lineTo(fx(0.10f), fy(0.36f))
                close()
            }
            clay(top, base, fr(0.03f))
            circle(0.5f, 0.35f, 0.035f, accent)
            line(0.84f, 0.38f, 0.84f, 0.62f, base, fr(0.035f))
            circle(0.84f, 0.66f, 0.055f, accent)
        }

        DarsYarClayIcon.Tasks -> {
            ground()
            rr(0.20f, 0.16f, 0.80f, 0.86f, 0.10f, base)
            rr(0.27f, 0.26f, 0.73f, 0.80f, 0.06f, paper)
            rr(0.38f, 0.08f, 0.62f, 0.22f, 0.05f, accent)
            listOf(0.38f, 0.53f, 0.68f).forEach { y ->
                rr(0.32f, y - 0.045f, 0.41f, y + 0.045f, 0.02f, accent)
                rr(0.47f, y - 0.02f, 0.67f, y + 0.02f, 0.02f, base)
                line(0.335f, y, 0.355f, y + 0.022f, paper, fr(0.018f))
                line(0.355f, y + 0.022f, 0.395f, y - 0.025f, paper, fr(0.018f))
            }
        }

        DarsYarClayIcon.StudySession -> {
            ground()
            rr(0.28f, 0.78f, 0.72f, 0.88f, 0.05f, base)
            line(0.5f, 0.80f, 0.5f, 0.52f, base, fr(0.07f))
            line(0.5f, 0.52f, 0.64f, 0.38f, base, fr(0.07f))
            val shadePath = Path().apply {
                moveTo(fx(0.58f), fy(0.30f))
                lineTo(fx(0.88f), fy(0.18f))
                quadraticBezierTo(fx(0.94f), fy(0.32f), fx(0.84f), fy(0.42f))
                lineTo(fx(0.62f), fy(0.46f))
                close()
            }
            clay(shadePath, accent, fr(0.03f))
            circle(0.72f, 0.58f, 0.055f, paper.copy(alpha = 0.9f))
        }

        DarsYarClayIcon.FocusTimer -> {
            ground()
            rr(0.44f, 0.05f, 0.56f, 0.16f, 0.04f, accent)
            rr(0.77f, 0.23f, 0.89f, 0.33f, 0.04f, accent)
            circle(0.5f, 0.55f, 0.34f, base)
            circle(0.5f, 0.55f, 0.24f, paper)
            line(0.5f, 0.55f, 0.5f, 0.33f, ink.shade.copy(alpha = 0.8f), fr(0.04f))
            line(0.5f, 0.55f, 0.65f, 0.62f, accent, fr(0.04f))
            circle(0.5f, 0.55f, 0.045f, accent)
        }

        DarsYarClayIcon.Break -> {
            ground()
            rr(0.14f, 0.76f, 0.84f, 0.86f, 0.05f, base)
            val cup = Path().apply {
                moveTo(fx(0.24f), fy(0.38f))
                lineTo(fx(0.68f), fy(0.38f))
                quadraticBezierTo(fx(0.68f), fy(0.66f), fx(0.56f), fy(0.74f))
                lineTo(fx(0.36f), fy(0.74f))
                quadraticBezierTo(fx(0.24f), fy(0.66f), fx(0.24f), fy(0.38f))
                close()
            }
            clay(cup, base, fr(0.03f))
            ovalStroke(0.62f, 0.44f, 0.86f, 0.64f, accent, fr(0.055f))
            rr(0.21f, 0.32f, 0.71f, 0.42f, 0.045f, paper)
            line(0.38f, 0.12f, 0.42f, 0.25f, accent, fr(0.04f))
            line(0.55f, 0.10f, 0.51f, 0.25f, accent, fr(0.04f))
        }

        DarsYarClayIcon.Flashcards -> {
            ground()
            rr(0.20f, 0.14f, 0.80f, 0.70f, 0.07f, accent)
            rr(0.24f, 0.24f, 0.84f, 0.80f, 0.07f, base)
            rr(0.14f, 0.34f, 0.76f, 0.90f, 0.07f, paper)
            line(0.26f, 0.48f, 0.64f, 0.48f, base, fr(0.035f))
            line(0.26f, 0.59f, 0.56f, 0.59f, accent, fr(0.035f))
            circle(0.63f, 0.76f, 0.045f, accent)
        }

        DarsYarClayIcon.Reminder -> {
            ground()
            circle(0.44f, 0.16f, 0.06f, accent)
            val bell = Path().apply {
                moveTo(fx(0.18f), fy(0.68f))
                quadraticBezierTo(fx(0.27f), fy(0.58f), fx(0.27f), fy(0.42f))
                quadraticBezierTo(fx(0.27f), fy(0.22f), fx(0.46f), fy(0.22f))
                quadraticBezierTo(fx(0.65f), fy(0.22f), fx(0.65f), fy(0.42f))
                quadraticBezierTo(fx(0.65f), fy(0.58f), fx(0.74f), fy(0.68f))
                close()
            }
            clay(bell, base, fr(0.03f))
            rr(0.14f, 0.64f, 0.78f, 0.72f, 0.04f, base)
            circle(0.46f, 0.80f, 0.06f, accent)
            circle(0.72f, 0.68f, 0.20f, accent)
            circle(0.72f, 0.68f, 0.145f, paper)
            line(0.72f, 0.68f, 0.72f, 0.56f, base, fr(0.03f))
            line(0.72f, 0.68f, 0.81f, 0.74f, base, fr(0.03f))
        }

        DarsYarClayIcon.Calculator -> {
            ground()
            rr(0.22f, 0.10f, 0.78f, 0.90f, 0.11f, base)
            rr(0.30f, 0.18f, 0.70f, 0.40f, 0.05f, paper)
            circle(0.40f, 0.27f, 0.028f, accent)
            circle(0.60f, 0.33f, 0.028f, accent)
            line(0.63f, 0.22f, 0.37f, 0.38f, accent, fr(0.025f))
            rr(0.31f, 0.49f, 0.45f, 0.61f, 0.03f, paper)
            rr(0.55f, 0.49f, 0.69f, 0.61f, 0.03f, paper)
            rr(0.31f, 0.67f, 0.45f, 0.79f, 0.03f, paper)
            rr(0.55f, 0.67f, 0.69f, 0.79f, 0.03f, accent)
        }

        DarsYarClayIcon.Backup -> {
            ground()
            rr(0.16f, 0.44f, 0.84f, 0.86f, 0.10f, base)
            rr(0.12f, 0.36f, 0.88f, 0.50f, 0.06f, accent)
            rr(0.46f, 0.22f, 0.54f, 0.44f, 0.02f, base)
            val arrow = Path().apply {
                moveTo(fx(0.5f), fy(0.08f))
                lineTo(fx(0.68f), fy(0.30f))
                lineTo(fx(0.32f), fy(0.30f))
                close()
            }
            clay(arrow, base, fr(0.025f))
        }

        DarsYarClayIcon.Restore -> {
            ground()
            rr(0.16f, 0.44f, 0.84f, 0.86f, 0.10f, base)
            rr(0.12f, 0.36f, 0.88f, 0.50f, 0.06f, accent)
            rr(0.46f, 0.22f, 0.54f, 0.44f, 0.02f, base)
            val arrow = Path().apply {
                moveTo(fx(0.5f), fy(0.66f))
                lineTo(fx(0.68f), fy(0.44f))
                lineTo(fx(0.32f), fy(0.44f))
                close()
            }
            clay(arrow, base, fr(0.025f))
        }

        DarsYarClayIcon.Storage -> {
            ground()
            rr(0.30f, 0.08f, 0.70f, 0.90f, 0.13f, base)
            rr(0.36f, 0.18f, 0.64f, 0.72f, 0.06f, paper)
            circle(0.5f, 0.82f, 0.035f, accent)
        }

        DarsYarClayIcon.Key -> {
            ground()
            circle(0.30f, 0.40f, 0.17f, base)
            drawCircle(
                color = ink.shade.copy(alpha = 0.55f),
                radius = fr(0.065f),
                center = fp(0.30f, 0.40f),
            )
            rr(0.40f, 0.34f, 0.86f, 0.46f, 0.06f, base)
            rr(0.64f, 0.42f, 0.72f, 0.64f, 0.03f, base)
            rr(0.76f, 0.42f, 0.82f, 0.58f, 0.03f, base)
            rr(0.43f, 0.36f, 0.50f, 0.44f, 0.02f, accent)
        }

        DarsYarClayIcon.Flag -> {
            ground()
            line(0.30f, 0.14f, 0.30f, 0.86f, base, fr(0.055f))
            val flag = Path().apply {
                moveTo(fx(0.30f), fy(0.16f))
                quadraticBezierTo(fx(0.50f), fy(0.20f), fx(0.76f), fy(0.30f))
                quadraticBezierTo(fx(0.52f), fy(0.40f), fx(0.30f), fy(0.46f))
                close()
            }
            clay(flag, accent, fr(0.028f))
            circle(0.30f, 0.13f, 0.05f, accent)
        }

        DarsYarClayIcon.Review -> {
            ground()
            val eye = Path().apply {
                moveTo(fx(0.10f), fy(0.50f))
                quadraticBezierTo(fx(0.5f), fy(0.12f), fx(0.90f), fy(0.50f))
                quadraticBezierTo(fx(0.5f), fy(0.88f), fx(0.10f), fy(0.50f))
                close()
            }
            clay(eye, paper, fr(0.03f))
            circle(0.5f, 0.50f, 0.17f, accent)
            circle(0.5f, 0.50f, 0.075f, ink.shade.copy(alpha = 0.82f))
            circle(0.44f, 0.44f, 0.025f, ink.highlight.copy(alpha = 0.9f))
        }

        DarsYarClayIcon.Retake -> {
            ground()
            val tone = base.alpha.coerceIn(0f, 1f)
            val topLeft = fp(0.18f, 0.18f)
            val arcSize = Size(fr(0.64f), fr(0.64f))
            val arcWidth = fr(0.085f)
            val start = fp(0.18f, 0.18f)
            val end = fp(0.82f, 0.82f)
            translate(top = fr(0.64f) * DarsYarGlassIconMaterial.SHADOW_DROP_RATIO) {
                drawArc(
                    color = ink.shadow.copy(
                        alpha = DarsYarGlassIconMaterial.shadowAlpha(ink.dark) * tone,
                    ),
                    startAngle = -55f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = arcWidth, cap = StrokeCap.Round),
                )
            }
            drawArc(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to ink.highlight.copy(
                            alpha = DarsYarGlassIconMaterial.PRISM_HIGHLIGHT_ALPHA * tone,
                        ),
                        0.45f to base.copy(
                            alpha = tone * DarsYarGlassIconMaterial.bodyAlpha(ink.dark),
                        ),
                        1f to ink.shade.copy(
                            alpha = DarsYarGlassIconMaterial.RIM_SHADE_ALPHA * tone,
                        ),
                    ),
                    start = start,
                    end = end,
                ),
                startAngle = -55f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = arcWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = ink.highlight.copy(
                    alpha = DarsYarGlassIconMaterial.FACET_HIGHLIGHT_ALPHA * tone,
                ),
                startAngle = -52f,
                sweepAngle = 255f,
                useCenter = false,
                topLeft = Offset(topLeft.x + arcWidth * 0.28f, topLeft.y + arcWidth * 0.28f),
                size = Size(
                    arcSize.width - arcWidth * 0.56f,
                    arcSize.height - arcWidth * 0.56f,
                ),
                style = Stroke(width = arcWidth * 0.32f, cap = StrokeCap.Round),
            )
            val arrow = Path().apply {
                moveTo(fx(0.78f), fy(0.16f))
                lineTo(fx(0.90f), fy(0.33f))
                lineTo(fx(0.68f), fy(0.36f))
                close()
            }
            clay(arrow, accent, fr(0.025f))
        }

        DarsYarClayIcon.Cross -> {
            circle(0.5f, 0.5f, 0.36f, base)
            line(0.33f, 0.33f, 0.67f, 0.67f, paper, fr(0.075f))
            line(0.67f, 0.33f, 0.33f, 0.67f, paper, fr(0.075f))
        }

        DarsYarClayIcon.Minus -> {
            circle(0.5f, 0.5f, 0.36f, base)
            line(0.31f, 0.50f, 0.69f, 0.50f, paper, fr(0.075f))
        }
    }
}

/** Short-edge based rim thickness so every size keeps a crisp glass edge. */
private fun glassRimWidth(shortEdge: Float): Float = maxOf(
    DarsYarGlassIconMaterial.MIN_RIM_WIDTH_PX,
    shortEdge * DarsYarGlassIconMaterial.RIM_WIDTH_RATIO,
)

/** Translucent top-start facet with a diagonal prism band and cool shade. */
private fun glassSheen(
    ink: DarsYarGlassInk,
    tone: Float,
    start: Offset,
    end: Offset,
): Brush = Brush.linearGradient(
    colorStops = arrayOf(
        0f to ink.highlight.copy(
            alpha = DarsYarGlassIconMaterial.PRISM_HIGHLIGHT_ALPHA * tone,
        ),
        0.20f to ink.highlight.copy(
            alpha = DarsYarGlassIconMaterial.FACET_HIGHLIGHT_ALPHA * tone,
        ),
        0.38f to Color.Transparent,
        0.54f to ink.highlight.copy(
            alpha = DarsYarGlassIconMaterial.FACET_HIGHLIGHT_ALPHA * 0.55f * tone,
        ),
        0.64f to Color.Transparent,
        1f to ink.shade.copy(alpha = DarsYarGlassIconMaterial.FACET_SHADE_ALPHA * tone),
    ),
    start = start,
    end = end,
)

/** White prism rim fading through transparent into the cool bottom-end shade. */
private fun glassRim(
    ink: DarsYarGlassInk,
    tone: Float,
    start: Offset,
    end: Offset,
): Brush = Brush.linearGradient(
    colorStops = arrayOf(
        0f to ink.highlight.copy(
            alpha = DarsYarGlassIconMaterial.RIM_HIGHLIGHT_ALPHA * tone,
        ),
        0.32f to ink.highlight.copy(
            alpha = DarsYarGlassIconMaterial.FACET_HIGHLIGHT_ALPHA * tone,
        ),
        0.62f to Color.Transparent,
        1f to ink.shade.copy(alpha = DarsYarGlassIconMaterial.RIM_SHADE_ALPHA * tone),
    ),
    start = start,
    end = end,
)

private fun DrawScope.paintGlassRoundRect(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    radius: Float,
    color: Color,
    ink: DarsYarGlassInk,
) {
    val width = right - left
    val height = bottom - top
    if (width <= 0f || height <= 0f) return
    val tone = color.alpha.coerceIn(0f, 1f)
    if (tone <= 0f) return
    val clamped = minOf(radius, width / 2f, height / 2f)
    val corner = CornerRadius(clamped, clamped)
    val topLeft = Offset(left, top)
    val rectSize = Size(width, height)
    val shortEdge = minOf(width, height)
    val drop = shortEdge * DarsYarGlassIconMaterial.SHADOW_DROP_RATIO
    drawRoundRect(
        color = ink.shadow.copy(
            alpha = DarsYarGlassIconMaterial.shadowAlpha(ink.dark) * tone,
        ),
        topLeft = Offset(left, top + drop),
        size = rectSize,
        cornerRadius = corner,
    )
    drawRoundRect(
        color = color.copy(
            alpha = tone * DarsYarGlassIconMaterial.bodyAlpha(ink.dark),
        ),
        topLeft = topLeft,
        size = rectSize,
        cornerRadius = corner,
    )
    drawRoundRect(
        brush = glassSheen(ink, tone, topLeft, Offset(right, bottom)),
        topLeft = topLeft,
        size = rectSize,
        cornerRadius = corner,
    )
    drawRoundRect(
        brush = glassRim(ink, tone, topLeft, Offset(right, bottom)),
        topLeft = topLeft,
        size = rectSize,
        cornerRadius = corner,
        style = Stroke(width = glassRimWidth(shortEdge), join = StrokeJoin.Round),
    )
}

private fun DrawScope.paintGlassCircle(
    center: Offset,
    radius: Float,
    color: Color,
    ink: DarsYarGlassInk,
) {
    if (radius <= 0f) return
    val tone = color.alpha.coerceIn(0f, 1f)
    if (tone <= 0f) return
    val shortEdge = radius * 2f
    val drop = shortEdge * DarsYarGlassIconMaterial.SHADOW_DROP_RATIO
    val start = Offset(center.x - radius, center.y - radius)
    val end = Offset(center.x + radius, center.y + radius)
    drawCircle(
        color = ink.shadow.copy(
            alpha = DarsYarGlassIconMaterial.shadowAlpha(ink.dark) * tone,
        ),
        radius = radius,
        center = Offset(center.x, center.y + drop),
    )
    drawCircle(
        color = color.copy(
            alpha = tone * DarsYarGlassIconMaterial.bodyAlpha(ink.dark),
        ),
        radius = radius,
        center = center,
    )
    drawCircle(
        brush = glassSheen(ink, tone, start, end),
        radius = radius,
        center = center,
    )
    drawCircle(
        brush = glassRim(ink, tone, start, end),
        radius = radius,
        center = center,
        style = Stroke(width = glassRimWidth(shortEdge)),
    )
}

private fun DrawScope.paintGlassLine(
    start: Offset,
    end: Offset,
    color: Color,
    width: Float,
    ink: DarsYarGlassInk,
) {
    if (width <= 0f) return
    val tone = color.alpha.coerceIn(0f, 1f)
    if (tone <= 0f) return
    translate(top = width * 0.85f) {
        drawLine(
            color = ink.shadow.copy(
                alpha = DarsYarGlassIconMaterial.shadowAlpha(ink.dark) * tone,
            ),
            start = start,
            end = end,
            strokeWidth = width,
            cap = StrokeCap.Round,
        )
    }
    drawLine(
        color = color.copy(
            alpha = tone * DarsYarGlassIconMaterial.bodyAlpha(ink.dark),
        ),
        start = start,
        end = end,
        strokeWidth = width,
        cap = StrokeCap.Round,
    )
    drawLine(
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0f to ink.highlight.copy(
                    alpha = DarsYarGlassIconMaterial.PRISM_HIGHLIGHT_ALPHA * tone,
                ),
                0.5f to ink.highlight.copy(
                    alpha = DarsYarGlassIconMaterial.FACET_HIGHLIGHT_ALPHA * 0.7f * tone,
                ),
                1f to ink.shade.copy(
                    alpha = DarsYarGlassIconMaterial.FACET_SHADE_ALPHA * tone,
                ),
            ),
            start = start,
            end = end,
        ),
        start = start,
        end = end,
        strokeWidth = width,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = ink.highlight.copy(
            alpha = DarsYarGlassIconMaterial.FACET_HIGHLIGHT_ALPHA * tone,
        ),
        start = start,
        end = end,
        strokeWidth = width * 0.34f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.paintGlassOvalStroke(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    color: Color,
    width: Float,
    ink: DarsYarGlassInk,
) {
    val ovalWidth = right - left
    val ovalHeight = bottom - top
    if (ovalWidth <= 0f || ovalHeight <= 0f) return
    val tone = color.alpha.coerceIn(0f, 1f)
    if (tone <= 0f) return
    val strokeWidth = maxOf(width, DarsYarGlassIconMaterial.MIN_RIM_WIDTH_PX)
    val drop = minOf(ovalWidth, ovalHeight) * DarsYarGlassIconMaterial.SHADOW_DROP_RATIO
    val topLeft = Offset(left, top)
    val size = Size(ovalWidth, ovalHeight)
    translate(top = drop) {
        drawOval(
            color = ink.shadow.copy(
                alpha = DarsYarGlassIconMaterial.shadowAlpha(ink.dark) * tone,
            ),
            topLeft = topLeft,
            size = size,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
    drawOval(
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0f to ink.highlight.copy(
                    alpha = DarsYarGlassIconMaterial.RIM_HIGHLIGHT_ALPHA * tone,
                ),
                0.45f to color.copy(
                    alpha = tone * DarsYarGlassIconMaterial.bodyAlpha(ink.dark),
                ),
                1f to ink.shade.copy(
                    alpha = DarsYarGlassIconMaterial.RIM_SHADE_ALPHA * tone,
                ),
            ),
            start = Offset(left, top),
            end = Offset(right, bottom),
        ),
        topLeft = topLeft,
        size = size,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
    )
    val innerWidth = ovalWidth - strokeWidth * 1.4f
    val innerHeight = ovalHeight - strokeWidth * 1.4f
    if (innerWidth > 0f && innerHeight > 0f) {
        drawOval(
            color = ink.highlight.copy(
                alpha = DarsYarGlassIconMaterial.FACET_HIGHLIGHT_ALPHA * 0.8f * tone,
            ),
            topLeft = Offset(left + strokeWidth * 0.7f, top + strokeWidth * 0.7f),
            size = Size(innerWidth, innerHeight),
            style = Stroke(width = strokeWidth * 0.35f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.paintGlassOutline(
    outline: Path,
    bounds: Rect,
    color: Color,
    ink: DarsYarGlassInk,
    rimWidth: Float,
    drop: Float,
) {
    val width = bounds.width
    val height = bounds.height
    if (width <= 0f || height <= 0f) return
    val tone = color.alpha.coerceIn(0f, 1f)
    if (tone <= 0f) return
    val start = Offset(bounds.left, bounds.top)
    val end = Offset(bounds.right, bounds.bottom)
    if (drop > 0f) {
        translate(top = drop) {
            drawPath(
                path = outline,
                color = ink.shadow.copy(
                    alpha = DarsYarGlassIconMaterial.shadowAlpha(ink.dark) * tone,
                ),
            )
        }
    }
    drawPath(
        path = outline,
        color = color.copy(
            alpha = tone * DarsYarGlassIconMaterial.bodyAlpha(ink.dark),
        ),
    )
    drawPath(
        path = outline,
        brush = glassSheen(ink, tone, start, end),
    )
    drawPath(
        path = outline,
        brush = glassRim(ink, tone, start, end),
        style = Stroke(
            width = rimWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}
