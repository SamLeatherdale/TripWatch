package com.samleatherdale.trainwatch.data

import android.util.Log
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.samleatherdale.trainwatch.BuildConfig
import com.samleatherdale.trainwatch.network.NetworkTFNSWApiRepository
import com.samleatherdale.trainwatch.network.TFNSWApiRepository
import com.samleatherdale.trainwatch.network.TFNSWApiService
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

/**
 * Dependency Injection container at the application level.
 */
interface AppContainer {
    val apiRepository: TFNSWApiRepository
}

const val BASE_URL = "https://api.transport.nsw.gov.au/v1/"

/**
 * Implementation for the Dependency Injection container at the application level.
 *
 * Variables are initialized lazily and the same instance is shared across the whole app.
 */
class DefaultAppContainer : AppContainer {
    private val httpClient: OkHttpClient.Builder =
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor { message ->
                Log.i("InterceptorLogger", message)
            }).addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("Authorization", "apikey ${BuildConfig.API_KEY}").build()
                )
            }

    private val jsonDecoder = Json {
        ignoreUnknownKeys = true
    }

    /**
     * Use the Retrofit builder to build a retrofit object using a kotlinx.serialization converter
     */
    @OptIn(ExperimentalSerializationApi::class)
    private val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(jsonDecoder.asConverterFactory("application/json".toMediaType()))
        .client(httpClient.build())
        .baseUrl(BASE_URL)
        .build()

    /**
     * Retrofit service object for creating api calls
     */
    private val retrofitService: TFNSWApiService by lazy {
        retrofit.create(TFNSWApiService::class.java)
    }

    /**
     * DI implementation for repository
     */
    override val apiRepository: TFNSWApiRepository by lazy {
        NetworkTFNSWApiRepository(retrofitService)
    }
}
