package com.huertohogar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huertohogar.data.repositories.FirebaseAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val authRepository: FirebaseAuthRepository
) : ViewModel() {
    
    private val _appState = MutableStateFlow(AppState())
    val appState: StateFlow<AppState> = _appState
    
    init {
        observeAuthState()
    }
    
    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.observeAuthState().collect { user ->
                _appState.value = _appState.value.copy(
                    isLoggedIn = user != null,
                    currentUser = user
                )
            }
        }
    }
    
    fun signOut() {
        authRepository.signOut()
    }
}

data class AppState(
    val isLoggedIn: Boolean = false,
    val currentUser: com.google.firebase.auth.FirebaseUser? = null,
    val currentLocation: Pair<Double, Double>? = null,
    val isLocationEnabled: Boolean = false
)