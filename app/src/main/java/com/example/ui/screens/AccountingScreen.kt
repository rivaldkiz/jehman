package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.repository.LedgerEntry
import com.example.model.CurrencyCode
import com.example.model.ExpenseCategory
import com.example.model.IncomeCategory
import com.example.model.MoneyFormatter
import com.example.model.TransactionType
import com.example.pdf.AccountingPdfGenerator
import com.example.ui.JehmanUiState
import com.example.ui.components.MonthSelectorBar
import com.example.ui.localization.DateFormatting
import com.example.ui.localization.LocalAppLanguage
import com.example.ui.localization.LocalAppResources
import com.example.ui.localization.expenseCategoryLabel
import com.example.ui.localization.holdingModeLabel
import com.example.ui.localization.incomeCategoryLabel
import com.example.ui.localization.str
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MonoAmountStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun AccountingScreen(
    uiState: JehmanUiState,
    snackbarHostState: SnackbarHostState,
    onSelectLedgerMonth: (String?) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalAppResources.current
    val language = LocalAppLanguage.current
    val financeColors = LocalFinanceColors.current
    val currency = uiState.preferences.activeCurrency
    val ledger = uiState.accountingLedger
    val scope = rememberCoroutineScope()

    val isMonthly = uiState.selectedLedgerMonth != null
    val periodLabel = if (uiState.selectedLedgerMonth != null) {
        DateFormatting.formatYearMonthLabel(uiState.selectedLedgerMonth, language)
    } else {
        str(R.string.period_all)
    }
    val suggestedFileName = "jehman_${uiState.selectedLedgerMonth ?: "all"}_${currency.code}.pdf"

    var lastGeneratedFile by remember { mutableStateOf<File?>(null) }

    val pdfGeneratedMsg = str(R.string.pdf_generated_msg)
    val pdfSavedMsg = str(R.string.pdf_saved_msg)
    val pdfErrorMsg = str(R.string.pdf_error_msg)

    val saveDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        AccountingPdfGenerator.generateToUri(
                            context = context,
                            uri = uri,
                            resources = resources,
                            ledger = ledger,
                            currency = currency,
                            language = language,
                            periodLabel = periodLabel
                        )
                    }
                }
                snackbarHostState.showSnackbar(if (result.isSuccess) pdfSavedMsg else pdfErrorMsg)
            }
        }
    }

    fun generateAndPerform(onReady: (File) -> Unit) {
        scope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    AccountingPdfGenerator.generateToCacheFile(
                        context = context,
                        resources = resources,
                        ledger = ledger,
                        currency = currency,
                        language = language,
                        periodLabel = periodLabel,
                        fileName = suggestedFileName
                    )
                }
            }
            result.onSuccess { file ->
                lastGeneratedFile = file
                onReady(file)
            }.onFailure {
                snackbarHostState.showSnackbar(pdfErrorMsg)
            }
        }
    }

    fun openPdfFile(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            scope.launch { snackbarHostState.showSnackbar(pdfGeneratedMsg) }
        }
    }

    fun sharePdfFile(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, resources.getString(R.string.share_pdf)))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = str(R.string.accounting_title),
                style = MaterialTheme.typography.headlineSmall
            )
        }

        // Period Toggle: Monthly vs All
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = isMonthly,
                    onClick = { onSelectLedgerMonth(uiState.currentYearMonth) },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("ledger_period_month")
                ) {
                    Text(str(R.string.period_month))
                }
                SegmentedButton(
                    selected = !isMonthly,
                    onClick = { onSelectLedgerMonth(null) },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("ledger_period_all")
                ) {
                    Text(str(R.string.period_all))
                }
            }
        }

        if (uiState.selectedLedgerMonth != null) {
            item {
                MonthSelectorBar(
                    yearMonth = uiState.selectedLedgerMonth,
                    onPrevious = onPreviousMonth,
                    onNext = onNextMonth
                )
            }
        }

        // Debit / Credit / Balance Summary Strip
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LedgerMetricCol(
                        label = str(R.string.total_credits),
                        value = MoneyFormatter.format(ledger.totalCredit, currency, language),
                        color = financeColors.income,
                        modifier = Modifier.weight(1f)
                    )
                    LedgerMetricCol(
                        label = str(R.string.total_debits),
                        value = MoneyFormatter.format(ledger.totalDebit, currency, language),
                        color = financeColors.expense,
                        modifier = Modifier.weight(1f)
                    )
                    LedgerMetricCol(
                        label = str(R.string.closing_balance),
                        value = MoneyFormatter.format(ledger.netBalance, currency, language, showSign = true),
                        color = if (ledger.netBalance >= 0) financeColors.income else financeColors.expense,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // PDF Export Actions Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PictureAsPdf,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = str(R.string.export_pdf),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { saveDocumentLauncher.launch(suggestedFileName) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_pdf_button")
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(str(R.string.save_pdf_device), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        FilledTonalButton(
                            onClick = { generateAndPerform { openPdfFile(it) } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_pdf_button")
                        ) {
                            Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(str(R.string.open_pdf), maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = { generateAndPerform { sharePdfFile(it) } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_pdf_button")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(str(R.string.share_pdf), maxLines = 1)
                        }
                    }

                    lastGeneratedFile?.let { file ->
                        Text(
                            text = "${str(R.string.pdf_generated_msg)}: ${file.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Ledger Table Header
        item {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = str(R.string.col_label),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1.6f)
                    )
                    Text(
                        text = str(R.string.col_debit),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = str(R.string.col_credit),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = str(R.string.col_balance),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1.1f)
                    )
                }
            }
        }

        if (ledger.entries.isEmpty()) {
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
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = str(R.string.empty_ledger),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(ledger.entries, key = { it.transaction.id }) { entry ->
                LedgerEntryRow(
                    entry = entry,
                    currency = currency,
                    onClick = { onEditTransaction(entry.transaction) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun LedgerMetricCol(
    label: String,
    value: String,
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
            text = value,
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

@Composable
private fun LedgerEntryRow(
    entry: LedgerEntry,
    currency: CurrencyCode,
    onClick: () -> Unit
) {
    val resources = LocalAppResources.current
    val language = LocalAppLanguage.current
    val financeColors = LocalFinanceColors.current
    val tx = entry.transaction

    val catLabel = if (tx.type == TransactionType.INCOME) {
        resources.incomeCategoryLabel(tx.incomeCategory ?: IncomeCategory.SALARY)
    } else {
        resources.expenseCategoryLabel(tx.expenseCategory ?: ExpenseCategory.ADJUSTMENT)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1.6f)) {
            Text(
                text = catLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (tx.description.isNotBlank()) {
                Text(
                    text = tx.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${DateFormatting.formatCompactDate(tx.timestampMillis)} • ${
                    resources.holdingModeLabel(tx.holdingMode)
                }",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = if (entry.debit > 0.0) MoneyFormatter.format(entry.debit, currency, language) else "—",
            style = MonoAmountStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
            color = if (entry.debit > 0.0) financeColors.expense else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = if (entry.credit > 0.0) MoneyFormatter.format(entry.credit, currency, language) else "—",
            style = MonoAmountStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
            color = if (entry.credit > 0.0) financeColors.income else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = MoneyFormatter.format(entry.runningBalance, currency, language, showSign = true),
            style = MonoAmountStyle.copy(
                fontSize = MaterialTheme.typography.labelSmall.fontSize,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.1f)
        )
    }
}
