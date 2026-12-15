package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.model.CurrencyCode
import com.example.model.MoneyFormatter
import com.example.ui.JehmanUiState
import com.example.ui.components.ExpenseCategoryDonutChart
import com.example.ui.components.SixMonthCashFlowBarChart
import com.example.ui.components.TransactionRowCard
import com.example.ui.localization.DateFormatting
import com.example.ui.localization.LocalAppLanguage
import com.example.ui.localization.str
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MonoAmountStyle

@Composable
fun DashboardScreen(
    uiState: JehmanUiState,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onSeeAllHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val currency = uiState.preferences.activeCurrency
    val financeColors = LocalFinanceColors.current
    val recentTransactions = uiState.transactions.take(6)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Card: Currently Available Balance
        item {
            AvailableBalanceHeroCard(
                totalAvailable = uiState.availableBreakdown.totalAvailable,
                electronicBalance = uiState.availableBreakdown.electronicBalance,
                cashBalance = uiState.availableBreakdown.cashBalance,
                integratedSavings = uiState.availableBreakdown.integratedSavings,
                currency = currency
            )
        }

        // KPI Row: Monthly Income & Monthly Net Balance
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricSummaryCard(
                    title = str(R.string.monthly_income),
                    subtitle = DateFormatting.formatYearMonthLabel(uiState.currentYearMonth, language),
                    amount = uiState.currentMonthSummary.totalIncome,
                    currency = currency,
                    accentColor = financeColors.income,
                    containerColor = financeColors.incomeContainer,
                    icon = Icons.AutoMirrored.Outlined.TrendingUp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_monthly_income")
                )

                val net = uiState.currentMonthSummary.netBalance
                val netPositive = net >= 0.0
                MetricSummaryCard(
                    title = str(R.string.monthly_net_balance),
                    subtitle = "${str(R.string.monthly_expenses_short)}: ${
                        MoneyFormatter.format(uiState.currentMonthSummary.totalExpenses, currency, language)
                    }",
                    amount = net,
                    currency = currency,
                    accentColor = if (netPositive) financeColors.income else financeColors.expense,
                    containerColor = if (netPositive) financeColors.incomeContainer else financeColors.expenseContainer,
                    icon = if (netPositive) Icons.Outlined.Wallet else Icons.AutoMirrored.Outlined.TrendingDown,
                    showSign = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_monthly_net")
                )
            }
        }

        // Quick Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onAddIncome,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = financeColors.income,
                        contentColor = Color.White
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("quick_add_income_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(str(R.string.add_income), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                FilledTonalButton(
                    onClick = onAddExpense,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = financeColors.expenseContainer,
                        contentColor = financeColors.expense
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("quick_add_expense_button")
                ) {
                    Icon(Icons.Outlined.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(str(R.string.add_expense), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Chart 1: Expenses by Category Donut Chart
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = str(R.string.expenses_by_category),
                        style = MaterialTheme.typography.titleMedium
                    )
                    ExpenseCategoryDonutChart(
                        expensesByCategory = uiState.currentMonthSummary.expensesByCategory,
                        currency = currency
                    )
                }
            }
        }

        // Chart 2: 6-Month Cash Flow Grouped Bar Chart
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = str(R.string.cashflow_six_months),
                        style = MaterialTheme.typography.titleMedium
                    )
                    SixMonthCashFlowBarChart(
                        points = uiState.sixMonthTrend,
                        currency = currency
                    )
                }
            }
        }

        // Recent Activity Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = str(R.string.recent_activity),
                    style = MaterialTheme.typography.titleMedium
                )
                if (uiState.transactions.isNotEmpty()) {
                    TextButton(onClick = onSeeAllHistory) {
                        Text(str(R.string.see_all))
                    }
                }
            }
        }

        if (recentTransactions.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Wallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = str(R.string.empty_dashboard_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = str(R.string.empty_dashboard_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(recentTransactions, key = { it.id }) { tx ->
                TransactionRowCard(
                    transaction = tx,
                    onClick = { onEditTransaction(tx) }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun AvailableBalanceHeroCard(
    totalAvailable: Double,
    electronicBalance: Double,
    cashBalance: Double,
    integratedSavings: Double,
    currency: CurrencyCode
) {
    val language = LocalAppLanguage.current
    val financeColors = LocalFinanceColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.linearGradient(
                    colors = listOf(financeColors.heroCardStart, financeColors.heroCardEnd)
                )
            )
            .padding(20.dp)
            .testTag("hero_available_balance_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = str(R.string.available_balance),
                    style = MaterialTheme.typography.labelLarge,
                    color = financeColors.heroCardText.copy(alpha = 0.8f)
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = currency.code,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = financeColors.heroCardText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = MoneyFormatter.format(totalAvailable, currency, language),
                style = MonoAmountStyle.copy(
                    fontSize = MaterialTheme.typography.displaySmall.fontSize,
                    fontWeight = FontWeight.Bold
                ),
                color = financeColors.heroCardText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HoldingPill(
                    icon = Icons.Outlined.AccountBalance,
                    label = str(R.string.electronic_short),
                    amount = MoneyFormatter.format(electronicBalance, currency, language),
                    textColor = financeColors.heroCardText,
                    modifier = Modifier.weight(1f)
                )
                HoldingPill(
                    icon = Icons.Outlined.Payments,
                    label = str(R.string.cash_short),
                    amount = MoneyFormatter.format(cashBalance, currency, language),
                    textColor = financeColors.heroCardText,
                    modifier = Modifier.weight(1f)
                )
            }

            if (integratedSavings > 0.0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFBBF24).copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Savings,
                            contentDescription = null,
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = str(
                                R.string.integrated_savings_badge,
                                MoneyFormatter.format(integratedSavings, currency, language)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFDE68A)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldingPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    amount: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.1f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = textColor.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.72f),
                    maxLines = 1
                )
                Text(
                    text = amount,
                    style = MonoAmountStyle.copy(
                        fontSize = MaterialTheme.typography.labelMedium.fontSize,
                        fontWeight = FontWeight.Bold
                    ),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MetricSummaryCard(
    title: String,
    subtitle: String,
    amount: Double,
    currency: CurrencyCode,
    accentColor: Color,
    containerColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    showSign: Boolean = false
) {
    val language = LocalAppLanguage.current
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = MoneyFormatter.format(amount, currency, language, showSign = showSign),
                style = MonoAmountStyle.copy(
                    fontSize = MaterialTheme.typography.titleMedium.fontSize,
                    fontWeight = FontWeight.Bold
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
