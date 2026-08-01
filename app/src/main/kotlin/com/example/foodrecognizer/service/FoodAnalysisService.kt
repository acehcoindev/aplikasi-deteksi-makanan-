package com.example.foodrecognizer.service

import com.example.foodrecognizer.BuildConfig
import com.example.foodrecognizer.model.ScannedFood
import com.example.foodrecognizer.model.SuggestedRestaurant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
private data class GeminiFoodJsonResponse(
    val name: String? = null,
    val scientificName: String? = null,
    val origin: String? = null,
    val calories: Double? = null,
    val carbs: Double? = null,
    val fat: Double? = null,
    val fiber: Double? = null,
    val protein: Double? = null,
    val healthAnalysis: String? = null,
    val healthTips: List<String>? = null,
    val halalStatus: String? = null,
    val halalReason: String? = null,
    val recipeTitle: String? = null,
    val recipeThumb: String? = null,
    val recipeIngredients: String? = null,
    val recipeInstructions: String? = null,
    val suggestedRestaurants: List<SuggestedRestaurantJson>? = null
)

@Serializable
private data class SuggestedRestaurantJson(
    val name: String,
    val address: String,
    val rating: Double? = 4.5,
    val distance: String? = "1.2 km"
)

class FoodAnalysisService {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun analyzeFoodImage(
        imagePath: String,
        labelName: String,
        confidence: Float,
        base64Image: String? = null
    ): ScannedFood = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY.ifEmpty {
            System.getenv("GEMINI_API_KEY") ?: ""
        }

