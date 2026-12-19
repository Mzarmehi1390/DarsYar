package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized geometry, color and material tokens for DarsYar.
 *
 * The chosen direction is «Warm Clay Atelier»: warm paper and ink surfaces,
 * baked terracotta as the primary action color, sage-teal as the calm study
 * companion, and soft light coming from the top-start of every object. The
 * palette is tuned for long Persian reading sessions and keeps WCAG contrast
 * between text and surfaces in both themes.
 */
object DarsYarTokens {
    /** Baked terracotta: the single brand accent for actions and progress. */
    val accent = Color(0xFFB4532A)
    /** Warm apricot clay for dark surfaces, where terracotta gets too heavy. */
    val accentLight = Color(0xFFFFB38C)
    /** Sage-teal secondary for selection and quiet study emphasis. */
    val secondaryBlue = Color(0xFF1E7A6C)
    /** Indigo-violet tertiary for gentle contrast on tags and highlights. */
    val tertiaryViolet = Color(0xFF5B5FC7)

    /** Light: warm ceramic paper instead of clinical white. */
    val lightBackground = Color(0xFFF0E7DB)
    val lightCanvas = Color(0xFFF8F2E9)
    val lightSurface = Color(0xFFFBF6EF)
    val lightSurfaceRaised = Color(0xFFEFE4D5)
    val lightSurfaceSunken = Color(0xFFE7DAC9)
    val lightOutline = Color(0xFFD4C4B2)
    val lightText = Color(0xFF231D18)
    val lightMuted = Color(0xFF6D5F54)

    /** Dark: deep aubergine ink instead of pure black. */
    val darkBackground = Color(0xFF141218)
    val darkCanvas = Color(0xFF1B1922)
    val darkSurface = Color(0xFF211E29)
    val darkSurfaceRaised = Color(0xFF2B2735)
    val darkSurfaceSunken = Color(0xFF16141D)
    val darkOutline = Color(0xFF3C3648)
    val darkText = Color(0xFFF4EEE5)
    val darkMuted = Color(0xFFB9AEBE)

    /** Material lighting colors, shared by every clay surface and icon. */
    val clayHighlightLight = Color(0xFFFFFFFF)
    val clayShadeLight = Color(0xFF7A6552)
    val clayShadowLight = Color(0xFF3A2418)
    val clayHighlightDark = Color(0xFFFFF3E8)
    val clayShadeDark = Color(0xFF06050A)
    val clayShadowDark = Color(0xFF000000)

    /** Subject color family used by the clay subject visuals. */
    val subjectMath = Color(0xFFB4532A)
    val subjectMathSoft = Color(0xFFFFD9BD)
    val subjectMathAccent = Color(0xFF1E7A6C)
    val subjectScience = Color(0xFF1E7A6C)
    val subjectScienceSoft = Color(0xFFC9F0E6)
    val subjectScienceAccent = Color(0xFFB4532A)
    val subjectPhysics = Color(0xFF2F6FB0)
    val subjectPhysicsSoft = Color(0xFFD3E4FF)
    val subjectPhysicsAccent = Color(0xFFC46A1E)
    val subjectChemistry = Color(0xFF8A4F7D)
    val subjectChemistrySoft = Color(0xFFF0D3E9)
    val subjectChemistryAccent = Color(0xFF1E7A6C)
    val subjectBiology = Color(0xFF3C7A48)
    val subjectBiologySoft = Color(0xFFD5EFD9)
    val subjectBiologyAccent = Color(0xFFB4532A)
    val subjectLiterature = Color(0xFF9A6A1E)
    val subjectLiteratureSoft = Color(0xFFF7E3B8)
    val subjectLiteratureAccent = Color(0xFF5B5FC7)
    val subjectLanguage = Color(0xFF5B5FC7)
    val subjectLanguageSoft = Color(0xFFE2E0FF)
    val subjectLanguageAccent = Color(0xFFB4532A)
    val subjectGeneral = Color(0xFF7A6A58)
    val subjectGeneralSoft = Color(0xFFEFE4D5)
    val subjectGeneralAccent = Color(0xFFB4532A)
    val subjectHighlight = Color(0xFFFFE1C9)

    val pageHorizontalPadding = 16.dp
    val pageVerticalPadding = 14.dp
    /**
     * Room a scrolling page keeps after its last card, on top of the measured
     * navigation overlay, so the page ends with the same breathing space
     * Flutter's list padding reserves. The shell measures the bottom bar and
     * provides the live total through `darsYarPageBottomClearance()`.
     */
    val pageBottomGap = 32.dp
    /** Fallback total for previews and screens composed without the shell. */
    val pageBottomClearance = 148.dp
    val sectionSpacing = 20.dp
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
    val cardCornerRadius = 26.dp
    val compactCardCornerRadius = 20.dp
    val controlCornerRadius = 18.dp
    val dialogCornerRadius = 32.dp
    /** Page heading card: a sculpted clay slab. */
    val headerCornerRadius = 28.dp
    /** Icon well inside the page heading. */
    val headerIconWellSize = 46.dp
    val headerIconSize = 22.dp
    /** Segmented selector geometry. */
    val segmentedControlHeight = 48.dp
    val segmentedControlCornerRadius = 20.dp
    val segmentedControlIndicatorRadius = 16.dp
    val segmentedControlInset = 4.dp
    /** Bottom navigation dock: floating, sculpted and clear of the gesture bar. */
    val bottomBarHorizontalPadding = 14.dp
    val bottomBarVerticalPadding = 8.dp
    val bottomBarItemSpacing = 4.dp
    val bottomBarItemCornerRadius = 22.dp
    val bottomBarItemVerticalPadding = 6.dp
    val bottomBarIconSize = 30.dp
    val bottomBarLabelSize = 11.sp
    val bottomBarLabelLineHeight = 14.sp
    /** Shared dialog content and action layout metrics. */
    val dialogScreenMargin = 20.dp
    val dialogScreenVerticalMargin = 16.dp
    val dialogElevation = 12.dp
    val dialogContentPadding = 22.dp
    val dialogContentSpacing = 16.dp
    val dialogActionSpacing = 8.dp
    val dialogMinWidth = 280.dp
    val dialogMaxWidth = 560.dp
    val dialogMaxHeight = 640.dp
    val dialogBodyMaxHeight = 400.dp
    val minimumTouchTarget = 48.dp
    /** Clay depth levels: how far each object sits above the canvas. */
    val clayCardElevation = 4.dp
    val clayFloatingElevation = 10.dp
    val clayControlElevation = 2.dp
}
