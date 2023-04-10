package com.samleatherdale.tripwatch.common.util

infix fun <T> Boolean.then(s: T): T? {
    return if (this) s else null
}