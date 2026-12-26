package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.TripStopType
import com.samleatherdale.tripwatch.common.model.mocks.mockPayload
import com.samleatherdale.tripwatch.phone.R
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme

internal sealed class TripDeleteRequest {
    class Trip(val trip: SavedTrip) : TripDeleteRequest()

    class Stop(
        val trip: SavedTrip,
        val tripId: String?,
        val stopIdx: Int,
        val stop: GenericStopFinderLocation
    ) : TripDeleteRequest()
}

@Composable
internal fun ConfirmDeleteDialog(
    request: TripDeleteRequest,
    onClose: (confirm: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val title = when (request) {
        is TripDeleteRequest.Trip -> stringResource(R.string.delete_trip_title)
        is TripDeleteRequest.Stop -> when (request.trip.getStopType(request.stopIdx)) {
            TripStopType.ORIGIN -> stringResource(R.string.delete_stop_origin_title)
            TripStopType.DESTINATION -> stringResource(R.string.delete_stop_destination_title)
            TripStopType.STOP -> stringResource(R.string.delete_stop_index_title, request.stopIdx)
        }
    }
    val body = when (request) {
        is TripDeleteRequest.Trip -> italicizedBody(
            template = stringResource(R.string.delete_trip_body, request.trip.toLabel(context)),
            highlight = request.trip.toLabel(context),
        )
        is TripDeleteRequest.Stop -> italicizedBody(
            template = stringResource(R.string.delete_stop_body, request.stop.shortName()),
            highlight = request.stop.shortName(),
        )
    }
    ConfirmDeleteDialog(
        title = title,
        body = body,
        onClose = onClose,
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
                contentDescription = stringResource(R.string.action_delete)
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
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onClose(false)
                }
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

private fun italicizedBody(template: String, highlight: String): AnnotatedString {
    val start = template.indexOf(highlight)
    return buildAnnotatedString {
        if (start < 0) {
            append(template)
        } else {
            append(template.substring(0, start))
            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                append(highlight)
            }
            append(template.substring(start + highlight.length))
        }
    }
}

@Preview
@Composable
private fun DeleteTripDialog() {
    TripWatchTheme(darkTheme = true) {
        ConfirmDeleteDialog(
            request = TripDeleteRequest.Trip(
                trip = mockPayload.currentTrip
            )
        ) {
        }
    }
}

@Preview
@Composable
private fun DeleteStopDialog() {
    TripWatchTheme(darkTheme = true) {
        ConfirmDeleteDialog(
            request = TripDeleteRequest.Stop(
                trip = mockPayload.currentTrip,
                tripId = null,
                stopIdx = 0,
                stop = mockPayload.currentTrip.stops[0]
            )
        ) {
        }
    }
}
