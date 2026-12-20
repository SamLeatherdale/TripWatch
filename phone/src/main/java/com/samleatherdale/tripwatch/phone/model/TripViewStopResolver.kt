package com.samleatherdale.tripwatch.phone.model

import com.samleatherdale.tripwatch.common.network.PROXY_BASE_URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

@Serializable
data class TripViewStopRef(
    val timetable: String,
    val id: String,
)

@Serializable
data class ResolveTripViewStopsRequest(
    val stops: List<TripViewStopRef>,
)

@Serializable
data class ResolvedTripViewStop(
    val timetable: String,
    val id: String,
    val status: String,
    val resolvedId: String? = null,
    val name: String? = null,
    val tripViewName: String? = null,
) {
    companion object {
        const val STATUS_RESOLVED = "resolved"
        const val STATUS_DIRECT = "direct"
        const val STATUS_UNRESOLVED = "unresolved"
        const val STATUS_UNSUPPORTED_TIMETABLE = "unsupported_timetable"
    }
}

@Serializable
data class ResolveTripViewStopsResponse(
    val stops: Map<String, ResolvedTripViewStop>,
)

fun tripViewStopKey(timetable: String, id: String): String = "$timetable:$id"

fun interface TripViewStopResolver {
    suspend fun resolveStops(stops: List<TripViewStopRef>): ResolveTripViewStopsResponse
}

class ProxyTripViewStopResolver(
    private val client: OkHttpClient,
    private val baseUrl: String = PROXY_BASE_URL,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : TripViewStopResolver {
    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }

    override suspend fun resolveStops(stops: List<TripViewStopRef>): ResolveTripViewStopsResponse {
        val payload = json.encodeToString(ResolveTripViewStopsRequest(stops))
        val request = Request.Builder()
            .url("$baseUrl/api/resolve-tripview-stops")
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        return withContext(Dispatchers.IO) {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Failed to resolve TripView stops: HTTP ${response.code}")
                }
                val body = response.body.string()
                if (body.isEmpty()) {
                    throw IOException("Empty response from TripView stop resolver")
                }
                json.decodeFromString<ResolveTripViewStopsResponse>(body)
            }
        }
    }
}
