package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    val rawResult: String,
    val note: String = "",
    val category: String = CATEGORY_STANDARD,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val CATEGORY_STANDARD = "STANDARD"
        const val CATEGORY_DISCOUNT = "DISCOUNT"
        const val CATEGORY_SPLIT = "SPLIT"
        const val CATEGORY_AGE = "AGE"
    }
}
