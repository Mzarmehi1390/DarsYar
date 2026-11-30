package com.mzarmehi1390.darsyar.core.graphics

import org.junit.Assert.assertTrue
import org.junit.Test

class GlassShaderSourcesTest {
    @Test
    fun refractiveShaderRequiresAnExplicitBackdropInput() {
        assertTrue(GlassShaderSources.REFRACTIVE_SURFACE.contains("uniform shader backdrop;"))
        assertTrue(GlassShaderSources.REFRACTIVE_SURFACE.contains("backdrop.eval(origin + p + displacement)"))
    }

    @Test
    fun ambientBackdropAndSurfaceExposeTheirRequiredUniforms() {
        assertTrue(GlassShaderSources.AMBIENT_BACKDROP.contains("uniform float2 resolution;"))
        listOf("resolution", "origin", "refractionStrength", "tintAlpha", "specularIntensity", "tintColor")
            .forEach { uniform ->
                assertTrue(
                    "Missing shader uniform: $uniform",
                    GlassShaderSources.REFRACTIVE_SURFACE.contains("uniform") &&
                        GlassShaderSources.REFRACTIVE_SURFACE.contains(uniform),
                )
            }
    }
}
