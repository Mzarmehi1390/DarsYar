package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Solid app background.
 *
 * It follows the resolved theme, not the system setting: the previous version read
 * `isSystemInDarkTheme()`, so choosing the light theme while the phone was in dark
 * mode left the background dark behind light surfaces. Reading the colour scheme
 * keeps the whole app in one theme.
 */
@Composable
fun DarsYarBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    )
}
