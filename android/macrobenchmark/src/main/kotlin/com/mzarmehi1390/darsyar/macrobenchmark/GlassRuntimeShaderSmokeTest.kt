package com.mzarmehi1390.darsyar.macrobenchmark

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import com.mzarmehi1390.darsyar.core.graphics.GlassRuntimeShaderFactory
import com.mzarmehi1390.darsyar.core.graphics.GlassMaterialSpec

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
            GlassRuntimeShaderFactory.createAmbientBackdrop(widthPx = 96f, heightPx = 96f)
        assertNotNull("Ambient AGSL shader should be created.", ambientBackdrop)

        val refractiveSurface = GlassRuntimeShaderFactory.createRefractiveSurface(
            backdrop = ambientBackdrop,
            widthPx = 96f,
            heightPx = 96f,
            spec = GlassMaterialSpec(),
        )
        GlassRuntimeShaderFactory.setSurfaceOrigin(
            shader = refractiveSurface,
            xPx = 12f,
            yPx = 18f,
        )
        assertNotNull("Refractive AGSL shader should be created.", refractiveSurface)
    }
}
