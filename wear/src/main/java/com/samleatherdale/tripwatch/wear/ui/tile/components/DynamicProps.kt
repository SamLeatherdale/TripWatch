package com.samleatherdale.tripwatch.wear.ui.tile.components

import android.content.ComponentName
import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.TypeBuilders
import androidx.wear.protolayout.expression.DynamicBuilders
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivity
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivityRoute
import java.time.ZonedDateTime

fun getDynamicDepartConstraint(startExtra: String = "", endExtra: String = "") =
    TypeBuilders.StringLayoutConstraint.Builder("${startExtra}in 9999m$endExtra")

fun getDynamicDurationConstraint() =
    TypeBuilders.StringLayoutConstraint.Builder("00:00")

fun getDynamicDepartString(
    context: Context,
    dateTime: ZonedDateTime,
    startExtra: String = "",
    endExtra: String = ""
): TypeBuilders.StringProp {
    val departureTime =
        DynamicBuilders.DynamicInstant.withSecondsPrecision(dateTime.toInstant())
    val duration = DynamicBuilders.DynamicInstant.platformTimeWithSecondsPrecision()
        .durationUntil(departureTime)
    val dynamicString = DynamicBuilders.DynamicString.constant("${startExtra}in ")
        .concat(
            duration.toIntMinutes().format()
        ).concat(
            DynamicBuilders.DynamicString.constant("m$endExtra")
        )
    return TypeBuilders.StringProp.Builder(
        "$startExtra${formatUserTime(context, dateTime, true)}$endExtra"
    )
        .setDynamicValue(
            dynamicString
        ).build()
}

fun getDynamicDurationString(
    context: Context,
    arrival: ZonedDateTime,
    departure: ZonedDateTime?
): TypeBuilders.StringProp {
    val departureTime = departure?.let {
        DynamicBuilders.DynamicInstant.withSecondsPrecision(it.toInstant())
    } ?: DynamicBuilders.DynamicInstant.platformTimeWithSecondsPrecision()
    val arrivalTime = DynamicBuilders.DynamicInstant.withSecondsPrecision(arrival.toInstant())
    val duration = departureTime.durationUntil(arrivalTime)
    val dynamicString = duration.toIntMinutes().format().concat(
        DynamicBuilders.DynamicString.constant("m")
    )
    return TypeBuilders.StringProp.Builder(
        formatUserTime(context, arrival, false)
    )
        .setDynamicValue(
            dynamicString
        ).build()
}

fun getLaunchActivityClickable(
    context: Context,
    startDestination: MainActivityRoute? = null,
    activity: Class<*> = MainActivity::class.java
): ModifiersBuilders.Clickable {
    val mainActivityComponent = ComponentName(
        context,
        activity
    )
    val intentExtras = startDestination?.let {
        mapOf(
            Pair(
                MainActivity.EXTRA_START_DESTINATION,
                ActionBuilders.stringExtra(
                    MainActivityRoute.serialize(it)
                )
            )
        )
    } ?: mapOf()
    return ModifiersBuilders.Clickable.Builder()
        .setOnClick(
            ActionBuilders.launchAction(
                mainActivityComponent,
                intentExtras
            )
        ).build()
}
