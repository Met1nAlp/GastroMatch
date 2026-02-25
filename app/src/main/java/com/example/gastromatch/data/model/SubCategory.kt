package com.example.gastromatch.data.model

/**
 * Alt kategori bilgisi.
 * Her ana kategorinin alt kategorileri burada tanımlı.
 */
data class SubCategoryInfo(
    val id: String,
    val displayName: String,
    val emoji: String,
    val imageUrl: String = ""
)

object SubCategories {

    fun getForCategory(category: String): List<SubCategoryInfo> {
        return when (category) {
            "ANA_YEMEK" -> listOf(
                SubCategoryInfo(
                    "KEBAP_IZGARA", "Kebap & Izgara", "🥩",
                    "https://images.unsplash.com/photo-1603360946369-dc9bb6258143?q=80&w=800"
                ),
                SubCategoryInfo(
                    "EV_YEMEGI", "Ev Yemeği", "🍲",
                    "https://images.unsplash.com/photo-1543340904-0b1d843bccda?q=80&w=800"
                ),
                SubCategoryInfo(
                    "PIDE", "Pide & Lahmacun", "🫓",
                    "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?q=80&w=800"
                ),
                SubCategoryInfo(
                    "CORBA", "Çorba", "🥣",
                    "https://images.unsplash.com/photo-1547592166-23acbe346499?q=80&w=800"
                ),
                SubCategoryInfo(
                    "SOKAK_LEZZETI", "Sokak Lezzeti", "🌯",
                    "https://images.unsplash.com/photo-1634509120610-09695d36e257?q=80&w=800"
                )
            )

            "ATISTIRMALIK" -> listOf(
                SubCategoryInfo(
                    "SOKAK_LEZZETI", "Sokak Lezzeti", "🌮",
                    "https://images.unsplash.com/photo-1626700050856-e7669d2d8544?q=80&w=800"
                ),
                SubCategoryInfo(
                    "HAMUR_ISI", "Hamur İşi", "🥟",
                    "https://images.unsplash.com/photo-1627206478954-416198f48035?q=80&w=800"
                ),
                SubCategoryInfo(
                    "MEZE", "Meze", "🫕",
                    "https://images.unsplash.com/photo-1626804475297-411d87635e8d?q=80&w=800"
                ),
                SubCategoryInfo(
                    "FAST_FOOD", "Fast Food", "🍔",
                    "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?q=80&w=800"
                ),
                SubCategoryInfo(
                    "SALATA", "Salata", "🥗",
                    "https://images.unsplash.com/photo-1562967673-98440026e632?q=80&w=800"
                ),
                SubCategoryInfo(
                    "KAHVALTILIK", "Kahvaltılık", "🍳",
                    "https://images.unsplash.com/photo-1592417817098-8fd3d9eb14a5?q=80&w=800"
                )
            )

            "TATLI" -> listOf(
                SubCategoryInfo(
                    "GELENEKSEL", "Geleneksel", "🍯",
                    "https://images.unsplash.com/photo-1627042633095-8e7c102a9004?q=80&w=800"
                ),
                SubCategoryInfo(
                    "SERBETLI", "Şerbetli", "🍮",
                    "https://images.unsplash.com/photo-1621251336063-e597c41829e2?q=80&w=800"
                ),
                SubCategoryInfo(
                    "SUTLU", "Sütlü", "🍨",
                    "https://images.unsplash.com/photo-1596797038530-2c107229654b?q=80&w=800"
                ),
                SubCategoryInfo(
                    "CIKOLATALI", "Çikolatalı", "🍫",
                    "https://images.unsplash.com/photo-1600868742918-69273c5c160e?q=80&w=800"
                ),
                SubCategoryInfo(
                    "MEYVELI", "Meyveli", "🍎",
                    "https://images.unsplash.com/photo-1579372786545-d24232daf58c?q=80&w=800"
                )
            )

            "ICECEK" -> listOf(
                SubCategoryInfo(
                    "GELENEKSEL", "Geleneksel", "🫖",
                    "https://images.unsplash.com/photo-1563636608-4d57c5031b2c?q=80&w=800"
                ),
                SubCategoryInfo(
                    "SICAK", "Sıcak İçecek", "☕",
                    "https://images.unsplash.com/photo-1542990253-0d0f5be5f0ed?q=80&w=800"
                ),
                SubCategoryInfo(
                    "SOGUK", "Soğuk İçecek", "🧃",
                    "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?q=80&w=800"
                )
            )

            else -> emptyList()
        }
    }

    /**
     * Kategori başlığını döner.
     */
    fun getCategoryDisplayName(category: String): String {
        return when (category) {
            "ANA_YEMEK" -> "Ana Yemek"
            "ATISTIRMALIK" -> "Atıştırmalık"
            "TATLI" -> "Tatlı"
            "ICECEK" -> "İçecek"
            else -> category
        }
    }

    /**
     * Kategori emojisini döner.
     */
    fun getCategoryEmoji(category: String): String {
        return when (category) {
            "ANA_YEMEK" -> "🍖"
            "ATISTIRMALIK" -> "🥗"
            "TATLI" -> "🍰"
            "ICECEK" -> "☕"
            else -> "🍽️"
        }
    }
}
