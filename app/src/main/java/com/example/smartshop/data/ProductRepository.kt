package com.example.smartshop.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ProductRepository(private val productDao: ProductDao) {

    // Get all products from Room
    fun getProducts(): Flow<List<Product>> = flow {
        emit(productDao.getAllProducts())
    }

    // Add new product
    suspend fun addProduct(product: Product) {
        productDao.addProduct(product)
    }

    // Update existing product
    suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
    }

    // Delete product
    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
    }
}
