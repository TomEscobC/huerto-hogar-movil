package com.huertohogar.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huertohogar.core.utils.validators.FormField
import com.huertohogar.core.utils.validators.FormValidator
import com.huertohogar.data.models.User
import com.huertohogar.data.models.UserRole
import com.huertohogar.data.repositories.FirebaseAuthRepository
import com.huertohogar.data.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: FirebaseAuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState
    
    private val validator = FormValidator()
    
    fun updateEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = email)
        validateForm()
    }
    
    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
        validateForm()
    }
    
    private fun validateForm() {
        val errors = validator.validateLoginForm(
            _uiState.value.email,
            _uiState.value.password
        )
        
        _uiState.value = _uiState.value.copy(
            emailError = errors[FormField.EMAIL],
            passwordError = errors[FormField.PASSWORD],
            isValid = errors.isEmpty()
        )
    }
    
    fun loginUser() {
        // Validate form before attempting login
        validateForm()
        
        if (!_uiState.value.isValid) {
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            authRepository.signIn(_uiState.value.email, _uiState.value.password)
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        errorMessage = null
                    )
                }
                .onFailure { exception ->
                    val errorMsg = when {
                        exception.message?.contains("password is invalid") == true ->
                            "Contraseña incorrecta"
                        exception.message?.contains("no user record") == true ->
                            "No existe una cuenta con este correo"
                        exception.message?.contains("network") == true ->
                            "Error de conexión. Verifica tu internet"
                        exception.message?.contains("too many requests") == true ->
                            "Demasiados intentos. Intenta más tarde"
                        else -> "Error al iniciar sesión. Verifica tus credenciales"
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = errorMsg
                    )
                }
        }
    }
    
    /**
     * Called when biometric authentication succeeds.
     * Checks if there's an existing session or stored credentials.
     */
    fun onBiometricSuccess() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            // Check if user is already logged in (session exists)
            val currentUser = authRepository.currentUser()
            if (currentUser != null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    errorMessage = null
                )
            } else {
                // No existing session - user needs to login first with credentials
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Por favor, inicia sesión primero con tu correo y contraseña. Después podrás usar la autenticación biométrica."
                )
            }
        }
    }

    fun registerUser(displayName: String? = null) {
        // Validate form before attempting registration
        validateForm()

        if (!_uiState.value.isValid) {
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            authRepository.signUp(_uiState.value.email, _uiState.value.password, displayName)
                .onSuccess { firebaseUser ->
                    // Create user document in Firestore
                    try {
                        val user = User(
                            uid = firebaseUser.uid,
                            email = firebaseUser.email ?: _uiState.value.email,
                            name = displayName ?: "",
                            role = UserRole.CUSTOMER, // Default role is customer
                            createdAt = System.currentTimeMillis()
                        )
                        userRepository.createUser(user)

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            errorMessage = null
                        )
                    } catch (e: Exception) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Usuario registrado pero hubo un error al crear el perfil"
                        )
                    }
                }
                .onFailure { exception ->
                    val errorMsg = when {
                        exception.message?.contains("email address is already") == true ->
                            "Este correo ya está registrado"
                        exception.message?.contains("weak password") == true ->
                            "La contraseña es muy débil"
                        exception.message?.contains("network") == true ->
                            "Error de conexión. Verifica tu internet"
                        else -> "Error al crear la cuenta. Intenta nuevamente"
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = errorMsg
                    )
                }
        }
    }
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isValid: Boolean = false,
    val errorMessage: String? = null
)