package com.bitebuddy.app.ui

import com.bitebuddy.app.data.AppState
import com.bitebuddy.app.data.CompletionStatus
import com.bitebuddy.app.data.DayLog
import com.bitebuddy.app.data.DefaultMeals
import com.bitebuddy.app.data.MealCompletion
import java.time.LocalDate
import java.time.LocalTime

/**
 * A completed day used by Compose previews so the buddy renders happy
 * regardless of what time the preview is rendered.
 */
internal fun previewState(): AppState {
    val today = LocalDate.now()
    val completions = DefaultMeals.map { meal ->
        MealCompletion(
            mealId = meal.id,
            scheduledTime = meal.time,
            completedAt = LocalTime.parse(meal.time).plusMinutes(5).toString(),
            status = CompletionStatus.ON_TIME
        )
    }
    return AppState(
        userName = "Anna",
        meals = DefaultMeals,
        logs = mapOf(today.toString() to DayLog(today.toString(), completions)),
        xp = 30
    )
}
