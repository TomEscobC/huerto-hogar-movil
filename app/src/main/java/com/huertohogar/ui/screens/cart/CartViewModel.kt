package com.huertohogar.ui.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huertohogar.data.models.CartItem
import com.huertohogar.data.repositories.CombinedProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CartViewModel(
    private val repository: CombinedProductRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState
    
    init {
        loadCartItems()
        loadTotalAmount()
    }
    
    private fun loadCartItems() {
        viewModelScope.launch {
            repository.getAllCartItems().collectLatest { items ->
                _uiState.value = _uiState.value.copy(
                    cartItems = items,
                    isLoading = false
                )
            }
        }
    }
    
    private fun loadTotalAmount() {
        viewModelScope.launch {
            val total = repository.getTotalCartAmount()
            _uiState.value = _uiState.value.copy(totalAmount = total)
        }
    }
    
    fun updateQuantity(cartItem: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeItem(cartItem)
            return
        }
        
        viewModelScope.launch {
            val updatedItem = cartItem.copy(quantity = newQuantity)
            repository.updateCartItem(updatedItem)
        }
    }
    
    fun removeItem(cartItem: CartItem) {
        viewModelScope.launch {
            repository.deleteCartItem(cartItem)
        }
    }
    
    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }
    
    fun proceedToCheckout() {
        // In a real app, this would navigate to checkout process
        _uiState.value = _uiState.value.copy(isCheckingOut = true)
    }
    
    fun onCheckoutComplete() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCheckingOut = true)
            // Simular procesamiento del pedido
            kotlinx.coroutines.delay(1000)
            // Create order from cart items
            repository.clearCart()
            _uiState.value = _uiState.value.copy(
                isCheckingOut = false,
                isCheckoutComplete = true
            )
        }
    }

    fun resetCheckoutState() {
        _uiState.value = _uiState.value.copy(
            isCheckoutComplete = false,
            isCheckingOut = false
        )
    }
}

data class CartUiState(
    val cartItems: List<CartItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val isLoading: Boolean = true,
    val isCheckingOut: Boolean = false,
    val isCheckoutComplete: Boolean = false,
    val errorMessage: String? = null
)