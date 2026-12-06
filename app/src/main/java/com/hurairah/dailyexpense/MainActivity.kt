package com.hurairah.dailyexpense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hurairah.dailyexpense.ui.ExpenseViewModel
import com.hurairah.dailyexpense.ui.screens.AddEditExpenseScreen
import com.hurairah.dailyexpense.ui.screens.HistoryScreen
import com.hurairah.dailyexpense.ui.screens.HomeScreen
import com.hurairah.dailyexpense.ui.theme.BlueContainer
import com.hurairah.dailyexpense.ui.theme.BluePrimary
import com.hurairah.dailyexpense.ui.theme.DailyExpenseTheme
import com.hurairah.dailyexpense.ui.theme.PureWhite
import com.hurairah.dailyexpense.ui.theme.TextSecondary

private object Routes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val ADD_EDIT = "add_edit?expenseId={expenseId}"

    fun addRoute(): String = "add_edit?expenseId=-1"
    fun editRoute(expenseId: Long): String = "add_edit?expenseId=$expenseId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as DailyExpenseApplication
        val factory = ExpenseViewModel.Factory(app.repository)

        setContent {
            DailyExpenseTheme {
                DailyExpenseApp(viewModelFactory = factory)
            }
        }
    }
}

@Composable
private fun DailyExpenseApp(
    viewModelFactory: ExpenseViewModel.Factory
) {
    val viewModel: ExpenseViewModel = viewModel(factory = viewModelFactory)
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshToday()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val homeState by viewModel.homeUiState.collectAsStateWithLifecycle()
    val historyState by viewModel.historyUiState.collectAsStateWithLifecycle()

    val showBottomBar = currentRoute == Routes.HOME || currentRoute == Routes.HISTORY

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = PureWhite,
                    tonalElevation = 4.dp
                ) {
                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Today,
                                contentDescription = "Today"
                            )
                        },
                        label = {
                            Text(
                                text = "Today",
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BluePrimary,
                            selectedTextColor = BluePrimary,
                            indicatorColor = BlueContainer,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.HISTORY,
                        onClick = {
                            navController.navigate(Routes.HISTORY) {
                                popUpTo(Routes.HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "History"
                            )
                        },
                        label = {
                            Text(
                                text = "History",
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BluePrimary,
                            selectedTextColor = BluePrimary,
                            indicatorColor = BlueContainer,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        uiState = homeState,
                        onAddClick = { navController.navigate(Routes.addRoute()) },
                        onEditExpense = { expense ->
                            navController.navigate(Routes.editRoute(expense.id))
                        },
                        onDeleteExpense = { expense ->
                            viewModel.deleteExpense(expense)
                        },
                        onRestoreExpense = { expense ->
                            viewModel.restoreExpense(expense)
                        }
                    )
                }

                composable(Routes.HISTORY) {
                    HistoryScreen(
                        uiState = historyState,
                        onPreviousMonth = { viewModel.shiftHistoryMonth(-1) },
                        onNextMonth = { viewModel.shiftHistoryMonth(1) },
                        onPickDate = { dateKey -> viewModel.selectHistoryDate(dateKey) },
                        onClearDateFilter = { viewModel.clearHistoryDateFilter() },
                        onEditExpense = { expense ->
                            navController.navigate(Routes.editRoute(expense.id))
                        },
                        onDeleteExpense = { expense ->
                            viewModel.deleteExpense(expense)
                        },
                        onRestoreExpense = { expense ->
                            viewModel.restoreExpense(expense)
                        }
                    )
                }

                composable(
                    route = Routes.ADD_EDIT,
                    arguments = listOf(
                        navArgument("expenseId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        }
                    )
                ) { entry ->
                    val expenseId = entry.arguments?.getLong("expenseId") ?: -1L
                    AddEditExpenseScreen(
                        expenseId = if (expenseId > 0L) expenseId else null,
                        loadExpense = { id -> viewModel.getExpenseById(id) },
                        onSave = { id, amount, note, dateKey ->
                            viewModel.saveExpense(
                                expenseId = id,
                                amount = amount,
                                note = note,
                                dateKey = dateKey,
                                onDone = { navController.popBackStack() }
                            )
                        },
                        onDelete = { expense ->
                            viewModel.deleteExpense(expense)
                            navController.popBackStack()
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
