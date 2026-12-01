package com.mzarmehi1390.darsyar.core.graphics

/**
 * AGSL programs for the controlled ambient-scene rendering spike.
 *
 * The glass program samples only the explicitly supplied ambient backdrop.
 * It does not claim to capture arbitrary Compose siblings.
 */
internal object GlassShaderSources {
    const val AMBIENT_BACKDROP = """
        uniform float2 resolution;

        half4 main(float2 p) {
            float2 uv = p / max(resolution, float2(1.0, 1.0));
            float2 a = uv - float2(0.18, 0.18);
            float2 b = uv - float2(0.82, 0.76);
            float glowA = exp(-dot(a, a) * 5.2);
            float glowB = exp(-dot(b, b) * 7.0);
            half3 base = half3(0.035, 0.075, 0.12);
            half3 color = base
                + half3(0.035, 0.16, 0.19) * glowA
                + half3(0.12, 0.075, 0.19) * glowB;
            color += half3(0.012, 0.026, 0.045) * (1.0 - uv.y);
            return half4(color, 1.0);
        }
    """

    const val REFRACTIVE_SURFACE = """
        uniform shader backdrop;
        uniform float2 resolution;
        uniform float2 backdropResolution;
        uniform float2 origin;
        uniform float refractionStrength;
        uniform float tintAlpha;
        uniform float specularIntensity;
        uniform float3 tintColor;

        half4 main(float2 p) {
            float2 safeResolution = max(resolution, float2(1.0, 1.0));
            float2 safeBackdropResolution = max(backdropResolution, float2(1.0, 1.0));
            float2 uv = p / safeResolution;
            float2 centered = uv - float2(0.5, 0.5);
            float2 normal = normalize(centered + float2(0.0001, 0.0001));
            float verticalCurve = sin(clamp(uv.y, 0.0, 1.0) * 3.14159265);
            float2 displacement = normal * verticalCurve * refractionStrength * 12.0;
            // Pixel coordinates end at dimension - 1; clamping to the
            // dimension itself can request a sample just beyond the final pixel.
            float2 maxSamplePosition = max(
                safeBackdropResolution - float2(1.0, 1.0),
                float2(0.0, 0.0)
            );
            float2 samplePosition = clamp(
                origin + p + displacement,
                float2(0.0, 0.0),
                maxSamplePosition
            );
            half4 transmitted = backdrop.eval(samplePosition);

            float edgeDistance = min(
                min(p.x, safeResolution.x - p.x),
                min(p.y, safeResolution.y - p.y)
            );
            float edge = 1.0 - smoothstep(0.0, 10.0, edgeDistance);
            float topSpecular = exp(-pow((uv.y - 0.055) * 26.0, 2.0));
            float lowerReflection = exp(-pow((uv.y - 0.94) * 15.0, 2.0));

            half3 tinted = mix(
                transmitted.rgb,
                half3(tintColor),
                clamp(tintAlpha, 0.0, 1.0)
            );
            tinted += half3(0.72, 0.84, 0.96)
                * (edge * specularIntensity * 0.24);
            tinted += half3(1.0, 1.0, 1.0)
                * (topSpecular * specularIntensity * 0.30);
            tinted += half3(0.46, 0.68, 0.82)
                * (lowerReflection * specularIntensity * 0.10);
            return half4(tinted, transmitted.a);
        }
    """
}
