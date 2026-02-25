package com.example.gastromatch.data.local

import android.content.Context
import com.example.gastromatch.data.model.Yemek
import org.json.JSONArray

/**
 * JSON dosyasından yemek verilerini yükler.
 * foods.json'daki verileri Yemek nesnelerine dönüştürür.
 */
object FoodDataLoader {

    fun loadFoods(context: Context): List<Yemek> {
        return try {
            val jsonString = context.assets.open("foods.json")
                .bufferedReader()
                .use { it.readText() }

            val jsonArray = JSONArray(jsonString)
            val foods = mutableListOf<Yemek>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)

                val id = obj.getInt("id")
                val name = obj.getString("name")

                // "Kola" filtreleme
                if (name == "Kola" || id == 49) continue

                val category = obj.optString("category", "ANA_YEMEK")
                val subCategory = obj.optString("subCategory", "")

                foods.add(
                    Yemek(
                        id = id,
                        name = name,
                        imageUrl = obj.optString("imageUrl", ""),
                        category = category,
                        subCategory = subCategory,
                        backgroundColor = obj.optLong("backgroundColor", 0xFF1A1A2E),
                        description = obj.optString("description", ""),
                        keywords = obj.optString("keywords", ""),
                        timeSlot = obj.optString("timeSlot", "HEPSI"),
                        weatherHint = obj.optString("weatherHint", "HEPSI"),
                        ingredients = obj.optString("ingredients", ""),
                        recipe = obj.optString("recipe", ""),
                        prepTime = obj.optString("prepTime", "")
                    )
                )
            }

            foods
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
