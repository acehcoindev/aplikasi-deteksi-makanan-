package com.example.foodrecognizer.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShieldCheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.foodrecognizer.model.ScannedFood
import com.example.foodrecognizer.ui.theme.Amber500
import com.example.foodrecognizer.ui.theme.Emerald50
import com.example.foodrecognizer.ui.theme.Emerald600
import com.example.foodrecognizer.ui.theme.Emerald700
import com.example.foodrecognizer.ui.theme.Neutral100
import com.example.foodrecognizer.ui.theme.Neutral400
import com.example.foodrecognizer.ui.theme.Neutral50
import com.example.foodrecognizer.ui.theme.Neutral800
import com.example.foodrecognizer.ui.theme.Neutral900
import com.example.foodrecognizer.ui.theme.Rose500
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryList(
    history: List<ScannedFood>,
    onSelectItem: (ScannedFood) -> Unit,
    onToggleFavorite: (ScannedFood) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("all") } // "all" | "favorite" | "halal"
    var showClearDialog by remember { mutableStateOf(false) }

    val filteredHistory = remember(history, searchQuery, filterType) {
        history.filter { item ->
            val matchesSearch = searchQuery.isEmpty() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.scientificName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (filterType) {
                "favorite" -> item.isFavorite
                "halal" -> item.halalStatus == "Halal"
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(24.dp))
            .border(1.dp, Neutral100, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Riwayat Pemindaian (${filteredHistory.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = Neutral900
            )

            if (history.isNotEmpty()) {
                IconButton(onClick = { showClearDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Hapus Semua",
                        tint = Rose500
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari makanan atau nama ilmiah...", fontSize = 12.sp, color = Neutral400) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Neutral400) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .background(Neutral50, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (filterType == "all") Emerald50 else Neutral50)
                    .border(1.dp, if (filterType == "all") Emerald600 else Neutral100, RoundedCornerShape(8.dp))
                    .clickable { filterType = "all" }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Semua",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (filterType == "all") Emerald700 else Neutral800
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (filterType == "favorite") Emerald50 else Neutral50)
                    .border(1.dp, if (filterType == "favorite") Emerald600 else Neutral100, RoundedCornerShape(8.dp))
                    .clickable { filterType = "favorite" }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Amber500, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Favorit",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (filterType == "favorite") Emerald700 else Neutral800
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (filterType == "halal") Emerald50 else Neutral50)
                    .border(1.dp, if (filterType == "halal") Emerald600 else Neutral100, RoundedCornerShape(8.dp))
                    .clickable { filterType = "halal" }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShieldCheck, contentDescription = null, tint = Emerald600, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Halal Only",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (filterType == "halal") Emerald700 else Neutral800
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // List
        if (filteredHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tidak ada riwayat pemindaian yang cocok.",
                    fontSize = 12.sp,
                    color = Neutral400
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                items(filteredHistory, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Neutral50)
                            .border(1.dp, Neutral100, RoundedCornerShape(16.dp))
                            .clickable { onSelectItem(item) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (item.imagePath.isNotEmpty()) {
                                AsyncImage(
                                    model = item.imagePath,
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(Emerald50, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🍽️", fontSize = 18.sp)
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = item.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Neutral900
                                )
                                Text(
                                    text = "${item.calories.toInt()} kkal • ${item.halalStatus}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald600
                                )
                                Text(
                                    text = dateFormat.format(Date(item.timestamp)),
                                    fontSize = 8.sp,
                                    color = Neutral400
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onToggleFavorite(item) }) {
                                Icon(
                                    imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorit",
                                    tint = if (item.isFavorite) Amber500 else Neutral400,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(onClick = { onDeleteItem(item.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus",
                                    tint = Neutral400,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation Dialog for Clearing History
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Hapus Semua Riwayat?", fontWeight = FontWeight.Bold) },
            text = { Text("Tindakan ini akan menghapus seluruh data pemindaian lokal Anda.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        showClearDialog = false
                    }
                ) {
                    Text("Hapus", color = Rose500, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
