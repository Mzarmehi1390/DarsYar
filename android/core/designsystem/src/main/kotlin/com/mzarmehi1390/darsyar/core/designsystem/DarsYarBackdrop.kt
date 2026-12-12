package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A calm, solid backdrop. With the neumorphic finish every surface is opaque and
 * carved from the same material, so the background stays a single quiet colour:
 * gradients behind cards previously hurt icon and text readability.
 */
@Composable
fun DarsYarBackdrop(modifier: Modifier = Modifier) {
    val background = androidx.compose.material3.MaterialTheme.colorScheme.background
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(background)
    }
}
