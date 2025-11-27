package com.ayesha.mood_tracker.data


import kotlinx.coroutines.flow.Flow

class MoodRepository(private val moodDao: MoodDao) {

    val allMoods: Flow<List<MoodEntry>> = moodDao.getAllMoods()

    suspend fun getMoodById(id: Long): MoodEntry? {
        return moodDao.getMoodById(id)
    }

    suspend fun insertMood(mood: MoodEntry): Long {
        return moodDao.insertMood(mood)
    }

    suspend fun updateMood(mood: MoodEntry) {
        moodDao.updateMood(mood)
    }

    suspend fun deleteMood(mood: MoodEntry) {
        moodDao.deleteMood(mood)
    }

    fun getMoodsFromDate(startTimestamp: Long): Flow<List<MoodEntry>> {
        return moodDao.getMoodsFromDate(startTimestamp)
    }
}