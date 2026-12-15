package com.example.data.local

import androidx.room.TypeConverter
import com.example.model.CurrencyCode
import com.example.model.ExpenseCategory
import com.example.model.HoldingMode
import com.example.model.IncomeCategory
import com.example.model.TransactionType

class JehmanConverters {
    @TypeConverter
    fun fromCurrency(value: CurrencyCode): String = value.name

    @TypeConverter
    fun toCurrency(value: String): CurrencyCode = CurrencyCode.valueOf(value)

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromIncomeCategory(value: IncomeCategory?): String? = value?.name

    @TypeConverter
    fun toIncomeCategory(value: String?): IncomeCategory? =
        value?.let { IncomeCategory.valueOf(it) }

    @TypeConverter
    fun fromExpenseCategory(value: ExpenseCategory?): String? = value?.name

    @TypeConverter
    fun toExpenseCategory(value: String?): ExpenseCategory? =
        value?.let { ExpenseCategory.valueOf(it) }

    @TypeConverter
    fun fromHoldingMode(value: HoldingMode): String = value.name

    @TypeConverter
    fun toHoldingMode(value: String): HoldingMode = HoldingMode.valueOf(value)
}
