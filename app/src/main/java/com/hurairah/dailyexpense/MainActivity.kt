package com.hurairah.dailyexpense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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
import com.hurairah.dailyexpense.ui.screens.AboutScreen
import com.hurairah.dailyexpense.ui.screens.AddEditExpenseScreen
import com.hurairah.dailyexpense.ui.screens.HistoryScreen
import com.hurairah.dailyexpense.ui.screens.HomeScreen
import com.hurairah.dailyexpense.ui.theme.DailyExpenseTheme

private object Routes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val ABOUT = "about"
    const val ADD_EDIT = "add_edit?expenseId={expenseId}"

    fun addRoute(): String = "add_edit?expenseId=-1"
    fun editRoute(expenseId: Long): String = "add_edit?expenseId=$expenseId"
}

private const val NAV_ANIM_DURATION_MS = 180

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
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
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
                                painter = painterResource(id = R.drawable.ic_today),
                                contentDescription = "Today",
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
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
                                painter = painterResource(id = R.drawable.ic_history),
                                contentDescription = "History",
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = "History",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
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
                startDestination = Routes.HOME,
                enterTransition = { fadeIn(animationSpec = tween(NAV_ANIM_DURATION_MS)) },
                exitTransition = { fadeOut(animationSpec = tween(NAV_ANIM_DURATION_MS)) },
                popEnterTransition = { fadeIn(animationSpec = tween(NAV_ANIM_DURATION_MS)) },
                popExitTransition = { fadeOut(animationSpec = tween(NAV_ANIM_DURATION_MS)) }
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        uiState = homeState,
                        onAddClick = { navController.navigate(Routes.addRoute()) },
                        onAboutClick = { navController.navigate(Routes.ABOUT) },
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

                composable(Routes.ABOUT) {
                    AboutScreen(
                        onBack = { navController.popBackStack() }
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
