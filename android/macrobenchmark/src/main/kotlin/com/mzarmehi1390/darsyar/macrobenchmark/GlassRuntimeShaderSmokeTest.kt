package com.mzarmehi1390.darsyar.macrobenchmark

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mzarmehi1390.darsyar.core.graphics.GlassMaterialSpec
import com.mzarmehi1390.darsyar.core.graphics.GlassRuntimeShaderFactory
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Exercises Android's real AGSL RuntimeShader implementation on the emulator.
 *
 * Constructing RuntimeShader compiles its AGSL program on the device. We do
 * not draw it into a software Bitmap: RuntimeShader is a hardware-rendering
 * feature, and a software Canvas would test an unsupported rendering path.
 */
@RunWith(AndroidJUnit4::class)
class GlassRuntimeShaderSmokeTest {

    @Test
    fun ambientAndRefractivePrograms_compileOnSupportedAndroidRuntime() {
        assumeTrue(
            "AGSL RuntimeShader requires Android 13 (API 33) or newer.",
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        )

        val ambientBackdrop =
            GlassRuntimeShaderFactory.createAmbientBackdrop(widthPx = 240f, heightPx = 320f)
        assertNotNull("Ambient AGSL shader should be created.", ambientBackdrop)

        val refractiveSurface = GlassRuntimeShaderFactory.createRefractiveSurface(
            backdrop = ambientBackdrop,
            widthPx = 96f,
            heightPx = 96f,
            backdropWidthPx = 240f,
            backdropHeightPx = 320f,
            spec = GlassMaterialSpec(),
        )
        GlassRuntimeShaderFactory.setSurfaceOrigin(
            shader = refractiveSurface,
            xPx = 12f,
            yPx = 18f,
        )
        assertNotNull("Refractive AGSL shader should be created.", refractiveSurface)
    }

    @Test
    fun shaderFactory_rejectsNonFiniteDimensionsAndCoordinates() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)

        assertThrows(IllegalArgumentException::class.java) {
            GlassRuntimeShaderFactory.createAmbientBackdrop(Float.POSITIVE_INFINITY, 96f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassRuntimeShaderFactory.createAmbientBackdrop(96f, Float.NaN)
        }

        val backdrop = GlassRuntimeShaderFactory.createAmbientBackdrop(96f, 96f)
        val surface = GlassRuntimeShaderFactory.createRefractiveSurface(
            backdrop = backdrop,
            widthPx = 96f,
            heightPx = 96f,
        )
        assertThrows(IllegalArgumentException::class.java) {
            GlassRuntimeShaderFactory.setSurfaceOrigin(surface, Float.NaN, 0f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassRuntimeShaderFactory.setSurfaceOrigin(surface, 0f, Float.NEGATIVE_INFINITY)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassRuntimeShaderFactory.createRefractiveSurface(
                backdrop = backdrop,
                widthPx = 96f,
                heightPx = 0f,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassRuntimeShaderFactory.createRefractiveSurface(
                backdrop = backdrop,
                widthPx = 96f,
                heightPx = 96f,
                backdropWidthPx = Float.POSITIVE_INFINITY,
            )
        }
    }

    @Test
    fun shaderFactory_rejectsNonFiniteTintChannels() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)

        val backdrop = GlassRuntimeShaderFactory.createAmbientBackdrop(96f, 96f)
        assertThrows(IllegalArgumentException::class.java) {
            GlassRuntimeShaderFactory.createRefractiveSurface(
                backdrop = backdrop,
                widthPx = 96f,
                heightPx = 96f,
                tintRed = Float.NaN,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassRuntimeShaderFactory.createRefractiveSurface(
                backdrop = backdrop,
                widthPx = 96f,
                heightPx = 96f,
                tintGreen = 1.01f,
            )
        }
    }
}
