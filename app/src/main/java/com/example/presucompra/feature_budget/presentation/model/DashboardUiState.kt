package com.example.presucompra.feature_budget.presentation.model

data class SavedListUiModel(
    val id: String,
    val title: String,
    val itemsCountText: String,
    val lastUpdatedText: String
) {
    val subtitle: String
        get() = "$itemsCountText • $lastUpdatedText"
}

data class DashboardUiState(
    val userNameInitials: String = "PC",
    val welcomeFirstName: String = "Usuario",
    val avatarColorHex: String = "#D2E5B8",
    val currentMonthFormatted: String = "NOVIEMBRE",
    val period: String = "Semanal",
    val remainingBalance: String = "$100.00",
    val totalBudget: String = "$100.00",
    val totalSpent: String = "$0.00",
    val dailyBudgetSuggestion: String = "Puedes gastar $14.28 por día",
    val spentProgress: Float = 0.0f,
    val isOverBudget: Boolean = false,
    val savedLists: List<SavedListUiModel> = emptyList()
)
