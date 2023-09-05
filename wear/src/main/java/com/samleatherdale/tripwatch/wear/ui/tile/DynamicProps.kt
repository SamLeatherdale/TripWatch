package com.samleatherdale.tripwatch.wear.ui.tile

import android.content.ComponentName
import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.TypeBuilders
import androidx.wear.protolayout.expression.DynamicBuilders
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivity
import java.time.ZonedDateTime

fun getDynamicDepartConstraint(extra: String = "") =
    TypeBuilders.StringLayoutConstraint.Builder("in 9999m$extra")

fun getDynamicDepartString(
    context: Context,
    dateTime: ZonedDateTime,
    extra: String = ""
): TypeBuilders.StringProp {
    val departureTime =
        DynamicBuilders.DynamicInstant.withSecondsPrecision(dateTime.toInstant())
    val duration = DynamicBuilders.DynamicInstant.platformTimeWithSecondsPrecision()
        .durationUntil(departureTime)
    val dynamicString = DynamicBuilders.DynamicString.constant("in ")
        .concat(
            duration.toIntMinutes().format()
        ).concat(
            DynamicBuilders.DynamicString.constant("m$extra")
        )
    return TypeBuilders.StringProp.Builder(
        formatUserTime(context, dateTime, true)
    )
        .setDynamicValue(
            dynamicString
        ).build()
}

fun getLaunchActivityClickable(
    context: Context,
    startDestination: String? = null,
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
                ActionBuilders.stringExtra(it)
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
