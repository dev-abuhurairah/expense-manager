package com.hurairah.dailyexpense.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local Room entity representing a single personal expense entry.
 *
 * @property id Auto-generated unique identifier.
 * @property amount Expense amount in PKR.
 * @property note Short description such as "Lunch" or "Petrol".
 * @property dateKey Local calendar date in ISO format `yyyy-MM-dd`.
 * @property monthKey Local calendar month in ISO format `yyyy-MM`.
 * @property timestampMillis Epoch timestamp in milliseconds used for ordering and time display.
 */
@Entity(
    tableName = "expenses",
    indices = [
        Index(value = ["dateKey"]),
        Index(value = ["monthKey"])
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
