package com.example.presucompra.feature_family_sync.data.model

import com.example.presucompra.feature_family_sync.domain.model.FamilyList
import com.google.firebase.firestore.DocumentId

data class FamilyListEntity(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val ownerId: String = "",
    val memberIds: List<String> = emptyList(),
    val createdAt: Long = 0L
) {
    fun toDomain(): FamilyList {
        return FamilyList(
            id = id,
            name = name,
            ownerId = ownerId,
            memberIds = memberIds,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(familyList: FamilyList): FamilyListEntity {
            return FamilyListEntity(
                id = familyList.id,
                name = familyList.name,
                ownerId = familyList.ownerId,
                memberIds = familyList.memberIds,
                createdAt = familyList.createdAt
            )
        }
    }
}
