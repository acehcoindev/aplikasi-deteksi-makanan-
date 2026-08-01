package com.example.foodrecognizer.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronDown
import androidx.compose.material.icons.filled.ChevronUp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Sparkles
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.foodrecognizer.model.IntakeTargets
import com.example.foodrecognizer.model.ScannedFood
import com.example.foodrecognizer.ui.theme.Amber500
import com.example.foodrecognizer.ui.theme.Blue500
import com.example.foodrecognizer.ui.theme.Emerald50
import com.example.foodrecognizer.ui.theme.Emerald500
import com.example.foodrecognizer.ui.theme.Emerald600
import com.example.foodrecognizer.ui.theme.Emerald700
import com.example.foodrecognizer.ui.theme.Neutral100
import com.example.foodrecognizer.ui.theme.Neutral200
import com.example.foodrecognizer.ui.theme.Neutral400
import com.example.foodrecognizer.ui.theme.Neutral50
import com.example.foodrecognizer.ui.theme.Neutral700
import com.example.foodrecognizer.ui.theme.Neutral800
import com.example.foodrecognizer.ui.theme.Neutral900
import com.example.foodrecognizer.ui.theme.Rose500
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DailyIntakeDashboard(
    history: List<ScannedFood>,
    targets: IntakeTargets,
    onUpdateTargets: (IntakeTargets) -> Unit,
    onSelectItem: (ScannedFood) -> Unit,
    modifier: Modifier = Modifier
) {
    var period by remember { mutableStateOf("today") } // "today" | "all"
    var isEditing by remember { mutableStateOf(false) }

    val expandedItems = remember { mutableStateMapOf<Long, Boolean>() }

    // Filter today's items
    val todayItems = remember(history) {
        val todayCalendar = Calendar.getInstance()
        history.filter { item ->
            val itemCalendar = Calendar.getInstance().apply { timeInMillis = item.timestamp }
            itemCalendar.get(Calendar.YEAR) == todayCalendar.get(Calendar.YEAR) &&
                    itemCalendar.get(Calendar.DAY_OF_YEAR) == todayCalendar.get(Calendar.DAY_OF_YEAR)
        }
    }

    val activeItems = if (period == "today") todayItems else history

    // Calculate totals
    val totalCalories = activeItems.sumOf { it.calories }.toInt()
    val totalProtein = activeItems.sumOf { it.protein }.toInt()
    val totalFat = activeItems.sumOf { it.fat }.toInt()
    val totalCarbs = activeItems.sumOf { it.carbs }.toInt()
    val totalFiber = activeItems.sumOf { it.fiber }.toInt()

    val calPercent = if (targets.calories > 0) (totalCalories * 100 / targets.calories).coerceAtMost(100) else 0
    val proteinPercent = if (targets.protein > 0) (totalProtein * 100 / targets.protein).coerceAtMost(100) else 0
    val fatPercent = if (targets.fat > 0) (totalFat * 100 / targets.fat).coerceAtMost(100) else 0
    val carbsPercent = if (targets.carbs > 0) (totalCarbs * 100 / targets.carbs).coerceAtMost(100) else 0

    // Calorie macro contributions
    val pKcal = totalProtein * 4
    val cKcal = totalCarbs * 4
    val fKcal = totalFat * 9
    val macroCalTotal = pKcal + cKcal + fKcal

    val pContributionPct = if (macroCalTotal > 0) (pKcal * 100 / macroCalTotal) else 0
    val cContributionPct = if (macroCalTotal > 0) (cKcal * 100 / macroCalTotal) else 0
    val fContributionPct = if (macroCalTotal > 0) (100 - pContributionPct - cContributionPct).coerceAtLeast(0) else 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(24.dp))
            .border(1.dp, Neutral100, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        // Header Bar with Period Toggle & Target Edit Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .background(Neutral50, RoundedCornerShape(12.dp))
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (period == "today") Color.White else Color.Transparent)
                        .clickable { period = "today" }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = if (period == "today") Neutral900 else Neutral400,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "HARI INI",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = if (period == "today") Neutral900 else Neutral400
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (period == "all") Color.White else Color.Transparent)
                        .clickable { period = "all" }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = if (period == "all") Neutral900 else Neutral400,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "SEMUA (ALL-TIME)",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = if (period == "all") Neutral900 else Neutral400
                        )
                    }
                }
            }

            if (period == "today") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { isEditing = !isEditing }
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                        contentDescription = "Edit Target",
                        tint = if (isEditing) Emerald600 else Neutral400,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isEditing) "Selesai" else "Ubah Target",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEditing) Emerald600 else Neutral400
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Target Adjuster Controls if editing
        AnimatedVisibility(
            visible = period == "today" && isEditing,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Neutral50, RoundedCornerShape(16.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Calorie Adjuster
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("KALORI", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Neutral400)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onUpdateTargets(targets.copy(calories = (targets.calories - 100).coerceAtLeast(500))) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(12.dp))
                        }
                        Text("${targets.calories}", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        IconButton(
                            onClick = { onUpdateTargets(targets.copy(calories = (targets.calories + 100).coerceAtMost(10000))) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                // Protein Adjuster
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PROTEIN", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Neutral400)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onUpdateTargets(targets.copy(protein = (targets.protein - 5).coerceAtLeast(10))) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(12.dp))
                        }
                        Text("${targets.protein}g", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        IconButton(
                            onClick = { onUpdateTargets(targets.copy(protein = (targets.protein + 5).coerceAtMost(300))) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                // Fat Adjuster
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("LEMAK", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Neutral400)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onUpdateTargets(targets.copy(fat = (targets.fat - 5).coerceAtLeast(10))) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(12.dp))
                        }
                        Text("${targets.fat}g", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        IconButton(
                            onClick = { onUpdateTargets(targets.copy(fat = (targets.fat + 5).coerceAtMost(300))) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                // Carbs Adjuster
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("KARBO", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Neutral400)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onUpdateTargets(targets.copy(carbs = (targets.carbs - 10).coerceAtLeast(30))) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(12.dp))
                        }
                        Text("${targets.carbs}g", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        IconButton(
                            onClick = { onUpdateTargets(targets.copy(carbs = (targets.carbs + 10).coerceAtMost(1000))) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }

        // Circular Calorie Progress / Stats Summary
        if (period == "today") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Circular Ring
                Box(
                    modifier = Modifier.size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(100.dp)) {
                        val strokeWidth = 22f
                        drawCircle(
                            color = Neutral100,
                            style = Stroke(width = strokeWidth)
                        )
                        drawArc(
                            color = Emerald500,
                            startAngle = -90f,
                            sweepAngle = (calPercent / 100f) * 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "HARI INI",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = Neutral400
                        )
                        Text(
                            text = "$totalCalories",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Neutral900
                        )
                        Text(
                            text = "/ ${targets.calories} kkal",
                            fontSize = 8.sp,
                            color = Neutral400
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .background(Emerald50, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$calPercent%",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = Emerald600
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Macro Progress Bars
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Protein
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Protein", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("${totalProtein}g / ${targets.protein}g", fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Neutral100)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(proteinPercent / 100f)
                                    .background(Blue500)
                            )
                        }
                    }

                    // Lemak
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Lemak", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("${totalFat}g / ${targets.fat}g", fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Neutral100)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fatPercent / 100f)
                                    .background(Amber500)
                            )
                        }
                    }

                    // Karbo
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Karbohidrat", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("${totalCarbs}g / ${targets.carbs}g", fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Neutral100)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(carbsPercent / 100f)
                                    .background(Rose500)
                            )
                        }
                    }
                }
            }
        } else {
            // All-Time Summary Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Neutral50, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TOTAL SCAN", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Neutral400)
                    Text("${activeItems.size}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Neutral900)
                    Text("hidangan", fontSize = 8.sp, color = Neutral400)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("RERATA KALORI", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Neutral400)
                    val avg = if (activeItems.isNotEmpty()) totalCalories / activeItems.size else 0
                    Text("$avg", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Emerald600)
                    Text("kkal / scan", fontSize = 8.sp, color = Neutral400)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TOTAL KALORI", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Neutral400)
                    Text("$totalCalories", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Amber500)
                    Text("kkal total", fontSize = 8.sp, color = Neutral400)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Stacked Calorie Split Bar
        Text(
            text = "KONTRIBUSI KALORI DARI GIZI MAKRO",
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            color = Neutral400,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))

        if (macroCalTotal == 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .background(Neutral100, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Belum ada data nutrisi makro", fontSize = 8.sp, color = Neutral400)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Neutral100)
            ) {
                if (pContributionPct > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(pContributionPct.toFloat())
                            .background(Blue500)
                    )
                }
                if (cContributionPct > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(cContributionPct.toFloat())
                            .background(Rose500)
                    )
                }
                if (fContributionPct > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(fContributionPct.toFloat())
                            .background(Amber500)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("🍗 Protein $pContributionPct%", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Blue500)
                Text("🍚 Karbo $cContributionPct%", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Rose500)
                Text("🥑 Lemak $fContributionPct%", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Amber500)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Dynamic Health Insight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Emerald50, RoundedCornerShape(16.dp))
                .border(1.dp, Emerald100, RoundedCornerShape(16.dp))
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.Sparkles,
                    contentDescription = null,
                    tint = Emerald600,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "ANALISIS KESEIMBANGAN DIET",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = Emerald700
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (activeItems.isEmpty()) {
                            if (period == "today") "Pindai hidangan pertama Anda hari ini untuk memetakan gizi makro secara real-time!"
                            else "Pindai beberapa makanan untuk melihat analisis diet All-Time Anda."
                        } else if (cContributionPct > 60) {
                            "Asupan Karbohidrat Anda terdeteksi tinggi ($cContributionPct% kkal). Kurangi makanan bertepung dan imbangi dengan serat sayur."
                        } else if (fContributionPct > 35) {
                            "Asupan Lemak Anda tinggi ($fContributionPct% kkal). Batasi makanan bersantan atau gorengan berlebih."
                        } else {
                            "Rasio gizi makro Anda sangat seimbang! Pertahankan kombinasi makanan ini."
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Neutral700
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Expandable Scanned Items List
        Text(
            text = if (period == "today") "HIDANGAN TERPINDAI HARI INI (${activeItems.size})" else "SEMUA HIDANGAN TERPINDAI (${activeItems.size})",
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            color = Neutral400,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (activeItems.isEmpty()) {
            Text(
                text = "Belum ada pemindaian tercatat",
                fontSize = 11.sp,
                color = Neutral400,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            val dateFormat = remember { SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()) }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                activeItems.forEach { item ->
                    val isExpanded = expandedItems[item.id] == true

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Neutral50, RoundedCornerShape(16.dp))
                            .border(1.dp, Neutral100, RoundedCornerShape(16.dp))
                    ) {
                        // Collapsed Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedItems[item.id] = !isExpanded }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (item.imagePath.isNotEmpty()) {
                                    AsyncImage(
                                        model = item.imagePath,
                                        contentDescription = item.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(Emerald50, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("🍽️", fontSize = 14.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = item.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Neutral900
                                    )
                                    Text(
                                        text = dateFormat.format(Date(item.timestamp)),
                                        fontSize = 9.sp,
                                        color = Neutral400
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .background(Color.White, RoundedCornerShape(6.dp))
                                        .border(1.dp, Neutral100, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${item.calories.toInt()} kkal",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Neutral900
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ChevronUp else Icons.Default.ChevronDown,
                                    contentDescription = null,
                                    tint = Neutral400,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Expanded Details
                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (item.scientificName.isNotEmpty()) {
                                    Text(
                                        text = item.scientificName,
                                        fontSize = 10.sp,
                                        fontStyle = FontStyle.Italic,
                                        color = Emerald600,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Neutral50, RoundedCornerShape(8.dp))
                                        .padding(6.dp),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    Text("P: ${item.protein.toInt()}g", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Blue500)
                                    Text("L: ${item.fat.toInt()}g", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Amber500)
                                    Text("K: ${item.carbs.toInt()}g", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Rose500)
                                    Text("S: ${item.fiber.toInt()}g", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Emerald600)
                                }

                                if (item.halalReason.isNotEmpty()) {
                                    Text(
                                        text = "Status Halal: ${item.halalStatus} - ${item.halalReason}",
                                        fontSize = 9.sp,
                                        color = Neutral700
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Emerald50)
                                        .clickable { onSelectItem(item) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Lihat Analisis Lengkap ➔", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Emerald700)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
