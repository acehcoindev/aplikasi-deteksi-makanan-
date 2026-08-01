package com.example.foodrecognizer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodrecognizer.data.AppDatabase
import com.example.foodrecognizer.data.FoodRepository
import com.example.foodrecognizer.data.UserPreferencesRepository
import com.example.foodrecognizer.model.IntakeTargets
import com.example.foodrecognizer.model.ScannedFood
import com.example.foodrecognizer.service.FoodAnalysisService
import com.example.foodrecognizer.service.TextToSpeechManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FoodViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = FoodRepository(database.foodDao())
    private val preferencesRepository = UserPreferencesRepository(application)
    private val analysisService = FoodAnalysisService()
    val ttsManager = TextToSpeechManager(application)

    val history: StateFlow<List<ScannedFood>> = repository.allItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val targets: StateFlow<IntakeTargets> = preferencesRepository.targets

    private val _activeItem = MutableStateFlow<ScannedFood?>(null)
    val activeItem: StateFlow<ScannedFood?> = _activeItem.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error.asStateFlow()

    fun scanFood(imagePath: String, labelName: String, confidence: Float = 0.95f, base64Image: String? = null) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = ""
            _activeItem.value = null
            try {
                val result = analysisService.analyzeFoodImage(
                    imagePath = imagePath,
                    labelName = labelName,
                    confidence = confidence,
                    base64Image = base64Image
                )
                _activeItem.value = result
                repository.insert(result)
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Terjadi kesalahan saat memindai makanan."
            } finally {
                _loading.value = false
            }
        }
    }

    fun selectItem(food: ScannedFood) {
        _activeItem.value = food
        _error.value = ""
        _loading.value = false
    }

    fun clearActiveItem() {
        _activeItem.value = null
        _error.value = ""
        ttsManager.stop()
    }

    fun updateTargets(newTargets: IntakeTargets) {
        preferencesRepository.saveTargets(newTargets)
    }

    fun toggleFavorite(food: ScannedFood) {
        viewModelScope.launch {
            repository.toggleFavorite(food.id, food.isFavorite)
        }
    }

    fun deleteItem(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
            if (_activeItem.value?.id == id) {
                _activeItem.value = null
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
            _activeItem.value = null
        }
    }

    fun toggleSpeech(food: ScannedFood) {
        val originText = if (food.origin.isNotEmpty()) "Makanan ini khas berasal dari ${food.origin}. " else ""
        val text = "Hasil analisis makanan. Menu ini diidentifikasi sebagai ${food.name}. $originText " +
                "Kandungan gizi terdiri dari: kalori sebesar ${food.calories.toInt()} kilo kalori, " +
                "protein ${food.protein.toInt()} gram, karbohidrat ${food.carbs.toInt()} gram, " +
                "dan lemak ${food.fat.toInt()} gram. " +
                "Makanan ini berstatus ${food.halalStatus}."
        ttsManager.toggle(text)
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
