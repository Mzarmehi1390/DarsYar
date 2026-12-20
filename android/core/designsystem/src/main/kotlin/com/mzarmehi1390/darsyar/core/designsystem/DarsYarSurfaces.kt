package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Shared dialog: one [DarsYarModal] surface, a body that scrolls on its own and
 * an action row that stays in place.
 *
 * Long bodies scroll here by default; content with its own list can opt out to
 * avoid nested scroll areas.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DarsYarAlertDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    scrollBodyContent: Boolean = true,
) {
    val bodyScrollState = rememberScrollState()
    DarsYarModal(onDismissRequest = onDismissRequest, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.dialogContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.dialogContentSpacing),
        ) {
            title()
            // The title and the action row stay visible; only this body scrolls.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = DarsYarTokens.dialogBodyMaxHeight)
                    .then(
                        if (scrollBodyContent) Modifier.verticalScroll(bodyScrollState) else Modifier,
                    ),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.dialogContentSpacing),
            ) {
                text()
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    DarsYarTokens.dialogActionSpacing,
                    Alignment.End,
                ),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.dialogActionSpacing),
            ) {
                confirmButton()
                dismissButton()
            }
        }
    }
}
