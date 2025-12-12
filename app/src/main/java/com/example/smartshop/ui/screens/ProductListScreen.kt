package com.example.smartshop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smartshop.data.Product
import com.example.smartshop.navigation.Routes
import com.example.smartshop.ui.viewmodel.ProductViewModel

@Composable
fun ProductListScreen(navController: NavController, viewModel: ProductViewModel) {

    val products = viewModel.products.collectAsState().value

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.AddProduct.route) }
            ) {
                Text("+")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {

            Text("Produits", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn {
                items(products) { product ->
                    ProductItem(product, navController)
                }
            }
        }
    }
}

@Composable
fun ProductItem(product: Product, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        onClick = {
            navController.navigate(Routes.EditProduct.withId(product.id))
        }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Nom : ${product.name}")
            Text("Quantité : ${product.quantity}")
            Text("Prix : ${product.price} DT")
        }
    }
}
