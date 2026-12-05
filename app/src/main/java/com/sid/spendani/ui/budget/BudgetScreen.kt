package com.sid.spendani.ui.budget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sid.spendani.R
import com.sid.spendani.data.Categories
import com.sid.spendani.ui.components.AmountDialog
import com.sid.spendani.ui.components.BudgetBar
import com.sid.spendani.ui.components.CategoryBubble
import com.sid.spendani.ui.components.ErrorState
import com.sid.spendani.ui.components.LoadingState
import com.sid.spendani.ui.components.NeonCard
import com.sid.spendani.ui.components.neonTitleStyle
import com.sid.spendani.ui.theme.NeonColors
import com.sid.spendani.util.currentLocale
import com.sid.spendani.util.formatMoney
import com.sid.spendani.util.formatMonth

@Composable
fun BudgetScreen(
    state: BudgetUiState,
    onSetTotal: (Double?) -> Unit,
    onSetCategoryLimit: (String, Double?) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = currentLocale()
    var editTotal by remember { mutableStateOf(false) }
    var editCategoryId by remember { mutableStateOf<String?>(null) }

    Box(modifier.fillMaxSize()) {
        val error = state.error
        when {
            state.loading -> LoadingState()
            error != null -> ErrorState(stringResource(R.string.error_load, error), onRetry)
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Column {
                        Text(stringResource(R.string.budget_title), style = neonTitleStyle(MaterialTheme.typography.headlineMedium))
                        Text(
                            formatMonth(state.month, locale),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item {
                    val total = state.budget.total
                    val spent = state.totalSpent
                    NeonCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(stringResource(R.string.budget_total), style = MaterialTheme.typography.titleMedium)
                            if (total > 0) {
                                BudgetBar(spent, total)
                                Text(
                                    stringResource(R.string.budget_spent, formatMoney(spent, locale), formatMoney(total, locale)),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                if (spent > total) {
                                    Text(
                                        stringResource(R.string.budget_over, formatMoney(spent - total, locale)),
                                        color = NeonColors.Expense,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                } else {
                                    Text(
                                        stringResource(R.string.budget_remaining, formatMoney(total - spent, locale)),
                                        color = NeonColors.Income,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            } else {
                                Text(
                                    stringResource(R.string.budget_none),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Button(
                                onClick = { editTotal = true },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(if (total > 0) R.string.budget_edit_total else R.string.budget_set_total))
                            }
                        }
                    }
                }

                item {
                    Text(stringResource(R.string.budget_category_limits), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                }

                item {
                    NeonCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(8.dp)) {
                            Categories.expense.forEach { category ->
                                val limit = state.budget.categoryLimits[category.id] ?: 0.0
                                val spent = state.spentByCategory[category.id] ?: 0.0
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { editCategoryId = category.id }
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CategoryBubble(category, size = 40.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(stringResource(category.nameRes), style = MaterialTheme.typography.titleSmall)
                                        if (limit > 0) {
                                            BudgetBar(spent, limit)
                                            Text(
                                                stringResource(R.string.budget_limit_of, formatMoney(spent, locale), formatMoney(limit, locale)),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (spent >= limit) NeonColors.Expense else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        } else {
                                            Text(
                                                stringResource(R.string.budget_no_limit, formatMoney(spent, locale)),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editTotal) {
        AmountDialog(
            title = stringResource(R.string.budget_total),
            initial = state.budget.total.takeIf { it > 0 },
            hint = stringResource(R.string.budget_leave_empty),
            onDismiss = { editTotal = false },
            onConfirm = { value ->
                onSetTotal(value)
                editTotal = false
            },
        )
    }

    editCategoryId?.let { id ->
        val category = Categories.find(id)
        AmountDialog(
            title = stringResource(R.string.budget_limit_for, stringResource(category.nameRes)),
            initial = state.budget.categoryLimits[id],
            hint = stringResource(R.string.budget_leave_empty),
            onDismiss = { editCategoryId = null },
            onConfirm = { value ->
                onSetCategoryLimit(id, value)
                editCategoryId = null
            },
        )
    }
}
