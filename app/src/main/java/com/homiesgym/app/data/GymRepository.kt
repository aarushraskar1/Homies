package com.homiesgym.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore("homies")

data class Workout(
    val id: String,
    val name: String,
    val muscle: String,
    val minutes: Int,
    val premium: Boolean = false,
    val level: String = "All levels",
    val calories: Int = 180
)

data class AppState(
    val workouts: Int = 0,
    val streak: Int = 0,
    val minutes: Int = 0,
    val lastWorkoutDate: String = ""
)

class GymRepository(private val context: Context) {
    private val workoutsKey = intPreferencesKey("workouts")
    private val streakKey = intPreferencesKey("streak")
    private val minutesKey = intPreferencesKey("minutes")
    private val lastDateKey = androidx.datastore.preferences.core.stringPreferencesKey("last_workout_date")

    val state: Flow<AppState> = context.dataStore.data.map { p ->
        AppState(
            workouts = p[workoutsKey] ?: 0,
            streak = p[streakKey] ?: 0,
            minutes = p[minutesKey] ?: 0,
            lastWorkoutDate = p[lastDateKey] ?: ""
        )
    }

    suspend fun complete(minutes: Int) {
        context.dataStore.edit { p ->
            val today = LocalDate.now().toString()
            val yesterday = LocalDate.now().minusDays(1).toString()
            val last = p[lastDateKey] ?: ""
            val nextStreak = when (last) {
                today -> p[streakKey] ?: 0
                yesterday -> (p[streakKey] ?: 0) + 1
                else -> 1
            }
            p[workoutsKey] = (p[workoutsKey] ?: 0) + 1
            p[minutesKey] = (p[minutesKey] ?: 0) + minutes
            p[streakKey] = nextStreak
            p[lastDateKey] = today
        }
    }
}
