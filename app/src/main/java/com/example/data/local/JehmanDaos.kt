package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.example.model.CurrencyCode
import kotlinx.coroutines.flow.Flow

data class SavingsVaultWithEntries(
    @Embedded val vault: SavingsVaultEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "vaultId"
    )
    val entries: List<SavingsEntryEntity>
) {
    val currentAmount: Double
        get() = entries.sumOf { it.amount }
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE currency = :currency ORDER BY timestampMillis DESC, id DESC")
    fun observeTransactionsByCurrency(currency: CurrencyCode): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC, id DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE currency = :currency AND yearMonth = :yearMonth")
    fun observeBudgetsForMonth(currency: CurrencyCode, yearMonth: String): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE currency = :currency ORDER BY yearMonth DESC")
    fun observeAllBudgetsByCurrency(currency: CurrencyCode): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: BudgetEntity): Long

    @Update
    suspend fun update(budget: BudgetEntity)

    @Delete
    suspend fun delete(budget: BudgetEntity)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SavingsDao {
    @Transaction
    @Query("SELECT * FROM savings_vaults WHERE currency = :currency ORDER BY createdAtMillis DESC")
    fun observeVaultsWithEntries(currency: CurrencyCode): Flow<List<SavingsVaultWithEntries>>

    @Transaction
    @Query("SELECT * FROM savings_vaults ORDER BY createdAtMillis DESC")
    fun observeAllVaultsWithEntries(): Flow<List<SavingsVaultWithEntries>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVault(vault: SavingsVaultEntity): Long

    @Update
    suspend fun updateVault(vault: SavingsVaultEntity)

    @Delete
    suspend fun deleteVault(vault: SavingsVaultEntity)

    @Query("UPDATE savings_vaults SET includeInAvailableBalance = :include WHERE id = :vaultId")
    suspend fun setIncludeInAvailable(vaultId: Long, include: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: SavingsEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: SavingsEntryEntity)

    @Delete
    suspend fun deleteEntry(entry: SavingsEntryEntity)
}
