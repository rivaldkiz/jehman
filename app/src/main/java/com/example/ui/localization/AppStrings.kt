package com.example.ui.localization

import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.model.AppLanguage
import com.example.model.ExpenseCategory
import com.example.model.HoldingMode
import com.example.model.IncomeCategory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

val LocalAppResources = staticCompositionLocalOf<Resources> {
    error("LocalAppResources not provided")
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.FR }

@Composable
fun LocalizedContent(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val localizedResources = remember(language, baseContext) {
        val locale = Locale(language.tag)
        val config = Configuration(baseContext.resources.configuration).apply {
            setLocale(locale)
        }
        baseContext.createConfigurationContext(config).resources
    }
    CompositionLocalProvider(
        LocalAppResources provides localizedResources,
        LocalAppLanguage provides language,
        content = content
    )
}

@Composable
fun str(@StringRes id: Int, vararg formatArgs: Any): String {
    val resources = LocalAppResources.current
    return if (formatArgs.isEmpty()) {
        resources.getString(id)
    } else {
        resources.getString(id, *formatArgs)
    }
}

fun Resources.incomeCategoryLabel(cat: IncomeCategory): String = when (cat) {
    IncomeCategory.SALARY -> getString(R.string.cat_salary)
    IncomeCategory.BONUS -> getString(R.string.cat_bonus)
    IncomeCategory.OTHER -> getString(R.string.cat_other_income)
}

fun Resources.expenseCategoryLabel(cat: ExpenseCategory): String = when (cat) {
    ExpenseCategory.GROCERIES -> getString(R.string.cat_groceries)
    ExpenseCategory.SUBSCRIPTIONS -> getString(R.string.cat_subscriptions)
    ExpenseCategory.TRANSPORT -> getString(R.string.cat_transport)
    ExpenseCategory.HEALTH -> getString(R.string.cat_health)
    ExpenseCategory.SCHOOL -> getString(R.string.cat_school)
    ExpenseCategory.ADJUSTMENT -> getString(R.string.cat_adjustment)
}

fun Resources.holdingModeLabel(mode: HoldingMode): String = when (mode) {
    HoldingMode.ELECTRONIC -> getString(R.string.holding_electronic)
    HoldingMode.CASH -> getString(R.string.holding_cash)
}

object DateFormatting {
    fun formatYearMonthLabel(yearMonth: String, language: AppLanguage): String {
        val parts = yearMonth.split("-")
        if (parts.size != 2) return yearMonth
        val year = parts[0].toIntOrNull() ?: return yearMonth
        val month = parts[1].toIntOrNull() ?: return yearMonth
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val locale = if (language == AppLanguage.FR) Locale.FRENCH else Locale.ENGLISH
        val raw = SimpleDateFormat("MMMM yyyy", locale).format(cal.time)
        return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    fun formatShortMonth(yearMonth: String, language: AppLanguage): String {
        val parts = yearMonth.split("-")
        if (parts.size != 2) return yearMonth
        val year = parts[0].toIntOrNull() ?: return yearMonth
        val month = parts[1].toIntOrNull() ?: return yearMonth
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val locale = if (language == AppLanguage.FR) Locale.FRENCH else Locale.ENGLISH
        return SimpleDateFormat("MMM", locale).format(cal.time)
            .replace(".", "")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    fun formatDate(millis: Long, language: AppLanguage): String {
        val locale = if (language == AppLanguage.FR) Locale.FRENCH else Locale.ENGLISH
        return SimpleDateFormat("dd MMM yyyy", locale).format(Date(millis))
    }

    fun formatCompactDate(millis: Long): String =
        SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(millis))

    fun shiftYearMonth(yearMonth: String, deltaMonths: Int): String {
        val parts = yearMonth.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val month = parts.getOrNull(1)?.toIntOrNull() ?: 12
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return String.format(
            Locale.US,
            "%04d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1
        )
    }
}
