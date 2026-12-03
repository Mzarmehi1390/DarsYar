package com.mzarmehi1390.darsyar.core.graphics

import org.junit.Assert.assertEquals
import org.junit.Test

class GlassRenderPolicyTest {

    @Test
    fun apiBelow33UsesFallback_evenWhenRenderEffectExists() {
        (23..32).forEach { apiLevel ->
            val decision = GlassRenderPolicy.resolve(
                role = GlassSurfaceRole.FOCAL,
                environment = GlassRenderEnvironment(
                    apiLevel = apiLevel,
                    backdropAvailable = true,
                ),
            )

            assertEquals(GlassRenderPath.SOLID_FALLBACK, decision.path)
            assertEquals(GlassQualityTier.SOLID_FALLBACK, decision.quality)
        }
    }

    @Test
    fun missingBackdropNeverClaimsRefraction() {
        val decision = GlassRenderPolicy.resolve(
            role = GlassSurfaceRole.NAVIGATION,
            environment = GlassRenderEnvironment(
                apiLevel = 37,
                backdropAvailable = false,
            ),
        )

        assertEquals(GlassRenderPath.SOLID_FALLBACK, decision.path)
        assertEquals(GlassQualityTier.SOLID_FALLBACK, decision.quality)
    }

    @Test
    fun accessibilityAndConstrainedPowerProfilesUseFallback() {
        val constrainedProfiles = listOf(
            GlassRenderEnvironment(37, true, reduceTransparency = true),
            GlassRenderEnvironment(37, true, lowRamDevice = true),
            GlassRenderEnvironment(37, true, powerSaveMode = true),
        )

        constrainedProfiles.forEach { environment ->
            val decision = GlassRenderPolicy.resolve(
                role = GlassSurfaceRole.FOCAL,
                environment = environment,
            )

            assertEquals(GlassRenderPath.SOLID_FALLBACK, decision.path)
            assertEquals(GlassQualityTier.SOLID_FALLBACK, decision.quality)
        }
    }

    @Test
    fun stableFocalSurfaceGetsPremiumQuality() {
        val decision = GlassRenderPolicy.resolve(
            role = GlassSurfaceRole.FOCAL,
            environment = GlassRenderEnvironment(
                apiLevel = 33,
                backdropAvailable = true,
            ),
        )

        assertEquals(GlassRenderPath.AGSL, decision.path)
        assertEquals(GlassQualityTier.PREMIUM, decision.quality)
    }

    @Test
    fun scrollingAndInteractiveSurfacesStayStandard() {
        val cases = listOf(
            GlassSurfaceRole.NAVIGATION to false,
            GlassSurfaceRole.CONTROL to false,
            GlassSurfaceRole.MODAL to false,
            GlassSurfaceRole.FOCAL to true,
        )

        cases.forEach { (role, scrolling) ->
            val decision = GlassRenderPolicy.resolve(
                role = role,
                environment = GlassRenderEnvironment(
                    apiLevel = 33,
                    backdropAvailable = true,
                    scrolling = scrolling,
                ),
            )

            assertEquals(GlassRenderPath.AGSL, decision.path)
            assertEquals(GlassQualityTier.STANDARD, decision.quality)
        }
    }

    @Test
    fun rejectsInvalidApiLevel() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            GlassRenderEnvironment(apiLevel = 0, backdropAvailable = false)
        }
    }
}
