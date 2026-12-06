package com.hurairah.dailyexpense.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * Repository wrapping [ExpenseDao] and ensuring all database operations run on [Dispatchers.IO].
 */
class ExpenseRepository(private val dao: ExpenseDao) {

    fun observeExpensesByDate(dateKey: String): Flow<List<ExpenseEntity>> =
        dao.observeExpensesByDate(dateKey).flowOn(Dispatchers.IO)

    fun observeTotalByDate(dateKey: String): Flow<Double> =
        dao.observeTotalByDate(dateKey).flowOn(Dispatchers.IO)

    fun observeExpensesByMonth(monthKey: String, limit: Int): Flow<List<ExpenseEntity>> =
        dao.observeExpensesByMonth(monthKey, limit).flowOn(Dispatchers.IO)

    fun observeCountByMonth(monthKey: String): Flow<Int> =
        dao.observeCountByMonth(monthKey).flowOn(Dispatchers.IO)

    fun observeTotalByMonth(monthKey: String): Flow<Double> =
        dao.observeTotalByMonth(monthKey).flowOn(Dispatchers.IO)

    fun observeDailyTotalsByMonth(monthKey: String): Flow<List<DailyTotal>> =
        dao.observeDailyTotalsByMonth(monthKey).flowOn(Dispatchers.IO)

    suspend fun getById(id: Long): ExpenseEntity? = withContext(Dispatchers.IO) {
        dao.getById(id)
    }

    suspend fun insert(expense: ExpenseEntity): Long = withContext(Dispatchers.IO) {
        dao.insert(expense)
    }

    suspend fun update(expense: ExpenseEntity) = withContext(Dispatchers.IO) {
        dao.update(expense)
    }

    suspend fun delete(expense: ExpenseEntity) = withContext(Dispatchers.IO) {
        dao.delete(expense)
    }
}
