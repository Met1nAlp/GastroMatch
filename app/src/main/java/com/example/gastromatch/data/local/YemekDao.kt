package com.example.gastromatch.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.gastromatch.data.model.Yemek

@Dao
interface YemekDao {

    @Query("SELECT * FROM yemekler")
    suspend fun getAllYemekler(): List<Yemek>

    @Query("SELECT * FROM yemekler WHERE category = :category")
    suspend fun getByCategory(category: String): List<Yemek>

    @Query("SELECT * FROM yemekler WHERE category IN (:categories)")
    suspend fun getByCategories(categories: List<String>): List<Yemek>

    @Query("SELECT * FROM yemekler WHERE category = :category AND subCategory = :subCategory")
    suspend fun getBySubCategory(category: String, subCategory: String): List<Yemek>

    @Query("""
        SELECT * FROM yemekler 
        WHERE (:timeSlot = 'HEPSI' OR timeSlot = :timeSlot OR timeSlot = 'HEPSI')
        AND (:weatherHint = 'HEPSI' OR weatherHint = :weatherHint OR weatherHint = 'HEPSI')
        AND category IN (:categories)
    """)
    suspend fun getFilteredYemekler(
        categories: List<String>,
        timeSlot: String,
        weatherHint: String
    ): List<Yemek>

    @Query("""
        SELECT * FROM yemekler 
        WHERE category = :category
        AND (:timeSlot = 'HEPSI' OR timeSlot = :timeSlot OR timeSlot = 'HEPSI')
        AND (:weatherHint = 'HEPSI' OR weatherHint = :weatherHint OR weatherHint = 'HEPSI')
    """)
    suspend fun getFilteredByCategory(
        category: String,
        timeSlot: String,
        weatherHint: String
    ): List<Yemek>

    @Query("""
        SELECT * FROM yemekler 
        WHERE category = :category AND subCategory = :subCategory
        AND (:timeSlot = 'HEPSI' OR timeSlot = :timeSlot OR timeSlot = 'HEPSI')
        AND (:weatherHint = 'HEPSI' OR weatherHint = :weatherHint OR weatherHint = 'HEPSI')
    """)
    suspend fun getFilteredBySubCategory(
        category: String,
        subCategory: String,
        timeSlot: String,
        weatherHint: String
    ): List<Yemek>

    @Query("SELECT imageUrl FROM yemekler WHERE subCategory = :subCategory AND imageUrl != '' ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomImageForSubCategory(subCategory: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(yemekler: List<Yemek>)

    @Query("SELECT COUNT(*) FROM yemekler")
    suspend fun getCount(): Int

    @Query("DELETE FROM yemekler")
    suspend fun deleteAll()
}

