package com.example.gastromatch.presentation.screens


import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastromatch.data.model.Yemek
import com.example.gastromatch.presentation.components.DraggableCard
import com.example.gastromatch.presentation.components.FoodCard
import com.example.gastromatch.presentation.components.GradientBackground
import com.example.gastromatch.ui.theme.GastroPrimary
import com.example.gastromatch.ui.theme.SwipeLeft
import com.example.gastromatch.ui.theme.SwipeRight

/**
 * Stage 2: Swipe Screen
 * Tinder-like card swiping with dynamic atmospheric background
 */
@Composable
fun SwipeScreen(
    currentFood: Yemek?,
    currentIndex: Int,
    totalFoods: Int,
    likedCount: Int,
    backgroundColor: Color,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
    onBack: () -> Unit,
    showTutorial: Boolean = false,
    tutorialSwipedRight: Boolean = false,
    tutorialSwipedLeft: Boolean = false
) {
    var swipeProgress by remember { mutableFloatStateOf(0f) }
    
    // Calculate background color based on swipe
    val bgColor = when {
        swipeProgress > 0 -> {
            // Sağa kaydırma - yeşil (daha belirgin)
            androidx.compose.ui.graphics.lerp(
                backgroundColor,
                Color(0xFF4CAF50),
                (swipeProgress * 2f).coerceIn(0f, 0.6f)
            )
        }
        swipeProgress < 0 -> {
            // Sola kaydırma - kırmızı (daha belirgin)
            androidx.compose.ui.graphics.lerp(
                backgroundColor,
                Color(0xFFE53935),
                ((-swipeProgress) * 2f).coerceIn(0f, 0.6f)
            )
        }
        else -> backgroundColor
    }

    BackHandler {
        onBack()
    }

    GradientBackground(targetColor = bgColor) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar (Back + Progress)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                // Back Button
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color.White
                    )
                }

                // Progress Info (Centered)
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Kaydır ve Keşfet",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$likedCount beğeni",
                        style = MaterialTheme.typography.titleMedium,
                        color = SwipeRight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { if (totalFoods > 0) (currentIndex + 1).toFloat() / totalFoods else 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = GastroPrimary,
                trackColor = Color.White.copy(alpha = 0.2f)
            )

            Text(
                text = "${currentIndex + 1} / $totalFoods",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Card stack
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                if (currentFood != null) {
                    key(currentFood.id) {
                        DraggableCard(
                            onSwipeRight = onSwipeRight,
                            onSwipeLeft = onSwipeLeft,
                            onSwipeProgress = { progress -> swipeProgress = progress },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FoodCard(yemek = currentFood)
                        }
                    }
                } else {
                    Text(
                        text = "Kartlar bitti!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
            }
        }
        
        // Tutorial Dialog
        if (showTutorial) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                androidx.compose.material3.Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(
                                        if (tutorialSwipedLeft) Color(0xFFE53935) else Color(0xFFE0E0E0),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "⬅️",
                                    fontSize = 32.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Pas için \nSola Kaydır",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (tutorialSwipedLeft) Color(0xFFE53935) else Color(0xFF757575),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(
                                        if (tutorialSwipedRight) Color(0xFF4CAF50) else Color(0xFFE0E0E0),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "➡️",
                                    fontSize = 32.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Beğenmek için \nSağa Kaydır",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (tutorialSwipedRight) Color(0xFF4CAF50) else Color(0xFF757575),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        

                    }
                }
            }
        }
    }
}
