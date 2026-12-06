package com.hurairah.dailyexpense.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository wrapping [ExpenseDao] to keep database access clean and testable.
 */
class ExpenseRepository(private val dao: ExpenseDao) {

    fun observeExpensesByDate(dateKey: String): Flow<List<ExpenseEntity>> =
        dao.observeExpensesByDate(dateKey)

    fun observeTotalByDate(dateKey: String): Flow<Double> =
        dao.observeTotalByDate(dateKey)

    fun observeExpensesByMonth(monthKey: String): Flow<List<ExpenseEntity>> =
        dao.observeExpensesByMonth(monthKey)

    fun observeTotalByMonth(monthKey: String): Flow<Double> =
        dao.observeTotalByMonth(monthKey)

    suspend fun getById(id: Long): ExpenseEntity? = dao.getById(id)

    suspend fun insert(expense: ExpenseEntity): Long = dao.insert(expense)

    suspend fun update(expense: ExpenseEntity) = dao.update(expense)

    suspend fun delete(expense: ExpenseEntity) = dao.delete(expense)
}
