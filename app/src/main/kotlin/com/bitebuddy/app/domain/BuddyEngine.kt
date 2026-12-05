package com.bitebuddy.app.domain

import com.bitebuddy.app.data.AppState
import com.bitebuddy.app.data.CompletionStatus
import com.bitebuddy.app.data.DayLog
import com.bitebuddy.app.data.Meal
import com.bitebuddy.app.data.MealCompletion
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale
import kotlin.math.roundToInt

enum class BuddyMood(val label: String) {
    EXCITED("Proud"),
    HAPPY("Happy"),
    CONTENT("Content"),
    WORRIED("Waiting"),
    SAD("Sad")
}

enum class MealStatus { ON_TIME, LATE, MISSED, DUE, UPCOMING }

data class DaySummary(
    val date: LocalDate,
    val completed: Int,
    val total: Int
) {
    val isComplete: Boolean get() = total > 0 && completed >= total
}

data class BuddySnapshot(
    val mood: BuddyMood,
    val message: String,
    val completed: Int,
    val total: Int,
    val onTime: Int,
    val missed: Int,
    val dueMeal: Meal?,
    val nextMeal: Meal?,
    val streak: Int
)

/**
 * The whole "Pou-like" behaviour lives here: time-based mood, meal status,
 * XP and streaks. Keeping it pure makes it testable without Android.
 */
object BuddyEngine {
    const val DUE_BEFORE_MINUTES = 30L
    const val ON_TIME_AFTER_MINUTES = 30L
    const val MISSED_AFTER_MINUTES = 60L
    private const val XP_ON_TIME = 10
    private const val XP_LATE = 5

    fun snapshot(state: AppState, now: LocalDateTime): BuddySnapshot {
        val statuses = state.meals.associate { it.id to statusFor(state, it, now) }
        val missedMeals = state.meals.filter { statuses[it.id] == MealStatus.MISSED }
        val dueMeal = state.meals.firstOrNull { statuses[it.id] == MealStatus.DUE }
        val nextMeal = state.meals.firstOrNull { statuses[it.id] == MealStatus.UPCOMING }
        val log = state.logs[now.toLocalDate().toString()]
        val currentIds = state.meals.map { it.id }.toSet()
        val completed = state.meals.count { meal ->
            log?.completions?.any { it.mealId == meal.id } == true
        }
        val total = state.meals.size
        val onTime = log?.completions
            ?.count { it.status == CompletionStatus.ON_TIME && it.mealId in currentIds }
            ?: 0

        val allDone = total > 0 && completed == total
        val mood = when {
            missedMeals.isNotEmpty() -> BuddyMood.SAD
            dueMeal != null -> BuddyMood.WORRIED
            allDone && onTime == total -> BuddyMood.EXCITED
            allDone -> BuddyMood.HAPPY
            completed > 0 -> BuddyMood.HAPPY
            else -> BuddyMood.CONTENT
        }

        val message = when (mood) {
            BuddyMood.SAD ->
                "I missed ${missedMeals.first().label.lowercase()} today. No lecture — let's get the next one."
            BuddyMood.WORRIED ->
                "${dueMeal?.label} is at ${dueMeal?.time}. I'm saving you a seat."
            BuddyMood.EXCITED ->
                "Every meal on time. Look at us — I'm doing a little dance."
            BuddyMood.HAPPY ->
                if (allDone) "All meals logged. That's a good day."
                else nextMeal?.let { "${completed} down, ${it.label.lowercase()} at ${it.time}. I'm happy." }
                    ?: "You're doing great. One meal at a time."
            BuddyMood.CONTENT ->
                nextMeal?.let { "Next up: ${it.label.lowercase()} at ${it.time}. We've got this." }
                    ?: "Nothing due right now. I'm just happy you're here."
        }

        return BuddySnapshot(
            mood = mood,
            message = message,
            completed = completed,
            total = total,
            onTime = onTime,
            missed = missedMeals.size,
            dueMeal = dueMeal,
            nextMeal = nextMeal,
            streak = streak(state, now.toLocalDate())
        )
    }

