package com.samleatherdale.tripwatch.common.data

import com.google.protobuf.ExtensionRegistry
import com.google.transit.realtime.GtfsRealtimeTrains
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.samleatherdale.tripwatch.common.network.NetworkTFNSWApiRepository
import com.samleatherdale.tripwatch.common.network.TFNSWApiRepository
import com.samleatherdale.tripwatch.common.network.TFNSWApiService
import com.samleatherdale.tripwatch.common.network.TFNSWRealtimeService
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.protobuf.ProtoConverterFactory

/**
 * Dependency Injection container at the application level.
 */
interface AppContainer {
    val apiRepository: TFNSWApiRepository
}

const val BASE_URL = "https://api.transport.nsw.gov.au/"

/**
 * Implementation for the Dependency Injection container at the application level.
 *
 * Variables are initialized lazily and the same instance is shared across the whole app.
 */
class DefaultAppContainer(apiKey: String) : AppContainer {
    private val httpClient: OkHttpClient.Builder by lazy {
        val logger = HttpLoggingInterceptor()
        logger.setLevel(HttpLoggingInterceptor.Level.BASIC)
        OkHttpClient.Builder()
            .addInterceptor(logger)
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("Authorization", "apikey $apiKey").build()
                )
            }
    }

    private val jsonDecoder = Json {
        ignoreUnknownKeys = true
    }

    /**
     * Use the Retrofit builder to build a retrofit object using a kotlinx.serialization converter
     */
    @OptIn(ExperimentalSerializationApi::class)
    private val retrofitJson: Retrofit = Retrofit.Builder()
        .addConverterFactory(jsonDecoder.asConverterFactory("application/json".toMediaType()))
        .client(httpClient.build())
        .baseUrl(BASE_URL)
        .build()


    private val retrofitProtobuf: Retrofit by lazy {
        val registry = ExtensionRegistry.newInstance()
        GtfsRealtimeTrains.registerAllExtensions(registry)
        Retrofit.Builder()
            .addConverterFactory(
                ProtoConverterFactory.createWithRegistry(registry)
            )
            .client(httpClient.build())
            .baseUrl(BASE_URL)
            .build()
    }

    private val apiService: TFNSWApiService by lazy {
        retrofitJson.create(TFNSWApiService::class.java)
    }

    private val realtimeService: TFNSWRealtimeService by lazy {
        retrofitProtobuf.create(TFNSWRealtimeService::class.java)
    }

    override val apiRepository: TFNSWApiRepository by lazy {
        NetworkTFNSWApiRepository(apiService, realtimeService)
    }
}
