package com.example

import com.example.data.local.SavingsEntryEntity
import com.example.data.local.SavingsVaultEntity
import com.example.data.local.SavingsVaultWithEntries
import com.example.data.local.TransactionEntity
import com.example.data.repository.FinanceRepository
import com.example.model.AppLanguage
import com.example.model.CurrencyCode
import com.example.model.ExpenseCategory
import com.example.model.HoldingMode
import com.example.model.IncomeCategory
import com.example.model.MoneyFormatter
import com.example.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class FinanceRepositoryTest {

    @Test
    fun `available balance excludes isolated savings unless explicitly integrated`() {
        val transactions = listOf(
            TransactionEntity(
                id = 1,
                type = TransactionType.INCOME,
                amount = 1000.0,
                currency = CurrencyCode.EUR,
                incomeCategory = IncomeCategory.SALARY,
                holdingMode = HoldingMode.ELECTRONIC,
                timestampMillis = 1000L,
                yearMonth = "2026-12"
            ),
            TransactionEntity(
                id = 2,
                type = TransactionType.INCOME,
                amount = 200.0,
                currency = CurrencyCode.EUR,
                incomeCategory = IncomeCategory.BONUS,
                holdingMode = HoldingMode.CASH,
                timestampMillis = 2000L,
                yearMonth = "2026-12"
            ),
            TransactionEntity(
                id = 3,
                type = TransactionType.EXPENSE,
                amount = 150.0,
                currency = CurrencyCode.EUR,
                expenseCategory = ExpenseCategory.GROCERIES,
                holdingMode = HoldingMode.ELECTRONIC,
                timestampMillis = 3000L,
                yearMonth = "2026-12"
            )
        )

        val isolatedVault = SavingsVaultWithEntries(
            vault = SavingsVaultEntity(
                id = 1,
                name = "Emergency",
                currency = CurrencyCode.EUR,
                includeInAvailableBalance = false
            ),
            entries = listOf(
                SavingsEntryEntity(id = 1, vaultId = 1, amount = 500.0, yearMonth = "2026-12")
            )
        )

        val integratedVault = SavingsVaultWithEntries(
            vault = SavingsVaultEntity(
                id = 2,
                name = "Reserve",
                currency = CurrencyCode.EUR,
                includeInAvailableBalance = true
            ),
            entries = listOf(
                SavingsEntryEntity(id = 2, vaultId = 2, amount = 300.0, yearMonth = "2026-12")
            )
        )

        val breakdown = FinanceRepository.computeAvailableBalance(
            transactions = transactions,
            vaults = listOf(isolatedVault, integratedVault)
        )

        assertEquals(850.0, breakdown.electronicBalance, 0.001)
        assertEquals(200.0, breakdown.cashBalance, 0.001)
        assertEquals(300.0, breakdown.integratedSavings, 0.001)
        assertEquals(500.0, breakdown.isolatedSavings, 0.001)
        assertEquals(1350.0, breakdown.totalAvailable, 0.001)

        // Monthly income must NEVER include savings
        val monthly = FinanceRepository.computeMonthlySummary(transactions, "2026-12")
        assertEquals(1200.0, monthly.totalIncome, 0.001)
        assertEquals(150.0, monthly.totalExpenses, 0.001)
        assertEquals(1050.0, monthly.netBalance, 0.001)
    }

    @Test
    fun `accounting ledger computes debit credit and running balance`() {
        val transactions = listOf(
            TransactionEntity(
                id = 1,
                type = TransactionType.INCOME,
                amount = 50000.0,
                currency = CurrencyCode.XAF,
                incomeCategory = IncomeCategory.SALARY,
                holdingMode = HoldingMode.ELECTRONIC,
                timestampMillis = 1000L,
                yearMonth = "2026-12"
            ),
            TransactionEntity(
                id = 2,
                type = TransactionType.EXPENSE,
                amount = 12500.0,
                currency = CurrencyCode.XAF,
                expenseCategory = ExpenseCategory.TRANSPORT,
                holdingMode = HoldingMode.CASH,
                timestampMillis = 2000L,
                yearMonth = "2026-12"
            )
        )

        val ledger = FinanceRepository.computeAccountingLedger(transactions, "2026-12")
        assertEquals(2, ledger.entries.size)
        assertEquals(50000.0, ledger.entries[0].credit, 0.001)
        assertEquals(0.0, ledger.entries[0].debit, 0.001)
        assertEquals(50000.0, ledger.entries[0].runningBalance, 0.001)
        assertEquals(12500.0, ledger.entries[1].debit, 0.001)
        assertEquals(37500.0, ledger.entries[1].runningBalance, 0.001)
        assertEquals(12500.0, ledger.totalDebit, 0.001)
        assertEquals(50000.0, ledger.totalCredit, 0.001)
        assertEquals(37500.0, ledger.netBalance, 0.001)
    }

    @Test
    fun `money formatter handles EUR USD XAF cleanly`() {
        assertEquals("$1,250.50", MoneyFormatter.format(1250.5, CurrencyCode.USD, AppLanguage.EN))
        assertEquals("50 000 FCFA", MoneyFormatter.format(50000.0, CurrencyCode.XAF, AppLanguage.FR).replace('\u00A0', ' '))
        assertEquals("1 250,50 €", MoneyFormatter.format(1250.5, CurrencyCode.EUR, AppLanguage.FR).replace('\u00A0', ' '))
    }
}
