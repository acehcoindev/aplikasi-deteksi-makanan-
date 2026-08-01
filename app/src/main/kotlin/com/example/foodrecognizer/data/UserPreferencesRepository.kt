package com.example.foodrecognizer.data

import android.content.Context
import android.content.SharedPreferences
import com.example.foodrecognizer.model.IntakeTargets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserPreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("food_recognizer_prefs", Context.MODE_PRIVATE)

    private val _targets = MutableStateFlow(loadTargets())
    val targets: StateFlow<IntakeTargets> = _targets.asStateFlow()

    private fun loadTargets(): IntakeTargets {
        val cal = prefs.getInt("target_calories", 2000)
        val p = prefs.getInt("target_protein", 65)
        val f = prefs.getInt("target_fat", 65)
        val c = prefs.getInt("target_carbs", 275)
        return IntakeTargets(cal, p, f, c)
    }

    fun saveTargets(newTargets: IntakeTargets) {
        prefs.edit()
            .putInt("target_calories", newTargets.calories)
            .putInt("target_protein", newTargets.protein)
            .putInt("target_fat", newTargets.fat)
            .putInt("target_carbs", newTargets.carbs)
            .apply()
        _targets.value = newTargets
    }
}
