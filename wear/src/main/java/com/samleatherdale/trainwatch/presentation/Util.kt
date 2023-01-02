package com.samleatherdale.trainwatch.presentation


fun formatStationName(name: String) = name
    .replace(" Station", "")
    .replace("Platform ", "P")
    .replace(Regex("Wharf\\s+(\\d+)"), "W$1")
    .replace(Regex("Side\\s+(.)"), "$1")

fun getStationName(name: String) = Regex("(.*)\\s+Station", RegexOption.IGNORE_CASE)
    .find(name)
    ?.groups?.get(1)?.value

fun getPlatformName(name: String) = Regex("Platform\\s+(\\d+)", RegexOption.IGNORE_CASE)
    .find(name)
    ?.groups?.get(1)?.value