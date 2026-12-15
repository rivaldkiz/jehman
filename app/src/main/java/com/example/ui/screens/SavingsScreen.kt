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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavingsEntryEntity
import com.example.data.local.SavingsVaultEntity
import com.example.data.local.SavingsVaultWithEntries
import com.example.model.CurrencyCode
import com.example.model.MoneyFormatter
import com.example.ui.JehmanUiState
import com.example.ui.localization.DateFormatting
import com.example.ui.localization.LocalAppLanguage
import com.example.ui.localization.str
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MonoAmountStyle

@Composable
fun SavingsScreen(
    uiState: JehmanUiState,
    onCreateOrUpdateVault: (
        existing: SavingsVaultEntity?,
        name: String,
        targetAmount: Double,
        includeInAvailable: Boolean
    ) -> Unit,
    onToggleVaultIntegration: (vaultId: Long, include: Boolean) -> Unit,
    onDeleteVault: (SavingsVaultEntity) -> Unit,
    onAddMovement: (vaultId: Long, amount: Double, isDeposit: Boolean, note: String) -> Unit,
    onDeleteEntry: (SavingsEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val currency = uiState.preferences.activeCurrency
    val financeColors = LocalFinanceColors.current

    var showVaultEditor by remember { mutableStateOf(false) }
    var editingVault by remember { mutableStateOf<SavingsVaultEntity?>(null) }
    var movementDialogState by remember { mutableStateOf<Pair<SavingsVaultEntity, Boolean>?>(null) }

    val isolatedTotal = uiState.availableBreakdown.isolatedSavings
    val integratedTotal = uiState.availableBreakdown.integratedSavings
    val totalSavings = isolatedTotal + integratedTotal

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
                    text = str(R.string.savings_title),
                    style = MaterialTheme.typography.headlineSmall
                )
                Button(
                    onClick = {
                        editingVault = null
                        showVaultEditor = true
                    },
                    modifier = Modifier.testTag("new_vault_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(str(R.string.new_vault))
                }
            }
        }

        // Savings Summary Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, financeColors.savings.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = str(R.string.total_savings),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = MoneyFormatter.format(totalSavings, currency, language),
                        style = MonoAmountStyle.copy(
                            fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                            fontWeight = FontWeight.Bold
                        ),
                        color = financeColors.savings
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = str(R.string.isolated_savings_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = MoneyFormatter.format(isolatedTotal, currency, language),
                                    style = MonoAmountStyle.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = financeColors.savingsContainer
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = str(R.string.integrated_savings_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = financeColors.savings
                                )
                                Text(
                                    text = MoneyFormatter.format(integratedTotal, currency, language),
                                    style = MonoAmountStyle.copy(fontWeight = FontWeight.Bold),
                                    color = financeColors.savings
                                )
                            }
                        }
                    }
                }
            }
        }

        // Isolation Notice Banner
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = str(R.string.savings_isolation_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        if (uiState.savingsVaults.isEmpty()) {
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
                            imageVector = Icons.Outlined.Savings,
                            contentDescription = null,
                            tint = financeColors.savings,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = str(R.string.empty_savings),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.savingsVaults, key = { it.vault.id }) { vaultWithEntries ->
                SavingsVaultCard(
                    vaultWithEntries = vaultWithEntries,
                    currency = currency,
                    onToggleIntegration = { include ->
                        onToggleVaultIntegration(vaultWithEntries.vault.id, include)
                    },
                    onDeposit = { movementDialogState = vaultWithEntries.vault to true },
                    onWithdraw = { movementDialogState = vaultWithEntries.vault to false },
                    onEdit = {
                        editingVault = vaultWithEntries.vault
                        showVaultEditor = true
                    },
                    onDelete = { onDeleteVault(vaultWithEntries.vault) },
                    onDeleteEntry = onDeleteEntry
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showVaultEditor) {
        VaultEditorSheet(
            existingVault = editingVault,
            currency = currency,
            onDismiss = { showVaultEditor = false },
            onSave = { name, target, include ->
                onCreateOrUpdateVault(editingVault, name, target, include)
                showVaultEditor = false
            }
        )
    }

    movementDialogState?.let { (vault, isDeposit) ->
        SavingsMovementDialog(
            vault = vault,
            isDeposit = isDeposit,
            currency = currency,
            onDismiss = { movementDialogState = null },
            onConfirm = { amount, note ->
                onAddMovement(vault.id, amount, isDeposit, note)
                movementDialogState = null
            }
        )
    }
}

@Composable
private fun SavingsVaultCard(
    vaultWithEntries: SavingsVaultWithEntries,
    currency: CurrencyCode,
    onToggleIntegration: (Boolean) -> Unit,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDeleteEntry: (SavingsEntryEntity) -> Unit
) {
    val language = LocalAppLanguage.current
    val financeColors = LocalFinanceColors.current
    val vault = vaultWithEntries.vault
    val current = vaultWithEntries.currentAmount
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.testTag("savings_vault_card_${vault.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vault.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = MoneyFormatter.format(current, currency, language),
                        style = MonoAmountStyle.copy(
                            fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                            fontWeight = FontWeight.Bold
                        ),
                        color = financeColors.savings
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.minimumInteractiveComponentSize()) {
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

            if (vault.targetAmount > 0.0) {
                val progress = (current / vault.targetAmount).toFloat().coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = financeColors.savings,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "${(progress * 100).toInt()}% • ${
                            MoneyFormatter.format(vault.targetAmount, currency, language)
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = str(R.string.include_in_available),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = vault.includeInAvailableBalance,
                        onCheckedChange = onToggleIntegration,
                        modifier = Modifier.testTag("vault_integration_switch_${vault.id}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDeposit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = financeColors.income,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vault_deposit_button_${vault.id}")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(str(R.string.deposit))
                }
                FilledTonalButton(
                    onClick = onWithdraw,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vault_withdraw_button_${vault.id}")
                ) {
                    Icon(Icons.Outlined.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(str(R.string.withdraw))
                }
            }

            val recentEntries = vaultWithEntries.entries
                .sortedByDescending { it.timestampMillis }
                .take(4)
            if (recentEntries.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Text(
                    text = str(R.string.vault_history),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                recentEntries.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.note.ifBlank {
                                    if (entry.amount >= 0) str(R.string.deposit) else str(R.string.withdraw)
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = DateFormatting.formatDate(entry.timestampMillis, language),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = MoneyFormatter.format(entry.amount, currency, language, showSign = true),
                                style = MonoAmountStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                                color = if (entry.amount >= 0) financeColors.income else financeColors.expense
                            )
                            IconButton(
                                onClick = { onDeleteEntry(entry) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = str(R.string.delete),
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VaultEditorSheet(
    existingVault: SavingsVaultEntity?,
    currency: CurrencyCode,
    onDismiss: () -> Unit,
    onSave: (name: String, targetAmount: Double, includeInAvailable: Boolean) -> Unit
) {
    var name by remember(existingVault) { mutableStateOf(existingVault?.name ?: "") }
    var targetText by remember(existingVault) {
        mutableStateOf(
            existingVault?.takeIf { it.targetAmount > 0.0 }?.let {
                if (currency.decimals == 0) it.targetAmount.toLong().toString() else it.targetAmount.toString()
            } ?: ""
        )
    }
    var includeInAvailable by remember(existingVault) {
        mutableStateOf(existingVault?.includeInAvailableBalance ?: false)
    }
    var nameError by remember { mutableStateOf(false) }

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
                text = if (existingVault == null) str(R.string.new_vault) else str(R.string.edit_vault),
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text(str(R.string.vault_name)) },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text(str(R.string.required_field)) }
                } else null,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vault_name_input")
            )

            OutlinedTextField(
                value = targetText,
                onValueChange = { targetText = it },
                label = { Text("${str(R.string.target_optional)} (${currency.symbol})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = str(R.string.include_in_available),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = includeInAvailable,
                        onCheckedChange = { includeInAvailable = it }
                    )
                }
            }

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
                        if (name.isBlank()) {
                            nameError = true
                        } else {
                            val target = MoneyFormatter.parseAmount(targetText, currency) ?: 0.0
                            onSave(name, target, includeInAvailable)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_vault_button")
                ) {
                    Text(str(R.string.save))
                }
            }
        }
    }
}

@Composable
private fun SavingsMovementDialog(
    vault: SavingsVaultEntity,
    isDeposit: Boolean,
    currency: CurrencyCode,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, note: String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("${if (isDeposit) str(R.string.deposit) else str(R.string.withdraw)} • ${vault.name}")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("savings_movement_amount_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(str(R.string.note_optional)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = MoneyFormatter.parseAmount(amountText, currency)
                    if (parsed == null) {
                        amountError = true
                    } else {
                        onConfirm(parsed, note)
                    }
                },
                modifier = Modifier.testTag("confirm_savings_movement_button")
            ) {
                Text(str(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(str(R.string.cancel))
            }
        }
    )
}