        if (apiKey.isNotEmpty() && !base64Image.isNullOrEmpty()) {
            try {
                val promptText = """
                    Analisis citra makanan ini dan berikan rincian gizi lengkap serta verifikasi halal BPJPH dalam format JSON.
                    Menu utama terdeteksi awal: $labelName.
                    
                    Format JSON harus strictly valid dan memiliki properti persis seperti berikut:
                    {
                      "name": "$labelName",
                      "scientificName": "Nama Ilmiah Bahan Utama (cth: Gallus gallus domesticus)",
                      "origin": "Asal Daerah/Negara Makanan",
                      "calories": 380.0,
                      "carbs": 25.0,
                      "fat": 15.0,
                      "fiber": 3.0,
                      "protein": 28.0,
                      "healthAnalysis": "Analisis nutrisi dan gizi kesehatan dalam Bahasa Indonesia.",
                      "healthTips": [
                        "Tips 1",
                        "Tips 2",
                        "Tips 3"
                      ],
                      "halalStatus": "Halal",
                      "halalReason": "Penjelasan titik kritis halal BPJPH...",
                      "recipeTitle": "Resep $labelName Spesial",
                      "recipeThumb": "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=400&q=80",
                      "recipeIngredients": "Bahan 1; Bahan 2; Bahan 3",
                      "recipeInstructions": "1. Langkah 1\n2. Langkah 2",
                      "suggestedRestaurants": [
                        { "name": "Restoran Kuliner Nusantara", "address": "Dekat Lokasi Anda", "rating": 4.7, "distance": "1.2 km" }
                      ]
                    }
                    Catatan: Jika objek bukan makanan, set "halalStatus" ke "Tidak Berlaku", "calories" ke 0, dan jelaskan di halalReason.
                """.trimIndent()

                val request = GenerateContentRequest(
                    contents = listOf(
                        ContentDto(
                            parts = listOf(
                                PartDto(text = promptText),
                                PartDto(inlineData = InlineDataDto(mimeType = "image/jpeg", data = base64Image))
                            )
                        )
                    ),
                    generationConfig = GenerationConfigDto(
                        responseMimeType = "application/json",
                        temperature = 0.2f
                    )
                )

                val response = RetrofitClient.geminiService.generateContent(apiKey, request)
                val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (!rawText.isNullOrEmpty()) {
                    val cleanJson = extractJsonText(rawText)
                    val parsed = json.decodeFromString<GeminiFoodJsonResponse>(cleanJson)

                    val now = System.currentTimeMillis()
                    return@withContext ScannedFood(
                        id = now,
                        name = parsed.name ?: labelName,
                        confidence = confidence,
                        imagePath = imagePath,
                        timestamp = now,
                        scientificName = parsed.scientificName ?: "Avena sativa",
                        origin = parsed.origin ?: "Indonesia",
                        healthAnalysis = parsed.healthAnalysis ?: "Mengandung gizi seimbang.",
                        healthTips = parsed.healthTips ?: listOf(
                            "Konsumsi dalam porsi sedang.",
                            "Perbanyak minum air putih.",
                            "Imbangi dengan serat sayur segar."
                        ),
                        halalStatus = parsed.halalStatus ?: "Halal",
                        halalReason = parsed.halalReason ?: "Bahan pangan segar dan terverifikasi.",
                        suggestedRestaurants = parsed.suggestedRestaurants?.map {
                            SuggestedRestaurant(it.name, it.address, it.rating ?: 4.5, it.distance ?: "1.2 km")
                        } ?: emptyList(),
                        calories = parsed.calories ?: 350.0,
                        carbs = parsed.carbs ?: 40.0,
                        fat = parsed.fat ?: 12.0,
                        fiber = parsed.fiber ?: 2.5,
                        protein = parsed.protein ?: 15.0,
                        hasRecipe = !parsed.recipeTitle.isNullOrEmpty(),
                        recipeTitle = parsed.recipeTitle ?: "Resep $labelName",
                        recipeThumb = parsed.recipeThumb ?: "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=400&q=80",
                        recipeIngredients = parsed.recipeIngredients ?: "Bahan utama; Garam; Bawang",
                        recipeInstructions = parsed.recipeInstructions ?: "1. Masak bahan utama.\n2. Bumbui dan sajikan.",
                        isSimulated = false,
                        tfliteModelLoaded = true
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Fallback simulation mode
        return@withContext generateLocalSimulationResult(labelName, imagePath, confidence)
    }

    private fun extractJsonText(raw: String): String {
        var clean = raw.trim()
        if (clean.startsWith("```")) {
            val firstLineEnd = clean.indexOf('\n')
            val lastBackticks = clean.lastIndexOf("```")
            if (firstLineEnd != -1 && lastBackticks != -1 && lastBackticks > firstLineEnd) {
                clean = clean.substring(firstLineEnd + 1, lastBackticks).trim()
            }
        }
        return clean
    }

    fun generateLocalSimulationResult(
        foodName: String,
        imagePath: String,
        confidence: Float
    ): ScannedFood {
        val lower = foodName.lowercase(Locale.ROOT)

        var calories = 350.0
        var carbs = 42.0
        var fat = 15.0
        var fiber = 2.5
        var protein = 12.0
        var scientificName = "Oryza sativa"
        var origin = "Nusantara, Indonesia"
        var halalStatus = "Halal"
        var halalReason = "Hidangan ini terbuat dari bahan-bahan dasar berstatus halal (nabati/sereal). Tidak ada titik kritis alkohol atau gelatin babi yang dideteksi."
        var healthAnalysis = "Hidangan ini memberikan energi yang cukup dari karbohidrat, namun disarankan dikonsumsi bersama sayuran berserat tinggi untuk menekan indeks glikemik."
        var tips = listOf(
            "Kurangi asupan garam/sodium tambahan pada makanan ini.",
            "Konsumsi buah segar seperti pepaya atau jeruk setelah menyantap makanan ini.",
            "Imbangi dengan olahraga jalan cepat selama 20 menit setelah makan."
        )

        if (lower.contains("menara") || lower.contains("eiffel") || lower.contains("pot") || lower.contains("bunga") || lower.contains("bukan makanan") || lower.contains("non makanan")) {
            calories = 0.0
            carbs = 0.0
            fat = 0.0
            fiber = 0.0
            protein = 0.0
            scientificName = "Non-alimentary Object"
            origin = "N/A"
            halalStatus = "Tidak Berlaku"
            halalReason = "Objek yang dideteksi bukan merupakan produk makanan atau minuman, sehingga analisis kehalalan BPJPH tidak berlaku."
            healthAnalysis = "Objek ini terdeteksi sebagai non-makanan. Pastikan Anda hanya memindai hidangan konsumsi untuk mendapatkan analisis nutrisi dan gizi yang valid."
            tips = listOf(
                "Hindari memindai objek non-konsumsi.",
                "Gunakan kamera di area pencahayaan terang.",
                "Arahkan lensa kamera fokus pada piring makanan Anda."
            )
        } else if (lower.contains("sate ayam") || lower.contains("sate")) {
            calories = 380.0; carbs = 12.0; fat = 22.0; fiber = 1.0; protein = 28.0
            scientificName = "Gallus gallus domesticus (Ayam)"
            origin = "Madura, Jawa Timur, Indonesia"
            halalReason = "Daging ayam halal wajib disembelih secara syariat Islam. Titik kritis berada pada kecap manis dan bumbu kacang fermentasi."
            healthAnalysis = "Tinggi protein hewani yang mendukung pertumbuhan otot. Namun, bumbu kacang memiliki kandungan lemak jenuh yang tinggi, batasi porsinya."
        } else if (lower.contains("sate matang")) {
            calories = 410.0; carbs = 14.0; fat = 24.0; fiber = 1.2; protein = 32.0
            scientificName = "Bos taurus & Gallus domesticus"
            origin = "Matang Glumpang Dua, Bireuen, Aceh"
            halalReason = "Sate Matang khas Aceh terbuat dari daging sapi/kambing segar terverifikasi halal disembelih secara syar'i, disajikan dengan kuah soto kaldu rempah halal."
            healthAnalysis = "Kaya akan zat besi dan protein tinggi. Disajikan hangat bersama bumbu kacang kental dan kuah kaldu rempah alami."
        } else if (lower.contains("lasagna")) {
            calories = 450.0; carbs = 38.0; fat = 24.0; fiber = 2.0; protein = 22.0
            scientificName = "Triticum aestivum & Bos taurus"
            origin = "Bologna, Emilia-Romagna, Italia"
            halalReason = "Memerlukan verifikasi kehalalan pada saus daging minced beef dan keju mozzarella (bebas rennet hewan non-halal/babi)."
            healthAnalysis = "Kaya akan energi, kalsium dari keju, serta karbohidrat dari pasta. Konsumsi secukupnya agar asupan kalori tidak berlebih."
        } else if (lower.contains("stew") || lower.contains("beef")) {
            calories = 390.0; carbs = 18.0; fat = 20.0; fiber = 3.0; protein = 30.0
            scientificName = "Bos taurus & Solanum tuberosum"
            origin = "Eropa & Asia Barat"
            halalReason = "Daging sapi halal disembelih syar'i, dimasak lembut bersama wortel dan kentang tanpa tambahan wine/alkohol."
            healthAnalysis = "Sup daging empuk kaya protein, kalium dari kentang, dan vitamin A dari wortel rebus."
        } else if (lower.contains("sushi")) {
            calories = 280.0; carbs = 45.0; fat = 5.0; fiber = 1.5; protein = 14.0
            scientificName = "Oryza sativa & Salmo salar"
            origin = "Tokyo, Jepang"
            halalReason = "Bahan dasar nasi dan ikan segar adalah halal. Titik kritis berada pada cuka mirin/sake manis dalam nasi sushi atau kecap shoyu."
            healthAnalysis = "Rendah lemak jenuh, kaya karbohidrat kompleks dari nasi jepang dan asam lemak omega-3 dari ikan salmon segar."
        }

        val restaurants = listOf(
            SuggestedRestaurant(
                name = "Rumah Makan $foodName Rasa Nusantara",
                address = "Dekat Lokasi GPS Anda",
                rating = 4.7,
                distance = "1.2 km"
            ),
            SuggestedRestaurant(
                name = "Warung Sederhana Mas Adi",
                address = "Pusat Kuliner Kota",
                rating = 4.5,
                distance = "2.4 km"
            )
        )

        val now = System.currentTimeMillis()
        return ScannedFood(
            id = now,
            name = foodName,
            confidence = confidence,
            imagePath = imagePath,
            timestamp = now,
            scientificName = scientificName,
            origin = origin,
            healthAnalysis = healthAnalysis,
            healthTips = tips,
            halalStatus = halalStatus,
            halalReason = halalReason,
            suggestedRestaurants = restaurants,
            calories = calories,
            carbs = carbs,
            fat = fat,
            fiber = fiber,
            protein = protein,
            hasRecipe = !lower.contains("menara") && !lower.contains("pot") && !lower.contains("bukan makanan"),
            recipeTitle = "Resep $foodName Ala Chef Rumahan",
            recipeThumb = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=400&q=80",
            recipeIngredients = "Bahan utama masakan; Bawang putih secukupnya; Garam dan minyak sayur",
            recipeInstructions = "1. Olah bahan utama secara higienis.\n2. Tumis bersama bawang merah dan putih.\n3. Masak hingga harum dan sajikan hangat.",
            isSimulated = true,
            simulationReason = "local_mode",
            tfliteModelLoaded = true
        )
    }
}
