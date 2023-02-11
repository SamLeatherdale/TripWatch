package com.samleatherdale.tripwatch.common.model

data class ParsedTripId(
    val setType: SetType,
    val countCars: Int
)

fun parseTripId(tripId: String): ParsedTripId? {
    val parts = tripId.split('.')
    if (parts.size < 6) {
        return null
    }
    val setType = SetType.values().firstOrNull { it.letter == parts[4] } ?: return null
    return ParsedTripId(
        setType = setType,
        countCars = parts[5].toInt()
    )
}

enum class SetType(val letter: String, val fullName: String = "$letter Set") {
    WARATAH_A("A", "Waratah A"),
    WARATAH_B("B", "Waratah B"),
    C_SET("C"),
    OSCAR("H", "OSCAR"),
    HUNTER("J", "Hunter"),
    K_SET("K"),
    MILLENIUM("M", "Millenium"),
    ENDEAVOUR("N", "Endeavour"),
    XPLORER("P", "Xplorer"),
    S_SET("S"),
    TANGARA("T", "Tangara"),
    V_SET("V"),
    XPT("X", "XPT"),
    INDIAN_PACIFIC("Z", "Indian Pacific")
}