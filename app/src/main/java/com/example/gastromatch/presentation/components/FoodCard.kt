package com.example.gastromatch.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gastromatch.data.model.Yemek

/**
 * Food display card with image, name, category badge, and description.
 */
@Composable
fun FoodCard(
    yemek: Yemek,
    modifier: Modifier = Modifier
) {
    val backgroundColor = remember(yemek.id) { Color(yemek.backgroundColor) }
    val categoryName = remember(yemek.category) { getCategoryDisplayName(yemek.category) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(480.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor.copy(alpha = 0.3f))
    ) {
        // Background image if available
        if (yemek.imageUrl.isNotEmpty()) {
            AsyncImage(
                model = yemek.imageUrl,
                contentDescription = yemek.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Food emoji placeholder when no image
        // Removed as per user request

        // Bottom gradient overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.5f)
                        )
                    )
                )
        )

        // Food info at bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            // Category badge
            Box(
                modifier = Modifier
                    .background(
                        color = backgroundColor.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Food name
            Text(
                text = yemek.name,
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Description
            Text(
                text = yemek.description,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}



private fun getCategoryDisplayName(category: String): String {
    return when (category) {
        "ANA_YEMEK" -> "Ana Yemek"
        "TATLI" -> "Tatlı"
        "ATISTIRMALIK" -> "Atıştırmalık"
        "ICECEK" -> "İçecek"
        "KAHVALTI" -> "Kahvaltı"
        else -> category
    }
}
