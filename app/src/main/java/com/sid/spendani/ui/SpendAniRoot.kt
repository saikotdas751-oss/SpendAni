package com.sid.spendani.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sid.spendani.FirebaseServices
import com.sid.spendani.R
import com.sid.spendani.data.AuthState
import com.sid.spendani.ui.auth.AuthScreen
import com.sid.spendani.ui.auth.AuthViewModel
import com.sid.spendani.ui.auth.ConfigMissingScreen
import com.sid.spendani.ui.budget.BudgetScreen
import com.sid.spendani.ui.budget.BudgetViewModel
import com.sid.spendani.ui.components.LoadingState
import com.sid.spendani.ui.components.NeonBackground
import com.sid.spendani.ui.dashboard.DashboardScreen
import com.sid.spendani.ui.settings.SettingsScreen
import com.sid.spendani.ui.theme.NeonColors
import com.sid.spendani.ui.transactions.TransactionEditScreen
import com.sid.spendani.ui.transactions.TransactionsScreen
import com.sid.spendani.ui.transactions.TransactionsViewModel

private object Routes {
    const val DASHBOARD = "dashboard"
    const val HISTORY = "history"
    const val BUDGET = "budget"
    const val SETTINGS = "settings"
    const val TRANSACTION = "transaction?id={id}"
    fun transaction(id: String? = null) = if (id == null) "transaction" else "transaction?id=$id"
}

private data class TabItem(val route: String, val labelRes: Int, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Routes.DASHBOARD, R.string.nav_home, Icons.Filled.Home),
    TabItem(Routes.HISTORY, R.string.nav_history, Icons.Filled.History),
    TabItem(Routes.BUDGET, R.string.nav_budget, Icons.Filled.AccountBalanceWallet),
    TabItem(Routes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings),
)

@Composable
fun SpendAniRoot(services: FirebaseServices?) {
    if (services == null) {
        ConfigMissingScreen()
        return
    }
    val factory = remember(services) { AppViewModelFactory(services) }
    val authVm: AuthViewModel = viewModel(factory = factory)
    val authState by authVm.authState.collectAsStateWithLifecycle()

    val key = when (authState) {
        AuthState.Loading -> 0
        AuthState.SignedOut -> 1
        is AuthState.SignedIn -> 2
    }
    Crossfade(targetState = key, label = "auth") { target ->
        when (target) {
            0 -> NeonBackground { LoadingState() }
            1 -> AuthScreen(authVm)
            else -> MainScaffold(
                factory = factory,
                email = (authState as? AuthState.SignedIn)?.email,
                onSignOut = authVm::signOut,
            )
        }
    }
}

@Composable
private fun MainScaffold(factory: AppViewModelFactory, email: String?, onSignOut: () -> Unit) {
    val txVm: TransactionsViewModel = viewModel(factory = factory)
    val budgetVm: BudgetViewModel = viewModel(factory = factory)
    val txState by txVm.state.collectAsStateWithLifecycle()
    val budgetState by budgetVm.state.collectAsStateWithLifecycle()
    val budgetSaveFailed by budgetVm.saveFailed.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }
    val saveErrorMessage = stringResource(R.string.error_save)
    LaunchedEffect(txState.writeError) {
        if (txState.writeError) {
            snackbarHostState.showSnackbar(saveErrorMessage)
            txVm.consumeWriteError()
        }
    }
    LaunchedEffect(budgetSaveFailed) {
        if (budgetSaveFailed) {
            snackbarHostState.showSnackbar(saveErrorMessage)
            budgetVm.consumeSaveFailed()
        }
    }

    fun openTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showChrome = currentRoute in tabs.map { it.route }
    val showFab = currentRoute == Routes.DASHBOARD || currentRoute == Routes.HISTORY

    NeonBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome) {
                    NavigationBar(containerColor = NeonColors.Surface) {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = { openTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = null) },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonColors.Green,
                                    selectedTextColor = NeonColors.Green,
                                    indicatorColor = Color(0xFF2E1B4D),
                                    unselectedIconColor = NeonColors.TextMuted,
                                    unselectedTextColor = NeonColors.TextMuted,
                                ),
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showFab) {
                    FloatingActionButton(
                        onClick = { navController.navigate(Routes.transaction()) },
                        containerColor = NeonColors.Green,
                        contentColor = Color(0xFF00210F),
                    ) { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add)) }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.DASHBOARD,
                modifier = Modifier.padding(innerPadding),
                enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 12 } },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) },
            ) {
                composable(Routes.DASHBOARD) {
                    DashboardScreen(
                        state = txState,
                        budget = budgetState,
                        onOpenTransaction = { navController.navigate(Routes.transaction(it)) },
                        onSeeAll = { openTab(Routes.HISTORY) },
                        onOpenBudget = { openTab(Routes.BUDGET) },
                        onRetry = txVm::load,
                    )
                }
                composable(Routes.HISTORY) {
                    TransactionsScreen(
                        state = txState,
                        onQuery = txVm::setQuery,
                        onType = txVm::setType,
                        onCategory = txVm::setCategory,
                        onClearFilters = txVm::clearFilters,
                        onOpen = { navController.navigate(Routes.transaction(it)) },
                        onRetry = txVm::load,
                    )
                }
                composable(Routes.BUDGET) {
                    BudgetScreen(
                        state = budgetState,
                        onSetTotal = budgetVm::setTotal,
                        onSetCategoryLimit = budgetVm::setCategoryLimit,
                        onRetry = budgetVm::retry,
                    )
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen(email = email, onSignOut = onSignOut)
                }
                composable(
                    route = Routes.TRANSACTION,
                    arguments = listOf(navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }),
                ) { entry ->
                    TransactionEditScreen(
                        id = entry.arguments?.getString("id"),
                        state = txState,
                        onSave = txVm::save,
                        onDelete = txVm::delete,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
