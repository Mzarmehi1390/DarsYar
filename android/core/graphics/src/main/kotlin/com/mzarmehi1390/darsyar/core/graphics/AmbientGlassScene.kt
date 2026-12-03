package com.mzarmehi1390.darsyar.core.graphics

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.os.PowerManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp

@SuppressLint("NewApi")
private class GlassSceneState(
    val backdrop: android.graphics.RuntimeShader?,
    val size: IntSize,
    val environment: GlassRenderEnvironment,
) {
    var rootOrigin by mutableStateOf(Offset.Zero)
    var scrolling by mutableStateOf(false)
}

private val LocalGlassScene = compositionLocalOf<GlassSceneState?> { null }

/** Debounces the end of drag-based scrolling when no fling callback follows. */
private class GlassScrollSettleController {
    private var settleJob: Job? = null

    fun schedule(scope: CoroutineScope, onSettled: () -> Unit) {
        settleJob?.cancel()
        settleJob = scope.launch {
            delay(180)
            onSettled()
            settleJob = null
        }
    }

    fun cancel() {
        settleJob?.cancel()
        settleJob = null
    }
}

/**
 * Provides one bounded ambient backdrop shared by all descendant glass surfaces.
 * It never captures arbitrary Compose siblings or creates per-card bitmaps.
 */
@SuppressLint("NewApi")
@Composable
fun AmbientGlassScene(
    modifier: Modifier = Modifier,
    fallbackColor: Color = Color(0xFF101E2D),
    reduceTransparency: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val context = LocalContext.current.applicationContext
    val activityManager = remember(context) {
        context.getSystemService(ActivityManager::class.java)
    }
    val powerManager = remember(context) {
        context.getSystemService(PowerManager::class.java)
    }
    val lowRamDevice = activityManager?.isLowRamDevice == true
    var powerSaveMode by remember(powerManager) {
        mutableStateOf(powerManager?.isPowerSaveMode == true)
    }

    DisposableEffect(context, powerManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == PowerManager.ACTION_POWER_SAVE_MODE_CHANGED) {
                    powerSaveMode = powerManager?.isPowerSaveMode == true
                }
            }
        }
        val filter = IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }
        onDispose { context.unregisterReceiver(receiver) }
    }

    var sceneSize by remember { mutableStateOf(IntSize.Zero) }
    val supportsAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val environment = remember(
        supportsAgsl,
        lowRamDevice,
        powerSaveMode,
        reduceTransparency,
    ) {
        GlassRenderEnvironment(
            apiLevel = Build.VERSION.SDK_INT,
            backdropAvailable = false,
            lowRamDevice = lowRamDevice,
            powerSaveMode = powerSaveMode,
            reduceTransparency = reduceTransparency,
        )
    }
    val backdrop = remember(sceneSize, supportsAgsl, lowRamDevice, powerSaveMode, reduceTransparency) {
        if (
            supportsAgsl &&
            !lowRamDevice &&
            !powerSaveMode &&
            !reduceTransparency &&
            sceneSize.width > 0 &&
            sceneSize.height > 0
        ) {
            GlassRuntimeShaderFactory.createAmbientBackdrop(
                sceneSize.width.toFloat(),
                sceneSize.height.toFloat(),
            )
        } else {
            null
        }
    }
    val scene = remember(backdrop, sceneSize, environment) {
        GlassSceneState(backdrop, sceneSize, environment)
    }
    // Observe nested scroll events once at the shared scene boundary. This
    // automatically downgrades every descendant glass surface while content
    // is moving, without wiring individual LazyLists or capturing bitmaps.
    val scrollScope = rememberCoroutineScope()
    val scrollSettleController = remember(scene) { GlassScrollSettleController() }
    DisposableEffect(scrollSettleController) {
        onDispose { scrollSettleController.cancel() }
    }
    val scrollConnection = remember(scene, scrollScope, scrollSettleController) {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource,
            ): Offset {
                scene.scrolling = true
                scrollSettleController.schedule(scrollScope) { scene.scrolling = false }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                scrollSettleController.cancel()
                scene.scrolling = false
                return Velocity.Zero
            }
        }
    }
    val backgroundPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }

    Box(
        modifier = modifier
            .nestedScroll(scrollConnection)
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
                    canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, backgroundPaint)
                }
            }
        }
        CompositionLocalProvider(LocalGlassScene provides scene) {
            content()
        }
    }
}

/**
 * Draws a refractive material against the scene's single explicit backdrop.
 * A policy-selected solid fallback is used when AGSL is unavailable or costly.
 */
@SuppressLint("NewApi")
@Composable
fun AmbientGlassSurface(
    modifier: Modifier = Modifier,
    spec: GlassMaterialSpec = GlassMaterialSpec(),
    role: GlassSurfaceRole = GlassSurfaceRole.CONTROL,
    isScrolling: Boolean = false,
    tintColor: Color = Color(0xFFB8D7EE),
    fallbackColor: Color = Color(0xFF34495E),
    content: @Composable BoxScope.() -> Unit,
) {
    val scene = LocalGlassScene.current
    var surfaceSize by remember { mutableStateOf(IntSize.Zero) }
    var surfaceRootPosition by remember { mutableStateOf(Offset.Zero) }
    val sceneRootOrigin = scene?.rootOrigin ?: Offset.Zero
    val surfaceOrigin = surfaceRootPosition - sceneRootOrigin
    val environment = scene?.environment?.copy(
        backdropAvailable = scene.backdrop != null,
        scrolling = isScrolling || scene.scrolling,
    ) ?: GlassRenderEnvironment(
        apiLevel = Build.VERSION.SDK_INT,
        backdropAvailable = false,
        reduceTransparency = true,
        scrolling = isScrolling,
    )
    val decision = remember(scene?.backdrop, environment, role) {
        GlassRenderPolicy.resolve(role, environment)
    }
    val effectiveSpec = remember(spec, decision.quality) {
        when (decision.quality) {
            GlassQualityTier.PREMIUM -> spec
            GlassQualityTier.STANDARD -> spec.copy(
                refractionStrength = minOf(spec.refractionStrength, 0.16f),
                specularIntensity = minOf(spec.specularIntensity, 0.12f),
            )
            GlassQualityTier.SOLID_FALLBACK -> spec
        }
    }
    val shader = remember(
        scene?.backdrop,
        scene?.size,
        surfaceSize,
        effectiveSpec,
        tintColor,
        decision,
    ) {
        val backdrop = scene?.backdrop
        val sceneSize = scene?.size
        if (
            decision.path == GlassRenderPath.AGSL &&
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
                spec = effectiveSpec,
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
            GlassRuntimeShaderFactory.setSurfaceOrigin(shader, surfaceOrigin.x, surfaceOrigin.y)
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
