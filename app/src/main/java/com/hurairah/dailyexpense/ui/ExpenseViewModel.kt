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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val HISTORY_PAGE_SIZE = 100

@Immutable
data class HomeUiState(
    val todayDateKey: String = Formatters.todayDateKey(),
    val todayTotal: Double = 0.0,
    val todayExpenses: List<ExpenseEntity> = emptyList(),
    val recentlyAddedId: Long? = null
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
    val dayGroups: List<DayExpenseGroup> = emptyList(),
    val hasMore: Boolean = false,
    val recentlyAddedId: Long? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val todayDateKeyFlow = MutableStateFlow(Formatters.todayDateKey())
    private val selectedMonthKeyFlow = MutableStateFlow(Formatters.currentMonthKey())
    private val selectedDateFilterFlow = MutableStateFlow<String?>(null)
    private val historyLimitFlow = MutableStateFlow(HISTORY_PAGE_SIZE)
    private val recentlyAddedIdFlow = MutableStateFlow<Long?>(null)

    private val todayExpensesFlow = todayDateKeyFlow.flatMapLatest { dateKey ->
        repository.observeExpensesByDate(dateKey)
    }

    private val todayTotalFlow = todayDateKeyFlow.flatMapLatest { dateKey ->
        repository.observeTotalByDate(dateKey)
    }

    val homeUiState: StateFlow<HomeUiState> = combine(
        todayDateKeyFlow,
        todayTotalFlow,
        todayExpensesFlow,
        recentlyAddedIdFlow
    ) { dateKey, total, expenses, recentId ->
        HomeUiState(
            todayDateKey = dateKey,
            todayTotal = total,
            todayExpenses = expenses,
            recentlyAddedId = recentId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    private val monthExpensesFlow = combine(
        selectedMonthKeyFlow,
        historyLimitFlow
    ) { monthKey, limit ->
        monthKey to limit
    }.flatMapLatest { (monthKey, limit) ->
        repository.observeExpensesByMonth(monthKey, limit)
    }

    private val monthCountFlow = selectedMonthKeyFlow.flatMapLatest { monthKey ->
        repository.observeCountByMonth(monthKey)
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
        monthExpensesFlow,
        monthCountFlow,
        recentlyAddedIdFlow
    ) { values ->
        val monthKey = values[0] as String
        val dateFilter = values[1] as String?
        val monthTotal = values[2] as Double
        @Suppress("UNCHECKED_CAST")
        val dailyTotals = values[3] as List<com.hurairah.dailyexpense.data.DailyTotal>
        @Suppress("UNCHECKED_CAST")
        val monthExpenses = values[4] as List<ExpenseEntity>
        val totalMonthCount = values[5] as Int
        val recentId = values[6] as Long?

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
            dayGroups = groups,
            hasMore = dateFilter == null && monthExpenses.size < totalMonthCount,
            recentlyAddedId = recentId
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
        historyLimitFlow.value = HISTORY_PAGE_SIZE
        selectedMonthKeyFlow.value = Formatters.shiftMonthKey(selectedMonthKeyFlow.value, deltaMonths)
    }

    fun selectHistoryDate(dateKey: String) {
        selectedMonthKeyFlow.value = Formatters.monthKeyFromDateKey(dateKey)
        selectedDateFilterFlow.value = dateKey
    }

    fun clearHistoryDateFilter() {
        selectedDateFilterFlow.value = null
    }

    fun loadMoreHistory() {
        historyLimitFlow.value += HISTORY_PAGE_SIZE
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
                val newId = repository.insert(
                    ExpenseEntity(
                        amount = amount,
                        note = cleanNote,
                        dateKey = dateKey,
                        monthKey = monthKey,
                        timestampMillis = timestamp
                    )
                )
                triggerNewItemHighlight(newId)
            }
            onDone()
        }
    }

    private fun triggerNewItemHighlight(newId: Long) {
        recentlyAddedIdFlow.value = newId
        viewModelScope.launch {
            delay(1_400L)
            if (recentlyAddedIdFlow.value == newId) {
                recentlyAddedIdFlow.value = null
            }
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.delete(expense)
        }
    }

    fun restoreExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            val restoredId = repository.insert(expense)
            triggerNewItemHighlight(restoredId)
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
