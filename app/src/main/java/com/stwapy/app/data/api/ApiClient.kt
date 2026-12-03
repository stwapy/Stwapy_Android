package com.stwapy.app.data.api

import com.stwapy.app.BuildConfig
import com.stwapy.app.StwapyApplication
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    const val DEFAULT_EMULATOR_URL = "http://10.0.2.2:4000/api/v1/"
    const val DEFAULT_PHYSICAL_ADB_URL = "http://127.0.0.1:4000/api/v1/"
    const val DEFAULT_LOCALHOST_URL = "http://localhost:4000/api/v1/"

    fun normalizeUrl(rawUrl: String): String {
        var trimmed = rawUrl.trim()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            trimmed = "http://$trimmed"
        }
        if (!trimmed.endsWith("/")) {
            trimmed = "$trimmed/"
        }
        if (!trimmed.contains("/api/v1/")) {
            trimmed = if (trimmed.endsWith("/")) "${trimmed}api/v1/" else "$trimmed/api/v1/"
        }
        return trimmed
    }

    val currentBaseUrl: String
        get() {
            val saved = StwapyApplication.customBaseUrl
            return if (!saved.isNullOrBlank()) {
                normalizeUrl(saved)
            } else {
                try {
                    normalizeUrl(BuildConfig.BASE_URL)
                } catch (e: Exception) {
                    DEFAULT_EMULATOR_URL
                }
            }
        }

    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val token = StwapyApplication.authToken

        val requestBuilder = originalRequest.newBuilder()
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")

        if (!token.isNullOrEmpty()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        chain.proceed(requestBuilder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    @Volatile
    private var _apiService: StwapyApiService? = null

    val apiService: StwapyApiService
        get() {
            return _apiService ?: synchronized(this) {
                _apiService ?: buildService().also { _apiService = it }
            }
        }

    val marketplaceService: StwapyApiService get() = apiService

    fun updateBaseUrl(newUrl: String) {
        val normalized = normalizeUrl(newUrl)
        StwapyApplication.customBaseUrl = normalized
        synchronized(this) {
            _apiService = buildService(normalized)
        }
    }

    fun resetToDefaultUrl() {
        StwapyApplication.customBaseUrl = null
        synchronized(this) {
            _apiService = buildService(DEFAULT_EMULATOR_URL)
        }
    }

    private fun buildService(url: String = currentBaseUrl): StwapyApiService {
        return Retrofit.Builder()
            .baseUrl(url)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StwapyApiService::class.java)
    }
}
