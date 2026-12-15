package com.example

import android.app.Application
import com.example.data.local.JehmanDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.FinanceRepository

class JehmanApplication : Application() {
    val database: JehmanDatabase by lazy { JehmanDatabase.getInstance(this) }
    val financeRepository: FinanceRepository by lazy {
        FinanceRepository(
            transactionDao = database.transactionDao(),
            budgetDao = database.budgetDao(),
            savingsDao = database.savingsDao()
        )
    }
    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(this)
    }
}
