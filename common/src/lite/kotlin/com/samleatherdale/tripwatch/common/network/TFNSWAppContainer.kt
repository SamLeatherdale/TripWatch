package com.samleatherdale.tripwatch.common.network

import android.content.Context
import com.google.protobuf.ExtensionRegistryLite
import com.google.transit.realtime.GtfsRealtimeTrains
import com.samleatherdale.tripwatch.common.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import org.openapitools.client.tfnsw.DefaultApi
import org.openapitools.client.tfnsw.infrastructure.ApiClient
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.converter.protobuf.ProtoConverterFactory
import java.lang.reflect.Type

class AppContainer(context: Context) : IAppContainer {
    companion object {
        private const val BASE_URL = "https://api.transport.nsw.gov.au"
        private const val PROXY_BASE_URL = "https://tripwatch-proxy.samleatherdale.com"
    }

    private val apiKey = BuildConfig.API_KEY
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

    private val apiService: TFNSWTripPlannerService by lazy {
        retrofitJson.create(TFNSWTripPlannerService::class.java)
    }

    private val openApiService: DefaultApi by lazy {
        openApiClient.createService(DefaultApi::class.java)
    }

    private val realtimeService: TFNSWRealtimeService by lazy {
        retrofitProtobuf.create(TFNSWRealtimeService::class.java)
    }

    override val tripPlanner: TripPlannerRepository by lazy {
        TFNSWTripPlannerRepository(
            apiService,
            openApiService
        )
    }

    override val realtime: RealtimeRepository by lazy {
        TFNSWRealtimeRepository(realtimeService)
    }
}
