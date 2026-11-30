package com.mzarmehi1390.darsyar.core.graphics

import android.annotation.TargetApi
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build

/**
 * Creates shaders for a bounded, deterministic ambient backdrop.
 *
 * Callers must draw the ambient shader as the scene background and pass that
 * exact shader to [createRefractiveSurface]. The surface samples scene-space
 * pixels using [setSurfaceOrigin]; it never captures its own output.
 */
@TargetApi(Build.VERSION_CODES.TIRAMISU)
object GlassRuntimeShaderFactory {
    fun createAmbientBackdrop(widthPx: Float, heightPx: Float): RuntimeShader {
        require(widthPx > 0f && heightPx > 0f)
        return RuntimeShader(GlassShaderSources.AMBIENT_BACKDROP).apply {
            setFloatUniform("resolution", widthPx, heightPx)
        }
    }

    fun createRefractiveSurface(
        backdrop: Shader,
        widthPx: Float,
        heightPx: Float,
        spec: GlassMaterialSpec = GlassMaterialSpec(),
        tintRed: Float = 0.72f,
        tintGreen: Float = 0.84f,
        tintBlue: Float = 0.94f,
    ): RuntimeShader {
        require(widthPx > 0f && heightPx > 0f)
        require(tintRed in 0f..1f && tintGreen in 0f..1f && tintBlue in 0f..1f)
        return RuntimeShader(GlassShaderSources.REFRACTIVE_SURFACE).apply {
            setInputShader("backdrop", backdrop)
            setFloatUniform("resolution", widthPx, heightPx)
            setFloatUniform("origin", 0f, 0f)
            setFloatUniform("refractionStrength", spec.refractionStrength)
            setFloatUniform("tintAlpha", spec.tintAlpha)
            setFloatUniform("specularIntensity", spec.specularIntensity)
            setFloatUniform("tintColor", tintRed, tintGreen, tintBlue)
        }
    }

    fun setSurfaceOrigin(shader: RuntimeShader, xPx: Float, yPx: Float) {
        shader.setFloatUniform("origin", xPx, yPx)
    }
}
