package com.example.gastromatch.domain.usecase

import com.example.gastromatch.data.model.MoodType
import com.example.gastromatch.data.model.Yemek
import com.example.gastromatch.data.repository.YemekRepository
import java.util.Calendar

/**
 * Gets recommended foods based on mood, subcategory, time and weather context.
 * Progressive broadening for small result sets.
 */
class GetRecommendedFoodsUseCase(val repository: YemekRepository) {

    suspend operator fun invoke(
        mood: MoodType,
        subCategory: String? = null,
        hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        weather: String = "HEPSI"
    ): List<Yemek> {
        val category = mood.targetCategory
        val timeSlot = mapHourToTimeSlot(hour)

        var results: List<Yemek>

        if (!subCategory.isNullOrEmpty()) {
            // Alt kategori seçilmişse: önce subCategory + time + weather
            results = repository.getFilteredBySubCategory(category, subCategory, timeSlot, weather)

            // Broaden: subCategory + remove weather
            if (results.size < 5) {
                results = repository.getFilteredBySubCategory(category, subCategory, timeSlot, "HEPSI")
            }

            // Broaden: subCategory + remove time
            if (results.size < 5) {
                results = repository.getFilteredBySubCategory(category, subCategory, "HEPSI", "HEPSI")
            }

            // Fallback: all from subcategory
            if (results.isEmpty()) {
                results = repository.getBySubCategory(category, subCategory)
            }
        } else {
            // Tüm kategori: category + time + weather
            results = repository.getFilteredByCategory(category, timeSlot, weather)

            // Broaden: remove weather
            if (results.size < 5) {
                results = repository.getFilteredByCategory(category, timeSlot, "HEPSI")
            }

            // Broaden: remove time
            if (results.size < 5) {
                results = repository.getFilteredByCategory(category, "HEPSI", "HEPSI")
            }

            // Final fallback: all from category
            if (results.isEmpty()) {
                results = repository.getByCategory(category)
            }
        }

        return results.shuffled().take(15) // Max 15 cards to swipe
    }

    private fun mapHourToTimeSlot(hour: Int): String {
        return when (hour) {
            in 6..10 -> "SABAH"
            in 11..14 -> "OGLE"
            in 15..17 -> "ARA_OGUN"
            in 18..22 -> "AKSAM"
            else -> "GECE"
        }
    }
}

