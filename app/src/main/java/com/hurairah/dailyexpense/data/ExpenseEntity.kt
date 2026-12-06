package com.hurairah.dailyexpense.data

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local Room entity representing a single personal expense entry.
 */
@Immutable
@Entity(
    tableName = "expenses",
    indices = [
        Index(value = ["dateKey"]),
        Index(value = ["monthKey"]),
        Index(value = ["monthKey", "dateKey", "timestampMillis"])
    ]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val amount: Double,
    val note: String,
    val dateKey: String,
    val monthKey: String,
    val timestampMillis: Long
)

/**
 * SQL-aggregated daily total projection returned directly by Room.
 */
@Immutable
data class DailyTotal(
    val dateKey: String,
    val total: Double
)
