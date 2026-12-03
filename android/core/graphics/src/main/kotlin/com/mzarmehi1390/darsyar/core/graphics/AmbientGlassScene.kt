package com.mzarmehi1390.darsyar.core.graphics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Lightweight compatibility surface used by existing feature screens.
 *
 * The former AGSL/backdrop renderer has intentionally been removed. This
 * implementation uses ordinary Compose drawing only: no shader, blur,
 * bitmap capture, nested-scroll observer, or per-surface render state.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun AmbientGlassScene(
    modifier: Modifier = Modifier,
    fallbackColor: Color = Color(0xFFF4F5F7),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.background(fallbackColor), content = content)
}

/**
 * Legacy API retained while feature screens migrate to semantic design-system
 * components. It now renders a plain native surface with a subtle outline.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun AmbientGlassSurface(
    modifier: Modifier = Modifier,
    spec: GlassMaterialSpec = GlassMaterialSpec(),
    role: GlassSurfaceRole = GlassSurfaceRole.CONTROL,
    isScrolling: Boolean = false,
    tintColor: Color = Color(0xFFB8D7EE),
    fallbackColor: Color = Color(0xFFF8F9FB),
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(spec.cornerRadiusDp.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(fallbackColor)
            .border(1.dp, tintColor.copy(alpha = 0.12f), shape),
        content = content,
    )
}
