package com.example.smartshop.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ProductRepository(
    private val productDao: ProductDao
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val productsRef = firestore.collection("products")

    // Get all products from Room
    fun getProducts(): Flow<List<Product>> = flow {
        emit(productDao.getAllProducts())
    }

    // Add new product
    suspend fun addProduct(product: Product) {
        val id = productDao.addProduct(product).toInt()
        val finalProduct = product.copy(id = id)
        productsRef.document(id.toString()).set(finalProduct).await()
    }



    // Update existing product
    suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
        productsRef.document(product.id.toString()).set(product).await()
    }

    // Delete product
    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
        productsRef.document(product.id.toString()).delete().await()
    }


    fun listenToFirestoreUpdates(onProductsChanged: (List<Product>) -> Unit) {
        productsRef.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener

            val fromCloud = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Product::class.java)
            }

            onProductsChanged(fromCloud)
        }
    }
    suspend fun clearLocalAndReplaceWith(list: List<Product>) {
        productDao.clearTable()
        list.forEach { productDao.addProduct(it) }
    }

}
