package com.hurairah.dailyexpense.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hurairah.dailyexpense.R
import com.hurairah.dailyexpense.data.ExpenseEntity
import com.hurairah.dailyexpense.ui.HistoryUiState
import com.hurairah.dailyexpense.ui.components.AnimatedPkrTotalText
import com.hurairah.dailyexpense.ui.components.DeleteExpenseDialog
import com.hurairah.dailyexpense.ui.components.ExpenseItemCard
import com.hurairah.dailyexpense.ui.components.pressScale
import com.hurairah.dailyexpense.ui.theme.MainBlack
import com.hurairah.dailyexpense.ui.theme.MutedGrey
import com.hurairah.dailyexpense.ui.theme.PoppinsFontFamily
import com.hurairah.dailyexpense.ui.theme.PureWhite
import com.hurairah.dailyexpense.ui.theme.SelectedPillGrey
import com.hurairah.dailyexpense.ui.theme.SoftCardGrey
import com.hurairah.dailyexpense.ui.theme.SubtleBorderGrey
import com.hurairah.dailyexpense.util.Formatters
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    uiState: HistoryUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPickDate: (String) -> Unit,
    onClearDateFilter: () -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onRestoreExpense: (ExpenseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDatePicker by remember { mutableStateOf(false) }
    var expensePendingDelete by remember { mutableStateOf<ExpenseEntity?>(null) }

    val formattedMonthLabel = remember(uiState.selectedMonthKey) {
        Formatters.formatMonthLabel(uiState.selectedMonthKey)
    }
    val formattedFilterDate = remember(uiState.selectedDateFilter) {
        uiState.selectedDateFilter?.let { Formatters.formatFullDate(it) }
    }
    val hasAnyExpenses by remember(uiState.dayGroups) {
        derivedStateOf { uiState.dayGroups.any { it.expenses.isNotEmpty() } }
    }

    val pickDateInteraction = remember { MutableInteractionSource() }
    val clearFilterInteraction = remember { MutableInteractionSource() }

    val triggerSwipeDelete: (ExpenseEntity) -> Unit = remember(onDeleteExpense, onRestoreExpense) {
        { expense ->
            onDeleteExpense(expense)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = "Deleted \"${expense.note.ifBlank { "Expense" }}\"",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    onRestoreExpense(expense)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = PureWhite,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Expense History",
                            style = MaterialTheme.typography.titleLarge,
                            color = MainBlack
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
                )
                HorizontalDivider(thickness = 1.dp, color = SubtleBorderGrey)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Light grey monthly total card (no big black area)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SoftCardGrey),
                border = BorderStroke(1.dp, SubtleBorderGrey),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onPreviousMonth) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_left),
                                contentDescription = "Previous month",
                                tint = MainBlack,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = formattedMonthLabel,
                            color = MainBlack,
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = onNextMonth) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_right),
                                contentDescription = "Next month",
                                tint = MainBlack,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Month Total",
                        color = MutedGrey,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AnimatedPkrTotalText(
                        targetAmount = uiState.monthTotal,
                        color = MainBlack,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 32.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pick specific date / Clear filter controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    interactionSource = pickDateInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .pressScale(pickDateInteraction),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SubtleBorderGrey),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SoftCardGrey,
                        contentColor = MainBlack
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_today),
                        contentDescription = null,
                        tint = MainBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formattedFilterDate ?: "Pick Any Date",
                        style = MaterialTheme.typography.titleSmall,
                        color = MainBlack
                    )
                }

                if (uiState.selectedDateFilter != null) {
                    OutlinedButton(
                        onClick = onClearDateFilter,
                        interactionSource = clearFilterInteraction,
                        modifier = Modifier
                            .height(48.dp)
                            .pressScale(clearFilterInteraction),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MainBlack),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SelectedPillGrey,
                            contentColor = MainBlack
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Show full month",
                            tint = MainBlack,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "All Days",
                            style = MaterialTheme.typography.titleSmall,
                            color = MainBlack
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!hasAnyExpenses) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .background(SoftCardGrey, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_history),
                                contentDescription = null,
                                tint = MainBlack,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = if (formattedFilterDate != null) {
                                "No expenses on $formattedFilterDate"
                            } else {
                                "No expenses in $formattedMonthLabel"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MainBlack,
                            textAlign = TextAlign.Center
                        )
                        if (formattedFilterDate != null) {
                            Text(
                                text = "Day Total: Rs 0",
                                style = MaterialTheme.typography.titleMedium,
                                color = MainBlack
                            )
                        } else {
                            Text(
                                text = "Use the arrows or Pick Any Date to check another date.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedGrey,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                var runningItemIndex = 0
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    uiState.dayGroups.forEach { group ->
                        item(
                            key = "header_${group.dateKey}",
                            contentType = "day_header"
                        ) {
                            val dateLabel = remember(group.dateKey) {
                                Formatters.formatDateLabel(group.dateKey)
                            }
                            val dayTotalText = remember(group.dayTotal) {
                                "Day Total: ${Formatters.formatPkr(group.dayTotal)}"
                            }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .animateItem(
                                        fadeInSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                                        placementSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                                        fadeOutSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                                    ),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = SelectedPillGrey)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dateLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MainBlack
                                    )
                                    Text(
                                        text = dayTotalText,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MainBlack
                                    )
                                }
                            }
                        }

                        val groupStartOffset = runningItemIndex
                        runningItemIndex += group.expenses.size

                        itemsIndexed(
                            items = group.expenses,
                            key = { _, item -> item.id },
                            contentType = { _, _ -> "expense" }
                        ) { localIndex, expense ->
                            ExpenseItemCard(
                                expense = expense,
                                index = groupStartOffset + localIndex,
                                onClick = onEditExpense,
                                onLongPress = { expensePendingDelete = it },
                                onSwipeDelete = triggerSwipeDelete,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                                    placementSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                                    fadeOutSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val initialDateKey = uiState.selectedDateFilter ?: Formatters.todayDateKey()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.dateKeyToPickerMillis(initialDateKey)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onPickDate(Formatters.pickerMillisToDateKey(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = "View Date",
                        fontWeight = FontWeight.SemiBold,
                        color = MainBlack
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = "Cancel", color = MutedGrey)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    expensePendingDelete?.let { target ->
        DeleteExpenseDialog(
            expense = target,
            onConfirm = {
                onDeleteExpense(target)
                expensePendingDelete = null
            },
            onDismiss = { expensePendingDelete = null }
        )
    }
}
