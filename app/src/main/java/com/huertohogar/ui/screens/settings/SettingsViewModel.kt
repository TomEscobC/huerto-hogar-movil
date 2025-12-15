package com.huertohogar.ui.screens.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huertohogar.data.repositories.FirebaseAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val authRepository: FirebaseAuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState
    
    init {
        checkUserStatus()
    }
    
    private fun checkUserStatus() {
        val user = authRepository.currentUser()
        _uiState.value = _uiState.value.copy(
            userEmail = user?.email ?: "",
            userName = user?.displayName ?: user?.email ?: "Guest"
        )
    }
    
    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.value = _uiState.value.copy(
                userSignedOut = true
            )
        }
    }
    
    fun updateProfilePhoto(uri: Uri) {
        _uiState.value = _uiState.value.copy(
            profilePhotoUri = uri
        )
    }

    fun changePassword() {
        // In a real app, this would implement password change functionality
    }

    fun deleteAccount() {
        // In a real app, this would implement account deletion with confirmation
    }
}

data class SettingsUiState(
    val userEmail: String = "",
    val userName: String = "",
    val userSignedOut: Boolean = false,
    val errorMessage: String? = null,
    val profilePhotoUri: Uri? = null
)