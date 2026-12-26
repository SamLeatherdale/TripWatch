package com.samleatherdale.tripwatch.common.model

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.samleatherdale.tripwatch.common.R
import com.samleatherdale.tripwatch.common.myiconpack.Schedule
import com.samleatherdale.tripwatch.common.myiconpack.Transfer
import com.samleatherdale.tripwatch.common.myiconpack.Walk
import com.samleatherdale.tripwatch.common.theme.*

enum class TransportMode(
    val value: Int,
    /** Untranslated English display shim and letter fallback. Matching uses [WALK_LINE_NAME] / [TransportMode] instead. */
    val niceName: String,
    @StringRes val labelRes: Int,
    val color: Color,
    val drawable: Int,
    val drawableAmbient: Int,
    val icon: ImageVector? = null,
    val letter: String = niceName.substring(0, 1),
    val isSelectable: Boolean = true,
) {
    // Ordering here is used for select modes screen
    METRO(2, "Metro", R.string.common_mode_metro, metroColor, R.drawable.metro, R.drawable.ambient_metro),
    TRAIN(1, "Train", R.string.common_mode_train, trainColor, R.drawable.train, R.drawable.ambient_train),
    BUS(5, "Bus", R.string.common_mode_bus, busColor, R.drawable.bus, R.drawable.ambient_bus),
    LIGHT_RAIL(
        4,
        "Light Rail",
        R.string.common_mode_light_rail,
        lightRailColor,
        R.drawable.lightrail,
        R.drawable.ambient_lightrail
    ),
    FERRY(9, "Ferry", R.string.common_mode_ferry, ferryColor, R.drawable.ferry, R.drawable.ambient_ferry),
    COACH(7, "Coach", R.string.common_mode_coach, coachColor, R.drawable.coach, R.drawable.ambient_coach),
    SCHOOL_BUS(
        11,
        "School Bus",
        R.string.common_mode_school_bus,
        schoolBusColor,
        R.drawable.schoolbus,
        R.drawable.ambient_bus
    ),
    WALK(
        100,
        "Walk",
        R.string.common_mode_walk,
        Color.DarkGray,
        R.drawable.walk,
        R.drawable.ambient_walk,
        Walk,
    ),
    CHANGE(
        101,
        "Change",
        R.string.common_mode_change,
        Color.DarkGray,
        R.drawable.transfer,
        R.drawable.ambient_transfer,
        Transfer,
        isSelectable = false
    ),
    WAIT(
        102,
        "Wait",
        R.string.common_mode_wait,
        Color.DarkGray,
        R.drawable.wait,
        R.drawable.wait,
        Schedule,
        isSelectable = false
    );

    fun isChangeover(): Boolean {
        return this == CHANGE || this == WAIT
    }

    fun getLabel(context: Context): String = context.getString(labelRes)
}

fun getSelectableModes() = TransportMode.entries.filter { it.isSelectable }

fun getIncludedModes(excludedModes: Set<String>) =
    getSelectableModes().filter { !excludedModes.contains(it.value.toString()) }

/**
 * Returns true when the mode selector is effectively in the "Any" state
 * (no [availableModes] are currently excluded).
 */
fun isAnyModeSelected(
    excludedModes: Set<String>?,
    availableModes: List<TransportMode>,
): Boolean {
    return excludedModes.isNullOrEmpty() ||
        availableModes.none { it.value.toString() in excludedModes }
}

/**
 * Computes the next `excludedModes` set when toggling a single mode in the mode selector.
 *
 * When currently in the "Any" state, all individual checkboxes appear unchecked, so tapping a
 * mode selects only that mode (excluding all other [availableModes]). Otherwise, toggling adds
 * or removes that mode, and selecting all [availableModes] (or deselecting the last selected one)
 * snaps back to "Any" (`emptySet()`).
 */
