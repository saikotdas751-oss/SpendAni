package com.sid.spendani.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sid.spendani.R
import com.sid.spendani.data.Categories
import com.sid.spendani.ui.budget.BudgetUiState
import com.sid.spendani.ui.components.AppLogo
import com.sid.spendani.ui.components.BudgetBar
import com.sid.spendani.ui.components.CategoryBubble
import com.sid.spendani.ui.components.EmptyState
import com.sid.spendani.ui.components.ErrorState
import com.sid.spendani.ui.components.LoadingState
import com.sid.spendani.ui.components.NeonBorder
import com.sid.spendani.ui.components.NeonCard
import com.sid.spendani.ui.components.SectionTitle
import com.sid.spendani.ui.components.TransactionRow
import com.sid.spendani.ui.components.neonTitleStyle
import com.sid.spendani.ui.theme.NeonColors
import com.sid.spendani.ui.transactions.TransactionsUiState
import com.sid.spendani.util.computeSummary
import com.sid.spendani.util.currentLocale
import com.sid.spendani.util.formatMoney
import com.sid.spendani.util.formatMonth
import java.time.YearMonth

@Composable
fun DashboardScreen(
    state: TransactionsUiState,
    budget: BudgetUiState,
    onOpenTransaction: (String) -> Unit,
    onSeeAll: () -> Unit,
    onOpenBudget: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = currentLocale()
    val month = YearMonth.now()
    val summary = remember(state.all) { computeSummary(state.all, month) }

    Box(modifier.fillMaxSize()) {
        val error = state.error
        when {
            state.loading -> LoadingState()
            error != null -> ErrorState(stringResource(R.string.error_load, error), onRetry)
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppLogo(size = 52.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(stringResource(R.string.app_name), style = neonTitleStyle(MaterialTheme.typography.headlineMedium))
                            Text(
                                stringResource(R.string.tagline),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item {
                    val shape = RoundedCornerShape(28.dp)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(Brush.linearGradient(listOf(Color(0xFF8A0F25), Color(0xFF14030A))))
                            .border(1.dp, NeonBorder, shape)
                            .padding(24.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(stringResource(R.string.dash_balance), style = MaterialTheme.typography.labelLarge, color = NeonColors.TextPrimary.copy(alpha = 0.75f))
                            Text(
                                formatMoney(summary.balance, locale),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (summary.balance >= 0) NeonColors.Income else NeonColors.Expense,
                            )
                            Text(formatMonth(month, locale), style = MaterialTheme.typography.bodySmall, color = NeonColors.TextPrimary.copy(alpha = 0.6f))
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(stringResource(R.string.income), formatMoney(summary.monthIncome, locale), NeonColors.Income, Icons.Filled.ArrowDownward, Modifier.weight(1f))
                        StatTile(stringResource(R.string.expense), formatMoney(summary.monthExpense, locale), NeonColors.Expense, Icons.Filled.ArrowUpward, Modifier.weight(1f))
                    }
                }

                item {
                    NeonCard(Modifier.fillMaxWidth(), onClick = onOpenBudget) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(stringResource(R.string.dash_budget), style = MaterialTheme.typography.titleMedium)
                            val total = budget.budget.total
                            if (total > 0) {
                                BudgetBar(summary.monthExpense, total)
                                Text(
                                    stringResource(R.string.dash_budget_spent, formatMoney(summary.monthExpense, locale), formatMoney(total, locale)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Text(
                                    stringResource(R.string.dash_no_budget),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(stringResource(R.string.dash_set_budget), color = NeonColors.RedSoft, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                if (summary.topCategories.isNotEmpty()) {
                    item {
                        NeonCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(stringResource(R.string.dash_top_categories), style = MaterialTheme.typography.titleMedium)
                                summary.topCategories.take(4).forEach { (categoryId, amount) ->
                                    val category = Categories.find(categoryId)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CategoryBubble(category, size = 36.dp)
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row {
                                                Text(stringResource(category.nameRes), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                                Text(formatMoney(amount, locale), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            }
                                            BudgetBar(amount, summary.monthExpense)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    SectionTitle(stringResource(R.string.dash_recent)) {
                        TextButton(onClick = onSeeAll) { Text(stringResource(R.string.dash_see_all)) }
                    }
                }
                if (state.all.isEmpty()) {
                    item { EmptyState(stringResource(R.string.dash_no_tx)) }
                } else {
                    items(state.all.take(5), key = { it.id }) { tx ->
                        TransactionRow(tx, locale) { onOpenTransaction(tx.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, color: Color, icon: ImageVector, modifier: Modifier = Modifier) {
    NeonCard(modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
            Text(stringResource(R.string.dash_this_month), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
