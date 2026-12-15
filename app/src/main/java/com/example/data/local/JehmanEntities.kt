package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.CurrencyCode
import com.example.model.ExpenseCategory
import com.example.model.HoldingMode
import com.example.model.IncomeCategory
import com.example.model.TransactionType

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["yearMonth"]),
        Index(value = ["currency"]),
        Index(value = ["timestampMillis"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amount: Double,
    val currency: CurrencyCode,
    val incomeCategory: IncomeCategory? = null,
    val expenseCategory: ExpenseCategory? = null,
    val holdingMode: HoldingMode = HoldingMode.ELECTRONIC,
    val description: String = "",
    val timestampMillis: Long,
    val yearMonth: String
)

@Entity(
    tableName = "budgets",
    indices = [
        Index(value = ["yearMonth", "currency", "category"], unique = true)
    ]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: ExpenseCategory,
    val currency: CurrencyCode,
    val limitAmount: Double,
    val yearMonth: String
)

@Entity(
    tableName = "savings_vaults",
    indices = [Index(value = ["currency"])]
)
data class SavingsVaultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val currency: CurrencyCode,
    val targetAmount: Double = 0.0,
    val includeInAvailableBalance: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "savings_entries",
    foreignKeys = [
        ForeignKey(
            entity = SavingsVaultEntity::class,
            parentColumns = ["id"],
            childColumns = ["vaultId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["vaultId"]),
        Index(value = ["timestampMillis"])
    ]
)
data class SavingsEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vaultId: Long,
    val amount: Double,
    val note: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
    val yearMonth: String
)
