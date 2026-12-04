package com.sid.spendani.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sid.spendani.FirebaseServices
import com.sid.spendani.ui.auth.AuthViewModel
import com.sid.spendani.ui.budget.BudgetViewModel
import com.sid.spendani.ui.transactions.TransactionsViewModel

class AppViewModelFactory(private val services: FirebaseServices) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(services.auth) as T
        modelClass.isAssignableFrom(TransactionsViewModel::class.java) ->
            TransactionsViewModel(services.transactions) as T
        modelClass.isAssignableFrom(BudgetViewModel::class.java) ->
            BudgetViewModel(services.budgets, services.transactions) as T
        else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
