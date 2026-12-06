package com.hurairah.dailyexpense.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hurairah.dailyexpense.data.ExpenseEntity
import com.hurairah.dailyexpense.data.ExpenseRepository
import com.hurairah.dailyexpense.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class HomeUiState(
    val todayDateKey: String = Formatters.todayDateKey(),
    val todayTotal: Double = 0.0,
    val todayExpenses: List<ExpenseEntity> = emptyList()
)

@Immutable
data class DayExpenseGroup(
    val dateKey: String,
    val dayTotal: Double,
    val expenses: List<ExpenseEntity>
)

@Immutable
data class HistoryUiState(
    val selectedMonthKey: String = Formatters.currentMonthKey(),
    val selectedDateFilter: String? = null,
    val monthTotal: Double = 0.0,
    val dayGroups: List<DayExpenseGroup> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val todayDateKeyFlow = MutableStateFlow(Formatters.todayDateKey())
    private val selectedMonthKeyFlow = MutableStateFlow(Formatters.currentMonthKey())
    private val selectedDateFilterFlow = MutableStateFlow<String?>(null)

    private val todayExpensesFlow = todayDateKeyFlow.flatMapLatest { dateKey ->
        repository.observeExpensesByDate(dateKey)
    }

    private val todayTotalFlow = todayDateKeyFlow.flatMapLatest { dateKey ->
        repository.observeTotalByDate(dateKey)
    }

    val homeUiState: StateFlow<HomeUiState> = combine(
        todayDateKeyFlow,
        todayTotalFlow,
        todayExpensesFlow
    ) { dateKey, total, expenses ->
        HomeUiState(
            todayDateKey = dateKey,
            todayTotal = total,
            todayExpenses = expenses
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    private val monthExpensesFlow = selectedMonthKeyFlow.flatMapLatest { monthKey ->
        repository.observeExpensesByMonth(monthKey)
    }

    private val monthTotalFlow = selectedMonthKeyFlow.flatMapLatest { monthKey ->
        repository.observeTotalByMonth(monthKey)
    }

    private val monthDailyTotalsFlow = selectedMonthKeyFlow.flatMapLatest { monthKey ->
        repository.observeDailyTotalsByMonth(monthKey)
    }

    val historyUiState: StateFlow<HistoryUiState> = combine(
        selectedMonthKeyFlow,
        selectedDateFilterFlow,
        monthTotalFlow,
        monthDailyTotalsFlow,
        monthExpensesFlow
    ) { monthKey, dateFilter, monthTotal, dailyTotals, monthExpenses ->
        val dailyTotalMap = dailyTotals.associate { it.dateKey to it.total }

        val groups = if (dateFilter != null) {
            val dateExpenses = monthExpenses.filter { it.dateKey == dateFilter }
            listOf(
                DayExpenseGroup(
                    dateKey = dateFilter,
                    dayTotal = dailyTotalMap[dateFilter] ?: 0.0,
                    expenses = dateExpenses
                )
            )
        } else {
            monthExpenses
                .groupBy { it.dateKey }
                .entries
                .sortedByDescending { it.key }
                .map { (dateKey, items) ->
                    DayExpenseGroup(
                        dateKey = dateKey,
                        dayTotal = dailyTotalMap[dateKey] ?: 0.0,
                        expenses = items
                    )
                }
        }

        HistoryUiState(
            selectedMonthKey = monthKey,
            selectedDateFilter = dateFilter,
            monthTotal = monthTotal,
            dayGroups = groups
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState()
        )

    fun refreshToday() {
        val currentToday = Formatters.todayDateKey()
        if (todayDateKeyFlow.value != currentToday) {
            todayDateKeyFlow.value = currentToday
        }
    }

    fun shiftHistoryMonth(deltaMonths: Int) {
        selectedDateFilterFlow.value = null
        selectedMonthKeyFlow.value = Formatters.shiftMonthKey(selectedMonthKeyFlow.value, deltaMonths)
    }

    fun selectHistoryDate(dateKey: String) {
        selectedMonthKeyFlow.value = Formatters.monthKeyFromDateKey(dateKey)
        selectedDateFilterFlow.value = dateKey
    }

    fun clearHistoryDateFilter() {
        selectedDateFilterFlow.value = null
    }

    suspend fun getExpenseById(id: Long): ExpenseEntity? {
        return repository.getById(id)
    }

    fun saveExpense(
        expenseId: Long?,
        amount: Double,
        note: String,
        dateKey: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val cleanNote = note.trim()
            val monthKey = Formatters.monthKeyFromDateKey(dateKey)
            val existing = if (expenseId != null && expenseId > 0L) {
                repository.getById(expenseId)
            } else {
                null
            }

            if (existing != null) {
                val updatedTimestamp = if (existing.dateKey == dateKey) {
                    existing.timestampMillis
                } else {
                    Formatters.buildTimestampForDate(dateKey, existing.timestampMillis)
                }
                repository.update(
                    existing.copy(
                        amount = amount,
                        note = cleanNote,
                        dateKey = dateKey,
                        monthKey = monthKey,
                        timestampMillis = updatedTimestamp
                    )
                )
            } else {
                val timestamp = if (dateKey == Formatters.todayDateKey()) {
                    System.currentTimeMillis()
                } else {
                    Formatters.buildTimestampForDate(dateKey)
                }
                repository.insert(
                    ExpenseEntity(
                        amount = amount,
                        note = cleanNote,
                        dateKey = dateKey,
                        monthKey = monthKey,
                        timestampMillis = timestamp
                    )
                )
            }
            onDone()
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.delete(expense)
        }
    }

    fun restoreExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.insert(expense)
        }
    }

    class Factory(private val repository: ExpenseRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
                return ExpenseViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
