package com.sid.spendani.util

import com.sid.spendani.data.Transaction
import com.sid.spendani.data.TransactionType
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

data class Summary(
    val balance: Double,
    val monthIncome: Double,
    val monthExpense: Double,
    /** Expense categories this month, largest first. */
    val topCategories: List<Pair<String, Double>>,
)

fun Transaction.yearMonth(): YearMonth =
    YearMonth.from(Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()))

fun expensesByCategory(list: List<Transaction>, month: YearMonth): Map<String, Double> =
    list.filter { it.type == TransactionType.EXPENSE && it.yearMonth() == month }
        .groupBy { it.categoryId }
        .mapValues { (_, v) -> v.sumOf { it.amount } }

fun computeSummary(list: List<Transaction>, month: YearMonth): Summary {
    val income = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val expense = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val inMonth = list.filter { it.yearMonth() == month }
    return Summary(
        balance = income - expense,
        monthIncome = inMonth.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
        monthExpense = inMonth.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
        topCategories = expensesByCategory(list, month).entries
            .sortedByDescending { it.value }
            .map { it.key to it.value },
    )
}
