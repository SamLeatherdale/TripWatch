package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import com.samleatherdale.tripwatch.common.util.getLastViewedVersion
import com.samleatherdale.tripwatch.common.util.getNewVersionMessages
import com.samleatherdale.tripwatch.phone.BuildConfig
import com.samleatherdale.tripwatch.phone.PhoneApp
import com.samleatherdale.tripwatch.phone.util.dataStore
import com.samleatherdale.tripwatch.phone.util.getLaunchedVersionCode
import com.samleatherdale.tripwatch.phone.util.setLaunchedVersionCode

@Composable
fun WhatsNewModal() {
    val show = remember { mutableStateOf(true) }
    val currentVersion = BuildConfig.VERSION_CODE
    val lastViewedVersion = remember { mutableIntStateOf(Int.MAX_VALUE) }

    LaunchedEffect(Unit) {
        lastViewedVersion.intValue = getLastViewedVersion(
            PhoneApp.getInstance().dataStore.getLaunchedVersionCode(),
            currentVersion,
            firstStoredVersion
        )
        PhoneApp.getInstance().dataStore.setLaunchedVersionCode(currentVersion)
    }

    val messages = getNewVersionMessages(lastViewedVersion.intValue, content)
    val dismiss = {
        show.value = false
    }
    if (!show.value || messages.isEmpty()) return
    AlertDialog(
        onDismissRequest = dismiss,
        confirmButton = {
            TextButton(onClick = dismiss) {
                Text("OK")
            }
        },
        title = { Text("What's New") },
        text = {
            Column {
                messages.forEach { (_, lines) ->
                    val line = lines.joinToString("\n   ")
                    Text("• $line")
                }
            }
        }
    )
}

private const val firstStoredVersion = 1080
private val content: Map<Int, List<String>> = mapOf(
    1097 to listOf(
        "Scheduling trips from the phone is now supported.",
    ),
    1080 to listOf(
        "TripView import is now supported.",
        "Find it using the 'Import Trip' button once a watch is connected."
    ),
)