package com.example.gastromatch.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastromatch.data.model.MoodType
import com.example.gastromatch.data.remote.DailyRecommendation

@Composable
fun WelcomeScreen(
    city: String,
    hour: Int,
    minute: Int,
    weather: String,
    temperature: Int?,
    selectedMood: MoodType?,
    onMoodSelected: (MoodType) -> Unit,
    dailyRecommendation: DailyRecommendation?,
    isLoadingRecommendation: Boolean,
    onRecommendationClick: () -> Unit,
    onChatClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF5C1A1A),
                        Color(0xFF3E1F1F),
                        Color(0xFF8B6914)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "GastroMatch",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD4AF37)
            )
            Text(
                text = "Ne yesem krizini 60 saniyede çöz!",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(city.ifEmpty { "Konum Yok" }, color = Color.White, fontSize = 14.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccessTime, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("$hour:${minute.toString().padStart(2, '0')}", color = Color.White, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${temperature ?: "--"}°C", color = Color.White, fontSize = 14.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MoodCard(
                        modifier = Modifier.weight(1f),
                        imageRes = MoodType.KURT_GIBIYIM.imageRes,
                        title = MoodType.KURT_GIBIYIM.displayName,
                        onClick = { onMoodSelected(MoodType.KURT_GIBIYIM) }
                    )
                    MoodCard(
                        modifier = Modifier.weight(1f),
                        imageRes = MoodType.TATLI_KRIZI.imageRes,
                        title = MoodType.TATLI_KRIZI.displayName,
                        onClick = { onMoodSelected(MoodType.TATLI_KRIZI) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MoodCard(
                        modifier = Modifier.weight(1f),
                        imageRes = MoodType.HAFIF_BIR_SEYLER.imageRes,
                        title = MoodType.HAFIF_BIR_SEYLER.displayName,
                        onClick = { onMoodSelected(MoodType.HAFIF_BIR_SEYLER) }
                    )
                    MoodCard(
                        modifier = Modifier.weight(1f),
                        imageRes = MoodType.BIR_SEYLER_ICEYIM.imageRes,
                        title = MoodType.BIR_SEYLER_ICEYIM.displayName,
                        onClick = { onMoodSelected(MoodType.BIR_SEYLER_ICEYIM) }
                    )
                }
            }
        }
        
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = dailyRecommendation != null) { onRecommendationClick() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD4AF37).copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    if (dailyRecommendation != null) {
                        Text(
                            "✨ ${dailyRecommendation.question}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            dailyRecommendation.foodName,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            "✨ Öneri bekleniyor...",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            FloatingActionButton(
                onClick = onChatClick,
                containerColor = Color(0xFFD4AF37),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Chat, contentDescription = "AI Sohbet", tint = Color.White)
            }
        }
    }
}

@Composable
fun MoodCard(
    modifier: Modifier = Modifier,
    imageRes: Int,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(180.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Box {
            Image(
                painter = painterResource(imageRes),
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
            )
            Text(
                text = title,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(8.dp),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
