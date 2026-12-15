package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.model.ExpenseCategory
import com.example.model.IncomeCategory
import com.example.model.MoneyFormatter
import com.example.model.TransactionType
import com.example.ui.JehmanUiState
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.localization.LocalAppLanguage
import com.example.ui.localization.LocalAppResources
import com.example.ui.localization.expenseCategoryLabel
import com.example.ui.localization.incomeCategoryLabel
import com.example.ui.localization.str
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MonoAmountStyle

private enum class HistoryFilter {
    ALL, INCOMES, EXPENSES
}

@Composable
fun HistoryScreen(
    uiState: JehmanUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val resources = LocalAppResources.current
    val financeColors = LocalFinanceColors.current
    val currency = uiState.preferences.activeCurrency

    var filter by remember { mutableStateOf(HistoryFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val monthTransactions = remember(
        uiState.transactions,
        uiState.selectedHistoryMonth,
        filter,
        searchQuery
    ) {
        uiState.transactions
            .filter { it.yearMonth == uiState.selectedHistoryMonth }
            .filter { tx ->
                when (filter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.INCOMES -> tx.type == TransactionType.INCOME
                    HistoryFilter.EXPENSES -> tx.type == TransactionType.EXPENSE
                }
            }
            .filter { tx ->
                if (searchQuery.isBlank()) true
                else {
                    val q = searchQuery.trim().lowercase()
                    val catName = if (tx.type == TransactionType.INCOME) {
                        resources.incomeCategoryLabel(tx.incomeCategory ?: IncomeCategory.SALARY)
                    } else {
                        resources.expenseCategoryLabel(tx.expenseCategory ?: ExpenseCategory.ADJUSTMENT)
                    }
                    catName.lowercase().contains(q) || tx.description.lowercase().contains(q)
                }
            }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = str(R.string.history_title),
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            MonthSelectorBar(
                yearMonth = uiState.selectedHistoryMonth,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth
            )
        }

        // Monthly Summary Bar
        item {
            val summary = uiState.historyMonthSummary
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryMiniColumn(
                        label = str(R.string.month_income_label),
                        amount = MoneyFormatter.format(summary.totalIncome, currency, language),
                        color = financeColors.income,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMiniColumn(
                        label = str(R.string.month_expense_label),
                        amount = MoneyFormatter.format(summary.totalExpenses, currency, language),
                        color = financeColors.expense,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMiniColumn(
                        label = str(R.string.month_net_label),
                        amount = MoneyFormatter.format(summary.netBalance, currency, language, showSign = true),
                        color = if (summary.netBalance >= 0) financeColors.income else financeColors.expense,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Search & Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(str(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Clear, contentDescription = str(R.string.close))
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filter == HistoryFilter.ALL,
                        onClick = { filter = HistoryFilter.ALL },
                        label = { Text(str(R.string.all)) },
                        modifier = Modifier.testTag("history_filter_all")
                    )
                    FilterChip(
                        selected = filter == HistoryFilter.INCOMES,
                        onClick = { filter = HistoryFilter.INCOMES },
                        label = { Text(str(R.string.incomes)) },
                        modifier = Modifier.testTag("history_filter_incomes")
                    )
                    FilterChip(
                        selected = filter == HistoryFilter.EXPENSES,
                        onClick = { filter = HistoryFilter.EXPENSES },
                        label = { Text(str(R.string.expenses)) },
                        modifier = Modifier.testTag("history_filter_expenses")
                    )
                }
            }
        }

        if (monthTransactions.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = str(R.string.empty_history),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(monthTransactions, key = { it.id }) { tx ->
                TransactionRowCard(
                    transaction = tx,
                    onClick = { onEditTransaction(tx) }
                )
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun SummaryMiniColumn(
    label: String,
    amount: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = amount,
            style = MonoAmountStyle.copy(
                fontSize = MaterialTheme.typography.labelLarge.fontSize,
                fontWeight = FontWeight.Bold
            ),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
