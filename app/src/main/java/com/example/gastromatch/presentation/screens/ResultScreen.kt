package com.example.gastromatch.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastromatch.data.model.Yemek
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.gastromatch.presentation.components.GradientBackground
import com.example.gastromatch.presentation.components.RestaurantCard
import com.example.gastromatch.ui.theme.WinnerGold
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(
    champion: Yemek?,
    onPlayAgain: () -> Unit,
    onBackToSubCategory: () -> Unit
) {
    var showCrown by remember { mutableStateOf(false) }
    var showName by remember { mutableStateOf(false) }
    var showRestaurants by remember { mutableStateOf(false) }

    BackHandler {
        onBackToSubCategory()
    }

    val crownScale by animateFloatAsState(
        targetValue = if (showCrown) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "crownScale"
    )

    LaunchedEffect(Unit) {
        delay(200)
        showCrown = true
        delay(500)
        showName = true
        delay(400)
        showRestaurants = true
    }

    val bgColor = champion?.let { Color(it.backgroundColor) } ?: Color(0xFF1A1A2E)

    Box(modifier = Modifier.fillMaxSize()) {
        if (champion?.imageUrl?.isNotEmpty() == true) {
            AsyncImage(
                model = champion.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f))
            )
        } else {
            GradientBackground(targetColor = bgColor) { }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 60.dp, start = 24.dp, end = 24.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedVisibility(
                    visible = showCrown,
                    enter = scaleIn()
                ) {
                    if (champion?.imageUrl?.isNotEmpty() == true) {
                        AsyncImage(
                            model = champion.imageUrl,
                            contentDescription = champion.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(250.dp)
                                .clip(CircleShape)
                                .border(4.dp, WinnerGold, CircleShape)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedVisibility(
                visible = showName,
                enter = fadeIn() + slideInVertically { it }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Şampiyon!",
                        style = MaterialTheme.typography.displayMedium,
                        color = WinnerGold,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = champion?.name ?: "",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        fontSize = 42.sp
                    )
                    
                    Text(
                        text = champion?.description ?: "",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            AnimatedVisibility(
                visible = showRestaurants,
                enter = fadeIn() + slideInVertically { it }
            ) {
                Column {
                    Text(
                        text = "📍 Sana En Yakın Mekanlar",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "4.5 puan üzeri, şu an açık",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.5f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val restaurantName = champion?.name ?: "Restoran"
                    RestaurantCard(
                        restaurantName = "$restaurantName Usta",
                        rating = 4.7,
                        distance = "1.2 km",
                        isOpen = true,
                        onGetDirections = { },
                        onOrder = { }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    RestaurantCard(
                        restaurantName = "Meşhur $restaurantName",
                        rating = 4.5,
                        distance = "2.4 km",
                        isOpen = true,
                        onGetDirections = { },
                        onOrder = { }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    RestaurantCard(
                        restaurantName = "$restaurantName Sarayı",
                        rating = 4.6,
                        distance = "3.1 km",
                        isOpen = false,
                        onGetDirections = { },
                        onOrder = { }
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    OutlinedButton(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "Ana Sayfaya Dön",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
