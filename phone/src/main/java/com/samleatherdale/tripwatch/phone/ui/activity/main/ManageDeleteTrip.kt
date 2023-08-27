package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.StopSelectType
import com.samleatherdale.tripwatch.common.model.mocks.mockPayload
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme

internal sealed class TripDeleteRequest(
    val title: String,
    val body: AnnotatedString
) {
    class Trip(val trip: SavedTrip) : TripDeleteRequest(
        title = "Delete trip?",
        body = buildAnnotatedString {
            append("Are you sure you want to delete trip ")
            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                append(trip.print())
            }
            append("?")
        }
    )

    class Stop(
        val trip: SavedTrip,
        val tripId: String?,
        val stopType: StopSelectType,
        val stopIdx: Int,
        stop: GenericStopFinderLocation
    ) : TripDeleteRequest(
        title = "Delete stop ${stopIdx + 1}?",
        body = buildAnnotatedString {
            append("Are you sure you want to delete stop ")
            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                append(stop.shortName())
            }
            append("?")
        }
    )
}

@Composable
internal fun ConfirmDeleteDialog(
    title: String,
    body: AnnotatedString,
    onClose: (confirm: Boolean) -> Unit,
) {
    AlertDialog(
        onDismissRequest = {
            onClose(false)
        },
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete"
            )
        },
        title = {
            Text(text = title)
        },
        text = {
            Text(text = body)
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onClose(true)
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onClose(false)
                }
            ) {
                Text("Cancel")
            }
        }
    )
}

@Preview
@Composable
private fun DeleteTripDialog() {
    TripWatchTheme(darkTheme = true) {
        val request = TripDeleteRequest.Trip(
            trip = mockPayload.currentTrip
        )
        ConfirmDeleteDialog(
            title = request.title,
            body = request.body
        ) {
        }
    }
}

@Preview
@Composable
private fun DeleteStopDialog() {
    TripWatchTheme(darkTheme = true) {
        val request = TripDeleteRequest.Stop(
            trip = mockPayload.currentTrip,
            tripId = null,
            stopType = StopSelectType.EDIT_STOP,
            stopIdx = 0,
            stop = mockPayload.currentTrip.stops[0]
        )
        ConfirmDeleteDialog(
            title = request.title,
            body = request.body
        ) {
        }
    }
}