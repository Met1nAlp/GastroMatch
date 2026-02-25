package com.example.gastromatch.presentation.screens

import android.preference.PreferenceScreen
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.ColorFilter
import com.example.gastromatch.R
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastromatch.data.model.MoodType
import com.example.gastromatch.data.remote.DailyRecommendation
import com.example.gastromatch.presentation.components.GradientBackground
import com.example.gastromatch.presentation.components.MoodSelector
import com.example.gastromatch.ui.theme.GastroAccent
import com.example.gastromatch.ui.theme.GastroDark
import com.example.gastromatch.ui.theme.GastroPrimary
import com.example.gastromatch.ui.theme.WinnerGold
import kotlinx.coroutines.delay

/**
 * Stage 1: Context Screen
 * Shows detected context info (only if permission granted), mood selector, and daily AI recommendation
 */
@Composable
fun ContextScreen(
    city: String,
    hour: Int,
    minute: Int,
    weather: String,
    isLoading: Boolean,
    selectedMood: MoodType?,
    onMoodSelected: (MoodType) -> Unit,
    dailyRecommendation: DailyRecommendation?,
    isLoadingRecommendation: Boolean,
    onRecommendationClick: () -> Unit,
    locationPermissionGranted: Boolean,
    onBackToHome: () -> Unit
) {
    var showTitle by remember { mutableStateOf(false) }
    var showContext by remember { mutableStateOf(false) }
    var showMood by remember { mutableStateOf(false) }
    var showRecommendation by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        showTitle = true
        delay(300)
        showContext = true
        delay(300)
        showMood = true
        delay(400)
        showRecommendation = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background logo (watermark)
        Image(
            painter = painterResource(R.drawable.app_icon),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .size(300.dp)
                .alpha(0.05f),
            colorFilter = ColorFilter.tint(Color.White)
        )
        
        GradientBackground(targetColor = GastroDark) {
        Column(
            modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Animated title
            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn() + slideInVertically { -it }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Text(
                        text = "GastroMatch",
                        style = MaterialTheme.typography.displayLarge,
                        color = GastroPrimary,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Ne yesem krizini 60 saniyede çöz!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Context info chips — only show if permission granted
            AnimatedVisibility(
                visible = showContext && locationPermissionGranted && city.isNotBlank(),
                enter = fadeIn() + slideInVertically { it }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ContextChip(
                        icon = { Icon(Icons.Filled.LocationOn, null, tint = GastroPrimary, modifier = Modifier.size(18.dp)) },
                        text = city
                    )
                    ContextChip(
                        icon = { Icon(Icons.Filled.Schedule, null, tint = GastroPrimary, modifier = Modifier.size(18.dp)) },
                        text = String.format("%02d:%02d", hour, minute)
                    )
                    ContextChip(
                        icon = { Icon(Icons.Filled.CloudQueue, null, tint = GastroPrimary, modifier = Modifier.size(18.dp)) },
                        text = getWeatherDisplayName(weather)
                    )
                }
            }

            // Always show time even without location
            AnimatedVisibility(
                visible = showContext && !locationPermissionGranted,
                enter = fadeIn() + slideInVertically { it }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ContextChip(
                        icon = { Icon(Icons.Filled.Schedule, null, tint = GastroPrimary, modifier = Modifier.size(18.dp)) },
                        text = String.format("%02d:%02d", hour, minute)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Mood selector
            AnimatedVisibility(
                visible = showMood,
                enter = fadeIn() + slideInVertically { it }
            ) {
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = GastroPrimary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Lezzetler hazırlanıyor...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                } else {
                    MoodSelector(
                        selectedMood = selectedMood,
                        onMoodSelected = onMoodSelected
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Daily AI Recommendation
            AnimatedVisibility(
                visible = showRecommendation,
                enter = fadeIn() + slideInVertically { it }
            ) {
                DailyRecommendationCard(
                    recommendation = dailyRecommendation,
                    isLoading = isLoadingRecommendation,
                    hour = hour,
                    onClick = onRecommendationClick
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    }
}

@Composable
private fun DailyRecommendationCard(
    recommendation: DailyRecommendation?,
    isLoading: Boolean,
    hour: Int,
    onClick: () -> Unit
) {
    val timeLabel = when (hour) {
        in 6..10 -> "Bugün kahvaltıya"
        in 11..14 -> "Bugün öğleye"
        in 15..17 -> "Bugün ikindiye"
        in 18..22 -> "Bugün akşama"
        else -> "Gece atıştırmalık"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = recommendation != null) { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            GastroPrimary.copy(alpha = 0.2f),
                            GastroAccent.copy(alpha = 0.15f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            if (isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CircularProgressIndicator(
                        color = WinnerGold,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "AI öneri hazırlıyor...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            } else if (recommendation != null) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = WinnerGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$timeLabel ne pişirsem?",
                            style = MaterialTheme.typography.labelLarge,
                            color = WinnerGold,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recommendation.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = recommendation.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.7f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "👆 Tarifi görmek için dokun",
                        style = MaterialTheme.typography.labelSmall,
                        color = GastroPrimary.copy(alpha = 0.8f)
                    )
                }
            } else {
                // Fallback — should rarely appear now with offline fallback
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Öneri yükleniyor...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextChip(
    icon: @Composable () -> Unit,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        icon()
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

private fun getWeatherDisplayName(weather: String): String {
    return when (weather) {
        "SICAK" -> "Sıcak"
        "SOGUK" -> "Soğuk"
        else -> "Normal"
    }
}
