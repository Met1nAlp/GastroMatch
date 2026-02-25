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

class GroqService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val apiKey = BuildConfig.GROQ_API_KEY
    val isConfigured: Boolean
        get() = apiKey != "YOUR_GROQ_API_KEY" && apiKey.isNotBlank()

    suspend fun getDailyRecommendation(
        hour: Int,
        weather: String,
        city: String
    ): DailyRecommendation? {
        if (!isConfigured) return null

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

                val prompt = """
                    Sen bir Türk mutfağı uzmanısın. Şehir: $city. Şu an $timeOfDay ve hava $weatherTr.
                    Bugün bu öğüne uygun tek bir Türk yemeği öner ve yanında ne yenebileceğini söyle.
                    
                    ÖNEMLİ: Çok detaylı ve profesyonel bir tarif hazırla.
                    
                    Cevabını SADECE aşağıdaki JSON formatında ver:
                    {
                      "name":"Yemek Adı",
                      "description":"Kısa iştah açıcı açıklama (2-3 cümle)",
                      "ingredients":[
                        "500g kıyma",
                        "2 adet orta boy soğan",
                        "3 adet domates",
                        "1 çay kaşığı tuz",
                        "1 çay kaşığı karabiber"
                      ],
                      "recipe":"1. Soğanları ince ince doğrayın ve zeytinyagında pembeleşene kadar kavurun.\n2. Kıymayı ekleyin ve suyunu çekene kadar pişirin.\n3. Domatesleri rendeleyin ve ekleyin, 5 dakika pişirin.\n4. Baharatları ekleyin ve karıştırın.\n5. Orta ateşte 15 dakika daha pişirin.",
                      "prepTime":"45 dk",
                      "menuSuggestions":{
                        "soup":"Mercimek Çorbası",
                        "appetizer":"Haydari",
                        "drink":"Ayran",
                        "dessert":"Sütlaç"
                      }
                    }
                    
                    KURALLAR:
                    - Malzemelerde MUTLAKA miktar belirt (gram, adet, kaşık vb.)
                    - Recipe'de en az 5-7 detaylı adım olsun
                    - Her adımda süre ve ateş ayarı belirt
                    - menuSuggestions'da sadece isim yaz, tarif verme
                    - Öğüne göre uygun olanları öner (kahvaltıda tatlı olmaz)
                """.trimIndent()

                val requestBody = JSONObject().apply {
                    put("model", "llama-3.3-70b-versatile")
                    put("messages", JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", prompt)
                        })
                    })
                    put("temperature", 0.9)
                    put("max_tokens", 2048)
                }

                val request = Request.Builder()
                    .url("https://api.groq.com/openai/v1/chat/completions")
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && responseBody != null) {
                    parseGroqResponse(responseBody)
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    private fun parseGroqResponse(responseBody: String): DailyRecommendation? {
        return try {
            val jsonResponse = JSONObject(responseBody)
            val choices = jsonResponse.getJSONArray("choices")
            val message = choices.getJSONObject(0).getJSONObject("message")
            val content = message.getString("content")

            val cleanJson = content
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

    suspend fun generateCustomMenuSuggestions(
        mainCategory: String,
        subCategory: String,
        servings: Int,
        dietType: String,
        prepTime: Int,
        city: String,
        weather: String
    ): List<String>? {
        if (!isConfigured) return null

        return withContext(Dispatchers.IO) {
            try {
                val dietInfo = if (dietType != "Yok") "Diyet: $dietType" else ""
                
                val prompt = """
                    Sen bir Türk mutfağı uzmanısın.
                    
                    Kullanıcı İsteği:
                    - Kategori: $mainCategory - $subCategory
                    - Kişi Sayısı: $servings
                    - Hazırlama Süresi: $prepTime dakika
                    $dietInfo
                    - Şehir: $city | Hava: $weather
                    
                    Bu kriterlere uygun 4-5 farklı yemek/tarif öner.
                    Cevabını SADECE JSON array formatında ver:
                    ["Yemek Adı 1", "Yemek Adı 2", "Yemek Adı 3", "Yemek Adı 4"]
                    
                    Sadece yemek isimlerini yaz, başka açıklama ekleme.
                """.trimIndent()

                val requestBody = JSONObject().apply {
                    put("model", "llama-3.3-70b-versatile")
                    put("messages", JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", prompt)
                        })
                    })
                    put("temperature", 0.8)
                    put("max_tokens", 512)
                }

                val request = Request.Builder()
                    .url("https://api.groq.com/openai/v1/chat/completions")
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && responseBody != null) {
                    val jsonResponse = JSONObject(responseBody)
                    val choices = jsonResponse.getJSONArray("choices")
                    val message = choices.getJSONObject(0).getJSONObject("message")
                    val content = message.getString("content")
                    
                    val cleanJson = content
                        .replace("```json", "")
                        .replace("```", "")
                        .trim()
                    
                    val menuArray = JSONArray(cleanJson)
                    val menus = mutableListOf<String>()
                    for (i in 0 until menuArray.length()) {
                        menus.add(menuArray.getString(i))
                    }
                    menus
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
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
        if (!isConfigured) return null

        return withContext(Dispatchers.IO) {
            try {
                val dietInfo = if (dietType != "Yok") "Diyet: $dietType" else ""
                
                val prompt = """
                    Sen bir Türk mutfağı uzmanısın.
                    
                    Kullanıcı "$menuName" tarifini seçti.
                    
                    Detaylar:
                    - Kategori: $mainCategory - $subCategory
                    - Kişi Sayısı: $servings
                    - Hazırlama Süresi: $prepTime dakika
                    $dietInfo
                    - Şehir: $city | Hava: $weather
                    
                    Bu yemek için ÇOK DETAYLI ve PROFESYONEL tarif hazırla.
                    
                    Cevabını SADECE aşağıdaki JSON formatında ver:
                    {
                      "name":"$menuName",
                      "description":"Yemeğin detaylı açıklaması (3-4 cümle, lezzet profili, doku, görünüm)",
                      "ingredients":[
                        "500g kıyma",
                        "2 adet orta boy soğan (ince doğranmış)",
                        "3 adet domates (rendelen miş)",
                        "1 çay kaşığı tuz",
                        "1/2 çay kaşığı karabiber",
                        "2 yemek kaşığı zeytinyagı"
                      ],
                      "recipe":"1. Soğanları ince ince doğrayın. Geniş bir tavada 2 yemek kaşığı zeytinyagını ısıtın ve soğanları orta ateşte 5-7 dakika pembeleşene kadar kavurun.\n2. Kıymayı tavaya ekleyin ve yüksek ateşte, sürekli karıştırarak 10 dakika pişirin. Kıyma suyunu tamamen çekene kadar bekleyin.\n3. Domatesleri rendeleyin ve tavaya ekleyin. Ateşi orta seviyeye alın ve 5 dakika pişirin.\n4. Tuz ve karabiberi ekleyin, iyice karıştırın.\n5. Tavanın kapağını kapatın ve kısık ateşte 15 dakika daha pişirin. Ara sıra karıştırın.\n6. Ateşten almadan önce 2 dakika dinlendirin. Sıcak olarak servis yapın.",
                      "prepTime":"$prepTime dk"
                    }
                    
                    KURALLAR:
                    - Malzemelerde MUTLAKA tam miktar belirt ($servings kişilik)
                    - Malzemelerde hazırlık şeklini belirt (doğranmış, rendelen miş vb.)
                    - Recipe'de en az 6-8 çok detaylı adım olsun
                    - Her adımda süre, ateş ayarı, teknik detaylar belirt
                    - Pişirme süresi $prepTime dakikayı geçmesin
                    - $dietInfo varsa buna uygun malzeme kullan
                """.trimIndent()

                val requestBody = JSONObject().apply {
                    put("model", "llama-3.3-70b-versatile")
                    put("messages", JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", prompt)
                        })
                    })
                    put("temperature", 0.7)
                    put("max_tokens", 2048)
                }

                val request = Request.Builder()
                    .url("https://api.groq.com/openai/v1/chat/completions")
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && responseBody != null) {
                    parseGroqResponse(responseBody)
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    suspend fun chatWithAI(
        userMessage: String,
        conversationHistory: List<Pair<String, Boolean>>, // (message, isUser)
        city: String,
        weather: String
    ): String {
        if (!isConfigured) return "AI servisi şu anda kullanılamıyor."

        return withContext(Dispatchers.IO) {
            try {
                val systemPrompt = """
                    Sen bir Türk mutfağı uzmanısın. Kullanıcının sorularına DOĞRUDAN ve DETAYLI cevap ver.
                    
                    KURALLAR:
                    - Tarif istenirse: Malzeme listesi + adım adım yapılış yaz
                    - Öneri istenirse: 2-3 yemek öner, kısa açıkla
                    - Soru sorulursa: Net cevap ver
                    - Gereksiz sohbet yapma, direkt konuya gir
                    - Emoji kullanma
                    
                    Şehir: $city | Hava: $weather
                """.trimIndent()

                val requestBody = JSONObject().apply {
                    put("model", "llama-3.3-70b-versatile")
                    put("messages", JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "system")
                            put("content", systemPrompt)
                        })
                        // Sohbet geçmişini ekle
                        conversationHistory.forEach { (message, isUser) ->
                            put(JSONObject().apply {
                                put("role", if (isUser) "user" else "assistant")
                                put("content", message)
                            })
                        }
                        // Son mesajı ekle
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", userMessage)
                        })
                    })
                    put("temperature", 0.3)
                    put("max_tokens", 1500)
                }

                val request = Request.Builder()
                    .url("https://api.groq.com/openai/v1/chat/completions")
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && responseBody != null) {
                    val jsonResponse = JSONObject(responseBody)
                    val choices = jsonResponse.getJSONArray("choices")
                    val message = choices.getJSONObject(0).getJSONObject("message")
                    message.getString("content")
                } else {
                    "Üzgünüm, şu anda yanıt veremiyorum."
                }
            } catch (e: Exception) {
                "Bir hata oluştu: ${e.message}"
            }
        }
    }
}
