package com.example.data

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val historyDao: HistoryDao) {
    val entries: Flow<List<HistoryEntry>> = historyDao.observeAll()

    suspend fun addEntry(
        expression: String,
        result: String,
        rawResult: String,
        note: String = "",
        category: String = HistoryEntry.CATEGORY_STANDARD
    ): Long {
        return historyDao.insert(
            HistoryEntry(
                expression = expression,
                result = result,
                rawResult = rawResult,
                note = note.trim(),
                category = category,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateNote(id: Long, note: String) {
        historyDao.updateNote(id, note.trim())
    }

    suspend fun deleteEntry(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearAll() {
        historyDao.clearAll()
    }
}
