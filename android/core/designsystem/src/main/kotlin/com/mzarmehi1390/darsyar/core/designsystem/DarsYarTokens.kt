package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Centralized geometry and color tokens for the native interface.
 *
 * The palette and geometry mirror the Flutter design system
 * (`lib/design_system/darsyar_theme.dart`) so the native rebuild reads as the
 * same product. Glass-like depth is approximated with translucent fills,
 * gradient sheens and thin bright borders: no shader, blur or backdrop sampling.
 */
object DarsYarTokens {
    /** Brand accent, identical to Flutter's `DarsYarTokens.accent`. */
    val accent = Color(0xFF16A36A)
    val accentLight = Color(0xFF75D9A5)
    val secondaryBlue = Color(0xFF5B83B6)
    val tertiaryViolet = Color(0xFF6673C8)

    val lightBackground = Color(0xFFE5EDF6)
    val lightCanvas = Color(0xFFEDF3F9)
    val lightSurface = Color(0xFFF0F5FA)
    val lightSurfaceRaised = Color(0xFFDCE7F1)
    val lightOutline = Color(0xFFB8CADA)
    val lightText = Color(0xFF172536)
    val lightMuted = Color(0xFF5D7186)

    val darkBackground = Color(0xFF0B1422)
    val darkCanvas = Color(0xFF101D2D)
    val darkSurface = Color(0xFF192A3D)
    val darkSurfaceRaised = Color(0xFF263D54)
    val darkOutline = Color(0xFF405A72)
    val darkText = Color(0xFFEAF3FC)
    val darkMuted = Color(0xFFA8B9CC)

    val pageHorizontalPadding = 20.dp
    val pageVerticalPadding = 20.dp
    /** Keeps the last card clear of the floating tab bar, as in Flutter. */
    val pageBottomClearance = 152.dp
    val sectionSpacing = 24.dp
    /** Standard separation between page-level content sections. */
    val pageContentSpacing = 16.dp
    /** Default vertical rhythm inside a content card. */
    val cardContentSpacing = 12.dp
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
    val formFieldSpacing = 14.dp
    val cardSpacing = 12.dp
    /** Standard inset for primary feature cards. */
    val cardContentPadding = 16.dp
    /** Tighter inset for dense, repeated cards such as planner day tiles. */
    val compactCardContentPadding = 12.dp
    val cardCornerRadius = 22.dp
    val compactCardCornerRadius = 18.dp
    val controlCornerRadius = 18.dp
    val dialogCornerRadius = 28.dp
    /** Page heading card, matching Flutter's 25dp glass heading. */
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
