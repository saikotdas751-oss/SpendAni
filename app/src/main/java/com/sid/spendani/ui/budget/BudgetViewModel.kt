package com.sid.spendani.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sid.spendani.data.Budget
import com.sid.spendani.data.BudgetRepository
import com.sid.spendani.data.TransactionRepository
import com.sid.spendani.util.expensesByCategory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.YearMonth

data class BudgetUiState(
    val month: YearMonth = YearMonth.now(),
    val budget: Budget = Budget(),
    val spentByCategory: Map<String, Double> = emptyMap(),
    val loading: Boolean = true,
    val error: String? = null,
) {
    val totalSpent: Double get() = spentByCategory.values.sum()
}

/** Manages the budget for the current calendar month. */
@OptIn(ExperimentalCoroutinesApi::class)
class BudgetViewModel(
    private val budgets: BudgetRepository,
    private val transactions: TransactionRepository,
) : ViewModel() {

    private val reload = MutableStateFlow(0)

    val state: StateFlow<BudgetUiState> = reload
        .flatMapLatest {
            val month = YearMonth.now()
            combine(budgets.observe(month.toString()), transactions.observe()) { budget, txs ->
                BudgetUiState(
                    month = month,
                    budget = budget,
                    spentByCategory = expensesByCategory(txs, month),
                    loading = false,
                )
            }.catch { e ->
                emit(BudgetUiState(month = month, loading = false, error = e.message ?: e.javaClass.simpleName))
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetUiState())

    private val _saveFailed = MutableStateFlow(false)
    val saveFailed: StateFlow<Boolean> = _saveFailed.asStateFlow()

    fun retry() = reload.update { it + 1 }

    fun consumeSaveFailed() {
        _saveFailed.value = false
    }

    /** Pass null to remove the total budget. */
    fun setTotal(amount: Double?) = update { it.copy(total = amount ?: 0.0) }

    /** Pass null to remove the category limit. */
    fun setCategoryLimit(categoryId: String, amount: Double?) = update { budget ->
        val limits = budget.categoryLimits.toMutableMap()
        if (amount == null) limits.remove(categoryId) else limits[categoryId] = amount
        budget.copy(categoryLimits = limits)
    }

    private fun update(transform: (Budget) -> Budget) {
        val current = state.value
        budgets.save(current.month.toString(), transform(current.budget)) { _saveFailed.value = true }
    }
}
