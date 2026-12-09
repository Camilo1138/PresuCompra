package com.example.presucompra.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PresuCompraDao {

    // ─────────────────────────────────────────────
    // User Profile
    // ─────────────────────────────────────────────

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    fun observeUserProfile(id: Int = 1): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getUserProfile(id: Int = 1): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfileEntity)

    // ─────────────────────────────────────────────
    // Budget
    // ─────────────────────────────────────────────

    @Query("SELECT * FROM budgets WHERE id = :id LIMIT 1")
    fun observeBudget(id: Int = 1): Flow<BudgetEntity?>

    @Query("SELECT * FROM budgets WHERE id = :id LIMIT 1")
    suspend fun getBudget(id: Int = 1): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: BudgetEntity)

    @Query("UPDATE budgets SET spentAmount = spentAmount + :purchaseTotal WHERE id = :id")
    suspend fun addSpentToBudget(purchaseTotal: Double, id: Int = 1)

    // ─────────────────────────────────────────────
    // Shopping Lists
    // ─────────────────────────────────────────────

    @Query("SELECT * FROM shopping_lists ORDER BY createdAt DESC")
    fun observeAllLists(): Flow<List<ShoppingListEntity>>

    @Query("SELECT * FROM shopping_lists ORDER BY createdAt DESC LIMIT 1")
    fun observeMostRecentList(): Flow<ShoppingListEntity?>

    @Query("SELECT * FROM shopping_lists WHERE id = :id LIMIT 1")
    suspend fun getShoppingListById(id: String): ShoppingListEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingList(list: ShoppingListEntity)

    @Query("DELETE FROM shopping_lists WHERE id = :listId")
    suspend fun deleteShoppingList(listId: String)

    // ─────────────────────────────────────────────
    // Grocery Items
    // ─────────────────────────────────────────────

    @Query("SELECT * FROM grocery_items WHERE listId = :listId")
    fun observeItemsByListId(listId: String): Flow<List<GroceryItemEntity>>

    @Query("SELECT * FROM grocery_items WHERE listId = :listId")
    suspend fun getItemsByListId(listId: String): List<GroceryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroceryItem(item: GroceryItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroceryItems(items: List<GroceryItemEntity>)

    @Query("DELETE FROM grocery_items WHERE id = :itemId")
    suspend fun deleteGroceryItem(itemId: String)

    @Query("DELETE FROM grocery_items WHERE listId = :listId")
    suspend fun deleteGroceryItemsByListId(listId: String)
}
