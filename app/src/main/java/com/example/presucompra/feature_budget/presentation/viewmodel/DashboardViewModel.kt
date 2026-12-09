package com.example.presucompra.feature_budget.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presucompra.data.local.PresuCompraDao
import com.example.presucompra.feature_budget.presentation.model.DashboardUiState
import com.example.presucompra.feature_budget.presentation.model.SavedListUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val dao: PresuCompraDao
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        dao.observeUserProfile(1),
        dao.observeBudget(1),
        dao.observeAllLists()
    ) { userProfile, budget, lists ->
        val name = userProfile?.name?.trim() ?: "Usuario"
        val initials = calculateInitials(name)
        val firstName = name.split("\\s+".toRegex()).firstOrNull() ?: "Usuario"
        val avatarHex = userProfile?.avatarColorHex ?: "#D2E5B8"

        val now = LocalDate.now()
        val monthName = now.month.getDisplayName(TextStyle.FULL, Locale("es", "ES")).uppercase()
        val period = budget?.period ?: "Semanal"

        val totalBudget = budget?.totalAmount ?: 100.0
        val spent = budget?.spentAmount ?: 0.0
        val remaining = totalBudget - spent
        val isOver = remaining < 0

        val progress = if (totalBudget > 0.0) (spent / totalBudget).toFloat().coerceIn(0f, 1f) else 0f

        val remainingDays = if (period.equals("Mensual", ignoreCase = true)) {
            (now.lengthOfMonth() - now.dayOfMonth + 1).coerceAtLeast(1)
        } else {
            (7 - now.dayOfWeek.value + 1).coerceAtLeast(1)
        }
        val dailyAmount = (remaining.coerceAtLeast(0.0)) / remainingDays
        val dailySuggestion = "Puedes gastar $${String.format(Locale.US, "%.2f", dailyAmount)} por día"

        val savedUiLists = lists.map { list ->
            SavedListUiModel(
                id = list.id,
                title = list.name,
                itemsCountText = if (list.isShared) "Lista compartida" else "Lista guardada",
                lastUpdatedText = "Reciente"
            )
        }

        DashboardUiState(
            userNameInitials = initials,
            welcomeFirstName = firstName,
            avatarColorHex = avatarHex,
            currentMonthFormatted = monthName,
            period = period,
            remainingBalance = String.format(Locale.US, "$%.2f", remaining),
            totalBudget = String.format(Locale.US, "$%.2f", totalBudget),
            totalSpent = String.format(Locale.US, "$%.2f", spent),
            dailyBudgetSuggestion = dailySuggestion,
            spentProgress = progress,
            isOverBudget = isOver,
            savedLists = savedUiLists
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    private fun calculateInitials(name: String): String {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return "PC"
        val parts = trimmed.split("\\s+".toRegex()).filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts[0].length >= 2 -> parts[0].take(2).uppercase()
            else -> parts[0].uppercase()
        }
    }
}
