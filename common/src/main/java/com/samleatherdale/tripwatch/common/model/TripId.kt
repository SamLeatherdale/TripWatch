package com.samleatherdale.tripwatch.common.model

data class ParsedTripId(
    val fullTripId: String,
    /** TripView refers to this as the "Run Number" */
    val tripName: String,
    val tripNameShared: String,
    val tripNameSegment: String,
    val blockId: String,
    val setType: SetType?,
    val countCars: Int
)

/**
 * The trip_id used to uniquely identify trips has a semantic content that could be used to
 * provide additional information about the timetabled train. The format is as follows:
 * <trip_name>.<timetable_id>.<timetable_version_id>.<dop_ref>.<set_type>.<number_of_cars>.<trip_instance>
 * e.g. ‘123J.1171.00000102.124.T.8.0’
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

    val tripName = parts[0]
    val tripNameShared = tripName.take(3)
    val tripNameSegment = tripName.takeLast(1)
    val timetableId = parts[1]
    val timetableVersionId = parts[2]
    val dopRef = parts[3]
    val blockId = listOf(timetableId, timetableVersionId, dopRef).joinToString(".")
    val setType = SetType.entries.firstOrNull { it.letter == parts[4] }
    val numCars = parts[5]

    return ParsedTripId(
        fullTripId = tripId,
        tripName = tripName,
        tripNameShared = tripNameShared,
        tripNameSegment = tripNameSegment,
        blockId = blockId,
        setType = setType,
        countCars = numCars.toInt()
    )
}

enum class SetType(val letter: String, val fullName: String = "$letter set") {
    WARATAH_A("A", "Waratah A"),
    WARATAH_B("B", "Waratah B"),
    C_SET("C"),
    D_SET("D", "Mariyung (intercity)"),
    OSCAR("H", "OSCAR"),
    HUNTER("J", "Hunter"),
    K_SET("K"),
    MILLENNIUM("M", "Millennium"),
    ENDEAVOUR("N", "Endeavour"),
    XPLORER("P", "Xplorer"),
    INDIAN_PACIFIC("R", "Indian Pacific"),
    S_SET("S"),
    TANGARA("T", "Tangara"),
    BUS("U", "Bus"),
    V_SET("V", "V set (intercity)"),
    XPT("X", "XPT"),
    PRIVATE("Z", "Private Passenger")
}