package com.example.smartshop.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartshop.data.Product
import com.example.smartshop.data.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(private val repository: ProductRepository) : ViewModel() {

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products
    val totalProducts = products.map { list ->
        list.size
    }

    val totalStockValue = products.map { list ->
        list.sumOf { it.price * it.quantity }
    }


    init {
        loadProducts()

        repository.listenToFirestoreUpdates { cloudProducts ->
            viewModelScope.launch {
                repository.clearLocalAndReplaceWith(cloudProducts)
                loadProducts()
            }
        }
    }


    private fun loadProducts() {
        viewModelScope.launch {
            repository.getProducts().collect { list ->
                _products.value = list
            }
        }
    }

    fun addProduct(name: String, quantity: Int, price: Double, imageUri: Uri) {
        viewModelScope.launch {
            repository.addProduct(name, quantity, price, imageUri)
            loadProducts()
        }
    }

    fun updateProduct(product: Product, newImageUri: Uri?) {
        viewModelScope.launch {
            repository.updateProduct(product, newImageUri)
            loadProducts()
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            loadProducts()
        }
    }
}
