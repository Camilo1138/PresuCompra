package com.example.presucompra.feature_family_sync.data.datasource

import com.example.presucompra.feature_family_sync.data.model.FamilyListEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FamilySyncRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observeFamilyLists(userId: String): Flow<List<FamilyListEntity>> = callbackFlow {
        val listenerRegistration = firestore.collection("family_lists")
            .whereArrayContains("memberIds", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val lists = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(FamilyListEntity::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                trySend(lists)
            }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    suspend fun createFamilyList(entity: FamilyListEntity) {
        val collection = firestore.collection("family_lists")
        if (entity.id.isBlank()) {
            collection.add(entity).await()
        } else {
            collection.document(entity.id).set(entity).await()
        }
    }

    suspend fun updateMemberIds(listId: String, memberIds: List<String>) {
        firestore.collection("family_lists")
            .document(listId)
            .update("memberIds", memberIds)
            .await()
    }
}
