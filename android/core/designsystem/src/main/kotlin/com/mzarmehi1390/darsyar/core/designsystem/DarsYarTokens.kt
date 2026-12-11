package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized geometry and color tokens.
 *
 * The palette is chosen for a study companion: low-arousal colours that keep the
 * user calm and focused, with lightweight translucent surfaces, one accent and
 * high text contrast for long reading sessions. Glass effects use static gradients;
 * no real-time blur, backdrop capture or custom shader work is required.
 */
object DarsYarTokens {
    /** Calm deep green: the single brand accent, used for actions and progress. */
    val accent = Color(0xFF14795B)
    /** Lighter accent for dark surfaces, where the deep green loses contrast. */
    val accentLight = Color(0xFF63C79E)
    /** Indigo secondary, used for selection states and quiet emphasis. */
    val secondaryBlue = Color(0xFF4A5B8C)
    val tertiaryViolet = Color(0xFF6B5CA5)

    /** Light: neutral paper tones so content, not colour, carries the screen. */
    val lightBackground = Color(0xFFF5F6F8)
    val lightCanvas = Color(0xFFFAFBFC)
    val lightSurface = Color(0xFFFFFFFF)
    val lightSurfaceRaised = Color(0xFFEDEFF3)
    val lightOutline = Color(0xFFDCE0E6)
    val lightText = Color(0xFF15171C)
    val lightMuted = Color(0xFF616875)

    /** Dark: soft charcoal instead of pure black to reduce eye strain at night. */
    val darkBackground = Color(0xFF0D0F12)
    val darkCanvas = Color(0xFF14171B)
    val darkSurface = Color(0xFF1A1E23)
    val darkSurfaceRaised = Color(0xFF232830)
    val darkOutline = Color(0xFF2C323A)
    val darkText = Color(0xFFEAECF0)
    val darkMuted = Color(0xFFA5ABB6)

    /**
     * Neo-glass edges: the neumorphic half of the hybrid finish. Surfaces keep a
     * translucent glass fill and a thin outline, then read as softly extruded
     * thanks to a top-start light edge and an end-bottom shaded edge. Static
     * gradient paints only — no blur, capture or shader work.
     */
    val lightEdgeLight = Color(0xFFFFFFFF)
    val lightEdgeShadow = Color(0xFF97A0B0)
    val darkEdgeLight = Color(0xFFB7C3D2)
    val darkEdgeShadow = Color(0xFF04060A)

    val pageHorizontalPadding = 16.dp
    val pageVerticalPadding = 14.dp
    /**
     * Room a scrolling page keeps after its last card, on top of the measured
     * navigation overlay, so the page ends with the same breathing space
     * Flutter's list padding reserves. The shell measures the floating pill and
     * provides the live total through `darsYarPageBottomClearance()`.
     */
    val pageBottomGap = 32.dp
    /** Fallback total for previews and screens composed without the shell. */
    val pageBottomClearance = 132.dp
    val sectionSpacing = 18.dp
    /** Standard separation between page-level content sections. */
    val pageContentSpacing = 12.dp
    /** Default vertical rhythm inside a content card. */
    val cardContentSpacing = 10.dp
    /** Compact spacing for form controls and dense metric groups. */
    val compactContentSpacing = 8.dp
    /** Tight spacing for closely related labels and controls. */
    val tightContentSpacing = 4.dp
    /** Small spacing for compact visual groupings. */
    val smallContentSpacing = 6.dp
    /** Standard spacing for adjacent content rows. */
    val regularContentSpacing = 10.dp
    /** Minimal separation for stacked micro-labels. */
    val microContentSpacing = 2.dp
    /** Spacing between related form fields. */
    val formFieldSpacing = 12.dp
    val cardSpacing = 10.dp
    /** Standard inset for primary feature cards. */
    val cardContentPadding = 12.dp
    /** Tighter inset for dense, repeated cards such as planner day tiles. */
    val compactCardContentPadding = 10.dp
    val cardCornerRadius = 22.dp
    val compactCardCornerRadius = 18.dp
    val controlCornerRadius = 18.dp
    val dialogCornerRadius = 28.dp
    /** Page heading card: the radius Flutter's heading uses. */
    val headerCornerRadius = 22.dp
    /** Icon well inside the page heading. */
    val headerIconWellSize = 38.dp
    val headerIconSize = 20.dp
    /** Segmented selector geometry, kept close to Flutter's 46 dp control. */
    val segmentedControlHeight = 44.dp
    val segmentedControlCornerRadius = 18.dp
    val segmentedControlIndicatorRadius = 14.dp
    val segmentedControlInset = 4.dp
    /** Floating navigation pill geometry, kept compact like Flutter's tab bar. */
    val navigationPillHorizontalInset = 14.dp
    val navigationPillVerticalMargin = 6.dp
    val navigationPillContentPadding = 5.dp
    val navigationPillTabVerticalPadding = 4.dp
    val navigationPillIconWellSize = 28.dp
    val navigationPillIconSize = 20.dp
    val navigationPillCornerRadius = 22.dp
    val navigationPillTabCornerRadius = 14.dp
    val navigationPillIconWellCornerRadius = 11.dp
    val navigationPillLabelSize = 10.sp
    /** Shared dialog content and action layout metrics. */
    val dialogContentPadding = 24.dp
    val dialogContentSpacing = 16.dp
    val dialogActionSpacing = 8.dp
    val dialogMinWidth = 280.dp
    val dialogMaxWidth = 560.dp
    val dialogMaxHeight = 640.dp
    val dialogBodyMaxHeight = 400.dp
    val minimumTouchTarget = 48.dp
}
