package com.example.presucompra.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        BudgetEntity::class,
        ShoppingListEntity::class,
        GroceryItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PresuCompraDatabase : RoomDatabase() {
    abstract fun dao(): PresuCompraDao
}
