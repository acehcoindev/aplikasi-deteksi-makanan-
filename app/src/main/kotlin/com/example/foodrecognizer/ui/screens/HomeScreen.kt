package com.example.foodrecognizer.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Scanner
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodrecognizer.ui.components.DailyIntakeDashboard
import com.example.foodrecognizer.ui.components.HistoryList
import com.example.foodrecognizer.ui.components.ResultView
import com.example.foodrecognizer.ui.components.SampleFoodItem
import com.example.foodrecognizer.ui.components.UploadCard
import com.example.foodrecognizer.ui.theme.Emerald50
import com.example.foodrecognizer.ui.theme.Emerald500
import com.example.foodrecognizer.ui.theme.Emerald600
import com.example.foodrecognizer.ui.theme.Emerald700
import com.example.foodrecognizer.ui.theme.Neutral100
import com.example.foodrecognizer.ui.theme.Neutral400
import com.example.foodrecognizer.ui.theme.Neutral50
import com.example.foodrecognizer.ui.theme.Neutral900
import com.example.foodrecognizer.ui.viewmodel.FoodViewModel
import java.io.ByteArrayOutputStream

@Composable
fun HomeScreen(
    viewModel: FoodViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val history by viewModel.history.collectAsState()
    val targets by viewModel.targets.collectAsState()
    val activeItem by viewModel.activeItem.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: "Pemindai & Nutrisi", 1: "Riwayat Scan"

    // Gallery Picker Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val base64 = uriToBase64(context, it)
            viewModel.scanFood(
                imagePath = it.toString(),
                labelName = "Hidangan Terpindai",
                confidence = 0.96f,
                base64Image = base64
            )
        }
    }

    // Camera Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            val base64 = bitmapToBase64(it)
            viewModel.scanFood(
                imagePath = "camera_capture",
                labelName = "Sate Matang",
                confidence = 0.95f,
                base64Image = base64
            )
        }
    }

    // Showing Result Screen if activeItem or loading/error
    if (activeItem != null || loading || error.isNotEmpty()) {
        ResultView(
            foodItem = activeItem,
            loading = loading,
            error = error,
            onBack = { viewModel.clearActiveItem() },
            viewModel = viewModel,
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Neutral50)
    ) {
        // Top Main Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(1.dp, Neutral100)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Emerald500, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🥗", fontSize = 20.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "Pendeteksi Makanan Halal AI",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Neutral900
                        )
                        Text(
                            text = "Nutrisi & Halal BPJPH • Powered by Gemini",
                            fontSize = 10.sp,
                            color = Emerald600,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .background(Emerald50, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${history.size} Scan",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Emerald700
                    )
                }
            }
        }

        // Custom Tab Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Tab 0
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selectedTab == 0) Emerald500 else Neutral50)
                    .border(1.dp, if (selectedTab == 0) Emerald500 else Neutral100, RoundedCornerShape(12.dp))
                    .clickable { selectedTab = 0 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Scanner,
                        contentDescription = null,
                        tint = if (selectedTab == 0) Color.White else Neutral400,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Pemindai & Nutrisi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = if (selectedTab == 0) Color.White else Neutral800
                    )
                }
            }

            // Tab 1
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selectedTab == 1) Emerald500 else Neutral50)
                    .border(1.dp, if (selectedTab == 1) Emerald500 else Neutral100, RoundedCornerShape(12.dp))
                    .clickable { selectedTab = 1 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = if (selectedTab == 1) Color.White else Neutral400,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Riwayat Scan (${history.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = if (selectedTab == 1) Color.White else Neutral800
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tab Content
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "TabContent"
        ) { targetTab ->
            if (targetTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    UploadCard(
                        onPickGallery = { galleryLauncher.launch("image/*") },
                        onTakeCamera = { cameraLauncher.launch() },
                        onSelectSample = { sample: SampleFoodItem ->
                            viewModel.scanFood(
                                imagePath = sample.imageUrl,
                                labelName = sample.label,
                                confidence = 0.98f
                            )
                        }
                    )

                    DailyIntakeDashboard(
                        history = history,
                        targets = targets,
                        onUpdateTargets = { viewModel.updateTargets(it) },
                        onSelectItem = { viewModel.selectItem(it) }
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    HistoryList(
                        history = history,
                        onSelectItem = { viewModel.selectItem(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onDeleteItem = { viewModel.deleteItem(it) },
                        onClearAll = { viewModel.clearAllHistory() }
                    )
                }
            }
        }
    }
}

private fun uriToBase64(context: android.content.Context, uri: Uri): String? {
    return try {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        bitmapToBase64(bitmap)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun bitmapToBase64(bitmap: Bitmap): String {
    val outputStream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
    val byteArray = outputStream.toByteArray()
    return Base64.encodeToString(byteArray, Base64.NO_WRAP)
}
