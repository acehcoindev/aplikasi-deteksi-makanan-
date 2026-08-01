package com.example.foodrecognizer.data

import com.example.foodrecognizer.model.ScannedFood
import com.example.foodrecognizer.model.SuggestedRestaurant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class FoodRepository(private val foodDao: FoodDao) {

    private val json = Json { ignoreUnknownKeys = true }

    val allFoods: Flow<List<ScannedFood>> = foodDao.getAllFoods().map { entities ->
        entities.map { entityToDomain(it) }
    }

    suspend fun insert(food: ScannedFood) {
        foodDao.insertFood(domainToEntity(food))
    }

    suspend fun toggleFavorite(id: Long, currentStatus: Boolean) {
        foodDao.updateFavorite(id, !currentStatus)
    }

    suspend fun delete(id: Long) {
        foodDao.deleteFood(id)
    }

    suspend fun clearAll() {
        foodDao.clearHistory()
    }

    private fun domainToEntity(food: ScannedFood): FoodEntity {
        return FoodEntity(
            id = food.id,
            name = food.name,
            confidence = food.confidence,
            imagePath = food.imagePath,
            timestamp = food.timestamp,
            scientificName = food.scientificName,
            origin = food.origin,
            healthAnalysis = food.healthAnalysis,
            healthTipsJson = json.encodeToString(food.healthTips),
            halalStatus = food.halalStatus,
            halalReason = food.halalReason,
            suggestedRestaurantsJson = json.encodeToString(food.suggestedRestaurants),
            calories = food.calories,
            carbs = food.carbs,
            fat = food.fat,
            fiber = food.fiber,
            protein = food.protein,
            hasRecipe = food.hasRecipe,
            recipeTitle = food.recipeTitle,
            recipeThumb = food.recipeThumb,
            recipeIngredients = food.recipeIngredients,
            recipeInstructions = food.recipeInstructions,
            isSimulated = food.isSimulated,
            simulationReason = food.simulationReason,
            tfliteModelLoaded = food.tfliteModelLoaded,
            isFavorite = food.isFavorite
        )
    }

    private fun entityToDomain(entity: FoodEntity): ScannedFood {
        val tips: List<String> = try {
            json.decodeFromString(entity.healthTipsJson)
        } catch (_: Exception) {
            emptyList()
        }

        val restaurants: List<SuggestedRestaurant> = try {
            json.decodeFromString(entity.suggestedRestaurantsJson)
        } catch (_: Exception) {
            emptyList()
        }

        return ScannedFood(
            id = entity.id,
            name = entity.name,
            confidence = entity.confidence,
            imagePath = entity.imagePath,
            timestamp = entity.timestamp,
            scientificName = entity.scientificName,
            origin = entity.origin,
            healthAnalysis = entity.healthAnalysis,
            healthTips = tips,
            halalStatus = entity.halalStatus,
            halalReason = entity.halalReason,
            suggestedRestaurants = restaurants,
            calories = entity.calories,
            carbs = entity.carbs,
            fat = entity.fat,
            fiber = entity.fiber,
            protein = entity.protein,
            hasRecipe = entity.hasRecipe,
            recipeTitle = entity.recipeTitle,
            recipeThumb = entity.recipeThumb,
            recipeIngredients = entity.recipeIngredients,
            recipeInstructions = entity.recipeInstructions,
            isSimulated = entity.isSimulated,
            simulationReason = entity.simulationReason,
            tfliteModelLoaded = entity.tfliteModelLoaded,
            isFavorite = entity.isFavorite
        )
    }
}
