package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.util.getLastViewedVersion
import com.samleatherdale.tripwatch.common.util.getNewVersionMessages
import com.samleatherdale.tripwatch.wear.BuildConfig
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.components.ConfirmationDialog
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getLaunchedVersionCode
import com.samleatherdale.tripwatch.wear.util.setLaunchedVersionCode


@Composable
fun WhatsNewModal() {
    val show = remember { mutableStateOf(true) }
    val currentVersion = BuildConfig.VERSION_CODE
    val lastViewedVersion = remember { mutableIntStateOf(Int.MAX_VALUE) }

    LaunchedEffect(Unit) {
        lastViewedVersion.intValue =
            getLastViewedVersion(
                WearApp.getInstance().dataStore.getLaunchedVersionCode(),
                currentVersion,
                firstStoredVersion
            )
        WearApp.getInstance().dataStore.setLaunchedVersionCode(currentVersion)
    }

    val messages = getNewVersionMessages(lastViewedVersion.intValue, content)
    if (!show.value || messages.isEmpty()) return
    ConfirmationDialog(
        // Avoid collision with refresh spinner
        modifier = Modifier.zIndex(2f),
        onClose = {
            show.value = false
        },
        showDismiss = false,
        title = { Text("What's New") },
        message = {
            Column {
                messages.forEach { (_, lines) ->
                    val line = lines.joinToString("\n   ")
                    Text("• $line")
                }
            }
        }
    )
}

private const val firstStoredVersion = 100
private val content: Map<Int, List<String>> = mapOf(
    100 to listOf(
        "Background refresh is now supported.",
        "Enable it in settings."
    ),
    105 to listOf(
        "A link to help documentation has been added.",
        "Check it out in settings."
    ),
)
