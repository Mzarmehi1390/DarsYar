package com.mzarmehi1390.darsyar.core.graphics

/**
 * Semantic role of a glass surface. Roles let the renderer reserve its
 * highest visual quality for a small number of stable focal surfaces.
 */
enum class GlassSurfaceRole {
    NAVIGATION,
    CONTROL,
    FOCAL,
    MODAL,
}

/** Visual/performance tier selected for a surface in the current environment. */
enum class GlassQualityTier {
    SOLID_FALLBACK,
    STANDARD,
    PREMIUM,
}

/**
 * Runtime conditions that materially affect the cost or accessibility of glass.
 *
 * The caller supplies platform state; this policy remains Android-framework
 * independent and can therefore be unit-tested on the JVM.
 */
data class GlassRenderEnvironment(
    val apiLevel: Int,
    val backdropAvailable: Boolean,
    val lowRamDevice: Boolean = false,
    val powerSaveMode: Boolean = false,
    val reduceTransparency: Boolean = false,
    val scrolling: Boolean = false,
) {
    init {
        require(apiLevel >= 1) { "Android API level must be positive." }
    }
}

data class GlassRenderDecision(
    val path: GlassRenderPath,
    val quality: GlassQualityTier,
)

/**
 * Selects a truthful, bounded rendering path instead of enabling expensive
 * effects solely because an API happens to exist.
 *
 * The current native engine implements AGSL against its explicit ambient
 * backdrop. It does not yet implement arbitrary-content backdrop capture,
 * so RenderEffect availability alone must not enable a refractive surface.
 */
object GlassRenderPolicy {
    fun resolve(
        role: GlassSurfaceRole,
        environment: GlassRenderEnvironment,
    ): GlassRenderDecision {
        val canRenderAgsl =
            environment.apiLevel >= 33 &&
                environment.backdropAvailable &&
                !environment.reduceTransparency &&
                !environment.lowRamDevice &&
                !environment.powerSaveMode

        if (!canRenderAgsl) {
            return GlassRenderDecision(
                path = GlassRenderPath.SOLID_FALLBACK,
                quality = GlassQualityTier.SOLID_FALLBACK,
            )
        }

        val quality = when {
            role == GlassSurfaceRole.FOCAL && !environment.scrolling ->
                GlassQualityTier.PREMIUM
            else -> GlassQualityTier.STANDARD
        }

        return GlassRenderDecision(
            path = GlassRenderPath.AGSL,
            quality = quality,
        )
    }
}
