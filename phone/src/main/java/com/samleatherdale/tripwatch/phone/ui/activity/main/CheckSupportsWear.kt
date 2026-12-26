package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.phone.R
import com.samleatherdale.tripwatch.phone.ui.components.CenterColumn

@Composable
fun CheckSupportsWear(
    doCheck: suspend () -> Any,
    onExit: () -> Unit,

    content: @Composable () -> Unit,
) {
    var supportsWear by remember { mutableStateOf<Boolean?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        supportsWear = try {
            val _ = doCheck()
            true
        } catch (e: Exception) {
            error = e.localizedMessage
            Log.e(MainActivity.TAG, "Error getting capabilities: $e")
            false
        }
    }

    when (supportsWear) {
        null -> {
            CenterColumn {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        true -> {
            content()
        }

        else -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text(stringResource(R.string.wear_unsupported_title)) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(stringResource(R.string.wear_unsupported_requires))
                        Text(stringResource(R.string.wear_unsupported_services))
                        Text(stringResource(R.string.wear_unsupported_play_services))
                        error?.let {
                            Text(
                                stringResource(R.string.wear_unsupported_error, it),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Text(stringResource(R.string.wear_unsupported_exit))
                    }
                },
                confirmButton = {
                    TextButton(onClick = onExit) {
                        Text(stringResource(R.string.wear_unsupported_exit_action))
                    }
                }
            )
        }
    }
}

@Preview
@Composable
private fun CheckSupportWearPreview() {
    CheckSupportsWear(
        doCheck = {
            throw Exception("Test")
        },
        onExit = { },
        content = { }
    )
}