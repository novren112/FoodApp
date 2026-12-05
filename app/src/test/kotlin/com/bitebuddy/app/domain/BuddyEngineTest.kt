package com.bitebuddy.app.domain

import com.bitebuddy.app.data.AppState
import com.bitebuddy.app.data.DefaultMeals
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuddyEngineTest {

    private val day = LocalDate.of(2026, 12, 5)
    private fun at(hour: Int, minute: Int = 0): LocalDateTime = LocalDateTime.of(day, java.time.LocalTime.of(hour, minute))

    private fun completedDay(state: AppState, date: LocalDate): AppState {
        var result = state
        DefaultMeals.forEachIndexed { index, meal ->
            val time = when (index) {
                0 -> LocalDateTime.of(date, java.time.LocalTime.of(8, 5))
                1 -> LocalDateTime.of(date, java.time.LocalTime.of(12, 35))
                else -> LocalDateTime.of(date, java.time.LocalTime.of(18, 35))
            }
            result = BuddyEngine.completeMeal(result, meal.id, time)
        }
        return result
    }

    @Test
    fun mealWindow_isDueBeforeAndAfterScheduledTime() {
        val state = AppState()
        val breakfast = DefaultMeals.first()
        assertEquals(MealStatus.DUE, BuddyEngine.statusFor(state, breakfast, at(8, 10)))
    }

    @Test
    fun mealWindow_isMissedAfterOneHour() {
        val state = AppState()
        val breakfast = DefaultMeals.first()
        assertEquals(MealStatus.MISSED, BuddyEngine.statusFor(state, breakfast, at(9, 20)))
    }

    @Test
    fun onTimeCompletion_awardsTenXp() {
        val state = BuddyEngine.completeMeal(AppState(), "breakfast", at(8, 10))
        assertEquals(10, state.xp)
        assertEquals(1, state.logs[day.toString()]?.completions?.size)
        assertEquals(
            com.bitebuddy.app.data.CompletionStatus.ON_TIME,
            state.logs[day.toString()]?.completions?.first()?.status
        )
    }

    @Test
    fun lateCompletion_awardsFiveXp() {
        val state = BuddyEngine.completeMeal(AppState(), "breakfast", at(9, 10))
        assertEquals(5, state.xp)
        assertEquals(
            com.bitebuddy.app.data.CompletionStatus.LATE,
            state.logs[day.toString()]?.completions?.first()?.status
        )
    }

    @Test
    fun allMealsOnTime_makesBuddyExcitedAndStartsStreak() {
        val state = completedDay(AppState(), day)
        val snapshot = BuddyEngine.snapshot(state, at(20, 0))
        assertEquals(BuddyMood.EXCITED, snapshot.mood)
        assertEquals(3, snapshot.completed)
        assertEquals(3, snapshot.onTime)
        assertEquals(1, snapshot.streak)
    }

    @Test
    fun missedMeal_makesBuddySad() {
        val state = completedDay(AppState(), day.minusDays(1))
        val snapshot = BuddyEngine.snapshot(state, at(10, 0))
        assertEquals(BuddyMood.SAD, snapshot.mood)
        assertEquals(1, snapshot.missed)
        assertTrue(snapshot.message.contains("breakfast", ignoreCase = true))
    }

    @Test
    fun openMealWindow_makesBuddyWait() {
        val state = BuddyEngine.completeMeal(AppState(), "breakfast", at(8, 5))
        val snapshot = BuddyEngine.snapshot(state, at(12, 40))
        assertEquals(BuddyMood.WORRIED, snapshot.mood)
        assertEquals("Lunch", snapshot.dueMeal?.label)
    }

    @Test
    fun streakCountsConsecutiveCompleteDays() {
        var state = AppState()
        state = completedDay(state, day.minusDays(1))
        state = completedDay(state, day)
        assertEquals(2, BuddyEngine.streak(state, day))
        val snapshot = BuddyEngine.snapshot(state, at(20, 0))
        assertEquals(2, snapshot.streak)
    }

    @Test
    fun streakBreaksWhenYesterdayWasIncomplete() {
        var state = AppState()
        state = BuddyEngine.completeMeal(state, "breakfast", at(8, 5))
        assertEquals(0, BuddyEngine.streak(state, day))
    }

    @Test
    fun resetTodayRemovesCheckInsAndXp() {
        val state = BuddyEngine.completeMeal(AppState(), "breakfast", at(8, 10))
        val reset = BuddyEngine.resetToday(state, day)
        assertEquals(0, reset.xp)
        assertTrue(reset.logs.isEmpty())
    }

    @Test
    fun updateMealTimeNormalizesInput() {
        val updated = BuddyEngine.updateMealTime(AppState(), "lunch", "13:05")
        assertEquals("13:05", updated.meals.first { it.id == "lunch" }.time)
        assertFalse(updated.meals.first { it.id == "lunch" }.time.isEmpty())
    }

    @Test
    fun weekHasSevenDaysAndCountsCompletions() {
        var state = AppState()
        state = BuddyEngine.completeMeal(state, "breakfast", at(8, 5))
        val week = BuddyEngine.week(state, day)
        assertEquals(7, week.size)
        assertEquals(1, week.last().completed)
        assertFalse(week.last().isComplete)
    }
}
