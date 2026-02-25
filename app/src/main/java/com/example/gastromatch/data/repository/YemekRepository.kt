package com.example.gastromatch.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.gastromatch.data.local.YemekDao
import com.example.gastromatch.data.model.Yemek
import com.example.gastromatch.data.remote.SupabaseService
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(name = "gastromatch_prefs")

/**
 * Single source of truth for food data.
 * Tries Supabase first, falls back to local Room DB.
 */
class YemekRepository(
    private val yemekDao: YemekDao,
    private val supabaseService: SupabaseService,
    private val context: Context
) {

    private var dataLoaded = false
    private val SYNC_INTERVAL = 24 * 60 * 60 * 1000L // 24 saat
    private val LAST_SYNC_KEY = longPreferencesKey("last_sync_time")

    /**
     * Ensure data is synced from Supabase to Room (once per session or 24h).
     */
    suspend fun ensureDataLoaded() {
        if (dataLoaded) return
        
        val localCount = yemekDao.getCount()
        val lastSyncTime = context.dataStore.data.first()[LAST_SYNC_KEY] ?: 0L
        val currentTime = System.currentTimeMillis()
        
        // Eğer local veri varsa ve son sync 24 saatten yeniyse sync yapma
        if (localCount > 0 && (currentTime - lastSyncTime) < SYNC_INTERVAL) {
            dataLoaded = true
            return
        }
        
        if (supabaseService.isConfigured) {
            try {
                val remoteFoods = supabaseService.fetchYemekler()
                if (!remoteFoods.isNullOrEmpty()) {
                    yemekDao.deleteAll()
                    yemekDao.insertAll(remoteFoods)
                    context.dataStore.edit { prefs ->
                        prefs[LAST_SYNC_KEY] = currentTime
                    }
                    dataLoaded = true
                    return
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        // Local fallback is always available from seed
        dataLoaded = true
    }

    /**
     * Get all foods - tries remote first, then local cache.
     */
    suspend fun getAllYemekler(): List<Yemek> {
        return yemekDao.getAllYemekler()
    }

    /**
     * Get filtered foods based on categories, time, and weather.
     */
    suspend fun getFilteredYemekler(
        categories: List<String>,
        timeSlot: String,
        weatherHint: String
    ): List<Yemek> {
        return yemekDao.getFilteredYemekler(categories, timeSlot, weatherHint)
    }

    /**
     * Get filtered foods by single category with time/weather.
     */
    suspend fun getFilteredByCategory(
        category: String,
        timeSlot: String,
        weatherHint: String
    ): List<Yemek> {
        return yemekDao.getFilteredByCategory(category, timeSlot, weatherHint)
    }

    /**
     * Get filtered foods by category and subcategory with time/weather.
     */
    suspend fun getFilteredBySubCategory(
        category: String,
        subCategory: String,
        timeSlot: String,
        weatherHint: String
    ): List<Yemek> {
        return yemekDao.getFilteredBySubCategory(category, subCategory, timeSlot, weatherHint)
    }

    /**
     * Get foods by specific category.
     */
    suspend fun getByCategory(category: String): List<Yemek> {
        return yemekDao.getByCategory(category)
    }

    /**
     * Get foods by subcategory.
     */
    suspend fun getBySubCategory(category: String, subCategory: String): List<Yemek> {
        return yemekDao.getBySubCategory(category, subCategory)
    }

    /**
     * Get foods by multiple categories.
     */
    suspend fun getByCategories(categories: List<String>): List<Yemek> {
        return yemekDao.getByCategories(categories)
    }

    /**
     * Get a random image URL for a specific subcategory.
     */
    suspend fun getRandomImageForSubCategory(subCategory: String): String? {
        return yemekDao.getRandomImageForSubCategory(subCategory)
    }
}

