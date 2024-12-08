package com.samleatherdale.tripwatch.common.model

data class ParsedTripId(
    val fullTripId: String,
    /** TripView refers to this as the "Run Number" */
    val tripName: String,
    val tripNameShared: String,
    val tripNameSegment: String,
    val blockId: String,
    val setType: SetType?,
    val setLetter: String,
    val countCars: Int
)

/**
 * The trip_id used to uniquely identify trips has a semantic content that could be used to
 * provide additional information about the timetabled train. The format is as follows:
 * <trip_name>.<timetable_id>.<timetable_version_id>.<dop_ref>.<set_type>.<number_of_cars>.<trip_instance>
 * e.g. ‘123J.1171.00000102.124.T.8.0’
 * XPT: 'ST24.091224.31.X.7.0830'
 * The bundle contains trips scheduled for operational and scheduling purposes. Trip_names
 * reserved for Charter services should not be displayed to customers (e.g NH01). Hardcoding
 * this rule is not recommended.
 * Trips with route RTTA_REV and RTTA_DEF should also not be displayed to customers.
 * They are non-revenue services and trips that are not matched to a valid route.
 * <timetable_id>.<timetable_version_id>.<dop_ref> represent the calendar, so could provide
 * indications the bundle is out of date if values in real time feeds do not match bundle calendar
 * values.
 * The fields <timetable_id>.<timetable_version_id>.<dop_ref> within the trip_id is not
 * recommended for use. This is reserved to keep the trip id unique.
 * @see <a href="https://opendata.transport.nsw.gov.au/sites/default/files/Realtime_Trains_technical_documentation_v2.8.pdf">Realtime Trains technical documentation</a>
 */
fun parseTripId(tripId: String): ParsedTripId? {
    val parts = tripId.split('.')
    if (parts.size < 6) {
        return null
    }

    val tripParts = parts.take(parts.size - 3)
    val tripName = tripParts[0]
    val tripNameShared = tripName.take(3)
    val tripNameSegment = tripName.takeLast(1)
    val blockId = tripParts.takeLast(tripParts.size - 1).joinToString(".")

    val setParts = parts.takeLast(3)
    val setLetter = setParts[0]
    val numCars = setParts[1]
    val setType = SetType.entries.firstOrNull {
        it.letter == setLetter
    }

    return ParsedTripId(
        fullTripId = tripId,
        tripName = tripName,
        tripNameShared = tripNameShared,
        tripNameSegment = tripNameSegment,
        blockId = blockId,
        setType = setType,
        setLetter = setLetter,
        countCars = numCars.toInt()
    )
}

enum class SetType(val letter: String, val fullName: String = "$letter set") {
    WARATAH_A("A", "Waratah A"),
    WARATAH_B("B", "Waratah B"),
    C_SET("C"),
    D_SET("D", "Mariyung (NIF)"),
    OSCAR("H", "OSCAR"),

    // https://en.wikipedia.org/wiki/New_South_Wales_Hunter_railcar
    HUNTER("J", "Hunter"),
    K_SET("K"),
    MILLENNIUM("M", "Millennium"),

    // https://en.wikipedia.org/wiki/New_South_Wales_Endeavour_railcar
    ENDEAVOUR("N", "Endeavour"),

    // https://en.wikipedia.org/wiki/New_South_Wales_Xplorer
    XPLORER("P", "Xplorer"),

    // TODO: https://en.wikipedia.org/wiki/New_South_Wales_R_set
    S_SET("S"),
    TANGARA("T", "Tangara"),
    BUS("U", "Bus"),
    V_SET("V", "V set (Intercity)"),

    // https://en.wikipedia.org/wiki/New_South_Wales_XPT
    XPT("X", "XPT"),
    PRIVATE("Z", "Private Passenger")
}