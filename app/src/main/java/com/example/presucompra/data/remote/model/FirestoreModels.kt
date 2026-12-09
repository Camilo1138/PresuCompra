package com.example.presucompra.data.remote.model

import com.google.firebase.firestore.PropertyName
import java.util.Locale

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val avatarColorHex: String = "#D2E5B8",
    @get:PropertyName("isPro") @set:PropertyName("isPro") var isPro: Boolean = false,
    val familyId: String? = null
)

data class MemberExpense(
    val name: String = "",
    val initials: String = "",
    val avatarColorHex: String = "#D2E5B8",
    val amountSpent: Double = 0.0,
    val tripsCount: Int = 0
)

data class FamilyGroup(
    val id: String = "",
    val familyId: String = "",
    val name: String = "",
    val inviteCode: String = "",
    val ownerId: String = "",
    val ownerUid: String = "",
    val memberIds: List<String> = emptyList(),
    val maxMembers: Int = 8,
    val budgetPeriod: String = "MONTHLY",
    val activePeriodKey: String = "",
    val memberExpenses: Map<String, MemberExpense> = emptyMap(),
    val createdAt: Long = System.currentTimeMillis()
) {
    fun formattedFamilyTitle(): String {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return "Familia"
        return if (trimmed.lowercase(Locale.US).startsWith("familia")) {
            trimmed.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }
        } else {
            "Familia $trimmed"
        }
    }

    fun inviteLink(): String = "https://presucompra.app/unirse?codigo=$inviteCode"
}

data class CloudShoppingList(
    val listId: String = "",
    val name: String = "",
    val budgetLimit: Double = 0.0,
    val ownerUid: String = "",
    val familyId: String? = null,
    @get:PropertyName("isCompleted") @set:PropertyName("isCompleted") var isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class CloudGroceryItem(
    val itemId: String = "",
    val listId: String = "",
    val name: String = "",
    val unitPrice: Double = 0.0,
    val quantity: Int = 1,
    @get:PropertyName("isEssential") @set:PropertyName("isEssential") var isEssential: Boolean = true,
    @get:PropertyName("isChecked") @set:PropertyName("isChecked") var isChecked: Boolean = false,
    val updatedByUid: String = ""
)
