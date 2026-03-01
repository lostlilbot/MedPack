package com.medpack.app.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medpack.app.data.repository.AuthRepository
import com.medpack.app.data.repository.CartRepository
import com.medpack.app.data.repository.OrderRepository
import com.medpack.app.domain.model.CartItem
import com.medpack.app.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _cartTotal = MutableStateFlow(0.0)
    val cartTotal: StateFlow<Double> = _cartTotal.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _orderPlaced = MutableStateFlow(false)
    val orderPlaced: StateFlow<Boolean> = _orderPlaced.asStateFlow()

    private val userId = "current_user" // In production, get from auth

    init {
        loadCart()
    }

    private fun loadCart() {
        viewModelScope.launch {
            cartRepository.getCartItems(userId).collect { items ->
                _cartItems.value = items
                _cartTotal.value = items.sumOf { it.total }
            }
        }
    }

    fun placeOrder(address: String, phone: String, salesperson: String, notes: String) {
        viewModelScope.launch {
            _isLoading.value = true
            
            val user = authRepository.getCurrentUser()
            
            orderRepository.createOrder(
                buyerId = user?.id ?: userId,
                items = _cartItems.value.map { cartItem ->
                    com.medpack.app.domain.model.OrderItem(
                        productId = cartItem.productId,
                        productName = cartItem.productName,
                        quantity = cartItem.quantity,
                        price = cartItem.price
                    )
                },
                total = _cartTotal.value,
                buyerName = user?.name ?: "",
                buyerAddress = address,
                buyerPhone = phone,
                salespersonName = salesperson,
                notes = notes
            ).onSuccess {
                _orderPlaced.value = true
            }
            
            _isLoading.value = false
        }
    }
}
