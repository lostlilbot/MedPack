package com.medpack.app.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medpack.app.data.repository.ProductRepository
import com.medpack.app.domain.model.Product
import com.medpack.app.domain.model.ProductCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddProductViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _addResult = MutableStateFlow<Result<Product>?>(null)
    val addResult: StateFlow<Result<Product>?> = _addResult.asStateFlow()

    fun addProduct(
        name: String,
        description: String,
        category: ProductCategory,
        price: Double,
        stock: Int,
        sku: String,
        barcode: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val product = Product(
                id = UUID.randomUUID().toString(),
                name = name,
                description = description,
                category = category.name,
                price = price,
                stockQuantity = stock,
                sku = sku,
                barcode = barcode
            )
            productRepository.addProduct(product)
                .onSuccess { _addResult.value = Result.success(it) }
                .onFailure { _addResult.value = Result.failure(it) }
            _isLoading.value = false
        }
    }
}
