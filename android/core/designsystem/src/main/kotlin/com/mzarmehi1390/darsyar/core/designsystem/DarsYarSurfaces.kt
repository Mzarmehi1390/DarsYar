package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Shared native Material dialog shell. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DarsYarAlertDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        DarsYarDialogSurface(
            modifier = modifier.fillMaxWidth().widthIn(min = DarsYarTokens.dialogMinWidth, max = DarsYarTokens.dialogMaxWidth).heightIn(max = DarsYarTokens.dialogMaxHeight),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(DarsYarTokens.dialogContentPadding),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.dialogContentSpacing),
            ) {
                title()
                text()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.dialogActionSpacing),
                ) {
                    Spacer(Modifier.weight(1f))
                    confirmButton()
                    dismissButton()
                }
            }
        }
    }
}
