package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BudgetEntity
import com.example.data.local.SavingsEntryEntity
import com.example.data.local.SavingsVaultEntity
import com.example.data.local.SavingsVaultWithEntries
import com.example.data.local.TransactionEntity
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.AccountingLedger
import com.example.data.repository.AvailableBalanceBreakdown
import com.example.data.repository.FinanceRepository
import com.example.data.repository.MonthlySummary
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.CurrencyCode
import com.example.model.ExpenseCategory
import com.example.model.HoldingMode
import com.example.model.IncomeCategory
import com.example.model.TransactionType
import com.example.ui.localization.DateFormatting
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MonthlyTrendPoint(
    val yearMonth: String,
    val income: Double,
    val expenses: Double
)

data class BudgetProgressItem(
    val budget: BudgetEntity,
    val spent: Double
) {
    val ratio: Float
        get() = if (budget.limitAmount > 0) (spent / budget.limitAmount).toFloat() else 0f
    val remaining: Double
        get() = budget.limitAmount - spent
}

data class JehmanUiState(
    val preferences: UserPreferences = UserPreferences(),
    val currentYearMonth: String = FinanceRepository.currentYearMonth(),
    val selectedHistoryMonth: String = FinanceRepository.currentYearMonth(),
    val selectedBudgetMonth: String = FinanceRepository.currentYearMonth(),
    val selectedLedgerMonth: String? = FinanceRepository.currentYearMonth(),
    val transactions: List<TransactionEntity> = emptyList(),
    val availableBreakdown: AvailableBalanceBreakdown = AvailableBalanceBreakdown(0.0, 0.0, 0.0, 0.0, 0.0),
    val currentMonthSummary: MonthlySummary = MonthlySummary(
        FinanceRepository.currentYearMonth(), 0.0, 0.0, 0.0, emptyMap()
    ),
    val historyMonthSummary: MonthlySummary = MonthlySummary(
        FinanceRepository.currentYearMonth(), 0.0, 0.0, 0.0, emptyMap()
    ),
    val sixMonthTrend: List<MonthlyTrendPoint> = emptyList(),
    val budgetItems: List<BudgetProgressItem> = emptyList(),
    val savingsVaults: List<SavingsVaultWithEntries> = emptyList(),
    val accountingLedger: AccountingLedger = AccountingLedger(emptyList(), 0.0, 0.0, 0.0),
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class JehmanViewModel(
    private val financeRepository: FinanceRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val currentMonth = FinanceRepository.currentYearMonth()
    private val _selectedHistoryMonth = MutableStateFlow(currentMonth)
    private val _selectedBudgetMonth = MutableStateFlow(currentMonth)
    private val _selectedLedgerMonth = MutableStateFlow<String?>(currentMonth)

    private val transactionsFlow = preferencesRepository.preferencesFlow.flatMapLatest { prefs ->
        financeRepository.observeTransactions(prefs.activeCurrency)
    }

    private val budgetsFlow = combine(
        preferencesRepository.preferencesFlow,
        _selectedBudgetMonth
    ) { prefs, month ->
        prefs.activeCurrency to month
    }.flatMapLatest { (currency, month) ->
        financeRepository.observeBudgets(currency, month)
    }

    private val vaultsFlow = preferencesRepository.preferencesFlow.flatMapLatest { prefs ->
        financeRepository.observeSavingsVaults(prefs.activeCurrency)
    }

    val uiState: StateFlow<JehmanUiState> = combine(
        preferencesRepository.preferencesFlow,
        transactionsFlow,
        budgetsFlow,
        vaultsFlow,
        combine(_selectedHistoryMonth, _selectedBudgetMonth, _selectedLedgerMonth) { h, b, l ->
            Triple(h, b, l)
        }
    ) { prefs, transactions, budgets, vaults, months ->
        val (historyMonth, budgetMonth, ledgerMonth) = months
        val nowMonth = FinanceRepository.currentYearMonth()

        val available = FinanceRepository.computeAvailableBalance(transactions, vaults)
        val currentSummary = FinanceRepository.computeMonthlySummary(transactions, nowMonth)
        val historySummary = FinanceRepository.computeMonthlySummary(transactions, historyMonth)
        val budgetMonthSummary = FinanceRepository.computeMonthlySummary(transactions, budgetMonth)

        val trend = (-5..0).map { offset ->
            val ym = DateFormatting.shiftYearMonth(nowMonth, offset)
            val summary = FinanceRepository.computeMonthlySummary(transactions, ym)
            MonthlyTrendPoint(
                yearMonth = ym,
                income = summary.totalIncome,
                expenses = summary.totalExpenses
            )
        }

        val budgetProgress = budgets
            .sortedBy { it.category.ordinal }
            .map { budget ->
                BudgetProgressItem(
                    budget = budget,
                    spent = budgetMonthSummary.expensesByCategory[budget.category] ?: 0.0
                )
            }

        val ledger = FinanceRepository.computeAccountingLedger(transactions, ledgerMonth)

        JehmanUiState(
            preferences = prefs,
            currentYearMonth = nowMonth,
            selectedHistoryMonth = historyMonth,
            selectedBudgetMonth = budgetMonth,
            selectedLedgerMonth = ledgerMonth,
            transactions = transactions,
            availableBreakdown = available,
            currentMonthSummary = currentSummary,
            historyMonthSummary = historySummary,
            sixMonthTrend = trend,
            budgetItems = budgetProgress,
            savingsVaults = vaults,
            accountingLedger = ledger,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = JehmanUiState()
    )

    // Preferences
    fun setCurrency(currency: CurrencyCode) {
        viewModelScope.launch { preferencesRepository.setActiveCurrency(currency) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.setLanguage(language) }
    }

    // Month Selection
    fun shiftHistoryMonth(delta: Int) {
        _selectedHistoryMonth.value = DateFormatting.shiftYearMonth(_selectedHistoryMonth.value, delta)
    }

    fun setHistoryMonth(yearMonth: String) {
        _selectedHistoryMonth.value = yearMonth
    }

    fun shiftBudgetMonth(delta: Int) {
        _selectedBudgetMonth.value = DateFormatting.shiftYearMonth(_selectedBudgetMonth.value, delta)
    }

    fun setLedgerMonth(yearMonth: String?) {
        _selectedLedgerMonth.value = yearMonth
    }

    fun shiftLedgerMonth(delta: Int) {
        val current = _selectedLedgerMonth.value ?: FinanceRepository.currentYearMonth()
        _selectedLedgerMonth.value = DateFormatting.shiftYearMonth(current, delta)
    }

    // Transactions CRUD
    fun saveTransaction(
        existingId: Long = 0L,
        type: TransactionType,
        amount: Double,
        incomeCategory: IncomeCategory?,
        expenseCategory: ExpenseCategory?,
        holdingMode: HoldingMode,
        description: String,
        timestampMillis: Long
    ) {
        val currency = uiState.value.preferences.activeCurrency
        val entity = TransactionEntity(
            id = existingId,
            type = type,
            amount = amount,
            currency = currency,
            incomeCategory = if (type == TransactionType.INCOME) incomeCategory ?: IncomeCategory.SALARY else null,
            expenseCategory = if (type == TransactionType.EXPENSE) expenseCategory ?: ExpenseCategory.GROCERIES else null,
            holdingMode = holdingMode,
            description = description.trim(),
            timestampMillis = timestampMillis,
            yearMonth = FinanceRepository.yearMonthFromMillis(timestampMillis)
        )
        viewModelScope.launch {
            if (existingId == 0L) {
                financeRepository.saveTransaction(entity)
            } else {
                financeRepository.updateTransaction(entity)
            }
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            financeRepository.deleteTransaction(transaction)
        }
    }

    // Budgets CRUD
    fun saveBudget(
        existingId: Long = 0L,
        category: ExpenseCategory,
        limitAmount: Double
    ) {
        val state = uiState.value
        val existingForCategory = state.budgetItems.firstOrNull { it.budget.category == category }?.budget
        val targetId = if (existingId != 0L) existingId else existingForCategory?.id ?: 0L
        val entity = BudgetEntity(
            id = targetId,
            category = category,
            currency = state.preferences.activeCurrency,
            limitAmount = limitAmount,
            yearMonth = state.selectedBudgetMonth
        )
        viewModelScope.launch {
            financeRepository.saveBudget(entity)
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            financeRepository.deleteBudget(budget)
        }
    }

    // Savings CRUD
    fun createOrUpdateVault(
        existingVault: SavingsVaultEntity? = null,
        name: String,
        targetAmount: Double,
        includeInAvailable: Boolean
    ) {
        val currency = uiState.value.preferences.activeCurrency
        viewModelScope.launch {
            if (existingVault == null) {
                financeRepository.createSavingsVault(
                    SavingsVaultEntity(
                        name = name.trim(),
                        currency = currency,
                        targetAmount = targetAmount,
                        includeInAvailableBalance = includeInAvailable
                    )
                )
            } else {
                financeRepository.updateSavingsVault(
                    existingVault.copy(
                        name = name.trim(),
                        targetAmount = targetAmount,
                        includeInAvailableBalance = includeInAvailable
                    )
                )
            }
        }
    }

    fun toggleVaultIntegration(vaultId: Long, include: Boolean) {
        viewModelScope.launch {
            financeRepository.setVaultIncludeInAvailable(vaultId, include)
        }
    }

    fun deleteVault(vault: SavingsVaultEntity) {
        viewModelScope.launch {
            financeRepository.deleteSavingsVault(vault)
        }
    }

    fun addSavingsMovement(
        vaultId: Long,
        amount: Double,
        isDeposit: Boolean,
        note: String
    ) {
        val now = System.currentTimeMillis()
        val signed = if (isDeposit) amount else -amount
        viewModelScope.launch {
            financeRepository.addSavingsEntry(
                SavingsEntryEntity(
                    vaultId = vaultId,
                    amount = signed,
                    note = note.trim(),
                    timestampMillis = now,
                    yearMonth = FinanceRepository.yearMonthFromMillis(now)
                )
            )
        }
    }

    fun deleteSavingsEntry(entry: SavingsEntryEntity) {
        viewModelScope.launch {
            financeRepository.deleteSavingsEntry(entry)
        }
    }

    class Factory(
        private val financeRepository: FinanceRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return JehmanViewModel(financeRepository, preferencesRepository) as T
        }
    }
}
