package com.sid.spendani.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sid.spendani.R
import com.sid.spendani.data.Categories
import com.sid.spendani.data.Transaction
import com.sid.spendani.data.TransactionType
import com.sid.spendani.ui.components.LoadingState
import com.sid.spendani.ui.components.neonTitleStyle
import com.sid.spendani.ui.theme.NeonColors
import com.sid.spendani.util.CURRENCY_SYMBOL
import com.sid.spendani.util.currentLocale
import com.sid.spendani.util.formatDate
import com.sid.spendani.util.formatPlain
import com.sid.spendani.util.fromPickerMillis
import com.sid.spendani.util.parseAmount
import com.sid.spendani.util.startOfTodayMillis
import com.sid.spendani.util.toPickerMillis

/** Add (id == null) or edit/delete (id != null) a transaction. */
@Composable
fun TransactionEditScreen(
    id: String?,
    state: TransactionsUiState,
    onSave: (Transaction) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val existing = id?.let { wanted -> state.all.firstOrNull { it.id == wanted } }
    when {
        id != null && existing == null && state.loading -> LoadingState(modifier)
        id != null && existing == null -> Column(modifier.fillMaxSize().padding(16.dp)) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.tx_not_found), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        else -> TransactionForm(existing, onSave, onDelete, onBack, modifier)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TransactionForm(
    existing: Transaction?,
    onSave: (Transaction) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = currentLocale()
    var type by rememberSaveable { mutableStateOf(existing?.type ?: TransactionType.EXPENSE) }
    var amountText by rememberSaveable { mutableStateOf(existing?.amount?.let { formatPlain(it) } ?: "") }
    var categoryId by rememberSaveable {
        mutableStateOf(existing?.categoryId ?: Categories.forType(TransactionType.EXPENSE).first().id)
    }
    var note by rememberSaveable { mutableStateOf(existing?.note ?: "") }
    var dateMillis by rememberSaveable { mutableStateOf(existing?.dateMillis ?: startOfTodayMillis()) }
    var amountError by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Text(
                stringResource(if (existing == null) R.string.add_transaction else R.string.edit_transaction),
                style = neonTitleStyle(MaterialTheme.typography.headlineSmall),
                modifier = Modifier.weight(1f),
            )
            if (existing != null) {
                IconButton(onClick = { showDelete = true }) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete), tint = NeonColors.Expense)
                }
            }
        }

        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            TransactionType.entries.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = type == option,
                    onClick = {
                        type = option
                        if (Categories.find(categoryId).type != option) {
                            categoryId = Categories.forType(option).first().id
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = TransactionType.entries.size),
                    label = {
                        Text(stringResource(if (option == TransactionType.INCOME) R.string.income else R.string.expense))
                    },
                )
            }
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { input ->
                amountText = input.filter { it.isDigit() || it == '.' }
                amountError = false
            },
            label = { Text(stringResource(R.string.field_amount)) },
            prefix = { Text(CURRENCY_SYMBOL) },
            singleLine = true,
            isError = amountError,
            supportingText = if (amountError) ({ Text(stringResource(R.string.err_amount)) }) else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        Text(stringResource(R.string.field_category), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Categories.forType(type).forEach { category ->
                FilterChip(
                    selected = categoryId == category.id,
                    onClick = { categoryId = category.id },
                    label = { Text(stringResource(category.nameRes)) },
                    leadingIcon = { Icon(category.icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                )
            }
        }

        OutlinedButton(
            onClick = { showDatePicker = true },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                "  " + stringResource(R.string.field_date) + ": " + formatDate(dateMillis, locale),
                modifier = Modifier.weight(1f),
            )
        }

        OutlinedTextField(
            value = note,
            onValueChange = { if (it.length <= 200) note = it },
            label = { Text(stringResource(R.string.field_note)) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = {
                val amount = parseAmount(amountText)
                if (amount == null || amount <= 0) {
                    amountError = true
                } else {
                    onSave(
                        Transaction(
                            id = existing?.id.orEmpty(),
                            type = type,
                            amount = amount,
                            categoryId = categoryId,
                            note = note.trim(),
                            dateMillis = dateMillis,
                        )
                    )
                    onBack()
                }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text(stringResource(R.string.save)) }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = toPickerMillis(dateMillis))
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = fromPickerMillis(it) }
                    showDatePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) } },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showDelete && existing != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    onDelete(existing.id)
                    onBack()
                }) { Text(stringResource(R.string.delete), color = NeonColors.Expense) }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
