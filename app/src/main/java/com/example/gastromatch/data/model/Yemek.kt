package com.example.gastromatch.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "yemekler",
    indices = [
        androidx.room.Index(value = ["category"]),
        androidx.room.Index(value = ["subCategory"]),
        androidx.room.Index(value = ["timeSlot"]),
        androidx.room.Index(value = ["weatherHint"])
    ]
)
data class Yemek(
    @PrimaryKey
    val id: Int,
    val name: String,
    @SerialName("imageurl")
    val imageUrl: String = "",
    val category: String, // "ANA_YEMEK", "TATLI", "ATISTIRMALIK", "ICECEK"
    @SerialName("subcategory")
    val subCategory: String = "", // "KEBAP_IZGARA", "EV_YEMEGI", "PIDE", "CORBA", "SOKAK_LEZZETI", ...
    @SerialName("backgroundcolor")
    val backgroundColor: Long = 0xFF141E30, // ARGB color for atmosphere engine
    val description: String = "",
    val keywords: String = "", // comma-separated: "et,kebap,acı,ızgara"
    @SerialName("timeslot")
    val timeSlot: String = "", // "SABAH", "OGLE", "AKSAM", "GECE", "HEPSI"
    @SerialName("weatherhint")
    val weatherHint: String = "", // "SICAK", "SOGUK", "HEPSI"
    val ingredients: String = "", // comma-separated ingredients
    val recipe: String = "", // step-by-step recipe text
    @SerialName("preptime")
    val prepTime: String = "" // e.g. "30 dk", "1 saat"
)
