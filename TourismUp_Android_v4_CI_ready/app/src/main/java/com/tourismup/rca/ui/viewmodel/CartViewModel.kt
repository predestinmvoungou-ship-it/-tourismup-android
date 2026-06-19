package com.tourismup.rca.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourismup.rca.data.local.entity.CartItemEntity
import com.tourismup.rca.data.local.entity.OrderEntity
import com.tourismup.rca.data.local.entity.ProductEntity
import com.tourismup.rca.data.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItemEntity>>(emptyList())
    val cartItems: StateFlow<List<CartItemEntity>> = _cartItems.asStateFlow()

    private val _cartTotal = MutableStateFlow(0)
    val cartTotal: StateFlow<Int> = _cartTotal.asStateFlow()

    private val _cartItemCount = MutableStateFlow(0)
    val cartItemCount: StateFlow<Int> = _cartItemCount.asStateFlow()

    private val _checkoutState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadCart(userId: String) {
        viewModelScope.launch {
            cartRepository.getUserCart(userId).collect { items ->
                _cartItems.value = items
            }
        }
        viewModelScope.launch {
            cartRepository.getCartTotal(userId).collect { total ->
                _cartTotal.value = total ?: 0
            }
        }
        viewModelScope.launch {
            cartRepository.getCartItemCount(userId).collect { count ->
                _cartItemCount.value = count
            }
        }
    }

    fun addToCart(userId: String, product: ProductEntity) {
        viewModelScope.launch {
            _isLoading.value = true
            cartRepository.addToCart(userId, product)
            _isLoading.value = false
        }
    }

    fun updateQuantity(cartItemId: String, quantity: Int) {
        viewModelScope.launch {
            cartRepository.updateQuantity(cartItemId, quantity)
        }
    }

    fun removeFromCart(cartItemId: String) {
        viewModelScope.launch {
            cartRepository.removeFromCart(cartItemId)
        }
    }

    fun clearCart(userId: String) {
        viewModelScope.launch {
            cartRepository.clearCart(userId)
        }
    }

    // ========== ACHAT ==========
    fun checkout(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _checkoutState.value = CheckoutState.Processing

            val result = cartRepository.checkoutWithWallet(userId)
            result.fold(
                onSuccess = { order ->
                    _checkoutState.value = CheckoutState.Success(order)
                },
                onFailure = { error ->
                    _checkoutState.value = CheckoutState.Error(error.message ?: "Échec de l'achat")
                }
            )
            _isLoading.value = false
        }
    }

    fun resetCheckoutState() {
        _checkoutState.value = CheckoutState.Idle
    }

    sealed class CheckoutState {
        object Idle : CheckoutState()
        object Processing : CheckoutState()
        data class Success(val order: OrderEntity) : CheckoutState()
        data class Error(val message: String) : CheckoutState()
    }
}
