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
        require(widthPx.isFinite() && widthPx > 0f && heightPx.isFinite() && heightPx > 0f) {
            "Backdrop dimensions must be finite and positive."
        }
        return RuntimeShader(GlassShaderSources.AMBIENT_BACKDROP).apply {
            setFloatUniform("resolution", widthPx, heightPx)
        }
    }

    fun createRefractiveSurface(
        backdrop: Shader,
        widthPx: Float,
        heightPx: Float,
        backdropWidthPx: Float = widthPx,
        backdropHeightPx: Float = heightPx,
        spec: GlassMaterialSpec = GlassMaterialSpec(),
        tintRed: Float = 0.72f,
        tintGreen: Float = 0.84f,
        tintBlue: Float = 0.94f,
    ): RuntimeShader {
        require(widthPx.isFinite() && widthPx > 0f && heightPx.isFinite() && heightPx > 0f) {
            "Surface dimensions must be finite and positive."
        }
        require(
            backdropWidthPx.isFinite() && backdropWidthPx > 0f &&
                backdropHeightPx.isFinite() && backdropHeightPx > 0f
        ) {
            "Backdrop dimensions must be finite and positive."
        }
        require(
            tintRed.isFinite() && tintRed in 0f..1f &&
                tintGreen.isFinite() && tintGreen in 0f..1f &&
                tintBlue.isFinite() && tintBlue in 0f..1f
        ) {
            "Tint channels must be finite values between 0 and 1."
        }
        return RuntimeShader(GlassShaderSources.REFRACTIVE_SURFACE).apply {
            setInputShader("backdrop", backdrop)
            setFloatUniform("resolution", widthPx, heightPx)
            setFloatUniform("backdropResolution", backdropWidthPx, backdropHeightPx)
            setFloatUniform("origin", 0f, 0f)
            setFloatUniform("refractionStrength", spec.refractionStrength)
            setFloatUniform("tintAlpha", spec.tintAlpha)
            setFloatUniform("specularIntensity", spec.specularIntensity)
            setFloatUniform("tintColor", tintRed, tintGreen, tintBlue)
        }
    }

    fun setSurfaceOrigin(shader: RuntimeShader, xPx: Float, yPx: Float) {
        require(xPx.isFinite() && yPx.isFinite()) {
            "Surface origin coordinates must be finite."
        }
        shader.setFloatUniform("origin", xPx, yPx)
    }
}
