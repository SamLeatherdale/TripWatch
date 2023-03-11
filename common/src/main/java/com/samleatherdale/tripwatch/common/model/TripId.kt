package com.samleatherdale.tripwatch.common.model

data class ParsedTripId(
    val fullTripId: String,
    /** TripView refers to this as the "Run Number" */
    val tripName: String,
    val tripNameShared: String,
    val tripNameSegment: String,
    val blockId: String,
    val setType: SetType,
    val countCars: Int
)

/**
 * @see <a href="https://opendata.transport.nsw.gov.au/sites/default/files/TfNSW_Realtime_Train_Technical_Doc.pdf">TfNSW docs</a>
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
    val setType = SetType.values().firstOrNull { it.letter == parts[4] } ?: return null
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
    OSCAR("H", "OSCAR"),
    HUNTER("J", "Hunter"),
    K_SET("K"),
    MILLENNIUM("M", "Millennium"),
    ENDEAVOUR("N", "Endeavour"),
    XPLORER("P", "Xplorer"),
    S_SET("S"),
    TANGARA("T", "Tangara"),
    V_SET("V"),
    XPT("X", "XPT"),
    INDIAN_PACIFIC("Z", "Indian Pacific")
}