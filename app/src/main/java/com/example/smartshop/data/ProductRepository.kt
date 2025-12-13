package com.example.smartshop.data

import android.content.Context
import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.io.File
import java.util.UUID

class ProductRepository(
    private val productDao: ProductDao,
    private val context: Context
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val productsRef = firestore.collection("products")

    // Get all products from Room
    fun getProducts(): Flow<List<Product>> = flow {
        emit(productDao.getAllProducts())
    }

    // Add new product
    suspend fun addProduct(name: String, quantity: Int, price: Double, imageUri: Uri) {
        val imagePath = saveImageToInternalStorage(imageUri)
        val product = Product(name = name, quantity = quantity, price = price, imageUrl = imagePath)
        val id = productDao.addProduct(product).toInt()
        val finalProduct = product.copy(id = id)
        productsRef.document(id.toString()).set(finalProduct).await()
    }

    // Update existing product
    suspend fun updateProduct(product: Product, newImageUri: Uri?) {
        val newImagePath = if (newImageUri != null) {
            deleteImageFromInternalStorage(product.imageUrl)
            saveImageToInternalStorage(newImageUri)
        } else {
            product.imageUrl
        }
        val updatedProduct = product.copy(imageUrl = newImagePath)
        productDao.updateProduct(updatedProduct)
        productsRef.document(product.id.toString()).set(updatedProduct).await()
    }

    // Delete product
    suspend fun deleteProduct(product: Product) {
        deleteImageFromInternalStorage(product.imageUrl)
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

    private fun saveImageToInternalStorage(uri: Uri): String {
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.filesDir, "${UUID.randomUUID()}.jpg")
        val outputStream = file.outputStream()
        inputStream?.copyTo(outputStream)
        return file.absolutePath
    }

    private fun deleteImageFromInternalStorage(filePath: String) {
        val file = File(filePath)
        if (file.exists()) {
            file.delete()
        }
    }
}
