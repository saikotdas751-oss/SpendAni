package com.sid.spendani.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sid.spendani.R
import com.sid.spendani.data.Categories
import com.sid.spendani.data.TransactionType
import com.sid.spendani.ui.components.EmptyState
import com.sid.spendani.ui.components.ErrorState
import com.sid.spendani.ui.components.LoadingState
import com.sid.spendani.ui.components.NeonCard
import com.sid.spendani.ui.components.TransactionRow
import com.sid.spendani.ui.components.neonTitleStyle
import com.sid.spendani.util.currentLocale

@Composable
fun TransactionsScreen(
    state: TransactionsUiState,
    onQuery: (String) -> Unit,
    onType: (TransactionType?) -> Unit,
    onCategory: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onOpen: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = currentLocale()
    val context = LocalContext.current
    val filters = state.filters

    val filtered = remember(state.all, filters, locale) {
        val q = filters.query.trim()
        state.all.filter { tx ->
            (filters.type == null || tx.type == filters.type) &&
                (filters.categoryId == null || tx.categoryId == filters.categoryId) &&
                (q.isEmpty() ||
                    tx.note.contains(q, ignoreCase = true) ||
                    context.getString(Categories.find(tx.categoryId).nameRes).contains(q, ignoreCase = true) ||
                    tx.amount.toString().contains(q))
        }
    }

    Column(modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.history_title), style = neonTitleStyle(MaterialTheme.typography.headlineMedium))
            OutlinedTextField(
                value = filters.query,
                onValueChange = onQuery,
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (filters.query.isNotEmpty()) {
                        IconButton(onClick = { onQuery("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.cd_clear))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = filters.type == null, onClick = { onType(null) }, label = { Text(stringResource(R.string.all)) })
                }
                item {
                    FilterChip(
                        selected = filters.type == TransactionType.INCOME,
                        onClick = { onType(TransactionType.INCOME) },
                        label = { Text(stringResource(R.string.income)) },
                    )
                }
                item {
                    FilterChip(
                        selected = filters.type == TransactionType.EXPENSE,
                        onClick = { onType(TransactionType.EXPENSE) },
                        label = { Text(stringResource(R.string.expense)) },
                    )
                }
            }
            val visibleCategories = if (filters.type == null) Categories.all else Categories.forType(filters.type)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visibleCategories, key = { it.id }) { category ->
                    FilterChip(
                        selected = filters.categoryId == category.id,
                        onClick = { onCategory(if (filters.categoryId == category.id) null else category.id) },
                        label = { Text(stringResource(category.nameRes)) },
                        leadingIcon = {
                            Icon(category.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                    )
                }
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            val error = state.error
            when {
                state.loading -> LoadingState()
                error != null -> ErrorState(stringResource(R.string.error_load, error), onRetry)
                filtered.isEmpty() -> Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    EmptyState(stringResource(if (state.all.isEmpty()) R.string.dash_no_tx else R.string.history_empty))
                    if (filters.active) {
                        TextButton(onClick = onClearFilters) { Text(stringResource(R.string.clear_filters)) }
                    }
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    item {
                        NeonCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(8.dp)) {
                                filtered.forEach { tx ->
                                    TransactionRow(tx, locale) { onOpen(tx.id) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
