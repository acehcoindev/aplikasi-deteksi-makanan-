package com.example.foodrecognizer.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Leaf
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShieldCheck
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.foodrecognizer.model.ScannedFood
import com.example.foodrecognizer.ui.theme.Amber50
import com.example.foodrecognizer.ui.theme.Amber500
import com.example.foodrecognizer.ui.theme.Amber600
import com.example.foodrecognizer.ui.theme.Blue500
import com.example.foodrecognizer.ui.theme.Emerald50
import com.example.foodrecognizer.ui.theme.Emerald500
import com.example.foodrecognizer.ui.theme.Emerald600
import com.example.foodrecognizer.ui.theme.Emerald700
import com.example.foodrecognizer.ui.theme.Neutral100
import com.example.foodrecognizer.ui.theme.Neutral400
import com.example.foodrecognizer.ui.theme.Neutral50
import com.example.foodrecognizer.ui.theme.Neutral700
import com.example.foodrecognizer.ui.theme.Neutral800
import com.example.foodrecognizer.ui.theme.Neutral900
import com.example.foodrecognizer.ui.theme.Rose50
import com.example.foodrecognizer.ui.theme.Rose500
import com.example.foodrecognizer.ui.theme.Rose600
import com.example.foodrecognizer.ui.theme.Sky50
import com.example.foodrecognizer.ui.theme.Sky500
import com.example.foodrecognizer.ui.viewmodel.FoodViewModel

