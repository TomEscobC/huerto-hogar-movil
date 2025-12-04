package com.huertohogar.ui.screens.productdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huertohogar.data.models.CartItem
import com.huertohogar.data.models.Product
import com.huertohogar.data.repositories.CombinedProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val repository: CombinedProductRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState
    
    fun loadProduct(productId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val product = repository.getProductById(productId)
                _uiState.value = _uiState.value.copy(
                    product = product,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    
    fun updateQuantity(quantity: Int) {
        _uiState.value = _uiState.value.copy(quantity = quantity)
    }
    
    fun addToCart() {
        val product = _uiState.value.product ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAddingToCart = true)
            
            try {
                val cartItem = CartItem(
                    productId = product.id,
                    productName = product.name,
                    productPrice = product.price,
                    quantity = _uiState.value.quantity,
                    imageUrl = product.imageUrl
                )
                
                repository.insertCartItem(cartItem)
                
                _uiState.value = _uiState.value.copy(
                    isAddingToCart = false,
                    isAddedToCart = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isAddingToCart = false,
                    error = e.message
                )
            }
        }
    }
    
    fun toggleFavorite() {
        _uiState.value = _uiState.value.copy(
            isFavorite = !_uiState.value.isFavorite
        )
    }
}

data class ProductDetailUiState(
    val product: Product? = null,
    val quantity: Int = 1,
    val isLoading: Boolean = false,
    val isAddingToCart: Boolean = false,
    val isAddedToCart: Boolean = false,
    val isFavorite: Boolean = false,
    val error: String? = null
)