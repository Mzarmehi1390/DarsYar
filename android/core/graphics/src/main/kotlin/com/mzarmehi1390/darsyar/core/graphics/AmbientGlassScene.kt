package com.mzarmehi1390.darsyar.core.graphics

import android.annotation.SuppressLint
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

@SuppressLint("NewApi")
private class GlassSceneState(
    val backdrop: android.graphics.RuntimeShader?,
    val size: IntSize,
) {
    var rootOrigin by mutableStateOf(Offset.Zero)
}

private val LocalGlassScene = compositionLocalOf<GlassSceneState?> { null }

/**
 * Provides a bounded, deterministic ambient backdrop for glass surfaces.
 *
 * The backdrop is explicitly drawn by this scene and passed to its child
 * surfaces. It is not a capture of arbitrary composables or window content.
 * Devices below API 33 use the supplied opaque scene fallback.
 */
@SuppressLint("NewApi")
@Composable
fun AmbientGlassScene(
    modifier: Modifier = Modifier,
    fallbackColor: Color = Color(0xFF101E2D),
    content: @Composable BoxScope.() -> Unit,
) {
    var sceneSize by remember { mutableStateOf(IntSize.Zero) }
    val supportsAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val backdrop = remember(sceneSize, supportsAgsl) {
        if (supportsAgsl && sceneSize.width > 0 && sceneSize.height > 0) {
            GlassRuntimeShaderFactory.createAmbientBackdrop(
                sceneSize.width.toFloat(),
                sceneSize.height.toFloat(),
            )
        } else {
            null
        }
    }
    val scene = remember(backdrop, sceneSize) { GlassSceneState(backdrop, sceneSize) }
    val backgroundPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }

    Box(
        modifier = modifier
            .onSizeChanged { sceneSize = it }
            .onGloballyPositioned { scene.rootOrigin = it.positionInRoot() },
    ) {
        Canvas(Modifier.matchParentSize()) {
            val shader = scene.backdrop
            if (shader == null) {
                drawRect(fallbackColor)
            } else {
                drawIntoCanvas { canvas ->
                    backgroundPaint.shader = shader
                    canvas.nativeCanvas.drawRect(
                        0f,
                        0f,
                        size.width,
                        size.height,
                        backgroundPaint,
                    )
                }
            }
        }
        CompositionLocalProvider(LocalGlassScene provides scene) {
            content()
        }
    }
}

/**
 * Draws a rounded glass material over the scene's explicit backdrop.
 *
 * Child content is laid out and hit-tested normally above the material.
 * API levels below 33, and surfaces outside [AmbientGlassScene], receive a
 * restrained solid fallback rather than a misleading blur-only effect.
 */
@SuppressLint("NewApi")
@Composable
fun AmbientGlassSurface(
    modifier: Modifier = Modifier,
    spec: GlassMaterialSpec = GlassMaterialSpec(),
    tintColor: Color = Color(0xFFB8D7EE),
    fallbackColor: Color = Color(0xFF34495E),
    content: @Composable BoxScope.() -> Unit,
) {
    val scene = LocalGlassScene.current
    var surfaceSize by remember { mutableStateOf(IntSize.Zero) }
    var surfaceRootPosition by remember { mutableStateOf(Offset.Zero) }
    val sceneRootOrigin = scene?.rootOrigin ?: Offset.Zero
    val surfaceOrigin = surfaceRootPosition - sceneRootOrigin
    val supportsAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val shader = remember(scene?.backdrop, scene?.size, surfaceSize, spec, tintColor, supportsAgsl) {
        val backdrop = scene?.backdrop
        val sceneSize = scene?.size
        if (
            supportsAgsl &&
            backdrop != null &&
            sceneSize != null &&
            surfaceSize.width > 0 &&
            surfaceSize.height > 0
        ) {
            GlassRuntimeShaderFactory.createRefractiveSurface(
                backdrop = backdrop,
                widthPx = surfaceSize.width.toFloat(),
                heightPx = surfaceSize.height.toFloat(),
                backdropWidthPx = sceneSize.width.toFloat(),
                backdropHeightPx = sceneSize.height.toFloat(),
                spec = spec,
                tintRed = tintColor.red,
                tintGreen = tintColor.green,
                tintBlue = tintColor.blue,
            )
        } else {
            null
        }
    }
    val surfacePaint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }

    SideEffect {
        if (shader != null) {
            GlassRuntimeShaderFactory.setSurfaceOrigin(
                shader,
                surfaceOrigin.x,
                surfaceOrigin.y,
            )
        }
    }

    val shape = RoundedCornerShape(spec.cornerRadiusDp.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .onSizeChanged { surfaceSize = it }
            .onGloballyPositioned { coordinates ->
                surfaceRootPosition = coordinates.positionInRoot()
            },
    ) {
        Canvas(Modifier.matchParentSize()) {
            val activeShader = shader
            if (activeShader == null) {
                drawRoundRect(
                    color = fallbackColor.copy(alpha = maxOf(spec.tintAlpha, 0.16f)),
                    cornerRadius = CornerRadius(spec.cornerRadiusDp.dp.toPx()),
                )
                drawRoundRect(
                    color = tintColor.copy(alpha = 0.22f),
                    cornerRadius = CornerRadius(spec.cornerRadiusDp.dp.toPx()),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                )
            } else {
                drawIntoCanvas { canvas ->
                    surfacePaint.shader = activeShader
                    val radius = spec.cornerRadiusDp.dp.toPx()
                    canvas.nativeCanvas.drawRoundRect(
                        RectF(0f, 0f, size.width, size.height),
                        radius,
                        radius,
                        surfacePaint,
                    )
                }
            }
        }
        content()
    }
}
