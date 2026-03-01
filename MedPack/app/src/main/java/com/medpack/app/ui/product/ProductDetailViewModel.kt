package com.medpack.app.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medpack.app.data.repository.CartRepository
import com.medpack.app.data.repository.ProductRepository
import com.medpack.app.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _product = MutableStateFlow<Product?>(null)
    val product: StateFlow<Product?> = _product.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _addToCartResult = MutableStateFlow<Result<Unit>?>(null)
    val addToCartResult: StateFlow<Result<Unit>?> = _addToCartResult.asStateFlow()

    fun loadProduct(productId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val prod = productRepository.getProductById(productId)
            _product.value = prod
            _isLoading.value = false
        }
    }

    fun addToCart(productId: String, quantity: Int) {
        viewModelScope.launch {
            val userId = "current_user" // In production, get from auth
            
            // Get product details first
            val product = productRepository.getProductById(productId)
            if (product != null) {
                val cartItem = com.medpack.app.domain.model.CartItem(
                    productId = product.id,
                    productName = product.name,
                    productImageUrl = product.imageUrls.firstOrNull() ?: "",
                    price = product.price,
                    quantity = quantity,
                    userId = userId
                )
                cartRepository.addToCart(userId, cartItem)
                    .onSuccess { _addToCartResult.value = Result.success(Unit) }
                    .onFailure { _addToCartResult.value = Result.failure(it) }
            }
        }
    }

    fun clearAddToCartResult() {
        _addToCartResult.value = null
    }
}
