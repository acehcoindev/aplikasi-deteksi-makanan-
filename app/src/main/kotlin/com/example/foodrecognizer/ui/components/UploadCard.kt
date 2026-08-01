package com.example.foodrecognizer.ui.components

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Sparkles
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.foodrecognizer.ui.theme.Emerald50
import com.example.foodrecognizer.ui.theme.Emerald500
import com.example.foodrecognizer.ui.theme.Emerald600
import com.example.foodrecognizer.ui.theme.Emerald700
import com.example.foodrecognizer.ui.theme.Neutral100
import com.example.foodrecognizer.ui.theme.Neutral400
import com.example.foodrecognizer.ui.theme.Neutral50
import com.example.foodrecognizer.ui.theme.Neutral800
import com.example.foodrecognizer.ui.theme.Neutral900

data class SampleFoodItem(
    val label: String,
    val imageUrl: String,
    val isFood: Boolean
)

val SAMPLE_ITEMS = listOf(
    SampleFoodItem("Sate Ayam", "https://images.unsplash.com/photo-1529042410759-befb1204b468?auto=format&fit=crop&w=400&q=80", true),
    SampleFoodItem("Sate Matang", "https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=400&q=80", true),
    SampleFoodItem("Lasagna", "https://images.unsplash.com/photo-1574894709920-11b28e7367e3?auto=format&fit=crop&w=400&q=80", true),
    SampleFoodItem("Beef Stew", "https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=400&q=80", true),
    SampleFoodItem("Sushi", "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?auto=format&fit=crop&w=400&q=80", true),
    SampleFoodItem("Menara Eiffel", "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=400&q=80", false),
    SampleFoodItem("Pot Bunga", "https://images.unsplash.com/photo-1512428559087-560fa5ceab42?auto=format&fit=crop&w=400&q=80", false)
)

@Composable
fun UploadCard(
    onPickGallery: () -> Unit,
    onTakeCamera: () -> Unit,
    onSelectSample: (SampleFoodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(24.dp))
            .border(1.dp, Neutral100, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        // Main Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Emerald50, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Sparkles,
                    contentDescription = null,
                    tint = Emerald600,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = "Pindai Makanan Anda",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Neutral900
                )
                Text(
                    text = "Analisis nutrisi, kehalalan, dan resep secara cepat",
                    fontSize = 11.sp,
                    color = Neutral400
                )
            }
        }

        // Camera / Gallery Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Camera Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(listOf(Emerald500, Emerald600))
                    )
                    .clickable { onTakeCamera() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Kamera",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ambil Foto",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }

            // Gallery Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Neutral50)
                    .border(1.dp, Neutral100, RoundedCornerShape(16.dp))
                    .clickable { onPickGallery() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Galeri",
                        tint = Neutral800,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Pilih Galeri",
                        color = Neutral800,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sample Items Carousel
        Text(
            text = "ATAU COBA CONTOH HIDANGAN:",
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            color = Neutral400,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(SAMPLE_ITEMS) { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Neutral50)
                        .border(1.dp, Neutral100, RoundedCornerShape(12.dp))
                        .clickable { onSelectSample(item) }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Neutral800
                    )
                }
            }
        }
    }
}
