package com.huertohogar.ui.screens.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huertohogar.data.models.Product
import com.huertohogar.data.models.UserRole
import com.huertohogar.data.repositories.CombinedProductRepository
import com.huertohogar.data.repositories.FirebaseAuthRepository
import com.huertohogar.data.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProductListViewModel(
    private val repository: CombinedProductRepository,
    private val authRepository: FirebaseAuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListUiState())
    val uiState: StateFlow<ProductListUiState> = _uiState

    init {
        Log.d("ProductListVM", "ViewModel inicializado - isLoading: ${_uiState.value.isLoading}")
        loadProducts()
        checkUserRole()
    }

    private fun checkUserRole() {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.currentUser()
                if (currentUser != null) {
                    val user = userRepository.getUserByUid(currentUser.uid)
                    val userName = user?.name?.takeIf { it.isNotBlank() }
                        ?: currentUser.displayName?.takeIf { it.isNotBlank() }
                        ?: currentUser.email?.substringBefore("@")
                        ?: "Usuario"

                    _uiState.value = _uiState.value.copy(
                        isAdmin = user?.role == UserRole.ADMIN,
                        userName = userName,
                        userEmail = currentUser.email ?: ""
                    )
                    Log.d("ProductListVM", "Usuario: $userName, Admin: ${user?.role == UserRole.ADMIN}")
                }
            } catch (e: Exception) {
                Log.e("ProductListVM", "Error verificando rol: ${e.message}", e)
            }
        }
    }

    private fun loadProducts() {
        Log.d("ProductListVM", "loadProducts() llamado")
        viewModelScope.launch {
            repository.getAllProducts().collectLatest { products ->
                Log.d("ProductListVM", "Productos recibidos: ${products.size}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    products = products,
                    filteredProducts = products
                )
                Log.d("ProductListVM", "Estado actualizado - isLoading: false, productos: ${products.size}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("ProductListVM", "ViewModel destroyed")
    }
    
    fun searchProducts(query: String) {
        val filtered = if (query.isBlank()) {
            _uiState.value.products
        } else {
            _uiState.value.products.filter { 
                it.name.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
        }
        
        _uiState.value = _uiState.value.copy(
            filteredProducts = filtered,
            searchQuery = query
        )
    }
    
    fun filterByCategory(category: String) {
        val filtered = if (category.isBlank()) {
            _uiState.value.products
        } else {
            _uiState.value.products.filter { 
                it.category.contains(category, ignoreCase = true)
            }
        }
        
        _uiState.value = _uiState.value.copy(
            filteredProducts = filtered,
            currentCategory = category
        )
    }
    
    fun refreshData() {
        loadProducts()
    }
}

data class ProductListUiState(
    val products: List<Product> = emptyList(),
    val filteredProducts: List<Product> = emptyList(),
    val isLoading: Boolean = true,
    val isAdmin: Boolean = false,
    val userName: String = "",
    val userEmail: String = "",
    val searchQuery: String = "",
    val currentCategory: String = "",
    val errorMessage: String? = null
)