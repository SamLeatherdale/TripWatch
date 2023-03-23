package com.samleatherdale.tripwatch.common.util

import android.content.Context
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import java.util.*

val platformNames = mapOf(
    "Platform" to "P$1",
    "Wharf" to "W$1",
    "Stand" to "$1",
    "Side" to "$1"
)

fun formatStationName(name: String, clean: Boolean = false): String {
    var replaced = GenericStopFinderLocation.shortName(name).replace(Regex(" Station"), "")
    platformNames.forEach {
        replaced = replaced.replace(Regex("${it.key}\\s+(\\w+)"), if (clean) "" else it.value)
    }
    replaced = replaced.trim(',', ' ')
    return replaced
}

data class NameParts(
    val station: String,
    val platform: String?
)

fun getNameParts(disassembledName: String?, name: String): NameParts {
    val disNameParts =
        (if (!disassembledName.isNullOrEmpty()) disassembledName else name).split(", ")
    val station = disNameParts[0]
    var platform = if (disNameParts.size > 1) disNameParts[1] else null
    if (platform.isNullOrEmpty()) {
        val parts = name.split(", ")
        platform = parts[parts.lastIndex]
        if (platform == station) {
            platform = null
        }
    }
    return NameParts(
        station = station,
        platform = platform
    )

}

fun getStationName(name: String) = Regex("(.*)\\s+Station", RegexOption.IGNORE_CASE)
    .find(name)
    ?.groups?.get(1)?.value

fun getPlatformName(name: String): String {
    val names =
        platformNames.map { getPlatformPart(name, it.key, it.value) }.filter { !it.isNullOrEmpty() }
    return if (names.isNotEmpty()) names.joinToString(
        separator = "/"
    ) else ""
}


fun getPlatformPart(name: String, search: String, replace: String): String? {
    val found = Regex("$search\\s+(\\w+)", RegexOption.IGNORE_CASE)
        .find(name)
        ?.groups?.get(1)?.value
    if (!found.isNullOrEmpty()) {
        return found.replace(Regex("^(.+)$"), replace)
    }
    return null
}

fun capitalize(str: String): String {
    return str.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}

/** @see <a href="https://stackoverflow.com/questions/6263250/convert-pixels-to-sp">Pixels to SP</a> */
fun Float.pixelsToSp(context: Context) =
    this / context.resources.displayMetrics.scaledDensity