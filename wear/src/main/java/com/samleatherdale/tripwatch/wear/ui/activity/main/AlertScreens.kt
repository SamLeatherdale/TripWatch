package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.wear.R
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.model.AlertPriority
import com.samleatherdale.tripwatch.common.model.TripPlannerAlert
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.getT1Leg
import com.samleatherdale.tripwatch.common.myiconpack.ChevronRight
import com.samleatherdale.tripwatch.common.myiconpack.Error
import com.samleatherdale.tripwatch.common.myiconpack.Info
import com.samleatherdale.tripwatch.common.myiconpack.Warning
import com.samleatherdale.tripwatch.common.theme.Orange850
import com.samleatherdale.tripwatch.common.theme.Red500
import com.samleatherdale.tripwatch.common.theme.busColor
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.ScrollPadding
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import org.openapitools.client.tfnsw.models.TripRequestResponseJourneyLegStopInfoLink

@Composable
fun AlertListScreen(
    modifier: Modifier = Modifier,
    leg: TripPlannerLeg,
    onViewAlert: (alert: TripPlannerAlert) -> Unit,
    state: ScalingLazyListState,
) {
    TrackedScreen(name = "AlertListScreen")
    val alerts = leg.getAlerts()

    AppTheme {
        ScalingLazyColumnWithRotary(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            verticalArrangement = Arrangement.spacedBy(
                4.dp,
                alignment = Alignment.CenterVertically
            ),
            state = state,
            snap = false
        ) {
            item {
                Text(text = stringResource(R.string.alerts_title))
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
) {
    TrackedScreen(name = "AlertDetailsScreen")
    val color = getAlertColor(alert)
    val infoLink = alert.getInfo()
    val annotatedContent = AnnotatedString.fromHtml(infoLink.content)

    AppTheme {
        ScalingLazyColumnWithRotary(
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
                        contentDescription = stringResource(R.string.cd_alert),
                        tint = color
                    )
                    Text(text = stringResource(R.string.alert_details_title), color = color)
                }
            }
            item {
                Text(
                    text = infoLink.subtitle,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                Text(
                    text = annotatedContent,
                    textAlign = TextAlign.Center
                )
            }
            item {
                ScrollPadding()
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
        .size(16.dp)
    val bgColor = getAlertColor(alert)
    TitleCard(
        onClick = onViewAlert,
        time = {
            Icon(
                imageVector = ChevronRight,
                contentDescription = stringResource(R.string.cd_show_details),
                modifier = Modifier.size(18.dp)
            )
        },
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
                    contentDescription = stringResource(R.string.cd_alert)
                )
                Text(text = stringResource(R.string.alert_service_alert))
            }
        },
        content = {
            Text(text = infoLink.subtitle, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    )
}

fun getAlertColor(alert: TripPlannerAlert) = when (alert.getPriorityClass()) {
    AlertPriority.VeryLow -> {
        busColor
    }

    AlertPriority.Low -> {
        busColor
    }

    AlertPriority.Normal -> {
        Orange850
    }

    AlertPriority.High -> {
        Red500
    }

    AlertPriority.VeryHigh -> {
        Red500
    }

    else -> {
        Orange850
    }
}

fun getAlertIcon(alert: TripPlannerAlert) = getAlertPriorityIcon(alert.getPriorityClass())

fun getAlertPriorityIcon(priority: AlertPriority?) = when (priority) {
    AlertPriority.VeryLow -> {
        Info
    }

    AlertPriority.Low -> {
        Info
    }

    AlertPriority.Normal -> {
        Warning
    }

    AlertPriority.High -> {
        Error
    }

    AlertPriority.VeryHigh -> {
        Error
    }

    else -> {
        Warning
    }
}

@WearPreview
@Composable
private fun AlertListPreview() {
    val leg = getT1Leg()
    AlertListScreen(
        leg = leg,
        onViewAlert = {},
        state = rememberScalingLazyListState()
    )
}

private fun getAlertLeg(priority: AlertPriority) = getT1Leg().copy(
    infos = listOf(
        TripPlannerAlert(
            priority = priority.value,
            id = "preview-alert",
            infoLinks = listOf(
                TripRequestResponseJourneyLegStopInfoLink(
                    subtitle = "This is a sample ${priority.value} priority alert with a long subtitle",
                    content = "This is a sample ${priority.value} priority alert with some long content"
                )
            )
        )
    )
)

@WearPreview
@Composable
private fun AlertListInfoPreview() {
    val leg = getAlertLeg(AlertPriority.Low)
    AlertListScreen(
        leg = leg,
        onViewAlert = {},
        state = rememberScalingLazyListState()
    )
}

@WearPreview
@Composable
private fun AlertListErrorPreview() {
    val leg = getAlertLeg(AlertPriority.High)
    AlertListScreen(
        leg = leg,
        onViewAlert = {},
        state = rememberScalingLazyListState()
    )
}

@WearPreview
@Composable
private fun AlertDetailsPreview() {
    val leg = getT1Leg()
    AlertDetailsScreen(
        state = rememberScalingLazyListState(),
        alert = leg.getAlerts().first(),
    )
}
