package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DarsYarLiquidGlassPaletteTest {
    @Test
    fun lightPaletteIsBrightNeutralWhiteGlassInsteadOfWarmCream() {
        assertTrue(DarsYarTokens.lightBackground.luminance() > 0.85f)
        assertTrue(DarsYarTokens.lightSurface.luminance() > 0.85f)
        assertTrue(DarsYarTokens.lightCanvas.luminance() > 0.95f)
        assertTrue(DarsYarTokens.lightText.luminance() < 0.1f)

        assertNoWarmBias(DarsYarTokens.lightBackground)
        assertNoWarmBias(DarsYarTokens.lightSurface)
        assertNoWarmBias(DarsYarTokens.lightSurfaceRaised)
        assertNoWarmBias(DarsYarTokens.lightCanvas)
    }

    @Test
    fun darkPaletteIsCoolGraphiteWithBrightGlassText() {
        assertTrue(DarsYarTokens.darkBackground.luminance() < 0.05f)
        assertTrue(DarsYarTokens.darkSurface.luminance() < 0.08f)
        assertTrue(DarsYarTokens.darkText.luminance() > 0.85f)

        assertNoWarmBias(DarsYarTokens.darkBackground)
        assertNoWarmBias(DarsYarTokens.darkSurface)
        assertNoWarmBias(DarsYarTokens.darkSurfaceRaised)
        assertNoWarmBias(DarsYarTokens.darkText)
        assertNoWarmBias(DarsYarTokens.darkMuted)
    }

    @Test
    fun glassAccentsSpecularsAndShadowsStayCool() {
        assertTrue(DarsYarTokens.accent.blue > DarsYarTokens.accent.red)
        assertNoWarmBias(DarsYarTokens.accent)
        assertNoWarmBias(DarsYarTokens.secondaryBlue)
        assertNoWarmBias(DarsYarTokens.tertiaryViolet)
        assertEquals(1f, DarsYarTokens.clayHighlightLight.alpha, 0.0001f)
        assertNoWarmBias(DarsYarTokens.clayShadeLight)
        assertNoWarmBias(DarsYarTokens.clayShadowLight)
        assertNoWarmBias(DarsYarTokens.clayHighlightDark)
        assertNoWarmBias(DarsYarTokens.clayShadeDark)
    }

    @Test
    fun everySubjectArtStaysCoolAndDistinctFromItsSoftTint() {
        val arts = listOf(
            DarsYarSubjectResolver.math,
            DarsYarSubjectResolver.science,
            DarsYarSubjectResolver.physics,
            DarsYarSubjectResolver.chemistry,
            DarsYarSubjectResolver.biology,
            DarsYarSubjectResolver.literature,
            DarsYarSubjectResolver.language,
            DarsYarSubjectResolver.general,
        )

        assertEquals(8, arts.map { it.kind }.toSet().size)
        arts.forEach { art ->
            assertTrue(art.strong != art.soft)
            assertNoWarmBias(art.strong)
            assertNoWarmBias(art.soft)
            assertNoWarmBias(art.accent)
        }
    }

    private fun assertNoWarmBias(color: Color) {
        assertTrue("Expected a cool neutral tone, not warm: $color", color.blue >= color.red)
    }
}
