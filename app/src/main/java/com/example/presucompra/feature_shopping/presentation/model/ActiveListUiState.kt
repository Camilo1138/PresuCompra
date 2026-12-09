package com.example.presucompra.feature_shopping.presentation.model

import com.example.presucompra.feature_shopping.domain.model.ShoppingItem

enum class BudgetStatus {
    SAFE,
    WARNING,
    EXCEEDED
}

data class ActiveListUiState(
    val listTitle: String = "Compra semanal",
    val currentListId: String = "",
    val budgetLimit: Double = 80.00,
    val items: List<ShoppingItem> = emptyList(),
    val totalSpent: Double = 0.0,
    val remainingBalance: Double = 80.00
) {
    val budgetStatus: BudgetStatus
        get() = when {
            totalSpent > budgetLimit -> BudgetStatus.EXCEEDED
            budgetLimit > 0 && totalSpent >= budgetLimit * 0.80 -> BudgetStatus.WARNING
            else -> BudgetStatus.SAFE
        }

    val progress: Float
        get() = when (budgetStatus) {
            BudgetStatus.EXCEEDED -> 1.0f
            else -> if (budgetLimit > 0) (totalSpent / budgetLimit).coerceIn(0.0, 1.0).toFloat() else 0f
        }

    val isOverBudget: Boolean
        get() = budgetStatus == BudgetStatus.EXCEEDED

    val overBudgetAmount: Double
        get() = (totalSpent - budgetLimit).coerceAtLeast(0.0)
}
