package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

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

    val pageHorizontalPadding = 16.dp
    val pageVerticalPadding = 14.dp
    /**
     * Scroll range after the final card, so it can move fully above the overlaid
     * navigation pill when the user reaches the end of a page.
     */
    val pageBottomClearance = 88.dp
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
    val cardContentPadding = 14.dp
    /** Tighter inset for dense, repeated cards such as planner day tiles. */
    val compactCardContentPadding = 10.dp
    val cardCornerRadius = 22.dp
    val compactCardCornerRadius = 18.dp
    val controlCornerRadius = 18.dp
    val dialogCornerRadius = 28.dp
    /** Page heading card. */
    val headerCornerRadius = 25.dp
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
