package com.example.presucompra.core.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presucompra.data.remote.AuthRepository
import com.example.presucompra.data.remote.FirestoreSyncRepository
import com.example.presucompra.data.remote.model.FamilyGroup
import com.example.presucompra.data.remote.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class UserSessionViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val firestoreSync: FirestoreSyncRepository
) : ViewModel() {

    val userProfileState: StateFlow<UserProfile?> = authRepository.observeCurrentUserProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val currentFamily: StateFlow<FamilyGroup?> = userProfileState
        .flatMapLatest { profile ->
            val fid = profile?.familyId
            if (!fid.isNullOrBlank()) {
                firestoreSync.observeFamily(fid)
            } else {
                flowOf(null)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun registerUser(
        name: String,
        email: String,
        pass: String,
        avatarColorHex: String = "#D2E5B8",
        onResult: (Result<UserProfile>) -> Unit
    ) {
        viewModelScope.launch {
            val result = authRepository.registerUser(name, email, pass, avatarColorHex)
            onResult(result)
        }
    }

    fun loginUser(
        email: String,
        pass: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = authRepository.loginUser(email, pass)
            onResult(result)
        }
    }

    fun updateProStatus(isPro: Boolean) {
        viewModelScope.launch {
            authRepository.updateProStatus(isPro)
        }
    }

    fun logout() {
        authRepository.logout()
    }
}
