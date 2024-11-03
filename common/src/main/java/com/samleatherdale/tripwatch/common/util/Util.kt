package com.samleatherdale.tripwatch.common.util

import android.content.Context
import android.util.TypedValue
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import java.util.Locale

val platformNames = mapOf(
    "Platform" to "P$1",
    "Wharf" to "W$1",
    "Stand" to "$1",
    "Side" to "$1"
)

fun formatStationName(name: String, clean: Boolean = false): String =
    GenericStopFinderLocation.shortName(name)
        .split(", ")
        .map {
            var s = it
                .replace(Regex(" Light Rail$"), "")
                .replace(Regex("^Sydney$"), "")
                .replace(Regex("(Bus\\s*)?Interchange$"), "")
            s = platformNames.entries.fold(s) { replaced, entry ->
                replaced.replace(
                    Regex("(?<!\\w)${entry.key}\\s+(\\w+)"),
                    if (clean) "" else entry.value
                )
            }
            if (!name.contains(" opp ")) {
                s.replace(Regex(" Station$"), "")
            } else s
        }.filter { it.isNotBlank() }
        .joinToString(", ")
        .trim(',', ' ')

data class NameParts(
    val station: String,
    val stationDetail: String,
    val platform: String,
    val platformFull: String
) {
    fun getStationAndDetail() =
        listOf(station, stationDetail).filter { it.isNotEmpty() }.joinToString(", ")

    fun getDetailAndPlatform() =
        listOf(stationDetail, platformFull).filter { it.isNotEmpty() }.joinToString(", ")

    fun hasDetail() = stationDetail.isNotEmpty() || platform.isNotEmpty()
}

fun getNameParts(name: String, disassembledName: String? = null): NameParts {
    val useName = disassembledName ?: name
    val nameParts = useName.split(", ")
    val stationParts = nameParts.filter { getPlatformName(it).isEmpty() }
    val station = stationParts.firstOrNull() ?: useName
    val stationDetail = stationParts.drop(1).joinToString(separator = ", ")
    return NameParts(
        station = station,
        stationDetail = stationDetail,
        platform = getPlatformName(useName),
        platformFull = nameParts.filter { getPlatformName(it).isNotEmpty() }.joinToString(", ")
    )

}

fun getPlatformName(name: String): String {
    val names =
        platformNames.map { getPlatformPart(name, it.key, it.value) }.filter { !it.isNullOrEmpty() }
    return if (names.isNotEmpty()) names.joinToString(
        separator = "/"
    ) else ""
}


fun getPlatformPart(name: String, search: String, replace: String): String? {
    val found = Regex("(?<!\\w)$search\\s+(\\w+)")
        .find(name)
        ?.groups?.get(1)?.value
    if (!found.isNullOrEmpty()) {
        return found.replace(Regex("^(.+)$"), replace)
    }
    return null
}

fun String.firstToUpper(): String {
    return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}

fun String.firstToLower(): String {
    return this.replaceFirstChar { if (it.isUpperCase()) it.lowercase(Locale.getDefault()) else it.toString() }
}

/** @see <a href="https://stackoverflow.com/questions/6263250/convert-pixels-to-sp">Pixels to SP</a> */
fun Float.pixelsToSp(context: Context) =
    this / context.resources.displayMetrics.scaledDensity

/** @see <a href="https://stackoverflow.com/questions/29664993/how-to-convert-dp-px-sp-among-each-other-especially-dp-and-sp">DP to SP</a> */
fun Float.dpToPx(context: Context) =
    TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        this,
        context.resources.displayMetrics
    )

fun Float.dpToSp(context: Context) = this.dpToPx(context).pixelsToSp(context)