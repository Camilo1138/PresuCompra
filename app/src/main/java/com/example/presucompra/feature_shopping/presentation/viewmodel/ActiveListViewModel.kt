package com.example.presucompra.feature_shopping.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presucompra.data.local.GroceryItemEntity
import com.example.presucompra.data.local.PresuCompraDao
import com.example.presucompra.data.local.ShoppingListEntity
import com.example.presucompra.feature_shopping.domain.model.ShoppingItem
import com.example.presucompra.feature_shopping.presentation.model.ActiveListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ActiveListViewModel @Inject constructor(
    private val dao: PresuCompraDao
) : ViewModel() {

    private val activeListFlow: Flow<ShoppingListEntity?> = dao.observeMostRecentList()

    val uiState: StateFlow<ActiveListUiState> = activeListFlow.flatMapLatest { list ->
        if (list == null) {
            flowOf(ActiveListUiState(items = emptyList()))
        } else {
            dao.observeItemsByListId(list.id).map { items ->
                val domainItems = items.mapIndexed { index, entity ->
                    ShoppingItem(
                        id = index + 1,
                        stringId = entity.id,
                        name = entity.name,
                        price = entity.unitPrice,
                        quantity = entity.quantity,
                        isEssential = entity.isEssential,
                        isChecked = entity.isChecked
                    )
                }

                val totalSpent = items.filter { it.isChecked }.sumOf { it.unitPrice * it.quantity }
                val remainingBalance = list.budgetLimit - totalSpent

                ActiveListUiState(
                    listTitle = list.name,
                    currentListId = list.id,
                    budgetLimit = list.budgetLimit,
                    items = domainItems,
                    totalSpent = totalSpent,
                    remainingBalance = remainingBalance
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ActiveListUiState()
    )

    fun updateQuantity(itemId: Int, stringId: String, newQuantity: Int) {
        val validQuantity = newQuantity.coerceAtLeast(1)
        viewModelScope.launch {
            val state = uiState.value
            val item = state.items.firstOrNull { it.stringId == stringId || it.id == itemId } ?: return@launch
            val targetStringId = if (item.stringId.isNotBlank()) item.stringId else stringId
            val listId = state.currentListId.ifBlank { return@launch }

            dao.insertGroceryItem(
                GroceryItemEntity(
                    id = targetStringId,
                    listId = listId,
                    name = item.name,
                    unitPrice = item.price,
                    quantity = validQuantity,
                    isEssential = item.isEssential,
                    isChecked = item.isChecked
                )
            )
        }
    }

    fun updatePrice(itemId: Int, stringId: String, newPrice: Double) {
        val validPrice = newPrice.coerceAtLeast(0.0)
        viewModelScope.launch {
            val state = uiState.value
            val item = state.items.firstOrNull { it.stringId == stringId || it.id == itemId } ?: return@launch
            val targetStringId = if (item.stringId.isNotBlank()) item.stringId else stringId
            val listId = state.currentListId.ifBlank { return@launch }

            dao.insertGroceryItem(
                GroceryItemEntity(
                    id = targetStringId,
                    listId = listId,
                    name = item.name,
                    unitPrice = validPrice,
                    quantity = item.quantity,
                    isEssential = item.isEssential,
                    isChecked = item.isChecked
                )
            )
        }
    }

    fun toggleItemCheck(itemId: Int, stringId: String) {
        viewModelScope.launch {
            val state = uiState.value
            val item = state.items.firstOrNull { it.stringId == stringId || it.id == itemId } ?: return@launch
            val targetStringId = if (item.stringId.isNotBlank()) item.stringId else stringId
            val listId = state.currentListId.ifBlank { return@launch }

            dao.insertGroceryItem(
                GroceryItemEntity(
                    id = targetStringId,
                    listId = listId,
                    name = item.name,
                    unitPrice = item.price,
                    quantity = item.quantity,
                    isEssential = item.isEssential,
                    isChecked = !item.isChecked
                )
            )
        }
    }

    fun finishPurchase(onSuccess: (totalSpent: Double, budgetLimit: Double) -> Unit) {
        viewModelScope.launch {
            val state = uiState.value
            val listId = state.currentListId
            if (listId.isBlank()) {
                onSuccess(state.totalSpent, state.budgetLimit)
                return@launch
            }

            val totalSpent = state.totalSpent
            val budgetLimit = state.budgetLimit

            // Sumar al presupuesto gastado general
            dao.addSpentToBudget(totalSpent, 1)

            // Marcar lista como completada
            val listEntity = dao.getShoppingListById(listId)
            if (listEntity != null) {
                dao.insertShoppingList(listEntity.copy(isCompleted = true))
            }

            onSuccess(totalSpent, budgetLimit)
        }
    }
}
