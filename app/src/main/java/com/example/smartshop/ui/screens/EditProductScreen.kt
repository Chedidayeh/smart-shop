package com.example.smartshop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smartshop.ui.viewmodel.ProductViewModel
import com.example.smartshop.data.Product

@Composable
fun EditProductScreen(
    navController: NavController,
    viewModel: ProductViewModel,
    productId: Int
) {
    val product = viewModel.products.collectAsState().value.find { it.id == productId }

    if (product == null) {
        Text("Produit introuvable")
        return
    }

    var name by remember { mutableStateOf(product.name) }
    var quantity by remember { mutableStateOf(product.quantity.toString()) }
    var price by remember { mutableStateOf(product.price.toString()) }
    var error by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(20.dp)) {

        Text("Modifier produit", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom") })
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Quantité") })
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Prix") })
        Spacer(Modifier.height(20.dp))

        if (error.isNotEmpty())
            Text(error, color = MaterialTheme.colorScheme.error)

        Spacer(Modifier.height(20.dp))

        Row {
            Button(
                onClick = {
                    val q = quantity.toIntOrNull()
                    val p = price.toDoubleOrNull()

                    if (name.isEmpty()) error = "Nom obligatoire"
                    else if (q == null || q < 0) error = "Quantité invalide"
                    else if (p == null || p <= 0) error = "Prix invalide"
                    else {
                        viewModel.updateProduct(Product(productId, name, q, p))
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Modifier") }

            Spacer(Modifier.width(10.dp))

            Button(
                onClick = {
                    viewModel.deleteProduct(product)
                    navController.popBackStack()
                },
                colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error),
                modifier = Modifier.weight(1f)
            ) { Text("Supprimer") }
        }
    }
}
