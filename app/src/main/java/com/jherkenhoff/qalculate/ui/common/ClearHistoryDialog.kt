package com.jherkenhoff.qalculate.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.jherkenhoff.qalculate.R

@Composable
fun ClearHistoryDialog(
    onClearHistoryClick: () -> Unit,
    onDismissRequest: () -> Unit
) {
    AlertDialog(
        icon = {
            Icon(Icons.Default.Delete, contentDescription = null)
        },
        title = {
            Text(text = stringResource(R.string.clear_history_dialog_title))
        },
        text = {
            Text(text = stringResource(R.string.clear_history_dialog_text))
        },
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                    onClearHistoryClick()
                }
            ) {
                Text(stringResource(R.string.dialog_clear_button))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest
            ) {
                Text(stringResource(R.string.dialog_cancel_button))
            }
        }
    )
}