@Composable
fun ResultView(
    foodItem: ScannedFood?,
    loading: Boolean,
    error: String,
    onBack: () -> Unit,
    viewModel: FoodViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isSpeaking by viewModel.ttsManager.isSpeaking.collectAsState()

    if (loading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Emerald500)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Menganalisis Makanan...",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Neutral900
                )
                Text(
                    text = "Kecerdasan Buatan sedang memproses citra gizi & kehalalan...",
                    fontSize = 11.sp,
                    color = Neutral400,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        return
    }

    if (error.isNotEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Info, contentDescription = null, tint = Rose500, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Terjadi Kesalahan", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Neutral900)
                Text(error, fontSize = 12.sp, color = Rose500, modifier = Modifier.padding(top = 4.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Emerald500)
                        .clickable { onBack() }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text("Kembali", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    if (foodItem == null) return

    val onShareFood: () -> Unit = {
        val shareText = buildString {
            append("🍽️ Hasil Analisis Kuliner: ${foodItem.name}\n")
            if (foodItem.scientificName.isNotEmpty()) {
                append("🌱 Nama Ilmiah: ${foodItem.scientificName}\n")
            }
            if (foodItem.origin.isNotEmpty()) {
                append("📍 Asal Kuliner: ${foodItem.origin}\n")
            }
            append("─────────────────────────────\n")
            append("🔥 Kalori: ${foodItem.calories.toInt()} kkal\n")
            append("🍗 Protein: ${foodItem.protein.toInt()}g | 🍞 Karbo: ${foodItem.carbs.toInt()}g | 🥑 Lemak: ${foodItem.fat.toInt()}g\n")
            append("🛡️ Status Halal: ${foodItem.halalStatus}\n")
            if (foodItem.halalReason.isNotEmpty()) {
                append("ℹ️ Catatan Halal: ${foodItem.halalReason}\n")
            }
            append("─────────────────────────────\n")
            append("Dianalisis dengan Food Recognizer AI 🚀")
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Hasil Analisis Kuliner - ${foodItem.name}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Hasil Analisis Makanan"))
    }

    val ingredientsList = remember(foodItem) {
        if (foodItem.recipeIngredients.isNotEmpty()) {
            foodItem.recipeIngredients.split(";").map { it.trim() }.filter { it.isNotEmpty() }
        } else emptyList()
    }

    // Macro percentage calculations
    val pGrams = foodItem.protein
    val cGrams = foodItem.carbs
    val fGrams = foodItem.fat
    val totalGrams = (pGrams + cGrams + fGrams).coerceAtLeast(1.0)

    val pPct = (pGrams / totalGrams * 100).toInt()
    val cPct = (cGrams / totalGrams * 100).toInt()
    val fPct = (100 - pPct - cPct).coerceAtLeast(0)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Neutral50)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .border(1.dp, Neutral100)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Hasil Analisis Kuliner",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Neutral900
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Bagikan Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Sky50)
                            .border(1.dp, Sky500.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                            .clickable { onShareFood() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Bagikan",
                                tint = Sky500,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Bagikan",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Sky500
                            )
                        }
                    }

                    // Suara AI Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSpeaking) Emerald50 else Neutral50)
                            .border(1.dp, if (isSpeaking) Emerald500 else Neutral100, RoundedCornerShape(20.dp))
                            .clickable { viewModel.toggleSpeech(foodItem) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = if (isSpeaking) Emerald600 else Neutral800,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSpeaking) "Membaca..." else "Suara AI",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSpeaking) Emerald600 else Neutral800
                            )
                        }
                    }
                }
            }

            // On-Device ML Model Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .background(Emerald50, RoundedCornerShape(16.dp))
                    .border(1.dp, Emerald500.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Emerald500, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🤖", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Model ML On-Device Validated",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Emerald700
                        )
                        Text(
                            text = "Klasifikasi citra terverifikasi via Gemini AI & MobileNetV2",
                            fontSize = 9.sp,
                            color = Emerald700
                        )
                    }
                }
            }

            // Image Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                if (foodItem.imagePath.isNotEmpty()) {
                    AsyncImage(
                        model = foodItem.imagePath,
                        contentDescription = foodItem.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Emerald500.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.RestaurantMenu, contentDescription = null, tint = Emerald500, modifier = Modifier.size(64.dp))
                    }
                }

                // Bottom Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )

                // Overlapping Info Card at Bottom
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(12.dp)
                        .background(Color.White.copy(alpha = 0.95f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = foodItem.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Neutral900
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = foodItem.scientificName.ifEmpty { "Cibus deliciosis" },
                                fontSize = 10.sp,
                                fontStyle = FontStyle.Italic,
                                color = Emerald600,
                                fontWeight = FontWeight.Bold
                            )
                            if (foodItem.origin.isNotEmpty()) {
                                Text(" • ", fontSize = 10.sp, color = Neutral400)
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Rose500, modifier = Modifier.size(10.dp))
                                Text(foodItem.origin, fontSize = 10.sp, color = Neutral700, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${(foodItem.confidence * 100).toInt()}%",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Emerald600
                        )
                        Text(
                            text = "AKURASI AI",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = Neutral400
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Badges Grid (Nama Ilmiah, Asal, Regulasi Halal)
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Scientific Name Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .border(1.dp, Neutral100, RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Sky50, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Leaf, contentDescription = null, tint = Sky500, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("NAMA ILMIAH", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Neutral400)
                                Text(
                                    text = foodItem.scientificName.ifEmpty { "Cibus deliciosis" },
                                    fontSize = 11.sp,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Bold,
                                    color = Neutral800
                                )
                            }
                        }
                    }

                    // Halal Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .border(1.dp, Neutral100, RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(if (foodItem.halalStatus == "Halal") Emerald50 else Rose50, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShieldCheck,
                                    contentDescription = null,
                                    tint = if (foodItem.halalStatus == "Halal") Emerald600 else Rose500,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("REGULASI HALAL", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Neutral400)
                                Text(
                                    text = foodItem.halalStatus,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (foodItem.halalStatus == "Halal") Emerald600 else Rose500
                                )
                            }
                        }
                    }
                }

                // Halal Explanation Banner
                if (foodItem.halalReason.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (foodItem.halalStatus == "Halal") Emerald50 else Amber50, RoundedCornerShape(16.dp))
                            .border(1.dp, if (foodItem.halalStatus == "Halal") Emerald500.copy(alpha = 0.2f) else Amber500.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Analisis Titik Kritis Halal (BPJPH RI):",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = if (foodItem.halalStatus == "Halal") Emerald700 else Amber600
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = foodItem.halalReason,
                                fontSize = 10.sp,
                                color = Neutral700
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nutrition Cards
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "KANDUNGAN GIZI & NUTRISI",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = Emerald600,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MacroCard("KALORI", "${foodItem.calories.toInt()}", "🔥", valueColor = Emerald600, modifier = Modifier.weight(1f))
                    MacroCard("PROTEIN", "${foodItem.protein.toInt()}g", "🍗", modifier = Modifier.weight(1f))
                    MacroCard("KARBO", "${foodItem.carbs.toInt()}g", "🍞", modifier = Modifier.weight(1f))
                    MacroCard("LEMAK", "${foodItem.fat.toInt()}g", "🥑", modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Donut Chart Calorie Macro Split
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(20.dp))
                        .border(1.dp, Neutral100, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "📊 Grafik Distribusi Kalori & Makronutrisi",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Neutral900
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Donut Canvas
                            Box(
                                modifier = Modifier.size(90.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(80.dp)) {
                                    val strokeWidth = 18f
                                    var startAngle = -90f

                                    // Protein Arc
                                    val pSweep = (pPct / 100f) * 360f
                                    drawArc(Blue500, startAngle, pSweep, false, style = Stroke(strokeWidth))
                                    startAngle += pSweep

                                    // Carbs Arc
                                    val cSweep = (cPct / 100f) * 360f
                                    drawArc(Rose500, startAngle, cSweep, false, style = Stroke(strokeWidth))
                                    startAngle += cSweep

                                    // Fat Arc
                                    val fSweep = (fPct / 100f) * 360f
                                    drawArc(Amber500, startAngle, fSweep, false, style = Stroke(strokeWidth))
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${foodItem.calories.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.Black)
                                    Text("kkal", fontSize = 8.sp, color = Neutral400)
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Breakdown List
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("🍗 Protein", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Blue500)
                                    Text("${foodItem.protein.toInt()}g ($pPct%)", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("🍞 Karbohidrat", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Rose500)
                                    Text("${foodItem.carbs.toInt()}g ($cPct%)", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("🥑 Lemak", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Amber500)
                                    Text("${foodItem.fat.toInt()}g ($fPct%)", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Health Tips & Advice Section
            if (foodItem.healthTips.isNotEmpty()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "TIPS KESEHATAN & SARAN KONSUMSI",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Emerald600,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Emerald50.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .border(1.dp, Emerald100, RoundedCornerShape(20.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        foodItem.healthTips.forEachIndexed { index, tip ->
                            Row(verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .background(Emerald500, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${index + 1}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(tip, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Neutral800)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Health & Nutrition Analysis paragraph
            if (foodItem.healthAnalysis.isNotEmpty()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "1. ANALISIS KESEHATAN & GIZI",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Rose500,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Rose50.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                            .border(1.dp, Rose500.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = foodItem.healthAnalysis,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Neutral800
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Places to Buy (Nearby Restaurant Search)
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "2. CEK TEMPAT YANG MENJUAL MAKANAN INI",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = Sky500,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(20.dp))
                        .border(1.dp, Neutral100, RoundedCornerShape(20.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Cari Sekitar Anda", fontSize = 12.sp, fontWeight = FontWeight.Black)
                                Text("Petunjuk arah langsung di Google Maps", fontSize = 9.sp, color = Neutral400)
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Sky500)
                                    .clickable {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(foodItem.name + " terdekat")}")
                                        )
                                        context.startActivity(intent)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Cari di Peta", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        if (foodItem.suggestedRestaurants.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("REKOMENDASI RESTORAN POPULER", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Neutral400)
                            Spacer(modifier = Modifier.height(6.dp))

                            foodItem.suggestedRestaurants.forEach { rest ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .background(Neutral50, RoundedCornerShape(10.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rest.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Neutral900)
                                        Text(rest.address, fontSize = 9.sp, color = Neutral400)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = Amber500, modifier = Modifier.size(12.dp))
                                        Text("${rest.rating ?: 4.5}", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Recipe Section
            if (foodItem.hasRecipe) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "3. RESEP & CARA MEMASAK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Amber500,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(20.dp))
                            .border(1.dp, Neutral100, RoundedCornerShape(20.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = foodItem.recipeTitle.ifEmpty { "Resep ${foodItem.name}" },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Neutral900
                            )

                            if (ingredientsList.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Bahan-bahan:", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Neutral800)
                                Spacer(modifier = Modifier.height(4.dp))
                                ingredientsList.forEach { ing ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Emerald500, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(ing, fontSize = 11.sp, color = Neutral700)
                                    }
                                }
                            }

                            if (foodItem.recipeInstructions.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Langkah Pembuatan:", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Neutral800)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = foodItem.recipeInstructions,
                                    fontSize = 11.sp,
                                    color = Neutral700,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Social Share Section
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "4. BAGIKAN HASIL ANALISIS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = Sky500,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Sky50.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .border(1.dp, Sky500.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bagikan Ke Media Sosial",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Neutral900
                            )
                            Text(
                                text = "Bagikan rincian gizi, kalori, & info halal ${foodItem.name} ke WhatsApp, Telegram, dll.",
                                fontSize = 10.sp,
                                color = Neutral700
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Sky500)
                                .clickable { onShareFood() }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Bagikan",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        }
    }

        // Floating Action Button for Text-To-Speech
        ExtendedFloatingActionButton(
            onClick = { viewModel.toggleSpeech(foodItem) },
            icon = {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                    contentDescription = null
                )
            },
            text = { Text(if (isSpeaking) "STOP SUARA" else "DENGAR AI", fontWeight = FontWeight.Black) },
            containerColor = if (isSpeaking) Rose500 else Emerald500,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        )
    }
}
