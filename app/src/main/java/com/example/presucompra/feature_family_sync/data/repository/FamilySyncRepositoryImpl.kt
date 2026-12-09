package com.example.presucompra.feature_family_sync.data.repository

import com.example.presucompra.feature_family_sync.data.datasource.FamilySyncRemoteDataSource
import com.example.presucompra.feature_family_sync.data.model.FamilyListEntity
import com.example.presucompra.feature_family_sync.domain.model.FamilyList
import com.example.presucompra.feature_family_sync.domain.repository.FamilySyncRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FamilySyncRepositoryImpl @Inject constructor(
    private val remoteDataSource: FamilySyncRemoteDataSource
) : FamilySyncRepository {

    override fun observeFamilyLists(userId: String): Flow<List<FamilyList>> {
        return remoteDataSource.observeFamilyLists(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun createFamilyList(familyList: FamilyList) {
        val entity = FamilyListEntity.fromDomain(familyList)
        remoteDataSource.createFamilyList(entity)
    }

    override suspend fun shareListWithMember(listId: String, memberEmail: String) {
        // In a complete implementation, resolve memberEmail to userId or update members array.
        // Here we provide the repository hook.
    }
}
