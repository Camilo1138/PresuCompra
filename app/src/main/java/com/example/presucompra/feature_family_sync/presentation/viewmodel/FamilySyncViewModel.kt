package com.example.presucompra.feature_family_sync.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presucompra.feature_family_sync.domain.model.FamilyList
import com.example.presucompra.feature_family_sync.domain.usecase.ObserveFamilyListsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class FamilySyncViewModel @Inject constructor(
    observeFamilyListsUseCase: ObserveFamilyListsUseCase
) : ViewModel() {

    // Example user ID; in a real app, obtained from Firebase Auth repository / manager
    private val currentUserId: String = "user_mock_id"

    val familyLists: StateFlow<List<FamilyList>> = observeFamilyListsUseCase(currentUserId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
