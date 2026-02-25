package com.example.gastromatch.data.model

import com.example.gastromatch.R

/**
 * Kullanıcı ruh hali seçenekleri.
 * Her mood bir ana kategoriye karşılık gelir.
 */
enum class MoodType(
    val displayName: String,
    val targetCategory: String,
    val imageRes: Int
) {
    KURT_GIBIYIM("Kurt Gibiyim", "ANA_YEMEK", R.drawable.mood_kurt_gibiyim),
    TATLI_KRIZI("Tatlı Krizi", "TATLI", R.drawable.mood_tatli_krizi),
    HAFIF_BIR_SEYLER("Hafif Bir Şeyler", "ATISTIRMALIK", R.drawable.mood_hafif_seyler),
    BIR_SEYLER_ICEYIM("Bir Şeyler İçeyim", "ICECEK", R.drawable.mood_icecek);
}
