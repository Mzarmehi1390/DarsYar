package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DarsYarGlassIconsTest {
    @Test
    fun everyExistingAppIconIsInTheGlassFamily() {
        val expected = listOf(
            DarsYarClayIcon.Home,
            DarsYarClayIcon.Planner,
            DarsYarClayIcon.Exams,
            DarsYarClayIcon.Progress,
            DarsYarClayIcon.Insights,
            DarsYarClayIcon.Book,
            DarsYarClayIcon.Settings,
            DarsYarClayIcon.Search,
            DarsYarClayIcon.Export,
            DarsYarClayIcon.Edit,
            DarsYarClayIcon.Delete,
            DarsYarClayIcon.Check,
            DarsYarClayIcon.Sparkle,
            DarsYarClayIcon.SubjectMath,
            DarsYarClayIcon.SubjectScience,
            DarsYarClayIcon.SubjectPhysics,
            DarsYarClayIcon.SubjectChemistry,
            DarsYarClayIcon.SubjectBiology,
            DarsYarClayIcon.SubjectLiterature,
            DarsYarClayIcon.SubjectLanguage,
            DarsYarClayIcon.SubjectGeneral,
            DarsYarClayIcon.Tasks,
            DarsYarClayIcon.StudySession,
            DarsYarClayIcon.FocusTimer,
            DarsYarClayIcon.Break,
            DarsYarClayIcon.Flashcards,
            DarsYarClayIcon.Reminder,
            DarsYarClayIcon.Calculator,
            DarsYarClayIcon.Backup,
            DarsYarClayIcon.Restore,
            DarsYarClayIcon.Storage,
            DarsYarClayIcon.Key,
            DarsYarClayIcon.Flag,
            DarsYarClayIcon.Review,
            DarsYarClayIcon.Retake,
            DarsYarClayIcon.Cross,
            DarsYarClayIcon.Minus,
        )

        assertTrue(DarsYarClayIcon.entries.containsAll(expected))
        assertEquals(
            DarsYarClayIcon.entries.size,
            DarsYarClayIcon.entries.toSet().size,
        )
    }

    @Test
    fun glassMaterialIsTranslucentWithPrismHighlightsAndCoolShadows() {
        assertTrue(DarsYarGlassIconMaterial.bodyAlpha(dark = false) in 0.85f..0.98f)
        assertTrue(DarsYarGlassIconMaterial.bodyAlpha(dark = true) in 0.85f..0.98f)
        assertTrue(DarsYarGlassIconMaterial.PRISM_HIGHLIGHT_ALPHA in 0.30f..0.60f)
        assertTrue(DarsYarGlassIconMaterial.FACET_HIGHLIGHT_ALPHA in 0.12f..0.40f)
        assertTrue(DarsYarGlassIconMaterial.FACET_SHADE_ALPHA in 0.10f..0.35f)
        assertTrue(
            DarsYarGlassIconMaterial.RIM_HIGHLIGHT_ALPHA >
                DarsYarGlassIconMaterial.RIM_SHADE_ALPHA,
        )
        assertTrue(DarsYarGlassIconMaterial.shadowAlpha(dark = false) in 0.12f..0.32f)
        assertTrue(DarsYarGlassIconMaterial.shadowAlpha(dark = true) in 0.25f..0.50f)
        assertTrue(DarsYarGlassIconMaterial.SHADOW_DROP_RATIO in 0.02f..0.10f)
        assertTrue(DarsYarGlassIconMaterial.RIM_WIDTH_RATIO > 0f)
        assertTrue(DarsYarGlassIconMaterial.MIN_RIM_WIDTH_PX >= 1f)
        assertTrue(DarsYarGlassIconMaterial.MIN_FACET_COUNT >= 2)

        assertTrue(DarsYarTokens.clayHighlightLight.luminance() > 0.90f)
        assertTrue(DarsYarTokens.clayHighlightDark.luminance() > 0.80f)
        listOf(
            DarsYarTokens.clayHighlightLight,
            DarsYarTokens.clayHighlightDark,
            DarsYarTokens.clayShadeLight,
            DarsYarTokens.clayShadeDark,
            DarsYarTokens.clayShadowLight,
            DarsYarTokens.clayShadowDark,
        ).forEach { color ->
            assertTrue("Expected a neutral cool glass tone: $color", color.blue >= color.red)
        }
    }

    @Test
    fun everyIconKeepsReadableContrastInLightAndDarkThemes() {
        DarsYarClayIcon.entries.forEach { icon ->
            val lightTint = glassIconTint(icon, LightColors)
            assertTrue(
                "light glass tint contrast for $icon",
                contrast(lightTint, DarsYarTokens.lightBackground) >= 3f,
            )
            val darkTint = glassIconTint(icon, DarkColors)
            assertTrue(
                "dark glass tint contrast for $icon",
                contrast(darkTint, DarsYarTokens.darkBackground) >= 3f,
            )
            val lightAccent = glassIconAccent(icon, LightColors)
            assertTrue(
                "light glass accent contrast for $icon",
                contrast(lightAccent, DarsYarTokens.lightBackground) >= 3f,
            )
            val darkAccent = glassIconAccent(icon, DarkColors)
            assertTrue(
                "dark glass accent contrast for $icon",
                contrast(darkAccent, DarsYarTokens.darkBackground) >= 3f,
            )
        }
    }

    @Test
    fun subjectVisualsKeepTheClearGeneralGlassFallback() {
        val fallback = DarsYarSubjectResolver.resolve("موسیقی")

        assertEquals(DarsYarClayIcon.SubjectGeneral, fallback.icon)
        assertEquals(DarsYarTokens.subjectGeneral, fallback.strong)
        assertEquals(DarsYarTokens.subjectGeneralSoft, fallback.soft)
        assertEquals(DarsYarTokens.subjectGeneral, glassIconTint(fallback.icon, LightColors))
        assertEquals(DarsYarTokens.subjectGeneralSoft, glassIconTint(fallback.icon, DarkColors))
    }

    private fun contrast(foreground: Color, background: Color): Float {
        val first = foreground.luminance() + 0.05f
        val second = background.luminance() + 0.05f
        return maxOf(first, second) / minOf(first, second)
    }
}
