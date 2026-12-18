package com.samleatherdale.tripwatch.common.network

import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.CircularBounds
import com.google.android.libraries.places.api.model.Place.Field
import com.google.android.libraries.places.api.net.SearchNearbyRequest
import com.google.android.libraries.places.api.net.kotlin.searchByTextRequest
import com.samleatherdale.tripwatch.common.BuildConfig
import com.samleatherdale.tripwatch.common.model.*
import kotlinx.coroutines.tasks.await
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.openapitools.client.maps.DirectionsAPIApi
import org.openapitools.client.maps.infrastructure.ApiClient
import org.openapitools.client.maps.models.DirectionsStatus
import java.io.IOException
import java.math.BigDecimal
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.time.ZoneOffset


class MapsTripPlannerRepository(
    val context: Context
) : TripPlannerRepository {
    companion object {
        val placeFields = listOf(
            Field.ID,
            Field.DISPLAY_NAME,
            Field.PRIMARY_TYPE,
            Field.TYPES
        )
    }

    private val apiKey = BuildConfig.MAPS_API_KEY
    private val placesClient by lazy {
        Places.initializeWithNewPlacesApiEnabled(context, apiKey)
        Places.createClient(context)
    }
    private val httpClient: OkHttpClient.Builder by lazy {
        val logger = HttpLoggingInterceptor()
        logger.setLevel(HttpLoggingInterceptor.Level.BASIC)
        val builder = OkHttpClient.Builder()
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request()
                        .newBuilder()
                        .url(
                            chain.request()
                                .url
                                .newBuilder()
                                .addQueryParameter("key", apiKey).build()
                        )
                        .addHeader("X-Android-Package", context.packageName)
                        .addHeader(
                            "X-Android-Cert",
                            getSignature() ?: ""
                        )
                        .build()
                )
            }
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(logger)
        }
        builder
    }

    private val directionsService by lazy {
        ApiClient("https://maps.googleapis.com", okHttpClientBuilder = httpClient).createService(
            DirectionsAPIApi::class.java
        )
    }

    override suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?
    ): List<TripPlannerJourney> {
        val (departureTime, arrivalTime) = getDateTimeOptions(scheduleSettings)
        val response =
            directionsService.directions(
                origin = "place_id:$fromStop",
                destination = "place_id:$toStop",
                alternatives = true,
                mode = DirectionsAPIApi.ModeDirections.transit,
                departureTime = departureTime,
                arrivalTime = arrivalTime,
                // Some fields have defaults set for some reason
                region = null,
                trafficModel = null,
            )
        if (!response.isSuccessful) {
            throw IOException(
                "${response.code()}: ${
                    response.errorBody()?.string() ?: response.message()
                }"
            )
        }
        val data = response.body() ?: throw IOException("Failed to get trips")
        if (!listOf(DirectionsStatus.OK, DirectionsStatus.ZERO_RESULTS).contains(data.status)) {
            throw IOException("${data.status}: ${data.errorMessage}")
        }
        return data.routes.map { journey ->
            routeToJourney(journey)
        }
    }

    private fun getDateTimeOptions(scheduleSettings: ScheduledTripSettings?): Pair<BigDecimal?, BigDecimal?> {
        if (scheduleSettings == null) {
            return Pair(null, null)
        }
        val dateTime = scheduleSettings.getDateTime()
        val utcSeconds = dateTime.toEpochSecond(ZoneOffset.UTC).toBigDecimal()
        val departureTime = utcSeconds.takeIf { scheduleSettings.isDeparture }
        val arrivalTime = utcSeconds.takeIf { !scheduleSettings.isDeparture }
        return Pair(departureTime, arrivalTime)
    }

    override suspend fun getStopDepartures(
        stopId: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?
    ): List<TripPlannerJourney> {
        return listOf()
    }

    override suspend fun getStops(
        search: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse {
        // https://developers.google.com/maps/documentation/places/android-sdk/text-search
        val result = placesClient.searchByText(searchByTextRequest(
            search,
            placeFields
        ) {
            regionCode = "AU"
            includedType = "transit_station"
        }).await()
        val places = result.places
        return fromPlaces(places)
    }

    override suspend fun getStopsByLocation(
        latitude: String,
        longitude: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse {
        val result = placesClient.searchNearby(
            SearchNearbyRequest.builder(
                CircularBounds.newInstance(
                    LatLng(latitude.toDouble(), longitude.toDouble()),
                    LOCATION_RADIUS.toDouble()
                ),
                placeFields + listOf(
                    Field.LOCATION,
                )
            ).build()
        ).await()
        return fromPlaces(result.places)
    }

    private fun getSignature(): String? {
        val pm = context.packageManager
        val packageName = context.packageName
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return context.packageManager.getPackageInfo(
                context.packageName,
                0
            ).signingInfo?.signingCertificateHistory?.toList()?.lastOrNull()
                ?.let { signatureDigest(it) }
        } else {
            try {
                val packageInfo = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
                return packageInfo.signatures?.get(0)?.let { signatureDigest(it) }
            } catch (e: PackageManager.NameNotFoundException) {
                return null
            }
        }
    }

    private fun signatureDigest(sig: Signature): String? {
        val signature: ByteArray = sig.toByteArray()
        try {
            val md = MessageDigest.getInstance("SHA1")
            val digest = md.digest(signature)
            return digest.joinToString("") {
                String.format("%02X", it)
            }
        } catch (e: NoSuchAlgorithmException) {
            return null
        }
    }
}