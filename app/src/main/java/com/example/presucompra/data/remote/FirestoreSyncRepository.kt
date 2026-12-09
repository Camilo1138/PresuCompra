package com.example.presucompra.data.remote

import android.net.Uri
import com.example.presucompra.data.remote.model.CloudGroceryItem
import com.example.presucompra.data.remote.model.CloudShoppingList
import com.example.presucompra.data.remote.model.FamilyGroup
import com.example.presucompra.data.remote.model.MemberExpense
import com.example.presucompra.data.remote.model.UserProfile
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreSyncRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    // ─────────────────────────────────────────────
    // 1. Ruta: users/{uid}
    // ─────────────────────────────────────────────

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        return try {
            firestore.collection("users")
                .document(profile.uid)
                .set(profile)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        if (uid.isBlank()) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }

        val listener = firestore.collection("users")
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val profile = snapshot.toObject(UserProfile::class.java)
                    trySend(profile)
                } else {
                    trySend(null)
                }
            }

        awaitClose { listener.remove() }
    }

    // ─────────────────────────────────────────────
    // 2. Ruta: families/{familyId}
    // ─────────────────────────────────────────────

    fun generateCandidateCode(familyName: String): String {
        val normalized = java.text.Normalizer.normalize(familyName, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .uppercase(Locale.US)
            .replace(Regex("\\b(FAMILIA|MI|CASA|GRUPO|DEPTO)\\b"), "")
            .trim()

        val lettersOnly = normalized.replace(Regex("[^A-Z]"), "")
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        val prefix = if (lettersOnly.length >= 3) {
            lettersOnly.take(3)
        } else {
            (lettersOnly + (1..(3 - lettersOnly.length)).map { alphabet.random() }.joinToString("")).take(3)
        }

        val randomDigits = (100..999).random()
        return "$prefix$randomDigits" // e.g. "MAR482"
    }

    suspend fun createFamily(rawName: String, owner: UserProfile): Result<FamilyGroup> {
        return try {
            var inviteCode = ""
            var isUnique = false

            do {
                inviteCode = generateCandidateCode(rawName)
                val querySnapshot = firestore.collection("families")
                    .whereEqualTo("inviteCode", inviteCode)
                    .limit(1)
                    .get()
                    .await()
                if (querySnapshot.isEmpty) {
                    isUnique = true
                }
            } while (!isUnique)

            val familyId = UUID.randomUUID().toString()
            val initialExpenses = mapOf(
                owner.uid to MemberExpense(
                    name = owner.name.ifBlank { "Usuario" },
                    initials = calculateInitials(owner.name),
                    avatarColorHex = owner.avatarColorHex,
                    amountSpent = 0.0,
                    tripsCount = 0
                )
            )

            val family = FamilyGroup(
                id = familyId,
                familyId = familyId,
                name = rawName.trim().ifBlank { "Mi Hogar" },
                inviteCode = inviteCode,
                ownerId = owner.uid,
                ownerUid = owner.uid,
                memberIds = listOf(owner.uid),
                maxMembers = 8,
                budgetPeriod = "MONTHLY",
                activePeriodKey = "",
                memberExpenses = initialExpenses,
                createdAt = System.currentTimeMillis()
            )

            val batch = firestore.batch()
            val familyRef = firestore.collection("families").document(familyId)
            val userRef = firestore.collection("users").document(owner.uid)

            batch.set(familyRef, family)
            batch.update(userRef, "familyId", familyId)
            batch.commit().await()

            Result.success(family)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createFamilyGroup(familyName: String, ownerUid: String): Result<FamilyGroup> {
        return createFamily(familyName, UserProfile(uid = ownerUid, name = "Usuario"))
    }

    suspend fun joinFamilyByCodeOrLink(input: String, user: UserProfile): Result<FamilyGroup> {
        return try {
            val cleanCode = extractCodeFromInput(input)
            val querySnapshot = firestore.collection("families")
                .whereEqualTo("inviteCode", cleanCode)
                .limit(1)
                .get()
                .await()

            val document = querySnapshot.documents.firstOrNull()
                ?: throw Exception("Código de invitación no válido")

            val family = document.toObject(FamilyGroup::class.java)
                ?: throw Exception("Error al leer la información del hogar")

            if (family.memberIds.size >= family.maxMembers) {
                return Result.failure(Exception("Este grupo familiar ya alcanzó el límite de 8 miembros."))
            }

            val familyId = family.familyId.ifBlank { family.id }

            val updatedMemberIds = (family.memberIds + user.uid).distinct()
            val updatedExpenses = family.memberExpenses.toMutableMap()
            if (!updatedExpenses.containsKey(user.uid)) {
                updatedExpenses[user.uid] = MemberExpense(
                    name = user.name.ifBlank { "Usuario" },
                    initials = calculateInitials(user.name),
                    avatarColorHex = user.avatarColorHex,
                    amountSpent = 0.0,
                    tripsCount = 0
                )
            }

            val batch = firestore.batch()
            val familyRef = firestore.collection("families").document(familyId)
            val userRef = firestore.collection("users").document(user.uid)

            batch.update(
                familyRef,
                mapOf(
                    "memberIds" to updatedMemberIds,
                    "memberExpenses" to updatedExpenses
                )
            )
            batch.update(userRef, "familyId", familyId)
            batch.commit().await()

            Result.success(family.copy(memberIds = updatedMemberIds, memberExpenses = updatedExpenses))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun joinFamilyGroup(inviteCode: String, uid: String): Result<FamilyGroup> {
        return joinFamilyByCodeOrLink(inviteCode, UserProfile(uid = uid, name = "Usuario"))
    }

    suspend fun joinFamilyByCode(rawCode: String, uid: String): Result<Pair<String, String>> {
        val res = joinFamilyByCodeOrLink(rawCode, UserProfile(uid = uid, name = "Usuario"))
        return if (res.isSuccess) {
            val f = res.getOrThrow()
            Result.success(Pair(f.familyId.ifBlank { f.id }, f.name))
        } else {
            Result.failure(res.exceptionOrNull() ?: Exception("Error al unirse"))
        }
    }

    private fun extractCodeFromInput(input: String): String {
        val trimmed = input.trim()
        if (trimmed.contains("codigo=", ignoreCase = true)) {
            try {
                val uri = Uri.parse(trimmed)
                val code = uri.getQueryParameter("codigo")
                if (!code.isNullOrBlank()) {
                    return code.replace("-", "").trim().uppercase(Locale.US)
                }
            } catch (e: Exception) {
                // fallback
            }
        }
        return trimmed.replace("-", "").trim().uppercase(Locale.US)
    }

    suspend fun addPurchaseToFamilyTotal(
        familyId: String,
        user: UserProfile,
        purchaseTotal: Double,
        budgetPeriod: String
    ): Result<Unit> {
        if (familyId.isBlank()) return Result.success(Unit)
        return try {
            val now = java.time.LocalDate.now()
            val activePeriodKey = if (budgetPeriod.equals("Mensual", ignoreCase = true) || budgetPeriod.equals("MONTHLY", ignoreCase = true)) {
                String.format(Locale.US, "%d-%02d", now.year, now.monthValue)
            } else {
                val weekFields = java.time.temporal.WeekFields.of(Locale.getDefault())
                val weekOfYear = now.get(weekFields.weekOfYear())
                String.format(Locale.US, "%d-W%02d", now.year, weekOfYear)
            }

            val familyRef = firestore.collection("families").document(familyId)

            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(familyRef)
                val family = snapshot.toObject(FamilyGroup::class.java) ?: return@runTransaction

                val storedPeriodKey = family.activePeriodKey
                val expensesMap = family.memberExpenses.toMutableMap()

                val uid = user.uid
                val currentData = expensesMap[uid] ?: MemberExpense(
                    name = user.name.ifBlank { "Usuario" },
                    initials = calculateInitials(user.name),
                    avatarColorHex = user.avatarColorHex,
                    amountSpent = 0.0,
                    tripsCount = 0
                )

                val newAmount = if (storedPeriodKey == activePeriodKey) {
                    currentData.amountSpent + purchaseTotal
                } else {
                    purchaseTotal
                }

                val newTrips = if (storedPeriodKey == activePeriodKey) {
                    currentData.tripsCount + 1
                } else {
                    1
                }

                expensesMap[uid] = currentData.copy(
                    name = user.name.ifBlank { currentData.name },
                    initials = calculateInitials(user.name.ifBlank { currentData.name }),
                    avatarColorHex = user.avatarColorHex.ifBlank { currentData.avatarColorHex },
                    amountSpent = newAmount,
                    tripsCount = newTrips
                )

                transaction.update(
                    familyRef,
                    mapOf(
                        "activePeriodKey" to activePeriodKey,
                        "memberExpenses" to expensesMap
                    )
                )
            }.await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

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

    fun observeFamily(familyId: String): Flow<FamilyGroup?> = observeFamilyGroup(familyId)

    fun observeFamilyGroup(familyId: String): Flow<FamilyGroup?> = callbackFlow {
        if (familyId.isBlank()) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }

        val listener = firestore.collection("families")
            .document(familyId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val family = snapshot.toObject(FamilyGroup::class.java)
                    trySend(family)
                } else {
                    trySend(null)
                }
            }

        awaitClose { listener.remove() }
    }

    // ─────────────────────────────────────────────
    // 3. Rutas: lists/{listId} y lists/{listId}/items/{itemId}
    // ─────────────────────────────────────────────

    suspend fun saveCloudShoppingList(
        list: CloudShoppingList,
        items: List<CloudGroceryItem>
    ): Result<Unit> {
        return try {
            val batch = firestore.batch()
            val listRef = firestore.collection("lists").document(list.listId)
            batch.set(listRef, list)

            items.forEach { item ->
                val itemRef = listRef.collection("items").document(item.itemId)
                batch.set(itemRef, item)
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeCloudShoppingLists(ownerUid: String, familyId: String? = null): Flow<List<CloudShoppingList>> = callbackFlow {
        if (ownerUid.isBlank() && familyId.isNullOrBlank()) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val query = if (!familyId.isNullOrBlank()) {
            firestore.collection("lists").whereEqualTo("familyId", familyId)
        } else {
            firestore.collection("lists").whereEqualTo("ownerUid", ownerUid)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val lists = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(CloudShoppingList::class.java)
            } ?: emptyList()
            trySend(lists)
        }

        awaitClose { listener.remove() }
    }

    fun observeCloudGroceryItems(listId: String): Flow<List<CloudGroceryItem>> = callbackFlow {
        if (listId.isBlank()) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val listener = firestore.collection("lists")
            .document(listId)
            .collection("items")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(CloudGroceryItem::class.java)
                } ?: emptyList()
                trySend(items)
            }

        awaitClose { listener.remove() }
    }

    suspend fun toggleCloudItemCheck(
        listId: String,
        itemId: String,
        isChecked: Boolean,
        updatedByUid: String
    ): Result<Unit> {
        return try {
            firestore.collection("lists")
                .document(listId)
                .collection("items")
                .document(itemId)
                .update(
                    mapOf(
                        "isChecked" to isChecked,
                        "updatedByUid" to updatedByUid
                    )
                ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
