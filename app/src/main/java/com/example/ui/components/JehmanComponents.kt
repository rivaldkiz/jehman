package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.preferences.UserPreferences
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.CurrencyCode
import com.example.model.ExpenseCategory
import com.example.model.HoldingMode
import com.example.model.IncomeCategory
import com.example.model.MoneyFormatter
import com.example.model.TransactionType
import com.example.ui.localization.DateFormatting
import com.example.ui.localization.LocalAppLanguage
import com.example.ui.localization.LocalAppResources
import com.example.ui.localization.expenseCategoryLabel
import com.example.ui.localization.holdingModeLabel
import com.example.ui.localization.incomeCategoryLabel
import com.example.ui.localization.str
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MonoAmountStyle

@Composable
fun JehmanBrandHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.jehman_logo_icon_1797297370489),
            contentDescription = str(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
        )
        Text(
            text = str(R.string.app_name),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun CurrencyQuickSelector(
    activeCurrency: CurrencyCode,
    onSelectCurrency: (CurrencyCode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("currency_selector_pill"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CurrencyCode.entries.forEach { code ->
                val selected = code == activeCurrency
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier
                        .testTag("currency_chip_${code.code.lowercase()}")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectCurrency(code) }
                ) {
                    Text(
                        text = code.code,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MonthSelectorBar(
    yearMonth: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPrevious,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("prev_month_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous month"
                )
            }
            Text(
                text = DateFormatting.formatYearMonthLabel(yearMonth, language),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("next_month_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next month"
                )
            }
        }
    }
}

fun transactionIcon(tx: TransactionEntity): ImageVector {
    return if (tx.type == TransactionType.INCOME) {
        when (tx.incomeCategory ?: IncomeCategory.SALARY) {
            IncomeCategory.SALARY -> Icons.Outlined.AccountBalance
            IncomeCategory.BONUS -> Icons.Outlined.TrendingUp
            IncomeCategory.OTHER -> Icons.Outlined.Wallet
        }
    } else {
        when (tx.expenseCategory ?: ExpenseCategory.ADJUSTMENT) {
            ExpenseCategory.GROCERIES -> Icons.Outlined.ShoppingCart
            ExpenseCategory.SUBSCRIPTIONS -> Icons.Outlined.Subscriptions
            ExpenseCategory.TRANSPORT -> Icons.Outlined.DirectionsCar
            ExpenseCategory.HEALTH -> Icons.Outlined.MedicalServices
            ExpenseCategory.SCHOOL -> Icons.Outlined.School
            ExpenseCategory.ADJUSTMENT -> Icons.Outlined.Tune
        }
    }
}

@Composable
fun TransactionRowCard(
    transaction: TransactionEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val resources = LocalAppResources.current
    val financeColors = LocalFinanceColors.current
    val isIncome = transaction.type == TransactionType.INCOME

    val accentColor = if (isIncome) {
        financeColors.income
    } else {
        expenseCategoryColor(transaction.expenseCategory ?: ExpenseCategory.ADJUSTMENT)
    }

    val categoryTitle = if (isIncome) {
        resources.incomeCategoryLabel(transaction.incomeCategory ?: IncomeCategory.SALARY)
    } else {
        resources.expenseCategoryLabel(transaction.expenseCategory ?: ExpenseCategory.ADJUSTMENT)
    }

    val amountColor = if (isIncome) financeColors.income else financeColors.expense
    val formattedAmount = MoneyFormatter.format(
        amount = if (isIncome) transaction.amount else -transaction.amount,
        currency = transaction.currency,
        language = language,
        showSign = true
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("transaction_card_${transaction.id}")
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = transactionIcon(transaction),
                    contentDescription = categoryTitle,
                    tint = accentColor,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = categoryTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (transaction.description.isNotBlank()) {
                    Text(
                        text = transaction.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = DateFormatting.formatDate(transaction.timestampMillis, language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• ${resources.holdingModeLabel(transaction.holdingMode)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Text(
                text = formattedAmount,
                style = MonoAmountStyle.copy(
                    fontSize = MaterialTheme.typography.titleSmall.fontSize,
                    fontWeight = FontWeight.Bold
                ),
                color = amountColor
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
    initialType: TransactionType,
    existingTransaction: TransactionEntity?,
    currency: CurrencyCode,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        type: TransactionType,
        amount: Double,
        incomeCategory: IncomeCategory?,
        expenseCategory: ExpenseCategory?,
        holdingMode: HoldingMode,
        description: String,
        timestampMillis: Long
    ) -> Unit,
    onDelete: ((TransactionEntity) -> Unit)? = null
) {
    val resources = LocalAppResources.current
    val language = LocalAppLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember(existingTransaction, initialType) {
        mutableStateOf(existingTransaction?.type ?: initialType)
    }
    var amountText by remember(existingTransaction) {
        mutableStateOf(
            existingTransaction?.let {
                if (currency.decimals == 0) it.amount.toLong().toString() else it.amount.toString()
            } ?: ""
        )
    }
    var incomeCat by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.incomeCategory ?: IncomeCategory.SALARY)
    }
    var expenseCat by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.expenseCategory ?: ExpenseCategory.GROCERIES)
    }
    var holdingMode by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.holdingMode ?: HoldingMode.ELECTRONIC)
    }
    var description by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.description ?: "")
    }
    var timestampMillis by remember(existingTransaction) {
        mutableLongStateOf(existingTransaction?.timestampMillis ?: System.currentTimeMillis())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (existingTransaction == null) str(R.string.new_transaction) else str(R.string.edit_transaction),
                style = MaterialTheme.typography.headlineSmall
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = type == TransactionType.INCOME,
                    onClick = { type = TransactionType.INCOME },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("type_income_segment")
                ) {
                    Text(str(R.string.income))
                }
                SegmentedButton(
                    selected = type == TransactionType.EXPENSE,
                    onClick = { type = TransactionType.EXPENSE },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("type_expense_segment")
                ) {
                    Text(str(R.string.expense))
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    amountError = false
                },
                label = { Text("${str(R.string.amount)} (${currency.symbol})") },
                isError = amountError,
                supportingText = if (amountError) {
                    { Text(str(R.string.invalid_amount)) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = MonoAmountStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_amount_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (type == TransactionType.INCOME) str(R.string.income) else str(R.string.expense),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (type == TransactionType.INCOME) {
                        IncomeCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = incomeCat == cat,
                                onClick = { incomeCat = cat },
                                label = { Text(resources.incomeCategoryLabel(cat)) },
                                modifier = Modifier.testTag("income_cat_${cat.name.lowercase()}")
                            )
                        }
                    } else {
                        ExpenseCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = expenseCat == cat,
                                onClick = { expenseCat = cat },
                                label = { Text(resources.expenseCategoryLabel(cat)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = expenseCategoryColor(cat).copy(alpha = 0.2f)
                                ),
                                modifier = Modifier.testTag("expense_cat_${cat.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = str(R.string.holding_mode),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HoldingMode.entries.forEach { mode ->
                        val selected = holdingMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { holdingMode = mode },
                            label = { Text(resources.holdingModeLabel(mode)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (mode == HoldingMode.ELECTRONIC) {
                                        Icons.Outlined.AccountBalance
                                    } else {
                                        Icons.Outlined.Payments
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("holding_mode_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("transaction_date_button")
            ) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("${str(R.string.date)}: ${DateFormatting.formatDate(timestampMillis, language)}")
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = {
                    Text(
                        if (type == TransactionType.EXPENSE) str(R.string.description_optional)
                        else str(R.string.note_optional)
                    )
                },
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_description_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (existingTransaction != null && onDelete != null) {
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_transaction_button")
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = str(R.string.delete))
                    }
                }

                Button(
                    onClick = {
                        val parsed = MoneyFormatter.parseAmount(amountText, currency)
                        if (parsed == null) {
                            amountError = true
                        } else {
                            onSave(
                                existingTransaction?.id ?: 0L,
                                type,
                                parsed,
                                if (type == TransactionType.INCOME) incomeCat else null,
                                if (type == TransactionType.EXPENSE) expenseCat else null,
                                holdingMode,
                                description,
                                timestampMillis
                            )
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_transaction_button")
                ) {
                    Text(str(R.string.save))
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = timestampMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { timestampMillis = it }
                    showDatePicker = false
                }) {
                    Text(str(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(str(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteConfirm && existingTransaction != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(str(R.string.confirm_delete)) },
            text = { Text(str(R.string.confirm_delete_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(existingTransaction)
                        showDeleteConfirm = false
                        onDismiss()
                    }
                ) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    preferences: UserPreferences,
    onSelectCurrency: (CurrencyCode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = str(R.string.settings),
                style = MaterialTheme.typography.headlineSmall
            )

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(str(R.string.currency), style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    CurrencyCode.entries.forEachIndexed { idx, code ->
                        SegmentedButton(
                            selected = preferences.activeCurrency == code,
                            onClick = { onSelectCurrency(code) },
                            shape = SegmentedButtonDefaults.itemShape(idx, CurrencyCode.entries.size)
                        ) {
                            Text("${code.code} (${code.symbol})")
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(str(R.string.language), style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    AppLanguage.entries.forEachIndexed { idx, lang ->
                        SegmentedButton(
                            selected = preferences.language == lang,
                            onClick = { onSelectLanguage(lang) },
                            shape = SegmentedButtonDefaults.itemShape(idx, AppLanguage.entries.size),
                            modifier = Modifier.testTag("lang_segment_${lang.tag}")
                        ) {
                            Text(if (lang == AppLanguage.FR) str(R.string.lang_fr) else str(R.string.lang_en))
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(str(R.string.theme), style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    AppThemeMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = preferences.themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            shape = SegmentedButtonDefaults.itemShape(idx, AppThemeMode.entries.size),
                            modifier = Modifier.testTag("theme_segment_${mode.name.lowercase()}")
                        ) {
                            Text(
                                when (mode) {
                                    AppThemeMode.SYSTEM -> str(R.string.theme_system)
                                    AppThemeMode.LIGHT -> str(R.string.theme_light)
                                    AppThemeMode.DARK -> str(R.string.theme_dark)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
