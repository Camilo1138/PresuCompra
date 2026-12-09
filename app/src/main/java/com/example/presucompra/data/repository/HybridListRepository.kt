package com.example.presucompra.data.repository

import com.example.presucompra.data.local.BudgetEntity
import com.example.presucompra.data.local.GroceryItemEntity
import com.example.presucompra.data.local.PresuCompraDao
import com.example.presucompra.data.local.ShoppingListEntity
import com.example.presucompra.data.remote.AuthRepository
import com.example.presucompra.data.remote.FirestoreSyncRepository
import com.example.presucompra.data.remote.model.CloudGroceryItem
import com.example.presucompra.data.remote.model.CloudShoppingList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class HybridListRepository @Inject constructor(
    private val dao: PresuCompraDao,
    private val authRepository: AuthRepository,
    private val firestoreSync: FirestoreSyncRepository
) {
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    val isProFlow: Flow<Boolean> = authRepository.observeCurrentUserProfile()
        .map { it?.isPro == true }

    fun observeShoppingLists(): Flow<List<ShoppingListEntity>> {
        return authRepository.observeCurrentUserProfile().flatMapLatest { userProfile ->
            val isPro = userProfile?.isPro == true
            if (isPro && userProfile != null && userProfile.uid.isNotBlank()) {
                // Usuario Pro: Lee desde Firestore (listas propias o de hogar) y actualiza Room
                firestoreSync.observeCloudShoppingLists(userProfile.uid, userProfile.familyId)
                    .map { cloudLists ->
                        val entities = cloudLists.map { it.toEntity() }
                        repositoryScope.launch {
                            entities.forEach { dao.insertShoppingList(it) }
                        }
                        entities
                    }
            } else {
                // Usuario Gratuito: Exclusivamente en Room local
                dao.observeAllLists()
            }
        }
    }

    fun observeGroceryItems(listId: String): Flow<List<GroceryItemEntity>> {
        return authRepository.observeCurrentUserProfile().flatMapLatest { userProfile ->
            val isPro = userProfile?.isPro == true
            if (isPro && userProfile != null && userProfile.uid.isNotBlank()) {
                firestoreSync.observeCloudGroceryItems(listId)
                    .map { cloudItems ->
                        val entities = cloudItems.map { it.toEntity() }
                        repositoryScope.launch {
                            entities.forEach { dao.insertGroceryItem(it) }
                        }
                        entities
                    }
            } else {
                dao.observeItemsByListId(listId)
            }
        }
    }

    fun observeBudget(): Flow<BudgetEntity?> {
        return dao.observeBudget(1)
    }

    suspend fun saveShoppingList(list: ShoppingListEntity, items: List<GroceryItemEntity>) {
        val currentUserProfile = authRepository.observeCurrentUserProfile().firstOrNull()
        val isPro = currentUserProfile?.isPro == true

        // 1. Guardado Local-First en Room
        dao.insertShoppingList(list)
        dao.insertGroceryItems(items)

        // 2. Si el usuario es Pro, guarda en Firestore a través de FirestoreSyncRepository
        if (isPro && currentUserProfile != null && currentUserProfile.uid.isNotBlank()) {
            val cloudList = list.toCloud(
                ownerUid = currentUserProfile.uid,
                familyId = currentUserProfile.familyId
            )
            val cloudItems = items.map { it.toCloud(updatedByUid = currentUserProfile.uid) }
            firestoreSync.saveCloudShoppingList(cloudList, cloudItems)
        }
    }

    suspend fun saveBudget(budget: BudgetEntity) {
        dao.insertBudget(budget)
    }

    suspend fun toggleItemCheck(listId: String, itemId: String, isChecked: Boolean) {
        val currentUserProfile = authRepository.observeCurrentUserProfile().firstOrNull()
        val isPro = currentUserProfile?.isPro == true

        if (isPro && currentUserProfile != null && currentUserProfile.uid.isNotBlank()) {
            firestoreSync.toggleCloudItemCheck(
                listId = listId,
                itemId = itemId,
                isChecked = isChecked,
                updatedByUid = currentUserProfile.uid
            )
        }
    }

    // ─────────────────────────────────────────────
    // Mapeadores entre entidades Room y Firestore Models
    // ─────────────────────────────────────────────

    private fun ShoppingListEntity.toCloud(ownerUid: String, familyId: String?): CloudShoppingList {
        return CloudShoppingList(
            listId = id,
            name = name,
            budgetLimit = budgetLimit,
            ownerUid = ownerUid,
            familyId = familyId,
            isCompleted = false,
            createdAt = createdAt
        )
    }

    private fun GroceryItemEntity.toCloud(updatedByUid: String): CloudGroceryItem {
        return CloudGroceryItem(
            itemId = id,
            listId = listId,
            name = name,
            unitPrice = unitPrice,
            quantity = quantity,
            isEssential = isEssential,
            isChecked = isChecked,
            updatedByUid = updatedByUid
        )
    }

    private fun CloudShoppingList.toEntity(): ShoppingListEntity {
        return ShoppingListEntity(
            id = listId,
            name = name,
            budgetLimit = budgetLimit,
            isShared = !familyId.isNullOrBlank(),
            createdAt = createdAt
        )
    }

    private fun CloudGroceryItem.toEntity(): GroceryItemEntity {
        return GroceryItemEntity(
            id = itemId,
            listId = listId,
            name = name,
            unitPrice = unitPrice,
            quantity = quantity,
            isEssential = isEssential,
            isChecked = isChecked
        )
    }
}