fun toggleModeSelection(
    currentExcluded: Set<String>?,
    availableModes: List<TransportMode>,
    mode: TransportMode,
    included: Boolean,
): Set<String> {
    val allValues = availableModes.map { it.value.toString() }.toSet()
    val modeValue = mode.value.toString()
    val isAny = isAnyModeSelected(currentExcluded, availableModes)
    val excluded = currentExcluded ?: emptySet()
    val next = if (isAny) {
        if (included) allValues - modeValue else emptySet()
    } else if (included) {
        excluded - modeValue
    } else {
        excluded + modeValue
    }
    return if (allValues.all { it in next } || allValues.none { it in next }) {
        emptySet()
    } else {
        next
    }
}

/**
 * Returns the sole selected mode for button icon/color display:
 * - Excludes WALK when paired with a single transit mode (e.g. [BUS, WALK] -> BUS).
 * - Returns WALK when WALK is the only active mode.
 * - Returns null for "Any" (null exclusions) or when multiple transit modes are active.
 */
fun getSingleSelectedMode(
    excludedModes: Set<String>?,
    availableModes: List<TransportMode> = getSelectableModes(),
): TransportMode? {
    val excluded = excludedModes ?: return null
    val active = availableModes.filter { it.value.toString() !in excluded }
    val transitOnly = active.filter { it != TransportMode.WALK }
    return when {
        transitOnly.size == 1 -> transitOnly.single()
        active.size == 1 -> active.single()
        else -> null
    }
}

/** TfNSW walk-leg token. Independent of the user-facing Walk label. */
internal const val API_FOOTPATH = "footpath"

/** Legacy English walk line token still present on some payloads and fixtures. */
internal const val WALK_LINE_NAME = "Walk"

/** TfNSW metro line code used by the legacy disassembled-name fallback. */
private const val API_LINE_METRO = "M"

/** TfNSW product-name fragments used by the legacy mode fallback. */
private const val API_PRODUCT_LIGHT_RAIL = "Light Rail"
private const val API_PRODUCT_BUS = "Bus"
private const val API_PRODUCT_FERRIES = "Ferries"
private const val API_PRODUCT_COACH = "Coach"

fun getTransportMode(transport: TripPlannerTransportation): TransportMode? {
    if (transport.mode != null) {
        return transport.mode
    }
    if (transport.isWalk()) {
        return TransportMode.WALK
    }
    transport.product?.propertyClass?.let {
        val mode = TransportMode.entries.firstOrNull { mode -> mode.value == it }
        if (mode != null) {
            return mode
        }
    }

    // The below should no longer be needed but is kept for compatibility
    val name = transport.disassembledName
    if (name != null) {
        if (trainLineColors.containsKey(name)) {
            return if (name == API_LINE_METRO) TransportMode.METRO else TransportMode.TRAIN
        }
    }
    val productName = transport.product?.name
    if (productName != null) {
        if (productName.contains(API_PRODUCT_LIGHT_RAIL, ignoreCase = true)) {
            return TransportMode.LIGHT_RAIL
        }
        if (productName.contains(API_PRODUCT_BUS, ignoreCase = true)) {
            return TransportMode.BUS
        }
        if (productName.contains(API_PRODUCT_FERRIES, ignoreCase = true)) {
            return TransportMode.FERRY
        }
        if (productName.contains(API_PRODUCT_COACH, ignoreCase = true)) {
            return TransportMode.COACH
        }
    }
    return null
}


fun getTransportModes(modes: List<Int>): List<TransportMode> {
    return TransportMode.entries.filter { modes.contains(it.value) }
}

fun getTransportMode(modes: List<Int>): TransportMode? {
    // Ordering here is used for deciding which mode a particular stop is shown as
    return listOf(
        TransportMode.TRAIN,
        TransportMode.METRO,
        TransportMode.LIGHT_RAIL,
        TransportMode.FERRY,
        TransportMode.BUS,
        TransportMode.SCHOOL_BUS,
        TransportMode.COACH,
    ).firstOrNull {
        modes.contains(it.value)
    }
}
