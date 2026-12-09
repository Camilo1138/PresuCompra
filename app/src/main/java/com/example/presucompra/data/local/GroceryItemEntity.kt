package com.example.presucompra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grocery_items")
data class GroceryItemEntity(
    @PrimaryKey val id: String = java.util.UUID.randomUUID().toString(),
    val listId: String,
    val name: String,
    val unitPrice: Double = 0.0,
    val quantity: Int = 1,
    val isEssential: Boolean = true,
    val isChecked: Boolean = false
)
