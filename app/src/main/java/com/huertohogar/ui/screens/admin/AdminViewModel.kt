package com.huertohogar.ui.screens.admin

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huertohogar.data.models.FirebaseProduct
import com.huertohogar.data.models.Product
import com.huertohogar.data.models.User
import com.huertohogar.data.models.UserRole
import com.huertohogar.data.repositories.CombinedProductRepository
import com.huertohogar.data.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AdminViewModel(
    private val productRepository: CombinedProductRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    companion object {
        private const val TAG = "AdminViewModel"
    }

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState

    init {
        loadUsers()
        loadProducts()
    }

    private fun loadUsers() {
        viewModelScope.launch {
            try {
                userRepository.observeUsers().collectLatest { users ->
                    Log.d(TAG, "Usuarios cargados: ${users.size}")
                    _uiState.value = _uiState.value.copy(
                        users = users,
                        isLoadingUsers = false
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error cargando usuarios: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoadingUsers = false,
                    error = e.message
                )
            }
        }
    }

    private fun loadProducts() {
        viewModelScope.launch {
            try {
                productRepository.observeFirebaseProducts().collectLatest { firebaseProducts ->
                    Log.d(TAG, "Productos Firebase cargados: ${firebaseProducts.size}")
                    _uiState.value = _uiState.value.copy(
                        firebaseProducts = firebaseProducts,
                        isLoadingProducts = false
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error cargando productos: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoadingProducts = false,
                    error = e.message
                )
            }
        }
    }

    fun updateUserRole(uid: String, role: UserRole) {
        viewModelScope.launch {
            try {
                userRepository.updateUserRole(uid, role)
                Log.d(TAG, "Rol de usuario actualizado: $uid -> $role")
            } catch (e: Exception) {
                Log.e(TAG, "Error actualizando rol: ${e.message}", e)
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun updateProductStock(productId: String, newStock: Int) {
        viewModelScope.launch {
            try {
                productRepository.updateProductStock(productId, newStock)
                Log.d(TAG, "Stock actualizado: $productId -> $newStock")
            } catch (e: Exception) {
                Log.e(TAG, "Error actualizando stock: ${e.message}", e)
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            try {
                productRepository.deleteProduct(productId)
                Log.d(TAG, "Producto eliminado: $productId")
            } catch (e: Exception) {
                Log.e(TAG, "Error eliminando producto: ${e.message}", e)
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun addProduct(product: FirebaseProduct) {
        viewModelScope.launch {
            try {
                productRepository.addProduct(product)
                Log.d(TAG, "Producto agregado: ${product.name}")
            } catch (e: Exception) {
                Log.e(TAG, "Error agregando producto: ${e.message}", e)
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class AdminUiState(
    val users: List<User> = emptyList(),
    val firebaseProducts: List<FirebaseProduct> = emptyList(),
    val isLoadingUsers: Boolean = true,
    val isLoadingProducts: Boolean = true,
    val error: String? = null
)
