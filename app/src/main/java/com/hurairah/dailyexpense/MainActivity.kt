package com.hurairah.dailyexpense

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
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
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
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

private const val SCREEN_TRANSITION_MS = 350
private const val ADD_SCREEN_ENTER_MS = 280
private const val ADD_SCREEN_EXIT_MS = 260
private const val ABOUT_TRANSITION_MS = 300

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        enableHighRefreshRate()

        val app = application as DailyExpenseApplication
        val factory = ExpenseViewModel.Factory(app.repository)

        setContent {
            DailyExpenseTheme {
                DailyExpenseApp(viewModelFactory = factory)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun enableHighRefreshRate() {
        val currentDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            windowManager.defaultDisplay
        } ?: return

        val highestMode = currentDisplay.supportedModes.maxByOrNull { it.refreshRate } ?: return
        val params = window.attributes
        if (params.preferredDisplayModeId != highestMode.modeId) {
            params.preferredDisplayModeId = highestMode.modeId
            window.attributes = params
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

    val showBottomBar = currentRoute == Routes.HOME || currentRoute == Routes.HISTORY

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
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
                enterTransition = {
                    fadeIn(tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(
                            animationSpec = tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing),
                            initialOffsetX = { it / 16 }
                        ) +
                        scaleIn(
                            animationSpec = tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing),
                            initialScale = 0.96f
                        )
                },
                exitTransition = {
                    fadeOut(tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing)) +
                        slideOutHorizontally(
                            animationSpec = tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing),
                            targetOffsetX = { -it / 16 }
                        ) +
                        scaleOut(
                            animationSpec = tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing),
                            targetScale = 0.96f
                        )
                },
                popEnterTransition = {
                    fadeIn(tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(
                            animationSpec = tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing),
                            initialOffsetX = { -it / 16 }
                        ) +
                        scaleIn(
                            animationSpec = tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing),
                            initialScale = 0.96f
                        )
                },
                popExitTransition = {
                    fadeOut(tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing)) +
                        slideOutHorizontally(
                            animationSpec = tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing),
                            targetOffsetX = { it / 16 }
                        ) +
                        scaleOut(
                            animationSpec = tween(SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing),
                            targetScale = 0.96f
                        )
                }
            ) {
                composable(Routes.HOME) {
                    val homeState by viewModel.homeUiState.collectAsStateWithLifecycle()
                    HomeScreen(
                        uiState = homeState,
                        onAddClick = {
                            navController.navigate(Routes.addRoute()) {
                                launchSingleTop = true
                            }
                        },
                        onAboutClick = {
                            navController.navigate(Routes.ABOUT) {
                                launchSingleTop = true
                            }
                        },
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

                // Lazy-loaded only when user opens History tab
                composable(Routes.HISTORY) {
                    val historyState by viewModel.historyUiState.collectAsStateWithLifecycle()
                    HistoryScreen(
                        uiState = historyState,
                        onPreviousMonth = { viewModel.shiftHistoryMonth(-1) },
                        onNextMonth = { viewModel.shiftHistoryMonth(1) },
                        onPickDate = { dateKey -> viewModel.selectHistoryDate(dateKey) },
                        onClearDateFilter = { viewModel.clearHistoryDateFilter() },
                        onLoadMore = { viewModel.loadMoreHistory() },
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

                // Lazy-loaded with fade + scale transition
                composable(
                    route = Routes.ABOUT,
                    enterTransition = {
                        fadeIn(tween(ABOUT_TRANSITION_MS, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                animationSpec = tween(ABOUT_TRANSITION_MS, easing = FastOutSlowInEasing),
                                initialScale = 0.94f
                            )
                    },
                    exitTransition = {
                        fadeOut(tween(ABOUT_TRANSITION_MS, easing = FastOutSlowInEasing)) +
                            scaleOut(
                                animationSpec = tween(ABOUT_TRANSITION_MS, easing = FastOutSlowInEasing),
                                targetScale = 0.94f
                            )
                    },
                    popEnterTransition = {
                        fadeIn(tween(ABOUT_TRANSITION_MS, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                animationSpec = tween(ABOUT_TRANSITION_MS, easing = FastOutSlowInEasing),
                                initialScale = 0.94f
                            )
                    },
                    popExitTransition = {
                        fadeOut(tween(ABOUT_TRANSITION_MS, easing = FastOutSlowInEasing)) +
                            scaleOut(
                                animationSpec = tween(ABOUT_TRANSITION_MS, easing = FastOutSlowInEasing),
                                targetScale = 0.94f
                            )
                    }
                ) {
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
                    ),
                    enterTransition = {
                        slideInVertically(
                            animationSpec = tween(ADD_SCREEN_ENTER_MS, easing = FastOutSlowInEasing),
                            initialOffsetY = { it / 5 }
                        ) + fadeIn(
                            animationSpec = tween(ADD_SCREEN_ENTER_MS, easing = FastOutSlowInEasing)
                        )
                    },
                    popExitTransition = {
                        slideOutVertically(
                            animationSpec = tween(ADD_SCREEN_EXIT_MS, easing = FastOutSlowInEasing),
                            targetOffsetY = { it / 5 }
                        ) + fadeOut(
                            animationSpec = tween(ADD_SCREEN_EXIT_MS, easing = FastOutSlowInEasing)
                        )
                    }
                ) { entry ->
                    val expenseId = entry.arguments?.getLong("expenseId") ?: -1L
                    AddEditExpenseScreen(
                        expenseId = if (expenseId > 0L) expenseId else null,
                        loadExpense = { id -> viewModel.getExpenseById(id) },
                        onSave = { id, amount, note, dateKey, onSaved ->
                            viewModel.saveExpense(
                                expenseId = id,
                                amount = amount,
                                note = note,
                                dateKey = dateKey,
                                onDone = onSaved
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
