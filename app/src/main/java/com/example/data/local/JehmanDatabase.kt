package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        TransactionEntity::class,
        BudgetEntity::class,
        SavingsVaultEntity::class,
        SavingsEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(JehmanConverters::class)
abstract class JehmanDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsDao(): SavingsDao

    companion object {
        @Volatile
        private var INSTANCE: JehmanDatabase? = null

        fun getInstance(context: Context): JehmanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JehmanDatabase::class.java,
                    "jehman_finance.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
