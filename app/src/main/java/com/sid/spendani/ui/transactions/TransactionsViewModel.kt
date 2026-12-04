package com.sid.spendani.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sid.spendani.data.Transaction
import com.sid.spendani.data.TransactionRepository
import com.sid.spendani.data.TransactionType
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Filters(
    val query: String = "",
    val type: TransactionType? = null,
    val categoryId: String? = null,
) {
    val active: Boolean get() = query.isNotBlank() || type != null || categoryId != null
}

data class TransactionsUiState(
    val loading: Boolean = true,
    val all: List<Transaction> = emptyList(),
    val error: String? = null,
    val filters: Filters = Filters(),
    val writeError: Boolean = false,
)

class TransactionsViewModel(private val repo: TransactionRepository) : ViewModel() {

    private val _state = MutableStateFlow(TransactionsUiState())
    val state: StateFlow<TransactionsUiState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        load()
    }

    fun load() {
        job?.cancel()
        _state.update { it.copy(loading = true, error = null) }
        job = viewModelScope.launch {
            repo.observe()
                .catch { e ->
                    _state.update { it.copy(loading = false, error = e.message ?: e.javaClass.simpleName) }
                }
                .collect { list ->
                    _state.update { it.copy(loading = false, all = list, error = null) }
                }
        }
    }

    fun setQuery(query: String) = _state.update { it.copy(filters = it.filters.copy(query = query)) }

    fun setType(type: TransactionType?) =
        _state.update { it.copy(filters = it.filters.copy(type = type, categoryId = null)) }

    fun setCategory(categoryId: String?) =
        _state.update { it.copy(filters = it.filters.copy(categoryId = categoryId)) }

    fun clearFilters() = _state.update { it.copy(filters = Filters()) }

    fun save(tx: Transaction) = repo.save(tx) { _state.update { s -> s.copy(writeError = true) } }

    fun delete(id: String) = repo.delete(id) { _state.update { s -> s.copy(writeError = true) } }

    fun consumeWriteError() = _state.update { it.copy(writeError = false) }
}
