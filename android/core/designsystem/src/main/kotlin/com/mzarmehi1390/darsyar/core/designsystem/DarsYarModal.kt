package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Tone of the modal the content is drawn in, or null outside a modal.
 *
 * Every card inside a modal paints this tone instead of a lighter surface
 * colour, so the modal reads as one flat surface rather than a rounded shell
 * holding a second, paler panel.
 */
val LocalDarsYarModalSurfaceColor = staticCompositionLocalOf<Color?> { null }

/**
 * The app's one modal shell.
 *
 * The dialog window stays transparent, and the [Surface] below is the only
 * layer that paints: nothing sits between it and its content, so no white strip
 * can appear around the rounded card or inside it. The window keeps the
 * platform's own dim and outside-tap dismissal and still wraps its content, so
 * the system keeps resizing it for the keyboard.
 */
@Composable
fun DarsYarModal(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val shape = RoundedCornerShape(DarsYarTokens.dialogCornerRadius)
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = DarsYarTokens.dialogScreenMargin,
                    vertical = DarsYarTokens.dialogScreenVerticalMargin,
                ),
            contentAlignment = Alignment.Center,
        ) {
            // The card never grows past the room the window has, so a long body
            // scrolls inside the card instead of pushing the actions off-screen.
            val maxCardHeight = maxHeight
            CompositionLocalProvider(LocalDarsYarModalSurfaceColor provides containerColor) {
                Surface(
                    modifier = modifier
                        .widthIn(min = DarsYarTokens.dialogMinWidth, max = DarsYarTokens.dialogMaxWidth)
                        .fillMaxWidth()
                        .heightIn(max = maxCardHeight),
                    shape = shape,
                    color = containerColor,
                    tonalElevation = 0.dp,
                    shadowElevation = DarsYarTokens.dialogElevation,
                ) {
                    Column(Modifier.fillMaxWidth(), content = content)
                }
            }
        }
    }
}
