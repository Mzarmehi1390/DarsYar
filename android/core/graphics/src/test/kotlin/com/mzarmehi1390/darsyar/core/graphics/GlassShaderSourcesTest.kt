package com.mzarmehi1390.darsyar.core.graphics

import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassShaderSourcesTest {
    @Test
    fun refractiveShaderRequiresAnExplicitBackdropInput() {
        assertTrue(GlassShaderSources.REFRACTIVE_SURFACE.contains("uniform shader backdrop;"))
        assertTrue(GlassShaderSources.REFRACTIVE_SURFACE.contains("backdrop.eval(origin + p + displacement)"))
    }

    @Test
    fun ambientBackdropAndSurfaceDeclareEveryRequiredUniformWithItsType() {
        assertTrue(GlassShaderSources.AMBIENT_BACKDROP.contains("uniform float2 resolution;"))

        val expectedUniforms = listOf(
            "uniform float2 resolution;",
            "uniform float2 origin;",
            "uniform float refractionStrength;",
            "uniform float tintAlpha;",
            "uniform float specularIntensity;",
            "uniform float3 tintColor;",
        )
        expectedUniforms.forEach { declaration ->
            assertTrue(
                "Missing or incorrectly typed shader declaration: $declaration",
                GlassShaderSources.REFRACTIVE_SURFACE.contains(declaration),
            )
        }
    }

    @Test
    fun materialSpecRejectsNonFiniteOpticalParameters() {
        assertThrows(IllegalArgumentException::class.java) {
            GlassMaterialSpec(tintAlpha = Float.NaN)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassMaterialSpec(refractionStrength = Float.POSITIVE_INFINITY)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassMaterialSpec(specularIntensity = Float.NEGATIVE_INFINITY)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassMaterialSpec(cornerRadiusDp = Float.POSITIVE_INFINITY)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassMaterialSpec(cornerRadiusDp = Float.NaN)
        }
    }
}
