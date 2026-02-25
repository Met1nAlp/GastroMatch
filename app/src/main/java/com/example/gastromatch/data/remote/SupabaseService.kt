package com.example.gastromatch.data.remote

import com.example.gastromatch.BuildConfig
import com.example.gastromatch.data.model.Yemek
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Supabase REST client for fetching food data from cloud.
 * Falls back gracefully when keys are not configured.
 */
class SupabaseService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val supabaseUrl = BuildConfig.SUPABASE_URL
    private val supabaseKey = BuildConfig.SUPABASE_KEY

    val isConfigured: Boolean
        get() = supabaseUrl != "YOUR_SUPABASE_URL" && supabaseKey != "YOUR_SUPABASE_KEY"

    /**
     * Fetch all foods from Supabase.
     * Returns null if not configured or on error.
     */
    suspend fun fetchYemekler(): List<Yemek>? {
        if (!isConfigured) return null

        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url("$supabaseUrl/rest/v1/yemekler?select=*")
                    .addHeader("apikey", supabaseKey)
                    .addHeader("Authorization", "Bearer $supabaseKey")
                    .addHeader("Content-Type", "application/json")
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    response.body?.string()?.let { body ->
                        json.decodeFromString<List<Yemek>>(body)
                    }
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}
