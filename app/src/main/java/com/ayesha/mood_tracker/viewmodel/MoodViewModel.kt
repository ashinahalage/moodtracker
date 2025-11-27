package com.ayesha.mood_tracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ayesha.mood_tracker.data.MoodDatabase
import com.ayesha.mood_tracker.data.MoodEntry
import com.ayesha.mood_tracker.data.MoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class MoodViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MoodRepository
    private val _moodEntries = MutableStateFlow<List<MoodEntry>>(emptyList())
    val moodEntries: StateFlow<List<MoodEntry>> = _moodEntries.asStateFlow()

    val availableMoods = listOf(
        "Happy 😊",
        "Calm 🙂",
        "Neutral 😐",
        "Sad 😟",
        "Anxious 😬"
    )

    init {
        val moodDao = MoodDatabase.getDatabase(application).moodDao()
        repository = MoodRepository(moodDao)

        viewModelScope.launch {
            repository.allMoods.collect { moods ->
                _moodEntries.value = moods
            }
        }
    }

    fun addMoodEntry(mood: String) {
        viewModelScope.launch {
            val newEntry = MoodEntry(mood = mood)
            repository.insertMood(newEntry)
        }
    }

    fun deleteMoodEntry(mood: MoodEntry) {
        viewModelScope.launch {
            repository.deleteMood(mood)
        }
    }

    suspend fun getMoodById(id: Long): MoodEntry? {
        return repository.getMoodById(id)
    }

    fun updateMoodEntry(moodEntry: MoodEntry) {
        viewModelScope.launch {
            repository.updateMood(moodEntry)
        }
    }

    fun getWeeklyMoodData(): Map<String, Int> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val sevenDaysAgo = calendar.timeInMillis

        val recentMoods = _moodEntries.value.filter { it.timestamp >= sevenDaysAgo }

        return availableMoods.associateWith { mood ->
            recentMoods.count { it.mood == mood }
        }
    }
}