package com.example.foodrecognizer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scanned_foods")
data class FoodEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val confidence: Float,
    val imagePath: String,
    val timestamp: Long,
    val scientificName: String,
    val origin: String,
    val healthAnalysis: String,
    val healthTipsJson: String, // stored as JSON
    val halalStatus: String,
    val halalReason: String,
    val suggestedRestaurantsJson: String, // stored as JSON
    val calories: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double,
    val protein: Double,
    val hasRecipe: Boolean,
    val recipeTitle: String,
    val recipeThumb: String,
    val recipeIngredients: String,
    val recipeInstructions: String,
    val isSimulated: Boolean,
    val simulationReason: String?,
    val tfliteModelLoaded: Boolean,
    val isFavorite: Boolean
)
