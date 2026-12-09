package com.example.presucompra.feature_shopping.domain.model

data class ShoppingItem(
    val id: Int = 0,
    val stringId: String = "",
    val name: String,
    val price: Double,
    val quantity: Int,
    val isEssential: Boolean,
    val isChecked: Boolean
)
