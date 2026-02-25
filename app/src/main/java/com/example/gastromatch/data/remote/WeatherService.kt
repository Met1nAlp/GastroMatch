package com.example.gastromatch.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Weather service using free Open-Meteo API.
 * No API key required.
 */
class WeatherService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    /**
     * Get weather condition (SICAK, SOGUK, NORMAL) based on lat/lon.
     * Returns temperature in Celsius as well.
     */
    suspend fun getCurrentWeather(lat: Double, lon: Double): String {
        return withContext(Dispatchers.IO) {
            try {
                val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true"
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val body = response.body?.string() ?: return@withContext "HEPSI"
                    val json = JSONObject(body)
                    val current = json.getJSONObject("current_weather")
                    val temp = current.getDouble("temperature")
                    val code = current.getInt("weathercode")

                    // Simple logic:
                    // Temp > 25 -> SICAK
                    // Temp < 10 -> SOGUK
                    // Else -> NORMAL (or HEPSI)
                    when {
                        temp > 25.0 -> "SICAK"
                        temp < 10.0 -> "SOGUK"
                        else -> "HEPSI" // "Normal" weather maps to HEPSI which means no specific filter
                    }
                } else {
                    "HEPSI"
                }

            } catch (e: Exception) {
                e.printStackTrace()
                "HEPSI"
            }
        }
    }

    suspend fun getCurrentTemperature(lat: Double, lon: Double): Int? {
        return withContext(Dispatchers.IO) {
            try {
                val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true"
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val body = response.body?.string() ?: return@withContext null
                    val json = JSONObject(body)
                    val current = json.getJSONObject("current_weather")
                    current.getDouble("temperature").toInt()
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }
    }
}
