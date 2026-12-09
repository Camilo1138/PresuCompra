package com.example.presucompra.feature_family_sync.domain.usecase

import com.example.presucompra.feature_family_sync.domain.model.FamilyList
import com.example.presucompra.feature_family_sync.domain.repository.FamilySyncRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFamilyListsUseCase @Inject constructor(
    private val repository: FamilySyncRepository
) {
    operator fun invoke(userId: String): Flow<List<FamilyList>> {
        return repository.observeFamilyLists(userId)
    }
}
