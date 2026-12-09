package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Solid app background.
 *
 * The previous version painted a diagonal gradient with three colour glows. A study
 * companion reads better on a flat, quiet surface: no lighting, no halo behind the
 * content, and the same tone on every screen so switching tabs never flashes.
 */
@Composable
fun DarsYarBackdrop(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (darkTheme) DarsYarTokens.darkBackground else DarsYarTokens.lightBackground,
            ),
    )
}
