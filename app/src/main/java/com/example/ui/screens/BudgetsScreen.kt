package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BudgetEntity
import com.example.model.CurrencyCode
import com.example.model.ExpenseCategory
import com.example.model.MoneyFormatter
import com.example.ui.BudgetProgressItem
import com.example.ui.JehmanUiState
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.expenseCategoryColor
import com.example.ui.localization.LocalAppLanguage
import com.example.ui.localization.LocalAppResources
import com.example.ui.localization.expenseCategoryLabel
import com.example.ui.localization.str
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MonoAmountStyle

@Composable
fun BudgetsScreen(
    uiState: JehmanUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSaveBudget: (existingId: Long, category: ExpenseCategory, limitAmount: Double) -> Unit,
    onDeleteBudget: (BudgetEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val currency = uiState.preferences.activeCurrency
    val financeColors = LocalFinanceColors.current

    var editingBudget by remember { mutableStateOf<BudgetEntity?>(null) }
    var showBudgetSheet by remember { mutableStateOf(false) }

    val totalAllocated = uiState.budgetItems.sumOf { it.budget.limitAmount }
    val totalSpentInBudgeted = uiState.budgetItems.sumOf { it.spent }
    val overallRatio = if (totalAllocated > 0.0) (totalSpentInBudgeted / totalAllocated).toFloat().coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = str(R.string.budgets_title),
                    style = MaterialTheme.typography.headlineSmall
                )
                Button(
                    onClick = {
                        editingBudget = null
                        showBudgetSheet = true
                    },
                    modifier = Modifier.testTag("add_budget_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(str(R.string.add_budget))
                }
            }
        }

        item {
            MonthSelectorBar(
                yearMonth = uiState.selectedBudgetMonth,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth
            )
        }

        if (uiState.budgetItems.isNotEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = str(R.string.total_budgeted),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = MoneyFormatter.format(totalAllocated, currency, language),
                                    style = MonoAmountStyle.copy(
                                        fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = str(R.string.spent),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = MoneyFormatter.format(totalSpentInBudgeted, currency, language),
                                    style = MonoAmountStyle.copy(
                                        fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (totalSpentInBudgeted > totalAllocated) financeColors.expense else financeColors.income
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { overallRatio },
                            color = if (totalSpentInBudgeted > totalAllocated) financeColors.expense else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }

        if (uiState.budgetItems.isEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PieChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = str(R.string.empty_budgets),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.budgetItems, key = { it.budget.id }) { item ->
                BudgetProgressCard(
                    item = item,
                    currency = currency,
                    onEdit = {
                        editingBudget = item.budget
                        showBudgetSheet = true
                    },
                    onDelete = { onDeleteBudget(item.budget) }
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showBudgetSheet) {
        BudgetEditorSheet(
            existingBudget = editingBudget,
            currency = currency,
            onDismiss = { showBudgetSheet = false },
            onSave = { id, cat, limit ->
                onSaveBudget(id, cat, limit)
                showBudgetSheet = false
            }
        )
    }
}

@Composable
private fun BudgetProgressCard(
    item: BudgetProgressItem,
    currency: CurrencyCode,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val language = LocalAppLanguage.current
    val resources = LocalAppResources.current
    val financeColors = LocalFinanceColors.current
    val catColor = expenseCategoryColor(item.budget.category)

    var showDeleteConfirm by remember { mutableStateOf(false) }

    val statusColor = when {
        item.ratio >= 1f -> financeColors.expense
        item.ratio >= 0.75f -> financeColors.warning
        else -> financeColors.income
    }

    val animatedProgress by animateFloatAsState(
        targetValue = item.ratio.coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "budgetProgress"
    )

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.testTag("budget_card_${item.budget.category.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(catColor)
                    )
                    Text(
                        text = resources.expenseCategoryLabel(item.budget.category),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = str(R.string.edit))
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = str(R.string.delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${MoneyFormatter.format(item.spent, currency, language)} / ${
                        MoneyFormatter.format(item.budget.limitAmount, currency, language)
                    }",
                    style = MonoAmountStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = if (item.remaining >= 0) {
                        "${str(R.string.remaining)}: ${MoneyFormatter.format(item.remaining, currency, language)}"
                    } else {
                        str(R.string.exceeded_by, MoneyFormatter.format(-item.remaining, currency, language))
                    },
                    style = MonoAmountStyle.copy(
                        fontSize = MaterialTheme.typography.labelMedium.fontSize,
                        fontWeight = FontWeight.Bold
                    ),
                    color = statusColor
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(str(R.string.confirm_delete)) },
            text = { Text(str(R.string.confirm_delete_msg)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) {
                    Text(str(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(str(R.string.cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BudgetEditorSheet(
    existingBudget: BudgetEntity?,
    currency: CurrencyCode,
    onDismiss: () -> Unit,
    onSave: (existingId: Long, category: ExpenseCategory, limitAmount: Double) -> Unit
) {
    val resources = LocalAppResources.current
    var selectedCategory by remember(existingBudget) {
        mutableStateOf(existingBudget?.category ?: ExpenseCategory.GROCERIES)
    }
    var limitText by remember(existingBudget) {
        mutableStateOf(
            existingBudget?.let {
                if (currency.decimals == 0) it.limitAmount.toLong().toString() else it.limitAmount.toString()
            } ?: ""
        )
    }
    var error by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (existingBudget == null) str(R.string.add_budget) else str(R.string.edit_budget),
                style = MaterialTheme.typography.headlineSmall
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExpenseCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        enabled = existingBudget == null,
                        label = { Text(resources.expenseCategoryLabel(cat)) }
                    )
                }
            }

            OutlinedTextField(
                value = limitText,
                onValueChange = {
                    limitText = it
                    error = false
                },
                label = { Text("${str(R.string.budget_limit)} (${currency.symbol})") },
                isError = error,
                supportingText = if (error) {
                    { Text(str(R.string.invalid_amount)) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = MonoAmountStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budget_limit_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(str(R.string.cancel))
                }
                Button(
                    onClick = {
                        val parsed = MoneyFormatter.parseAmount(limitText, currency)
                        if (parsed == null) {
                            error = true
                        } else {
                            onSave(existingBudget?.id ?: 0L, selectedCategory, parsed)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_budget_button")
                ) {
                    Text(str(R.string.save))
                }
            }
        }
    }
}
