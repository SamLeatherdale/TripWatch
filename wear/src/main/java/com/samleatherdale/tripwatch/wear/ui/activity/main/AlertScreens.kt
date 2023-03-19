package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.text.Html
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.model.AlertPriority
import com.samleatherdale.tripwatch.common.model.TripPlannerAlert
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.theme.Orange850
import com.samleatherdale.tripwatch.common.theme.busColor
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

@Composable
fun AlertListScreen(
    modifier: Modifier = Modifier,
    leg: TripPlannerLeg,
    onViewAlert: (alert: TripPlannerAlert) -> Unit,
    state: ScalingLazyListState,
    isPreview: Boolean = false,
) {
    val alerts = leg.getAlerts()

    AppTheme {
        ScalingLazyColumnWithRotary(
            isPreview = isPreview,
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            verticalArrangement = Arrangement.spacedBy(
                4.dp,
                alignment = Alignment.CenterVertically
            ),
            state = state,
        ) {
            item {
                Text(text = "Alerts")
            }
            items(alerts.size) { idx ->
                val alert = alerts[idx]
                AlertChip(alert = alert, onViewAlert = { onViewAlert(alert) })
            }
        }
    }
}

@Composable
fun AlertDetailsScreen(
    state: ScalingLazyListState,
    alert: TripPlannerAlert,
    isPreview: Boolean = false,
) {
    val color = getAlertColor(alert)
    val infoLink = alert.getInfo()
    val parsed = Html.fromHtml(infoLink.content, Html.FROM_HTML_SEPARATOR_LINE_BREAK_PARAGRAPH)
    val paragraphs = parsed.toString().split(Regex("\n[\n\\s]*"))

    AppTheme {
        ScalingLazyColumnWithRotary(
            isPreview = isPreview,
            snap = false,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            verticalArrangement = Arrangement.spacedBy(
                4.dp,
                alignment = Alignment.CenterVertically
            ),
            state = state
        ) {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        imageVector = getAlertIcon(alert),
                        contentDescription = "Alert",
                        tint = color
                    )
                    Text(text = "Alert details", color = color)
                }
            }
            item {
                Text(
                    text = infoLink.subtitle,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
            }
            items(paragraphs.size) {
                val para = paragraphs[it]
                Text(text = para, textAlign = TextAlign.Center)
            }
            item {
                // A bit of padding to let us scroll all the way down
                Box(
                    modifier = Modifier.height(24.dp)
                ) {

                }
            }
        }
    }
}

@Composable
private fun AlertChip(
    alert: TripPlannerAlert,
    onViewAlert: () -> Unit,
) {
    val infoLink = alert.getInfo()
    val iconModifier = Modifier
        .padding(top = 1.dp, end = 4.dp)
        .size(14.dp)
    val bgColor = getAlertColor(alert)
    TitleCard(
        onClick = onViewAlert,
        time = { },
        backgroundPainter = CardDefaults.cardBackgroundPainter(
            startBackgroundColor = bgColor
        ),
        contentColor = Color.White,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = iconModifier,
                    imageVector = getAlertIcon(alert),
                    contentDescription = "Alert"
                )
                Text(text = "Service alert")
            }
        },
        content = {
            Text(text = infoLink.subtitle)
        }
    )
}

fun getAlertColor(alert: TripPlannerAlert) = when (alert.getPriorityClass()) {
    AlertPriority.VeryLow -> {
        busColor
    }
    AlertPriority.Normal -> {
        Orange850
    }
    else -> {
        Orange850
    }
}

fun getAlertIcon(alert: TripPlannerAlert) = when (alert.getPriorityClass()) {
    AlertPriority.VeryLow -> {
        Icons.Default.Info
    }
    AlertPriority.Normal -> {
        Icons.Default.Warning
    }
    else -> {
        Icons.Default.Warning
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun AlertListPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val trip = model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    val leg = trip.getLeg("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    AlertListScreen(
        isPreview = true,
        leg = leg,
        onViewAlert = {},
        state = rememberScalingLazyListState()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun AlertDetailsPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val trip = model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    val leg = trip.getLeg("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    AlertDetailsScreen(
        isPreview = true,
        state = rememberScalingLazyListState(),
        alert = leg.getAlerts().first(),
    )
}