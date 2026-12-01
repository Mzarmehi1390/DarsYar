package com.mzarmehi1390.darsyar.core.graphics

/**
 * Runtime capabilities available to the Liquid Glass renderer.
 *
 * AGSL RuntimeShader is available from API 33. RenderEffect is available from
 * API 31. Neither API captures sibling composables automatically: a renderer
 * must receive an actual backdrop before selecting an effect-based path.
 */
data class GlassPlatformCapabilities private constructor(
    val apiLevel: Int,
) {
    val supportsRenderEffect: Boolean get() = apiLevel >= 31
    val supportsRuntimeShader: Boolean get() = apiLevel >= 33

    fun resolveRenderPath(backdropCaptured: Boolean): GlassRenderPath {
        if (!backdropCaptured) return GlassRenderPath.SOLID_FALLBACK
        return when {
            supportsRuntimeShader -> GlassRenderPath.AGSL
            supportsRenderEffect -> GlassRenderPath.RENDER_EFFECT
            else -> GlassRenderPath.SOLID_FALLBACK
        }
    }

    companion object {
        fun fromSdkInt(apiLevel: Int): GlassPlatformCapabilities {
            require(apiLevel >= 1) { "Android API level must be positive." }
            return GlassPlatformCapabilities(apiLevel)
        }
    }
}

enum class GlassRenderPath {
    SOLID_FALLBACK,
    RENDER_EFFECT,
    AGSL,
}

/**
 * Shared optical-material parameters. These values describe the material;
 * they do not imply that backdrop capture or refraction is already active.
 */
data class GlassMaterialSpec(
    val tintAlpha: Float = 0.18f,
    val refractionStrength: Float = 0.24f,
    val specularIntensity: Float = 0.16f,
    val cornerRadiusDp: Float = 24f,
) {
    init {
        require(tintAlpha in 0f..1f) { "Tint alpha must be between 0 and 1." }
        require(refractionStrength in 0f..1f) {
            "Refraction strength must be between 0 and 1."
        }
        require(specularIntensity in 0f..1f) {
            "Specular intensity must be between 0 and 1."
        }
        require(cornerRadiusDp.isFinite() && cornerRadiusDp >= 0f) {
            "Corner radius must be finite and cannot be negative."
        }
    }
}
