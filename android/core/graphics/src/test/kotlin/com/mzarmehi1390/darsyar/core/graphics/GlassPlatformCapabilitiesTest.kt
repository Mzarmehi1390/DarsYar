package com.mzarmehi1390.darsyar.core.graphics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassPlatformCapabilitiesTest {
    @Test
    fun apiBelow31UsesSolidFallback() {
        val capabilities = GlassPlatformCapabilities.fromSdkInt(30)

        assertFalse(capabilities.supportsRenderEffect)
        assertFalse(capabilities.supportsRuntimeShader)
        assertEquals(
            GlassRenderPath.SOLID_FALLBACK,
            capabilities.resolveRenderPath(backdropCaptured = true),
        )
    }

    @Test
    fun api31And32CanUseRenderEffectWhenBackdropExists() {
        (31..32).forEach { apiLevel ->
            val capabilities = GlassPlatformCapabilities.fromSdkInt(apiLevel)

            assertTrue(capabilities.supportsRenderEffect)
            assertFalse(capabilities.supportsRuntimeShader)
            assertEquals(
                GlassRenderPath.RENDER_EFFECT,
                capabilities.resolveRenderPath(backdropCaptured = true),
            )
        }
    }

    @Test
    fun api33AndAbovePreferAgslWhenBackdropExists() {
        val capabilities = GlassPlatformCapabilities.fromSdkInt(33)

        assertTrue(capabilities.supportsRuntimeShader)
        assertEquals(
            GlassRenderPath.AGSL,
            capabilities.resolveRenderPath(backdropCaptured = true),
        )
    }

    @Test
    fun missingBackdropAlwaysUsesSafeFallback() {
        val capabilities = GlassPlatformCapabilities.fromSdkInt(37)

        assertEquals(
            GlassRenderPath.SOLID_FALLBACK,
            capabilities.resolveRenderPath(backdropCaptured = false),
        )
    }

    @Test
    fun materialSpecRejectsInvalidOpticalValues() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            GlassMaterialSpec(refractionStrength = 1.1f)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            GlassMaterialSpec(cornerRadiusDp = -1f)
        }
    }
}
