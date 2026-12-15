package com.example.model

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

enum class CurrencyCode(
    val code: String,
    val symbol: String,
    val decimals: Int
) {
    EUR("EUR", "€", 2),
    USD("USD", "$", 2),
    XAF("XAF", "FCFA", 0);

    companion object {
        fun fromCode(code: String?): CurrencyCode =
            entries.firstOrNull { it.code == code } ?: EUR
    }
}

enum class TransactionType {
    INCOME,
    EXPENSE
}

enum class IncomeCategory {
    SALARY,
    BONUS,
    OTHER
}

enum class ExpenseCategory {
    GROCERIES,
    SUBSCRIPTIONS,
    TRANSPORT,
    HEALTH,
    SCHOOL,
    ADJUSTMENT
}

enum class HoldingMode {
    ELECTRONIC,
    CASH
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AppLanguage(val tag: String) {
    FR("fr"),
    EN("en");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: FR
    }
}

object MoneyFormatter {
    fun format(
        amount: Double,
        currency: CurrencyCode,
        language: AppLanguage = AppLanguage.FR,
        showSign: Boolean = false
    ): String {
        val rounded = if (currency.decimals == 0) {
            amount.roundToLong().toDouble()
        } else {
            (amount * 100.0).roundToLong() / 100.0
        }

        val isNegative = rounded < 0
        val absValue = abs(rounded)

        val symbols = DecimalFormatSymbols(
            if (language == AppLanguage.FR) Locale.FRANCE else Locale.US
        ).apply {
            groupingSeparator = if (language == AppLanguage.FR) ' ' else ','
            decimalSeparator = if (language == AppLanguage.FR) ',' else '.'
        }

        val pattern = if (currency.decimals == 0) "#,##0" else "#,##0.00"
        val numberStr = DecimalFormat(pattern, symbols).format(absValue)

        val prefix = when {
            isNegative -> "-"
            showSign && rounded > 0 -> "+"
            else -> ""
        }

        return when (currency) {
            CurrencyCode.USD -> "$prefix${currency.symbol}$numberStr"
            CurrencyCode.EUR -> "$prefix$numberStr ${currency.symbol}"
            CurrencyCode.XAF -> "$prefix$numberStr ${currency.symbol}"
        }
    }

    fun parseAmount(raw: String, currency: CurrencyCode): Double? {
        val cleaned = raw.trim()
            .replace(" ", "")
            .replace(",", ".")
        val parsed = cleaned.toDoubleOrNull() ?: return null
        if (parsed.isNaN() || parsed.isInfinite() || parsed <= 0.0) return null
        return if (currency.decimals == 0) {
            parsed.roundToLong().toDouble()
        } else {
            (parsed * 100.0).roundToLong() / 100.0
        }
    }
}
