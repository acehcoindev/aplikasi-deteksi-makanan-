package com.example.foodrecognizer.model

import kotlinx.serialization.Serializable

@Serializable
data class SuggestedRestaurant(
    val name: String,
    val address: String,
    val rating: Double? = 4.5,
    val distance: String? = "1.2 km"
)

@Serializable
data class ScannedFood(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val confidence: Float,
    val imagePath: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val scientificName: String = "",
    val origin: String = "",
    val healthAnalysis: String = "",
    val healthTips: List<String> = emptyList(),
    val halalStatus: String = "Halal", // "Halal", "Syubhah", "Non-Halal", "Tidak Berlaku"
    val halalReason: String = "",
    val suggestedRestaurants: List<SuggestedRestaurant> = emptyList(),
    val calories: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0,
    val protein: Double = 0.0,
    val hasRecipe: Boolean = false,
    val recipeTitle: String = "",
    val recipeThumb: String = "",
    val recipeIngredients: String = "", // semicolon-separated string
    val recipeInstructions: String = "",
    val isSimulated: Boolean = false,
    val simulationReason: String? = null,
    val tfliteModelLoaded: Boolean = false,
    val isFavorite: Boolean = false
)

data class IntakeTargets(
    val calories: Int = 2000,
    val protein: Int = 65,
    val fat: Int = 65,
    val carbs: Int = 275
)
