package com.bitebuddy.app.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bitebuddy.app.domain.BuddyEngine
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)

    val state: StateFlow<AppState?> = repository.state.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    fun completeMeal(mealId: String) {
        viewModelScope.launch {
            repository.update { state ->
                BuddyEngine.completeMeal(state, mealId, LocalDateTime.now())
            }
        }
    }

    fun updateMealTime(mealId: String, time: String) {
        viewModelScope.launch {
            repository.update { state -> BuddyEngine.updateMealTime(state, mealId, time) }
        }
    }

    fun setUserName(name: String) {
        viewModelScope.launch {
            repository.update { state -> state.copy(userName = name.trim().take(24)) }
        }
    }

    fun setBuddyColor(colorKey: String) {
        if (colorKey !in BuddyColorKeys) return
        viewModelScope.launch {
            repository.update { state -> state.copy(buddyColor = colorKey) }
        }
    }

    fun resetToday() {
        viewModelScope.launch {
            repository.update { state -> BuddyEngine.resetToday(state, LocalDate.now()) }
        }
    }

    fun resetAll() {
        viewModelScope.launch {
            repository.update { AppState() }
        }
    }
}
