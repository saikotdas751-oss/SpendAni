package com.sid.spendani.data

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.sid.spendani.R

enum class TransactionType(val key: String) {
    INCOME("income"),
    EXPENSE("expense");

    companion object {
        fun fromKey(key: String?): TransactionType = entries.firstOrNull { it.key == key } ?: EXPENSE
    }
}

data class Transaction(
    val id: String = "",
    val type: TransactionType,
    val amount: Double,
    val categoryId: String,
    val note: String = "",
    /** Start of the transaction's local day, epoch millis. */
    val dateMillis: Long,
)

data class Budget(
    val total: Double = 0.0,
    val categoryLimits: Map<String, Double> = emptyMap(),
)

data class SpendCategory(
    val id: String,
    val type: TransactionType,
    @StringRes val nameRes: Int,
    val icon: ImageVector,
    val color: Color,
)

object Categories {
    val expense = listOf(
        SpendCategory("food", TransactionType.EXPENSE, R.string.cat_food, Icons.Filled.Restaurant, Color(0xFFFF8A5C)),
        SpendCategory("transport", TransactionType.EXPENSE, R.string.cat_transport, Icons.Filled.DirectionsBus, Color(0xFF5CC8FF)),
        SpendCategory("shopping", TransactionType.EXPENSE, R.string.cat_shopping, Icons.Filled.ShoppingCart, Color(0xFFFF5CAD)),
        SpendCategory("bills", TransactionType.EXPENSE, R.string.cat_bills, Icons.Filled.Receipt, Color(0xFFFFC857)),
        SpendCategory("health", TransactionType.EXPENSE, R.string.cat_health, Icons.Filled.LocalHospital, Color(0xFFFF5C6C)),
        SpendCategory("education", TransactionType.EXPENSE, R.string.cat_education, Icons.Filled.School, Color(0xFF7C8CFF)),
        SpendCategory("entertainment", TransactionType.EXPENSE, R.string.cat_entertainment, Icons.Filled.Movie, Color(0xFFB06CFF)),
        SpendCategory("rent", TransactionType.EXPENSE, R.string.cat_rent, Icons.Filled.Home, Color(0xFF5CFFD6)),
        SpendCategory("other_expense", TransactionType.EXPENSE, R.string.cat_other_expense, Icons.Filled.MoreHoriz, Color(0xFF9A9AB5)),
    )

    val income = listOf(
        SpendCategory("salary", TransactionType.INCOME, R.string.cat_salary, Icons.Filled.Payments, Color(0xFF39FF88)),
        SpendCategory("business", TransactionType.INCOME, R.string.cat_business, Icons.Filled.Work, Color(0xFF5CC8FF)),
        SpendCategory("gift", TransactionType.INCOME, R.string.cat_gift, Icons.Filled.CardGiftcard, Color(0xFFFF5CAD)),
        SpendCategory("savings", TransactionType.INCOME, R.string.cat_savings, Icons.Filled.Savings, Color(0xFFFFC857)),
        SpendCategory("other_income", TransactionType.INCOME, R.string.cat_other_income, Icons.Filled.MoreHoriz, Color(0xFF9A9AB5)),
    )

    val all: List<SpendCategory> = expense + income

    fun forType(type: TransactionType): List<SpendCategory> =
        if (type == TransactionType.INCOME) income else expense

    fun find(id: String): SpendCategory = all.firstOrNull { it.id == id } ?: expense.last()
}
