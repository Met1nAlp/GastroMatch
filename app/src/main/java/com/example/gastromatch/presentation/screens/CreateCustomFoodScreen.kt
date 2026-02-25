package com.example.gastromatch.presentation.screens

import android.R
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastromatch.ui.theme.GastroAccent
import com.example.gastromatch.ui.theme.GastroDark

data class CustomFoodRequest(
    val mainCategory: String = "",
    val subCategory: String = "",
    val servings: Int = 2,
    val dietType: String = "Yok",
    val prepTime: Int = 30
)

@Composable
fun CreateCustomFoodScreen(
    onBack: () -> Unit,
    onGenerateMenus: (CustomFoodRequest) -> Unit,
    isLoading: Boolean
) {
    var mainCategory by remember { mutableStateOf("") }
    var subCategory by remember { mutableStateOf("") }
    var servings by remember { mutableStateOf(2) }
    var customServings by remember { mutableStateOf("") }
    var dietType by remember { mutableStateOf("Yok") }
    var prepTime by remember { mutableStateOf(30f) }

    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF8E7), Color(0xFFF1F8E9), Color(0xFFFFF2E6))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color(0xFF2D2D2D))
                }
                Text(
                    "KENDİ YEMEĞİNİ OLUŞTUR",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D2D2D)
                )
            }

            LinearProgressIndicator(
                progress = { when {
                    mainCategory.isEmpty() -> 0.2f
                    subCategory.isEmpty() -> 0.4f
                    dietType == "Yok" -> 0.6f
                    else -> 0.8f
                } },
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                color = Color(0xFFFF6B35),
                trackColor = Color(0xFFE0E0E0)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Ana Kategori
            Text("NE YEMEK İSTERSİN?", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategoryCard("🍴\nYEMEK", mainCategory == "YEMEK", Modifier.weight(1f)) { mainCategory = "YEMEK"; subCategory = "" }
                CategoryCard("🧁\nTATLI", mainCategory == "TATLI", Modifier.weight(1f)) { mainCategory = "TATLI"; subCategory = "" }
                CategoryCard("🥨\nATIŞTIRMALIK", mainCategory == "ATIŞTIRMALIK", Modifier.weight(1f)) { mainCategory = "ATIŞTIRMALIK"; subCategory = "" }
                CategoryCard("🥤\nİÇECEK", mainCategory == "İÇECEK", Modifier.weight(1f)) { mainCategory = "İÇECEK"; subCategory = "" }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Kişi Sayısı
            Text("KAÇ KİŞİLİK?", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ServingButton("1", servings == 1) { servings = 1; customServings = "" }
                ServingButton("2", servings == 2) { servings = 2; customServings = "" }
                ServingButton("4", servings == 4) { servings = 4; customServings = "" }
                
                OutlinedTextField(
                    value = customServings,
                    onValueChange = { 
                        if (it.all { char -> char.isDigit() } && it.length <= 2) {
                            customServings = it
                            if (it.isNotEmpty()) {
                                servings = it.toIntOrNull() ?: 2
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                    placeholder = { Text("Diğer", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFF6B35),
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Alt Kategori
            AnimatedVisibility(visible = mainCategory.isNotEmpty()) {
                Column {
                    Text("YEMEK TÜRÜ?", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    when (mainCategory) {
                        "YEMEK" -> Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SubCategoryCard("🥩\nKIRMIZI ET", subCategory == "KIRMIZI ET", Modifier.weight(1f)) { subCategory = "KIRMIZI ET" }
                            SubCategoryCard("🍗\nBEYAZ ET", subCategory == "BEYAZ ET", Modifier.weight(1f)) { subCategory = "BEYAZ ET" }
                            SubCategoryCard("🥦\nSEBZE", subCategory == "SEBZE", Modifier.weight(1f)) { subCategory = "SEBZE" }
                            SubCategoryCard("🌱\nDİYABET", subCategory == "DİYADET", Modifier.weight(1f)) { subCategory = "DİYADET" }
                        }
                        "TATLI" -> Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SubCategoryCard("🥛\nSÜTLÜ", subCategory == "SÜTLÜ", Modifier.weight(1f)) { subCategory = "SÜTLÜ" }
                            SubCategoryCard("🍯\nŞERBETLİ", subCategory == "ŞERBETLİ", Modifier.weight(1f)) { subCategory = "ŞERBETLİ" }
                            SubCategoryCard("🍓\nMEYVELİ", subCategory == "MEYVELİ", Modifier.weight(1f)) { subCategory = "MEYVELİ" }
                            SubCategoryCard("🥐\nHAMUR İŞİ", subCategory == "HAMUR İŞİ", Modifier.weight(1f)) { subCategory = "HAMUR İŞİ" }
                        }
                        "ATIŞTIRMALIK" -> Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SubCategoryCard("🧂\nTUZLU", subCategory == "TUZLU", Modifier.weight(1f)) { subCategory = "TUZLU" }
                            SubCategoryCard("🍿\nÇITIR", subCategory == "ÇITIR", Modifier.weight(1f)) { subCategory = "ÇITIR" }
                            SubCategoryCard("🥗\nSAĞLIKLI", subCategory == "SAĞLIKLI", Modifier.weight(1f)) { subCategory = "SAĞLIKLI" }
                        }
                        "İÇECEK" -> Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SubCategoryCard("☕\nSICAK", subCategory == "SICAK", Modifier.weight(1f)) { subCategory = "SICAK" }
                            SubCategoryCard("🧊\nSOĞUK", subCategory == "SOĞUK", Modifier.weight(1f)) { subCategory = "SOĞUK" }
                            SubCategoryCard("🥤\nSMOOTHIE", subCategory == "SMOOTHIE", Modifier.weight(1f)) { subCategory = "SMOOTHIE" }
                            SubCategoryCard("🍹\nKOKTEYL", subCategory == "KOKTEYL", Modifier.weight(1f)) { subCategory = "KOKTEYL" }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // 4. Diyet Tercihi
            AnimatedVisibility(visible = subCategory.isNotEmpty()) {
                Column {
                    Text("DİYET TERCİHİN VAR MI?", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DietButton("Yok", dietType == "Yok", Modifier.weight(1f)) { dietType = "Yok" }
                            DietButton("Vejetaryen", dietType == "Vejetaryen", Modifier.weight(1f)) { dietType = "Vejetaryen" }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DietButton("Vegan", dietType == "Vegan", Modifier.weight(1f)) { dietType = "Vegan" }
                            DietButton("Glutensiz", dietType == "Glutensiz", Modifier.weight(1f)) { dietType = "Glutensiz" }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // 5. Süre
            AnimatedVisibility(visible = dietType.isNotEmpty()) {
                Column {
                    Text("NE KADAR ZAMANIN VAR?", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color(0xFFFF6B35),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "${prepTime.toInt()} DAKİKA",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2D2D2D)
                        )
                    }
                    Slider(
                        value = prepTime,
                        onValueChange = { prepTime = it },
                        valueRange = 10f..120f,
                        steps = 10,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFFF6B35),
                            activeTrackColor = Color(0xFFFF6B35),
                            inactiveTrackColor = Color(0xFFE0E0E0)
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("10 DAKİKA", fontSize = 10.sp, color = Color(0xFF757575))
                        Text("60 DAKİKA", fontSize = 10.sp, color = Color(0xFF757575))
                        Text("60+ DAKİKA", fontSize = 10.sp, color = Color(0xFF757575))
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            // 6. AI'ye Sun Butonu
            AnimatedVisibility(visible = mainCategory.isNotEmpty() && subCategory.isNotEmpty()) {
                Button(
                    onClick = {
                        onGenerateMenus(
                            CustomFoodRequest(
                                mainCategory = mainCategory,
                                subCategory = subCategory,
                                servings = servings,
                                dietType = dietType,
                                prepTime = prepTime.toInt()
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2)),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("AI'YE SUN!", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryCard(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .height(110.dp)
            .clickable { onClick() }
            .then(if (selected) Modifier.border(3.dp, Color(0xFFFF6B35), RoundedCornerShape(16.dp)) else Modifier),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFFFFE5D9) else Color.White
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 8.dp else 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text.split("\n")[0],
                    fontSize = 32.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text.split("\n")[1],
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D2D2D),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SubCategoryCard(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() }
            .then(if (selected) Modifier.border(3.dp, Color(0xFF66BB6A), RoundedCornerShape(16.dp)) else Modifier),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFFE8F5E9) else Color.White
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 8.dp else 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text.split("\n")[0],
                    fontSize = 28.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text.split("\n")[1],
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D2D2D),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun ServingButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(60.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFFFF6B35) else Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (selected) 8.dp else 2.dp)
    ) {
        Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else Color(0xFF2D2D2D))
    }
}

@Composable
fun DietButton(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFFFF6B35) else Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (selected) 8.dp else 2.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else Color(0xFF2D2D2D))
    }
}