    fun statusFor(state: AppState, meal: Meal, now: LocalDateTime): MealStatus {
        val log = state.logs[now.toLocalDate().toString()]
        val completion = log?.completions?.firstOrNull { it.mealId == meal.id }
        if (completion != null) {
            return if (completion.status == CompletionStatus.ON_TIME) MealStatus.ON_TIME else MealStatus.LATE
        }
        val scheduled = scheduledAt(now.toLocalDate(), meal) ?: return MealStatus.UPCOMING
        val minutes = Duration.between(scheduled, now).toMinutes()
        return when {
            minutes > MISSED_AFTER_MINUTES -> MealStatus.MISSED
            minutes >= -DUE_BEFORE_MINUTES -> MealStatus.DUE
            else -> MealStatus.UPCOMING
        }
    }

    fun completeMeal(state: AppState, mealId: String, now: LocalDateTime): AppState {
        val meal = state.meals.firstOrNull { it.id == mealId } ?: return state
        val date = now.toLocalDate().toString()
        val log = state.logs[date] ?: DayLog(date)
        if (log.completions.any { it.mealId == mealId }) return state
        val scheduled = scheduledAt(now.toLocalDate(), meal) ?: return state
        val status = if (Duration.between(scheduled, now).toMinutes() <= ON_TIME_AFTER_MINUTES) {
            CompletionStatus.ON_TIME
        } else {
            CompletionStatus.LATE
        }
        val completion = MealCompletion(
            mealId = mealId,
            scheduledTime = meal.time,
            completedAt = now.toLocalTime().withNano(0).toString(),
            status = status
        )
        val updatedLog = log.copy(completions = log.completions + completion)
        return state.copy(
            logs = state.logs + (date to updatedLog),
            xp = state.xp + xpFor(status)
        )
    }

    fun updateMealTime(state: AppState, mealId: String, time: String): AppState {
        val parsed = runCatching { LocalTime.parse(time) }.getOrNull() ?: return state
        val normalized = String.format(Locale.US, "%02d:%02d", parsed.hour, parsed.minute)
        return state.copy(
            meals = state.meals.map { meal ->
                if (meal.id == mealId) meal.copy(time = normalized) else meal
            }
        )
    }

    fun resetToday(state: AppState, today: LocalDate): AppState {
        val log = state.logs[today.toString()] ?: return state
        val earned = log.completions.sumOf { xpFor(it.status) }
        return state.copy(
            logs = state.logs - today.toString(),
            xp = (state.xp - earned).coerceAtLeast(0)
        )
    }

    fun week(state: AppState, today: LocalDate): List<DaySummary> =
        (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val log = state.logs[date.toString()]
            val completed = state.meals.count { meal ->
                log?.completions?.any { it.mealId == meal.id } == true
            }
            DaySummary(date, completed, state.meals.size)
        }

    fun streak(state: AppState, today: LocalDate): Int {
        if (state.meals.isEmpty()) return 0
        var cursor = if (isDayComplete(state, today)) today else today.minusDays(1)
        var count = 0
        while (isDayComplete(state, cursor)) {
            count += 1
            cursor = cursor.minusDays(1)
        }
        return count
    }

    fun isDayComplete(state: AppState, date: LocalDate): Boolean {
        if (state.meals.isEmpty()) return false
        val log = state.logs[date.toString()] ?: return false
        return state.meals.all { meal -> log.completions.any { it.mealId == meal.id } }
    }

    fun onTimeRate(state: AppState): Int {
        val all = state.logs.values.flatMap { it.completions }
        if (all.isEmpty()) return 0
        return (all.count { it.status == CompletionStatus.ON_TIME } * 100.0 / all.size).roundToInt()
    }

    fun level(xp: Int): Int = xp / 100 + 1

    fun levelProgress(xp: Int): Float = (xp % 100) / 100f

    fun minutesUntil(now: LocalDateTime, meal: Meal): Long? =
        scheduledAt(now.toLocalDate(), meal)?.let { Duration.between(now, it).toMinutes() }

    private fun scheduledAt(date: LocalDate, meal: Meal): LocalDateTime? =
        runCatching { LocalDateTime.of(date, LocalTime.parse(meal.time)) }.getOrNull()

    private fun xpFor(status: CompletionStatus): Int =
        if (status == CompletionStatus.ON_TIME) XP_ON_TIME else XP_LATE
}
