package com.bitebuddy.app.data

import kotlinx.serialization.Serializable

@Serializable
data class Meal(
    val id: String,
    val label: String,
    val time: String,
    val emoji: String
)

@Serializable
enum class CompletionStatus { ON_TIME, LATE }

@Serializable
data class MealCompletion(
    val mealId: String,
    val scheduledTime: String,
    val completedAt: String,
    val status: CompletionStatus
)

@Serializable
data class DayLog(
    val date: String,
    val completions: List<MealCompletion> = emptyList()
)

@Serializable
data class AppState(
    val userName: String = "",
    val buddyName: String = "Buddy",
    val buddyColor: String = "lilac",
    val meals: List<Meal> = DefaultMeals,
    val logs: Map<String, DayLog> = emptyMap(),
    val xp: Int = 0
)

val DefaultMeals = listOf(
    Meal("breakfast", "Breakfast", "08:00", "🍳"),
    Meal("lunch", "Lunch", "12:30", "🥗"),
    Meal("dinner", "Dinner", "18:30", "🍲")
)

val BuddyColorKeys = listOf("lilac", "mint", "coral", "sky")
