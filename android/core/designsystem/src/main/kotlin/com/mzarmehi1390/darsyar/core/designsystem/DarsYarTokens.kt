package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized geometry, color and material tokens for DarsYar.
 *
 * The chosen direction is «Bright Liquid Glass»: a neutral white and soft
 * graphite canvas, cool glass-blue as the primary action color, cyan and
 * violet as calm study companions, and white specular light coming from the
 * top-start of every translucent panel. The palette is tuned for long Persian
 * reading sessions and keeps WCAG contrast between text and surfaces in both
 * light and dark themes.
 */
object DarsYarTokens {
    /** Cool glass blue: the single brand accent for actions and progress. */
    val accent = Color(0xFF1D4ED8)
    /** Brighter blue for dark surfaces, where deep blue gets too heavy. */
    val accentLight = Color(0xFF9CC2FF)
    /** Cool cyan-teal secondary for selection and quiet study emphasis. */
    val secondaryBlue = Color(0xFF0E7490)
    /** Cool indigo-violet tertiary for gentle contrast on tags and highlights. */
    val tertiaryViolet = Color(0xFF6657E8)

    /** Light: neutral white glass over a soft cool-gray graphite canvas. */
    val lightBackground = Color(0xFFF2F5FA)
    val lightCanvas = Color(0xFFFFFFFF)
    val lightSurface = Color(0xFFF9FBFE)
    val lightSurfaceRaised = Color(0xFFE7ECF4)
    val lightSurfaceSunken = Color(0xFFDFE6F0)
    val lightOutline = Color(0xFFC5D0DF)
    val lightText = Color(0xFF111827)
    val lightMuted = Color(0xFF5B687A)

    /** Dark: deep cool graphite with bright glass panels and white speculars. */
    val darkBackground = Color(0xFF070B12)
    val darkCanvas = Color(0xFF090E16)
    val darkSurface = Color(0xFF0F1520)
    val darkSurfaceRaised = Color(0xFF1F2A3C)
    val darkSurfaceSunken = Color(0xFF0B121C)
    val darkOutline = Color(0xFF3A475C)
    val darkText = Color(0xFFF3F7FD)
    val darkMuted = Color(0xFFA7B4C8)

    /** Liquid-glass lighting colors, shared by every glass panel and icon. */
    val clayHighlightLight = Color(0xFFFFFFFF)
    val clayShadeLight = Color(0xFF8796AB)
    val clayShadowLight = Color(0xFF253045)
    val clayHighlightDark = Color(0xFFE8F1FF)
    val clayShadeDark = Color(0xFF0A0F18)
    val clayShadowDark = Color(0xFF000000)

    /** Cool subject color family used by the subject visuals and icons. */
    val subjectMath = Color(0xFF1D4ED8)
    val subjectMathSoft = Color(0xFFDCE9FF)
    val subjectMathAccent = Color(0xFF0E7490)
    val subjectScience = Color(0xFF0E7490)
    val subjectScienceSoft = Color(0xFFD5F1F6)
    val subjectScienceAccent = Color(0xFF1D4ED8)
    val subjectPhysics = Color(0xFF4F63D8)
    val subjectPhysicsSoft = Color(0xFFE4E7FF)
    val subjectPhysicsAccent = Color(0xFF1D4ED8)
    val subjectChemistry = Color(0xFF7C4DDB)
    val subjectChemistrySoft = Color(0xFFEDE4FF)
    val subjectChemistryAccent = Color(0xFF0E7490)
    val subjectBiology = Color(0xFF238A57)
    val subjectBiologySoft = Color(0xFFD7F5E5)
    val subjectBiologyAccent = Color(0xFF1D4ED8)
    val subjectLiterature = Color(0xFF6B5B7B)
    val subjectLiteratureSoft = Color(0xFFECE7F2)
    val subjectLiteratureAccent = Color(0xFF0E7490)
    val subjectLanguage = Color(0xFF6657E8)
    val subjectLanguageSoft = Color(0xFFE8E6FF)
    val subjectLanguageAccent = Color(0xFF1D4ED8)
    val subjectGeneral = Color(0xFF64748B)
    val subjectGeneralSoft = Color(0xFFE8EDF5)
    val subjectGeneralAccent = Color(0xFF1D4ED8)
    val subjectHighlight = Color(0xFFE3EDFF)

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
    val cardCornerRadius = 28.dp
    val compactCardCornerRadius = 22.dp
    val controlCornerRadius = 20.dp
    val dialogCornerRadius = 34.dp
    /** Page heading card: a rounded translucent glass slab. */
    val headerCornerRadius = 30.dp
    /** Icon well inside the page heading. */
    val headerIconWellSize = 46.dp
    val headerIconSize = 22.dp
    /** Segmented selector geometry. */
    val segmentedControlHeight = 48.dp
    val segmentedControlCornerRadius = 22.dp
    val segmentedControlIndicatorRadius = 18.dp
    val segmentedControlInset = 4.dp
    /** Bottom navigation dock: floating glass, clear of the gesture bar. */
    val bottomBarHorizontalPadding = 14.dp
    val bottomBarVerticalPadding = 8.dp
    val bottomBarItemSpacing = 4.dp
    val bottomBarItemCornerRadius = 24.dp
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
    /** Liquid-glass depth levels: how far each panel floats above the canvas. */
    val clayCardElevation = 3.dp
    val clayFloatingElevation = 9.dp
    val clayControlElevation = 1.dp
}
