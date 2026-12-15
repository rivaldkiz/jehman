package com.example.data.repository

import com.example.data.local.BudgetDao
import com.example.data.local.BudgetEntity
import com.example.data.local.SavingsDao
import com.example.data.local.SavingsEntryEntity
import com.example.data.local.SavingsVaultEntity
import com.example.data.local.SavingsVaultWithEntries
import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import com.example.model.CurrencyCode
import com.example.model.ExpenseCategory
import com.example.model.HoldingMode
import com.example.model.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.Locale

data class AvailableBalanceBreakdown(
    val electronicBalance: Double,
    val cashBalance: Double,
    val integratedSavings: Double,
    val isolatedSavings: Double,
    val totalAvailable: Double
)

data class MonthlySummary(
    val yearMonth: String,
    val totalIncome: Double,
    val totalExpenses: Double,
    val netBalance: Double,
    val expensesByCategory: Map<ExpenseCategory, Double>
)

data class LedgerEntry(
    val transaction: TransactionEntity,
    val debit: Double,
    val credit: Double,
    val runningBalance: Double
)

data class AccountingLedger(
    val entries: List<LedgerEntry>,
    val totalDebit: Double,
    val totalCredit: Double,
    val netBalance: Double
)

class FinanceRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val savingsDao: SavingsDao
) {
    fun observeTransactions(currency: CurrencyCode): Flow<List<TransactionEntity>> =
        transactionDao.observeTransactionsByCurrency(currency)

    fun observeAllTransactions(): Flow<List<TransactionEntity>> =
        transactionDao.observeAllTransactions()

    fun observeBudgets(currency: CurrencyCode, yearMonth: String): Flow<List<BudgetEntity>> =
        budgetDao.observeBudgetsForMonth(currency, yearMonth)

    fun observeAllBudgets(currency: CurrencyCode): Flow<List<BudgetEntity>> =
        budgetDao.observeAllBudgetsByCurrency(currency)

    fun observeSavingsVaults(currency: CurrencyCode): Flow<List<SavingsVaultWithEntries>> =
        savingsDao.observeVaultsWithEntries(currency)

    fun observeAllSavingsVaults(): Flow<List<SavingsVaultWithEntries>> =
        savingsDao.observeAllVaultsWithEntries()

    suspend fun saveTransaction(transaction: TransactionEntity): Long =
        transactionDao.insert(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) =
        transactionDao.update(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) =
        transactionDao.delete(transaction)

    suspend fun saveBudget(budget: BudgetEntity): Long =
        budgetDao.upsert(budget)

    suspend fun deleteBudget(budget: BudgetEntity) =
        budgetDao.delete(budget)

    suspend fun createSavingsVault(vault: SavingsVaultEntity): Long =
        savingsDao.insertVault(vault)

    suspend fun updateSavingsVault(vault: SavingsVaultEntity) =
        savingsDao.updateVault(vault)

    suspend fun deleteSavingsVault(vault: SavingsVaultEntity) =
        savingsDao.deleteVault(vault)

    suspend fun setVaultIncludeInAvailable(vaultId: Long, include: Boolean) =
        savingsDao.setIncludeInAvailable(vaultId, include)

    suspend fun addSavingsEntry(entry: SavingsEntryEntity): Long =
        savingsDao.insertEntry(entry)

    suspend fun deleteSavingsEntry(entry: SavingsEntryEntity) =
        savingsDao.deleteEntry(entry)

    companion object {
        fun yearMonthFromMillis(millis: Long): String {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1
            return String.format(Locale.US, "%04d-%02d", year, month)
        }

        fun currentYearMonth(): String = yearMonthFromMillis(System.currentTimeMillis())

        fun computeAvailableBalance(
            transactions: List<TransactionEntity>,
            vaults: List<SavingsVaultWithEntries>
        ): AvailableBalanceBreakdown {
            var electronic = 0.0
            var cash = 0.0

            transactions.forEach { tx ->
                val signed = if (tx.type == TransactionType.INCOME) tx.amount else -tx.amount
                when (tx.holdingMode) {
                    HoldingMode.ELECTRONIC -> electronic += signed
                    HoldingMode.CASH -> cash += signed
                }
            }

            var integratedSavings = 0.0
            var isolatedSavings = 0.0
            vaults.forEach { vaultWithEntries ->
                val balance = vaultWithEntries.currentAmount
                if (vaultWithEntries.vault.includeInAvailableBalance) {
                    integratedSavings += balance
                } else {
                    isolatedSavings += balance
                }
            }

            val totalAvailable = electronic + cash + integratedSavings
            return AvailableBalanceBreakdown(
                electronicBalance = electronic,
                cashBalance = cash,
                integratedSavings = integratedSavings,
                isolatedSavings = isolatedSavings,
                totalAvailable = totalAvailable
            )
        }

        fun computeMonthlySummary(
            transactions: List<TransactionEntity>,
            yearMonth: String
        ): MonthlySummary {
            val monthTx = transactions.filter { it.yearMonth == yearMonth }
            val income = monthTx
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
            val expenses = monthTx
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }

            val byCategory = mutableMapOf<ExpenseCategory, Double>()
            monthTx
                .filter { it.type == TransactionType.EXPENSE }
                .forEach { tx ->
                    val cat = tx.expenseCategory ?: ExpenseCategory.ADJUSTMENT
                    byCategory[cat] = (byCategory[cat] ?: 0.0) + tx.amount
                }

            return MonthlySummary(
                yearMonth = yearMonth,
                totalIncome = income,
                totalExpenses = expenses,
                netBalance = income - expenses,
                expensesByCategory = byCategory
            )
        }

        fun computeAccountingLedger(
            transactions: List<TransactionEntity>,
            yearMonthFilter: String? = null
        ): AccountingLedger {
            val filtered = if (yearMonthFilter.isNullOrBlank()) {
                transactions
            } else {
                transactions.filter { it.yearMonth == yearMonthFilter }
            }.sortedWith(compareBy<TransactionEntity> { it.timestampMillis }.thenBy { it.id })

            var running = 0.0
            var totalDebit = 0.0
            var totalCredit = 0.0
            val ledgerEntries = filtered.map { tx ->
                val debit = if (tx.type == TransactionType.EXPENSE) tx.amount else 0.0
                val credit = if (tx.type == TransactionType.INCOME) tx.amount else 0.0
                totalDebit += debit
                totalCredit += credit
                running += (credit - debit)
                LedgerEntry(
                    transaction = tx,
                    debit = debit,
                    credit = credit,
                    runningBalance = running
                )
            }

            return AccountingLedger(
                entries = ledgerEntries,
                totalDebit = totalDebit,
                totalCredit = totalCredit,
                netBalance = totalCredit - totalDebit
            )
        }
    }
}
