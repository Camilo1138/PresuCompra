package com.example.presucompra.feature_shopping.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presucompra.data.local.GroceryItemEntity
import com.example.presucompra.data.local.PresuCompraDao
import com.example.presucompra.data.local.ShoppingListEntity
import com.example.presucompra.feature_shopping.presentation.screen.DraftGroceryItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreateListViewModel @Inject constructor(
    private val dao: PresuCompraDao
) : ViewModel() {

    fun saveList(
        listName: String,
        budgetLimit: Double,
        items: List<DraftGroceryItem>,
        onSaved: (listId: String) -> Unit
    ) {
        viewModelScope.launch {
            val listId = UUID.randomUUID().toString()
            val listEntity = ShoppingListEntity(
                id = listId,
                name = listName.ifBlank { "Compra semanal" },
                budgetLimit = budgetLimit,
                createdAt = System.currentTimeMillis()
            )

            val itemEntities = items.map { item ->
                GroceryItemEntity(
                    id = UUID.randomUUID().toString(),
                    listId = listId,
                    name = item.name,
                    unitPrice = item.unitPrice,
                    quantity = item.quantity,
                    isEssential = item.isEssential,
                    isChecked = false
                )
            }

            dao.insertShoppingList(listEntity)
            dao.insertGroceryItems(itemEntities)

            onSaved(listId)
        }
    }
}
