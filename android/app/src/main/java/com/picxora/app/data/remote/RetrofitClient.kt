package com.picxora.app.data.remote

import com.picxora.app.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RetrofitClient(private val sessionManager: SessionManager) {
    private var cachedUrl: String? = null
    private var cachedApi: ApiService? = null

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val token = sessionManager.token.value
        val request = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        chain.proceed(request)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Synchronized
    fun api(): ApiService {
        val currentUrl = sessionManager.baseUrl.value
        val existing = cachedApi
        if (existing != null && cachedUrl == currentUrl) {
            return existing
        }
        val retrofit = Retrofit.Builder()
            .baseUrl(currentUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val created = retrofit.create(ApiService::class.java)
        cachedUrl = currentUrl
        cachedApi = created
        return created
    }
}

fun Throwable.readableError(fallback: String = "Something went wrong"): String {
    if (this is HttpException) {
        val raw = response()?.errorBody()?.string()
        if (!raw.isNullOrBlank()) {
            return try {
                JSONObject(raw).optString("error").ifBlank { fallback }
            } catch (_: Exception) {
                fallback
            }
        }
    }
    return message?.takeIf { it.isNotBlank() } ?: fallback
}
