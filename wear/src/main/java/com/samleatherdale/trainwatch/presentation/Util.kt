package com.samleatherdale.trainwatch.presentation

val platformNames = mapOf(
    "Platform" to "P$1",
    "Wharf" to "W$1",
    "Stand" to "$1",
    "Side" to "$1"
)

fun formatStationName(name: String, clean: Boolean = false): String {
    var replaced = name.replace(Regex(" Station"), "")
    platformNames.forEach {
        replaced = replaced.replace(Regex("${it.key}\\s+(\\w+)"), if (clean) "" else it.value)
    }
    replaced = replaced.trim(',', ' ')
    return replaced
}

fun getStationName(name: String) = Regex("(.*)\\s+Station", RegexOption.IGNORE_CASE)
    .find(name)
    ?.groups?.get(1)?.value

fun getPlatformName(name: String): String {
    val names =
        platformNames.map { getPlatformPart(name, it.key, it.value) }.filter { !it.isNullOrEmpty() }
    return if (names.isNotEmpty()) names.joinToString(
        separator = "/",
        prefix = "[",
        postfix = "]"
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
