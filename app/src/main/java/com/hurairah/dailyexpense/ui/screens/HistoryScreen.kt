package com.hurairah.dailyexpense.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hurairah.dailyexpense.R
import com.hurairah.dailyexpense.data.ExpenseEntity
import com.hurairah.dailyexpense.ui.HistoryUiState
import com.hurairah.dailyexpense.ui.components.AnimatedEmptyState
import com.hurairah.dailyexpense.ui.components.AnimatedPkrTotalText
import com.hurairah.dailyexpense.ui.components.AnimatedUndoSnackbarHost
import com.hurairah.dailyexpense.ui.components.DeleteExpenseDialog
import com.hurairah.dailyexpense.ui.components.ExpenseItemCard
import com.hurairah.dailyexpense.ui.components.pressScale
import com.hurairah.dailyexpense.ui.components.showFiveSecondUndoSnackbar
import com.hurairah.dailyexpense.ui.theme.PoppinsFontFamily
import com.hurairah.dailyexpense.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    uiState: HistoryUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPickDate: (String) -> Unit,
    onClearDateFilter: () -> Unit,
    onLoadMore: () -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onRestoreExpense: (ExpenseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var showDatePicker by remember { mutableStateOf(false) }
    var expensePendingDelete by remember { mutableStateOf<ExpenseEntity?>(null) }

    val scrollFraction by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / 180f).coerceIn(0f, 1f)
            }
        }
    }
    val titleScale by animateFloatAsState(
        targetValue = 1f - 0.10f * scrollFraction,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "historyTitleScale"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = 1f - 0.25f * scrollFraction,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "historyTitleAlpha"
    )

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
    val loadMoreInteraction = remember { MutableInteractionSource() }

    val handleRequestDelete = remember {
        { expense: ExpenseEntity ->
            expensePendingDelete = expense
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { AnimatedUndoSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Expense History",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.graphicsLayer {
                                scaleX = titleScale
                                scaleY = titleScale
                                alpha = titleAlpha
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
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

            // Monthly total summary card (#F5F5F5 light / #1A1A1A dark)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = formattedMonthLabel,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = onNextMonth) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_right),
                                contentDescription = "Next month",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Month Total",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AnimatedPkrTotalText(
                        targetAmount = uiState.monthTotal,
                        color = MaterialTheme.colorScheme.onSurface,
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
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_today),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formattedFilterDate ?: "Pick Any Date",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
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
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Show full month",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "All Days",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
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
                    AnimatedEmptyState(
                        iconRes = R.drawable.ic_history,
                        subtitle = if (formattedFilterDate != null) {
                            "No expenses on $formattedFilterDate · Day Total: Rs 0"
                        } else {
                            "No expenses in $formattedMonthLabel."
                        }
                    )
                }
            } else {
                var runningItemIndex = 0
                LazyColumn(
                    state = listState,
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
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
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
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = dayTotalText,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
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
                                isHighlighted = expense.id == uiState.recentlyAddedId,
                                isPendingDelete = expensePendingDelete?.id == expense.id,
                                onClick = onEditExpense,
                                onRequestDelete = handleRequestDelete,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                                    placementSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                                    fadeOutSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                                )
                            )
                        }
                    }

                    if (uiState.hasMore) {
                        item(
                            key = "load_more",
                            contentType = "load_more"
                        ) {
                            OutlinedButton(
                                onClick = onLoadMore,
                                interactionSource = loadMoreInteraction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .height(48.dp)
                                    .pressScale(loadMoreInteraction),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = "Load More",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(
                        text = "Cancel",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                expensePendingDelete = null
                onDeleteExpense(target)
                showFiveSecondUndoSnackbar(
                    scope = scope,
                    snackbarHostState = snackbarHostState,
                    onUndo = { onRestoreExpense(target) }
                )
            },
            onDismiss = { expensePendingDelete = null }
        )
    }
}
