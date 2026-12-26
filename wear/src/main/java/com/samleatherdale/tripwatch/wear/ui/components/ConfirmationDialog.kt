package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.wear.R
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.dialog.Alert
import com.samleatherdale.tripwatch.wear.ui.theme.success

@Composable
fun ConfirmationDialog(
    title: @Composable ColumnScope.() -> Unit,
    message: @Composable ColumnScope.() -> Unit,
    onClose: (result: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showDismiss: Boolean = true,
    showConfirm: Boolean = true,
) {
    Alert(
        contentPadding =
            PaddingValues(start = 10.dp, end = 10.dp, top = 32.dp, bottom = 32.dp),
        title = title,
        message = message,
        modifier = modifier
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                if (showDismiss) {
                    Button(
                        onClick = { onClose(false) },
                        colors = ButtonDefaults.buttonColors(MaterialTheme.colors.error),
                    ) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = stringResource(R.string.action_no))
                    }
                }
                if (showConfirm) {
                    Button(
                        onClick = { onClose(true) },
                        colors = ButtonDefaults.buttonColors(MaterialTheme.colors.success),
                    ) {
                        Icon(imageVector = Icons.Filled.Check, contentDescription = stringResource(R.string.action_yes))
                    }
                }
            }
        }
    }
}