package com.hurairah.dailyexpense.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hurairah.dailyexpense.R
import com.hurairah.dailyexpense.data.ExpenseEntity
import com.hurairah.dailyexpense.ui.HomeUiState
import com.hurairah.dailyexpense.ui.components.AnimatedPkrTotalText
import com.hurairah.dailyexpense.ui.components.DeleteExpenseDialog
import com.hurairah.dailyexpense.ui.components.ExpenseItemCard
import com.hurairah.dailyexpense.ui.theme.MainBlack
import com.hurairah.dailyexpense.ui.theme.MutedGrey
import com.hurairah.dailyexpense.ui.theme.PoppinsFontFamily
import com.hurairah.dailyexpense.ui.theme.PureWhite
import com.hurairah.dailyexpense.ui.theme.SoftCardGrey
import com.hurairah.dailyexpense.ui.theme.SubtleBorderGrey
import com.hurairah.dailyexpense.util.Formatters
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onAddClick: () -> Unit,
    onAboutClick: () -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onRestoreExpense: (ExpenseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var expensePendingDelete by remember { mutableStateOf<ExpenseEntity?>(null) }

    val formattedTodayDate = remember(uiState.todayDateKey) {
        Formatters.formatFullDate(uiState.todayDateKey)
    }
    val hasExpenses by remember(uiState.todayExpenses) {
        derivedStateOf { uiState.todayExpenses.isNotEmpty() }
    }
    val expenseCountLabel by remember(uiState.todayExpenses) {
        derivedStateOf {
            when (val count = uiState.todayExpenses.size) {
                0 -> "No expenses recorded today"
                1 -> "1 expense today"
                else -> "$count expenses today"
            }
        }
    }

    val fabInteractionSource = remember { MutableInteractionSource() }
    val isFabPressed by fabInteractionSource.collectIsPressedAsState()
    val fabScale by animateFloatAsState(
        targetValue = if (isFabPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "fabSpringScale"
    )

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
                            text = "Daily Expense",
                            style = MaterialTheme.typography.titleLarge,
                            color = MainBlack
                        )
                    },
                    actions = {
                        IconButton(onClick = onAboutClick) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "About",
                                tint = MainBlack
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
                )
                HorizontalDivider(thickness = 1.dp, color = SubtleBorderGrey)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                interactionSource = fabInteractionSource,
                modifier = Modifier
                    .size(66.dp)
                    .graphicsLayer {
                        scaleX = fabScale
                        scaleY = fabScale
                    },
                shape = CircleShape,
                containerColor = MainBlack,
                contentColor = PureWhite,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add expense",
                    modifier = Modifier.size(32.dp)
                )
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

            // Light grey summary card with black total text (no big black area)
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
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Spending",
                            color = MutedGrey,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = formattedTodayDate,
                            color = MutedGrey,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    AnimatedPkrTotalText(
                        targetAmount = uiState.todayTotal,
                        color = MainBlack,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 36.sp,
                            lineHeight = 42.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    HorizontalDivider(
                        modifier = Modifier.width(36.dp),
                        thickness = 2.dp,
                        color = MainBlack
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = expenseCountLabel,
                        color = MutedGrey,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Expenses",
                    style = MaterialTheme.typography.titleLarge,
                    color = MainBlack
                )
                if (hasExpenses) {
                    Text(
                        text = "Tap edit · Swipe delete",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGrey
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!hasExpenses) {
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
                                .size(68.dp)
                                .background(SoftCardGrey, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_receipt),
                                contentDescription = null,
                                tint = MainBlack,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = "No expenses today",
                            style = MaterialTheme.typography.titleMedium,
                            color = MainBlack
                        )
                        Text(
                            text = "Tap the + button to add your first expense.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedGrey,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    itemsIndexed(
                        items = uiState.todayExpenses,
                        key = { _, item -> item.id },
                        contentType = { _, _ -> "expense" }
                    ) { index, expense ->
                        ExpenseItemCard(
                            expense = expense,
                            index = index,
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

            Text(
                text = "Developed by Abu Hurairah",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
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
