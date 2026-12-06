package com.hurairah.dailyexpense.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for offline expense storage and SQL-computed totals.
 */
@Dao
interface ExpenseDao {

    @Query("SELECT * FROM expenses WHERE dateKey = :dateKey ORDER BY timestampMillis DESC, id DESC")
    fun observeExpensesByDate(dateKey: String): Flow<List<ExpenseEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses WHERE dateKey = :dateKey")
    fun observeTotalByDate(dateKey: String): Flow<Double>

    @Query(
        "SELECT * FROM expenses WHERE monthKey = :monthKey " +
            "ORDER BY dateKey DESC, timestampMillis DESC, id DESC LIMIT :limit"
    )
    fun observeExpensesByMonth(monthKey: String, limit: Int): Flow<List<ExpenseEntity>>

    @Query("SELECT COUNT(*) FROM expenses WHERE monthKey = :monthKey")
    fun observeCountByMonth(monthKey: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses WHERE monthKey = :monthKey")
    fun observeTotalByMonth(monthKey: String): Flow<Double>

    @Query("SELECT dateKey, COALESCE(SUM(amount), 0.0) AS total FROM expenses WHERE monthKey = :monthKey GROUP BY dateKey")
    fun observeDailyTotalsByMonth(monthKey: String): Flow<List<DailyTotal>>

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ExpenseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)
}
