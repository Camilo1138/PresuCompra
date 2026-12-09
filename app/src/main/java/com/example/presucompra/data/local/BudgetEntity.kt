package com.example.presucompra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val id: Int = 1,
    val totalAmount: Double = 100.0,
    val period: String = "Semanal",
    val spentAmount: Double = 0.0,
    val updatedAt: Long = System.currentTimeMillis()
)
