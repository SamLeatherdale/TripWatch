package com.samleatherdale.tripwatch.common.util

import kotlinx.serialization.json.Json

/**
 * Shared JSON instance that ignores unknown keys so future additive fields
 * remain backwards-compatible across app rollbacks and Phone–Wear updates.
 */
val AppJson = Json {
    ignoreUnknownKeys = true
}
