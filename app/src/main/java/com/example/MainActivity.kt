package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.TransactionEntity
import com.example.model.AppThemeMode
import com.example.model.TransactionType
import com.example.ui.JehmanViewModel
import com.example.ui.components.CurrencyQuickSelector
import com.example.ui.components.JehmanBrandHeader
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.TransactionEditorSheet
import com.example.ui.localization.LocalizedContent
import com.example.ui.localization.str
import com.example.ui.screens.AccountingScreen
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SavingsScreen
import com.example.ui.theme.JehmanTheme

private object JehmanRoutes {
    const val DASHBOARD = "dashboard"
    const val HISTORY = "history"
    const val BUDGETS = "budgets"
    const val SAVINGS = "savings"
    const val ACCOUNTING = "accounting"
}

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val JehmanTabs = listOf(
    NavTab(
        route = JehmanRoutes.DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    ),
    NavTab(
        route = JehmanRoutes.HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History
    ),
    NavTab(
        route = JehmanRoutes.BUDGETS,
        labelRes = R.string.nav_budgets,
        selectedIcon = Icons.Filled.PieChart,
        unselectedIcon = Icons.Outlined.PieChart
    ),
    NavTab(
        route = JehmanRoutes.SAVINGS,
        labelRes = R.string.nav_savings,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    ),
    NavTab(
        route = JehmanRoutes.ACCOUNTING,
        labelRes = R.string.nav_accounting,
        selectedIcon = Icons.Filled.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as JehmanApplication
        val factory = JehmanViewModel.Factory(
            financeRepository = app.financeRepository,
            preferencesRepository = app.preferencesRepository
        )

        setContent {
            val viewModel: JehmanViewModel = viewModel(factory = factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val darkTheme = when (uiState.preferences.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            LocalizedContent(language = uiState.preferences.language) {
                JehmanTheme(darkTheme = darkTheme) {
                    JehmanAppShell(
                        viewModel = viewModel,
                        uiState = uiState
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JehmanAppShell(
    viewModel: JehmanViewModel,
    uiState: com.example.ui.JehmanUiState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: JehmanRoutes.DASHBOARD
    val snackbarHostState = remember { SnackbarHostState() }

    var showTransactionSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    fun openNewTransaction(type: TransactionType) {
        editingTransaction = null
        sheetInitialType = type
        showTransactionSheet = true
    }

    fun openEditTransaction(tx: TransactionEntity) {
        editingTransaction = tx
        sheetInitialType = tx.type
        showTransactionSheet = true
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { JehmanBrandHeader() },
                    actions = {
                        CurrencyQuickSelector(
                            activeCurrency = uiState.preferences.activeCurrency,
                            onSelectCurrency = viewModel::setCurrency
                        )
                        Spacer(Modifier.width(4.dp))
                        IconButton(
                            onClick = { showSettingsSheet = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = str(R.string.settings)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar {
                        JehmanTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = str(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = str(tab.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (currentRoute == JehmanRoutes.DASHBOARD || currentRoute == JehmanRoutes.HISTORY) {
                    FloatingActionButton(
                        onClick = { openNewTransaction(TransactionType.EXPENSE) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_transaction")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = str(R.string.new_transaction)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        JehmanTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = str(tab.labelRes)
                                    )
                                },
                                label = { Text(str(tab.labelRes)) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = JehmanRoutes.DASHBOARD,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        composable(JehmanRoutes.DASHBOARD) {
                            DashboardScreen(
                                uiState = uiState,
                                onAddIncome = { openNewTransaction(TransactionType.INCOME) },
                                onAddExpense = { openNewTransaction(TransactionType.EXPENSE) },
                                onEditTransaction = ::openEditTransaction,
                                onSeeAllHistory = { navigateToTab(JehmanRoutes.HISTORY) }
                            )
                        }
                        composable(JehmanRoutes.HISTORY) {
                            HistoryScreen(
                                uiState = uiState,
                                onPreviousMonth = { viewModel.shiftHistoryMonth(-1) },
                                onNextMonth = { viewModel.shiftHistoryMonth(1) },
                                onEditTransaction = ::openEditTransaction
                            )
                        }
                        composable(JehmanRoutes.BUDGETS) {
                            BudgetsScreen(
                                uiState = uiState,
                                onPreviousMonth = { viewModel.shiftBudgetMonth(-1) },
                                onNextMonth = { viewModel.shiftBudgetMonth(1) },
                                onSaveBudget = viewModel::saveBudget,
                                onDeleteBudget = viewModel::deleteBudget
                            )
                        }
                        composable(JehmanRoutes.SAVINGS) {
                            SavingsScreen(
                                uiState = uiState,
                                onCreateOrUpdateVault = viewModel::createOrUpdateVault,
                                onToggleVaultIntegration = viewModel::toggleVaultIntegration,
                                onDeleteVault = viewModel::deleteVault,
                                onAddMovement = viewModel::addSavingsMovement,
                                onDeleteEntry = viewModel::deleteSavingsEntry
                            )
                        }
                        composable(JehmanRoutes.ACCOUNTING) {
                            AccountingScreen(
                                uiState = uiState,
                                snackbarHostState = snackbarHostState,
                                onSelectLedgerMonth = viewModel::setLedgerMonth,
                                onPreviousMonth = { viewModel.shiftLedgerMonth(-1) },
                                onNextMonth = { viewModel.shiftLedgerMonth(1) },
                                onEditTransaction = ::openEditTransaction
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTransactionSheet) {
        TransactionEditorSheet(
            initialType = sheetInitialType,
            existingTransaction = editingTransaction,
            currency = uiState.preferences.activeCurrency,
            onDismiss = { showTransactionSheet = false },
            onSave = viewModel::saveTransaction,
            onDelete = viewModel::deleteTransaction
        )
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            preferences = uiState.preferences,
            onSelectCurrency = viewModel::setCurrency,
            onSelectLanguage = viewModel::setLanguage,
            onSelectTheme = viewModel::setThemeMode,
            onDismiss = { showSettingsSheet = false }
        )
    }
}
