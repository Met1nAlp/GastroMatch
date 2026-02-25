package com.example.gastromatch.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.gastromatch.data.remote.DailyRecommendation
import com.example.gastromatch.data.remote.MenuSuggestions
import org.json.JSONArray
import org.json.JSONObject

class PreferencesManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("gastromatch_prefs", Context.MODE_PRIVATE)
    
    fun saveDailyRecommendation(recommendation: DailyRecommendation, mealPeriod: Int) {
        val json = JSONObject().apply {
            put("name", recommendation.name)
            put("description", recommendation.description)
            put("ingredients", JSONArray(recommendation.ingredients))
            put("recipe", recommendation.recipe)
            put("prepTime", recommendation.prepTime)
            put("imageUrl", recommendation.imageUrl)
            recommendation.menuSuggestions?.let { menu ->
                put("menuSuggestions", JSONObject().apply {
                    put("soup", menu.soup ?: "")
                    put("appetizer", menu.appetizer ?: "")
                    put("drink", menu.drink ?: "")
                    put("dessert", menu.dessert ?: "")
                })
            }
        }
        
        prefs.edit()
            .putString("daily_recommendation", json.toString())
            .putInt("daily_recommendation_period", mealPeriod)
            .apply()
    }
    
    fun getDailyRecommendation(): Pair<DailyRecommendation?, Int> {
        val jsonString = prefs.getString("daily_recommendation", null) ?: return null to -1
        val mealPeriod = prefs.getInt("daily_recommendation_period", -1)
        
        return try {
            val json = JSONObject(jsonString)
            val ingredients = mutableListOf<String>()
            val ingredientsArray = json.getJSONArray("ingredients")
            for (i in 0 until ingredientsArray.length()) {
                ingredients.add(ingredientsArray.getString(i))
            }
            
            val menuSuggestions = if (json.has("menuSuggestions")) {
                val menuJson = json.getJSONObject("menuSuggestions")
                MenuSuggestions(
                    soup = menuJson.optString("soup").takeIf { it.isNotEmpty() },
                    appetizer = menuJson.optString("appetizer").takeIf { it.isNotEmpty() },
                    drink = menuJson.optString("drink").takeIf { it.isNotEmpty() },
                    dessert = menuJson.optString("dessert").takeIf { it.isNotEmpty() }
                )
            } else null
            
            val recommendation = DailyRecommendation(
                name = json.getString("name"),
                description = json.getString("description"),
                ingredients = ingredients,
                recipe = json.getString("recipe"),
                prepTime = json.getString("prepTime"),
                imageUrl = json.optString("imageUrl", ""),
                menuSuggestions = menuSuggestions
            )
            
            recommendation to mealPeriod
        } catch (e: Exception) {
            null to -1
        }
    }
    
    fun saveLastGeneratedRecipe(recommendation: DailyRecommendation) {
        val json = JSONObject().apply {
            put("name", recommendation.name)
            put("description", recommendation.description)
            put("ingredients", JSONArray(recommendation.ingredients))
            put("recipe", recommendation.recipe)
            put("prepTime", recommendation.prepTime)
            put("imageUrl", recommendation.imageUrl)
        }
        
        prefs.edit()
            .putString("last_generated_recipe", json.toString())
            .apply()
    }
    
    fun getLastGeneratedRecipe(): DailyRecommendation? {
        val jsonString = prefs.getString("last_generated_recipe", null) ?: return null
        
        return try {
            val json = JSONObject(jsonString)
            val ingredients = mutableListOf<String>()
            val ingredientsArray = json.getJSONArray("ingredients")
            for (i in 0 until ingredientsArray.length()) {
                ingredients.add(ingredientsArray.getString(i))
            }
            
            DailyRecommendation(
                name = json.getString("name"),
                description = json.getString("description"),
                ingredients = ingredients,
                recipe = json.getString("recipe"),
                prepTime = json.getString("prepTime"),
                imageUrl = json.optString("imageUrl", "")
            )
        } catch (e: Exception) {
            null
        }
    }
    
    fun saveTutorialCompleted() {
        prefs.edit().putBoolean("tutorial_completed", true).apply()
    }
    
    fun isTutorialCompleted(): Boolean {
        return prefs.getBoolean("tutorial_completed", false)
    }
}
