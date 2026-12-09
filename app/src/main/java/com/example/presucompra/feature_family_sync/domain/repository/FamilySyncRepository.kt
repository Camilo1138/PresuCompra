package com.example.presucompra.feature_family_sync.domain.repository

import com.example.presucompra.feature_family_sync.domain.model.FamilyList
import kotlinx.coroutines.flow.Flow

interface FamilySyncRepository {
    fun observeFamilyLists(userId: String): Flow<List<FamilyList>>
    suspend fun createFamilyList(familyList: FamilyList)
    suspend fun shareListWithMember(listId: String, memberEmail: String)
}
