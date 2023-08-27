package com.samleatherdale.tripwatch.common.data

import com.google.protobuf.ExtensionRegistryLite
import com.google.transit.realtime.GtfsRealtimeTrains
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.samleatherdale.tripwatch.common.network.NetworkTFNSWApiRepository
import com.samleatherdale.tripwatch.common.network.TFNSWApiRepository
import com.samleatherdale.tripwatch.common.network.TFNSWApiService
import com.samleatherdale.tripwatch.common.network.TFNSWRealtimeService
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import org.openapitools.client.apis.DefaultTripPlannerApi
import org.openapitools.client.infrastructure.ApiClient
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.protobuf.ProtoConverterFactory
import java.lang.reflect.Type

/**
 * Dependency Injection container at the application level.
 */
interface AppContainer {
    val apiRepository: TFNSWApiRepository
}

const val BASE_URL = "https://api.transport.nsw.gov.au"
const val PROXY_BASE_URL = "https://tripwatch-proxy.samleatherdale.com"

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
    private val openApiClient by lazy {
        ApiClient(okHttpClientBuilder = httpClient)
    }

    private val jsonDecoder = Json {
        ignoreUnknownKeys = true
    }

    private val jsonFactory = jsonDecoder.asConverterFactory("application/json".toMediaType())
    private val protobufFactory by lazy {
        val registry = ExtensionRegistryLite.newInstance()
        GtfsRealtimeTrains.registerAllExtensions(registry)
        ProtoConverterFactory.createWithRegistry(registry)
    }

    /**
     * Use the Retrofit builder to build a retrofit object using a kotlinx.serialization converter
     */
    private val retrofitJson: Retrofit = Retrofit.Builder()
        .addConverterFactory(jsonFactory)
        .client(httpClient.build())
        .baseUrl(BASE_URL)
        .build()


    private val retrofitProtobuf: Retrofit by lazy {
        Retrofit.Builder()
            .addConverterFactory(
                object : Converter.Factory() {
                    override fun requestBodyConverter(
                        type: Type,
                        parameterAnnotations: Array<out Annotation>,
                        methodAnnotations: Array<out Annotation>,
                        retrofit: Retrofit
                    ): Converter<*, RequestBody>? {
                        return jsonFactory.requestBodyConverter(
                            type,
                            parameterAnnotations,
                            methodAnnotations,
                            retrofit
                        )
                    }

                    override fun responseBodyConverter(
                        type: Type,
                        annotations: Array<out Annotation>,
                        retrofit: Retrofit
                    ): Converter<ResponseBody, *>? {
                        return protobufFactory.responseBodyConverter(type, annotations, retrofit)
                    }
                }
            )
            .client(httpClient.build())
            .baseUrl(PROXY_BASE_URL)
            .build()
    }

    private val apiService: TFNSWApiService by lazy {
        retrofitJson.create(TFNSWApiService::class.java)
    }

    private val realtimeService: TFNSWRealtimeService by lazy {
        retrofitProtobuf.create(TFNSWRealtimeService::class.java)
    }

    override val apiRepository: TFNSWApiRepository by lazy {
        NetworkTFNSWApiRepository(
            apiService,
            realtimeService,
            openApiClient.createService(DefaultTripPlannerApi::class.java)
        )
    }
}
