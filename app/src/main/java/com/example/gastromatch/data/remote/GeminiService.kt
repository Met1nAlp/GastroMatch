package com.example.gastromatch.data.remote

import com.example.gastromatch.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Gemini AI service for daily food recommendations with recipes.
 * Uses Groq API with Llama 3.3 70B model for faster and free inference.
 */
class GeminiService {

    private val groqService = GroqService()
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val apiKey = BuildConfig.GEMINI_API_KEY
    val isConfigured: Boolean
        get() = groqService.isConfigured || (apiKey != "YOUR_GEMINI_API_KEY" && apiKey.isNotBlank())

    /**
     * Get a daily food recommendation from Gemini AI.
     */
    suspend fun getDailyRecommendation(
        hour: Int,
        weather: String,
        city: String
    ): DailyRecommendation? {
        // Try Groq first (faster and free)
        groqService.getDailyRecommendation(hour, weather, city)?.let {
            return it
        }

        // Fallback to Gemini if Groq fails
        if (!isConfigured) return getOfflineRecommendation(hour)

        return withContext(Dispatchers.IO) {
            try {
                val timeOfDay = when (hour) {
                    in 6..10 -> "sabah kahvaltı vakti"
                    in 11..14 -> "öğle yemeği vakti"
                    in 15..17 -> "ikindi vakti"
                    in 18..21 -> "akşam yemeği vakti"
                    else -> "gece geç saatler"
                }

                val weatherTr = when (weather) {
                    "SICAK" -> "sıcak"
                    "SOGUK" -> "soğuk"
                    else -> "ılıman"
                }

                val prompt = buildString {
                    append("Sen bir Türk mutfağı uzmanısın. ")
                    append("Şehir: $city. Şu an $timeOfDay ve hava $weatherTr. ")
                    append("Bugün bu öğüne uygun tek bir Türk yemeği öner ve yanında ne yenebileceğini söyle. ")
                    append("Cevabını SADECE aşağıdaki JSON formatında ver, başka hiçbir açıklama veya metin ekleme:\n")
                    append("{\"name\":\"Yemek Adı\",\"description\":\"Kısa iştah açıcı açıklama\",")
                    append("\"ingredients\":[\"malzeme1\",\"malzeme2\"],")
                    append("\"recipe\":\"1. Adım\\n2. Adım\\n3. Adım\",")
                    append("\"prepTime\":\"30 dk\",")
                    append("\"menuSuggestions\":{\"soup\":\"Mercimek Çorbası\",\"appetizer\":\"Haydari\",\"drink\":\"Ayran\",\"dessert\":\"Sütlaç\"}}")
                    append("\nNOT: menuSuggestions'da sadece isim yaz, tarif verme. Öğüne göre uygun olanları öner.")
                }

                val requestBody = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().apply {
                                    put("text", prompt)
                                })
                            })
                        })
                    })
                    put("generationConfig", JSONObject().apply {
                        put("temperature", 0.9)
                        put("maxOutputTokens", 8192)
                    })
                }

                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && responseBody != null) {
                    parseGeminiResponse(responseBody) ?: getOfflineRecommendation(hour)
                } else {
                    getOfflineRecommendation(hour)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                getOfflineRecommendation(hour)
            }
        }
    }

    private fun parseGeminiResponse(responseBody: String): DailyRecommendation? {
        return try {
            val jsonResponse = JSONObject(responseBody)
            val candidates = jsonResponse.getJSONArray("candidates")
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            val text = parts.getJSONObject(0).getString("text")

            // Clean up - remove markdown code fences
            val cleanJson = text
                .replace("```json", "")
                .replace("```", "")
                .trim()

            val foodJson = JSONObject(cleanJson)

            val ingredientsList = mutableListOf<String>()
            val ingredientsArray = foodJson.getJSONArray("ingredients")
            for (i in 0 until ingredientsArray.length()) {
                ingredientsList.add(ingredientsArray.getString(i))
            }

            val menuSuggestions = if (foodJson.has("menuSuggestions")) {
                val menuJson = foodJson.getJSONObject("menuSuggestions")
                MenuSuggestions(
                    soup = menuJson.optString("soup", null),
                    appetizer = menuJson.optString("appetizer", null),
                    drink = menuJson.optString("drink", null),
                    dessert = menuJson.optString("dessert", null)
                )
            } else null

            DailyRecommendation(
                name = foodJson.getString("name"),
                description = foodJson.optString("description", ""),
                ingredients = ingredientsList,
                recipe = foodJson.optString("recipe", ""),
                prepTime = foodJson.optString("prepTime", "30 dk"),
                imageUrl = "",
                menuSuggestions = menuSuggestions
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Chat with AI assistant
     */
    suspend fun generateCustomMenuSuggestions(
        mainCategory: String,
        subCategory: String,
        servings: Int,
        dietType: String,
        prepTime: Int,
        city: String,
        weather: String
    ): List<String>? {
        return groqService.generateCustomMenuSuggestions(
            mainCategory, subCategory, servings, dietType, prepTime, city, weather
        )
    }

    suspend fun generateDetailedRecipe(
        menuName: String,
        mainCategory: String,
        subCategory: String,
        servings: Int,
        dietType: String,
        prepTime: Int,
        city: String,
        weather: String
    ): DailyRecommendation? {
        return groqService.generateDetailedRecipe(
            menuName, mainCategory, subCategory, servings, dietType, prepTime, city, weather
        )
    }

    /**
     * Chat with AI assistant
     */
    suspend fun chatWithAI(
        userMessage: String,
        conversationHistory: List<Pair<String, Boolean>>, // (message, isUser)
        city: String,
        weather: String
    ): String {
        // Try Groq first (faster and free)
        if (groqService.isConfigured) {
            return groqService.chatWithAI(userMessage, conversationHistory, city, weather)
        }

        // Fallback to Gemini
        if (!isConfigured) return "AI servisi şu anda kullanılamıyor."

        return withContext(Dispatchers.IO) {
            try {
                val systemPrompt = "Sen bir Türk mutfağı uzmanısın. DOĞRUDAN ve DETAYLI cevap ver. Tarif istenirse malzeme + adımlar yaz. Şehir: $city, Hava: $weather"
                val fullPrompt = buildString {
                    append(systemPrompt)
                    append("\n\nSohbet geçmişi:\n")
                    conversationHistory.takeLast(5).forEach { (msg, isUser) ->
                        append(if (isUser) "Kullanıcı: " else "Asistan: ")
                        append(msg)
                        append("\n")
                    }
                    append("\nKullanıcı: $userMessage")
                }

                val requestBody = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().apply {
                                    put("text", fullPrompt)
                                })
                            })
                        })
                    })
                    put("generationConfig", JSONObject().apply {
                        put("temperature", 0.3)
                        put("maxOutputTokens", 1500)
                    })
                }

                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && responseBody != null) {
                    val jsonResponse = JSONObject(responseBody)
                    val candidates = jsonResponse.getJSONArray("candidates")
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.getJSONObject("content")
                    val parts = content.getJSONArray("parts")
                    parts.getJSONObject(0).getString("text")
                } else {
                    "Üzgünüm, şu anda yanıt veremiyorum."
                }
            } catch (e: Exception) {
                "Bir hata oluştu: ${e.message}"
            }
        }
    }

    /**
     * Fallback recommendation when Gemini API is unavailable.
     */
    private fun getOfflineRecommendation(hour: Int): DailyRecommendation {
        return when (hour) {
            in 6..10 -> DailyRecommendation(
                "Menemen", "Domatesli, biberli enfes bir kahvaltılık",
                listOf("3 yumurta", "2 domates", "2 biber", "soğan", "zeytinyağı"),
                "1. Soğan ve biberleri kavurun\n2. Domatesleri ekleyin\n3. Yumurtaları kırıp karıştırın\n4. Ekmekle servis edin",
                "15 dk", ""
            )
            in 11..14 -> DailyRecommendation(
                "Kuru Fasulye & Pilav", "Ev yemeğinin klasiği, yanında turşu ile",
                listOf("Kuru fasulye", "Pirinç", "Soğan", "Salça", "Tereyağı"),
                "1. Fasulyeleri gece ıslatın\n2. Soğan ve salçayla kavurun\n3. Fasulyeleri ekleyip pişirin\n4. Pilav yapıp birlikte servis edin",
                "1.5 saat", ""
            )
            in 15..17 -> DailyRecommendation(
                "Gözleme", "İçi bol peynirli ve ıspanaklı el açması gözleme",
                listOf("Un", "Su", "Ispanak", "Beyaz peynir", "Tereyağı"),
                "1. Hamuru yoğurun\n2. İnce açın\n3. İç malzemeyi koyun\n4. Sacda pişirin",
                "30 dk", ""
            )
            in 18..22 -> DailyRecommendation(
                "Karnıyarık", "Patlıcanlı, kıymalı geleneksel lezzet",
                listOf("4 patlıcan", "300g kıyma", "2 domates", "Soğan", "Sarımsak"),
                "1. Patlıcanları kızartın\n2. Kıyma harcını kavurun\n3. Patlıcanları doldurun\n4. Fırında 20 dk pişirin",
                "1 saat", ""
            )
            else -> DailyRecommendation(
                "Tost", "Gece atıştırması, kaşarlı sucuklu tost",
                listOf("Tost ekmeği", "Kaşar peyniri", "Sucuk"),
                "1. Malzemeleri ekmeğe koyun\n2. Tost makinesinde kızartın\n3. Dilimleyip servis edin",
                "10 dk", ""
            )
        }
    }
}

data class DailyRecommendation(
    val name: String,
    val description: String,
    val ingredients: List<String>,
    val recipe: String,
    val prepTime: String,
    val imageUrl: String = "",
    val menuSuggestions: MenuSuggestions? = null
) {
    val foodName: String get() = name
    val reason: String get() = description
    val question: String get() = "Bugün öğleye ne pişirsem?"
}

data class MenuSuggestions(
    val soup: String? = null,
    val appetizer: String? = null,
    val drink: String? = null,
    val dessert: String? = null
)
